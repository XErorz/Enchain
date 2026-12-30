package me.swkgaming.enchain.fabric;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.List;

// /roll [level]: costs that many XP levels and gives one random book of that level.
public final class Roll {
    private static final int MAX = 5;

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("roll")
                .executes(ctx -> roll(ctx.getSource().getPlayerOrException(), 1))
                .then(Commands.argument("level", IntegerArgumentType.integer(1, MAX))
                    .executes(ctx -> roll(ctx.getSource().getPlayerOrException(),
                        IntegerArgumentType.getInteger(ctx, "level"))))));
    }

    private static int roll(ServerPlayer p, int level) {
        if (!p.hasInfiniteMaterials() && p.experienceLevel < level) {
            p.sendSystemMessage(Component.literal("You need " + level + " XP level(s) for a level " + level + " roll."));
            return 0;
        }
        List<Holder<Enchantment>> pool = p.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .listElements().map(e -> (Holder<Enchantment>)e)
            .filter(e -> !e.is(EnchantmentTags.CURSE) && e.value().getMaxLevel() >= level)
            .toList();
        if (pool.isEmpty()) return 0;
        var enchant = pool.get(p.getRandom().nextInt(pool.size()));
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantItems.set(book, enchant, level);
        if (!p.hasInfiniteMaterials()) p.giveExperienceLevels(-level);
        p.sendSystemMessage(Component.literal("You rolled ").append(Enchantment.getFullname(enchant, level)));
        if (!p.getInventory().add(book)) p.drop(book, false);
        return 1;
    }
}

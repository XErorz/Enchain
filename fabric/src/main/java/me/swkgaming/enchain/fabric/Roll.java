package me.swkgaming.enchain.fabric;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.List;

// /roll [level]: costs that many XP levels and puts a random enchantment of that level on the held item.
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
        var item = p.getMainHandItem();
        if (item.isEmpty()) {
            p.sendSystemMessage(Component.literal("Hold the item you want to enchant, then /roll."));
            return 0;
        }
        if (!p.hasInfiniteMaterials() && p.experienceLevel < level) {
            p.sendSystemMessage(Component.literal("You need " + level + " XP level(s) for a level " + level + " roll."));
            return 0;
        }
        var current = EnchantItems.enchants(item);
        List<Holder<Enchantment>> pool = p.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .listElements().map(e -> (Holder<Enchantment>)e)
            .filter(e -> !e.is(EnchantmentTags.CURSE) && e.value().getMaxLevel() >= level
                && current.getLevel(e) < level)
            .toList();
        if (pool.isEmpty()) {
            p.sendSystemMessage(Component.literal("That item already has every level " + level + " enchantment."));
            return 0;
        }
        var enchant = pool.get(p.getRandom().nextInt(pool.size()));
        // A single plain book turns into an enchanted book, the same as in the anvil.
        if (item.is(Items.BOOK) && item.getCount() == 1) {
            item = new ItemStack(Items.ENCHANTED_BOOK);
            p.setItemInHand(InteractionHand.MAIN_HAND, item);
        }
        EnchantItems.set(item, enchant, level);
        if (!p.hasInfiniteMaterials()) p.giveExperienceLevels(-level);
        p.sendSystemMessage(Component.literal("You rolled ").append(Enchantment.getFullname(enchant, level)));
        return 1;
    }
}

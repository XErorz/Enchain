package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.*;
import net.minecraft.server.level.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import java.util.function.Consumer;

@Mixin(LivingEntity.class)
public abstract class LootMixin {
    @WrapMethod(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V")
    private void enchain$loot(ServerLevel level, DamageSource source, boolean hit, ResourceKey<LootTable> table,
                              Consumer<ItemStack> drops, Operation<Void> original) {
        var victim = (LivingEntity)(Object)this;
        if (!(source.getEntity() instanceof ServerPlayer p) || victim instanceof Player) {
            original.call(level, source, hit, table, drops); return;
        }
        int fortune = Effects.level(p.getMainHandItem(), "fortune");
        int silk = Effects.level(p.getMainHandItem(), "silk_touch");
        if (silk > 0 && level.random.nextFloat() < 0.1f * silk) {
            var egg = SpawnEggItem.byId(victim.getType());
            if (egg != null) drops.accept(new ItemStack(egg));
        }
        Consumer<ItemStack> augmented = stack -> {
            drops.accept(stack);
            int extra = 0;
            for (int i = 0; i < fortune; i++) if (level.random.nextFloat() < 0.33f) extra++;
            if (extra > 0 && !stack.isEmpty()) drops.accept(stack.copyWithCount(Math.min(stack.getMaxStackSize(), stack.getCount() * extra)));
        };
        original.call(level, source, hit, table, augmented);
    }
}


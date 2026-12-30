package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class DensityFallResetMixin {
    @Inject(method = "itemAttackInteraction", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;postHurtEnemy(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V",
        shift = At.Shift.AFTER))
    private void enchain$resetAfterSmash(Entity target, ItemStack item, DamageSource source,
                                         boolean success, CallbackInfo ci) {
        var p = (Player)(Object)this;
        if (!item.is(Items.MACE) && (Effects.level(item, "density") > 0 || Effects.level(item, "wind_burst") > 0)
            && MaceItem.canSmashAttack(p))
            p.resetFallDistance();
        if (p instanceof net.minecraft.server.level.ServerPlayer sp) me.swkgaming.enchain.neoforge.Launch.finish(sp);
    }
}

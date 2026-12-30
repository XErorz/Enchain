package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class InstantAttackMixin {
    @Inject(method = "getAttackStrengthScale", at = @At("HEAD"), cancellable = true)
    private void enchain$fullStrength(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (Effects.instantAttack((Player)(Object)this)) cir.setReturnValue(1.0f);
    }

    @Inject(method = "cannotAttackWithItem", at = @At("HEAD"), cancellable = true)
    private void enchain$noChargeGate(ItemStack item, int ticks, CallbackInfoReturnable<Boolean> cir) {
        if (Effects.instantAttack((Player)(Object)this)) cir.setReturnValue(false);
    }
}

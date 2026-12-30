package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.CombatEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class CombatMixin {
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float enchain$damage(float amount, ServerLevel level, DamageSource source) {
        return CombatEffects.damage(CombatEffects.defense((LivingEntity)(Object)this, amount, source), source);
    }
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void enchain$hit(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) CombatEffects.hit(level, (LivingEntity)(Object)this, source, amount);
    }
    @Inject(method = "applyItemBlocking", at = @At("HEAD"), cancellable = true)
    private void enchain$piercing(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (me.swkgaming.enchain.neoforge.Effects.level(CombatEffects.weapon(source), "piercing") > 0)
            cir.setReturnValue(0.0f);
    }
    @Inject(method = "blockUsingItem", at = @At("HEAD"))
    private void enchain$shield(ServerLevel level, LivingEntity attacker, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        var defender = (LivingEntity)(Object)this;
        if (!defender.getUseItem().is(net.minecraft.world.item.Items.SHIELD)) return;
        int knockback = me.swkgaming.enchain.neoforge.Effects.level(defender.getUseItem(), "knockback");
        if (knockback > 0) {
            var delta = attacker.position().subtract(defender.position());
            attacker.knockback(0.8 * knockback, -delta.x, -delta.z);
        }
    }
    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void enchain$jump(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if ((Object)this instanceof net.minecraft.server.level.ServerPlayer p && p.isShiftKeyDown()) {
            int power = 0;
            for (var slot : java.util.List.of(net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.HEAD))
                power = Math.max(power, me.swkgaming.enchain.neoforge.Effects.level(p.getItemBySlot(slot), "power"));
            if (power > 0) p.setDeltaMovement(p.getDeltaMovement().add(0, 0.15 * power, 0));
        }
    }
}






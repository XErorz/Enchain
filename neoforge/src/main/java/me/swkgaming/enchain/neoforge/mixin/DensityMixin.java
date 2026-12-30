package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Mixin(LivingEntity.class)
public abstract class DensityMixin {
    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void enchain$stomp(double fall, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object)this instanceof ServerPlayer p)) return;
        // No fall damage after a Wind Burst launch. Density boots can still stomp below.
        if (me.swkgaming.enchain.neoforge.Launch.safe(p)) cir.setReturnValue(false);
        if (fall < 1.5) return;
        int density = 0;
        for (var slot : List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD))
            density += Effects.level(p.getItemBySlot(slot), "density");
        if (density == 0) return;
        var level = p.level();
        var targets = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(3), e -> e != p && e.isAlive());
        if (targets.isEmpty()) return;
        level.playSound(null, p.getX(), p.getY(), p.getZ(),
            fall > 5 ? net.minecraft.sounds.SoundEvents.MACE_SMASH_GROUND_HEAVY : net.minecraft.sounds.SoundEvents.MACE_SMASH_GROUND,
            net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        // Use the same block-impact event and extra fall particles as a mace smash.
        level.levelEvent(2013, p.getOnPos(), 750);
        p.setSpawnExtraParticlesOnFall(true);
        double base = fall <= 3 ? 4 * fall : fall <= 8 ? 12 + 2 * (fall - 3) : 22 + fall - 8;
        float damage = (float)(density * 0.5 * fall + base);
        for (var target : targets) {
            target.hurtServer(level, p.damageSources().mace(p), damage);
            var delta = target.position().subtract(p.position());
            target.setDeltaMovement(target.getDeltaMovement().add(delta.normalize().x * 0.7, 0.35, delta.normalize().z * 0.7));
            target.hurtMarked = true;
        }
        cir.setReturnValue(false);
    }
}




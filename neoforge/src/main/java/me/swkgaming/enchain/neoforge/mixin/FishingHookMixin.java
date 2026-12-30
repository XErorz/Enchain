package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @Inject(method = "onHitEntity", at = @At("TAIL"))
    private void enchain$hook(EntityHitResult hit, CallbackInfo ci) {
        var hook = (FishingHook)(Object)this;
        if (hook.level().isClientSide() || !(hook.getPlayerOwner() instanceof net.minecraft.server.level.ServerPlayer p)
            || !(hit.getEntity() instanceof LivingEntity target)) return;
        var rod = p.getMainHandItem().is(Items.FISHING_ROD) ? p.getMainHandItem() : p.getOffhandItem();
        if (!rod.is(Items.FISHING_ROD)) return;
        int power = Effects.level(rod, "knockback");
        if (power > 0) {
            var delta = target.position().subtract(p.position());
            var direction = new net.minecraft.world.phys.Vec3(delta.x, 0, delta.z);
            if (direction.lengthSqr() < 0.0001) direction = p.getLookAngle().multiply(1, 0, 1);
            target.setDeltaMovement(direction.normalize().scale(0.7 * power).add(0, 0.35 + 0.08 * power, 0));
            target.hurtMarked = true;
        }
    }
}


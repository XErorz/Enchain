package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ThrowableMultishotMixin {
    private static final ThreadLocal<Boolean> ENCHAIN_COPY = ThreadLocal.withInitial(() -> false);

    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void enchain$multishot(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (ENCHAIN_COPY.get() || !(entity instanceof ThrowableItemProjectile original)
            || !(original.getOwner() instanceof ServerPlayer)) return;
        int count = Effects.level(original.getItem(), "multishot");
        if (count <= 0) return;
        ServerLevel level = (ServerLevel)(Object)this;
        ENCHAIN_COPY.set(true);
        try {
            var velocity = original.getDeltaMovement();
            for (int i = 1; i <= 2 * count; i++) {
                Entity created = original.getType().create(level, EntitySpawnReason.TRIGGERED);
                if (!(created instanceof ThrowableItemProjectile copy)) continue;
                copy.setOwner(original.getOwner());
                copy.setItem(original.getItem().copy());
                copy.setPos(original.getX(), original.getY(), original.getZ());
                float angle = (float)Math.toRadians(10.0 * ((i + 1) / 2) * (i % 2 == 0 ? 1 : -1));
                copy.setDeltaMovement(velocity.yRot(angle));
                level.addFreshEntity(copy);
            }
        } finally { ENCHAIN_COPY.set(false); }
    }
}

package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {
    @Inject(method = "onHit", at = @At("HEAD"))
    private void enchain$blockHit(HitResult hit, CallbackInfo ci) {
        var projectile = (Projectile)(Object)this;
        if (!(hit instanceof BlockHitResult) || !(projectile.level() instanceof ServerLevel level)
            || !(projectile.getOwner() instanceof ServerPlayer p)) return;
        if (projectile instanceof net.minecraft.world.entity.projectile.FishingHook hook) {
            Grapple.anchor(hook, hit.getLocation());
            return;
        }
        var item = projectile.getWeaponItem();
        if (item == null || item.isEmpty()) return;
        var pos = hit.getLocation();
        if (Effects.level(item, "channeling") > 0 && !item.is(Items.TRIDENT)) {
            var bolt = EntityType.LIGHTNING_BOLT.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (bolt != null) { bolt.setPos(pos); bolt.setCause(p); level.addFreshEntity(bolt); }
        }
        int blast = Effects.level(item, "blast_protection");
        if (blast > 0) level.explode(p, pos.x, pos.y, pos.z, blast * 0.75f, Level.ExplosionInteraction.BLOCK);
        int wind = Effects.level(item, "wind_burst");
        if (wind > 0) WindEffects.burst(level, p, pos, wind);
    }
}



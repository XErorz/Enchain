package me.swkgaming.enchain.neoforge;

import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class CombatEffects {
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);
    public static ItemStack weapon(DamageSource source) {
        ItemStack s = source.getWeaponItem();
        if ((s == null || s.isEmpty()) && source.getEntity() instanceof ServerPlayer p && source.getDirectEntity() == p)
            return p.getMainHandItem();
        return s == null ? ItemStack.EMPTY : s;
    }
    public static float defense(LivingEntity target, float amount, DamageSource source) {
        if (!(target instanceof ServerPlayer)) return amount;
        double reduction = 0;
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) reduction += 0.08 * Effects.offSlot(target, "fire_protection");
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) reduction += 0.08 * Effects.offSlot(target, "blast_protection");
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) reduction += 0.08 * Effects.offSlot(target, "projectile_protection");
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) reduction += 0.12 * Effects.offSlot(target, "feather_falling");
        return (float)(amount * (Math.max(0, 1 - reduction)));
    }
    private static double maceBase(double f) { return f <= 3 ? 4*f : f <= 8 ? 12+2*(f-3) : 22+f-8; }
    public static float damage(float amount, DamageSource source) {
        if (ACTIVE.get() || !(source.getEntity() instanceof ServerPlayer p)) return amount;
        var direct = source.getDirectEntity();
        var item = weapon(source);
        if (direct == p && source.is(DamageTypes.PLAYER_ATTACK)) {
            amount += Effects.level(item, "power");
            int density = Effects.level(item, "density");
            if (!item.is(Items.MACE) && density > 0 && MaceItem.canSmashAttack(p))
                amount += (float)(0.5 * density * p.fallDistance + maceBase(p.fallDistance));
        } else if (direct instanceof Projectile && !(direct instanceof AbstractArrow)) {
            amount += Effects.level(item, "power");
        }
        return amount;
    }
    public static void hit(ServerLevel level, LivingEntity target, DamageSource source, float amount) {
        if (ACTIVE.get() || !(source.getEntity() instanceof ServerPlayer p)) return;
        var direct = source.getDirectEntity();
        boolean melee = direct == p && source.is(DamageTypes.PLAYER_ATTACK);
        boolean projectile = direct instanceof Projectile;
        if (!melee && !projectile) return;
        var item = weapon(source);
        if (item.isEmpty()) return;
        ACTIVE.set(true);
        try {
            // Reuse the real mace handler for its sound, particles, impact motion
            // and nearby knockback. The damage bonus is applied separately above.
            boolean smash = melee && net.minecraft.world.item.MaceItem.canSmashAttack(p);
            if (smash && !item.is(Items.MACE)
                && (Effects.level(item, "density") > 0 || Effects.level(item, "wind_burst") > 0))
                Items.MACE.hurtEnemy(item, target, p);
            if (smash && Effects.level(item, "wind_burst") > 0)
                Launch.queue(p, Effects.level(item, "wind_burst"));
            int fire = melee ? Effects.level(item, "flame") : Effects.level(item, "fire_aspect");
            int flame = Effects.level(item, "flame");
            int aspect = Effects.level(item, "fire_aspect");
            if (flame > 0 && aspect > 0) target.igniteForSeconds(60);
            else if (fire > 0) target.igniteForSeconds(melee ? 5 : 4 * fire);
            int punch = Effects.level(item, "punch");
            if (punch > 0 && !(direct instanceof AbstractArrow)) {
                var delta = target.position().subtract(p.position());
                target.knockback(0.6 * punch, -delta.x, -delta.z);
            }
            if (Effects.level(item, "channeling") > 0 && !item.is(Items.TRIDENT)) {
                var bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) { bolt.setPos(target.position()); bolt.setCause(p); level.addFreshEntity(bolt); }
            }
            int blast = Effects.level(item, "blast_protection");
            if (blast > 0)
                level.explode(p, target.getX(), target.getY(), target.getZ(), 0.75f * blast,
                    projectile ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
            int wind = Effects.level(item, "wind_burst");
            if (projectile && wind > 0) WindEffects.nativeBurst(level, p, item, EquipmentSlot.MAINHAND, target);
            // Normal falling hits already run vanilla's post-attack effect.
            // A Riptide collision also counts as a burst even without a fall.
            if (melee && wind > 0 && p.isAutoSpinAttack() && p.fallDistance < 1.5) {
                WindEffects.nativeBurst(level, p, item, EquipmentSlot.MAINHAND, p);
                Launch.launch(p, wind);
            }
            int sweep = Effects.level(item, "sweeping_edge");
            if (melee && sweep > 0 && !item.is(net.minecraft.tags.ItemTags.SWORDS)) {
                float attack = (float)p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
                for (var e : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(1.5),
                    e -> e != p && e != target && e.isAlive()))
                    e.hurtServer(level, source, 1 + attack * sweep / (sweep + 1));
            }
            int multi = Effects.level(item, "multishot");
            if (melee && multi > 0) {
                for (var e : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(4),
                    e -> e != p && e != target && e.isAlive()))
                    e.hurtServer(level, source, Math.max(1, amount * 0.5f));
            }
        } finally { ACTIVE.set(false); }
    }
}











package me.swkgaming.enchain.neoforge;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.phys.Vec3;
import me.swkgaming.enchain.neoforge.mixin.WindChargeAccess;

public final class WindEffects {
    // Apply the actual datapack-defined Wind Burst effect, including its gust
    // particles, sound, level scaling and explosion knockback.
    public static void nativeBurst(ServerLevel level, LivingEntity owner, ItemStack item,
                                   EquipmentSlot slot, Entity affected) {
        if (item.isEmpty()) return;
        for (var entry : EnchantItems.enchants(item).entrySet()) {
            var enchant = entry.getKey();
            if (!enchant.unwrapKey().map(k -> k.identifier().toString().equals("minecraft:wind_burst")).orElse(false)) continue;
            var context = new EnchantedItemInUse(item, slot, owner);
            for (var effect : enchant.value().getEffects(EnchantmentEffectComponents.POST_ATTACK))
                if (effect.affected() == EnchantmentTarget.ATTACKER)
                    effect.effect().apply(level, entry.getIntValue(), context, affected, affected.position());
        }
    }
    public static void burst(ServerLevel level, Entity owner, Vec3 pos, int count) {
        for (int i = 0; i < count; i++) {
            var charge = new WindCharge(EntityType.WIND_CHARGE, level);
            charge.setOwner(owner); charge.setPos(pos);
            ((WindChargeAccess)(Object)charge).enchain$explode(pos);
        }
    }
}


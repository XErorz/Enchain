package me.swkgaming.enchain.neoforge;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.List;

public final class Effects {
    public static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
        EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    public static int level(ItemStack s, String name) {
        if (s == null || s.isEmpty() || EnchantItems.book(s)) return 0;
        for (var entry : EnchantItems.enchants(s).entrySet())
            if (entry.getKey().unwrapKey().map(k -> k.identifier().toString().equals("minecraft:" + name)).orElse(false))
                return entry.getIntValue();
        return 0;
    }
    public static int offSlot(LivingEntity p, String name) {
        int max = 0;
        for (var slot : SLOTS) {
            var s = p.getItemBySlot(slot);
            if (s.isEmpty() || EnchantItems.book(s)) continue;
            for (var entry : EnchantItems.enchants(s).entrySet()) {
                Holder<Enchantment> e = entry.getKey();
                if (!e.value().matchingSlot(slot) && e.unwrapKey().map(k -> k.identifier().toString().equals("minecraft:" + name)).orElse(false))
                    max = Math.max(max, entry.getIntValue());
            }
        }
        return max;
    }
    private static void modifier(ServerPlayer p, Holder<Attribute> attr, String name, double amount, AttributeModifier.Operation op) {
        var instance = p.getAttribute(attr);
        if (instance == null) return;
        var id = Identifier.fromNamespaceAndPath("enchain", name);
        var current = instance.getModifier(id);
        if (amount == 0) { if (current != null) instance.removeModifier(id); return; }
        if (current == null || current.amount() != amount || current.operation() != op)
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        if (attr == Attributes.MAX_HEALTH && p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }
    // Check live equipment so switching to the combo works on the first swing.
    public static boolean instantAttack(LivingEntity p) {
        int efficiency = level(p.getMainHandItem(), "efficiency");
        int quick = level(p.getMainHandItem(), "quick_charge");
        for (var slot : List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD)) {
            var stack = p.getItemBySlot(slot);
            efficiency = Math.max(efficiency, level(stack, "efficiency"));
            quick = Math.max(quick, level(stack, "quick_charge"));
        }
        return efficiency > 0 && quick > 0;
    }
    public static void tick(ServerPlayer p) {
        int protection = level(p.getOffhandItem(), "protection"), efficiency = 0, quick = 0;
        for (var slot : List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD)) {
            var s = p.getItemBySlot(slot);
            protection += level(s, "protection");
            efficiency = Math.max(efficiency, level(s, "efficiency"));
            quick = Math.max(quick, level(s, "quick_charge"));
        }
        var hand = p.getMainHandItem();
        if (!hand.is(Items.BOW) && !hand.is(Items.CROSSBOW)) {
            efficiency = Math.max(efficiency, level(hand, "efficiency"));
            quick = Math.max(quick, level(hand, "quick_charge"));
        }
        var add = AttributeModifier.Operation.ADD_VALUE;
        var scalar = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
        modifier(p, Attributes.MAX_HEALTH, "protection_health", protection * 2.0, add);
        modifier(p, Attributes.ATTACK_SPEED, "attack_speed", quick * 0.5, add);
        // Each Efficiency level cuts the hit cooldown, on slow and fast weapons alike:
        // I = 2/3 of normal, II = 1/2, III = 2/5, V = 2/7.
        modifier(p, Attributes.ATTACK_SPEED, "efficiency_cooldown", efficiency * 0.5,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p, Attributes.OXYGEN_BONUS, "respiration", offSlot(p, "respiration"), add);
        modifier(p, Attributes.SUBMERGED_MINING_SPEED, "aqua_affinity", offSlot(p, "aqua_affinity") * 4.0, scalar);
        modifier(p, Attributes.WATER_MOVEMENT_EFFICIENCY, "depth_strider", offSlot(p, "depth_strider") * 0.33, add);
        modifier(p, Attributes.SNEAKING_SPEED, "swift_sneak", offSlot(p, "swift_sneak") * 0.15, add);
        modifier(p, Attributes.BURNING_TIME, "fire_protection", -Math.min(0.95, offSlot(p, "fire_protection") * 0.15), scalar);
        modifier(p, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, "blast_protection", offSlot(p, "blast_protection") * 0.15, add);
        int soul = offSlot(p, "soul_speed");
        boolean onSoul = p.level().getBlockState(p.blockPosition().below()).is(net.minecraft.tags.BlockTags.SOUL_SPEED_BLOCKS);
        modifier(p, Attributes.MOVEMENT_SPEED, "soul_speed", soul > 0 && onSoul ? 0.0405 + 0.0105 * (soul - 1) : 0, add);
        modifier(p, Attributes.LUCK, "luck_of_the_sea", offSlot(p, "luck_of_the_sea"), add);
    }
}






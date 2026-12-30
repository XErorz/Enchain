package me.swkgaming.enchain.forge;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.*;

public final class MultiUse {
    private static final String[] MODES = {"Riptide", "Throw", "Spear Charge"};
    private static final Map<UUID, Integer> MODE = new HashMap<>();
    private static final Map<UUID, Integer> CHARGE = new HashMap<>();

    public static boolean has(ItemStack stack) {
        if (stack.isEmpty() || EnchantItems.book(stack)) return false;
        return EnchantItems.enchants(stack).keySet().stream().anyMatch(e ->
            e.unwrapKey().map(k -> k.identifier().toString().equals("enchain:multi_use")).orElse(false));
    }

    public static void forget(java.util.UUID id) { MODE.remove(id); CHARGE.remove(id); }
    public static final net.minecraftforge.network.SimpleChannel CHANNEL = net.minecraftforge.network.ChannelBuilder
        .named(net.minecraft.resources.Identifier.fromNamespaceAndPath("enchain", "main")).simpleChannel();

    public static void network() {
        CHANNEL.messageBuilder(MultiUsePayload.class)
            .encoder((message, buf) -> buf.writeBoolean(message.cycle()))
            .decoder(buf -> new MultiUsePayload(buf.readBoolean()))
            .consumerMainThread((message, context) -> {
                var p = context.getSender();
                if (p != null) use(p, message.cycle());
            })
            .add();
    }

    private static void use(ServerPlayer p, boolean cycle) {
        ItemStack item = p.getMainHandItem();
        if (!p.isAlive() || p.isSpectator() || !has(item)) {
            p.displayClientMessage(Component.literal("Hold an item with Multi Use."), true);
            return;
        }
        int mode = MODE.getOrDefault(p.getUUID(), 0);
        if (cycle) {
            mode = (mode + 1) % MODES.length;
            MODE.put(p.getUUID(), mode);
            p.displayClientMessage(Component.literal("Multi Use: " + MODES[mode]), true);
            return;
        }
        p.displayClientMessage(Component.literal("Multi Use: " + MODES[mode]), true);
        var level = p.level();
        var look = p.getLookAngle();
        if (mode == 0) {
            if (p.isOnFire()) return;
            p.push(look.x * 1.5, look.y * 1.5 + (p.onGround() ? 0.6 : 0), look.z * 1.5);
            p.startAutoSpinAttack(20, 8.0f, item);
            p.hurtMarked = true;
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, 1, 1);
        } else if (mode == 1) {
            ItemStack thrownItem = item.copyWithCount(1);
            var thrown = new ThrownTrident(level, p, thrownItem);
            thrown.shoot(look.x, look.y, look.z, 2.5f, 0);
            if (p.hasInfiniteMaterials()) thrown.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.CREATIVE_ONLY;
            else item.shrink(1);
            level.addFreshEntity(thrown);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1, 1);
        } else {
            if (CHARGE.containsKey(p.getUUID())) return;
            CHARGE.put(p.getUUID(), 0);
            p.push(look.x * 1.1, look.y * 1.1, look.z * 1.1);
            p.hurtMarked = true;
            var kinetic = new ItemStack(Items.NETHERITE_SPEAR).get(DataComponents.KINETIC_WEAPON);
            if (kinetic != null) kinetic.makeSound(p);
        }
    }

    public static void tick(ServerPlayer p) {
        Integer age = CHARGE.get(p.getUUID());
        if (age == null) return;
        if (!p.isAlive() || !has(p.getMainHandItem()) || age >= 20) {
            CHARGE.remove(p.getUUID()); return;
        }
        var spear = new ItemStack(Items.NETHERITE_SPEAR);
        var kinetic = spear.get(DataComponents.KINETIC_WEAPON);
        if (kinetic != null) {
            // The native charge checks elapsed use time. The held item remains unchanged.
            int elapsed = kinetic.delayTicks() + age + 1;
            var held = p.getMainHandItem();
            var oldRange = held.get(DataComponents.ATTACK_RANGE);
            var spearRange = spear.get(DataComponents.ATTACK_RANGE);
            try {
                if (spearRange != null) held.set(DataComponents.ATTACK_RANGE, spearRange);
                kinetic.damageEntities(held, held.getUseDuration(p) - elapsed, p, EquipmentSlot.MAINHAND);
            } finally {
                if (oldRange == null) held.remove(DataComponents.ATTACK_RANGE);
                else held.set(DataComponents.ATTACK_RANGE, oldRange);
            }
        }
        CHARGE.put(p.getUUID(), age + 1);
    }
}




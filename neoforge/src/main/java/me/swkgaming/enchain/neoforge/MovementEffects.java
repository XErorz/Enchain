package me.swkgaming.enchain.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import java.util.*;

public final class MovementEffects {
    private static final Map<ServerPlayer, BlockPos> LAST = new WeakHashMap<>();
    private static final Map<ServerPlayer, Boolean> SNEAK = new WeakHashMap<>();
    private static final Map<ServerPlayer, Integer> LAST_GROUND = new WeakHashMap<>();
    public static void tick(ServerPlayer p, int tick) {
        int wind = 0;
        for (var slot : List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD))
            wind = Math.max(wind, Effects.level(p.getItemBySlot(slot), "wind_burst"));
        boolean sneak = p.isShiftKeyDown(), was = SNEAK.getOrDefault(p, false);
        if (p.onGround()) LAST_GROUND.put(p, tick);
        if (wind > 0 && sneak && !was && !p.onGround() && !p.isFallFlying() && !p.getAbilities().flying) {
            for (var slot : List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD)) {
                var armor = p.getItemBySlot(slot);
                if (Effects.level(armor, "wind_burst") == wind) {
                    WindEffects.nativeBurst(p.level(), p, armor, slot, p);
                    Launch.launch(p, wind);
                    break;
                }
            }
        }
        SNEAK.put(p, sneak);
        if (tick % 5 != 0) return;
        int held = 0;
        for (var stack : List.of(p.getMainHandItem(), p.getOffhandItem()))
            if (!stack.is(net.minecraft.world.item.Items.FISHING_ROD)) held = Math.max(held, Effects.level(stack, "lure"));
        // Sneak with a Lure item in either hand to pull players and mobs in.
        if (held > 0 && p.isShiftKeyDown() && !p.isSpectator()) {
            double reach = Math.min(32, 4 + 2.0 * held);
            for (var e : p.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, p.getBoundingBox().inflate(reach),
                e -> e != p && e.isAlive() && !e.isSpectator())) {
                if (e instanceof ServerPlayer other && other.hasInfiniteMaterials()) continue;
                var pull = p.position().subtract(e.position());
                if (pull.lengthSqr() < 4) continue;
                e.setDeltaMovement(pull.normalize().scale(0.55).add(0, 0.15, 0));
                e.hurtMarked = true;
            }
        }
        int lure = Math.max(held, Effects.offSlot(p, "lure"));
        if (lure > 0) {
            double radius = Math.min(32, 3 + 2.0 * (lure - 1));
            for (var item : p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(radius))) {
                var pull = p.position().add(0, 0.5, 0).subtract(item.position());
                if (pull.lengthSqr() > 1 && !item.hasPickUpDelay()) item.setDeltaMovement(pull.normalize().scale(0.35));
            }
        }
        var vehicle = p.getVehicle();
        boolean boat = vehicle instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat;
        BlockPos pos = boat ? vehicle.blockPosition() : p.blockPosition();
        BlockPos previous = LAST.put(p, pos);
        int frost = Effects.offSlot(p, "frost_walker");
        if (boat) {
            for (var slot : List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD))
                frost = Math.max(frost, Effects.level(p.getItemBySlot(slot), "frost_walker"));
        }
        if (frost == 0 || pos.equals(previous) || (!boat && (!p.onGround() || p.isInWater())) || p.isFallFlying()) return;
        int radius = Math.min(16, 2 + frost);
        BlockPos center = boat && p.level().getBlockState(pos).is(Blocks.WATER) ? pos : pos.below();
        var level = p.level();
        for (BlockPos at : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            int dx = at.getX() - center.getX(), dz = at.getZ() - center.getZ();
            if (dx * dx + dz * dz > radius * radius || !level.isEmptyBlock(at.above())) continue;
            if (level.getBlockState(at).is(Blocks.WATER) && level.getFluidState(at).isSource()) {
                level.setBlock(at, Blocks.FROSTED_ICE.defaultBlockState(), 3);
                level.scheduleTick(at, Blocks.FROSTED_ICE, 60 + level.random.nextInt(61));
            }
        }
    }
}




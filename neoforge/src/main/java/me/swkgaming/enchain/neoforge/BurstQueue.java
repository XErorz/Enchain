package me.swkgaming.enchain.neoforge;

import me.swkgaming.enchain.neoforge.mixin.ProjectileWeaponAccess;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import java.util.*;

public final class BurstQueue {
    private record Shot(long due, ServerLevel level, ServerPlayer player, InteractionHand hand,
                        ItemStack weapon, List<ItemStack> ammo, float speed, float spread) {}
    private static final List<Shot> QUEUE = new ArrayList<>();
    private static long tick;
    public static boolean firing;
    public static void add(ServerLevel level, ServerPlayer p, InteractionHand hand, ItemStack weapon,
                           List<ItemStack> ammo, float speed, float spread) {
        int count = Effects.level(weapon, "efficiency");
        for (int i = 1; i <= count; i++) {
            var copies = new ArrayList<ItemStack>();
            for (var a : ammo) {
                var copy = a.copy(); copy.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE); copies.add(copy);
            }
            QUEUE.add(new Shot(tick + 3L * i, level, p, hand, weapon.getItem().getDefaultInstance().copy(), copies, speed, spread));
        }
    }
    public static void tick() {
        tick++;
        var ready = new ArrayList<Shot>();
        QUEUE.removeIf(s -> { if (s.due <= tick) { ready.add(s); return true; } return false; });
        for (var s : ready) {
            var held = s.player.getItemInHand(s.hand);
            if (!s.player.isAlive() || s.player.level() != s.level || held.getItem() != s.weapon.getItem()
                || Effects.level(held, "efficiency") == 0) continue;
            firing = true;
            try {
                ((ProjectileWeaponAccess)(Object)held.getItem()).enchain$shoot(s.level, s.player, s.hand,
                    held, s.ammo, s.speed, s.spread, false, null);
            } finally { firing = false; }
        }
    }
    public static void clear() { QUEUE.clear(); tick = 0; }
}


package me.swkgaming.enchain.neoforge;

import net.minecraft.server.level.ServerPlayer;
import java.util.Map;
import java.util.WeakHashMap;

// Wind Burst launch height and fall-damage protection.
public final class Launch {
    private static final Map<ServerPlayer, Integer> SAFE = new WeakHashMap<>();
    private static final Map<ServerPlayer, Integer> PENDING = new WeakHashMap<>();

    // Upward speed per Wind Burst level. Raise these numbers to go higher.
    private static double speed(int level) {
        if (level <= 1) return 1.3;                      // about 9 blocks
        if (level == 2) return 1.8;                      // about 16 blocks
        return Math.min(3.9, 2.25 + 0.3 * (level - 3));  // III: about 23 blocks
    }
    public static void launch(ServerPlayer p, int level) {
        var v = p.getDeltaMovement();
        p.setDeltaMovement(v.x, speed(level), v.z);
        p.hurtMarked = true;
        protect(p);
    }
    // No fall damage until the player lands.
    public static void protect(ServerPlayer p) {
        p.resetFallDistance();
        SAFE.put(p, 0);
    }
    // A falling hit is recorded first and launched after vanilla's own attack effects.
    public static void queue(ServerPlayer p, int level) { PENDING.put(p, level); }
    public static void finish(ServerPlayer p) {
        Integer level = PENDING.remove(p);
        if (level != null) launch(p, level);
    }
    public static boolean safe(ServerPlayer p) { return SAFE.containsKey(p); }
    public static void tick(ServerPlayer p) {
        PENDING.remove(p);
        Integer age = SAFE.get(p);
        if (age == null) return;
        if (!p.isAlive() || (age > 5 && (p.onGround() || p.isInWater()))) SAFE.remove(p);
        else SAFE.put(p, age + 1);
    }
}

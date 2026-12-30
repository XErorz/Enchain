package me.swkgaming.enchain.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import java.util.Map;
import java.util.WeakHashMap;

// Lure on a fishing rod: cast at a block, then reel in to fly to where the hook hit.
public final class Grapple {
    private static final Map<FishingHook, Vec3> ANCHORS = new WeakHashMap<>();

    public static void anchor(FishingHook hook, Vec3 pos) { ANCHORS.put(hook, pos); }

    public static void reel(ServerPlayer p, int lure) {
        var hook = p.fishing;
        if (hook == null) return;
        var anchor = ANCHORS.remove(hook);
        if (anchor == null || hook.level() != p.level()) return;
        var path = anchor.subtract(p.position());
        double distance = path.length();
        if (distance < 1 || distance > 64) return;
        double speed = Math.min(3.5, 0.5 + distance * 0.1 + 0.1 * Math.min(lure, 10));
        p.setDeltaMovement(path.normalize().scale(speed).add(0, 0.35, 0));
        p.hurtMarked = true;
        Launch.protect(p);
    }
}

package me.swkgaming.enchain.neoforge;

import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("enchain")
public final class Enchain {
    private static int ticks;

    public Enchain(IEventBus modBus) {
        modBus.addListener(MultiUse::network);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
            BurstQueue.tick(); int t = ++ticks;
            for (var p : event.getServer().getPlayerList().getPlayers()) {
                MultiUse.tick(p);
                Launch.tick(p);
                if (t % 5 == 0) Effects.tick(p);
                MovementEffects.tick(p, t);
            }
        });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> Roll.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> MultiUse.forget(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            var result = Interactions.useBlock(event.getEntity(), event.getLevel(), event.getHand(), event.getPos());
            if (result != InteractionResult.PASS) { event.setCancellationResult(result); event.setCanceled(true); }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            var result = Interactions.useItem(event.getEntity(), event.getLevel(), event.getHand());
            if (result != InteractionResult.PASS) { event.setCancellationResult(result); event.setCanceled(true); }
        });
    }
}

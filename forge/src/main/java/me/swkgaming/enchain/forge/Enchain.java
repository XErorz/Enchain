package me.swkgaming.enchain.forge;

import net.minecraft.world.InteractionResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("enchain")
public final class Enchain {
    private static int ticks;

    public Enchain() {
        MultiUse.network();
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> {
            BurstQueue.tick(); int t = ++ticks;
            for (var p : event.server().getPlayerList().getPlayers()) {
                MultiUse.tick(p);
                Launch.tick(p);
                if (t % 5 == 0) Effects.tick(p);
                MovementEffects.tick(p, t);
            }
        });
        RegisterCommandsEvent.BUS.addListener(event -> Roll.register(event.getDispatcher()));
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> MultiUse.forget(event.getEntity().getUUID()));
        // Returning true cancels the event.
        LivingDropsEvent.BUS.addListener(event -> { LootDrops.apply(event); return false; });
        PlayerInteractEvent.RightClickBlock.BUS.addListener(event -> {
            var result = Interactions.useBlock(event.getEntity(), event.getLevel(), event.getHand(), event.getPos());
            if (result == InteractionResult.PASS) return false;
            event.setCancellationResult(result);
            return true;
        });
        PlayerInteractEvent.RightClickItem.BUS.addListener(event -> {
            var result = Interactions.useItem(event.getEntity(), event.getLevel(), event.getHand());
            if (result == InteractionResult.PASS) return false;
            event.setCancellationResult(result);
            return true;
        });
        if (FMLEnvironment.dist == Dist.CLIENT) EnchainClient.init();
    }
}

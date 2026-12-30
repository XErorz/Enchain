package me.swkgaming.enchain.neoforge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(value = "enchain", dist = Dist.CLIENT)
public final class EnchainClient {
    public EnchainClient(IEventBus modBus) {
        var category = new KeyMapping.Category(Identifier.fromNamespaceAndPath("enchain", "controls"));
        var key = new KeyMapping("key.enchain.multi_use", GLFW.GLFW_KEY_X, category);
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.registerCategory(category);
            event.register(key);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            var client = Minecraft.getInstance();
            while (key.consumeClick()) {
                if (client.screen == null && client.player != null)
                    ClientPacketDistributor.sendToServer(new MultiUsePayload(client.player.isShiftKeyDown()));
            }
        });
    }
}

package me.swkgaming.enchain.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class EnchainClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("enchain", "controls"));
        var key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.enchain.multi_use", GLFW.GLFW_KEY_X, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (client.screen == null && client.player != null && ClientPlayNetworking.canSend(MultiUsePayload.TYPE))
                    ClientPlayNetworking.send(new MultiUsePayload(client.player.isShiftKeyDown()));
            }
        });
    }
}

package me.swkgaming.enchain.forge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class EnchainClient {
    public static void init() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("enchain", "controls"));
        var key = new KeyMapping("key.enchain.multi_use", GLFW.GLFW_KEY_X, category);
        RegisterKeyMappingsEvent.BUS.addListener(event -> event.register(key));
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> {
            var client = Minecraft.getInstance();
            while (key.consumeClick()) {
                if (client.screen == null && client.player != null)
                    MultiUse.CHANNEL.send(new MultiUsePayload(client.player.isShiftKeyDown()), PacketDistributor.SERVER.noArg());
            }
        });
    }
}

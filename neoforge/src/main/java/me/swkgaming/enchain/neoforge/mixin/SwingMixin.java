package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class SwingMixin {
    @Shadow public net.minecraft.server.level.ServerPlayer player;
    @Inject(method = "handleAnimate", at = @At("TAIL"))
    private void enchain$lunge(ServerboundSwingPacket packet, CallbackInfo ci) {
        if (packet.getHand() != InteractionHand.MAIN_HAND || player.isSpectator()) return;
        var item = player.getMainHandItem();
        int level = Effects.level(item, "lunge");
        if (level <= 0 || item.is(net.minecraft.tags.ItemTags.SPEARS)) return;
        player.setDeltaMovement(player.getDeltaMovement().add(player.getLookAngle().scale(0.8 + 0.45 * (level - 1))));
        player.hurtMarked = true;
    }
}



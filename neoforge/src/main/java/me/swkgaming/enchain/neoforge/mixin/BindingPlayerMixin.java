package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.server.level.ServerPlayer.class)
public abstract class BindingPlayerMixin {
    @Inject(method = "drop(Z)V", at = @At("HEAD"), cancellable = true)
    private void enchain$boundDrop(boolean all, CallbackInfo ci) {
        var p = (Player)(Object)this;
        if (!p.isCreative() && Effects.level(p.getMainHandItem(), "binding_curse") > 0) ci.cancel();
    }
}



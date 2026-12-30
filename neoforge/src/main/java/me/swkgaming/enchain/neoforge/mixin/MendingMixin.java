package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.*;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExperienceOrb.class)
public abstract class MendingMixin {
    @Inject(method = "repairPlayerItems", at = @At("HEAD"), cancellable = true)
    private void enchain$sharedMending(ServerPlayer p, int xp, CallbackInfoReturnable<Integer> cir) {
        boolean mending = false;
        for (var slot : Effects.SLOTS) if (Effects.level(p.getItemBySlot(slot), "mending") > 0) mending = true;
        if (!mending) return;
        int most = 0;
        for (var slot : Effects.SLOTS) {
            var item = p.getItemBySlot(slot);
            if (!item.isDamageableItem() || item.isEmpty()) continue;
            int repair = Math.min(item.getDamageValue(), xp * 2);
            item.setDamageValue(item.getDamageValue() - repair);
            most = Math.max(most, repair);
        }
        cir.setReturnValue(Math.max(0, xp - (most + 1) / 2));
    }
}


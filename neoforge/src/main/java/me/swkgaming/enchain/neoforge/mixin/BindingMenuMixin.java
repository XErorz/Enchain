package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class BindingMenuMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void enchain$boundTransfer(int slot, int button, ClickType type, Player p, CallbackInfo ci) {
        if (p.isCreative()) return;
        var menu = (AbstractContainerMenu)(Object)this;
        boolean cursor = Effects.level(menu.getCarried(), "binding_curse") > 0;
        if (slot == -999 && cursor) { ci.cancel(); return; }
        if (menu == p.inventoryMenu || slot < 0 || slot >= menu.slots.size()) return;
        var current = menu.getSlot(slot);
        boolean own = current.container == p.getInventory();
        if (own && type == ClickType.QUICK_MOVE && Effects.level(current.getItem(), "binding_curse") > 0) {
            ci.cancel(); return;
        }
        if (!own) {
            if (cursor) { ci.cancel(); return; }
            if (type == ClickType.SWAP && button >= 0 && button <= 8
                && Effects.level(p.getInventory().getItem(button), "binding_curse") > 0) ci.cancel();
            if (type == ClickType.SWAP && button == 40 && Effects.level(p.getOffhandItem(), "binding_curse") > 0) ci.cancel();
        }
    }
}


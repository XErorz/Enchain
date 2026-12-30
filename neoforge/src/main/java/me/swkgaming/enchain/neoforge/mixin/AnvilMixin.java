package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.EnchantItems;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMixin {
    @Shadow @Final private DataSlot cost;
    @Shadow private String itemName;
    @Inject(method = "createResult", at = @At("RETURN"))
    private void enchain$unrestricted(CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu)(Object)this;
        ItemStack base = menu.getSlot(0).getItem(), addition = menu.getSlot(1).getItem();
        if (base.isEmpty() || addition.isEmpty() || EnchantItems.enchants(addition).isEmpty()) return;
        ItemStack result = base.is(Items.BOOK) && base.getCount() == 1
            ? new ItemStack(Items.ENCHANTED_BOOK) : base.copy();
        int applied = 0;
        for (var entry : EnchantItems.enchants(addition).entrySet()) {
            var e = entry.getKey();
            int offered = entry.getIntValue(), current = EnchantItems.enchants(result).getLevel(e);
            int target = Math.min(255, current == offered ? offered + 1 : Math.max(current, offered));
            if (target > current) { EnchantItems.set(result, e, target); applied++; }
        }
        if (applied == 0) return;
        if (itemName != null) {
            if (itemName.isBlank()) result.remove(DataComponents.CUSTOM_NAME);
            else result.set(DataComponents.CUSTOM_NAME, Component.literal(itemName));
        }
        menu.getSlot(2).set(result);
        cost.set(Math.max(1, Math.min(39, applied * 5)));
    }
}




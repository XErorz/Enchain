package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ThrownTrident.class)
public abstract class LoyaltyMixin {
    @Inject(method = "getLoyaltyFromItem", at = @At("HEAD"), cancellable = true)
    private void enchain$loyalty(ItemStack item, CallbackInfoReturnable<Byte> cir) {
        if (me.swkgaming.enchain.neoforge.MultiUse.has(item)) { cir.setReturnValue((byte)3); return; }
        int level = Effects.level(item, "loyalty");
        if (!item.is(Items.TRIDENT) && level > 0) cir.setReturnValue((byte)Math.min(127, level));
    }
}



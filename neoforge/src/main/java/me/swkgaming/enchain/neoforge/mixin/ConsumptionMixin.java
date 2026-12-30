package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.Effects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ConsumptionMixin {
    @Inject(method = "consume", at = @At("HEAD"), cancellable = true)
    private void enchain$infinite(int count, LivingEntity user, CallbackInfo ci) {
        ItemStack self = (ItemStack)(Object)this;
        if (self.getItem() instanceof BlockItem b && b.getBlock() instanceof ShulkerBoxBlock) return;
        if (Effects.level(self, "infinity") > 0) ci.cancel();
    }
}


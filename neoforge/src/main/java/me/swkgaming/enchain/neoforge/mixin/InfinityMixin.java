package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.EnchantItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(LivingEntity.class)
public abstract class InfinityMixin {
    @Redirect(method = "checkTotemDeathProtection",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void enchain$keepInfiniteTotem(ItemStack stack, int count) {
        boolean infinity = EnchantItems.enchants(stack).keySet().stream().anyMatch(e ->
            e.unwrapKey().map(k -> k.identifier().toString().equals("minecraft:infinity")).orElse(false));
        if (!infinity) stack.shrink(count);
    }
}


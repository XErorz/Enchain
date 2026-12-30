package me.swkgaming.enchain.neoforge.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class ThrowableWeaponMixin {
    @Inject(method = "getWeaponItem", at = @At("HEAD"), cancellable = true)
    private void enchain$throwableWeapon(CallbackInfoReturnable<ItemStack> cir) {
        if ((Object)this instanceof ThrowableItemProjectile projectile && !projectile.getItem().isEmpty())
            cir.setReturnValue(projectile.getItem());
    }
}

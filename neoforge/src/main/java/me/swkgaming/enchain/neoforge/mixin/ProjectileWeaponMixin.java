package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.List;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponMixin {
    @Inject(method = "useAmmo", at = @At("HEAD"), cancellable = true)
    private static void enchain$infiniteAmmo(ItemStack weapon, ItemStack ammo, LivingEntity user,
                                               boolean extra, CallbackInfoReturnable<ItemStack> cir) {
        if (weapon.is(Items.CROSSBOW) && Effects.level(weapon, "infinity") > 0 && !ammo.isEmpty()) {
            var copy = ammo.copyWithCount(1);
            copy.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
            cir.setReturnValue(copy);
        }
    }
    @Inject(method = "shoot", at = @At("RETURN"))
    private void enchain$burst(ServerLevel level, LivingEntity shooter, InteractionHand hand, ItemStack weapon,
                              List<ItemStack> ammo, float speed, float spread, boolean critical,
                              LivingEntity target, CallbackInfo ci) {
        if (!BurstQueue.firing && shooter instanceof ServerPlayer p && !ammo.isEmpty())
            BurstQueue.add(level, p, hand, weapon, ammo, speed, spread);
    }
}


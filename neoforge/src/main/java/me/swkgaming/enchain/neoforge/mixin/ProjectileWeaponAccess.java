package me.swkgaming.enchain.neoforge.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.List;

@Mixin(ProjectileWeaponItem.class)
public interface ProjectileWeaponAccess {
    @Invoker("shoot") void enchain$shoot(ServerLevel level, LivingEntity shooter, InteractionHand hand,
        ItemStack weapon, List<ItemStack> ammo, float speed, float spread, boolean critical, LivingEntity target);
}


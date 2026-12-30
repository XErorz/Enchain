package me.swkgaming.enchain.neoforge.mixin;

import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WindCharge.class)
public interface WindChargeAccess {
    @Invoker("explode") void enchain$explode(Vec3 pos);
}


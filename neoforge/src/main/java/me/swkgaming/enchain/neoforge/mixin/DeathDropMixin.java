package me.swkgaming.enchain.neoforge.mixin;

import me.swkgaming.enchain.neoforge.EnchantItems;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.tags.EnchantmentTags;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class DeathDropMixin {
    @Unique private boolean enchain$playerKill;
    @Inject(method = "die", at = @At("HEAD"))
    private void enchain$record(DamageSource source, CallbackInfo ci) {
        enchain$playerKill = source.getEntity() instanceof ServerPlayer && source.getEntity() != (Object)this;
    }
    @Inject(method = "dropEquipment", at = @At("HEAD"))
    private void enchain$split(ServerLevel level, CallbackInfo ci) {
        if (!enchchainKill()) return;
        var p = (Player)(Object)this;
        var held = p.getMainHandItem();
        if (held.isEmpty() || EnchantItems.book(held)) return;
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        for (var entry : EnchantItems.enchants(held).entrySet()) {
            var enchant = entry.getKey();
            if (enchant.is(EnchantmentTags.CURSE)) continue;
            EnchantItems.set(book, enchant, entry.getIntValue());
        }
        if (EnchantItems.enchants(book).isEmpty()) return;
        for (var entry : EnchantItems.enchants(book).entrySet()) EnchantItems.set(held, entry.getKey(), 0);
        p.spawnAtLocation(level, book);
    }
    @Unique private boolean enchchainKill() { return enchain$playerKill; }
}


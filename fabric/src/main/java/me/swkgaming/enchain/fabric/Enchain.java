package me.swkgaming.enchain.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class Enchain implements ModInitializer {
    private static int ticks;
    @Override public void onInitialize() {
        MultiUse.register();
        Roll.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            BurstQueue.tick(); int t = ++ticks;
            for (var p : server.getPlayerList().getPlayers()) {
                MultiUse.tick(p);
                Launch.tick(p);
                if (t % 5 == 0) Effects.tick(p);
                MovementEffects.tick(p, t);
            }
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!level.isClientSide() && level.getBlockState(hit.getBlockPos()).is(Blocks.ENCHANTING_TABLE)) {
                player.displayClientMessage(Component.literal("Enchanting tables are disabled. Use an anvil."), true);
                return InteractionResult.FAIL;
            }
            // The egg is a block, so clicking a surface would place it instead of opening the picker.
            if (hand == InteractionHand.MAIN_HAND && player.getMainHandItem().is(Items.DRAGON_EGG)
                && !player.getOffhandItem().isEmpty()) {
                if (player instanceof ServerPlayer p) EggMenu.open(p, 0);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        UseItemCallback.EVENT.register((player, level, hand) -> {
            var used = player.getItemInHand(hand);
            int lure = Effects.level(used, "lure");
            if (used.is(Items.FISHING_ROD) && lure > 0 && player instanceof ServerPlayer p) Grapple.reel(p, lure);
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            var item = player.getMainHandItem();
            if (item.is(Items.DRAGON_EGG) && !player.getOffhandItem().isEmpty()) {
                if (player instanceof ServerPlayer p) EggMenu.open(p, 0);
                return InteractionResult.SUCCESS;
            }
            int multishot = Effects.level(item, "multishot");
            if (item.is(Items.TNT) && multishot > 0) {
                if (player instanceof ServerPlayer p) {
                    var aim = p.getLookAngle().scale(1.2);
                    for (int i = 0; i < 1 + 2 * multishot; i++) {
                        double angle = Math.toRadians(10.0 * ((i + 1) / 2) * (i % 2 == 0 ? 1 : -1));
                        var tnt = new net.minecraft.world.entity.item.PrimedTnt(p.level(), p.getX(), p.getEyeY(), p.getZ(), p);
                        tnt.setDeltaMovement(aim.yRot((float)angle)); p.level().addFreshEntity(tnt);
                    }
                    if (Effects.level(item, "infinity") == 0 && !p.hasInfiniteMaterials()) item.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
            int loyalty = Effects.level(item, "loyalty");
            int riptide = Effects.level(item, "riptide");
            if (loyalty > 0 && !item.is(Items.TRIDENT) && !(item.getItem() instanceof net.minecraft.world.item.BlockItem)
                && item.getUseDuration(player) == 0 && !item.has(net.minecraft.core.component.DataComponents.CONSUMABLE)
                && !(riptide > 0 && player.isShiftKeyDown())) {
                if (player instanceof ServerPlayer p) {
                    var thrown = new net.minecraft.world.entity.projectile.arrow.ThrownTrident(p.level(), p, item.copyWithCount(1));
                    thrown.shoot(p.getLookAngle().x, p.getLookAngle().y, p.getLookAngle().z, 2.5f, 0);
                    item.shrink(1); p.level().addFreshEntity(thrown);
                }
                return InteractionResult.SUCCESS;
            }
            if (item.is(Items.TRIDENT)) return InteractionResult.PASS;
            if (riptide > 0 && player.isOnFire()) return InteractionResult.FAIL;
            if (riptide > 0) {
                double strength = 1.5 + 0.75 * (riptide - 1);
                var push = player.getLookAngle().scale(strength);
                player.push(push.x, push.y, push.z);
                if (player.onGround()) player.push(0, 0.6, 0);
                player.startAutoSpinAttack(20, 8.0f, item);
                player.hurtMarked = true;
                if (player instanceof ServerPlayer p) {
                    var sound = riptide >= 3 ? SoundEvents.TRIDENT_RIPTIDE_3 : riptide == 2 ? SoundEvents.TRIDENT_RIPTIDE_2 : SoundEvents.TRIDENT_RIPTIDE_1;
                    level.playSound(null, p.getX(), p.getY(), p.getZ(), sound.value(), SoundSource.PLAYERS, 1, 1);
                    if (item.isDamageableItem()) item.hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }
}




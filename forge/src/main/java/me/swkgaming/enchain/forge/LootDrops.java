package me.swkgaming.enchain.forge;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import java.util.ArrayList;

// Fortune and Silk Touch mob-drop bonuses.
public final class LootDrops {
    public static void apply(LivingDropsEvent event) {
        var victim = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || victim instanceof Player
            || !(victim.level() instanceof ServerLevel level)) return;
        int fortune = Effects.level(p.getMainHandItem(), "fortune");
        int silk = Effects.level(p.getMainHandItem(), "silk_touch");
        var extras = new ArrayList<ItemStack>();
        for (var drop : event.getDrops()) {
            var stack = drop.getItem();
            int extra = 0;
            for (int i = 0; i < fortune; i++) if (level.random.nextFloat() < 0.33f) extra++;
            if (extra > 0 && !stack.isEmpty())
                extras.add(stack.copyWithCount(Math.min(stack.getMaxStackSize(), stack.getCount() * extra)));
        }
        if (silk > 0 && level.random.nextFloat() < 0.1f * silk) {
            var egg = SpawnEggItem.byId(victim.getType());
            if (egg != null) extras.add(new ItemStack(egg));
        }
        for (var stack : extras)
            event.getDrops().add(new ItemEntity(level, victim.getX(), victim.getY(), victim.getZ(), stack));
    }
}

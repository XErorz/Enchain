package me.swkgaming.enchain.neoforge;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.component.DataComponents;
import java.util.List;

public final class EggMenu extends ChestMenu {
    private final List<Holder<Enchantment>> choices;
    private final int page;
    public EggMenu(int id, Inventory inv, ServerPlayer player, int page) {
        this(id, inv, player, page, player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .listElements().map(e -> (Holder<Enchantment>)e).toList(), new SimpleContainer(54));
    }
    private EggMenu(int id, Inventory inv, ServerPlayer player, int page, List<Holder<Enchantment>> choices, SimpleContainer display) {
        super(MenuType.GENERIC_9x6, id, inv, display, 6);
        this.choices = choices; this.page = page;
        for (int i = 0; i < 45 && page * 45 + i < choices.size(); i++) {
            var e = choices.get(page * 45 + i);
            var icon = new ItemStack(Items.ENCHANTED_BOOK);
            EnchantItems.set(icon, e, e.value().getMaxLevel());
            display.setItem(i, icon);
        }
        if (page > 0) display.setItem(45, named(Items.ARROW, "Previous page"));
        if ((page + 1) * 45 < choices.size()) display.setItem(53, named(Items.ARROW, "Next page"));
    }
    private static ItemStack named(Item item, String name) {
        var s = new ItemStack(item); s.set(DataComponents.CUSTOM_NAME, Component.literal(name)); return s;
    }
    public static void open(ServerPlayer p, int page) {
        p.openMenu(new SimpleMenuProvider((id, inv, player) -> new EggMenu(id, inv, p, page),
            Component.literal("Dragon Egg - Choose Enchantment")));
    }
    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (!(player instanceof ServerPlayer p)) return;
        // Put the screen back if the client tried to move an icon some other way.
        if (type != ClickType.PICKUP && type != ClickType.QUICK_MOVE) { sendAllDataToRemote(); return; }
        if (slot == 45 && page > 0) { open(p, page - 1); return; }
        if (slot == 53 && (page + 1) * 45 < choices.size()) { open(p, page + 1); return; }
        int index = page * 45 + slot;
        if (slot < 0 || slot >= 45 || index >= choices.size()) { sendAllDataToRemote(); return; }
        if (!p.getMainHandItem().is(Items.DRAGON_EGG) || p.getOffhandItem().isEmpty()) { p.closeContainer(); return; }
        var e = choices.get(index);
        EnchantItems.set(p.getOffhandItem(), e, e.value().getMaxLevel());
        p.sendSystemMessage(Component.literal("The dragon egg granted ").append(Enchantment.getFullname(e, e.value().getMaxLevel())));
        p.closeContainer();
    }
    @Override public ItemStack quickMoveStack(Player p, int slot) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player p) { return p.getMainHandItem().is(Items.DRAGON_EGG); }
}


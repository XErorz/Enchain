package me.swkgaming.enchain.neoforge;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;

public final class EnchantItems {
    private EnchantItems() {}
    public static boolean book(ItemStack s) { return s.is(Items.ENCHANTED_BOOK); }
    public static ItemEnchantments enchants(ItemStack s) {
        return s.getOrDefault(book(s) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }
    public static void set(ItemStack s, Holder<Enchantment> e, int level) {
        var m = new ItemEnchantments.Mutable(enchants(s));
        m.removeIf(h -> h.equals(e));
        if (level > 0) m.set(e, level);
        s.set(book(s) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS, m.toImmutable());
    }
}


package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** 1.7 and 1.8 item names, durability bars, and items in use in the inventory. */
public final class ItemLooks {

    private ItemLooks() {}

    public static boolean legacyRarity() { return !Setting.RARITY.value().equals("modern"); }

    public static Rarity rarity(ItemStack stack, Rarity modern) {
        if (!legacyRarity()) return modern;
        if (stack.is(Items.GOLDEN_APPLE)) return Rarity.RARE;
        if (stack.is(Items.ENCHANTED_GOLDEN_APPLE)) return Rarity.EPIC;
        if (stack.has(DataComponents.JUKEBOX_PLAYABLE)) return Rarity.RARE;
        if (!stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()) return Rarity.UNCOMMON;
        return stack.isEnchanted() ? Rarity.RARE : Rarity.COMMON;
    }

    public static boolean legacyBar(ItemStack stack) { return !Setting.DURABILITY.value().equals("modern") && stack.isDamageableItem(); }

    /** Straight from red to green, where modern walks the hue. */
    public static int barColor(ItemStack stack) {
        int green = green(stack);
        return 0xFF000000 | (255 - green) << 16 | green << 8;
    }

    /** Under the bar, 12 pixels of dark orange. */
    public static int trackColor(ItemStack stack) {
        return 0xFF000000 | (255 - green(stack)) / 4 << 16 | 64 << 8;
    }

    private static int green(ItemStack stack) {
        double worn = (double) stack.getDamageValue() / stack.getMaxDamage();
        return (int) Math.round(255 - worn * 255);
    }

    /** The bow and rod draw their pulled and cast looks only in hand. */
    public static boolean usedInInventory() { return Setting.USE_ICONS.value().equals("modern"); }
}

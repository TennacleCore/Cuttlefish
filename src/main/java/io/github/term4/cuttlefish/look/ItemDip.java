package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.world.item.ItemStack;

/** The main hand's dip by the old clients, which ignore the attack cooldown. */
public final class ItemDip {

    private ItemDip() {}

    public static boolean legacy() { return !Setting.ITEM_DIP.value().equals("modern"); }

    public static boolean dips(ItemStack shown, ItemStack next) {
        if (Setting.ITEM_DIP.value().equals("1.8")) return !ItemStack.matches(shown, next);
        if (shown.isEmpty() || next.isEmpty()) return shown.isEmpty() != next.isEmpty();
        return !shown.is(next.getItem()) || shown.getDamageValue() != next.getDamageValue();
    }

    /** The shown height a tick later. */
    public static float height(float height, boolean dips) {
        return height + Math.clamp((dips ? 0.0F : 1.0F) - height, -0.4F, 0.4F);
    }
}

package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemUseAnimation;

/** 1.7 let you dig with use held; this only shows the item in use, nothing is used. */
public final class DigUse {

    private DigUse() {}

    private static int start = -1;

    public static boolean active() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        boolean on = player != null && Setting.DIG_USE.value().equals("1.7") && client.gameMode != null
                && client.gameMode.isDestroying() && client.options.keyUse.isDown() && !player.isUsingItem()
                && oldUse(player.getMainHandItem().getUseAnimation());
        if (!on) start = -1;
        else if (start < 0) start = player.tickCount;
        return on;
    }

    public static int remaining() {
        LocalPlayer player = Minecraft.getInstance().player;
        return Math.max(1, player.getMainHandItem().getUseDuration(player) - (player.tickCount - start));
    }

    /** The use poses 1.7 had. */
    public static boolean oldUse(ItemUseAnimation animation) {
        return switch (animation) {
            case BLOCK, EAT, DRINK, BOW -> true;
            default -> false;
        };
    }
}

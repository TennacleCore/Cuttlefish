package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** 1.7's digging with use held, as a look: the use is real, the dig only swings. What gets mined stays the server's rules. */
public final class DigUse {

    private DigUse() {}

    public static boolean on() { return Setting.DIG_USE.value().equals("1.7"); }

    /** Right click while mining starts the use, either order. */
    public static boolean startsUse() {
        LocalPlayer player = Minecraft.getInstance().player;
        return on() && player != null && oldUse(player.getMainHandItem().getUseAnimation());
    }

    /** Use held and left held on a block, with no 1.7 mining from the server. */
    public static boolean hitting() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        return on() && !Rule.MINING_ITEM_USE.on() && player != null && client.level != null
                && player.isUsingItem() && client.options.keyAttack.isDown() && oldUse(player.getUseItem().getUseAnimation())
                && client.hitResult instanceof BlockHitResult hit && client.hitResult.getType() == HitResult.Type.BLOCK
                && !client.level.getBlockState(hit.getBlockPos()).isAir();
    }

    /** The use poses 1.7 had. */
    public static boolean oldUse(ItemUseAnimation animation) {
        return switch (animation) {
            case BLOCK, EAT, DRINK, BOW -> true;
            default -> false;
        };
    }
}

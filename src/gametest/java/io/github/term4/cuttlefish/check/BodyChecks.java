package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.lang.reflect.Field;
import java.util.stream.StreamSupport;

/** How bodies and the held item look, by the player's own settings. */
public final class BodyChecks extends Checks {

    @Override
    protected void run() {
        server("summon cow 2 100 3 {NoAI:1b,Silent:1b,NoGravity:1b,Tags:[\"body\"]}");
        context.waitTicks(10);

        equal("modern head turn", false, head() == 90.0F);
        set(Setting.HEAD_TURN, "1.8");
        equal("head_turn 1.8", 90.0F, head());

        equal("modern hurt tilt", 90.0F, tilt());
        set(Setting.HURT_TILT, "1.8");
        equal("hurt_tilt 1.8", 0.0F, tilt());

        equal("modern hurt tint", 3, OverlayTexture.v(true));
        set(Setting.HURT_TINT, "1.7");
        equal("hurt_tint 1.7", 6, OverlayTexture.v(true));
        equal("hurt_tint 1.7 unhurt", 10, OverlayTexture.v(false));

        equal("modern sneak pose", 4.2F, sneakingHead());
        set(Setting.SNEAK_POSE, "1.7");
        equal("sneak_pose 1.7", 1.0F, sneakingHead());

        // a worn sword, fewer stones, another item
        // modern also follows the attack cooldown, so only wear is fixed
        equal("modern item dip", "1.0", dips().split(" ")[0]);
        set(Setting.ITEM_DIP, "1.8");
        equal("item_dip 1.8", "0.6 0.6 0.6", dips());
        set(Setting.ITEM_DIP, "1.7");
        equal("item_dip 1.7", "0.6 1.0 0.6", dips());
        set(Setting.ITEM_DIP, "modern");
        equal("modern cooldown dip", true, cooldown() < 0.5F);
        set(Setting.COOLDOWN_DIP, "false");
        equal("cooldown_dip off", 1.0F, cooldown());
        set(Setting.COOLDOWN_DIP, "true");

        for (Setting setting : new Setting[] {Setting.HEAD_TURN, Setting.HURT_TILT, Setting.HURT_TINT, Setting.SNEAK_POSE, Setting.ITEM_DIP})
            set(setting, "modern");
        server("kill @e[tag=body]");
    }

    private void set(Setting setting, String value) { context.runOnClient(client -> setting.set(value)); }

    private float head() {
        return context.computeOnClient(client -> {
            LivingEntity cow = cow(client);
            cow.yHeadRot = 0;
            //? if >=26.4 {
            cow.lerpHeadTo(90.0F);
            //?} else {
            /*cow.lerpHeadTo(90.0F, 3);
            *///?}
            return cow.yHeadRot;
        });
    }

    private float tilt() {
        return context.computeOnClient(client -> {
            client.player.animateHurt(90.0F);
            return client.player.getHurtDir();
        });
    }

    private float sneakingHead() {
        return context.computeOnClient(client -> {
            HumanoidModel<HumanoidRenderState> model = new HumanoidModel<>(client.getEntityModels().bakeLayer(ModelLayers.PLAYER));
            HumanoidRenderState state = new HumanoidRenderState();
            state.isCrouching = true;
            model.setupAnim(state);
            return Math.round(model.head.y * 10) / 10.0F;
        });
    }

    private String dips() {
        return context.computeOnClient(client -> {
            ItemStack worn = new ItemStack(Items.DIAMOND_SWORD);
            worn.setDamageValue(5);
            String heights = dip(client, new ItemStack(Items.DIAMOND_SWORD), worn) + " "
                    + dip(client, new ItemStack(Items.STONE, 10), new ItemStack(Items.STONE, 5)) + " "
                    + dip(client, new ItemStack(Items.STONE, 5), new ItemStack(Items.DIRT, 5));
            client.player.getInventory().setItem(client.player.getInventory().getSelectedSlot(), ItemStack.EMPTY);
            return heights;
        });
    }

    /** The held item's height three ticks after a swing. */
    private float cooldown() {
        return context.computeOnClient(client -> {
            int slot = client.player.getInventory().getSelectedSlot();
            client.player.getInventory().setItem(slot, new ItemStack(Items.DIAMOND_SWORD));
            for (int i = 0; i < 5; i++) tickHands(client);
            client.player.resetAttackStrengthTicker();
            for (int i = 0; i < 3; i++) tickHands(client);
            float shown = Math.round(height(client) * 10) / 10.0F;
            client.player.getInventory().setItem(slot, ItemStack.EMPTY);
            return shown;
        });
    }

    private static float dip(Minecraft client, ItemStack from, ItemStack to) {
        LocalPlayer player = client.player;
        int slot = player.getInventory().getSelectedSlot();
        player.getInventory().setItem(slot, from);
        for (int i = 0; i < 5; i++) tickHands(client);
        player.getInventory().setItem(slot, to);
        tickHands(client);
        return Math.round(height(client) * 10) / 10.0F;
    }

    private static Object hands(Minecraft client) {
        //? if >=26.3 {
        return client.player.firstPersonHandsAndItems();
        //?} else {
        /*return client.gameRenderer.itemInHandRenderer;
        *///?}
    }

    private static void tickHands(Minecraft client) {
        //? if >=26.3 {
        client.player.firstPersonHandsAndItems().tick(client.player);
        //?} else {
        /*client.gameRenderer.itemInHandRenderer.tick();
        *///?}
    }

    private static float height(Minecraft client) {
        Object hands = hands(client);
        try {
            Field height = hands.getClass().getDeclaredField("mainHandHeight");
            height.setAccessible(true);
            return height.getFloat(hands);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static LivingEntity cow(Minecraft client) {
        return (LivingEntity) StreamSupport.stream(client.level.entitiesForRendering().spliterator(), false)
                .filter(entity -> entity.getType().toString().contains("cow")).findFirst().orElseThrow();
    }
}

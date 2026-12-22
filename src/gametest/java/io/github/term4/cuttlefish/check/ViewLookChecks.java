package io.github.term4.cuttlefish.check;

import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.screens.TitleScreen;
//? if >=26.4 {
import net.minecraft.client.gui.components.AbstractWidget;
//?} else {
/*import net.minecraft.client.gui.components.ImageButton;
*///?}
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import io.github.term4.cuttlefish.mixin.look.ContainerSpotAccessor;
import net.minecraft.world.inventory.Slot;
import net.minecraft.network.chat.Component;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

import java.awt.image.BufferedImage;

/** Where the camera sits, and the crosshair. */
public final class ViewLookChecks extends Checks {

    @Override
    protected void run() {
        server("clear @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -8 100 -8 8 104 8 air");
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(10);
        firstPerson();
        thirdPerson();
        crosshair();
        nameTags();
        blocking();
        server("fill -8 100 -8 8 104 8 air");
        toasts();
        chat();
        inventory();
        title();
        loading();
    }

    private void chat() {
        server("kill @e[type=item]");
        int[] modern = chatEdges("modern"), legacy = chatEdges("1.8");
        int scale = context.computeOnClient(client -> client.getWindow().getWidth() / client.getWindow().getGuiScaledWidth());
        equal("1.8's chat 2 further in", 2 * scale, legacy[0] - modern[0]);
        equal("1.8's chat 12 lower", 12 * scale, legacy[1] - modern[1]);
        context.runOnClient(client -> Setting.CHAT.set("modern"));
    }

    // the leftmost and lowest pixel a message changes
    private int[] chatEdges(String look) {
        context.runOnClient(client -> {
            Setting.CHAT.set(look);
            chat(client).clearMessages(false);
        });
        context.waitTicks(2);
        BufferedImage before = shot("view", "chat-none-" + look);
        context.runOnClient(client -> say(chat(client), Component.literal("Cuttlefish")));
        context.waitTicks(2);
        BufferedImage after = shot("view", "chat-" + look);
        context.runOnClient(client -> chat(client).clearMessages(false));
        int left = Integer.MAX_VALUE, bottom = -1;
        for (int y = after.getHeight() / 2; y < after.getHeight(); y++) {
            for (int x = 0; x < after.getWidth() / 3; x++) {
                int p = before.getRGB(x, y), q = after.getRGB(x, y);
                if (Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) + Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) + Math.abs((p & 0xFF) - (q & 0xFF)) < 24) continue;
                left = Math.min(left, x);
                bottom = Math.max(bottom, y);
            }
        }
        return new int[] {left, bottom};
    }

    // creative swaps in its own screen
    private void inventory() {
        server("gamemode survival @a");
        context.waitTicks(5);
        context.runOnClient(client -> Setting.INVENTORY.set("1.8"));
        openInventory();
        equal("1.8's crafting grid", "88,26", context.computeOnClient(client -> spot(client, 1)));
        equal("1.8's crafting result", "144,36", context.computeOnClient(client -> spot(client, 0)));
        equal("no recipe book button", 0L, context.computeOnClient(client -> bookButtons(client)));
        int centered = context.computeOnClient(client -> (client.getWindow().getGuiScaledWidth() - 176) / 2);
        equal("centered with no effects", centered, context.computeOnClient(ViewLookChecks::left));
        server("effect give @a speed 60");
        server("effect give @a haste 60 1");
        context.waitTicks(5);
        equal("moved over for effects", centered + 60, context.computeOnClient(ViewLookChecks::left));
        context.takeScreenshot("view-inventory-1.8");
        server("effect clear @a");
        context.waitTicks(5);
        equal("back once they end", centered, context.computeOnClient(ViewLookChecks::left));
        context.runOnClient(client -> Setting.INVENTORY.set("modern"));
        openInventory();
        equal("modern crafting grid", "98,18", context.computeOnClient(client -> spot(client, 1)));
        equal("a recipe book button", 1L, context.computeOnClient(client -> bookButtons(client)));
        context.setScreen(() -> null);
        server("gamemode creative @a");
    }

    private void openInventory() {
        context.setScreen(() -> null);
        context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
        context.waitForScreen(InventoryScreen.class);
        context.waitTicks(2);
    }

    private static String spot(Minecraft client, int slot) {
        Slot at = client.player.inventoryMenu.slots.get(slot);
        return at.x + "," + at.y;
    }

    private static long bookButtons(Minecraft client) {
        //? if >=26.4 {
        return screen(client).children().stream()
                .filter(child -> child instanceof AbstractWidget widget && widget.isVisible() && child.getClass().getSimpleName().equals("RecipeBookToggleButton"))
                .count();
        //?} else {
        /*return screen(client).children().stream().filter(child -> child instanceof ImageButton button && button.visible).count();
        *///?}
    }

    private static net.minecraft.client.gui.screens.Screen screen(Minecraft client) {
        //? if >=26.1 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    private static int left(Minecraft client) { return ((ContainerSpotAccessor) screen(client)).cuttlefish$left(); }

    private void title() {
        context.setScreen(TitleScreen::new);
        context.waitForScreen(TitleScreen.class);
        context.waitTicks(5);
        int modern = brightTop(shot("view", "title-modern"));
        context.runOnClient(client -> Setting.TITLE.set("1.8"));
        context.waitTicks(3);
        int legacy = brightTop(shot("view", "title-1.8"));
        context.runOnClient(client -> Setting.TITLE.set("modern"));
        context.setScreen(() -> null);
        atLeast("1.8's white wash over the top", modern + 40, legacy);
    }

    // above the logo
    private static int brightTop(BufferedImage shot) {
        long sum = 0;
        int rows = shot.getHeight() / 10;
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < shot.getWidth(); x++) {
                int rgb = shot.getRGB(x, y);
                sum += (rgb >> 16 & 0xFF) + (rgb >> 8 & 0xFF) + (rgb & 0xFF);
            }
        }
        return (int) (sum / (3L * rows * shot.getWidth()));
    }

    private void toasts() {
        equal("a modern tutorial toast", true, shown());
        context.runOnClient(client -> Setting.TOASTS.set("1.8"));
        equal("no 1.8 tutorial toast", false, shown());
        context.runOnClient(client -> Setting.TOASTS.set("modern"));
    }

    private boolean shown() {
        context.runOnClient(client -> toasts(client).addToast(new TutorialToast(client.font,
                TutorialToast.Icons.MOUSE, Component.literal("Cuttlefish"), null, false)));
        context.waitTicks(3);
        boolean shown = context.computeOnClient(client -> toasts(client).getToast(TutorialToast.class, Toast.NO_TOKEN) != null);
        context.runOnClient(client -> toasts(client).clear());
        return shown;
    }

    private void loading() {
        context.runOnClient(client -> {
            Setting.LOADING.set("1.8");
            client.reloadResourcePacks();
        });
        context.waitTicks(15);
        if (context.computeOnClient(client -> overlay(client) != null)) {
            BufferedImage shot = shot("view", "loading-1.8");
            int white = 0, red = 0;
            for (int x = 0; x < shot.getWidth(); x++) {
                for (int y = 0; y < shot.getHeight(); y++) {
                    int rgb = shot.getRGB(x, y) & 0xFFFFFF;
                    if (rgb == 0xFFFFFF) white++;
                    else if ((rgb >> 16 & 0xFF) > 180 && (rgb >> 8 & 0xFF) < 120 && (rgb & 0xFF) < 120) red++;
                }
            }
            atLeast("a white 1.8 loading screen", shot.getWidth() * shot.getHeight() / 2, white);
            atLeast("a red 1.8 logo", 200, red);
        } else fail("the reload showed no loading screen");
        context.waitFor(client -> overlay(client) == null);
        context.runOnClient(client -> Setting.LOADING.set("modern"));
    }

    private void firstPerson() {
        near("modern camera at the eyes", 0, behindEyes());
        context.runOnClient(client -> Setting.CAMERA.set("1.8"));
        near("1.8 camera behind the eyes", 0.1, behindEyes());
        context.runOnClient(client -> Setting.CAMERA.set("modern"));
    }

    private double behindEyes() {
        context.waitTicks(2);
        return context.computeOnClient(client -> camera(client).distanceTo(client.player.getEyePosition()));
    }

    // a glass pane wall two blocks behind; modern's camera looks through glass
    private void thirdPerson() {
        server("fill -2 100 -2 2 102 -2 glass");
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        if (behindEyes() < 3.5) fail("modern third person stopped at glass");
        context.runOnClient(client -> Setting.CAMERA.set("1.8"));
        if (behindEyes() > 2.5) fail("1.8 third person went through glass");
        context.runOnClient(client -> Setting.CAMERA.set("modern"));
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        server("fill -2 100 -2 2 102 -2 air");
    }

    private void crosshair() {
        context.waitTicks(5);
        BufferedImage modern = shot("view", "crosshair-modern");
        context.runOnClient(client -> Setting.CROSSHAIR.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 crosshair a pixel lower", 10, changed(modern, shot("view", "crosshair-1.8")));
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        context.waitTicks(5);
        BufferedImage legacy = shot("view", "crosshair-third-1.8");
        context.runOnClient(client -> Setting.CROSSHAIR.set("modern"));
        context.waitTicks(1);
        atLeast("1.8 crosshair in third person", 10, changed(legacy, shot("view", "crosshair-third-modern")));
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }

    // the body facing the camera, sword raised, for each held item look
    private void blocking() {
        server("item replace entity @a hotbar.0 with diamond_sword[blocks_attacks={}]");
        server("tp @a 0.5 100 0.5 0 0");
        context.runOnClient(client -> {
            client.player.getInventory().setSelectedSlot(0);
            client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        });
        context.getInput().holdKey(o -> o.keyUse);
        context.waitTicks(5);
        equal("blocking", true, context.computeOnClient(client -> client.player.isBlocking()));
        BufferedImage modern = shot("view", "blocking-modern");
        for (String look : new String[] {"1.8", "1.7"}) {
            context.runOnClient(client -> Setting.HELD_ITEM.set(look));
            context.waitTicks(2);
            atLeast(look + " blocking sword", 50, changed(modern, shot("view", "blocking-" + look)));
        }
        context.getInput().releaseKey(o -> o.keyUse);
        context.runOnClient(client -> {
            Setting.HELD_ITEM.set("modern");
            client.options.setCameraType(CameraType.FIRST_PERSON);
        });
        server("clear @a");
    }

    private void nameTags() {
        server("summon armor_stand 0.5 100 4.5 {CustomName:'Cuttlefish',CustomNameVisible:1b,Invisible:1b,NoGravity:1b}");
        context.waitTicks(10);
        BufferedImage modern = shot("view", "tag-modern");
        context.runOnClient(client -> Setting.NAME_TAGS.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 name tag", 50, changed(modern, shot("view", "tag-1.8")));
        server("fill -3 99 7 3 104 7 light_blue_stained_glass");
        context.waitTicks(5);
        shot("view", "tag-1.8-over-glass");
        context.runOnClient(client -> Setting.NAME_TAGS.set("modern"));
        context.waitTicks(1);
        shot("view", "tag-modern-over-glass");
        server("fill -3 99 7 3 104 7 air");
        //? if >=26.3 {
        equal("modern tag box after everything", false, seeThroughEmpty());
        context.runOnClient(client -> Setting.NAME_TAGS.set("1.8"));
        equal("1.8 tag box with the bodies", true, seeThroughEmpty());
        context.runOnClient(client -> Setting.NAME_TAGS.set("modern"));
        //?}
        server("kill @e[type=armor_stand]");
    }

    //? if >=26.3 {
    private boolean seeThroughEmpty() {
        return context.computeOnClient(client -> {
            var tags = new net.minecraft.client.renderer.SubmitNodeCollection(false, new net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase());
            tags.submitNameTag(new com.mojang.blaze3d.vertex.PoseStack(), net.minecraft.world.phys.Vec3.ZERO, 0, Component.literal("Cuttlefish"), true, 0xF000F0,
                    new net.minecraft.client.renderer.state.level.CameraRenderState());
            return tags.seeThrough.isEmpty();
        });
    }
    //?}

    //? if >=26.2 {
    private static net.minecraft.client.gui.components.toasts.ToastManager toasts(Minecraft client) { return client.gui.toastManager(); }

    private static net.minecraft.client.gui.components.ChatComponent chat(Minecraft client) { return client.gui.hud.getChat(); }

    private static void say(net.minecraft.client.gui.components.ChatComponent chat, Component line) { chat.addClientSystemMessage(line); }

    private static net.minecraft.client.gui.screens.Overlay overlay(Minecraft client) { return client.gui.overlay(); }
    //?} else {
    /*private static net.minecraft.client.gui.components.toasts.ToastManager toasts(Minecraft client) { return client.getToastManager(); }

    private static net.minecraft.client.gui.components.ChatComponent chat(Minecraft client) { return client.gui.getChat(); }

    private static void say(net.minecraft.client.gui.components.ChatComponent chat, Component line) { chat.addMessage(line); }

    private static net.minecraft.client.gui.screens.Overlay overlay(Minecraft client) { return client.getOverlay(); }
    *///?}

    private static net.minecraft.world.phys.Vec3 camera(Minecraft client) {
        //? if >=26.2 {
        return client.gameRenderer.mainCamera().position();
        //?} else {
        /*return client.gameRenderer.getMainCamera().position();
        *///?}
    }
}

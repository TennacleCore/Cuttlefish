package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.screen.RulesEntry;
import io.github.term4.cuttlefish.screen.RulesScreen;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
//? if >=26.4 {
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.resources.ResourceKey;
//?}

import java.util.stream.Stream;

/** The player's side: the settings screen and the F3 entry. */
public final class ScreenChecks extends Checks {

    @Override
    protected void run() {
        context.runOnClient(client -> client.player.connection.sendCommand("cuttlefish settings"));
        context.waitTicks(5);
        equal("the command opens YACL's screen", "YACLScreen", context.computeOnClient(client -> screen(client).getClass().getSimpleName()));
        context.takeScreenshot("settings-yacl");
        context.setScreen(() -> new SettingsScreen(null));
        context.waitForScreen(SettingsScreen.class);
        context.takeScreenshot("settings-main");
        equal("mechanics switch up front", count(Setting.Group.MECHANICS), context.computeOnClient(client -> buttons(screen(client)).count()));
        for (Setting.Group group : Setting.Group.values()) {
            if (group == Setting.Group.MECHANICS) continue;
            context.setScreen(() -> new SettingsScreen(null, group));
            context.waitForScreen(SettingsScreen.class);
            context.takeScreenshot("settings-" + group.name().toLowerCase(java.util.Locale.ROOT));
            equal(group + " page", count(group), context.computeOnClient(client -> buttons(screen(client)).count() + sliders(screen(client)).count()));
        }
        context.setScreen(() -> new SettingsScreen(null, Setting.Group.CAMERA));
        context.waitForScreen(SettingsScreen.class);
        cycle(0);
        equal("a click on the sneak camera", "modern", Setting.SNEAK_CAMERA.value());
        context.runOnClient(client -> Setting.SNEAK_CAMERA.set("server"));

        context.setScreen(() -> new RulesScreen(null));
        context.waitForScreen(RulesScreen.class);
        context.takeScreenshot("rules-none");
        rules(Rule.ids().toArray(String[]::new));
        context.waitTicks(3);
        equal("the rules page follows the rules", true, context.computeOnClient(client -> screen(client) instanceof RulesScreen));
        atLeast("every rule listed, grayed out", Rule.values().length, context.computeOnClient(client -> (int) locked(screen(client)).count()));
        context.takeScreenshot("rules-all");

        context.setScreen(() -> null);
        context.runOnClient(client -> client.debugEntries.setStatus(entry(), DebugScreenEntryStatus.ALWAYS_ON));
        context.waitTicks(3);
        context.takeScreenshot("rules-entry");
        context.runOnClient(client -> client.debugEntries.setStatus(entry(), DebugScreenEntryStatus.NEVER));
    }

    //? if >=26.4 {
    private static ResourceKey<DebugScreenEntry> entry() { return ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, RulesEntry.ID); }
    //?} else {
    /*private static net.minecraft.resources.Identifier entry() { return RulesEntry.ID; }
    *///?}

    private static long count(Setting.Group group) { return Stream.of(Setting.values()).filter(setting -> setting.group() == group).count(); }

    private void cycle(int button) {
        context.runOnClient(client -> {
            CycleButton<?> clicked = buttons(screen(client)).skip(button).findFirst().orElseThrow();
            clicked.mouseScrolled(0, 0, 0, -1);
        });
    }

    public static Screen screen(Minecraft client) {
        //? if >=26.1 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    private static Stream<AbstractSliderButton> sliders(GuiEventListener from) {
        if (from instanceof AbstractSliderButton slider) return Stream.of(slider);
        return from instanceof ContainerEventHandler box ? box.children().stream().flatMap(ScreenChecks::sliders) : Stream.empty();
    }

    private static Stream<net.minecraft.client.gui.components.Button> locked(GuiEventListener from) {
        if (from instanceof net.minecraft.client.gui.components.Button button) return button.active ? Stream.empty() : Stream.of(button);
        return from instanceof ContainerEventHandler box ? box.children().stream().flatMap(ScreenChecks::locked) : Stream.empty();
    }

    public static Stream<CycleButton<?>> buttons(GuiEventListener from) {
        if (from instanceof CycleButton<?> button) return Stream.of(button);
        return from instanceof ContainerEventHandler box ? box.children().stream().flatMap(ScreenChecks::buttons) : Stream.empty();
    }
}

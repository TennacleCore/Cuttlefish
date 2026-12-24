package io.github.term4.cuttlefish.screen;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.term4.cuttlefish.Cuttlefish;
import net.minecraft.resources.Identifier;
import net.minecraft.client.KeyMapping;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}

/** Unbound until the player picks a key in Controls. */
public final class SettingsKey {

    private SettingsKey() {}

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Cuttlefish.ID, "main"));
        KeyMapping key = new KeyMapping("key.cuttlefish.settings", InputConstants.UNKNOWN.getValue(), category);
        //? if >=26.1 {
        KeyMappingHelper.registerKeyMapping(key);
        //?} else {
        /*KeyBindingHelper.registerKeyBinding(key);
        *///?}
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            //? if >=26.1 {
            while (key.consumeClick()) SettingsScreen.open(Screens.settings(client.gui.screen()));
            //?} else {
            /*while (key.consumeClick()) SettingsScreen.open(Screens.settings(client.screen));
            *///?}
        });
    }
}

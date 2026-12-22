package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.DebugCrosshair;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.4 {
import net.minecraft.resources.ResourceKey;
//?} else {
/*import net.minecraft.resources.Identifier;
*///?}

/** Off for 1.7 and 1.8, whose crosshair the hud draws instead. */
@Mixin(DebugScreenEntryList.class)
abstract class DebugGizmoMixin {

    //? if >=26.4 {
    @ModifyReturnValue(method = "isCurrentlyEnabled", at = @At("RETURN"))
    private boolean cuttlefish$gizmo(boolean on, @Local(argsOnly = true) ResourceKey<?> entry) {
    //?} else {
    /*@ModifyReturnValue(method = "isCurrentlyEnabled", at = @At("RETURN"))
    private boolean cuttlefish$gizmo(boolean on, @Local(argsOnly = true) Identifier entry) {
    *///?}
        if (Setting.DEBUG_SCREEN.value().equals("modern") || !entry.equals(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR)) return on;
        DebugCrosshair.shown = on;
        return false;
    }
}

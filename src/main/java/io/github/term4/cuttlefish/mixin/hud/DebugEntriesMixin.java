package io.github.term4.cuttlefish.mixin.hud;

import io.github.term4.cuttlefish.screen.RulesEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
//? if >=26.4 {
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
//?} else {
/*import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Shadow;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenEntries.class)
abstract class DebugEntriesMixin {

    //? if >=26.4 {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void cuttlefish$rules(WritableRegistry<DebugScreenEntry> registry, CallbackInfo ci) {
        Registry.register(registry, RulesEntry.ID, new RulesEntry());
    }
    //?} else {
    /*@Shadow
    private static Identifier register(Identifier id, DebugScreenEntry entry) { throw new AssertionError(); }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void cuttlefish$rules(CallbackInfo ci) { register(RulesEntry.ID, new RulesEntry()); }
    *///?}
}

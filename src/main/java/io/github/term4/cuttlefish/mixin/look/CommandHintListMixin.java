package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.client.gui.components.CommandSuggestions$SuggestionsList")
abstract class CommandHintListMixin {

    @ModifyArg(method = "select", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setSuggestion(Ljava/lang/String;)V"))
    private @Nullable String cuttlefish$preview(@Nullable String suffix) { return Setting.COMMAND_HINTS.value().equals("1.8") ? null : suffix; }
}

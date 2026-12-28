package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.2 {
import org.objectweb.asm.Opcodes;
//?}

/** {@link Setting#BLOCK_UPDATES}: 1.8 is Fully Blocking, whatever the Chunk Builder option says. */
@Mixin(LevelRenderer.class)
abstract class BlockUpdatesMixin {

    @Unique
    private static PrioritizeChunkUpdates cuttlefish$chosen(PrioritizeChunkUpdates chosen) {
        return Setting.BLOCK_UPDATES.value().equals("1.8") ? PrioritizeChunkUpdates.NEARBY : chosen;
    }

    //? if >=26.2 {
    @ModifyExpressionValue(method = "compileSections", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;prioritizeChunkUpdates:Lnet/minecraft/client/PrioritizeChunkUpdates;"))
    private PrioritizeChunkUpdates cuttlefish$legacy(PrioritizeChunkUpdates chosen) { return cuttlefish$chosen(chosen); }
    //?} else {
    /*@ModifyExpressionValue(method = "compileSections", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
    private Object cuttlefish$legacy(Object value) { return value instanceof PrioritizeChunkUpdates chosen ? cuttlefish$chosen(chosen) : value; }
    *///?}
}

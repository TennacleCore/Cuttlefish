package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.renderer.RenderBuffers;
import org.spongepowered.asm.mixin.Mixin;
//? if <26.2 {
/*import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import io.github.term4.cuttlefish.look.Glint;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import java.util.SequencedMap;
*///?}

/** Before 26.2 the glint passes need buffers of their own, drawn after the items they cover. */
@Mixin(RenderBuffers.class)
abstract class GlintBuffersMixin {

    //? if <26.2 {
    /*@ModifyArg(method = "<init>", index = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/renderer/MultiBufferSource;immediateWithBuffers(Ljava/util/SequencedMap;Lcom/mojang/blaze3d/vertex/ByteBufferBuilder;)Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"))
    private SequencedMap<RenderType, ByteBufferBuilder> cuttlefish$glints(SequencedMap<RenderType, ByteBufferBuilder> fixed) {
        for (RenderType type : Glint.types()) fixed.put(type, new ByteBufferBuilder(type.bufferSize()));
        return fixed;
    }
    *///?}
}

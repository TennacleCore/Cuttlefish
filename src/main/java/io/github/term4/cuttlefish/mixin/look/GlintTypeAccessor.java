package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RenderType.class)
public interface GlintTypeAccessor {

    @Invoker("create")
    static RenderType create(String name, RenderSetup setup) { throw new AssertionError(); }
}

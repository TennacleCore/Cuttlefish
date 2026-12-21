package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.FlatHead;
import io.github.term4.cuttlefish.look.HeldShape;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.class)
abstract class HeldShapeMixin implements HeldShape.Holder {

    @Unique private HeldShape shape = HeldShape.NONE;
    @Unique private int flat;

    @Override
    public HeldShape cuttlefish$shape() { return shape; }

    @Override
    public void cuttlefish$shape(HeldShape shape) { this.shape = shape; }

    @Override
    public int cuttlefish$flat() { return flat; }

    @Override
    public void cuttlefish$flat(int height) { flat = height; }

    @Inject(method = "clear", at = @At("TAIL"))
    private void cuttlefish$clear(CallbackInfo ci) {
        shape = HeldShape.NONE;
        flat = 0;
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private void cuttlefish$flatOn(CallbackInfo ci) { FlatHead.drawing = flat; }

    @Inject(method = "submit", at = @At("TAIL"))
    private void cuttlefish$flatOff(CallbackInfo ci) { FlatHead.drawing = 0; }
}

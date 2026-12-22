package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
abstract class OwnSneakMixin {

    // 1.7 and 1.8 RenderPlayer skipped the 2-pixel sneak drop for EntityPlayerSP
    @ModifyReturnValue(method = "getRenderOffset(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"))
    private Vec3 cuttlefish$own(Vec3 offset, AvatarRenderState state) {
        if (!state.isCrouching || !Setting.OWN_SNEAK.value().equals("1.8")) return offset;
        var player = Minecraft.getInstance().player;
        if (player == null || state.id != player.getId()) return offset;
        return offset.add(0, state.scale * 2 / 16, 0);
    }
}

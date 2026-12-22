package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** F3 + B: 1.8 drew the box, the eye line and a plain look line; 1.7 the box alone. */
@Mixin(EntityHitboxDebugRenderer.class)
abstract class HitboxMixin {

    private static final String SHOW = "showHitboxes";
    private static final String CUBOID = "Lnet/minecraft/gizmos/Gizmos;cuboid(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/gizmos/GizmoStyle;)Lnet/minecraft/gizmos/GizmoProperties;";
    private static final String POINT = "Lnet/minecraft/gizmos/Gizmos;point(Lnet/minecraft/world/phys/Vec3;IF)Lnet/minecraft/gizmos/GizmoProperties;";
    private static final String ARROW = "Lnet/minecraft/gizmos/Gizmos;arrow(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)Lnet/minecraft/gizmos/GizmoProperties;";

    private static boolean modern() { return Setting.HITBOXES.value().equals("modern"); }

    @WrapOperation(method = SHOW, at = @At(value = "INVOKE", target = POINT))
    private GizmoProperties cuttlefish$feet(Vec3 at, int color, float size, Operation<GizmoProperties> original) {
        return modern() ? original.call(at, color, size) : null;
    }

    // the riding spot and the dragon's parts; a 1.8 client never rendered the parts
    @WrapOperation(method = SHOW, at = {@At(value = "INVOKE", target = CUBOID, ordinal = 1), @At(value = "INVOKE", target = CUBOID, ordinal = 3)})
    private GizmoProperties cuttlefish$extra(AABB box, GizmoStyle style, Operation<GizmoProperties> original) {
        return modern() ? original.call(box, style) : null;
    }

    @WrapOperation(method = SHOW, at = @At(value = "INVOKE", target = CUBOID, ordinal = 2))
    private GizmoProperties cuttlefish$eye(AABB box, GizmoStyle style, Operation<GizmoProperties> original) {
        return Setting.HITBOXES.value().equals("1.7") ? null : original.call(box, style);
    }

    @WrapOperation(method = SHOW, at = @At(value = "INVOKE", target = ARROW, ordinal = 0))
    private GizmoProperties cuttlefish$look(Vec3 from, Vec3 to, int color, Operation<GizmoProperties> original) {
        return switch (Setting.HITBOXES.value()) {
            case "1.8" -> Gizmos.line(from, to, color);
            case "1.7" -> null;
            default -> original.call(from, to, color);
        };
    }

    @WrapOperation(method = SHOW, at = @At(value = "INVOKE", target = ARROW, ordinal = 1))
    private GizmoProperties cuttlefish$motion(Vec3 from, Vec3 to, int color, Operation<GizmoProperties> original) {
        return modern() ? original.call(from, to, color) : null;
    }
}

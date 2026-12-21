package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;
//? if >=26.2 {
import net.minecraft.client.resources.model.cuboid.ItemTransform;
//?} else {
/*import net.minecraft.client.renderer.block.model.ItemTransform;
*///?}

/**
 * 1.7's head items: flat, like any generated item. Its own pictures are Mojang's, so the head's face from its skin
 * stands in, a pixel thick.
 */
public final class FlatHead {

    private FlatHead() {}

    /** The skin's height while a flat head item draws, else 0. */
    public static int drawing;

    private static final float BACK = 7.5F / 16, FRONT = 8.5F / 16, LIFT = 0.001F;

    public static final Supplier<Vector3fc[]> EXTENTS = () -> new Vector3fc[] {
            new Vector3f(0, 0, BACK), new Vector3f(1, 1, FRONT)};

    /** The skull texture's height, or 0 to keep the head round. */
    public static int height(ItemStack item, ItemDisplayContext context) {
        if (context == ItemDisplayContext.ON_SHELF || HeldShape.of(item) != HeldShape.HEAD) return 0;
        SkullBlock.Type type = ((AbstractSkullBlock) ((BlockItem) item.getItem()).getBlock()).getType();
        return type == SkullBlock.Types.ZOMBIE || type == SkullBlock.Types.PLAYER ? 64 : 32;
    }

    // modern's item/generated
    public static @Nullable ItemTransform generated(ItemDisplayContext context) {
        return switch (context) {
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> transform(0, 0, 0, 0, 3, 1, 0.55F);
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> transform(0, -90, 25, 1.13F, 3.2F, 1.13F, 0.68F);
            case GROUND -> transform(0, 0, 0, 0, 2, 0, 0.5F);
            case HEAD -> transform(0, 180, 0, 0, 13, 7, 1);
            case FIXED -> transform(0, 180, 0, 0, 0, 0, 1);
            default -> null;
        };
    }

    private static ItemTransform transform(float rx, float ry, float rz, float x, float y, float z, float scale) {
        return new ItemTransform(new Vector3f(rx, ry, rz), new Vector3f(x, y, z).div(16), new Vector3f(scale));
    }

    /** The face, its edge pixels as the sides, and for humanoid skins the hat layer over it. */
    public static void draw(PoseStack.Pose pose, VertexConsumer out, int light, int height) {
        float h = height;
        face(pose, out, light, 8, 8, h, FRONT, 1);
        face(pose, out, light, 8, 8, h, BACK, -1);
        // top, bottom, left, right edges take the face's outer rows and columns
        side(pose, out, light, 0, 1, 1, 1, 0, 1, 8, 8, 16, 9, h);
        side(pose, out, light, 0, 0, 1, 0, 0, -1, 8, 15, 16, 16, h);
        side(pose, out, light, 0, 0, 0, 1, -1, 0, 8, 16, 9, 8, h);
        side(pose, out, light, 1, 0, 1, 1, 1, 0, 15, 16, 16, 8, h);
        if (height == 64) {
            face(pose, out, light, 40, 8, h, FRONT + LIFT, 1);
            face(pose, out, light, 40, 8, h, BACK - LIFT, -1);
        }
    }

    private static void face(PoseStack.Pose pose, VertexConsumer out, int light, float u, float v, float h, float z, int facing) {
        float u0 = u / 64, u1 = (u + 8) / 64, v0 = v / h, v1 = (v + 8) / h;
        if (facing > 0) {
            vertex(pose, out, light, 0, 0, z, u0, v1, 0, 0, 1);
            vertex(pose, out, light, 1, 0, z, u1, v1, 0, 0, 1);
            vertex(pose, out, light, 1, 1, z, u1, v0, 0, 0, 1);
            vertex(pose, out, light, 0, 1, z, u0, v0, 0, 0, 1);
        } else {
            vertex(pose, out, light, 0, 1, z, u0, v0, 0, 0, -1);
            vertex(pose, out, light, 1, 1, z, u1, v0, 0, 0, -1);
            vertex(pose, out, light, 1, 0, z, u1, v1, 0, 0, -1);
            vertex(pose, out, light, 0, 0, z, u0, v1, 0, 0, -1);
        }
    }

    /** A pixel-deep strip from (x0, y0) to (x1, y1), facing (nx, ny); the texture runs (u0, v0) to (u1, v1) along it. */
    private static void side(PoseStack.Pose pose, VertexConsumer out, int light, float x0, float y0, float x1, float y1,
                             float nx, float ny, float u0, float v0, float u1, float v1, float h) {
        float a = u0 / 64, b = u1 / 64, c = v0 / h, d = v1 / h;
        // counterclockwise seen from outside: the run crossed with the depth points out
        boolean along = (y1 - y0) * nx - (x1 - x0) * ny < 0;
        float za = along ? FRONT : BACK, zb = along ? BACK : FRONT;
        vertex(pose, out, light, x0, y0, za, a, c, nx, ny, 0);
        vertex(pose, out, light, x1, y1, za, b, d, nx, ny, 0);
        vertex(pose, out, light, x1, y1, zb, b, d, nx, ny, 0);
        vertex(pose, out, light, x0, y0, zb, a, c, nx, ny, 0);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int light, float x, float y, float z, float u, float v,
                               float nx, float ny, float nz) {
        out.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }
}

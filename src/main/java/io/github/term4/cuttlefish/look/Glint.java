package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.mixin.look.GlintTypeAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
//? if >=26.4 {
import net.minecraft.client.renderer.pipeline.RenderPipelines;
//?} else {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
//? if >=26.2 {
import net.minecraft.client.resources.model.geometry.BakedQuad;
//?} else {
/*import net.minecraft.client.renderer.block.model.BakedQuad;
*///?}

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** 1.7 and 1.8 draw the glint twice, each pass on its own slant and drift. */
public final class Glint {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/misc/enchanted_glint_item.png");

    // 1.8's tint against the modern texture's mean square, per channel; armor and 1.7 run at 0.76 of it
    private static final Vector4f BRIGHT = new Vector4f(0.737F, 0.764F, 0.731F, 1F);
    private static final Vector4f DIM = new Vector4f(0.56F, 0.581F, 0.555F, 1F);
    // 1.7's slot pass adds where the others square
    private static final Vector4f SLOT = new Vector4f(1.39F, 2.04F, 1.09F, 1F);

    private static final RenderType[] ITEM = {type("item_0", () -> item(0), false), type("item_1", () -> item(1), false)};
    private static final RenderType[] GUI = {type("gui_0", () -> gui(0), false), type("gui_1", () -> gui(1), false)};
    private static final RenderType[] ARMOR = {type("armor_0", () -> armor(0), true), type("armor_1", () -> armor(1), true)};

    private Glint() {}

    public static boolean legacy() { return !Setting.GLINT.value().equals("modern"); }

    private static boolean seven() { return Setting.GLINT.value().equals("1.7"); }

    public static List<RenderType> types() { return List.of(ITEM[0], ITEM[1], GUI[0], GUI[1], ARMOR[0], ARMOR[1]); }

    public static RenderType[] armor() { return ARMOR; }

    public static @Nullable Vector4f color(RenderType type) {
        if (type == ARMOR[0] || type == ARMOR[1]) return DIM;
        if (type == GUI[0] || type == GUI[1]) return seven() ? SLOT : BRIGHT;
        if (type == ITEM[0] || type == ITEM[1]) return seven() ? DIM : BRIGHT;
        return null;
    }

    /** Both passes over the quads, after the item itself. */
    public static void items(Function<RenderType, VertexConsumer> buffers, PoseStack.Pose pose, List<BakedQuad> quads, ItemDisplayContext context) {
        for (RenderType type : context == ItemDisplayContext.GUI ? GUI : ITEM) {
            VertexConsumer out = buffers.apply(type);
            for (BakedQuad quad : quads) quad(out, pose, quad);
        }
    }

    // 1.8 reads the atlas UVs, so each sprite starts somewhere else; 1.7 spans the sprite from 0 to 1
    private static void quad(VertexConsumer out, PoseStack.Pose pose, BakedQuad quad) {
        //? if >=26.2 {
        TextureAtlasSprite sprite = quad.materialInfo().sprite();
        //?} else {
        /*TextureAtlasSprite sprite = quad.sprite();
        *///?}
        float width = sprite.getU1() - sprite.getU0();
        float height = sprite.getV1() - sprite.getV0();
        float u0 = seven() ? sprite.getU0() : 0;
        float v0 = seven() ? sprite.getV0() : 0;
        for (int i = 0; i < 4; i++) {
            long uv = quad.packedUV(i);
            Vector3fc at = quad.position(i);
            out.addVertex(pose, at.x(), at.y(), at.z()).setUv((UVPair.unpackU(uv) - u0) / width, (UVPair.unpackV(uv) - v0) / height);
        }
    }

    // the modern speed option, at its default 1.8's own clock
    private static long millis() {
        return (long) (Util.getMillis() * Minecraft.getInstance().options.glintSpeed().get() * 2);
    }

    private static float drift(int pass) {
        long t = millis();
        return pass == 0 ? (t % 3000) / 3000F : -(t % 4873) / 4873F;
    }

    private static float slant(int pass) { return (float) Math.toRadians(pass == 0 ? -50 : 10); }

    private static Matrix4f item(int pass) {
        if (seven()) {
            // 1.7 maps the glint mirrored across the item
            return new Matrix4f().scale(0.125F).translate(8 * drift(pass), 0, 0).rotateZ(slant(pass)).translate(1, 0, 0).scale(-1, 1, 1);
        }
        // a 16 pixel sprite on 1.8's 512 wide atlas
        return new Matrix4f().scale(8).translate(drift(pass) / 8, 0, 0).rotateZ(slant(pass)).scale(1 / 32F);
    }

    // 1.7 stripes a 20 pixel square around the slot's item, sheared 4 or -1 pixels across per pixel down
    private static Matrix4f gui(int pass) {
        if (!seven()) return item(pass);
        int period = 3000 + pass * 1873;
        float scroll = (millis() % period) / (float) period * 256;
        float shear = pass == 0 ? 4 : -1;
        return new Matrix4f()
                .m00(16 / 256F).m10(16 * shear / 256F).m30((scroll + 2 + 2 * shear) / 256F)
                .m11(16 / 256F).m31(2 / 256F);
    }

    private static Matrix4f armor(int pass) {
        float ticks = millis() / 50F;
        return new Matrix4f().scale(1 / 3F).rotateZ((float) Math.toRadians(30 - pass * 60)).translate(0, ticks * (0.001F + pass * 0.003F) * 20, 0);
    }

    private static RenderType type(String name, Supplier<Matrix4f> matrix, boolean armor) {
        //? if >=26.4 {
        RenderSetup.RenderSetupBuilder setup = RenderSetup.nonOitBuilder(RenderPipelines.GLINT);
        //?} else {
        /*RenderSetup.RenderSetupBuilder setup = RenderSetup.builder(RenderPipelines.GLINT);
        *///?}
        setup.withTexture("Sampler0", TEXTURE).setTextureTransform(new TextureTransform(Cuttlefish.ID + "_glint_" + name, matrix));
        if (armor) setup.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING);
        //? if >=26.3
        setup.withForcedSolidModelPhase();
        return GlintTypeAccessor.create(Cuttlefish.ID + "_glint_" + name, setup.createRenderSetup());
    }
}

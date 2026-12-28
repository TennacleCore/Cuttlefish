package io.github.term4.cuttlefish.screen.ui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
*///?} else if >=26.1 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
*///?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
*///?}

/** One shape's rectangles as one element: each GUI element costs microseconds to place, and a rounded box is dozens of rows. */
final class Quads implements GuiElementRenderState {

    private final Matrix3x2f pose;
    private final @Nullable ScreenRectangle scissor;
    private int[] rects = new int[5 * 16];
    private int count;
    private int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
    private @Nullable ScreenRectangle bounds;

    Quads(Matrix3x2fc pose, @Nullable ScreenRectangle scissor) {
        this.pose = new Matrix3x2f(pose);
        this.scissor = scissor;
    }

    void add(int x0, int y0, int x1, int y1, int color) {
        if (x0 >= x1 || y0 >= y1 || color >>> 24 == 0) return;
        if (count * 5 == rects.length) rects = java.util.Arrays.copyOf(rects, rects.length * 2);
        int i = count++ * 5;
        rects[i] = x0;
        rects[i + 1] = y0;
        rects[i + 2] = x1;
        rects[i + 3] = y1;
        rects[i + 4] = color;
        minX = Math.min(minX, x0);
        minY = Math.min(minY, y0);
        maxX = Math.max(maxX, x1);
        maxY = Math.max(maxY, y1);
    }

    boolean empty() { return count == 0; }

    /** Done adding: its bounds, which placing reads. */
    Quads close() {
        ScreenRectangle box = new ScreenRectangle(minX, minY, maxX - minX, maxY - minY).transformMaxBounds(pose);
        bounds = scissor != null ? scissor.intersection(box) : box;
        return this;
    }

    @Override
    public void buildVertices(VertexConsumer out) {
        for (int i = 0; i < count * 5; i += 5) {
            int x0 = rects[i], y0 = rects[i + 1], x1 = rects[i + 2], y1 = rects[i + 3], color = rects[i + 4];
            out.addVertexWith2DPose(pose, x0, y0).setColor(color);
            out.addVertexWith2DPose(pose, x0, y1).setColor(color);
            out.addVertexWith2DPose(pose, x1, y1).setColor(color);
            out.addVertexWith2DPose(pose, x1, y0).setColor(color);
        }
    }

    //? if >=26.4 {
    @Override
    public GuiPipeline pipeline() { return GuiPipeline.DEFAULT; }
    //?} else {
    /*@Override
    public RenderPipeline pipeline() { return RenderPipelines.GUI; }
    *///?}

    @Override
    public TextureSetup textureSetup() { return TextureSetup.noTexture(); }

    @Override
    public @Nullable ScreenRectangle scissorArea() { return scissor; }

    @Override
    public @Nullable ScreenRectangle bounds() { return bounds; }
}

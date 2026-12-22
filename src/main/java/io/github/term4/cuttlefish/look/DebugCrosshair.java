package io.github.term4.cuttlefish.look;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** 1.8's F3 axes: one-pixel lines from 0.1 in front of the eye, drawn flat here from the same projection. */
public final class DebugCrosshair {

    /** Whether the game would show its own 3D crosshair this frame. */
    public static volatile boolean shown;

    private static final double NEAR = 0.1;

    public interface Plot { void at(int x, int y, int color); }

    private DebugCrosshair() {}

    /** In window pixels. */
    public static void draw(Plot plot) {
        Minecraft client = Minecraft.getInstance();
        Entity eye = client.getCameraEntity();
        if (eye == null) return;
        int width = client.getWindow().getWidth(), height = client.getWindow().getHeight();
        double focal = height / 2.0 / Math.tan(Math.toRadians(client.options.fov().get()) / 2);
        double yaw = Math.toRadians(eye.getYRot()), pitch = Math.toRadians(eye.getXRot());
        double[] right = {-Math.cos(yaw), 0, -Math.sin(yaw)};
        double[] up = {-Math.sin(yaw) * Math.sin(pitch), Math.cos(pitch), Math.cos(yaw) * Math.sin(pitch)};
        double[] forward = {-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)};
        axis(plot, width, height, focal, right, up, forward, new double[]{0.005, 0, 0}, 0xFFFF0000);
        axis(plot, width, height, focal, right, up, forward, new double[]{0, 0, 0.005}, 0xFF0000FF);
        axis(plot, width, height, focal, right, up, forward, new double[]{0, 0.0033, 0}, 0xFF00FF00);
    }

    private static void axis(Plot plot, int width, int height, double focal, double[] right, double[] up, double[] forward, double[] v, int color) {
        double depth = NEAR + dot(v, forward);
        int x0 = width / 2, y0 = height / 2;
        int x1 = (int) Math.round(x0 + focal * dot(v, right) / depth);
        int y1 = (int) Math.round(y0 - focal * dot(v, up) / depth);
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        while (true) {
            plot.at(x0, y0, color);
            if (x0 == x1 && y0 == y1) return;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    private static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
}

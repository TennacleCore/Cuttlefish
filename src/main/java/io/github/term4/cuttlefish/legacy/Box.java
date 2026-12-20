package io.github.term4.cuttlefish.legacy;

import java.util.List;

public record Box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {

    public Box offset(double x, double y, double z) { return new Box(minX + x, minY + y, minZ + z, maxX + x, maxY + y, maxZ + z); }

    public Box grow(double x, double y, double z) { return new Box(minX - x, minY - y, minZ - z, maxX + x, maxY + y, maxZ + z); }

    public Box shrink(double by) { return new Box(minX + by, minY + by, minZ + by, maxX - by, maxY - by, maxZ - by); }

    /** Everything passed through on the way. */
    public Box sweep(double x, double y, double z) {
        return new Box(x < 0 ? minX + x : minX, y < 0 ? minY + y : minY, z < 0 ? minZ + z : minZ,
                x > 0 ? maxX + x : maxX, y > 0 ? maxY + y : maxY, z > 0 ? maxZ + z : maxZ);
    }

    public boolean touches(Box o) {
        return o.maxX > minX && o.minX < maxX && o.maxY > minY && o.minY < maxY && o.maxZ > minZ && o.minZ < maxZ;
    }

    // exact: newer versions let boxes overlap by 1e-7
    static double clipX(List<Box> walls, Box box, double x) {
        for (Box w : walls) {
            if (box.maxY <= w.minY || box.minY >= w.maxY || box.maxZ <= w.minZ || box.minZ >= w.maxZ) continue;
            x = clip(x, box.minX, box.maxX, w.minX, w.maxX);
        }
        return x;
    }

    static double clipY(List<Box> walls, Box box, double y) {
        for (Box w : walls) {
            if (box.maxX <= w.minX || box.minX >= w.maxX || box.maxZ <= w.minZ || box.minZ >= w.maxZ) continue;
            y = clip(y, box.minY, box.maxY, w.minY, w.maxY);
        }
        return y;
    }

    static double clipZ(List<Box> walls, Box box, double z) {
        for (Box w : walls) {
            if (box.maxX <= w.minX || box.minX >= w.maxX || box.maxY <= w.minY || box.minY >= w.maxY) continue;
            z = clip(z, box.minZ, box.maxZ, w.minZ, w.maxZ);
        }
        return z;
    }

    private static double clip(double by, double min, double max, double wallMin, double wallMax) {
        if (by > 0 && max <= wallMin) return Math.min(wallMin - max, by);
        if (by < 0 && min >= wallMax) return Math.max(wallMax - min, by);
        return by;
    }
}

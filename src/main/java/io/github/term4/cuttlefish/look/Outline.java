package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 1.7 and 1.8 outline one box around the whole block, a hair out, two pixels wide. */
public final class Outline {

    private Outline() {}

    public static boolean legacy() { return !Setting.OUTLINE.value().equals("modern"); }

    public static boolean v17() { return Setting.OUTLINE.value().equals("1.7"); }

    public static VoxelShape shape(VoxelShape shape) {
        if (!legacy() || shape.isEmpty()) return shape;
        return Shapes.create(shape.bounds().inflate(0.002));
    }
}

package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 1.7 and 1.8 under water: a dark fixed fog, dense from the start, and a stronger overlay. */
public final class Water {

    private Water() {}

    public static boolean legacy() { return !Setting.WATER.value().equals("modern"); }

    private static boolean v17() { return Setting.WATER.value().equals("1.7"); }

    private static double respiration(LivingEntity viewer) { return viewer.getAttributeValue(Attributes.OXYGEN_BONUS); }

    /** Red, green and blue. */
    public static float[] color(LivingEntity viewer) {
        float lift = (float) respiration(viewer) * 0.2F;
        if (!v17() && viewer.hasEffect(MobEffects.WATER_BREATHING)) lift = lift * 0.3F + 0.6F;
        return new float[]{0.02F + lift, 0.02F + lift, 0.2F + lift};
    }

    /**
     * Where a linear fog ends that hides as much in all as the old exponential one: 2 / density.
     * Modern's shader has no exponential fog.
     */
    public static float end(LivingEntity viewer) {
        float density = viewer.hasEffect(MobEffects.WATER_BREATHING) ? (v17() ? 0.05F : 0.01F) : 0.1F - (float) respiration(viewer) * 0.03F;
        return 2 / Math.max(density, 0.001F);
    }

    public static float overlay(float alpha) { return legacy() ? 0.5F : alpha; }
}

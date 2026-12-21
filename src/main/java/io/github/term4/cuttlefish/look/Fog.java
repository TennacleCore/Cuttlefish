package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** 1.7 and 1.8 dim the fog by the light where you stand, followed slowly, and darken it under y 32. */
public final class Fog {

    private static float light = 1, lastLight = 1;

    private Fog() {}

    public static boolean legacy() { return !Setting.FOG.value().equals("modern"); }

    public static void register() { ClientTickEvents.END_CLIENT_TICK.register(Fog::tick); }

    private static void tick(Minecraft client) {
        lastLight = light;
        Entity viewer = client.getCameraEntity();
        if (viewer == null || client.level == null) return;
        // 1.7 reaches full light at 16 chunks, 1.8 at 32
        float far = Math.min(1, client.options.renderDistance().get() / (Setting.FOG.value().equals("1.7") ? 16.0F : 32.0F));
        float here = client.level.getLightLevelDependentMagicValue(viewer.blockPosition());
        light += (here * (1 - far) + far - light) * 0.1F;
    }

    public static float light(float partialTicks) { return Mth.lerp(partialTicks, lastLight, light); }

    /** The share of the fog's color lost under y 32, from the feet. {@code onset} is 1 in a flat world. */
    public static float darkness(Entity viewer, float partialTicks, float onset) {
        return 1 - Math.clamp((float) viewer.getPosition(partialTicks).y / onset, 0, 1);
    }
}

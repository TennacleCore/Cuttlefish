package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.mixin.look.SkyFlashAccessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
//? if >=26.3 {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} else if >=26.2 {
/*import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
*///?} else {
/*import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
*///?}

/** The 1.7 and 1.8 lightmap, worked out on the CPU and drawn in place of modern's. */
public final class Light {

    private static float flicker;
    private static @Nullable GpuTexture texture;
    private static @Nullable GpuTextureView view;
    private static @Nullable NativeImage image;
    private static final int[] drawn = new int[256];

    private Light() {}

    public static boolean legacy() { return !Setting.LIGHTMAP.value().equals("modern"); }

    public static void register() { ClientTickEvents.END_CLIENT_TICK.register(client -> tick()); }

    // 1.8's torch flicker: one random walk, the same on every block light level
    private static void tick() {
        flicker += (float) ((Math.random() - Math.random()) * Math.random() * Math.random());
        flicker *= 0.9F;
    }

    public static @Nullable GpuTextureView view() { return legacy() ? view : null; }

    public static void update() {
        Minecraft client = Minecraft.getInstance();
        ClientLevel level = client.level;
        LocalPlayer player = client.player;
        if (!legacy() || level == null || player == null) return;
        if (texture == null) create();
        float partialTicks = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float sun = sunBrightness(level);
        float ambient = level.dimensionType().ambientLight();
        boolean end = level.dimension() == Level.END;
        boolean flash = ((SkyFlashAccessor) level).cuttlefish$skyFlashTime() > 0 && !client.options.hideLightningFlash().get();
        //? if >=26.2 {
        float boss = client.gameRenderer.bossOverlayWorldDarkening(partialTicks);
        float vision = player.hasEffect(MobEffects.NIGHT_VISION) ? GameRenderer.nightVisionScale(player, partialTicks) : 0;
        //?} else {
        /*float boss = client.gameRenderer.getDarkenWorldAmount(partialTicks);
        float vision = player.hasEffect(MobEffects.NIGHT_VISION) ? GameRenderer.getNightVisionScale(player, partialTicks) : 0;
        *///?}
        float gamma = client.options.gamma().get().floatValue();
        boolean changed = false;
        for (int i = 0; i < 256; i++) {
            int color = color(brightness(i / 16, ambient), brightness(i % 16, ambient), sun, flash, boss, end, vision, gamma);
            if (color == drawn[i]) continue;
            drawn[i] = color;
            image.setPixel(i % 16, i / 16, color);
            changed = true;
        }
        if (!changed) return;
        //? if >=26.4 {
        image.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture);
        //?} else {
        /*RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture, image);
        *///?}
    }

    private static void create() {
        var device = RenderSystem.getDevice();
        //? if >=26.2 {
        texture = device.createTexture("Cuttlefish lightmap", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM, 16, 16, 1, 1);
        //?} else {
        /*texture = device.createTexture("Cuttlefish lightmap", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, TextureFormat.RGBA8, 16, 16, 1, 1);
        *///?}
        view = device.createTextureView(texture);
        image = new NativeImage(16, 16, false);
    }

    private static float brightness(int level, float ambient) {
        float dark = 1 - level / 15.0F;
        return (1 - dark) / (dark * 3 + 1) * (1 - ambient) + ambient;
    }

    private static float sunBrightness(ClientLevel level) {
        //? if >=26.2 {
        long time = level.getDefaultClockTime();
        //?} else {
        /*long time = level.getDayTime();
        *///?}
        float day = (int) (time % 24000L) / 24000.0F - 0.25F + 1 / 24000.0F;
        if (day < 0) day++;
        if (day > 1) day--;
        float angle = day + (1 - (float) ((Math.cos(day * Math.PI) + 1) / 2) - day) / 3;
        float light = 1 - Math.clamp(1 - (Mth.cos(angle * (float) Math.PI * 2) * 2 + 0.2F), 0, 1);
        light = (float) (light * (1 - level.getRainLevel(1) * 5 / 16.0));
        light = (float) (light * (1 - level.getThunderLevel(1) * 5 / 16.0));
        return light * 0.8F + 0.2F;
    }

    private static int color(float sky, float block, float sun, boolean flash, float boss, boolean end, float vision, float gamma) {
        if (!flash) sky *= sun * 0.95F + 0.05F;
        block *= flicker * 0.1F + 1.5F;
        float skyWarm = sky * (sun * 0.65F + 0.35F);
        float blockGreen = block * ((block * 0.6F + 0.4F) * 0.6F + 0.4F);
        float blockBlue = block * (block * block * 0.6F + 0.4F);
        float r = (skyWarm + block) * 0.96F + 0.03F;
        float g = (skyWarm + blockGreen) * 0.96F + 0.03F;
        float b = (sky + blockBlue) * 0.96F + 0.03F;
        if (boss > 0) {
            r = r * (1 - boss) + r * 0.7F * boss;
            g = g * (1 - boss) + g * 0.6F * boss;
            b = b * (1 - boss) + b * 0.6F * boss;
        }
        if (end) {
            r = 0.22F + block * 0.75F;
            g = 0.28F + blockGreen * 0.75F;
            b = 0.25F + blockBlue * 0.75F;
        }
        if (vision > 0) {
            float lift = Math.min(1 / r, Math.min(1 / g, 1 / b));
            r = r * (1 - vision) + r * lift * vision;
            g = g * (1 - vision) + g * lift * vision;
            b = b * (1 - vision) + b * lift * vision;
        }
        return 0xFF000000 | channel(r, gamma) << 16 | channel(g, gamma) << 8 | channel(b, gamma);
    }

    private static int channel(float value, float gamma) {
        value = Math.min(value, 1);
        float lifted = 1 - (1 - value) * (1 - value) * (1 - value) * (1 - value);
        value = value * (1 - gamma) + lifted * gamma;
        return (int) (Math.clamp(value * 0.96F + 0.03F, 0, 1) * 255);
    }
}

package io.github.term4.cuttlefish.screen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.term4.cuttlefish.Setting;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Other mods changing the same look as a setting, read from their own config. */
public final class Overlaps {

    private static final String OVERFLOW = "overflowanimations";
    // its enums with no vanilla choice count whatever they hold
    private static final Set<String> VANILLA = Set.of("VANILLA", "OFF", "MODEL", "UNCHANGED");
    private static final Map<Setting, List<String>> OVERFLOW_KEYS = new EnumMap<>(Map.ofEntries(
            Map.entry(Setting.SMOOTH_PARTICLES, List.of("smoothParticles")),
            Map.entry(Setting.SNEAK_CAMERA, List.of("sneakEyeHeight", "sneakAnimation")),
            Map.entry(Setting.OWN_SNEAK, List.of("fixSneakingFeetPosition")),
            Map.entry(Setting.HEAD_TURN, List.of("headRotationInterpolation")),
            Map.entry(Setting.HURT_TILT, List.of("damageTilt", "offsetHurtTiltTime")),
            Map.entry(Setting.HURT_TINT, List.of("damageTintStyle", "damageTintHeldItems", "damageTintCape")),
            Map.entry(Setting.ITEM_DIP, List.of("useEquipAnimation", "equipAnimationVersion")),
            Map.entry(Setting.HEARTS, List.of("healthBarFlashing")),
            Map.entry(Setting.HELD_ITEM, List.of("firstPersonItemPositions", "thirdPersonItemPositions", "thirdPersonBlockAnimation",
                    "lunarItemPositions", "lockBlockingArmRotation")),
            Map.entry(Setting.USE_SWING, List.of("alwaysUsageSwing", "disableSwingOnUse")),
            Map.entry(Setting.DIG_USE, List.of("punchingDuringUsage")),
            Map.entry(Setting.ROD_LINE, List.of("fishingRodVersion", "customRodLine")),
            Map.entry(Setting.CAST_ROD, List.of("fishingRodVersion")),
            Map.entry(Setting.THIN_ROD_LINE, List.of("thinFishingRodLineThickness")),
            Map.entry(Setting.FOG, List.of("legacyFogDarkness", "planarSkyFog", "voidFog", "oldY0Height")),
            Map.entry(Setting.WATER, List.of("oldWaterColorFog", "oldWaterColorEffects", "oldWaterOverlayOpacity")),
            Map.entry(Setting.SHADING, List.of("legacyDiffuseLighting")),
            Map.entry(Setting.LIGHTMAP, List.of("legacyLightmap")),
            Map.entry(Setting.OUTLINE, List.of("blockOutlineRendering", "persistentBlockOutline")),
            Map.entry(Setting.ROTATIONS, List.of("disableRandomBlockRotations")),
            Map.entry(Setting.CRACKS, List.of("blockMiningProgress")),
            Map.entry(Setting.FLAMES, List.of("flameDimensions", "flameOffset")),
            Map.entry(Setting.FAST_GRASS, List.of("fastGrass")),
            Map.entry(Setting.RARITY, List.of("legacyItemRarities")),
            Map.entry(Setting.DURABILITY, List.of("durabilityBarColors")),
            Map.entry(Setting.USE_ICONS, List.of("usingTextureInGUI")),
            Map.entry(Setting.DEATH_LIMBS, List.of("deathLimbs")),
            Map.entry(Setting.BOW_ARM, List.of("bowArmMovement")),
            Map.entry(Setting.ARM_ANGLE, List.of("heldItemArmLogic")),
            Map.entry(Setting.CAMERA, List.of("cameraVersion", "viewBobbingTilt")),
            Map.entry(Setting.CROSSHAIR, List.of("oldCrosshairPosition", "thirdPersonCrosshair")),
            Map.entry(Setting.DEBUG_SCREEN, List.of("disableDebugHudBackground", "debugHudTextShadow", "debugCrosshairStyle")),
            Map.entry(Setting.LOADING, List.of("legacyLoadingScreen")),
            Map.entry(Setting.PANORAMA, List.of("panoramaRendering")),
            Map.entry(Setting.TITLE, List.of("legacySplashPosition")),
            Map.entry(Setting.CHAT, List.of("oldChatPosition")),
            Map.entry(Setting.INVENTORY, List.of("inventoryEffects", "oldCraftingSlotsPosition")),
            Map.entry(Setting.TOOLTIPS, List.of("tooltipStyleRendering")),
            Map.entry(Setting.SLOT_HOVER, List.of("slotHoverStyleRendering")),
            Map.entry(Setting.WIDGETS, List.of("listBackgroundGradient", "centerScrollableListWidgets", "legacyWidgetHoverTextColor",
                    "listWidgetSelectedBorderColor")),
            Map.entry(Setting.CAPE, List.of("disableCapeSwingRotation", "disableCapeLean", "capeSneakPosition", "capeChestplateTranslation")),
            Map.entry(Setting.DROPPED_ITEMS, List.of("droppedItems2D", "itemDropsFaceCamera")),
            Map.entry(Setting.CLOUDS, List.of("oldCloudRendering", "cloudHeight")),
            Map.entry(Setting.POTION_COLORS, List.of("coloredPotionBottles")),
            Map.entry(Setting.GLINT, List.of("itemGlint", "armorGlint", "potionGlint")),
            Map.entry(Setting.SKY, List.of("blueVoidSky"))));

    private static @Nullable JsonObject overflow;
    private static long read = -1;

    private Overlaps() {}

    /** The mod also changing this look as it is set now, or null. */
    public static @Nullable String by(Setting setting) {
        List<String> keys = OVERFLOW_KEYS.get(setting);
        if (keys == null) return null;
        JsonObject config = overflow();
        if (config == null || !on(config.get("modEnabled"))) return null;
        for (String key : keys) if (on(config.get(key))) return "OverflowAnimations";
        return null;
    }

    private static boolean on(@Nullable JsonElement value) {
        if (value == null) return false;
        if (value.isJsonObject()) value = value.getAsJsonObject().get("value");
        if (value == null || !value.isJsonPrimitive()) return false;
        if (value.getAsJsonPrimitive().isBoolean()) return value.getAsBoolean();
        return value.getAsJsonPrimitive().isString() && !VANILLA.contains(value.getAsString());
    }

    private static @Nullable JsonObject overflow() {
        if (!FabricLoader.getInstance().isModLoaded(OVERFLOW)) return null;
        Path file = FabricLoader.getInstance().getConfigDir().resolve(OVERFLOW + ".json");
        try {
            long modified = Files.getLastModifiedTime(file).toMillis();
            if (modified != read) {
                try (Reader in = Files.newBufferedReader(file)) { overflow = JsonParser.parseReader(in).getAsJsonObject(); }
                read = modified;
            }
        } catch (Exception e) {
            overflow = null;
        }
        return overflow;
    }
}

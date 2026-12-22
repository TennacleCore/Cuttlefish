package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.mixin.look.SlotSpotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

import java.util.Comparator;
import java.util.List;
//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=26.2 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
*///?}

/** 1.8's inventory: no recipe book, the crafting grid 10 left and 8 down, effects listed on the left. */
public final class InventoryLook {

    /** 1.8 moved the inventory this far right while any effect was on. */
    public static final int EFFECT_SHIFT = 60;
    public static final int TITLE_X = 86, TITLE_Y = 16;

    private static final int CRAFT_X = 97, CRAFT_Y = 17, CRAFT_W = 74, CRAFT_H = 36, CRAFT_DX = -10, CRAFT_DY = 8;
    private static final int BACKGROUND = 0xFFC6C6C6;
    private static final Identifier EFFECT = Identifier.withDefaultNamespace("container/inventory/effect_background");
    private static final Identifier AMBIENT = Identifier.withDefaultNamespace("container/inventory/effect_background_ambient");

    //? if >=26.4 {
    private static final GuiPipeline TEXTURED = GuiPipeline.TEXTURED;
    //?} else {
    /*private static final RenderPipeline TEXTURED = RenderPipelines.GUI_TEXTURED;
    *///?}

    private InventoryLook() {}

    public static boolean legacy() { return !Setting.INVENTORY.value().equals("modern"); }

    public static int shift() {
        Minecraft client = Minecraft.getInstance();
        return legacy() && client.player != null && !client.player.getActiveEffects().isEmpty() ? EFFECT_SHIFT : 0;
    }

    /** Slots are the player's own for the whole session, so they move each time the screen opens. */
    public static void place(InventoryMenu menu) {
        int dx = legacy() ? CRAFT_DX : 0, dy = legacy() ? CRAFT_DY : 0;
        spot(menu.slots.get(InventoryMenu.RESULT_SLOT), 154 + dx, 28 + dy);
        for (int i = 0; i < 4; i++) spot(menu.slots.get(InventoryMenu.CRAFT_SLOT_START + i), 98 + i % 2 * 18 + dx, 18 + i / 2 * 18 + dy);
    }

    private static void spot(Slot slot, int x, int y) {
        ((SlotSpotAccessor) slot).cuttlefish$setX(x);
        ((SlotSpotAccessor) slot).cuttlefish$setY(y);
    }

    //? if >=26.2 {
    public static void craftingArt(GuiGraphicsExtractor graphics, Identifier texture, int left, int top) {
    //?} else {
    /*public static void craftingArt(GuiGraphics graphics, Identifier texture, int left, int top) {
    *///?}
        graphics.fill(left + CRAFT_X, top + CRAFT_Y, left + CRAFT_X + CRAFT_W, top + CRAFT_Y + CRAFT_H, BACKGROUND);
        graphics.blit(TEXTURED, texture, left + CRAFT_X + CRAFT_DX, top + CRAFT_Y + CRAFT_DY, CRAFT_X, CRAFT_Y, CRAFT_W, CRAFT_H, 256, 256);
    }

    // plain background from beside it, so a resource pack's own shows
    //? if >=26.2 {
    public static void coverOffhand(GuiGraphicsExtractor graphics, Identifier texture, int left, int top) {
    //?} else {
    /*public static void coverOffhand(GuiGraphics graphics, Identifier texture, int left, int top) {
    *///?}
        graphics.blit(TEXTURED, texture, left + 76, top + 61, 98, 61, 18, 18, 256, 256);
    }

    // in the order of their ids, as 1.8's map of them gave them
    //? if >=26.2 {
    public static void effects(GuiGraphicsExtractor graphics, Font font, int left, int top) {
    //?} else {
    /*public static void effects(GuiGraphics graphics, Font font, int left, int top) {
    *///?}
        Minecraft client = Minecraft.getInstance();
        List<MobEffectInstance> effects = client.player.getActiveEffects().stream()
                .sorted(Comparator.comparingInt(effect -> BuiltInRegistries.MOB_EFFECT.getId(effect.getEffect().value())))
                .toList();
        if (effects.isEmpty()) return;
        int x = left - 124, y = top;
        int step = effects.size() > 5 ? 132 / (effects.size() - 1) : 33;
        float tickRate = client.level.tickRateManager().tickrate();
        for (MobEffectInstance effect : effects) {
            graphics.blitSprite(TEXTURED, effect.isAmbient() ? AMBIENT : EFFECT, x, y, 140, 32);
            //? if >=26.2 {
            graphics.blitSprite(TEXTURED, Hud.getMobEffectSprite(effect.getEffect()), x + 6, y + 7, 18, 18);
            graphics.text(font, name(effect), x + 28, y + 6, 0xFFFFFFFF);
            graphics.text(font, MobEffectUtil.formatDuration(effect, 1.0F, tickRate), x + 28, y + 16, 0xFF7F7F7F);
            //?} else {
            /*graphics.blitSprite(TEXTURED, Gui.getMobEffectSprite(effect.getEffect()), x + 6, y + 7, 18, 18);
            graphics.drawString(font, name(effect), x + 28, y + 6, 0xFFFFFFFF);
            graphics.drawString(font, MobEffectUtil.formatDuration(effect, 1.0F, tickRate), x + 28, y + 16, 0xFF7F7F7F);
            *///?}
            y += step;
        }
    }

    // 1.8 named levels II to IV only
    private static Component name(MobEffectInstance effect) {
        MutableComponent name = effect.getEffect().value().getDisplayName().copy();
        int level = effect.getAmplifier() + 1;
        if (level >= 2 && level <= 4) name.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + level));
        return name;
    }
}

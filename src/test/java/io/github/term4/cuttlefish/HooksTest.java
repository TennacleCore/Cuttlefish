package io.github.term4.cuttlefish;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Loading a target applies our hooks to it: one that no longer fits this version throws. */
class HooksTest {

    @TestFactory
    Stream<DynamicTest> applied() {
        return Stream.of(
                "net.minecraft.client.Camera",
                "net.minecraft.client.KeyMapping",
                "net.minecraft.client.Minecraft",
                //? if >=26.1 {
                "net.minecraft.client.gui.GuiGraphicsExtractor",
                "net.minecraft.client.gui.Hud",
                //?} else {
                /*"net.minecraft.client.gui.Gui",
                "net.minecraft.client.gui.GuiGraphics",
                *///?}
                "net.minecraft.client.gui.components.debug.DebugScreenEntries",
                "net.minecraft.client.gui.components.debug.DebugScreenEntryList",
                "net.minecraft.client.model.HumanoidModel",
                "net.minecraft.client.multiplayer.MultiPlayerGameMode",
                //? if >=26.3
                "net.minecraft.client.multiplayer.ClientPacketListener",
                "net.minecraft.client.particle.SingleQuadParticle",
                "net.minecraft.client.player.LocalPlayer",
                //? if >=26.3 {
                "net.minecraft.client.player.FirstPersonHandsAndItems",
                "net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer",
                //?} else {
                /*"net.minecraft.client.renderer.ItemInHandRenderer",
                *///?}
                "net.minecraft.client.renderer.entity.FishingHookRenderer",
                "net.minecraft.client.renderer.entity.ItemEntityRenderer",
                "net.minecraft.client.renderer.entity.layers.CapeLayer",
                "net.minecraft.client.renderer.entity.player.AvatarRenderer",
                "net.minecraft.client.model.player.PlayerCapeModel",
                "net.minecraft.client.renderer.fog.FogRenderer",
                "com.mojang.blaze3d.platform.Lighting",
                "net.minecraft.client.renderer.feature.FlameFeatureRenderer",
                "net.minecraft.client.renderer.block.ModelBlockRenderer",
                "net.minecraft.client.renderer.entity.LivingEntityRenderer",
                //? if >=26.2 {
                "net.minecraft.client.renderer.SubmitNodeCollection",
                "net.minecraft.client.renderer.entity.EntityRenderer",
                //?} else {
                /*"net.minecraft.client.renderer.feature.NameTagFeatureRenderer$Storage",
                *///?}
                "net.minecraft.client.renderer.GameRenderer",
                "net.minecraft.client.gui.screens.LoadingOverlay",
                "net.minecraft.client.gui.components.toasts.ToastManager",
                "net.minecraft.client.gui.screens.TitleScreen",
                "net.minecraft.client.gui.components.SplashRenderer",
                "net.minecraft.client.gui.components.LogoRenderer",
                "net.minecraft.client.gui.components.ChatComponent",
                "net.minecraft.client.gui.components.ChatComponent$1",
                "net.minecraft.client.renderer.item.ItemModelResolver",
                "net.minecraft.client.gui.screens.inventory.AbstractContainerScreen",
                "net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen",
                "net.minecraft.client.gui.screens.inventory.InventoryScreen",
                "net.minecraft.client.gui.screens.inventory.EffectsInInventory",
                "net.minecraft.client.gui.screens.recipebook.RecipeBookComponent",
                //? if <26.2
                /*"net.minecraft.client.renderer.PanoramaRenderer",*/
                "net.minecraft.world.item.ItemStack",
                "net.minecraft.client.renderer.item.properties.conditional.IsUsingItem",
                "net.minecraft.client.renderer.item.properties.conditional.FishingRodCast",
                //? if >=26.2
                "net.minecraft.client.gui.GuiGraphicsExtractor",
                //? if <26.2
                /*"net.minecraft.client.gui.GuiGraphics",*/
                "net.minecraft.client.renderer.LevelRenderer",
                //? if >=26.2
                "net.minecraft.client.renderer.block.BlockStateModelSet",
                //? if <26.2
                /*"net.minecraft.client.renderer.block.BlockModelShaper",*/
                //? if >=26.2
                "net.minecraft.client.renderer.Lightmap",
                //? if <26.2
                /*"net.minecraft.client.renderer.LightTexture",*/
                "net.minecraft.client.gui.render.GuiRenderer",
                "net.minecraft.client.renderer.fog.environment.WaterFogEnvironment",
                //? if <26.3
                /*"net.minecraft.client.renderer.ScreenEffectRenderer",*/
                //? if >=26.2
                "net.minecraft.client.renderer.extract.LevelExtractor",
                "net.minecraft.client.renderer.LevelRenderer",
                "net.minecraft.client.renderer.SkyRenderer",
                "net.minecraft.client.renderer.entity.layers.ItemInHandLayer",
                "net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState",
                "net.minecraft.client.renderer.item.ItemStackRenderState",
                "net.minecraft.client.renderer.item.SpecialModelWrapper",
                "net.minecraft.client.renderer.blockentity.SkullBlockRenderer",
                "net.minecraft.client.gui.Font",
                "net.minecraft.client.gui.Font$PreparedTextBuilder",
                "net.minecraft.client.gui.font.FontSet",
                "net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil",
                "net.minecraft.client.gui.components.AbstractButton",
                "net.minecraft.client.gui.components.AbstractSliderButton",
                "net.minecraft.client.gui.components.AbstractSelectionList",
                "net.minecraft.client.gui.components.AbstractScrollArea",
                //? if >=26.4 {
                "net.minecraft.client.gui.components.inventory.SlotWidget",
                "net.minecraft.client.gui.components.debug.DebugGroupContents",
                //?} else {
                /*"net.minecraft.client.gui.components.DebugScreenOverlay",
                *///?}
                "net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer",
                "net.minecraft.client.renderer.rendertype.RenderType",
                //? if >=26.2 {
                "net.minecraft.client.renderer.feature.ItemFeatureRenderer",
                //?} else {
                /*"net.minecraft.client.renderer.entity.ItemRenderer",
                "net.minecraft.client.renderer.RenderBuffers",
                *///?}
                "net.minecraft.client.renderer.texture.OverlayTexture",
                "net.minecraft.world.entity.Avatar",
                "net.minecraft.world.entity.Entity",
                //? if >=26.3 {
                "net.minecraft.world.entity.AbstractInterpolationHandler",
                //?} else {
                /*"net.minecraft.world.entity.InterpolationHandler",
                *///?}
                "net.minecraft.world.entity.LivingEntity",
                "net.minecraft.world.entity.player.Player",
                "net.minecraft.world.entity.projectile.FishingHook",
                "net.minecraft.world.entity.projectile.Projectile",
                "net.minecraft.world.entity.projectile.ProjectileUtil",
                "net.minecraft.world.inventory.Slot",
                "net.minecraft.world.item.BlockItem",
                "net.minecraft.world.item.BucketItem",
                "net.minecraft.world.item.FireChargeItem",
                "net.minecraft.world.item.StandingAndWallBlockItem",
                "net.minecraft.world.item.equipment.Equippable",
                "net.minecraft.world.level.block.BubbleColumnBlock",
                "net.minecraft.world.level.block.HoneyBlock",
                "net.minecraft.world.level.block.SlimeBlock",
                "net.minecraft.world.level.block.WebBlock",
                "net.minecraft.world.level.block.state.BlockBehaviour",
                "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase"
        ).map(target -> DynamicTest.dynamicTest(target, () -> {
            Class<?> type = Class.forName(target, false, getClass().getClassLoader());
            assertTrue(Arrays.stream(type.getDeclaredMethods()).anyMatch(m -> m.getName().contains("cuttlefish")));
        }));
    }
}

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
                "net.minecraft.client.multiplayer.MultiPlayerGameMode",
                //? if >=26.3
                "net.minecraft.client.multiplayer.ClientPacketListener",
                "net.minecraft.client.particle.SingleQuadParticle",
                "net.minecraft.client.player.LocalPlayer",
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

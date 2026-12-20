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
                "net.minecraft.client.Minecraft",
                "net.minecraft.client.player.LocalPlayer",
                "net.minecraft.world.entity.Avatar",
                "net.minecraft.world.entity.player.Player",
                "net.minecraft.world.entity.projectile.ProjectileUtil"
        ).map(target -> DynamicTest.dynamicTest(target, () -> {
            Class<?> type = Class.forName(target, false, getClass().getClassLoader());
            assertTrue(Arrays.stream(type.getDeclaredMethods()).anyMatch(m -> m.getName().contains("cuttlefish")));
        }));
    }
}

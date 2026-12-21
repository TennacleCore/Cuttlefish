package io.github.term4.cuttlefish.look;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HeldItemTest {

    private static float gap(Matrix4f a, Matrix4f b) {
        float most = 0;
        for (int c = 0; c < 4; c++) for (int r = 0; r < 4; r++) most = Math.max(most, Math.abs(a.get(c, r) - b.get(c, r)));
        return most;
    }

    private static Matrix4f modern(HeldItem.Kind kind) {
        return HeldItem.applied(kind.rotation, kind.translation, new Vector3f(kind.scale), false);
    }

    @Test
    void handheldMatchesModern() {
        assertTrue(gap(HeldItem.legacy18(HeldItem.Kind.TP_HANDHELD, new Vector3f(), HeldShape.NONE), modern(HeldItem.Kind.TP_HANDHELD)) < 1.0E-4F);
        assertTrue(gap(HeldItem.legacy18(HeldItem.Kind.FP_ITEM, new Vector3f(), HeldShape.NONE), modern(HeldItem.Kind.FP_ITEM)) < 1.0E-3F);
        assertTrue(gap(HeldItem.legacy18(HeldItem.Kind.FP_BLOCK, new Vector3f(), HeldShape.NONE), modern(HeldItem.Kind.FP_BLOCK)) < 1.0E-4F);
    }

    @Test
    void flatItemsTurnAround() {
        assertTrue(gap(HeldItem.legacy18(HeldItem.Kind.TP_GENERATED, new Vector3f(), HeldShape.NONE), modern(HeldItem.Kind.TP_GENERATED)) > 1);
    }

    @Test
    void oldCarpetsSitLikeBlocks() {
        assertTrue(gap(HeldItem.legacy17(HeldItem.Kind.FP_THIN, false, HeldShape.CARPET), HeldItem.legacy17(HeldItem.Kind.FP_BLOCK, false, HeldShape.NONE)) < 1.0E-5F);
        assertTrue(gap(HeldItem.legacy17(HeldItem.Kind.FP_THIN, false, HeldShape.TRAPDOOR), HeldItem.legacy17(HeldItem.Kind.FP_BLOCK, false, HeldShape.NONE)) > 0.01F);
    }

    @Test
    void oldHeadsCenterInSlots() {
        Matrix4f head = HeldItem.legacy18(HeldItem.Kind.GUI_HEAD, new Vector3f(), HeldShape.HEAD)
                .translate(-0.5F, -0.5F, -0.5F).translate(0.5F, 0, 0.5F).rotateX((float) Math.PI);
        assertTrue(head.transformPosition(new Vector3f(0, -0.25F, 0)).length() < 1.0E-5F);
    }

    @Test
    void sneakBarelyMovesAStraightArm() {
        HeldItem.sneak(true, 0, 0, 0);
        assertTrue(HeldItem.sneak.distance(0, 0.003125F, 0) < 1.0E-6F);
        HeldItem.sneak(true, -0.4F, 0, 0);
        assertTrue(HeldItem.sneak.length() > 0.05F);
        HeldItem.sneak(false, -0.4F, 0, 0);
    }
}

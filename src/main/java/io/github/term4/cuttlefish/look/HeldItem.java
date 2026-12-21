package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/** Old held item positions, as stand-ins for the vanilla item model display transforms they replace. */
public final class HeldItem {

    private HeldItem() {}

    /** Set around a humanoid's held item in third person. */
    public static boolean thirdPerson, blocking;

    /** 1.8's sneaking item offset, in the arm's frame. */
    public static final Vector3f sneak = new Vector3f();

    /** 1.8 lowered the body but not held items, then pushed them down the arm; modern lowers the arm itself. */
    public static void sneak(boolean crouching, float xRot, float yRot, float zRot) {
        if (!crouching) {
            sneak.zero();
            return;
        }
        new Quaternionf().rotationZYX(zRot, yRot, xRot).conjugate().transform(sneak.set(0, -0.2F, 0)).add(0, 0.203125F, 0);
    }

    private static final float DEG = (float) (Math.PI / 180);

    private enum Need { ANY, THIN, HEAD }

    enum Kind {
        FP_ITEM(false, v(0, -90, 25), v(1.13F, 3.2F, 1.13F), 0.68F, v(0, 90, -25)),
        FP_ROD(false, v(0, 90, 25), v(0, 1.6F, 0.8F), 0.68F, v(0, -90, -25)),
        FP_BLOCK(false, v(0, 45, 0), v(0, 0, 0), 0.4F, v(0, 225, 0)),
        FP_THIN(false, v(0, 45, 0), v(0, 4.2F, 0), 0.4F, v(0, 225, 0)),
        FP_HEAD(false, v(0, 0, 0), v(0, 0, 0), 1, null, Need.HEAD),
        TP_GENERATED(true, v(0, 0, 0), v(0, 3, 1), 0.55F, null),
        TP_HANDHELD(true, v(0, -90, 55), v(0, 4, 0.5F), 0.85F, v(0, 90, -55)),
        TP_ROD(true, v(0, 90, 55), v(0, 4, 2.5F), 0.85F, v(0, -90, -55)),
        TP_BOW(true, v(-80, 260, -40), v(-1, -2, 2.5F), 0.9F, v(-80, -280, 40)),
        TP_BLOCK(true, v(75, 45, 0), v(0, 2.5F, 0), 0.375F, null),
        TP_THIN(true, v(75, 45, 0), v(0, 2.5F, 2), 0.375F, null),
        TP_HEAD(true, v(45, 45, 0), v(0, 3, 0), 0.5F, null, Need.HEAD),
        GUI_THIN(null, v(30, 225, 0), v(0, 0, 0), 0.625F, null, Need.THIN),
        GUI_HEAD(null, v(30, 45, 0), v(0, 3, 0), 1, null, Need.HEAD);

        /** Null for slots. */
        final @Nullable Boolean thirdPerson;
        final Vector3fc rotation, translation, leftRotation;
        final float scale;
        final Need need;

        Kind(@Nullable Boolean thirdPerson, Vector3fc rotation, Vector3fc pixels, float scale, @Nullable Vector3fc leftRotation) {
            this(thirdPerson, rotation, pixels, scale, leftRotation, Need.ANY);
        }

        Kind(@Nullable Boolean thirdPerson, Vector3fc rotation, Vector3fc pixels, float scale, @Nullable Vector3fc leftRotation, Need need) {
            this.thirdPerson = thirdPerson;
            this.rotation = rotation;
            this.translation = new Vector3f(pixels).div(16);
            this.scale = scale;
            this.leftRotation = leftRotation;
            this.need = need;
        }

        boolean matches(Vector3fc rotation, Vector3fc translation, Vector3fc scale, HeldShape shape) {
            if (need == Need.HEAD && shape != HeldShape.HEAD || need == Need.THIN && !shape.thin()) return false;
            return close(translation, this.translation) && close(scale, v(this.scale, this.scale, this.scale))
                    && (close(rotation, this.rotation) || leftRotation != null && close(rotation, leftRotation));
        }
    }

    /** Replaces the display transform before the model's -0.5 centering, or null to keep it. */
    public static @Nullable Matrix4f matrix(Vector3fc rotation, Vector3fc translation, Vector3fc scale, boolean left, HeldShape shape) {
        String version = Setting.HELD_ITEM.value();
        if (version.equals("modern")) return null;
        Kind kind = Arrays.stream(Kind.values()).filter(k -> k.matches(rotation, translation, scale, shape)).findFirst().orElse(null);
        if (kind == null || kind.thirdPerson != null && kind.thirdPerson != thirdPerson) return null;
        Matrix4f right = version.equals("1.7") ? legacy17(kind, blocking, shape) : legacy18(kind, sneak, shape);
        if (right == null) return null;
        if (right.determinant3x3() < 0) right.scale(1, 1, -1); // a flat item looks the same from both sides
        if (!left) return right;
        // keep modern's left hand turn, which shows the texture the right way round
        Matrix4f mirror = new Matrix4f().scale(-1, 1, 1);
        Matrix4f modernLeft = applied(kind.rotation, kind.translation, v(kind.scale, kind.scale, kind.scale), true);
        return mirror.mul(right, new Matrix4f()).mul(mirror)
                .mul(modernLeft.invert()).mul(applied(rotation, translation, scale, true));
    }

    static @Nullable Matrix4f legacy18(Kind kind, Vector3fc sneak, HeldShape shape) {
        return switch (kind) {
            case FP_ITEM -> firstPerson().mul(display18(v(0, -135, 25), v(0, 4, 2), 1.7F));
            case FP_ROD -> firstPerson().mul(display18(v(0, 45, 25), v(0, 4, 2), 1.7F));
            case FP_BLOCK -> firstPerson();
            case FP_THIN -> firstPerson().mul(display18(v(0, 0, 0), v(0, shape.lift18, 0), 1)).mul(around(shape.shape18));
            case FP_HEAD -> firstPerson().mul(display18(v(0, -180, 0), v(0, 0, 0), 0.55F)).mul(HEAD18);
            case GUI_THIN -> modern(kind).mul(around(shape.shape18));
            case GUI_HEAD -> new Matrix4f().rotateX(30 * DEG).rotateY(225 * DEG).scale(0.625F)
                    .mul(display18(v(0, 180, 0), v(0, 0, 0), 0.7F)).mul(HEAD18);
            default -> {
                Matrix4f arm = arm();
                arm.translate(sneak);
                yield arm.mul(switch (kind) {
                    case TP_GENERATED -> display18(v(-90, 0, 0), v(0, 1, -3), 0.55F);
                    case TP_HANDHELD -> display18(v(0, 90, -35), v(0, 1.25F, -3.5F), 0.85F);
                    case TP_ROD -> display18(v(180, 90, -35), v(0, 0, -3.5F), 0.85F);
                    case TP_BOW -> display18(v(5, 80, -45), v(0.75F, 0, 0.25F), 1);
                    case TP_THIN -> display18(v(10, -45, 170), v(0, shape.height18, -2.75F), 0.375F).mul(around(shape.shape18));
                    case TP_HEAD -> display18(v(180, -45, 0), v(0, 1, -2.5F), 0.25F).mul(HEAD18);
                    default -> display18(v(10, -45, 170), v(0, 1.5F, -2.75F), 0.375F);
                });
            }
        };
    }

    // 1.7 draws heads flat, as generated items
    static @Nullable Matrix4f legacy17(Kind kind, boolean blocking, HeldShape shape) {
        return switch (kind) {
            case FP_HEAD, TP_HEAD, GUI_HEAD -> null;
            case FP_THIN -> legacy17(Kind.FP_BLOCK, blocking, shape).mul(around(shape.shape17));
            case TP_THIN -> legacy17(Kind.TP_BLOCK, blocking, shape).mul(around(shape.shape17));
            case GUI_THIN -> modern(kind).mul(around(shape.shape17));
            case FP_ITEM -> firstPerson().mul(flat17());
            case FP_ROD -> firstPerson().rotateY(180 * DEG).mul(flat17());
            case FP_BLOCK -> firstPerson().rotateY(90 * DEG);
            case TP_BLOCK -> arm().translate(0, 0.1875F, -0.3125F).rotateX(20 * DEG).rotateY(45 * DEG)
                    .scale(-0.375F, -0.375F, 0.375F).rotateY(90 * DEG);
            case TP_BOW -> arm().translate(0, 0.125F, 0.3125F).rotateY(-20 * DEG)
                    .scale(0.625F, -0.625F, 0.625F).rotateX(-100 * DEG).rotateY(45 * DEG).mul(flat17());
            case TP_GENERATED -> arm().translate(0.25F, 0.1875F, -0.1875F).scale(0.375F)
                    .rotateZ(60 * DEG).rotateX(-90 * DEG).rotateZ(20 * DEG).mul(flat17());
            default -> {
                Matrix4f arm = arm();
                if (kind == Kind.TP_ROD) arm.rotateZ(180 * DEG).translate(0, -0.125F, 0);
                if (blocking) arm.translate(0.05F, 0, -0.1F).rotateY(-50 * DEG).rotateX(-10 * DEG).rotateZ(-60 * DEG);
                yield arm.translate(0, 0.1875F, 0).scale(0.625F, -0.625F, 0.625F)
                        .rotateX(-100 * DEG).rotateY(45 * DEG).mul(flat17());
            }
        };
    }

    /** 1.8's skull item frame from modern's: twice the size, sitting on the origin. */
    private static final Matrix4f HEAD18 = new Matrix4f().translate(0, 0.5F, 0).scale(2);

    /** A change of the model's own shape, kept ahead of the -0.5 centering that follows. */
    private static Matrix4f around(Matrix4f shape) {
        return new Matrix4f().translate(-0.5F, -0.5F, -0.5F).mul(shape).translate(0.5F, 0.5F, 0.5F);
    }

    private static Matrix4f modern(Kind kind) { return applied(kind.rotation, kind.translation, v(kind.scale, kind.scale, kind.scale), false); }

    /** First person: the old arm turn and scale, in modern's frame after its swing. */
    private static Matrix4f firstPerson() { return new Matrix4f().rotateY(45 * DEG).scale(0.4F); }

    /** Third person: undoes modern's hand offset, then the old one. */
    private static Matrix4f arm() {
        return new Matrix4f().translate(-1 / 16F, -2 / 16F, 10 / 16F).rotateY(-180 * DEG).rotateX(90 * DEG)
                .translate(-1 / 16F, 7 / 16F, 1 / 16F);
    }

    /** 1.7's flat item: a quad from 0 to 1, drawn mirrored from the front. */
    private static Matrix4f flat17() {
        return new Matrix4f().translate(0, -0.3F, 0).scale(1.5F).rotateY(50 * DEG).rotateZ(335 * DEG)
                .translate(-0.9375F, -0.0625F, 0).translate(0.5F, 0.5F, -1 / 32F).rotateY(180 * DEG);
    }

    /** A 1.8 model display transform: translate, Y, X, Z, scale, inside 1.8's 2x and 0.5x. */
    private static Matrix4f display18(Vector3fc rotation, Vector3fc pixels, float scale) {
        return new Matrix4f().scale(2).translate(pixels.x() / 16, pixels.y() / 16, pixels.z() / 16)
                .rotateY(rotation.y() * DEG).rotateX(rotation.x() * DEG).rotateZ(rotation.z() * DEG).scale(scale).scale(0.5F);
    }

    static Matrix4f applied(Vector3fc rotation, Vector3fc translation, Vector3fc scale, boolean left) {
        float side = left ? -1 : 1;
        return new Matrix4f().translate(side * translation.x(), translation.y(), translation.z())
                .rotateXYZ(rotation.x() * DEG, side * rotation.y() * DEG, side * rotation.z() * DEG)
                .scale(scale.x(), scale.y(), scale.z());
    }

    private static boolean close(Vector3fc a, Vector3fc b) { return a.distanceSquared(b) < 1.0E-6F; }

    private static Vector3f v(float x, float y, float z) { return new Vector3f(x, y, z); }
}

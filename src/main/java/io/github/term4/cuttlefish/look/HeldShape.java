package io.github.term4.cuttlefish.look;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import org.joml.Matrix4f;

import java.util.Set;

/** Items the old versions drew in their own shape: thin blocks by their item bounds, heads by the skull renderer. */
public enum HeldShape {
    NONE(5.25F, 0.25F, new Matrix4f(), new Matrix4f()),
    CARPET(5.25F, 0.25F, new Matrix4f(), new Matrix4f()),
    TRAPDOOR(5, 0.25F, new Matrix4f().translate(0, 6.5F / 16, 0), new Matrix4f()),
    DAYLIGHT(5, 0.25F, new Matrix4f(), new Matrix4f()),
    // 1.7 drew a plate full width and 4 px thick, centered; 1.8's item model kept the inset
    PLATE(0, 1.5F, new Matrix4f().translate(0.5F, 6 / 16F, 0.5F).scale(16 / 14F, 4, 16 / 14F).translate(-0.5F, 0, -0.5F),
            new Matrix4f().translate(0, 6 / 16F, 0).scale(1, 4, 1)),
    /** A head 1.8 had; 1.7 draws it flat. */
    HEAD(0, 0, new Matrix4f(), new Matrix4f());

    private static final Set<SkullBlock.Type> OLD_HEADS = Set.of(SkullBlock.Types.SKELETON, SkullBlock.Types.WITHER_SKELETON,
            SkullBlock.Types.ZOMBIE, SkullBlock.Types.PLAYER, SkullBlock.Types.CREEPER);

    /** 1.8's first person lift and third person height, in pixels. */
    final float lift18, height18;
    /** From modern's geometry to the old one, in the model's 0 to 1 space. */
    final Matrix4f shape17, shape18;

    HeldShape(float lift18, float height18, Matrix4f shape17, Matrix4f shape18) {
        this.lift18 = lift18;
        this.height18 = height18;
        this.shape17 = shape17;
        this.shape18 = shape18;
    }

    public boolean thin() { return this != NONE && this != HEAD; }

    public static HeldShape of(ItemStack item) {
        if (!(item.getItem() instanceof BlockItem blockItem)) return NONE;
        Block block = blockItem.getBlock();
        if (block instanceof CarpetBlock || block instanceof SnowLayerBlock) return CARPET;
        if (block instanceof TrapDoorBlock) return TRAPDOOR;
        if (block instanceof DaylightDetectorBlock) return DAYLIGHT;
        if (block instanceof BasePressurePlateBlock) return PLATE;
        if (block instanceof AbstractSkullBlock skull && OLD_HEADS.contains(skull.getType())) return HEAD;
        return NONE;
    }

    /** Set on each stack's render state, read while its layers draw. */
    public interface Holder {
        HeldShape cuttlefish$shape();

        void cuttlefish$shape(HeldShape shape);

        /** The skull texture's height when drawn flat, else 0. */
        int cuttlefish$flat();

        void cuttlefish$flat(int height);
    }
}

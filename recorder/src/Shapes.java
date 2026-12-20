import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

/** Every 1.8 block state with the boxes it collides with and the boxes it is aimed at, beside every neighbor that changes them. */
final class Shapes {

    private static final BlockPos AT = new BlockPos(8, 64, 8);
    private static final EnumFacing[] SIDES = {EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST};

    private record Shape(String collision, String aim) {}

    private final Client client = new Client();
    private final Map<String, Shape> shapes = new TreeMap<>();
    private final Map<IBlockState, List<AxisAlignedBB>> straight = new HashMap<>();
    private final Set<String> wrong = new LinkedHashSet<>();
    private final Random random = new Random(18);

    private Shapes() throws ReflectiveOperationException {}

    static void write(Path out) throws ReflectiveOperationException, IOException {
        Shapes run = new Shapes();
        for (Block block : Block.blockRegistry) {
            if (block == Blocks.air || block == Blocks.piston_extension) continue;
            Set<IBlockState> states = new LinkedHashSet<>();
            for (int meta = 0; meta < 16; meta++) {
                try {
                    states.add(block.getStateFromMeta(meta));
                } catch (RuntimeException unused) {
                    break;
                }
            }
            for (IBlockState state : states) run.neighborhoods(state, states);
        }
        StringBuilder text = new StringBuilder("# 1.8.9 id:meta state | collision boxes | aimed-at boxes, in sixteenths: x1 y1 z1 x2 y2 z2\n");
        run.shapes.forEach((state, shape) -> text.append(state).append(" | ").append(shape.collision).append(" | ").append(shape.aim).append('\n'));
        Files.writeString(out, text);
        System.out.println(run.shapes.size() + " states, " + run.wrong.size() + " problems");
        run.wrong.forEach(System.out::println);
        if (!run.wrong.isEmpty()) System.exit(1);
    }

    private void neighborhoods(IBlockState state, Set<IBlockState> sameBlock) {
        IBlockState stone = Blocks.stone.getDefaultState();
        for (IBlockState above : new IBlockState[]{null, stone}) {
            for (int sides = 0; sides < 16; sides++) {
                around(state, above, stone, sides);
                around(state, above, state, sides);
            }
        }
        for (IBlockState other : sameBlock) {
            for (EnumFacing side : EnumFacing.values()) {
                clear();
                client.world.set(AT.offset(side), other);
                record(state);
            }
        }
        clear();
    }

    private void around(IBlockState state, IBlockState above, IBlockState beside, int sides) {
        clear();
        if (above != null) client.world.set(AT.up(), above);
        for (int i = 0; i < 4; i++) if ((sides >> i & 1) != 0) client.world.set(AT.offset(SIDES[i]), beside);
        record(state);
    }

    private void clear() {
        for (EnumFacing side : EnumFacing.values()) client.world.set(AT.offset(side), Blocks.air.getDefaultState());
        client.world.set(AT, Blocks.air.getDefaultState());
    }

    private void record(IBlockState state) {
        client.world.set(AT, state);
        Block block = state.getBlock();
        String key = key(state);
        if (key == null) return;
        List<AxisAlignedBB> collision = boxes(client, AT);
        List<AxisAlignedBB> aim = aim(state, collision);
        Shape shape = new Shape(text(collision, AT), text(aim, AT));
        Shape before = shapes.putIfAbsent(key, shape);
        if (before == null) check(key, block, aim);
        else if (!before.equals(shape)) wrong.add(key + " is both " + before + " and " + shape);
    }

    private String key(IBlockState state) {
        Block block = state.getBlock();
        String key = Block.getIdFromBlock(block) + ":" + block.getMetaFromState(state) + " " + block.getActualState(state, client.world, AT);
        if (block instanceof BlockDoor) {
            boolean lower = state.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER;
            IBlockState other = client.world.getBlockState(lower ? AT.up() : AT.down());
            if (other.getBlock() != block || other.getValue(BlockDoor.HALF) == state.getValue(BlockDoor.HALF)) return null; // half a door
        }
        // the state does not say which way a double chest runs
        if (block == Blocks.chest || block == Blocks.trapped_chest) {
            List<EnumFacing> joined = Arrays.stream(SIDES).filter(side -> client.world.getBlockState(AT.offset(side)).getBlock() == block).toList();
            if (joined.size() > 1) return null; // cannot be placed
            if (joined.size() == 1) return key.replace("]", ",joined=" + joined.getFirst() + "]");
        }
        return key;
    }

    private List<AxisAlignedBB> aim(IBlockState state, List<AxisAlignedBB> collision) {
        Block block = state.getBlock();
        if (!block.canCollideCheck(state, false)) return List.of();
        // a corner is aimed at as if it were straight, which is what it is with nothing beside it: the first neighborhood
        if (block instanceof BlockStairs) return straight.computeIfAbsent(state, first -> List.copyOf(collision));
        // some set their bounds here and nowhere else
        block.collisionRayTrace(client.world, AT, new Vec3(0, 0, 0), new Vec3(0, 1, 0));
        if (block.getBlockBoundsMinX() > block.getBlockBoundsMaxX()) return List.of(); // a vine on nothing
        return List.of(new AxisAlignedBB(
                AT.getX() + block.getBlockBoundsMinX(), AT.getY() + block.getBlockBoundsMinY(), AT.getZ() + block.getBlockBoundsMinZ(),
                AT.getX() + block.getBlockBoundsMaxX(), AT.getY() + block.getBlockBoundsMaxY(), AT.getZ() + block.getBlockBoundsMaxZ()));
    }

    /** The game's own ray has to hit where the boxes we wrote down say it does. */
    private void check(String key, Block block, List<AxisAlignedBB> boxes) {
        if (boxes.isEmpty()) return;
        for (int i = 0; i < 200; i++) {
            Vec3 from = new Vec3(AT.getX() + random.nextDouble() * 6 - 2.5, AT.getY() + random.nextDouble() * 6 - 2.5, AT.getZ() + random.nextDouble() * 6 - 2.5);
            Vec3 to = new Vec3(AT.getX() + random.nextDouble(), AT.getY() + random.nextDouble(), AT.getZ() + random.nextDouble());
            to = from.addVector((to.xCoord - from.xCoord) * 4, (to.yCoord - from.yCoord) * 4, (to.zCoord - from.zCoord) * 4);
            boolean inside = false;
            double nearest = Double.MAX_VALUE;
            for (AxisAlignedBB box : boxes) {
                inside |= box.isVecInside(from);
                MovingObjectPosition hit = box.calculateIntercept(from, to);
                if (hit != null) nearest = Math.min(nearest, hit.hitVec.distanceTo(from));
            }
            if (inside) continue;
            MovingObjectPosition hit = block.collisionRayTrace(client.world, AT, from, to);
            double actual = hit == null ? Double.MAX_VALUE : hit.hitVec.distanceTo(from);
            if (Math.abs(actual - nearest) > 1e-6) {
                wrong.add(key + " is hit at " + actual + ", its boxes say " + nearest);
                return;
            }
        }
    }

    static String collision(Client client, BlockPos pos) { return text(boxes(client, pos), pos); }

    private static List<AxisAlignedBB> boxes(Client client, BlockPos pos) {
        IBlockState state = client.world.getBlockState(pos);
        List<AxisAlignedBB> boxes = new ArrayList<>();
        // a chest collides with whatever bounds the last chest looked at left behind: a bug, so settle them first
        state.getBlock().setBlockBoundsBasedOnState(client.world, pos);
        state.getBlock().addCollisionBoxesToList(client.world, pos, state, new AxisAlignedBB(pos, pos).expand(9, 9, 9), boxes, client.player);
        return boxes;
    }

    private static String text(List<AxisAlignedBB> boxes, BlockPos at) {
        StringBuilder out = new StringBuilder();
        for (AxisAlignedBB box : boxes) {
            if (!out.isEmpty()) out.append(", ");
            double[] edges = {box.minX - at.getX(), box.minY - at.getY(), box.minZ - at.getZ(), box.maxX - at.getX(), box.maxY - at.getY(), box.maxZ - at.getZ()};
            out.append(String.join(" ", Arrays.stream(edges).mapToObj(Shapes::sixteenths).toList()));
        }
        return out.isEmpty() ? "-" : out.toString();
    }

    private static String sixteenths(double edge) {
        double value = edge * 16;
        return value == Math.rint(value) ? String.format(Locale.ROOT, "%.0f", value) : Double.toString(value);
    }
}

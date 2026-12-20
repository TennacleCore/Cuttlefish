package io.github.term4.cuttlefish.legacy;

import java.util.ArrayList;
import java.util.List;

import static io.github.term4.cuttlefish.legacy.Body.floor;

/** A straight look from one point to another, block by block. */
final class Sight {

    /** A way shorter than this along an axis meets no face across it. */
    private static final double SHORTEST = 1.0000000116860974E-7;
    private static final int MOST_BLOCKS = 200;

    private Sight() {}

    /** Where it meets the first block; null if none. */
    static double[] hit(Terrain world, double[] from, double[] to) {
        int[] cell = {floor(from[0]), floor(from[1]), floor(from[2])};
        int[] last = {floor(to[0]), floor(to[1]), floor(to[2])};
        List<Box> outline = new ArrayList<>();
        for (int i = 0; i <= MOST_BLOCKS; i++) {
            outline.clear();
            world.outline(cell[0], cell[1], cell[2], outline);
            for (Box box : outline) {
                double[] met = meet(box, within(cell, from), within(cell, to));
                if (met != null) return new double[]{met[0] + cell[0], met[1] + cell[1], met[2] + cell[2]};
            }
            if (cell[0] == last[0] && cell[1] == last[1] && cell[2] == last[2]) return null;
            from = step(cell, last, from, to);
        }
        return null;
    }

    private static double[] within(int[] cell, double[] point) { return new double[]{point[0] - cell[0], point[1] - cell[1], point[2] - cell[2]}; }

    /** Moves the cell on, and returns where the look enters it: what is left of it is measured from there. */
    private static double[] step(int[] cell, int[] last, double[] from, double[] to) {
        double[] at = {999, 999, 999};
        for (int axis = 0; axis < 3; axis++) {
            if (cell[axis] == last[axis]) continue;
            at[axis] = (edge(cell, last, axis) - from[axis]) / (to[axis] - from[axis]);
            if (at[axis] == 0) at[axis] = -1.0E-4;
        }
        int next = at[0] < at[1] && at[0] < at[2] ? 0 : at[1] < at[2] ? 1 : 2;
        double[] entered = new double[3];
        for (int axis = 0; axis < 3; axis++)
            entered[axis] = axis == next ? edge(cell, last, axis) : from[axis] + (to[axis] - from[axis]) * at[next];
        boolean back = cell[next] > last[next];
        for (int axis = 0; axis < 3; axis++) cell[axis] = floor(entered[axis]);
        if (back) cell[next]--;
        return entered;
    }

    private static double edge(int[] cell, int[] last, int axis) { return cell[axis] < last[axis] ? cell[axis] + 1.0 : cell[axis]; }

    /** The nearest point on a face of the box, also from inside it; null if it misses. */
    static double[] meet(Box box, double[] from, double[] to) {
        double[] min = {box.minX(), box.minY(), box.minZ()}, max = {box.maxX(), box.maxY(), box.maxZ()};
        double[] nearest = null;
        double closest = Double.MAX_VALUE;
        for (int axis = 0; axis < 3; axis++) {
            double way = to[axis] - from[axis];
            if (way * way < SHORTEST) continue;
            for (double face : new double[]{min[axis], max[axis]}) {
                double at = (face - from[axis]) / way;
                if (at < 0 || at > 1 || at >= closest) continue;
                double[] met = new double[3];
                for (int i = 0; i < 3; i++) met[i] = i == axis ? face : from[i] + (to[i] - from[i]) * at;
                if (met[0] < min[0] || met[0] > max[0] || met[1] < min[1] || met[1] > max[1] || met[2] < min[2] || met[2] > max[2]) continue;
                nearest = met;
                closest = at;
            }
        }
        return nearest;
    }
}

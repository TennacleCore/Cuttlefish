package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
//? if >=26.3 {
import net.minecraft.world.entity.PositionPath;
//?}
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

/** Where another body is, tick by tick, as its packets come in. */
public final class OtherChecks extends Checks {

    private static final Vec3 FROM = new Vec3(0, 100, 3), NEAR = new Vec3(0.75, 100, 3), FAR = new Vec3(1.5, 101.5, 3);

    @Override
    protected void run() {
        server("summon cow 0 100 3 {NoAI:1b,Silent:1b,NoGravity:1b,Tags:[\"other\"]}");
        context.waitTicks(10);
        List<List<Step>> modern = all();
        rules("legacy_interpolation");
        List<List<Step>> legacy = all();
        context.runOnClient(client -> Rule.set(Map.of("legacy_interpolation", Map.of("grid", 32.0))));
        double gridded = offGrid();
        rules();
        server("tp @e[tag=other] 0 -500 0");
        context.waitTicks(5);

        equal("legacy_interpolation glide", List.of(step(0.25, 30), step(0.5, 60), step(0.75, 90), step(0.75, 90)), legacy.get(0));
        equal("legacy_interpolation on a repeat", List.of(step(0.25, 30), step(0.4166, 50), step(0.5833, 70), step(0.75, 90)), legacy.get(1));
        equal("legacy_interpolation stops a turn", List.of(step(0.25, 30), new Step(0.6666, 100.5, 30), new Step(1.0833, 101, 30), new Step(1.5, 101.5, 30)), legacy.get(2));
        equal("legacy_interpolation grid 32", 0.7187, gridded);
        equal("modern on a repeat", false, legacy.get(1).equals(modern.get(1)));
        equal("modern turns on", false, modern.get(2).getLast().yaw() == 30);
    }

    private List<List<Step>> all() {
        return List.of(
                glide(body -> body.moveOrInterpolateTo(NEAR, 90, 0), body -> {}),
                glide(body -> body.moveOrInterpolateTo(NEAR, 90, 0), body -> body.moveOrInterpolateTo(NEAR, 90, 0)),
                glide(body -> body.moveOrInterpolateTo(NEAR, 90, 0), OtherChecks::movesOnly));
    }

    private double offGrid() {
        return glide(body -> body.moveOrInterpolateTo(new Vec3(0.73, 100, 3), 0, 0), body -> {}).getLast().x();
    }

    private static void movesOnly(Entity body) {
        //? if >=26.3 {
        body.moveOrInterpolateTo(PositionPath.of(FAR));
        //?} else {
        /*body.moveOrInterpolateTo(FAR);
        *///?}
    }

    private record Step(double x, double y, double yaw) {}

    private static Step step(double x, double yaw) { return new Step(x, 100, yaw); }

    private interface Packet { void arrives(Entity body); }

    /** {@code second} arrives a step after {@code first}. */
    private List<Step> glide(Packet first, Packet second) {
        return context.computeOnClient(client -> {
            Entity body = cow(client);
            body.getInterpolation().cancel();
            body.snapTo(FROM, 0, 0);
            List<Step> steps = new ArrayList<>();
            first.arrives(body);
            for (int i = 0; i < 4; i++) {
                if (i == 1) second.arrives(body);
                body.getInterpolation().interpolate();
                steps.add(new Step(cut(body.getX()), cut(body.getY()), cut(body.getYRot())));
            }
            return steps;
        });
    }

    private static Entity cow(Minecraft client) {
        return StreamSupport.stream(client.level.entitiesForRendering().spliterator(), false)
                .filter(entity -> entity.getType().toString().contains("cow")).findFirst().orElseThrow();
    }

    private static double cut(double value) { return Math.floor(value * 1e4 + 0.01) / 1e4; }
}

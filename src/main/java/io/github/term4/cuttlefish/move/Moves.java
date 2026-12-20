package io.github.term4.cuttlefish.move;

import io.github.term4.cuttlefish.legacy.Body;
import io.github.term4.cuttlefish.legacy.Box;
import io.github.term4.cuttlefish.legacy.Collision;
import io.github.term4.cuttlefish.legacy.Control;
import io.github.term4.cuttlefish.legacy.Fluids;
import io.github.term4.cuttlefish.legacy.Keys;
import io.github.term4.cuttlefish.legacy.Terrain;
import io.github.term4.cuttlefish.legacy.Terrain.Kind;
import io.github.term4.cuttlefish.legacy.Travel;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/** Runs a 1.8 section on the modern player: each one reads what it needs from it and writes back what it changed. */
public final class Moves {

    private static final Vec3 WEB = new Vec3(0.25, 0.05000000074505806, 0.25);

    private final LocalPlayer player;
    private final Terrain world;
    private final Control control = new Control();
    private final Body body = new Body();

    private Collision.Step step;
    private double stoodX, stoodZ;
    private float airSpeed = Travel.airSpeed(false);

    public Moves(LocalPlayer player) {
        this.player = player;
        this.world = new LevelTerrain(player);
    }

    /** The player you control, if the rule is on; null for every other entity. */
    public static Moves on(Rule rule, Object entity) {
        return rule.on() && entity instanceof Moving moving ? moving.cuttlefish$moves() : null;
    }

    private Body read() {
        Vec3 motion = player.getDeltaMovement();
        body.x = player.getX();
        body.y = player.getY();
        body.z = player.getZ();
        body.box = box();
        body.motionX = motion.x;
        body.motionY = motion.y;
        body.motionZ = motion.z;
        body.yaw = player.getYRot();
        body.onGround = player.onGround();
        body.hitWall = player.horizontalCollision;
        body.sprinting = player.isSprinting();
        body.using = player.isUsingItem() && !player.isPassenger();
        body.flying = player.getAbilities().flying;
        body.mayFly = player.getAbilities().mayfly;
        body.walkSpeed = player.getSpeed();
        body.food = player.getFoodData().getFoodLevel();
        body.blind = player.hasEffect(MobEffects.BLINDNESS);
        return body;
    }

    /** The box it settled in, for as long as it stands there: a change of pose rebuilds the player's own. */
    private Box box() {
        Box now = legacy(player.getBoundingBox());
        if (step == null || player.getX() != stoodX || player.getY() != step.box().minY() || player.getZ() != stoodZ) return now;
        Box kept = step.box();
        double top = Math.abs(now.maxY() - kept.maxY()) < 1.0E-6 ? kept.maxY() : now.maxY();
        return new Box(kept.minX(), kept.minY(), kept.minZ(), kept.maxX(), top, kept.maxZ());
    }

    private void write() { player.setDeltaMovement(body.motionX, body.motionY, body.motionZ); }

    private Keys keys() {
        var keys = player.input.keyPresses;
        return new Keys(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), keys.shift(), keys.sprint());
    }

    public static Box legacy(AABB box) { return new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ); }

    public static AABB modern(Box box) { return new AABB(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()); }

    public Vec2 input() {
        Body b = read();
        walk(b);
        return new Vec2(b.strafe * 0.98F, b.forward * 0.98F);
    }

    private void walk(Body b) { control.walk(b, keys(), Rule.LEGACY_INPUT.get("sneak"), Rule.LEGACY_INPUT.get("item_use")); }

    public void ageSprint() {
        Body b = read();
        control.age(b);
        if (b.sprinting != player.isSprinting()) player.setSprinting(b.sprinting);
    }

    public void sprint() {
        Body b = read();
        walk(b);
        control.sprint(b, keys());
        if (b.sprinting != player.isSprinting()) player.setSprinting(b.sprinting);
    }

    public void unstick(double x, double z) {
        Control.unstick(read(), world, x, z);
        write();
    }

    public Vec3 cut() {
        double below = Rule.LEGACY_MOMENTUM.get("cutoff");
        Vec3 motion = player.getDeltaMovement();
        return new Vec3(Travel.cut(motion.x, below), Travel.cut(motion.y, below), Travel.cut(motion.z, below));
    }

    public void jump(float blockFactor) {
        Body b = read();
        var boost = player.getEffect(MobEffects.JUMP_BOOST);
        b.jumpBoost = boost == null ? 0 : boost.getAmplifier() + 1;
        Travel.jump(b, (float) player.getAttributeValue(Attributes.JUMP_STRENGTH) * blockFactor);
        write();
    }

    public void push(float speed, Vec3 input) {
        Travel.push(steered(input), speed);
        write();
    }

    private Body steered(Vec3 input) {
        Body b = read();
        b.strafe = (float) input.x;
        b.forward = (float) input.z;
        return b;
    }

    public float groundSpeed(float slipperiness) { return Travel.groundSpeed(player.getSpeed(), slipperiness * 0.91F); }

    public BlockPos floor() { return BlockPos.containing(player.getX(), Math.floor(player.getBoundingBox().minY) - 1, player.getZ()); }

    public float airSpeed() { return airSpeed; }

    /** The last thing in a tick. */
    public void ageAirSpeed() { airSpeed = Travel.airSpeed(player.isSprinting()); }

    public Vec3 climb(Vec3 motion) {
        Body b = read();
        b.motionX = motion.x;
        b.motionY = motion.y;
        b.motionZ = motion.z;
        b.sneaking = player.isShiftKeyDown();
        Travel.climb(b);
        return new Vec3(b.motionX, b.motionY, b.motionZ);
    }

    public Vec3 holdEdge(Vec3 motion) {
        if (!player.onGround() || !player.isShiftKeyDown()) return motion;
        double[] kept = Collision.holdEdge(read().box, world, motion.x, motion.z, Rule.SNEAK_EDGE.get("drop"));
        return new Vec3(kept[0], motion.y, kept[1]);
    }

    public Vec3 collide(Vec3 motion) {
        step = Collision.collide(read().box, world, motion.x, motion.y, motion.z, player.onGround(), player.maxUpStep());
        return new Vec3(step.x(), step.y(), step.z());
    }

    /** Keeps the box a step ended in: one rebuilt from the position is off by a last bit, and then walks through the wall. */
    public void settle() {
        Box box = step.box();
        stoodX = (box.minX() + box.maxX()) / 2;
        stoodZ = (box.minZ() + box.maxZ()) / 2;
        player.setPos(stoodX, box.minY(), stoodZ);
        player.setBoundingBox(modern(box));
    }

    public void web() {
        if (Collision.inWeb(read(), world)) player.makeStuckInBlock(Blocks.COBWEB.defaultBlockState(), WEB);
    }

    public Kind floorKind() { return Collision.floorKind(read(), world); }

    /** @param fell its motion before anything bounced it */
    public void landOnSlime(double fell) {
        Body b = read();
        Kind floor = Collision.floorKind(b, world);
        b.motionY = fell;
        b.sneaking = player.isShiftKeyDown();
        Collision.land(b, floor);
        if (b.onGround && !b.flying) Collision.walkOn(b, floor);
        write();
    }

    public void soulSand() {
        Collision.soulSand(read(), world);
        write();
    }

    public boolean inWater() { return body.inWater; }

    public boolean inLava() { return Fluids.inLava(read(), world); }

    public void water() {
        Fluids.water(read(), world, Rule.LEGACY_FLUIDS.get("current"));
        write();
    }

    /** A step into water counts at once, and is pushed a second time that tick. */
    public void enterWater() {
        if (!body.inWater) water();
    }

    public void travelFluid(Vec3 input) {
        Body b = steered(input);
        b.depthStrider = (float) player.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) * 3.0F;
        if (b.inWater) Fluids.travelWater(b, world, this::move);
        else Fluids.travelLava(b, world, this::move);
        write();
    }

    private void move(Body b, Terrain world) {
        write();
        player.move(MoverType.SELF, player.getDeltaMovement());
        read();
    }
}

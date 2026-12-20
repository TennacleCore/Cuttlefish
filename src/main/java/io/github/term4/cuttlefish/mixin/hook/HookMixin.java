package io.github.term4.cuttlefish.mixin.hook;

import io.github.term4.cuttlefish.hook.Flight;
import io.github.term4.cuttlefish.legacy.Body;
import io.github.term4.cuttlefish.legacy.Box;
import io.github.term4.cuttlefish.legacy.Hook;
import io.github.term4.cuttlefish.move.LevelTerrain;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(FishingHook.class)
abstract class HookMixin extends Projectile implements Flight {

    /** Ticks before its own player is in the way too. */
    private static final int CLEAR_OF_OWNER = 5;

    @Shadow public abstract Player getPlayerOwner();

    private Hook cuttlefish$hook;

    private HookMixin(EntityType<? extends Projectile> type, Level level) { super(type, level); }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$fly(CallbackInfo ci) {
        Hook hook = cuttlefish$hook();
        if (hook == null) return;
        ci.cancel();
        super.tick();
        if (getPlayerOwner() == null) {
            discard();
            return;
        }
        Body b = hook.body;
        // a long teleport sets it directly
        if (b.x != getX() || b.y != getY() || b.z != getZ()) hook.place(getX(), getY(), getZ());
        hook.tick(new LevelTerrain(this), this::cuttlefish$near, random::nextFloat);
        setPos(b.x, b.y, b.z);
        setDeltaMovement(b.motionX, b.motionY, b.motionZ);
        setOnGround(b.onGround);
        horizontalCollision = b.hitWall;
    }

    private void cuttlefish$near(Box area, int flown, List<Box> out) {
        for (Entity other : level().getEntities(this, Moves.modern(area), entity -> entity.isPickable() && !entity.isSpectator()))
            if (other != getPlayerOwner() || flown >= CLEAR_OF_OWNER) out.add(Moves.legacy(other.getBoundingBox()));
    }

    /** Null without the rule. */
    private Hook cuttlefish$hook() {
        if (!Rule.LEGACY_HOOK_PHYSICS.on() || !level().isClientSide()) {
            cuttlefish$hook = null;
        } else if (cuttlefish$hook == null) {
            Vec3 motion = getDeltaMovement();
            cuttlefish$hook = new Hook();
            cuttlefish$hook.place(getX(), getY(), getZ());
            cuttlefish$hook.velocity(motion.x, motion.y, motion.z);
        }
        return cuttlefish$hook;
    }

    @Override
    public boolean cuttlefish$moveTo(Vec3 position) {
        Hook hook = cuttlefish$hook();
        if (hook != null) hook.moveTo(position.x, position.y, position.z);
        return hook != null;
    }

    @Override
    public void lerpMotion(Vec3 motion) {
        super.lerpMotion(motion);
        Hook hook = cuttlefish$hook();
        if (hook != null) hook.velocity(motion.x, motion.y, motion.z);
    }
}

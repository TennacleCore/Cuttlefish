package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import org.jspecify.annotations.Nullable;

public final class Flames {

    private Flames() {}

    /** The box a burning player's fire fills, or null for its own. A 1.8 player's box never changes with its pose. */
    public static @Nullable EntityDimensions standing(EntityRenderState state) {
        if (Setting.FLAMES.value().equals("modern") || !(state instanceof AvatarRenderState avatar) || Minecraft.getInstance().level == null) return null;
        Entity entity = Minecraft.getInstance().level.getEntity(avatar.id);
        return entity != null ? entity.getDimensions(Pose.STANDING) : null;
    }
}

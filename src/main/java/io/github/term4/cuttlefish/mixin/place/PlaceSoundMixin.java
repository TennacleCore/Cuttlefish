package io.github.term4.cuttlefish.mixin.place;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.4 {
import net.minecraft.core.Holder;
//?}

/** {@link Rule#SERVER_PLACE_SOUND}: the server's copy is the one heard. */
@Mixin(BlockItem.class)
abstract class PlaceSoundMixin {

    //? if >=26.4 {
    @WrapWithCondition(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;"
            + "Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private boolean cuttlefish$own(Level level, @Nullable Entity except, BlockPos pos, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch) {
        return !(level.isClientSide() && Rule.SERVER_PLACE_SOUND.on());
    }
    //?} else {
    /*@WrapWithCondition(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;"
            + "Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private boolean cuttlefish$own(Level level, @Nullable Entity except, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch) {
        return !(level.isClientSide() && Rule.SERVER_PLACE_SOUND.on());
    }
    *///?}
}

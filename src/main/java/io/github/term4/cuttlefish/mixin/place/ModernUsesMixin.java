package io.github.term4.cuttlefish.mixin.place;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.place.ModernUses;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The click is still sent: what it does is the server's to say. */
@Mixin(MultiPlayerGameMode.class)
abstract class ModernUsesMixin {

    @WrapOperation(method = "performUseItemOn", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/item/ItemStack;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult cuttlefish$item(ItemStack held, UseOnContext use, Operation<InteractionResult> original) {
        return Rule.MODERN_USES_OFF.on() && ModernUses.item(held) ? InteractionResult.PASS : original.call(held, use);
    }

    @WrapOperation(method = "performUseItemOn", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/block/state/BlockState;useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult cuttlefish$block(BlockState state, ItemStack held, Level level, Player player, InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> original) {
        return Rule.MODERN_USES_OFF.on() && ModernUses.block(state) ? InteractionResult.PASS : original.call(state, held, level, player, hand, hit);
    }

    @WrapOperation(method = "performUseItemOn", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/block/state/BlockState;useWithoutItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult cuttlefish$emptyHand(BlockState state, Level level, Player player, BlockHitResult hit, Operation<InteractionResult> original) {
        return Rule.MODERN_USES_OFF.on() && ModernUses.emptyHand(state) ? InteractionResult.PASS : original.call(state, level, player, hit);
    }
}

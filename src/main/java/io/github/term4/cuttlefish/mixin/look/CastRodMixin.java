package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemModelResolver.class)
abstract class CastRodMixin {

    // not at class load: items have no components yet
    @Unique private static ItemStack stick;

    @ModifyVariable(method = "updateForLiving", at = @At("HEAD"), argsOnly = true)
    private ItemStack cuttlefish$stick(ItemStack item, @Local(argsOnly = true) ItemDisplayContext context, @Local(argsOnly = true) LivingEntity entity) {
        if (Setting.CAST_ROD.value().equals("modern") || context.firstPerson() || !item.is(Items.FISHING_ROD)) return item;
        return entity instanceof Player player && player.fishing != null ? stick() : item;
    }

    @Unique
    private static ItemStack stick() {
        if (stick == null) stick = new ItemStack(Items.STICK);
        return stick;
    }
}

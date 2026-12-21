package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.util.random.WeightedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
//? if >=26.2 {
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
//?} else {
/*import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.resources.model.WeightedVariants;
*///?}

@Mixin(WeightedVariants.class)
public interface WeightedVariantsAccessor {

    @Accessor("list")
    WeightedList<BlockStateModel> cuttlefish$list();
}

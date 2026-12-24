package dev.sword_sparks.jolasveinar.block;

import dev.sword_sparks.jolasveinar.Jolasveinar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PlacedBootsBlockEntity extends ShoeBlockEntity {

    public PlacedBootsBlockEntity(BlockPos pos, BlockState state) {
        super(Jolasveinar.PLACED_BOOTS_ENTITY.get(), pos, state);
    }
}

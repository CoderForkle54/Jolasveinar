package dev.sword_sparks.jolasveinar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** A pair of placed leather boots. Same behaviour as the shoe, different registered block entity. */
public class PlacedBootsBlock extends ShoeBlock {

    public static BlockBehaviour.Properties defaultProperties() {
        return ShoeBlock.defaultProperties();
    }

    public PlacedBootsBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlacedBootsBlockEntity(pos, state);
    }
}

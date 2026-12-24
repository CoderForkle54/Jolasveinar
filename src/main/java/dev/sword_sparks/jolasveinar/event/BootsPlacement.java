package dev.sword_sparks.jolasveinar.event;

import dev.sword_sparks.jolasveinar.Jolasveinar;
import dev.sword_sparks.jolasveinar.block.ShoeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Right-clicking a block with leather boots places the boots block on the clicked face. */
public final class BootsPlacement {
    private BootsPlacement() {}

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.LEATHER_BOOTS)) return;

        Level level = event.getLevel();
        Player player = event.getEntity();

        Direction face = event.getFace();
        if (face == null) return;
        if (!level.mayInteract(player, event.getPos())) return;

        BlockPos placePos = event.getPos().relative(face);
        if (!level.getBlockState(placePos).isAir()) return;

        BlockState boots = Jolasveinar.PLACED_BOOTS.get().defaultBlockState()
                .setValue(ShoeBlock.FACING, player.getDirection().getOpposite());
        if (!boots.canSurvive(level, placePos)) return;

        if (!level.isClientSide()) {
            level.setBlock(placePos, boots, Block.UPDATE_ALL);
            level.playSound(null, placePos, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 0.8F, 1.0F);
            if (!player.hasInfiniteMaterials()) stack.shrink(1);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}

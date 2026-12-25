package dev.sword_sparks.jolasveinar.event;

import dev.sword_sparks.jolasveinar.Jolasveinar;
import dev.sword_sparks.jolasveinar.block.ShoeBlock;
import dev.sword_sparks.jolasveinar.block.ShoeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Right-clicking a block with any boots places the placed_boots block on the clicked face. */
public final class BootsPlacement {
    private BootsPlacement() {}

    /**
     * Every boots item the game can currently hand us: the FOOT_ARMOR tag (leather, chainmail,
     * iron, golden, diamond, netherite, plus any modded entry in the tag) and anything the game
     * resolves to the feet slot via the equippable component (covers modded boots that don't
     * add themselves to the tag).
     */
    private static boolean isBoots(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(ItemTags.FOOT_ARMOR)) return true;
        return LivingEntity.getEquipmentSlotForItem(stack) == EquipmentSlot.FEET;
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!isBoots(stack)) return;
        // Optional: uncomment to require sneaking, so boots don't hijack chests, doors, etc.
        // if (!event.getEntity().isShiftKeyDown()) return;

        Level level = event.getLevel();
        Player player = event.getEntity();

        Direction face = event.getFace();
        if (face == null) return;
        if (!level.mayInteract(player, event.getPos())) return;

        BlockPos placePos = event.getPos().relative(face);
        BlockState existing = level.getBlockState(placePos);
        if (!existing.isAir() && !existing.canBeReplaced()) return;

        // player.getDirection() (not .getOpposite()): toe points away from the placer,
        // the same way a placed block faces the way the placer was looking.
        BlockState boots = Jolasveinar.PLACED_BOOTS.get().defaultBlockState()
                .setValue(ShoeBlock.FACING, player.getDirection());
        if (!boots.canSurvive(level, placePos)) return;

        if (!level.isClientSide()) {
            level.setBlock(placePos, boots, Block.UPDATE_ALL);
            // setBlock skips setPlacedBy, so record the owner explicitly.
            if (level.getBlockEntity(placePos) instanceof ShoeBlockEntity be) {
                be.setOwner(player.getUUID());
            }
            level.playSound(null, placePos, SoundEvents.ARMOR_EQUIP_LEATHER,
                    SoundSource.BLOCKS, 0.8F, 1.0F);
            if (!player.hasInfiniteMaterials()) stack.shrink(1);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}

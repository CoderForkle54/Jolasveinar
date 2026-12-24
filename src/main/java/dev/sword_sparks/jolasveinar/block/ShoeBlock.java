package dev.sword_sparks.jolasveinar.block;

import dev.sword_sparks.jolasveinar.Jolasveinar;
import dev.sword_sparks.jolasveinar.JolasveinarConfig;
import dev.sword_sparks.jolasveinar.Tags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class ShoeBlock extends Block implements EntityBlock {

    public enum Contents implements StringRepresentable {
        EMPTY("empty"), OFFERING("offering"), GIFT("gift"), POTATO("potato");

        private final String name;

        Contents(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final EnumProperty<Contents> CONTENTS = EnumProperty.create("contents", Contents.class);

    /** Borrowed from vanilla so we don't name DirectionProperty (not resolvable at its 1.21 path). */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public static BlockBehaviour.Properties defaultProperties() {
        // No .sound(...): block sounds became data-driven in 26.4.
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(0.4F)
                .noOcclusion();
    }

    public ShoeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTENTS, Contents.EMPTY));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONTENTS);
    }

    // ---- placement / survival ---------------------------------------------

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
        return canSurvive(state, level, pos) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return false;
        return !JolasveinarConfig.requireWindow() || hasWindowNearby(level, pos);
    }

    private static boolean hasWindowNearby(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(dir)).is(Tags.WINDOWS)) return true;
        }
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (!state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof ShoeBlockEntity be && placer instanceof Player player) {
            be.setOwner(player.getUUID());
        }
    }

    // ---- interaction -------------------------------------------------------

    /**
     * Holding an item: leave one as tonight's offering, but only while the shoe is empty.
     * An empty hand returns TRY_WITH_EMPTY_HAND so useWithoutItem runs and the gift can be taken.
     */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level.getBlockEntity(pos) instanceof ShoeBlockEntity be)) return InteractionResult.PASS;
        if (!be.offering().isEmpty() || !be.gift().isEmpty()) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            be.setOffering(stack.copyWithCount(1));
            if (!player.hasInfiniteMaterials()) stack.shrink(1);
            player.sendOverlayMessage(Component.translatable("message.jolasveinar.offering_placed"));
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Empty hand: take whatever the lad left overnight. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ShoeBlockEntity be)) return InteractionResult.PASS;
        if (be.gift().isEmpty()) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            ItemStack gift = be.takeGift();
            if (!gift.isEmpty()) {
                if (!player.addItem(gift)) popResource(level, pos, gift);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // ---- removal -----------------------------------------------------------

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
                                               boolean movedByPiston) {
        if (level.getBlockEntity(pos) instanceof ShoeBlockEntity be) {
            popResource(level, pos, be.offering());
            popResource(level, pos, be.gift());
        }
    }

    // ---- block entity ------------------------------------------------------

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShoeBlockEntity(Jolasveinar.SHOE_ENTITY.get(), pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        // Not tied to a specific type: ShoeBlockEntity and its PlacedBootsBlockEntity
        // subclass both tick here; the instanceof keeps the cast honest.
        if (level.isClientSide()) return null;
        return (lvl, pos, st, be) -> {
            if (be instanceof ShoeBlockEntity shoe) ShoeBlockEntity.serverTick(lvl, pos, st, shoe);
        };
    }

    public static Contents contentsFor(ItemStack offering, ItemStack gift) {
        if (!gift.isEmpty()) return gift.is(Items.POTATO) ? Contents.POTATO : Contents.GIFT;
        return offering.isEmpty() ? Contents.EMPTY : Contents.OFFERING;
    }
}

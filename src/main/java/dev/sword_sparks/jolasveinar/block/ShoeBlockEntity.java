package dev.sword_sparks.jolasveinar.block;

import dev.sword_sparks.jolasveinar.Jolasveinar;
import dev.sword_sparks.jolasveinar.JolasveinarConfig;
import dev.sword_sparks.jolasveinar.season.GiftTable;
import dev.sword_sparks.jolasveinar.season.SeasonClock;
import dev.sword_sparks.jolasveinar.season.YuleLad;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

public class ShoeBlockEntity extends BlockEntity {

    private ItemStack offering = ItemStack.EMPTY;
    private ItemStack gift = ItemStack.EMPTY;
    /** Night key this sandal already resolved for, so one night is never paid twice. */
    private long resolvedNightKey = Long.MIN_VALUE;
    private UUID owner;

    public ShoeBlockEntity(BlockPos pos, BlockState state) {
        this(Jolasveinar.SHOE_ENTITY.get(), pos, state);
    }

    protected ShoeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // ---- state -------------------------------------------------------------

    public ItemStack offering() { return offering; }
    public ItemStack gift() { return gift; }
    public UUID owner() { return owner; }

    public void setOffering(ItemStack stack) {
        this.offering = stack;
        setChanged();
        refreshBlockState();
    }

    public ItemStack takeGift() {
        ItemStack taken = gift;
        gift = ItemStack.EMPTY;
        setChanged();
        refreshBlockState();
        return taken;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    // ---- persistence -------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Offering", ItemStack.OPTIONAL_CODEC, offering);
        output.store("Gift", ItemStack.OPTIONAL_CODEC, gift);
        output.putLong("ResolvedNightKey", resolvedNightKey);
        if (owner != null) output.putString("Owner", owner.toString());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        offering = input.read("Offering", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        gift = input.read("Gift", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        resolvedNightKey = input.getLongOr("ResolvedNightKey", Long.MIN_VALUE);

        String ownerString = input.getStringOr("Owner", "");
        owner = null;
        if (!ownerString.isEmpty()) {
            try {
                owner = UUID.fromString(ownerString);
            } catch (IllegalArgumentException ignored) {
                // corrupt owner tag: drop it rather than crash the chunk load
            }
        }
    }

    // ---- ticking / resolution ---------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, ShoeBlockEntity be) {
        if (!(level instanceof ServerLevel server)) return;
        if (server.getGameTime() % 20L != 0L) return;

        SeasonClock.Night night = SeasonClock.get(server).currentNight(server);
        if (night.active() && night.key() != be.resolvedNightKey) {
            be.resolvedNightKey = night.key();
            be.resolveNight(server, night);
        }
        be.refreshBlockState();
    }

    /**
     * The lad visits. Offering present -> GiftTable roll; offering absent -> raw potato
     * when bareGivesPotato is on. An uncollected gift is never overwritten.
     */
    private void resolveNight(ServerLevel level, SeasonClock.Night night) {
        if (!gift.isEmpty()) return;
        YuleLad lad = YuleLad.forNight(night.index());

        if (!offering.isEmpty()) {
            ItemStack offered = offering;
            gift = GiftTable.roll(lad, offered, level.getRandom());
            offering = ItemStack.EMPTY;
            if (JolasveinarConfig.logNightRolls()) {
                Jolasveinar.LOGGER.info("Night {} ({}) took {} at {} and left {}",
                        night.index(), lad.icelandic(), offered, worldPosition, gift);
            }
        } else if (JolasveinarConfig.bareGivesPotato()) {
            gift = new ItemStack(Items.POTATO);
            if (JolasveinarConfig.logNightRolls()) {
                Jolasveinar.LOGGER.info("Night {} ({}): bare shoe at {} -> potato",
                        night.index(), lad.icelandic(), worldPosition);
            }
        } else {
            return;
        }
        setChanged();
    }

    public void refreshBlockState() {
        if (level == null) return;
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof ShoeBlock)) return;
        ShoeBlock.Contents wanted = ShoeBlock.contentsFor(offering, gift);
        if (state.getValue(ShoeBlock.CONTENTS) != wanted) {
            level.setBlock(worldPosition, state.setValue(ShoeBlock.CONTENTS, wanted), Block.UPDATE_ALL);
        }
    }
}

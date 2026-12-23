package dev.sword_sparks.jolasveinar;

import com.mojang.logging.LogUtils;
import dev.sword_sparks.jolasveinar.block.PlacedBootsBlock;
import dev.sword_sparks.jolasveinar.block.PlacedBootsBlockEntity;
import dev.sword_sparks.jolasveinar.block.ShoeBlock;
import dev.sword_sparks.jolasveinar.block.ShoeBlockEntity;
import dev.sword_sparks.jolasveinar.client.ClientSetup;
import dev.sword_sparks.jolasveinar.command.JolasveinarCommands;
import dev.sword_sparks.jolasveinar.config.JolasveinarConfig;
import dev.sword_sparks.jolasveinar.event.BootsPlacement;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(Jolasveinar.MOD_ID)
public final class Jolasveinar {

    public static final String MOD_ID = "jolasveinar";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    // The shoe block, its item, and its block entity.
    public static final DeferredBlock<ShoeBlock> SHOE =
            BLOCKS.registerBlock("shoe", ShoeBlock::new, ShoeBlock.defaultProperties());

    public static final DeferredItem<BlockItem> SHOE_ITEM =
            ITEMS.registerSimpleBlockItem("shoe", SHOE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShoeBlockEntity>> SHOE_ENTITY =
            BLOCK_ENTITIES.register("shoe", () ->
                    BlockEntityType.Builder.of(ShoeBlockEntity::new, SHOE.get()).build(null));

    // Placed boots: block + block entity only, no item of its own.
    public static final DeferredBlock<PlacedBootsBlock> PLACED_BOOTS =
            BLOCKS.registerBlock("placed_boots", PlacedBootsBlock::new, PlacedBootsBlock.defaultProperties());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlacedBootsBlockEntity>> PLACED_BOOTS_ENTITY =
            BLOCK_ENTITIES.register("placed_boots", () ->
                    BlockEntityType.Builder.of(PlacedBootsBlockEntity::new, PLACED_BOOTS.get()).build(null));

    // Your own creative tab.
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> JOLASVEINAR_COLLECTION =
            CREATIVE_MODE_TABS.register("jolasveinar_collection", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.jolasveinar.collection"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> SHOE_ITEM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> output.accept(SHOE_ITEM.get()))
                    .build());

    public Jolasveinar(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, JolasveinarConfig.SPEC, "jolasveinar-common.toml");

        NeoForge.EVENT_BUS.addListener(JolasveinarCommands::register);
        NeoForge.EVENT_BUS.addListener(BootsPlacement::onRightClickBlock);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.register(modEventBus);
        }
    }
}
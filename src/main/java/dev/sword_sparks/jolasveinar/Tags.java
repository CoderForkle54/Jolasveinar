package dev.sword_sparks.jolasveinar;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class Tags {
    private Tags() {}

    /** Blocks that count as a window for shoe/boots placement. */
    public static final TagKey<Block> WINDOWS = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(Jolasveinar.MOD_ID, "windows"));

    /** Offerings the Yule Lads consider treats. */
    public static final TagKey<Item> TREATS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(Jolasveinar.MOD_ID, "treats"));
}

package dev.sword_sparks.jolasveinar.season;

import dev.sword_sparks.jolasveinar.Jolasveinar;
import dev.sword_sparks.jolasveinar.Tags;
import dev.sword_sparks.jolasveinar.JolasveinarConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class GiftTable {
    private GiftTable() {}

    public static boolean isTreat(ItemStack stack) {
        return stack.is(Tags.TREATS);
    }

    /** Resolves the configured premium ids, skipping anything that isn't a known item. */
    private static List<Item> premiumPool() {
        List<Item> pool = new ArrayList<>();
        for (String id : JolasveinarConfig.premiumGiftIds()) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            if (rl == null) continue;
            BuiltInRegistries.ITEM.getOptional(rl).ifPresent(pool::add);
        }
        return pool;
    }

    /** Turns an offering into the night's gift. Never returns an empty stack. */
    public static ItemStack roll(YuleLad lad, ItemStack offering, RandomSource random) {
        boolean treat = isTreat(offering);

        if (treat && JolasveinarConfig.treatBonusChance() > 0.0D) {
            List<Item> pool = premiumPool();
            if (!pool.isEmpty() && random.nextDouble() < JolasveinarConfig.treatBonusChance()) {
                ItemStack premium = new ItemStack(pool.get(random.nextInt(pool.size())));
                Jolasveinar.LOGGER.debug("Yule gift: treat bonus -> {}", premium);
                return premium;
            }
        }

        ItemStack gift = new ItemStack(lad.signatureGift());
        if (gift.getMaxStackSize() > 1) {
            int count = treat ? 2 + random.nextInt(2) : 1 + random.nextInt(2);
            gift.setCount(Math.min(count, gift.getMaxStackSize()));
        }
        return gift;
    }
}
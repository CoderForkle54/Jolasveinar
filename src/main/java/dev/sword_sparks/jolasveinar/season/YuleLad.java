package dev.sword_sparks.jolasveinar.season;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Locale;

/**
 * The thirteen Jólasveinar, in arrival order. Night 1 is the first morning of gifts
 * (12 December in the traditional calendar).
 */
public enum YuleLad {
    STEKKJARSTAUR(1, "Stekkjarstaur", "Sheepfold-Claw", Items.WHITE_WOOL),
    GILJAGAUR(2, "Giljagaur", "Gully-Gawk", Items.WHEAT),
    STUFUR(3, "Stúfur", "Stubby", Items.BREAD),
    THVORUSLEIKIR(4, "Þvörusleikir", "Spoon-Licker", Items.WOODEN_SPOON),
    POTTASKEFILL(5, "Pottaskefill", "Pot-Scraper", Items.BUCKET),
    ASKASLEIKIR(6, "Askasleikir", "Bowl-Licker", Items.BOWL),
    HURDASKELLIR(7, "Hurðaskellir", "Door-Slammer", Items.OAK_DOOR),
    SKYRGAMUR(8, "Skyrgámur", "Skyr-Gobbler", Items.MILK_BUCKET),
    BJUGNAKRAEKIR(9, "Bjúgnakrækir", "Sausage-Swiper", Items.COOKED_PORKCHOP),
    GLUGGAGAEGIR(10, "Gluggagægir", "Window-Peeper", Items.SPYGLASS),
    GATTATHREFUR(11, "Gáttaþefur", "Doorway-Sniffer", Items.PUMPKIN_PIE),
    KETKROKUR(12, "Ketkrókur", "Meat-Hook", Items.COOKED_BEEF),
    KERTASNIKIR(13, "Kertasníkir", "Candle-Stealer", Items.CANDLE);

    public static final int NIGHT_COUNT = 13;

    private static final YuleLad[] BY_NIGHT = new YuleLad[NIGHT_COUNT];
    static {
        for (YuleLad lad : values()) BY_NIGHT[lad.night - 1] = lad;
    }

    private final int night;
    private final String icelandic;
    private final String epithet;
    private final Item signatureGift;

    YuleLad(int night, String icelandic, String epithet, Item signatureGift) {
        this.night = night;
        this.icelandic = icelandic;
        this.epithet = epithet;
        this.signatureGift = signatureGift;
    }

    public int night() { return night; }
    public String icelandic() { return icelandic; }
    public String epithet() { return epithet; }
    public Item signatureGift() { return signatureGift; }

    public Component displayName() {
        return Component.translatable("jolasveinar.lad." + name().toLowerCase(Locale.ROOT));
    }

    /** Clamps out-of-range nights so a corrupt clock can't throw. */
    public static YuleLad forNight(int night) {
        return BY_NIGHT[Math.min(Math.max(night, 1), NIGHT_COUNT) - 1];
    }
}
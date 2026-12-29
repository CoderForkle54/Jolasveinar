package dev.sword_sparks.jolasveinar;

import dev.sword_sparks.jolasveinar.season.CycleMode;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Configuration for the Jólasveinar season.
 *
 * <p>Read every value through the accessors below: they fall back to the documented default while
 * {@link #SPEC} has not been loaded yet, so callers never need to guard for that themselves.</p>
 */
public final class JolasveinarConfig {
    private JolasveinarConfig() {}

    public static final ModConfigSpec SPEC;

    // Defaults: the single source of truth, used by both the spec definition and the accessor fallbacks.

    private static final CycleMode DEFAULT_CYCLE_MODE = CycleMode.IN_GAME_NIGHT;
    private static final boolean DEFAULT_AUTO_START = true;
    private static final int DEFAULT_REAL_DATES_MONTH = 12;
    private static final int DEFAULT_REAL_DATES_FIRST_MORNING = 12;
    private static final boolean DEFAULT_REQUIRE_WINDOW = true;
    private static final boolean DEFAULT_BARE_GIVES_POTATO = true;
    private static final double DEFAULT_TREAT_BONUS_CHANCE = 0.35D;
    private static final int DEFAULT_COMMAND_PERMISSION = 2;
    private static final boolean DEFAULT_LOG_NIGHT_ROLLS = false;

    public static final List<String> DEFAULT_PREMIUM_GIFTS = List.of(
            "minecraft:gold_ingot",
            "minecraft:amethyst_shard",
            "minecraft:honey_bottle",
            "minecraft:candle",
            "minecraft:spyglass");

    // Spec values.

    private static final ModConfigSpec.EnumValue<CycleMode> CYCLE_MODE;
    private static final ModConfigSpec.BooleanValue AUTO_START;
    private static final ModConfigSpec.IntValue REAL_DATES_MONTH;
    private static final ModConfigSpec.IntValue REAL_DATES_FIRST_MORNING;

    private static final ModConfigSpec.BooleanValue REQUIRE_WINDOW;
    private static final ModConfigSpec.BooleanValue BARE_GIVES_POTATO;

    private static final ModConfigSpec.DoubleValue TREAT_BONUS_CHANCE;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> PREMIUM_GIFTS;

    private static final ModConfigSpec.IntValue COMMAND_PERMISSION;
    private static final ModConfigSpec.BooleanValue LOG_NIGHT_ROLLS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("When the thirteen nights happen.").push("season");
        CYCLE_MODE = builder
                .comment("IN_GAME_NIGHT: the thirteen nights run on Minecraft's day/night cycle; a new Yule night",
                        "starts at each nightfall (dayTime 13000) and the lad visits during that night.",
                        "REAL_DATES: the thirteen nights follow the real calendar.")
                .defineEnum("cycleMode", DEFAULT_CYCLE_MODE);
        AUTO_START = builder
                .comment("IN_GAME_NIGHT only: start the season at the next nightfall after the first shoe/boots is placed.")
                .define("autoStartOnFirstShoe", DEFAULT_AUTO_START);
        REAL_DATES_MONTH = builder
                .comment("REAL_DATES only: month (1-12) of the first gift morning.")
                .defineInRange("realDatesMonth", DEFAULT_REAL_DATES_MONTH, 1, 12);
        REAL_DATES_FIRST_MORNING = builder
                .comment("REAL_DATES only: day of month of the first gift morning (Stekkjarstaur).")
                .defineInRange("realDatesFirstMorningDay", DEFAULT_REAL_DATES_FIRST_MORNING, 1, 28);
        builder.pop();

        builder.comment("Placement and resolution rules for shoes and placed boots.").push("shoe");
        REQUIRE_WINDOW = builder
                .comment("A shoe/boots block only stays placed while a block from #jolasveinar:windows is beside it.")
                .define("requireWindow", DEFAULT_REQUIRE_WINDOW);
        BARE_GIVES_POTATO = builder
                .comment("An empty shoe gets a raw potato overnight. false = it stays empty.")
                .define("bareGivesPotato", DEFAULT_BARE_GIVES_POTATO);
        builder.pop();

        builder.comment("What a good child finds in the shoe.").push("gifts");
        TREAT_BONUS_CHANCE = builder
                .comment("Chance (0-1) that a treat (anything in #jolasveinar:treats) rolls a premium gift instead of the lad's signature gift.")
                .defineInRange("treatBonusChance", DEFAULT_TREAT_BONUS_CHANCE, 0.0D, 1.0D);
        PREMIUM_GIFTS = builder
                .comment("Item ids that treats can roll as the bonus. Unknown ids are skipped at roll time.")
                .defineListAllowEmpty("premiumGifts", DEFAULT_PREMIUM_GIFTS,
                        () -> DEFAULT_PREMIUM_GIFTS.get(0),
                        s -> s instanceof String);
        builder.pop();

        builder.comment("Operator tools and logging.").push("admin");
        COMMAND_PERMISSION = builder
                .comment("Permission level required for /jolasveinar (0-4).")
                .defineInRange("commandPermissionLevel", DEFAULT_COMMAND_PERMISSION, 0, 4);
        LOG_NIGHT_ROLLS = builder
                .comment("Log each nightly resolution (lad, offering, result) to the server log.")
                .define("logNightRolls", DEFAULT_LOG_NIGHT_ROLLS);
        builder.pop();

        SPEC = builder.build();
    }

    // Accessors.

    private static <T> T get(ModConfigSpec.ConfigValue<T> value, T fallback) {
        return SPEC.isLoaded() ? value.get() : fallback;
    }

    public static CycleMode cycleMode() {
        return get(CYCLE_MODE, DEFAULT_CYCLE_MODE);
    }

    public static boolean autoStart() {
        return get(AUTO_START, DEFAULT_AUTO_START);
    }

    public static int realDatesMonth() {
        return get(REAL_DATES_MONTH, DEFAULT_REAL_DATES_MONTH);
    }

    public static int realDatesFirstMorning() {
        return get(REAL_DATES_FIRST_MORNING, DEFAULT_REAL_DATES_FIRST_MORNING);
    }

    public static boolean requireWindow() {
        return get(REQUIRE_WINDOW, DEFAULT_REQUIRE_WINDOW);
    }

    public static boolean bareGivesPotato() {
        return get(BARE_GIVES_POTATO, DEFAULT_BARE_GIVES_POTATO);
    }

    public static double treatBonusChance() {
        return get(TREAT_BONUS_CHANCE, DEFAULT_TREAT_BONUS_CHANCE);
    }

    public static List<String> premiumGiftIds() {
        return SPEC.isLoaded() ? List.copyOf(PREMIUM_GIFTS.get()) : DEFAULT_PREMIUM_GIFTS;
    }

    public static int commandPermissionLevel() {
        return get(COMMAND_PERMISSION, DEFAULT_COMMAND_PERMISSION);
    }

    public static boolean logNightRolls() {
        return get(LOG_NIGHT_ROLLS, DEFAULT_LOG_NIGHT_ROLLS);
    }
}

package dev.sword_sparks.jolasveinar;

import dev.sword_sparks.jolasveinar.season.CycleMode;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class JolasveinarConfig {
    private JolasveinarConfig() {}

    public static final ModConfigSpec SPEC;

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

    public static final List<String> DEFAULT_PREMIUM_GIFTS = List.of(
            "minecraft:gold_ingot", "minecraft:amethyst_shard", "minecraft:honey_bottle",
            "minecraft:candle", "minecraft:spyglass");

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("When the thirteen nights happen.").push("season");
        CYCLE_MODE = b
                .comment("IN_GAME_NIGHT: the thirteen nights run on Minecraft's day/night cycle; a new Yule night",
                        "starts at each nightfall (dayTime 13000) and the lad visits during that night.",
                        "REAL_DATES: the thirteen nights follow the real calendar.")
                .defineEnum("cycleMode", CycleMode.IN_GAME_NIGHT);
        AUTO_START = b
                .comment("IN_GAME_NIGHT only: start the season at the next nightfall after the first shoe/boots is placed.")
                .define("autoStartOnFirstShoe", true);
        REAL_DATES_MONTH = b
                .comment("REAL_DATES only: month (1-12) of the first gift morning.")
                .defineInRange("realDatesMonth", 12, 1, 12);
        REAL_DATES_FIRST_MORNING = b
                .comment("REAL_DATES only: day of month of the first gift morning (Stekkjarstaur).")
                .defineInRange("realDatesFirstMorningDay", 12, 1, 28);
        b.pop();

        b.comment("Placement and resolution rules for shoes and placed boots.").push("shoe");
        REQUIRE_WINDOW = b
                .comment("A shoe/boots block only stays placed while a block from #jolasveinar:windows is beside it.")
                .define("requireWindow", true);
        BARE_GIVES_POTATO = b
                .comment("An empty shoe gets a raw potato overnight. false = it stays empty.")
                .define("bareGivesPotato", true);
        b.pop();

        b.comment("What a good child finds in the shoe.").push("gifts");
        TREAT_BONUS_CHANCE = b
                .comment("Chance (0-1) that a treat (anything in #jolasveinar:treats) rolls a premium gift instead of the lad's signature gift.")
                .defineInRange("treatBonusChance", 0.35D, 0.0D, 1.0D);
        PREMIUM_GIFTS = b
                .comment("Item ids that treats can roll as the bonus. Unknown ids are skipped at roll time.")
                .defineListAllowEmpty("premiumGifts", DEFAULT_PREMIUM_GIFTS,
                        () -> "minecraft:gold_ingot", s -> s instanceof String);
        b.pop();

        b.comment("Operator tools and logging.").push("admin");
        COMMAND_PERMISSION = b
                .comment("Permission level required for /jolasveinar (0-4).")
                .defineInRange("commandPermissionLevel", 2, 0, 4);
        LOG_NIGHT_ROLLS = b
                .comment("Log each nightly resolution (lad, offering, result) to the server log.")
                .define("logNightRolls", false);
        b.pop();

        SPEC = b.build();
    }

    // Safe accessors: fall back to the default if the config isn't loaded yet.

    public static CycleMode cycleMode() {
        return SPEC.isLoaded() ? CYCLE_MODE.get() : CycleMode.IN_GAME_NIGHT;
    }

    public static boolean autoStart() {
        return !SPEC.isLoaded() || AUTO_START.get();
    }

    public static int realDatesMonth() {
        return SPEC.isLoaded() ? REAL_DATES_MONTH.get() : 12;
    }

    public static int realDatesFirstMorning() {
        return SPEC.isLoaded() ? REAL_DATES_FIRST_MORNING.get() : 12;
    }

    public static boolean requireWindow() {
        return !SPEC.isLoaded() || REQUIRE_WINDOW.get();
    }

    public static boolean bareGivesPotato() {
        return !SPEC.isLoaded() || BARE_GIVES_POTATO.get();
    }

    public static double treatBonusChance() {
        return SPEC.isLoaded() ? TREAT_BONUS_CHANCE.get() : 0.35D;
    }

    public static List<String> premiumGiftIds() {
        return SPEC.isLoaded() ? List.copyOf(PREMIUM_GIFTS.get()) : DEFAULT_PREMIUM_GIFTS;
    }

    public static int commandPermissionLevel() {
        return SPEC.isLoaded() ? COMMAND_PERMISSION.get() : 2;
    }

    public static boolean logNightRolls() {
        return SPEC.isLoaded() && LOG_NIGHT_ROLLS.get();
    }
}
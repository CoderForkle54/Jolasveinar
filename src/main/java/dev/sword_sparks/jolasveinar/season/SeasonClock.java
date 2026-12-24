package dev.sword_sparks.jolasveinar.season;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.sword_sparks.jolasveinar.Jolasveinar;
import dev.sword_sparks.jolasveinar.JolasveinarConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.time.LocalDate;

/**
 * One clock per server, stored in the overworld's SavedData.
 * In IN_GAME_NIGHT mode it counts Minecraft nights: a new Yule night begins at nightfall.
 * Each shoe/boots block asks {@link #currentNight(ServerLevel)} on its own tick and resolves
 * itself the first time it sees a new night key.
 */
public final class SeasonClock extends SavedData {

    public static final String DATA_NAME = "jolasveinar_season";
    private static final long NOT_STARTED = Long.MIN_VALUE;
    private static final long NO_KEY = Long.MIN_VALUE;

    private static final Codec<SeasonClock> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.optionalFieldOf("first_night_key", NOT_STARTED)
                    .forGetter(clock -> clock.firstNightKey),
            Codec.INT.optionalFieldOf("last_seen_night", 0)
                    .forGetter(clock -> clock.lastSeenNight)
    ).apply(instance, SeasonClock::fromCodec));

    public static final SavedDataType<SeasonClock> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Jolasveinar.MOD_ID, DATA_NAME),
            SeasonClock::new,
            CODEC,
            null);

    /** firstNightKey = Minecraft night whose nightfall starts Yule night 1. */
    private long firstNightKey = NOT_STARTED;
    private int lastSeenNight = 0;

    public SeasonClock() {}

    private static SeasonClock fromCodec(long firstNightKey, int lastSeenNight) {
        SeasonClock clock = new SeasonClock();
        clock.firstNightKey = firstNightKey;
        clock.lastSeenNight = lastSeenNight;
        return clock;
    }

    /**
     * @param key   changes once per night (Minecraft night in IN_GAME_NIGHT, epoch day in REAL_DATES)
     * @param index 1..13, or 0 when no night is in progress
     */
    public record Night(long key, int index) {
        public static final Night NONE = new Night(NO_KEY, 0);
        public boolean active() { return index > 0; }
    }

    public static SeasonClock get(ServerLevel anyLevel) {
        MinecraftServer server = anyLevel.getServer();
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean started() {
        return firstNightKey != NOT_STARTED;
    }

    /** Minecraft night key (or epoch day in REAL_DATES) on which Yule night 1 begins. */
    public long firstNightKey() {
        return firstNightKey;
    }

    public Night currentNight(ServerLevel level) {
        if (JolasveinarConfig.cycleMode() == CycleMode.REAL_DATES) {
            LocalDate today = LocalDate.now();
            int index = YuleSeason.nightOfRealDate(today,
                    JolasveinarConfig.realDatesMonth(), JolasveinarConfig.realDatesFirstMorning());
            return new Night(today.toEpochDay(), index);
        }

        long key = YuleSeason.gameNight(level);
        if (!started()) {
            if (!JolasveinarConfig.autoStart()) return Night.NONE;
            firstNightKey = key + 1; // the next nightfall is night 1
            setDirty();
        }

        long offset = key - firstNightKey;
        if (offset < 0 || offset >= YuleLad.NIGHT_COUNT) {
            return new Night(key, 0);
        }
        int index = (int) offset + 1;
        if (index != lastSeenNight) {
            lastSeenNight = index;
            setDirty();
        }
        return new Night(key, index);
    }

    /** Admin: the next nightfall becomes the start of night 1. */
    public void startAtNextNightfall(ServerLevel level) {
        firstNightKey = YuleSeason.gameNight(level) + 1;
        lastSeenNight = 0;
        setDirty();
    }

    public void reset() {
        firstNightKey = NOT_STARTED;
        lastSeenNight = 0;
        setDirty();
    }
}

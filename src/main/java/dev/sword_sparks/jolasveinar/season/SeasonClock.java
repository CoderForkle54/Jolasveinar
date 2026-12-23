package dev.sword_sparks.jolasveinar.season;

import dev.sword_sparks.jolasveinar.JolasveinarConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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

    /** firstNightKey = Minecraft night whose nightfall starts Yule night 1. */
    private long firstNightKey = NOT_STARTED;
    private int lastSeenNight = 0;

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
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<SeasonClock>() {
            @Override
            public SeasonClock create() {
                return new SeasonClock();
            }

            @Override
            public SeasonClock load(ValueInput input) {
                SeasonClock clock = new SeasonClock();
                clock.firstNightKey = input.getLongOr("FirstNightKey", NOT_STARTED);
                clock.lastSeenNight = input.getIntOr("LastSeenNight", 0);
                return clock;
            }
        }, DATA_NAME);
    }

    @Override
    public void save(ValueOutput output) {
        output.putLong("FirstNightKey", firstNightKey);
        output.putInt("LastSeenNight", lastSeenNight);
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
package dev.sword_sparks.jolasveinar.season;

import net.minecraft.world.level.Level;

import java.time.LocalDate;

public final class YuleSeason {
    private YuleSeason() {}

    /** Ticks per Minecraft day. */
    public static final long TICKS_PER_DAY = 24000L;
    /** First tick of Minecraft night: sun fully set, sky darkening. */
    public static final long NIGHT_START = 13000L;
    /** First tick of Minecraft dawn/morning. */
    public static final long DAWN_END = 23000L;

    /**
     * Night index (1..13) whose gift morning falls on the given real date, or 0 outside the season.
     * Defaults: 12 December is night 1 (Stekkjarstaur), 24 December is night 13 (Kertasníkir).
     */
    public static int nightOfRealDate(LocalDate date, int month, int firstMorningDay) {
        if (date.getMonthValue() != month) return 0;
        int offset = date.getDayOfMonth() - firstMorningDay;
        if (offset < 0 || offset >= YuleLad.NIGHT_COUNT) return 0;
        return offset + 1;
    }

    /** Full in-game days elapsed; increments at dawn. */
    public static long gameDay(Level level) {
        return Math.floorDiv(level.getOverworldClockTime(), TICKS_PER_DAY);
    }

    /**
     * Which Minecraft night the current in-game time belongs to. Increments once per
     * night, at NIGHT_START (13000), and is stable from that nightfall through the
     * following day until the next nightfall.
     */
    public static long gameNight(Level level) {
        return Math.floorDiv(level.getOverworldClockTime() + (TICKS_PER_DAY - NIGHT_START), TICKS_PER_DAY);
    }

    /** True while the sun is down (Minecraft's 13000..23000 window). */
    public static boolean isNight(Level level) {
        long t = Math.floorMod(level.getOverworldClockTime(), TICKS_PER_DAY);
        return t >= NIGHT_START && t < DAWN_END;
    }
}

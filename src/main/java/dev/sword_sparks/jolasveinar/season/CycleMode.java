package dev.sword_sparks.jolasveinar.season;

public enum CycleMode {
    /**
     * Nights advance with Minecraft's own day/night cycle: a new Yule night begins at
     * nightfall (dayTime 13000) and ends at the following nightfall. The season starts
     * at the next nightfall after the first shoe/boots is placed.
     */
    IN_GAME_NIGHT,
    /** Nights follow the real-world calendar (13 nights ending on the configured December morning). */
    REAL_DATES
}
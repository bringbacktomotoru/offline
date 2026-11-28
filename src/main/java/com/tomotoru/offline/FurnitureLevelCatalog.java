package com.tomotoru.offline;

/** Level-up settings copied from the shipped level_table.conf.sq, level table 1. */
public final class FurnitureLevelCatalog {
    private static final int[] EXP = {4, 4, 6, 10, 14, 20, 32, 44, 70, 120};
    private static final int[] GM = {1, 1, 5, 10, 100, 300, 600, 1000, 1500, 2000};
    private static final int[] TIME = {60, 60, 180, 300, 3600, 1800, 10800, 21600, 32400, 43200};

    private FurnitureLevelCatalog() {}

    public static int maxLevel() { return EXP.length + 1; }
    public static int exp(int level) { return value(EXP, level); }
    public static int gm(int level) { return value(GM, level); }
    public static int time(int level) { return value(TIME, level); }

    private static int value(int[] values, int level) {
        return level >= 1 && level <= values.length ? values[level - 1] : -1;
    }
}

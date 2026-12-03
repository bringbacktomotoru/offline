package com.tomotoru.offline;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;
import org.json.JSONObject;

/**
 * Gacha catalog and weighted draw planner matching server/src/domain/gachaCatalog.js
 * and server/src/domain/gachaDraw.js (gacha.conf.sq & gacha_items.conf.sq).
 */
public final class GachaCatalog {
    public enum Currency {
        GM,
        RM
    }

    public static final class Option {
        public final int amount;
        public final int price;
        public final Currency currency;

        Option(int amount, int price, Currency currency) {
            this.amount = amount;
            this.price = price;
            this.currency = currency;
        }
    }

    public static final class Setting {
        public final int gid;
        public final int poolId;
        public final int stepResetType;
        public final Option[] options;

        Setting(int gid, int poolId, int stepResetType, Option[] options) {
            this.gid = gid;
            this.poolId = poolId;
            this.stepResetType = stepResetType;
            this.options = options;
        }
    }

    public static final class Plan {
        public final int gid;
        public final int version;
        public final int stepCount;
        public final int price;
        public final Currency currency;
        public final List<int[]> items;

        Plan(int gid, int version, int stepCount, int price, Currency currency, List<int[]> items) {
            this.gid = gid;
            this.version = version;
            this.stepCount = stepCount;
            this.price = price;
            this.currency = currency;
            this.items = items;
        }
    }

    private static final TimeZone JST = TimeZone.getTimeZone("GMT+9");
    private static final Map<Integer, Setting> SETTINGS;
    private static final Map<Integer, int[][]> POOLS;

    static {
        Map<Integer, Setting> settings = new HashMap<Integer, Setting>();
        settings.put(1, new Setting(1, 10002, 0, new Option[] {
            new Option(1, 150, Currency.RM),
            new Option(10, 1350, Currency.RM)
        }));
        settings.put(2, new Setting(2, 10001, 3, new Option[] {
            new Option(1, 5000, Currency.GM),
            new Option(1, 10000, Currency.GM),
            new Option(1, 30000, Currency.GM),
            new Option(1, 50000, Currency.GM),
            new Option(1, 100000, Currency.GM)
        }));
        SETTINGS = Collections.unmodifiableMap(settings);

        Map<Integer, int[][]> pools = new HashMap<Integer, int[][]>();
        // [kind, id, num, rate, rank, newerFlag]
        pools.put(10001, new int[][] {
            {5, 101, 1, 15, 4, 1},
            {5, 105, 1, 15, 4, 1},
            {5, 107, 1, 20, 4, 1},
            {5, 109, 1, 20, 4, 1},
            {5, 7801, 1, 20, 3, 1},
            {5, 7805, 1, 20, 3, 1},
            {5, 7807, 1, 20, 3, 1},
            {5, 7809, 1, 15, 3, 1},
            {5, 5401, 1, 20, 4, 1},
            {5, 5405, 1, 20, 4, 1},
            {5, 5407, 1, 20, 4, 1},
            {5, 5409, 1, 20, 4, 1},
            {5, 8201, 1, 15, 3, 1},
            {5, 8205, 1, 15, 3, 1},
            {5, 8207, 1, 15, 3, 1},
            {5, 8209, 1, 20, 3, 1},
            {5, 803, 1, 15, 4, 1},
            {5, 8401, 1, 20, 3, 1},
            {5, 8403, 1, 35, 3, 1},
            {5, 907, 1, 20, 5, 1},
            {5, 908, 1, 35, 5, 1},
            {5, 10007, 1, 35, 4, 1},
            {5, 10008, 1, 20, 4, 1},
            {5, 10107, 1, 20, 4, 1},
            {5, 10108, 1, 15, 4, 1},
            {5, 6605, 1, 30, 4, 1},
            {5, 6606, 1, 30, 4, 1},
            {5, 10801, 1, 15, 3, 1},
            {5, 10805, 1, 15, 3, 1},
            {5, 10806, 1, 15, 3, 1},
            {5, 7005, 1, 15, 4, 1},
            {5, 7006, 1, 15, 4, 1},
            {5, 11201, 1, 15, 3, 1},
            {5, 11205, 1, 15, 3, 1},
            {5, 11206, 1, 20, 3, 1},
            {5, 1501, 1, 20, 5, 1},
            {5, 1504, 1, 30, 5, 1},
            {5, 1508, 1, 30, 5, 1},
            {5, 3801, 1, 30, 5, 1},
            {5, 3808, 1, 30, 5, 1},
            {5, 9001, 1, 20, 4, 1},
            {5, 9008, 1, 20, 4, 1},
            {5, 9401, 1, 15, 4, 1},
            {5, 9408, 1, 15, 4, 1},
            {5, 1701, 1, 15, 3, 1},
            {5, 1703, 1, 15, 3, 0},
            {5, 1704, 1, 15, 3, 0},
            {5, 1706, 1, 15, 3, 0},
            {5, 1711, 1, 10, 3, 0},
            {5, 1713, 1, 10, 3, 0},
            {5, 1714, 1, 10, 3, 0},
            {5, 1716, 1, 10, 3, 0}
        });
        pools.put(10002, new int[][] {
            {4, 1104001, 1, 15, 5, 1},
            {4, 1104002, 1, 15, 5, 1},
            {4, 1104102, 1, 15, 5, 1},
            {4, 402001, 1, 15, 4, 1},
            {4, 402002, 1, 15, 4, 1},
            {4, 402102, 1, 15, 4, 1},
            {4, 610001, 1, 30, 4, 1},
            {4, 606002, 1, 30, 4, 1},
            {4, 608102, 1, 30, 4, 1},
            {5, 1308, 1, 40, 3, 1},
            {5, 8603, 1, 60, 3, 1},
            {5, 8701, 1, 60, 3, 1},
            {5, 3607, 1, 70, 3, 1},
            {5, 3608, 1, 70, 3, 1},
            {5, 9101, 1, 70, 3, 1},
            {5, 9108, 1, 70, 3, 1},
            {5, 4201, 1, 70, 3, 1},
            {5, 4208, 1, 70, 3, 1},
            {5, 3901, 1, 80, 3, 0},
            {5, 3902, 1, 80, 3, 0},
            {5, 3904, 1, 80, 3, 0}
        });
        POOLS = Collections.unmodifiableMap(pools);
    }

    private GachaCatalog() {}

    public static Setting gachaSetting(int gid) {
        return SETTINGS.get(gid);
    }

    public static int[][] gachaPool(int poolId) {
        return POOLS.get(poolId);
    }

    private static Calendar jstCalendar(long serverTime) {
        Calendar cal = Calendar.getInstance(JST);
        cal.setTimeInMillis((serverTime + UserData.EPOCH_201511) * 1000L);
        return cal;
    }

    public static boolean isOtherDay(long t1, long t2) {
        if (t1 < 0) return true;
        Calendar c1 = jstCalendar(t1);
        Calendar c2 = jstCalendar(t2);
        return c1.get(Calendar.YEAR) != c2.get(Calendar.YEAR)
                || c1.get(Calendar.MONTH) != c2.get(Calendar.MONTH)
                || c1.get(Calendar.DAY_OF_MONTH) != c2.get(Calendar.DAY_OF_MONTH);
    }

    public static boolean isOtherMonth(long t1, long t2) {
        if (t1 < 0) return true;
        Calendar c1 = jstCalendar(t1);
        Calendar c2 = jstCalendar(t2);
        return c1.get(Calendar.YEAR) != c2.get(Calendar.YEAR)
                || c1.get(Calendar.MONTH) != c2.get(Calendar.MONTH);
    }

    private static List<int[]> drawFromPool(int[][] pool, int amount, Random rng) {
        int totalRate = 0;
        for (int[] row : pool) {
            totalRate += row[3];
        }
        List<int[]> items = new ArrayList<int[]>(amount);
        for (int i = 0; i < amount; i++) {
            int roll = rng.nextInt(totalRate);
            int cumulative = 0;
            int[] selected = pool[pool.length - 1];
            for (int[] row : pool) {
                cumulative += row[3];
                if (cumulative > roll) {
                    selected = row;
                    break;
                }
            }
            items.add(selected);
        }
        return items;
    }

    public static Plan planNormalGacha(int gid, int idx, Random rng) {
        if (gid != 1 || idx < 0 || idx > 1) return null;
        Setting setting = gachaSetting(gid);
        if (setting == null || idx >= setting.options.length) return null;
        int[][] pool = gachaPool(setting.poolId);
        if (pool == null || pool.length == 0) return null;
        Option opt = setting.options[idx];
        return new Plan(gid, 1, 0, opt.price, opt.currency, drawFromPool(pool, opt.amount, rng));
    }

    public static int getEffectiveStepCount(
            JSONObject gachaRecord, int resetType, long now, int version) {
        if (gachaRecord == null || gachaRecord.optInt("gacha_version", 0) != version) {
            return 0;
        }
        long lastTime = gachaRecord.optLong("step_last_time", -1L);
        if (lastTime < 0) return 0;
        if (resetType == 1 && isOtherDay(lastTime, now)) return 0;
        if (resetType == 3 && isOtherMonth(lastTime, now)) return 0;
        return Math.max(0, gachaRecord.optInt("count", 0));
    }

    public static Plan planStepGacha(int gid, JSONObject gachaRecord, long now, Random rng) {
        if (gid != 2) return null;
        Setting setting = gachaSetting(gid);
        if (setting == null || setting.options.length == 0) return null;
        int[][] pool = gachaPool(setting.poolId);
        if (pool == null || pool.length == 0) return null;
        int version = 1;
        int stepCount = getEffectiveStepCount(gachaRecord, setting.stepResetType, now, version);
        int stepIndex = Math.min(stepCount, setting.options.length - 1);
        Option opt = setting.options[stepIndex];
        return new Plan(gid, version, stepCount, opt.price, opt.currency,
                drawFromPool(pool, opt.amount, rng));
    }
}

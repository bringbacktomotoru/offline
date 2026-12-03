package com.tomotoru.offline;

import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Player UserData model and exact ServerDataLoader flat-array serializer.
 * Mirrors server/src/domain/userData.js and UserData.sk.sq field-by-field.
 */
public final class UserData {
    public static final long EPOCH_201511 = 1446336000L;
    public static final int[] ALL_TUTORIAL_IDS = {
        1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 1001, 1002, 1003
    };
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private static final int[][] COSTUME_HEALTH_VALUES = {
        {2, 3, 4, 10, 50, 100, 150, 200, 230, 250, 270, 290, 310, 340, 370, 410, 450, 500, 550, 600},
        {10, 15, 20, 40, 70, 110, 160, 200, 230, 250, 270, 290, 310, 340, 370, 410, 450, 500, 550, 600}
    };
    // Derived from game/game/squirrel/project/conf/costume_exp.conf.sq
    private static final int[][] COSTUME_EXP_TABLES = {
        {2, 2, 3, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 12, 13},
        {4, 4, 4, 5, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 12, 13}
    };
    private static final Set<Integer> COSTUME_EXP_TABLE_ZERO_IDS = Collections.unmodifiableSet(
        new HashSet<Integer>(Arrays.asList(
            109001, 108002, 111101, 101102, 108003, 106103, 101004, 102104, 112105, 108007, 109107
        ))
    );

    private UserData() {}

    public static int maxCostumeHealth(int costumeId, int level) {
        Integer tableVal = WorkCatalog.HEALTH_TABLES.get(costumeId);
        int tableIdx = tableVal != null ? tableVal.intValue() : (COSTUME_EXP_TABLE_ZERO_IDS.contains(costumeId) ? 0 : 1);
        int clamped = Math.max(1, Math.min(20, level));
        return COSTUME_HEALTH_VALUES[tableIdx][clamped - 1];
    }

    public static int costumeMaxExp(int costumeId, int level) {
        int tableId = COSTUME_EXP_TABLE_ZERO_IDS.contains(costumeId) ? 0 : 1;
        int[] table = COSTUME_EXP_TABLES[tableId];
        int idx = level - 1;
        if (idx < 0 || idx >= table.length) {
            return -1;
        }
        return table[idx];
    }

    public static long gameServerTime() {
        long t = (System.currentTimeMillis() / 1000L) - EPOCH_201511;
        return t > 0 ? t : 0;
    }

    public static int makeFriendCode(String uid) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(uid.getBytes(UTF8));
            long val = ((digest[0] & 0xFFL) << 24)
                    | ((digest[1] & 0xFFL) << 16)
                    | ((digest[2] & 0xFFL) << 8)
                    | (digest[3] & 0xFFL);
            return (int) ((val % 900000000L) + 100000000L);
        } catch (Exception e) {
            return 100000001;
        }
    }

    public static JSONObject makeFurniture(int furnitureId, int uid, int roomId) throws JSONException {
        JSONObject f = new JSONObject();
        f.put("furniture_id", furnitureId);
        f.put("uid", uid);
        f.put("exp", 0);
        f.put("level", 1);
        f.put("current_view_index", 0);
        f.put("product_type", 0);
        f.put("room_id", roomId);
        return f;
    }

    public static JSONObject makeCostume(int costumeId) throws JSONException {
        JSONObject c = new JSONObject();
        c.put("id", costumeId);
        c.put("exp", 0);
        c.put("level", 1);
        c.put("health", maxCostumeHealth(costumeId, 1));
        c.put("pat_time", 0);
        c.put("pat_power", 3);
        c.put("pat_mood", 0);
        c.put("closet_time", -1);
        c.put("motions", new JSONArray());
        return c;
    }

    private static JSONObject makeMissionItem(int id) throws JSONException {
        JSONObject m = new JSONObject();
        m.put("id", id);
        m.put("progress", 0);
        m.put("cleared", false);
        m.put("set_piece", false);
        return m;
    }

    public static JSONObject createDefaultUser(String uid, boolean debug) throws JSONException {
        long now = gameServerTime();
        int startGmoney = debug ? 50000 : 5000;
        int startFreerm = debug ? 1000 : 100;

        JSONArray endTutorialIds = new JSONArray();
        if (debug) {
            for (int tid : ALL_TUTORIAL_IDS) {
                endTutorialIds.put(tid);
            }
        }

        JSONObject ud = new JSONObject();
        ud.put("version", 3);
        ud.put("uuid", uid);
        ud.put("friend_code", makeFriendCode(uid));
        ud.put("name", "Player");
        ud.put("sex", 0);
        ud.put("rank", 1);
        ud.put("rankexp", 0);
        ud.put("gmoney", startGmoney);
        ud.put("rmoney", 0);
        ud.put("freerm", startFreerm);
        ud.put("capture_hapiness_time", 0);
        ud.put("next_uid", 100);

        JSONArray furnitures = new JSONArray();
        furnitures.put(makeFurniture(8401, 1, 1));
        furnitures.put(makeFurniture(1703, 2, 1));
        ud.put("furnitures", furnitures);

        JSONArray roomSlots = new JSONArray();
        JSONObject slot0 = new JSONObject();
        slot0.put("room_uid", 1);
        JSONArray reside = new JSONArray();
        reside.put(109001);
        slot0.put("reside_charas", reside);
        roomSlots.put(slot0);
        ud.put("room_slots", roomSlots);

        JSONArray unlockedSlots = new JSONArray();
        unlockedSlots.put(0);
        ud.put("unlocked_slot_ids", unlockedSlots);

        JSONArray roomEdits = new JSONArray();
        JSONObject re0 = new JSONObject();
        re0.put("uid", 1);
        re0.put("room_id", 1);
        JSONArray starterLayouts = new JSONArray();
        starterLayouts.put(new JSONArray().put(1).put(0).put(0).put(0).put(0));
        starterLayouts.put(new JSONArray().put(2).put(4).put(0).put(0).put(0));
        re0.put("layouts", starterLayouts);
        re0.put("panel_mission_id", 101);
        re0.put("gmoney", startGmoney);
        roomEdits.put(re0);
        ud.put("room_edits", roomEdits);

        ud.put("room_layout", new JSONArray());

        JSONArray costumes = new JSONArray();
        costumes.put(makeCostume(109001));
        ud.put("costumes", costumes);

        ud.put("work_rewards", new JSONObject());
        ud.put("items", new JSONObject());
        ud.put("purchase_records", new JSONObject());
        ud.put("gacha_data", new JSONArray());
        ud.put("end_tutorial_ids", endTutorialIds);
        ud.put("costume_requests", new JSONArray());
        ud.put("mails", new JSONArray());

        JSONArray characters = new JSONArray();
        JSONObject ch0 = new JSONObject();
        ch0.put("id", 1);
        ch0.put("received_motion_reward_index", -1);
        JSONArray chMotions = new JSONArray();
        chMotions.put(5);
        chMotions.put(9);
        chMotions.put(10);
        ch0.put("motions", chMotions);
        ch0.put("rentals", new JSONObject());
        characters.put(ch0);
        ud.put("characters", characters);

        ud.put("bonus_hapiness_num", 5);
        ud.put("next_bonus_hapiness_recover_time", -1);
        ud.put("last_ad_video_watch_time", 0);
        ud.put("ad_video_watch_count", 0);

        JSONArray panelMissions = new JSONArray();
        JSONObject pm0 = new JSONObject();
        pm0.put("id", 101);
        JSONArray missions = new JSONArray();
        missions.put(makeMissionItem(10));
        missions.put(makeMissionItem(20));
        missions.put(makeMissionItem(30));
        missions.put(makeMissionItem(40));
        pm0.put("missions", missions);
        pm0.put("all_cleared", false);
        pm0.put("clear_date", -1);
        pm0.put("received_reward", false);
        pm0.put("prev_mid_list", new JSONArray());
        panelMissions.put(pm0);
        ud.put("panel_missions", panelMissions);

        ud.put("reply_records", new JSONObject());
        ud.put("created_at", now);
        ud.put("last_login", now);
        return ud;
    }

    public static final class LoadResult {
        public final JSONObject userData;
        public final boolean isNew;

        public LoadResult(JSONObject userData, boolean isNew) {
            this.userData = userData;
            this.isNew = isNew;
        }
    }

    static JSONArray parseIntArray(Object raw) {
        if (raw instanceof JSONArray) {
            return (JSONArray) raw;
        }
        if (raw instanceof String) {
            String s = ((String) raw).trim();
            if (s.startsWith("[")) {
                try {
                    return new JSONArray(s);
                } catch (JSONException ignored) {
                }
            }
        }
        return new JSONArray();
    }

    static JSONObject normalizeProductObject(JSONObject src, int furnitureUid, int fallbackLevel)
            throws JSONException {
        JSONObject p = new JSONObject(src.toString());
        p.put("uid", p.optInt("uid", furnitureUid));
        int type = p.optInt("type", 1);
        p.put("type", type);
        p.put("id", p.optInt("id", 1));
        p.put("state", p.optInt("state", 2));
        p.put("costume_id_list", parseIntArray(p.opt("costume_id_list")));
        p.put("reward_states", parseIntArray(p.opt("reward_states")));
        p.put("room_index", p.optInt("room_index", -1));
        p.put("has_motion_reward", p.optBoolean("has_motion_reward", false));
        p.put("tapped_num", p.optInt("tapped_num", 0));
        int poolTaps = p.has("pool_tap_num") ? p.optInt("pool_tap_num", 0) : p.optInt("pool_taps", 0);
        p.put("pool_tap_num", poolTaps);
        if (type == 2 && !p.has("level_expected")) {
            p.put("level_expected", p.optInt("level", fallbackLevel));
        }
        return p;
    }

    public static boolean migrateLegacyState(JSONObject ud) throws JSONException {
        boolean migrated = false;
        JSONArray furnitures = ud.optJSONArray("furnitures");
        if (furnitures != null) {
            for (int i = 0; i < furnitures.length(); i++) {
                JSONObject f = furnitures.optJSONObject(i);
                if (f == null) continue;
                JSONObject existing = f.optJSONObject("product");
                if (existing != null && (existing.opt("costume_id_list") instanceof String
                        || existing.opt("reward_states") instanceof String
                        || (existing.optInt("type", 1) == 2 && !existing.has("level_expected")))) {
                    f.put("product", normalizeProductObject(existing, f.optInt("uid", 0), f.optInt("level", 1)));
                    migrated = true;
                }
            }
        }
        if (ud.has("production_list")) {
            JSONArray legacyList = ud.optJSONArray("production_list");
            if (legacyList != null && furnitures != null) {
                for (int i = 0; i < legacyList.length(); i++) {
                    JSONObject entry = legacyList.optJSONObject(i);
                    if (entry == null) continue;
                    int pUid = entry.optInt("uid", -1);
                    for (int j = 0; j < furnitures.length(); j++) {
                        JSONObject f = furnitures.optJSONObject(j);
                        if (f != null && f.optInt("uid", -1) == pUid && f.optJSONObject("product") == null) {
                            f.put("product", normalizeProductObject(entry, pUid, f.optInt("level", 1)));
                            break;
                        }
                    }
                }
            }
            ud.remove("production_list");
            migrated = true;
        }
        return migrated;
    }

    public static LoadResult loadOrCreateUser(JsonStore store, String uid, boolean debug)
            throws JSONException {
        JSONObject ud = store.load(uid);
        if (ud == null || !ud.has("friend_code") || ud.optInt("version", 0) < 3) {
            ud = createDefaultUser(uid, debug);
            store.save(uid, ud);
            return new LoadResult(ud, true);
        }
        if (migrateLegacyState(ud)) {
            store.save(uid, ud);
        }
        return new LoadResult(ud, false);
    }

    public static JSONArray serializeUserData(JSONObject ud) throws JSONException {
        JSONArray out = new JSONArray();
        out.put(ud.optInt("friend_code", 100000001));
        out.put(ud.optString("name", "Player"));
        out.put(ud.optInt("sex", 0));
        out.put(ud.optInt("rank", 1));
        out.put(ud.optInt("rankexp", 0));
        out.put(ud.optInt("gmoney", 5000));
        out.put(ud.optInt("rmoney", 0));
        out.put(ud.optInt("freerm", 100));
        out.put(ud.optLong("capture_hapiness_time", 0L));

        // 1. FurnitureData list
        JSONArray legacyProds = ud.optJSONArray("production_list");
        JSONArray furnitures = ud.optJSONArray("furnitures");
        int fLen = furnitures != null ? furnitures.length() : 0;
        out.put(fLen);
        for (int i = 0; i < fLen; i++) {
            JSONObject f = furnitures.getJSONObject(i);
            int fUid = f.optInt("uid", 1);
            out.put(f.optInt("furniture_id", 8401));
            out.put(fUid);
            out.put(f.optInt("exp", 0));
            out.put(f.optInt("level", 1));
            out.put(f.optInt("current_view_index", 0));
            JSONObject product = f.optJSONObject("product");
            if (product == null && legacyProds != null) {
                for (int pIdx = 0; pIdx < legacyProds.length(); pIdx++) {
                    JSONObject cand = legacyProds.optJSONObject(pIdx);
                    if (cand != null && cand.optInt("uid", -1) == fUid) {
                        product = cand;
                        break;
                    }
                }
            }
            int pType = product != null ? product.optInt("type", 0) : 0;
            if (product == null || pType <= 0) {
                out.put(0);
            } else {
                JSONArray cosIds = parseIntArray(product.opt("costume_id_list"));
                JSONArray rewardStates = parseIntArray(product.opt("reward_states"));
                out.put(pType);
                out.put(product.optInt("uid", fUid));
                out.put(pType);
                out.put(product.optInt("id", 1));
                out.put(product.optLong("start_time", 0L));
                out.put(product.optInt("product_time", -1));
                out.put(product.optInt("state", 2));
                out.put(cosIds.length());
                for (int j = 0; j < cosIds.length(); j++) {
                    out.put(cosIds.optInt(j));
                }
                out.put(product.optInt("room_index", -1));
                out.put(product.optBoolean("has_motion_reward", false) ? 1 : 0);
                out.put(rewardStates.length());
                for (int j = 0; j < rewardStates.length(); j++) {
                    out.put(rewardStates.optInt(j));
                }
                out.put(product.optInt("tapped_num", 0));
            }
            int roomId = f.has("room_id") ? f.optInt("room_id", 1) : f.optInt("room_idx", 1);
            out.put(roomId);
        }

        // 2. RoomSlotData list
        JSONArray roomSlots = ud.optJSONArray("room_slots");
        int sLen = roomSlots != null ? roomSlots.length() : 0;
        out.put(sLen);
        for (int i = 0; i < sLen; i++) {
            JSONObject slot = roomSlots.getJSONObject(i);
            out.put(slot.optInt("room_uid", 1));
            JSONArray reside = slot.optJSONArray("reside_charas");
            int rLen = reside != null ? reside.length() : 0;
            out.put(rLen);
            for (int j = 0; j < rLen; j++) {
                out.put(reside.optInt(j));
            }
        }

        // 3. Unlocked slot IDs
        JSONArray unlocked = ud.optJSONArray("unlocked_slot_ids");
        int uLen = unlocked != null ? unlocked.length() : 0;
        out.put(uLen);
        for (int i = 0; i < uLen; i++) {
            out.put(unlocked.optInt(i));
        }

        // 4. RoomEditData list
        JSONArray roomEdits = ud.optJSONArray("room_edits");
        int reLen = roomEdits != null ? roomEdits.length() : 0;
        out.put(reLen);
        for (int i = 0; i < reLen; i++) {
            JSONObject reItem = roomEdits.getJSONObject(i);
            out.put(reItem.optInt("uid", 1));
            out.put(reItem.optInt("room_id", 1));
            JSONArray layouts = reItem.optJSONArray("layouts");
            int lLen = layouts != null ? layouts.length() : 0;
            out.put(lLen);
            for (int j = 0; j < lLen; j++) {
                JSONArray lay = layouts.optJSONArray(j);
                if (lay != null) {
                    for (int k = 0; k < lay.length(); k++) {
                        out.put(lay.get(k));
                    }
                }
            }
            out.put(reItem.optInt("panel_mission_id", -1));
            out.put(reItem.optInt("gmoney", 5000));
        }

        // 5. room_layout 2D array
        JSONArray roomLayout = ud.optJSONArray("room_layout");
        int rlLen = roomLayout != null ? roomLayout.length() : 0;
        out.put(rlLen);
        for (int i = 0; i < rlLen; i++) {
            JSONArray row = roomLayout.optJSONArray(i);
            int rowLen = row != null ? row.length() : 0;
            out.put(rowLen);
            for (int j = 0; j < rowLen; j++) {
                out.put(row.optInt(j));
            }
        }

        // 6. CostumeData list
        JSONArray costumes = ud.optJSONArray("costumes");
        int cLen = costumes != null ? costumes.length() : 0;
        out.put(cLen);
        for (int i = 0; i < cLen; i++) {
            JSONObject c = costumes.getJSONObject(i);
            out.put(c.optInt("id", 109001));
            out.put(c.optInt("exp", 0));
            out.put(c.optInt("level", 1));
            out.put(c.optInt("health", 100));
            out.put(c.optLong("pat_time", 0L));
            out.put(c.optInt("pat_power", 3));
            out.put(c.optInt("pat_mood", 0));
            out.put(c.optLong("closet_time", -1L));
            JSONArray motions = c.optJSONArray("motions");
            int mLen = motions != null ? motions.length() : 0;
            out.put(mLen);
            for (int j = 0; j < mLen; j++) {
                out.put(motions.optInt(j));
            }
            JSONObject work = c.optJSONObject("work_data");
            out.put(work != null ? 1 : 0);
            if (work != null) {
                out.put(work.optInt("state", 1));
                out.put(work.optLong("start_time", 0L));
                out.put(work.optInt("costume_id", c.optInt("id", 109001)));
                out.put(work.optInt("work_id", 0));
                out.put(work.optInt("room_id", 1));
            }
        }

        // 7. WorkRewardData grouped by costume, then work/action id.
        JSONObject workRewards = ud.optJSONObject("work_rewards");
        int workCount = workRewards != null ? workRewards.length() : 0;
        out.put(workCount);
        if (workRewards != null) {
            Iterator<String> costumesIt = workRewards.keys();
            while (costumesIt.hasNext()) {
                String costumeId = costumesIt.next();
                JSONObject actions = workRewards.optJSONObject(costumeId);
                out.put(Integer.parseInt(costumeId));
                out.put(actions != null ? actions.length() : 0);
                if (actions != null) {
                    Iterator<String> actionsIt = actions.keys();
                    while (actionsIt.hasNext()) {
                        String workId = actionsIt.next();
                        JSONArray indices = actions.optJSONArray(workId);
                        int count = indices != null ? indices.length() : 0;
                        out.put(Integer.parseInt(workId));
                        out.put(count);
                        for (int j = 0; j < count; j++) out.put(indices.optInt(j));
                    }
                }
                out.put(actions != null ? actions.length() : 0);
                if (actions != null) {
                    Iterator<String> versionsIt = actions.keys();
                    while (versionsIt.hasNext()) {
                        out.put(Integer.parseInt(versionsIt.next()));
                        out.put(0); // shipped CostumeActionSetting reward_version
                    }
                }
            }
        }

        // 8. Items map
        JSONObject items = ud.optJSONObject("items");
        int itemCount = items != null ? items.length() : 0;
        out.put(itemCount);
        if (items != null) {
            Iterator<String> it = items.keys();
            while (it.hasNext()) {
                String k = it.next();
                out.put(Integer.parseInt(k));
                out.put(items.optInt(k, 0));
            }
        }

        // 9. Purchase records map
        JSONObject purchases = ud.optJSONObject("purchase_records");
        int prCount = purchases != null ? purchases.length() : 0;
        out.put(prCount);
        if (purchases != null) {
            Iterator<String> it = purchases.keys();
            while (it.hasNext()) {
                String k = it.next();
                out.put(Integer.parseInt(k));
                out.put(purchases.optInt(k, 0));
            }
        }

        // 10. GachaData list
        JSONArray gachaData = ud.optJSONArray("gacha_data");
        int gLen = gachaData != null ? gachaData.length() : 0;
        out.put(gLen);
        for (int i = 0; i < gLen; i++) {
            JSONObject g = gachaData.optJSONObject(i);
            if (g == null) g = new JSONObject();
            out.put(g.optInt("gacha_version", 1));
            out.put(g.optInt("id", 0));
            out.put(g.optInt("count", 0));
            out.put(g.optInt("limit_count", 0));
            out.put(g.optLong("limit_last_time", -1L));
            out.put(g.optLong("step_last_time", -1L));
        }

        // 11. End tutorial IDs
        JSONArray endTuts = ud.optJSONArray("end_tutorial_ids");
        int tLen = endTuts != null ? endTuts.length() : 0;
        out.put(tLen);
        for (int i = 0; i < tLen; i++) {
            out.put(endTuts.optInt(i));
        }

        // 12. CostumeRequestData list (grouped by costume_id for UserData.sk.sq:1712-1721)
        JSONArray costumeReqs = ud.optJSONArray("costume_requests");
        Map<Integer, List<JSONObject>> reqGroups = new LinkedHashMap<Integer, List<JSONObject>>();
        if (costumeReqs != null) {
            for (int i = 0; i < costumeReqs.length(); i++) {
                JSONObject req = costumeReqs.optJSONObject(i);
                if (req != null) {
                    int cid = req.optInt("costume_id", -1);
                    List<JSONObject> list = reqGroups.get(cid);
                    if (list == null) {
                        list = new ArrayList<JSONObject>();
                        reqGroups.put(cid, list);
                    }
                    list.add(req);
                } else {
                    JSONArray subArr = costumeReqs.optJSONArray(i);
                    if (subArr != null && subArr.length() > 0) {
                        for (int j = 0; j < subArr.length(); j++) {
                            JSONObject sub = subArr.optJSONObject(j);
                            if (sub == null) continue;
                            int cid = sub.optInt("costume_id", -1);
                            List<JSONObject> list = reqGroups.get(cid);
                            if (list == null) {
                                list = new ArrayList<JSONObject>();
                                reqGroups.put(cid, list);
                            }
                            list.add(sub);
                        }
                    }
                }
            }
        }
        out.put(reqGroups.size());
        for (List<JSONObject> group : reqGroups.values()) {
            out.put(group.size());
            for (JSONObject crd : group) {
                out.put(crd.optInt("id", -1));
                out.put(crd.optInt("costume_id", -1));
                out.put(crd.optLong("start_time", -1L));
                out.put(crd.optInt("target_id", -1));
                out.put(crd.optInt("state", 1));
                out.put(crd.optInt("event_index", -1));
            }
        }

        // 13. MailData list
        JSONArray mails = ud.optJSONArray("mails");
        int mailLen = mails != null ? mails.length() : 0;
        out.put(mailLen);
        for (int i = 0; i < mailLen; i++) {
            JSONObject mail = mails.optJSONObject(i);
            if (mail == null) mail = new JSONObject();
            out.put(mail.optInt("mail_id", mail.optInt("id", -1)));
            out.put(mail.optLong("limit_time", 0L));
            out.put(mail.optInt("message_type", 0));
            out.put(mail.optString("title", ""));
            out.put(mail.optString("message", ""));
            out.put(mail.optInt("item_kind", 0));
            out.put(mail.optInt("item_id", 0));
            out.put(mail.optInt("item_amount", 0));
            out.put(mail.optInt("item_target_id", 0));
            out.put(mail.optBoolean("is_read", mail.optBoolean("read_flag", false)));
            out.put(mail.optBoolean("has_item", true));
        }

        // 14. CharacterData list
        JSONArray characters = ud.optJSONArray("characters");
        int chLen = characters != null ? characters.length() : 0;
        out.put(chLen);
        for (int i = 0; i < chLen; i++) {
            JSONObject ch = characters.getJSONObject(i);
            out.put(ch.optInt("id", 1));
            JSONArray motions = ch.optJSONArray("motions");
            if (motions == null) {
                out.put(3);
                out.put(5);
                out.put(9);
                out.put(10);
            } else {
                out.put(motions.length());
                for (int j = 0; j < motions.length(); j++) {
                    out.put(motions.optInt(j));
                }
            }
            out.put(ch.optInt("received_motion_reward_index", -1));
            JSONObject rentals = ch.optJSONObject("rentals");
            int rCount = rentals != null ? rentals.length() : 0;
            out.put(rCount);
            if (rentals != null) {
                Iterator<String> it = rentals.keys();
                while (it.hasNext()) {
                    String rk = it.next();
                    JSONObject rv = rentals.optJSONObject(rk);
                    out.put(Integer.parseInt(rk));
                    out.put(rv != null ? rv.optInt("id", 0) : 0);
                    out.put(rv != null ? rv.optLong("time_limit", 0L) : 0L);
                }
            }
        }

        // 15. Bonus happiness & ad video stats
        out.put(ud.optInt("bonus_hapiness_num", 5));
        out.put(ud.optLong("next_bonus_hapiness_recover_time", -1L));
        out.put(ud.optLong("last_ad_video_watch_time", 0L));
        out.put(ud.optInt("ad_video_watch_count", 0));

        // 16. PanelMissionData list
        JSONArray panelMissions = ud.optJSONArray("panel_missions");
        int pmLen = panelMissions != null ? panelMissions.length() : 0;
        out.put(pmLen);
        for (int i = 0; i < pmLen; i++) {
            JSONObject pm = panelMissions.getJSONObject(i);
            out.put(pm.optInt("id", 101));
            JSONArray missions = pm.optJSONArray("missions");
            int mLen = missions != null ? missions.length() : 0;
            out.put(mLen);
            for (int j = 0; j < mLen; j++) {
                JSONObject m = missions.getJSONObject(j);
                out.put(m.optInt("id", 0));
                out.put(m.optInt("progress", 0));
                out.put(m.optBoolean("cleared", false) ? 1 : 0);
                out.put(m.optBoolean("set_piece", false) ? 1 : 0);
            }
            out.put(pm.optBoolean("all_cleared", false) ? 1 : 0);
            out.put(pm.optLong("clear_date", -1L));
            out.put(pm.optBoolean("received_reward", false) ? 1 : 0);
            JSONArray prevMids = pm.optJSONArray("prev_mid_list");
            int pLen = prevMids != null ? prevMids.length() : 0;
            out.put(pLen);
            for (int j = 0; j < pLen; j++) {
                out.put(prevMids.optInt(j));
            }
        }

        // 17. Reply records map
        JSONObject replies = ud.optJSONObject("reply_records");
        int repCount = replies != null ? replies.length() : 0;
        out.put(repCount);
        if (replies != null) {
            Iterator<String> it = replies.keys();
            while (it.hasNext()) {
                String k = it.next();
                out.put(k);
                out.put(replies.optString(k, ""));
            }
        }

        return out;
    }
}

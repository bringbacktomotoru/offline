package com.tomotoru.offline;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Full entrance and main command handlers matching game/ and server/.
 */
public final class CommandHandlers {
    public static final int RESPONSE_SUCCEED = 1;
    public static final int RESPONSE_ERROR_OTHERS = -1;
    public static final int RESPONSE_SESSION_CLOSED = -2;
    public static final int RESPONSE_INVALID_REQUEST = -6;
    public static final int RESPONSE_NOT_ALLOWED = -7;
    public static final int RESPONSE_TAKEOVER_MISS = -100;
    public static final int RESPONSE_TAKEOVER_EQUAL = -101;

    // Entrance commands
    public static final int ENTRANCE_CMD_AUTH = 0;
    public static final int ENTRANCE_CMD_AGREED_TOS = 1;
    public static final int ENTRANCE_CMD_TAKEOVER_ISSUE = 10;
    public static final int ENTRANCE_CMD_TAKEOVER_USE = 11;
    public static final int ENTRANCE_CMD_DEBUG_NEW_DATA = 900;
    public static final int ENTRANCE_CMD_DEBUG_TEST_DATA = 901;
    public static final int ENTRANCE_CMD_DEBUG_TUTORIALEND_DATA = 902;
    public static final int ENTRANCE_CMD_DEBUG_COMPLETE_DATA = 903;

    // Main commands
    public static final int MAIN_CMD_SAVE_USERDATA = -1;
    public static final int MAIN_CMD_SEND_LOG = 1;
    public static final int MAIN_CMD_CLIENT_REPORT = 2;
    public static final int MAIN_CMD_UPDATE_USERDATA = 10;
    public static final int MAIN_CMD_LOAD_CONF = 100;
    public static final int MAIN_CMD_END_TUTORIAL = 200;
    public static final int MAIN_CMD_TUTORIAL_ADD_HAPINESS = 201;
    public static final int MAIN_CMD_SESSION_CHECK = 300;
    public static final int MAIN_CMD_INPUT_PLAYERINFO = 400;
    public static final int MAIN_CMD_GET_ALL = 900;
    public static final int MAIN_CMD_GET_RM = 901;
    public static final int MAIN_CMD_GET_GM = 902;
    public static final int MAIN_CMD_REGISTER_TOKEN = 903;
    public static final int MAIN_CMD_SELECT_FIRST_COSTUME = 1100;
    public static final int MAIN_CMD_WORK_START = 1101;
    public static final int MAIN_CMD_WORK_UPDATE = 1102;
    public static final int MAIN_CMD_WORK_COMPLETE = 1103;
    public static final int MAIN_CMD_WORK_CANCEL = 1104;
    public static final int MAIN_CMD_WORK_SHORTENING = 1105;
    public static final int MAIN_CMD_LEVEL_UP_COSTUME = 1106;
    public static final int MAIN_CMD_PAT_COSTUME = 1107;
    public static final int MAIN_CMD_RENTAL_COSTUME = 1108;
    public static final int MAIN_CMD_COSTUMEREQUEST_RECIEVE = 1150;
    public static final int MAIN_CMD_COSTUMEREQUEST_TIMEOUT = 1151;
    public static final int MAIN_CMD_COSTUMEREQUEST_FIRST = 1152;
    public static final int MAIN_CMD_PRODUCT_UPDATE = 1250;
    public static final int MAIN_CMD_PRODUCT_START = 1251;
    public static final int MAIN_CMD_PRODUCT_COMPLETE = 1252;
    public static final int MAIN_CMD_PRODUCT_LEVELUP_START = 1253;
    public static final int MAIN_CMD_PRODUCT_LEVELUP_COMPLETE = 1254;
    public static final int MAIN_CMD_PRODUCT_SHORTEN = 1255;
    public static final int MAIN_CMD_PRODUCT_CANCEL = 1256;
    public static final int MAIN_CMD_PRODUCT_DELIVER_COMPLETE = 1257;
    public static final int MAIN_CMD_PRODUCT_FINISH = 1258;
    public static final int MAIN_CMD_PRODUCT_RECIEVE_TIMEOUT = 1259;
    public static final int MAIN_CMD_PRODUCT_TAP = 1260;
    public static final int MAIN_CMD_PRODUCT_REWARDSTATE_CHANGE = 1261;
    public static final int MAIN_CMD_LAYOUT_EDIT = 1300;
    public static final int MAIN_CMD_LAYOUT_REMOVE = 1301;
    public static final int MAIN_CMD_LAYOUT_BUY = 1302;
    public static final int MAIN_CMD_LAYOUT_BUY_NO_DELIVER = 1303;
    public static final int MAIN_CMD_USE_ONCE_ITEM = 1400;
    public static final int MAIN_CMD_USE_BOOST_ITEM = 1401;
    public static final int MAIN_CMD_COMUNICATION_TAP = 1500;
    public static final int MAIN_CMD_ADD_POOL_HAPINESS = 1501;
    public static final int MAIN_CMD_PANELMISSION_SELECT = 1600;
    public static final int MAIN_CMD_PANELMISSION_SEND_PROGRESS = 1601;
    public static final int MAIN_CMD_PANELMISSION_SETPIECE = 1605;
    public static final int MAIN_CMD_PANELMISSION_SHOWEDEVENT = 1606;
    public static final int MAIN_CMD_PANELMISSION_RECEIVE_REWARD = 1607;
    public static final int MAIN_CMD_SELECT_REPLYKEY = 1650;
    public static final int MAIN_CMD_RECIEVE_AD_VIDEO_REWARD = 1900;
    public static final int MAIN_CMD_ADD_ROOM_CHARA = 2000;
    public static final int MAIN_CMD_REMOVE_ROOM_CHARA = 2001;
    public static final int MAIN_CMD_CHANGE_ROOM_CHARA = 2002;
    public static final int MAIN_CMD_SELL_FURNITURE = 3000;
    public static final int MAIN_CMD_SELL_ROOM = 3001;
    public static final int MAIN_CMD_SHOP_BUY = 3002;
    public static final int MAIN_CMD_UNLOCK_ROOM = 3003;
    public static final int MAIN_CMD_EXECUTE_GACHA = 3100;
    public static final int MAIN_CMD_EXECUTE_LIMIT_GACHA = 3101;
    public static final int MAIN_CMD_EXECUTE_STEP_GACHA = 3102;
    public static final int MAIN_CMD_ROOM_BUY = 4000;
    public static final int MAIN_CMD_ROOM_UNLOCK_SLOT = 4100;
    public static final int MAIN_CMD_ROOM_SLOT_EDIT = 4101;
    public static final int MAIN_CMD_ROOM_SLOT_SELECT = 4102;
    public static final int MAIN_CMD_CHARGE_RM = 5000;
    public static final int MAIN_CMD_RESTORE_RM = 5001;
    public static final int MAIN_CMD_RECEIVE_NEW_MAIL = 6000;
    public static final int MAIN_CMD_SET_READ_MAIL_FLAG = 6001;
    public static final int MAIN_CMD_RECEIVE_MAIL_ITEM = 6002;
    public static final int MAIN_CMD_RECEIVE_ALL_MAIL_ITEM = 6003;
    public static final int MAIN_CMD_DELETE_MAIL = 6004;
    public static final int MAIN_CMD_DELETE_MAILS = 6005;
    public static final int MAIN_CMD_CHARA_MOTION_REWARD = 7000;
    public static final int MAIN_CMD_UPDATE_CAPTURE_TIME = 8000;
    public static final int MAIN_CMD_EXECUTE_CAPTURE_HAPINESS = 8001;
    public static final int MAIN_CMD_RECEIVE_SHARE_BONUS = 8002;

    private static final String TAKEOVER_STORE_KEY = "_takeover_codes";
    private static final long TAKEOVER_TTL_SEC = 86400L;
    private static final int[] FIRST_COSTUME_IDS = {109001, 108002, 111101, 101102, 108003, 106103};
    private static final Random RNG = new SecureRandom();

    private CommandHandlers() {}

    private static JSONObject makeResponse(int cmd, int ret) throws JSONException {
        JSONObject resp = new JSONObject();
        resp.put("cmd", cmd);
        resp.put("ret", ret);
        resp.put("server_time", UserData.gameServerTime());
        return resp;
    }

    private static JSONObject makeResponse(int cmd) throws JSONException {
        return makeResponse(cmd, RESPONSE_SUCCEED);
    }

    private static int allocUid(JSONObject ud) throws JSONException {
        int next = ud.optInt("next_uid", 100);
        ud.put("next_uid", next + 1);
        return next;
    }

    private static void addGm(JSONObject ud, int delta) throws JSONException {
        ud.put("gmoney", ud.optInt("gmoney", 5000) + delta);
        JSONArray roomEdits = ud.optJSONArray("room_edits");
        if (roomEdits != null && roomEdits.length() > 0) {
            JSONObject re0 = roomEdits.optJSONObject(0);
            if (re0 != null) {
                re0.put("gmoney", re0.optInt("gmoney", 5000) + delta);
            }
        }
    }

    private static boolean hasRm(JSONObject ud, int cost) {
        if (cost < 0) return false;
        long total = (long) Math.max(0, ud.optInt("freerm", 0))
                + (long) Math.max(0, ud.optInt("rmoney", 0));
        return total >= cost;
    }

    private static void deductRm(JSONObject ud, int cost) throws JSONException {
        if (cost <= 0) return;
        int free = Math.max(0, ud.optInt("freerm", 0));
        int paid = Math.max(0, ud.optInt("rmoney", 0));
        int fromFree = Math.min(free, cost);
        ud.put("freerm", free - fromFree);
        ud.put("rmoney", paid - (cost - fromFree));
    }

    private static int defaultRoomUid(JSONObject ud) {
        JSONArray roomEdits = ud.optJSONArray("room_edits");
        if (roomEdits != null && roomEdits.length() > 0) {
            JSONObject re0 = roomEdits.optJSONObject(0);
            if (re0 != null) {
                int uid = re0.optInt("uid", 1);
                if (uid > 0) return uid;
            }
        }
        return 1;
    }

    private static JSONObject findRoomEdit(JSONObject ud, int roomUid) {
        JSONArray edits = ud.optJSONArray("room_edits");
        if (edits != null) {
            for (int i = 0; i < edits.length(); i++) {
                JSONObject edit = edits.optJSONObject(i);
                if (edit != null && edit.optInt("uid", -1) == roomUid) return edit;
            }
        }
        return null;
    }

    private static JSONObject findRoomEditByCatalogId(JSONObject ud, int roomId) {
        JSONArray edits = ud.optJSONArray("room_edits");
        if (edits != null) {
            for (int i = 0; i < edits.length(); i++) {
                JSONObject edit = edits.optJSONObject(i);
                if (edit != null && edit.optInt("room_id", -1) == roomId) return edit;
            }
        }
        return null;
    }

    private static int resolveTargetRoomUid(JSONObject ud, int settingRoomId, int roomIndex) {
        if (settingRoomId > 0) {
            JSONObject match = findRoomEditByCatalogId(ud, settingRoomId);
            return match != null ? match.optInt("uid", settingRoomId) : settingRoomId;
        }
        if (roomIndex >= 0) {
            JSONObject slot = roomSlot(ud, roomIndex);
            if (slot != null) {
                int slotUid = slot.optInt("room_uid", -1);
                if (slotUid > 0 && findRoomEdit(ud, slotUid) != null) return slotUid;
            }
        }
        return defaultRoomUid(ud);
    }

    private static JSONObject ensureCharacter(JSONObject ud, int charaId) throws JSONException {
        if (charaId <= 0) return null;
        JSONArray characters = ud.optJSONArray("characters");
        if (characters == null) {
            characters = new JSONArray();
            ud.put("characters", characters);
        }
        for (int i = 0; i < characters.length(); i++) {
            JSONObject ch = characters.optJSONObject(i);
            if (ch != null && ch.optInt("id", -1) == charaId) {
                return ch;
            }
        }
        JSONObject ch = new JSONObject();
        ch.put("id", charaId);
        ch.put("received_motion_reward_index", -1);
        ch.put("motions", new JSONArray().put(5).put(9).put(10));
        ch.put("rentals", new JSONObject());
        characters.put(ch);
        return ch;
    }

    private static void ensureCostume(JSONObject ud, int costumeId) throws JSONException {
        JSONArray costumes = ud.optJSONArray("costumes");
        if (costumes == null) {
            costumes = new JSONArray();
            ud.put("costumes", costumes);
        }
        boolean exists = false;
        for (int i = 0; i < costumes.length(); i++) {
            JSONObject c = costumes.optJSONObject(i);
            if (c != null && c.optInt("id", -1) == costumeId) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            costumes.put(UserData.makeCostume(costumeId));
        }
        int charaId = RoomCatalog.characterForCostume(costumeId);
        if (charaId > 0) {
            ensureCharacter(ud, charaId);
        }
    }

    private static int extractIntParam(Object params, String key, int defaultVal) {
        if (params instanceof Number) {
            return ((Number) params).intValue();
        }
        if (params instanceof JSONObject && key != null) {
            JSONObject obj = (JSONObject) params;
            if (obj.has(key) && !obj.isNull(key)) {
                return obj.optInt(key, defaultVal);
            }
        }
        return defaultVal;
    }

    private static JSONArray mails(JSONObject ud) throws JSONException {
        JSONArray mails = ud.optJSONArray("mails");
        if (mails == null) {
            mails = new JSONArray();
            ud.put("mails", mails);
        }
        return mails;
    }

    private static int mailId(Object params) {
        if (params instanceof Number) return ((Number) params).intValue();
        if (params instanceof JSONObject) {
            JSONObject obj = (JSONObject) params;
            for (String key : new String[] {"mail_id", "id"}) {
                if (obj.has(key)) return obj.optInt(key, -1);
            }
        }
        return -1;
    }

    private static int rangeValue(Object params, String key, int fallback) {
        if (params instanceof JSONObject) return ((JSONObject) params).optInt(key, fallback);
        return fallback;
    }

    private static JSONObject findMailById(JSONArray mails, int mailId) {
        for (int i = 0; i < mails.length(); i++) {
            JSONObject mail = mails.optJSONObject(i);
            if (mail != null && mail.optInt("mail_id", mail.optInt("id", -1)) == mailId) return mail;
        }
        return null;
    }

    private static boolean mailHasItem(JSONObject mail) {
        return mail.optBoolean("has_item", true) && mail.optInt("item_amount", 0) > 0;
    }

    private static String mailReward(JSONObject mail, int mailIndex) throws JSONException {
        JSONArray reward = new JSONArray();
        boolean isFurniture = mail.optInt("item_kind", 0) == MAIL_KIND_FURNITURE;
        int rawTarget = mail.optInt("item_target_id", 0);
        int wireTarget = isFurniture
                ? mail.optInt("_furniture_room_uid", rawTarget > 0 ? rawTarget : 1)
                : rawTarget;
        reward.put(isFurniture
                ? mail.optInt("_furniture_reward_uid", 0)
                : mail.optInt("mail_id", mail.optInt("id", 0)));
        reward.put(mail.optInt("item_kind", 0));
        reward.put(mail.optInt("item_id", 0));
        reward.put(mail.optInt("item_amount", 0));
        reward.put(wireTarget);
        if (mailIndex >= 0) reward.put(mailIndex);
        return reward.toString();
    }

    private static JSONArray mailListForWire(JSONArray stored) throws JSONException {
        JSONArray visible = new JSONArray();
        for (int i = 0; i < stored.length(); i++) {
            JSONObject mail = stored.optJSONObject(i);
            if (mail == null) {
                visible.put(stored.opt(i));
                continue;
            }
            JSONObject wireMail = new JSONObject();
            for (Iterator<String> keys = mail.keys(); keys.hasNext();) {
                String key = keys.next();
                if (!"claimed_at".equals(key)
                        && !"_furniture_reward_uid".equals(key)
                        && !"_furniture_room_uid".equals(key)) {
                    wireMail.put(key, mail.get(key));
                }
            }
            visible.put(wireMail);
        }
        return visible;
    }

    private static boolean canReplayMailReward(JSONObject mail, long now) {
        Object claimedAtValue = mail.opt("claimed_at");
        if (!(claimedAtValue instanceof Number)
                || mail.optInt("item_amount", 0) <= 0) return false;
        long claimedAt = ((Number) claimedAtValue).longValue();
        return claimedAt > 0 && now >= claimedAt && now - claimedAt < 600;
    }

    private static boolean canReplayMail(JSONObject mail, long now) {
        return canReplayMailReward(mail, now)
                && (mail.optInt("item_kind", 0) != MAIL_KIND_FURNITURE
                        || mail.optInt("_furniture_reward_uid", -1) >= 0);
    }

    // Tipos de ítem de recompensa del correo, igual que el cliente (Constants.sk.sq).
    // No son los SHOP_ITEM_TYPE_*; son los ITEM_TYPE_* de addRewardItems.
    private static final int MAIL_KIND_GM = 3;
    private static final int MAIL_KIND_FREERM = 2;
    private static final int MAIL_KIND_COSTUME = 4;
    private static final int MAIL_KIND_FURNITURE = 5;
    private static final int MAIL_KIND_ITEM = 8;
    private static final int MAIL_KIND_MOTION = 9;
    private static final int MAIL_KIND_HEALTH = 10;
    private static final int MAIL_KIND_COSTUME_EXP = 11;
    private static final int MAIL_KIND_FURNITURE_EXP = 12;

    /**
     * Aplica la recompensa adjunta de un correo al userdata una sola vez.
     * El llamador cambia has_item y guarda en la misma sección sincronizada, para
     * que la recompensa no se duplique ni se pierda al recargar el userdata.
     * <p>
     * Mapea item_kind igual que UserData.sk.sq addRewardItems:
     * GM→gmoney, FREERM→freerm, ITEM→items[id]+=num, COSTUME→ensureCostume,
     * FURNITURE→nuevo uid + furnitures (room target), MOTION→characters[target].motions,
     * COSTUME_EXP/FURNITURE_EXP→exp del target, HEALTH→salud del traje target.
     */
    private static void applyMailReward(JSONObject ud, JSONObject mail) throws JSONException {
        int kind = mail.optInt("item_kind", 0);
        int id = mail.optInt("item_id", 0);
        int amount = mail.optInt("item_amount", 0);
        int targetId = mail.optInt("item_target_id", 0);

        switch (kind) {
            case MAIL_KIND_GM:
                addGm(ud, amount);
                break;
            case MAIL_KIND_FREERM:
                ud.put("freerm", ud.optInt("freerm", 100) + amount);
                break;
            case MAIL_KIND_ITEM: {
                JSONObject items = ud.optJSONObject("items");
                if (items == null) { items = new JSONObject(); ud.put("items", items); }
                items.put(String.valueOf(id), items.optInt(String.valueOf(id), 0) + amount);
                break;
            }
            case MAIL_KIND_COSTUME:
                ensureCostume(ud, id);
                break;
            case MAIL_KIND_FURNITURE: {
                int rewardUid = mail.optInt("_furniture_reward_uid", -1);
                if (rewardUid < 0) break;
                int roomUid = targetId > 0 ? targetId : defaultRoomUid(ud);
                mail.put("_furniture_room_uid", roomUid);
                JSONArray furnitures = ud.optJSONArray("furnitures");
                if (furnitures == null) { furnitures = new JSONArray(); ud.put("furnitures", furnitures); }
                furnitures.put(UserData.makeFurniture(id, rewardUid, roomUid));
                break;
            }
            case MAIL_KIND_MOTION: {
                JSONArray characters = ud.optJSONArray("characters");
                if (characters != null) {
                    for (int i = 0; i < characters.length(); i++) {
                        JSONObject ch = characters.optJSONObject(i);
                        if (ch != null && ch.optInt("id", -1) == targetId) {
                            JSONArray motions = ch.optJSONArray("motions");
                            if (motions == null) { motions = new JSONArray(); ch.put("motions", motions); }
                            boolean found = false;
                            for (int j = 0; j < motions.length(); j++) if (motions.optInt(j) == id) found = true;
                            if (!found) motions.put(id);
                            break;
                        }
                    }
                }
                break;
            }
            case MAIL_KIND_HEALTH: {
                JSONObject costume = findCostume(ud, targetId);
                if (costume != null) {
                    int max = maxCostumeHealth(costume);
                    costume.put("health", Math.min(max, costume.optInt("health", 0) + amount));
                }
                break;
            }
            case MAIL_KIND_COSTUME_EXP: {
                JSONObject costume = findCostume(ud, targetId);
                if (costume != null) {
                    costume.put("exp", costume.optInt("exp", 0) + amount);
                }
                break;
            }
            case MAIL_KIND_FURNITURE_EXP: {
                JSONArray furnitures = ud.optJSONArray("furnitures");
                if (furnitures != null) {
                    for (int i = 0; i < furnitures.length(); i++) {
                        JSONObject f = furnitures.optJSONObject(i);
                        if (f != null && f.optInt("uid", -1) == targetId) {
                            f.put("exp", f.optInt("exp", 0) + amount);
                            break;
                        }
                    }
                }
                break;
            }
            default:
                // Tipos de correo no soportados por el servidor: ignorar silenciosamente.
                break;
        }
    }

    private static int extractFurnitureId(Object params) {
        if (params instanceof JSONObject) {
            JSONObject obj = (JSONObject) params;
            if (obj.has("furniture_id")) {
                return obj.optInt("furniture_id", 8401);
            }
            if (obj.has("shop_id")) {
                return obj.optInt("shop_id", 8401);
            }
        } else if (params instanceof JSONArray) {
            JSONArray arr = (JSONArray) params;
            if (arr.length() > 0) {
                return arr.optInt(0, 8401);
            }
        }
        return 8401;
    }

    private static final Map<Integer, int[]> PANEL_MISSIONS;
    private static final Map<Integer, Integer> NEXT_PANEL;
    private static final Map<Integer, Integer> MISSION_THRESHOLDS;
    private static final Map<Integer, Integer> MISSION_NEXT;
    private static final Map<Integer, int[]> RELEASE_MOTIONS;
    private static final Map<String, int[]> IAP_RM_ITEMS;
    private static final Map<Integer, int[]> RENTAL_SETTINGS;

    static {
        Map<Integer, int[]> pm = new HashMap<Integer, int[]>();
        pm.put(101, new int[] {10, 20, 30, 40});
        pm.put(102, new int[] {110, 120, 130, 140, 150, 160, 170, 180, 190});
        pm.put(201, new int[] {210, 220, 230, 240, 250, 260, 270, 280, 290});
        pm.put(202, new int[] {310, 320, 330, 340, 350, 360, 370, 380, 390});
        pm.put(203, new int[] {410, 420, 430, 440, 450, 460, 470, 480, 490});
        pm.put(301, new int[] {510, 520, 530, 540, 550, 560, 570, 580, 590});
        pm.put(302, new int[] {610, 620, 630, 640, 650, 660, 670, 680, 690});
        pm.put(303, new int[] {710, 720, 730, 740, 750, 760, 770, 780, 790});
        pm.put(401, new int[] {810, 820, 830, 840, 850, 860, 870, 880, 890});
        pm.put(402, new int[] {910, 920, 930, 940, 950, 960, 970, 980, 990});
        pm.put(403, new int[] {1010, 1020, 1030, 1040, 1050, 1060, 1070, 1080, 1090});
        pm.put(501, new int[] {1110, 1120, 1130, 1140, 1150, 1160, 1170, 1180, 1190});
        pm.put(502, new int[] {1210, 1220, 1230, 1240, 1250, 1260, 1270, 1280, 1290});
        pm.put(503, new int[] {1310, 1320, 1330, 1340, 1350, 1360, 1370, 1380, 1390});
        PANEL_MISSIONS = Collections.unmodifiableMap(pm);

        Map<Integer, Integer> np = new HashMap<Integer, Integer>();
        np.put(101, 102); np.put(201, 202); np.put(202, 203);
        np.put(301, 302); np.put(302, 303); np.put(401, 402);
        np.put(402, 403); np.put(501, 502); np.put(502, 503);
        NEXT_PANEL = Collections.unmodifiableMap(np);

        Map<Integer, Integer> mt = new HashMap<Integer, Integer>();
        int[] highValPairs = {
            20, 100, 110, 100, 120, 5000, 190, 3,
            210, 50, 220, 3000, 230, 2,
            310, 200, 320, 12000,
            410, 300, 420, 20000,
            510, 100, 520, 5000, 530, 3, 560, 2, 570, 2,
            610, 150, 620, 10000, 630, 2, 640, 3, 660, 2,
            710, 200, 720, 20000, 730, 3,
            810, 50, 820, 5000, 830, 3, 840, 3, 850, 2,
            910, 200,
            1010, 200, 1020, 3, 1030, 2, 1040, 3, 1050, 3,
            1110, 100, 1120, 3,
            1210, 200, 1220, 5, 1230, 2, 1240, 3,
            1310, 400, 1320, 2
        };
        for (int[] ids : pm.values()) {
            for (int id : ids) mt.put(id, 1);
        }
        int[] chainIds = {171, 371, 441, 691, 771, 781, 791, 861, 1061, 1391};
        for (int id : chainIds) mt.put(id, 1);
        for (int i = 0; i < highValPairs.length; i += 2) {
            mt.put(highValPairs[i], highValPairs[i + 1]);
        }
        MISSION_THRESHOLDS = Collections.unmodifiableMap(mt);

        Map<Integer, Integer> mn = new HashMap<Integer, Integer>();
        mn.put(170, 171); mn.put(370, 371); mn.put(440, 441); mn.put(690, 691);
        mn.put(770, 771); mn.put(780, 781); mn.put(790, 791); mn.put(860, 861);
        mn.put(1060, 1061); mn.put(1390, 1391);
        MISSION_NEXT = Collections.unmodifiableMap(mn);

        Map<Integer, int[]> rm = new HashMap<Integer, int[]>();
        rm.put(2, new int[] {1, 8, 4, 16, 17});
        rm.put(3, new int[] {14, 24, 6, 5});
        rm.put(4, new int[] {2, 18, 22});
        rm.put(5, new int[] {12, 13});
        rm.put(6, new int[] {10});
        rm.put(7, new int[] {19});
        rm.put(8, new int[] {3});
        rm.put(10, new int[] {9});
        rm.put(12, new int[] {11});
        rm.put(14, new int[] {20});
        rm.put(16, new int[] {30});
        rm.put(18, new int[] {7});
        rm.put(20, new int[] {21});
        RELEASE_MOTIONS = Collections.unmodifiableMap(rm);

        // Derived from iaps.conf.sq: [add_rm, bonus_rm, room_id]
        Map<String, int[]> iaps = new HashMap<String, int[]>();
        iaps.put("rm6", new int[] {60, 0, -1});
        iaps.put("rm36", new int[] {240, 120, -1});
        iaps.put("rm75", new int[] {480, 270, -1});
        iaps.put("rm140", new int[] {900, 500, -1});
        iaps.put("rm320", new int[] {1900, 1300, -1});
        iaps.put("rm440", new int[] {2500, 1900, -1});
        iaps.put("cyberstep.cssp.rm120", new int[] {60000, 0, -1});
        iaps.put("cyberstep.cssp.rm480", new int[] {250000, 0, -1});
        iaps.put("cyberstep.cssp.rm960", new int[] {570000, 0, -1});
        iaps.put("cyberstep.cssp.rm1800", new int[] {1100000, 0, -1});
        iaps.put("cyberstep.cssp.rm3600", new int[] {2400000, 0, -1});
        iaps.put("cyberstep.cssp.rm5000", new int[] {3500000, 0, -1});
        iaps.put("cyberstep.cssp.rm9800", new int[] {7200000, 0, -1});
        iaps.put("com.cyberstep.cssp.room2", new int[] {0, 0, 2});
        iaps.put("com.cyberstep.cssp.room3", new int[] {0, 0, 3});
        iaps.put("com.cyberstep.cssp.room4", new int[] {0, 0, 4});
        iaps.put("com.cyberstep.cssp.room5", new int[] {0, 0, 5});
        iaps.put("com.cyberstep.cssp.room2s", new int[] {0, 0, 2});
        iaps.put("com.cyberstep.cssp.room3s", new int[] {0, 0, 3});
        iaps.put("com.cyberstep.cssp.room4s", new int[] {0, 0, 4});
        iaps.put("com.cyberstep.cssp.room5s", new int[] {0, 0, 5});
        IAP_RM_ITEMS = Collections.unmodifiableMap(iaps);

        // Derived from rental_costumes.conf.sq: [rental_costume_id, time_sec, price_gm]
        Map<Integer, int[]> rentals = new HashMap<Integer, int[]>();
        rentals.put(1, new int[] {202001, 30, 500});
        rentals.put(2, new int[] {204001, 60, 600});
        rentals.put(3, new int[] {207001, 600, 700});
        RENTAL_SETTINGS = Collections.unmodifiableMap(rentals);
    }

    private static JSONObject findOrCreateGachaRecord(JSONObject ud, int gid, int version)
            throws JSONException {
        JSONArray gachaData = ud.optJSONArray("gacha_data");
        if (gachaData == null) {
            gachaData = new JSONArray();
            ud.put("gacha_data", gachaData);
        }
        for (int i = 0; i < gachaData.length(); i++) {
            JSONObject rec = gachaData.optJSONObject(i);
            if (rec != null && rec.optInt("id", -1) == gid) {
                return rec;
            }
        }
        JSONObject rec = new JSONObject();
        rec.put("gacha_version", version);
        rec.put("id", gid);
        rec.put("count", 0);
        rec.put("limit_count", 0);
        rec.put("limit_last_time", -1L);
        rec.put("step_last_time", -1L);
        gachaData.put(rec);
        return rec;
    }

    private static JSONObject grantGachaRewards(JSONObject ud, List<int[]> items)
            throws JSONException {
        JSONObject payload = new JSONObject();
        int roomUid = defaultRoomUid(ud);
        for (int i = 0; i < items.size(); i++) {
            int[] row = items.get(i);
            int kind = row[0];
            int itemId = row[1];
            int num = row[2];
            int rank = row[4];
            int rewardUid = allocUid(ud);
            int targetId = 0;
            if (kind == 4) {
                ensureCostume(ud, itemId);
            } else if (kind == 5) {
                JSONArray furnitures = ud.optJSONArray("furnitures");
                if (furnitures == null) {
                    furnitures = new JSONArray();
                    ud.put("furnitures", furnitures);
                }
                furnitures.put(UserData.makeFurniture(itemId, rewardUid, roomUid));
                targetId = roomUid;
            }
            JSONArray tuple = new JSONArray();
            tuple.put(rewardUid).put(kind).put(itemId).put(num).put(targetId).put(rank);
            payload.put("reward" + i, tuple.toString());
        }
        payload.put("reward" + items.size(), JSONObject.NULL);
        return payload;
    }

    private static JSONObject findFurniture(JSONObject ud, int furnitureUid) {
        JSONArray furnitures = ud.optJSONArray("furnitures");
        if (furnitures != null) {
            for (int i = 0; i < furnitures.length(); i++) {
                JSONObject f = furnitures.optJSONObject(i);
                if (f != null && f.optInt("uid", -1) == furnitureUid) return f;
            }
        }
        return null;
    }

    private static JSONArray productionList(JSONObject ud, long now, boolean[] changedOut)
            throws JSONException {
        UserData.migrateLegacyState(ud);
        JSONArray out = new JSONArray();
        JSONArray furnitures = ud.optJSONArray("furnitures");
        if (furnitures == null) return out;
        for (int i = 0; i < furnitures.length(); i++) {
            JSONObject f = furnitures.optJSONObject(i);
            if (f == null) continue;
            JSONObject p = f.optJSONObject("product");
            if (p == null) continue;
            if (p.optInt("type", 1) == 1 && p.optInt("state", 2) == 2
                    && now >= p.optLong("start_time", 0L) + p.optLong("product_time", 300L)) {
                p.put("state", 3);
                if (changedOut != null && changedOut.length > 0) changedOut[0] = true;
            }
            JSONObject wire = new JSONObject(p.toString());
            wire.put("uid", p.optInt("uid", f.optInt("uid", 0)));
            wire.put("costume_id_list", UserData.parseIntArray(p.opt("costume_id_list")).toString());
            wire.put("reward_states", UserData.parseIntArray(p.opt("reward_states")).toString());
            out.put(wire);
        }
        return out;
    }

    private static int maxTapsForSetting(int productionId) {
        if (productionId == 1) return 30;
        if (productionId == 2) return 40;
        if (productionId == 3 || productionId == 4) return 45;
        return 0;
    }

    private static JSONObject findCostume(JSONObject ud, int id) {
        JSONArray costumes = ud.optJSONArray("costumes");
        if (costumes != null) for (int i = 0; i < costumes.length(); i++) {
            JSONObject c = costumes.optJSONObject(i);
            if (c != null && c.optInt("id", -1) == id) return c;
        }
        return null;
    }

    private static JSONObject roomSlot(JSONObject ud, int index) {
        JSONArray slots = ud.optJSONArray("room_slots");
        return slots != null && index >= 0 && index < slots.length()
                ? slots.optJSONObject(index) : null;
    }

    private static JSONArray residents(JSONObject slot) throws JSONException {
        JSONArray list = slot.optJSONArray("reside_charas");
        if (list == null) {
            list = new JSONArray();
            slot.put("reside_charas", list);
        }
        return list;
    }

    private static int roomId(JSONObject ud, JSONObject slot) {
        int roomUid = slot.optInt("room_uid", -1);
        JSONArray edits = ud.optJSONArray("room_edits");
        if (edits != null) for (int i = 0; i < edits.length(); i++) {
            JSONObject edit = edits.optJSONObject(i);
            if (edit != null && edit.optInt("uid", -1) == roomUid) {
                return edit.optInt("room_id", -1);
            }
        }
        return -1;
    }

    private static boolean hasInt(JSONArray values, int value) {
        for (int i = 0; values != null && i < values.length(); i++) {
            if (values.optInt(i, Integer.MIN_VALUE) == value) return true;
        }
        return false;
    }

    private static int indexOfInt(JSONArray values, int value) {
        for (int i = 0; values != null && i < values.length(); i++) {
            if (values.optInt(i, Integer.MIN_VALUE) == value) return i;
        }
        return -1;
    }

    private static Integer layoutInteger(Object value, boolean allowNegative) {
        if (!(value instanceof Number)) return null;
        double number = ((Number) value).doubleValue();
        if (!Double.isFinite(number) || number != Math.rint(number)
                || number < (allowNegative ? Integer.MIN_VALUE : 0)
                || number > Integer.MAX_VALUE) return null;
        return Integer.valueOf((int) number);
    }

    private static Double layoutCoordinate(Object value) {
        if (!(value instanceof Number)) return null;
        double number = ((Number) value).doubleValue();
        return Double.isFinite(number) ? Double.valueOf(number) : null;
    }

    private static boolean handleFurnitureLayout(JsonStore store, Object params, String uid,
            boolean debug, boolean remove) throws JSONException {
        if (!(params instanceof JSONArray)) return false;
        JSONArray args = (JSONArray) params;
        if (args.length() != (remove ? 2 : 7)) return false;
        Integer furnitureUid = layoutInteger(args.opt(0), false);
        Integer roomIndex = layoutInteger(args.opt(1), false);
        Integer angle = remove ? null : layoutInteger(args.opt(5), true);
        Double x = remove ? null : layoutCoordinate(args.opt(2));
        Double y = remove ? null : layoutCoordinate(args.opt(3));
        Double z = remove ? null : layoutCoordinate(args.opt(4));
        Integer view = remove ? null : layoutInteger(args.opt(6), false);
        if (furnitureUid == null || roomIndex == null
                || (!remove && (angle == null || x == null || y == null || z == null || view == null))) {
            return false;
        }

        JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
        JSONObject slot = roomSlot(ud, roomIndex.intValue());
        if (slot == null) return false;
        int roomUid = slot.optInt("room_uid", -1);
        JSONArray rooms = ud.optJSONArray("room_edits");
        JSONObject room = null;
        if (rooms != null) for (int i = 0; i < rooms.length(); i++) {
            JSONObject candidate = rooms.optJSONObject(i);
            if (candidate != null && candidate.optInt("uid", -1) == roomUid) {
                room = candidate;
                break;
            }
        }
        if (room == null) return false;

        JSONArray furnitures = ud.optJSONArray("furnitures");
        JSONObject furniture = null;
        if (furnitures != null) for (int i = 0; i < furnitures.length(); i++) {
            JSONObject candidate = furnitures.optJSONObject(i);
            if (candidate == null || candidate.optInt("uid", -1) != furnitureUid.intValue()) continue;
            int assignedRoom = candidate.has("room_id")
                    ? candidate.optInt("room_id", 1) : candidate.optInt("room_idx", 1);
            if (assignedRoom == roomUid) furniture = candidate;
            break;
        }
        if (furniture == null) return false;

        JSONArray layouts = room.optJSONArray("layouts");
        if (layouts == null) {
            layouts = new JSONArray();
            room.put("layouts", layouts);
        }
        boolean wasPlaced = false;
        for (int i = layouts.length() - 1; i >= 0; i--) {
            JSONArray layout = layouts.optJSONArray(i);
            Integer placedUid = layout != null && layout.length() > 0
                    ? layoutInteger(layout.opt(0), false) : null;
            if (placedUid != null && placedUid.intValue() == furnitureUid.intValue()) {
                layouts.remove(i);
                wasPlaced = true;
            }
        }
        if (remove) {
            if (wasPlaced) store.save(uid, ud);
            return true;
        }
        JSONArray layout = new JSONArray();
        layout.put(furnitureUid);
        layout.put(x);
        layout.put(y);
        layout.put(z);
        layout.put(angle);
        layouts.put(layout);
        furniture.put("current_view_index", view);
        store.save(uid, ud);
        return true;
    }

    private static boolean validResidentAdds(JSONObject ud, int roomId, JSONArray current,
            JSONArray adds, JSONArray removals, boolean autoAdd) {
        Set<Integer> remainingCharacters = new HashSet<Integer>();
        for (int i = 0; i < current.length(); i++) {
            int id = current.optInt(i, -1);
            int character = RoomCatalog.characterForCostume(id);
            if (character >= 0 && !hasInt(removals, id)) remainingCharacters.add(character);
        }
        Set<Integer> addedCharacters = new HashSet<Integer>();
        for (int i = 0; i < adds.length(); i++) {
            int id = adds.optInt(i, -1);
            int character = RoomCatalog.characterForCostume(id);
            if (character < 0
                    || (autoAdd ? !RoomCatalog.isReleased(ud, roomId, character) : findCostume(ud, id) == null)
                    || remainingCharacters.contains(character)
                    || !addedCharacters.add(character)) return false;
        }
        return current.length() - removals.length() + adds.length()
                <= RoomCatalog.RESIDENT_CAPACITY;
    }

    private static void removeInts(JSONArray list, JSONArray removed) {
        for (int i = list.length() - 1; i >= 0; i--) {
            if (hasInt(removed, list.optInt(i, Integer.MIN_VALUE))) list.remove(i);
        }
    }
    private static int productUid(Object params) {
        return extractIntParam(params, "uid", -1);
    }

    // production_id values copied from the preserved furnitures.conf.sq catalog.
    private static final String FURNITURE_PRODUCTION_IDS =
            "101:1,104:4,105:2,107:1,109:3,7801:1,7804:4,7805:2,7807:3,7809:2,"
            + "1801:1,1804:4,7904:4,5204:4,8001:1,8004:4,8005:2,8009:3,8007:1,"
            + "5304:4,5305:2,5307:3,5309:3,8104:4,5401:1,5404:4,5405:2,5407:1,"
            + "5409:1,8201:1,8204:4,8205:2,8207:1,8209:1,5504:4,5505:2,5507:3,"
            + "5509:1,8304:4,801:1,803:1,807:4,809:1,8401:1,8403:1,8407:4,"
            + "1901:1,1907:3,1909:1,8507:4,5601:1,5603:1,5607:4,5609:1,8603:1,"
            + "8607:4,5701:1,5707:4,5709:1,8701:1,8707:4,5801:1,5807:4,5809:1,"
            + "8807:4,5901:1,5907:4,5909:1,8901:1,8907:4,905:1,906:2,907:1,"
            + "908:3,909:2,10006:2,10007:1,10008:3,10009:2,3605:1,3606:2,3607:1,"
            + "3608:3,3609:2,10106:2,10107:3,10108:3,10109:2,4405:1,4406:2,4409:2,"
            + "9606:2,9609:2,4505:1,4506:2,4509:2,9706:2,9709:2,4605:1,4606:2,"
            + "4609:2,9806:2,9809:2,4705:1,4706:2,4709:2,9906:2,9909:2,6605:2,"
            + "6606:1,6607:1,10801:1,10805:2,10806:2,6705:2,6707:1,10901:1,6807:1,"
            + "6907:1,7005:2,7006:2,7007:1,11201:1,11205:2,11206:2,7105:2,7106:2,"
            + "7107:1,602:1,11402:1,3702:1,11502:1,4802:1,11602:1,4902:1,11702:1,"
            + "5002:1,11802:1,5102:1,11902:1,6001:1,6002:1,6003:2,6006:4,10201:1,"
            + "10202:1,6102:1,6103:1,10302:1,6202:1,6203:1,10402:1,6301:1,6302:1,"
            + "6303:1,10502:1,6402:1,6403:1,10602:1,6502:1,6503:1,10702:1,7706:1,"
            + "14106:1,14206:1,14306:1,14406:1,14506:1,1308:1,1501:1,1504:3,1507:4,"
            + "1508:3,9001:1,9004:3,9007:4,9008:3,3801:1,3807:4,3808:1,9101:1,"
            + "9104:3,9107:4,9108:1,4007:4,9204:3,9207:4,4107:4,9304:3,9307:4,"
            + "4201:1,4207:4,4208:1,9401:1,9404:3,9407:4,9408:3,4307:4,9504:3,"
            + "9507:4,1605:1,12005:1,12105:1,12205:1,12305:1,12405:1,2001:3,2003:3,"
            + "13601:1,13701:1,13801:1,13901:1,14001:1";

    private static int productionSettingId(int furnitureId) {
        String needle = "," + furnitureId + ":";
        int at = ("," + FURNITURE_PRODUCTION_IDS).indexOf(needle);
        if (at < 0) return -1;
        int valueStart = at + needle.length() - 1;
        int end = FURNITURE_PRODUCTION_IDS.indexOf(',', valueStart);
        if (end < 0) end = FURNITURE_PRODUCTION_IDS.length();
        return Integer.parseInt(FURNITURE_PRODUCTION_IDS.substring(valueStart, end));
    }

    private static int productTime(int settingId) {
        // furniture_item_productions.conf.sq defines 300 seconds for all four IDs.
        return settingId >= 1 && settingId <= 4 ? 300 : -1;
    }

    private static JSONArray productionRewardStates() {
        return new JSONArray().put(0).put(1).put(2).put(3);
    }

    /**
     * Mirrors FurnitureAmountData/RoomEditData: count every furniture UID assigned to the room,
     * whether placed or still in its property inventory, then apply its tap-GM setting. The pool
     * wire carries no room UID, and offline userdata has no persisted active-room field, so use
     * the first room edit. Furniture 100004 overrides the default base tap GM of 5 to 0.
     */
    private static int roomTapHappiness(JSONObject ud) {
        JSONArray rooms = ud.optJSONArray("room_edits");
        JSONObject firstRoom = rooms != null && rooms.length() > 0
                ? rooms.optJSONObject(0) : null;
        JSONArray furnitures = ud.optJSONArray("furnitures");
        if (firstRoom == null || furnitures == null) return 0;
        int roomUid = firstRoom.optInt("uid", 1);

        Map<Integer, Integer> counts = new HashMap<>();
        Set<Integer> seenUids = new HashSet<>();
        for (int i = 0; i < Math.min(furnitures.length(), 10000); i++) {
            JSONObject furniture = furnitures.optJSONObject(i);
            if (furniture == null) continue;
            int furnitureUid = furniture.optInt("uid", -1);
            if (furnitureUid < 0 || !seenUids.add(furnitureUid)) continue;
            int assignedRoom = furniture.has("room_id")
                    ? furniture.optInt("room_id", roomUid)
                    : furniture.optInt("room_idx", roomUid);
            if (assignedRoom != roomUid) continue;
            int furnitureId = furniture.optInt("furniture_id", -1);
            counts.put(furnitureId, counts.containsKey(furnitureId)
                    ? counts.get(furnitureId) + 1 : 1);
        }
        int total = 0;
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            int base = entry.getKey() == 100004 ? 0 : 5;
            int amount = entry.getValue();
            total += base * (amount == 1 ? 1 : amount == 2 ? 1.6 : 1.8);
        }
        return total;
    }

    private static JSONObject findPanel(JSONObject ud, int panelId) {
        JSONArray panels = ud.optJSONArray("panel_missions");
        if (panels == null) return null;
        for (int i = 0; i < panels.length(); i++) {
            JSONObject panel = panels.optJSONObject(i);
            if (panel != null && panel.optInt("id", -1) == panelId) return panel;
        }
        return null;
    }

    private static JSONObject panelMission(JSONObject ud, int panelId, int missionId) {
        JSONObject panel = findPanel(ud, panelId);
        JSONArray missions = panel != null ? panel.optJSONArray("missions") : null;
        if (missions == null) return null;
        for (int j = 0; j < missions.length(); j++) {
            JSONObject mission = missions.optJSONObject(j);
            if (mission != null && mission.optInt("id", -1) == missionId) return mission;
        }
        return null;
    }

    private static int missionThreshold(int missionId) {
        Integer v = MISSION_THRESHOLDS.get(missionId);
        return v != null ? v.intValue() : 1;
    }

    private static void recomputePanelAllCleared(JSONObject panel) throws JSONException {
        if (panel == null) return;
        JSONArray missions = panel.optJSONArray("missions");
        if (missions == null || missions.length() == 0) return;
        for (int i = 0; i < missions.length(); i++) {
            JSONObject m = missions.optJSONObject(i);
            if (m == null || !m.optBoolean("cleared")) {
                panel.put("all_cleared", false);
                return;
            }
        }
        panel.put("all_cleared", true);
    }

    private static void updatePanel101Completion(JSONObject ud, JSONObject mission)
            throws JSONException {
        if (mission == null) return;
        int id = mission.optInt("id", -1);
        int required = id == 20 ? 100 : (id == 30 || id == 40 ? 1 : -1);
        if (!mission.optBoolean("cleared") && required > 0
                && mission.optInt("progress", 0) >= required) {
            mission.put("cleared", true);
        }
        recomputePanelAllCleared(findPanel(ud, 101));
    }

    private static boolean hasFurniturePlaced(JSONObject ud, int furnitureId) {
        JSONArray furnitures = ud.optJSONArray("furnitures");
        JSONArray edits = ud.optJSONArray("room_edits");
        if (furnitures == null || edits == null) return false;
        for (int i = 0; i < edits.length(); i++) {
            JSONObject room = edits.optJSONObject(i);
            JSONArray layouts = room != null ? room.optJSONArray("layouts") : null;
            if (layouts == null) continue;
            for (int j = 0; j < layouts.length(); j++) {
                JSONArray layout = layouts.optJSONArray(j);
                if (layout == null || layout.length() == 0) continue;
                int furnitureUid = layout.optInt(0, -1);
                for (int k = 0; k < furnitures.length(); k++) {
                    JSONObject furniture = furnitures.optJSONObject(k);
                    if (furniture != null && furniture.optInt("uid", -1) == furnitureUid
                            && furniture.optInt("furniture_id", -1) == furnitureId) return true;
                }
            }
        }
        return false;
    }

    private static boolean ensurePanelMission(JSONObject ud, int panelId) throws JSONException {
        int[] missionIds = PANEL_MISSIONS.get(panelId);
        if (missionIds == null) return false;
        JSONArray panels = ud.optJSONArray("panel_missions");
        if (panels == null) {
            panels = new JSONArray();
            ud.put("panel_missions", panels);
        }
        if (findPanel(ud, panelId) != null) return false;
        JSONObject panel = new JSONObject();
        panel.put("id", panelId);
        JSONArray missions = new JSONArray();
        for (int id : missionIds) {
            JSONObject mission = new JSONObject();
            mission.put("id", id);
            mission.put("progress", 0);
            mission.put("cleared", false);
            mission.put("set_piece", false);
            missions.put(mission);
        }
        panel.put("missions", missions);
        panel.put("all_cleared", false);
        panel.put("clear_date", -1);
        panel.put("received_reward", false);
        panel.put("prev_mid_list", new JSONArray());
        panels.put(panel);
        return true;
    }

    static int productShortenCost(double remaining, int secondsPerRm) {
        if (!Double.isFinite(remaining) || remaining <= 0 || secondsPerRm <= 0) return -1;
        double cost = Math.floor(remaining / secondsPerRm) + 1;
        return Double.isFinite(cost) && cost <= Integer.MAX_VALUE ? (int) cost : -1;
    }

    private static JSONObject workData(JSONObject costume) {
        return costume == null ? null : costume.optJSONObject("work_data");
    }

    private static WorkCatalog.Setting workSetting(int id) {
        return WorkCatalog.SETTINGS.get(id);
    }

    private static int maxCostumeHealth(JSONObject costume) {
        return UserData.maxCostumeHealth(costume.optInt("id", -1), costume.optInt("level", 1));
    }

    /** Computes health recovered since closet_time per CostumeSetting.calcRecoverHealth (0 for shipped 0/0 config). */
    private static int calcRecoverHealth(JSONObject costume, long now) {
        if (costume == null) return 0;
        long closetTime = costume.optLong("closet_time", -1L);
        if (closetTime < 0 || now <= closetTime) return 0;
        // All 289 entries in costumes.conf.sq define recover_health_time = 0, recover_health_value = 0.
        return 0;
    }

    private static int[] selectWorkReward(JSONArray collected, int workId) {
        WorkCatalog.Setting setting = WorkCatalog.SETTINGS.get(workId);
        if (setting == null) return new int[] {-1, 3, 0, 0, 0};
        int[][] rows = setting.rewards;
        boolean[] used = new boolean[rows.length];
        int total = 0;
        for (int i = 0; i < rows.length; i++) {
            boolean seen = false;
            if (collected != null) {
                for (int j = 0; j < collected.length(); j++) {
                    if (collected.optInt(j, -1) == i) { seen = true; break; }
                }
            }
            used[i] = seen;
            if (!seen) total += rows[i][3];
        }
        if (total == 0) return new int[] {-1, 3, 0, setting.gm, 100};
        int roll = RNG.nextInt(total);
        for (int i = 0; i < rows.length; i++) {
            if (!used[i] && (roll -= rows[i][3]) < 0) {
                return new int[] {i, rows[i][0], rows[i][1], rows[i][2], rows[i][3]};
            }
        }
        return new int[] {-1, 3, 0, setting.gm, 100};
    }

    private static JSONObject unlockRoomToUser(JSONObject ud, int rawRoomId) throws JSONException {
        int roomId = RoomCatalog.resolveRoomId(rawRoomId);
        if (roomId <= 0 || findRoomEditByCatalogId(ud, roomId) != null) {
            return null;
        }
        int roomUid = findRoomEdit(ud, roomId) == null ? roomId : allocUid(ud);
        int firstPanelId = RoomCatalog.firstPanelMissionId(roomId);

        JSONArray roomEdits = ud.optJSONArray("room_edits");
        if (roomEdits == null) {
            roomEdits = new JSONArray();
            ud.put("room_edits", roomEdits);
        }
        JSONArray roomFurnitures = ud.optJSONArray("furnitures");
        if (roomFurnitures == null) {
            roomFurnitures = new JSONArray();
            ud.put("furnitures", roomFurnitures);
        }
        JSONArray roomSlots = ud.optJSONArray("room_slots");
        if (roomSlots == null) {
            roomSlots = new JSONArray();
            ud.put("room_slots", roomSlots);
        }

        JSONArray layouts = new JSONArray();
        JSONArray wireLayouts = new JSONArray();
        int[][] init = RoomCatalog.initFurnitures(roomId);
        for (int[] row : init) {
            int fUid = allocUid(ud);
            int fid = row[0];
            int x = row[1];
            int z = row[2];
            int angle = row[3];
            roomFurnitures.put(UserData.makeFurniture(fid, fUid, roomUid));
            layouts.put(new JSONArray().put(fUid).put(x).put(0).put(z).put(angle));
            JSONObject wf = new JSONObject();
            wf.put("id", fid);
            wf.put("uid", fUid);
            wf.put("rid", roomUid);
            wf.put("pos", new JSONArray().put(x).put(0).put(z).toString());
            wf.put("angle", angle);
            wireLayouts.put(wf);
        }

        JSONObject re = new JSONObject();
        re.put("uid", roomUid);
        re.put("room_id", roomId);
        re.put("layouts", layouts);
        re.put("panel_mission_id", firstPanelId);
        re.put("gmoney", 0);
        roomEdits.put(re);

        JSONObject slot = new JSONObject();
        slot.put("room_uid", roomUid);
        slot.put("reside_charas", new JSONArray());
        roomSlots.put(slot);

        JSONArray newPanels = new JSONArray();
        if (firstPanelId > 0 && ensurePanelMission(ud, firstPanelId)) {
            newPanels.put(firstPanelId);
        }
        ud.put("bonus_hapiness_num", ud.optInt("bonus_hapiness_num", 5) + 1);

        JSONObject info = new JSONObject();
        info.put("room_uid", roomUid);
        info.put("room_id", roomId);
        info.put("first_panel_id", firstPanelId);
        info.put("new_panel_mission_ids", newPanels);
        info.put("furniture_layouts", wireLayouts);
        return info;
    }

    private static String extractIapItemId(Object params) {
        if (params instanceof JSONObject) {
            JSONObject obj = (JSONObject) params;
            for (String key : new String[] {"productId", "item_id", "product_id"}) {
                String v = obj.optString(key, "");
                if (v.length() > 0) return v;
            }
            if (obj.has("receipt")) {
                return extractIapItemId(obj.opt("receipt"));
            }
        } else if (params instanceof String) {
            String s = ((String) params).trim();
            if (s.startsWith("{")) {
                try {
                    return extractIapItemId(new JSONObject(s));
                } catch (JSONException ignored) {
                }
            }
            if (s.length() > 0 && IAP_RM_ITEMS.containsKey(s)) return s;
        }
        return "";
    }

    public static JSONObject handleEntrance(JsonStore store, JSONObject params, boolean debug)
            throws JSONException {
        int cmd = params.optInt("cmd", 0);
        String uidIn = params.optString("uuid", "");
        if (uidIn == null || uidIn.length() == 0) {
            uidIn = UUID.randomUUID().toString();
        }

        switch (cmd) {
            case ENTRANCE_CMD_AUTH: {
                String sessionId = UUID.randomUUID().toString();
                UserData.LoadResult res = UserData.loadOrCreateUser(store, uidIn, debug);
                res.userData.put("last_login", UserData.gameServerTime());
                store.save(uidIn, res.userData);

                JSONObject resp = makeResponse(ENTRANCE_CMD_AUTH);
                resp.put("uuid", uidIn);
                resp.put("sessionId", sessionId);
                resp.put("addr", JSONObject.NULL);
                resp.put("first_login", res.isNew);
                resp.put("userdata", UserData.serializeUserData(res.userData));
                return resp;
            }
            case ENTRANCE_CMD_AGREED_TOS:
                return makeResponse(ENTRANCE_CMD_AGREED_TOS);

            case ENTRANCE_CMD_TAKEOVER_ISSUE: {
                String password = params.optString("password", "");
                byte[] bytes = new byte[4];
                RNG.nextBytes(bytes);
                StringBuilder hex = new StringBuilder(8);
                for (byte b : bytes) {
                    hex.append(String.format("%02X", b & 0xFF));
                }
                String code = "T" + hex.toString();
                JSONObject codes = store.load(TAKEOVER_STORE_KEY);
                if (codes == null) {
                    codes = new JSONObject();
                }
                JSONObject entry = new JSONObject();
                entry.put("uuid", uidIn);
                entry.put("password", password);
                entry.put("created_at", UserData.gameServerTime());
                codes.put(code, entry);
                store.save(TAKEOVER_STORE_KEY, codes);

                JSONObject resp = makeResponse(ENTRANCE_CMD_TAKEOVER_ISSUE);
                resp.put("takeover_code", code);
                return resp;
            }
            case ENTRANCE_CMD_TAKEOVER_USE: {
                String code = params.optString("takeover_code", "").trim().toUpperCase();
                String password = params.optString("password", "");
                JSONObject codes = store.load(TAKEOVER_STORE_KEY);
                JSONObject entry = (code.length() == 9 && codes != null) ? codes.optJSONObject(code) : null;
                if (entry == null) {
                    return makeResponse(ENTRANCE_CMD_TAKEOVER_USE, RESPONSE_TAKEOVER_MISS);
                }
                long createdAt = entry.optLong("created_at", -1L);
                long now = UserData.gameServerTime();
                if (createdAt < 0 || now - createdAt > TAKEOVER_TTL_SEC
                        || !password.equals(entry.optString("password", null))) {
                    return makeResponse(ENTRANCE_CMD_TAKEOVER_USE, RESPONSE_TAKEOVER_MISS);
                }
                String targetUuid = entry.optString("uuid", "");
                if (params.has("uuid")) {
                    String callerUuid = params.optString("uuid", "").trim();
                    if (callerUuid.length() > 0 && callerUuid.equals(targetUuid)) {
                        return makeResponse(ENTRANCE_CMD_TAKEOVER_USE, RESPONSE_TAKEOVER_EQUAL);
                    }
                }
                codes.remove(code);
                store.save(TAKEOVER_STORE_KEY, codes);
                JSONObject resp = makeResponse(ENTRANCE_CMD_TAKEOVER_USE);
                resp.put("uuid", targetUuid.length() > 0 ? targetUuid : uidIn);
                return resp;
            }
            case ENTRANCE_CMD_DEBUG_NEW_DATA:
            case ENTRANCE_CMD_DEBUG_TEST_DATA:
            case ENTRANCE_CMD_DEBUG_TUTORIALEND_DATA:
            case ENTRANCE_CMD_DEBUG_COMPLETE_DATA: {
                if (!debug) {
                    return makeResponse(cmd, RESPONSE_NOT_ALLOWED);
                }
                String sessionId = UUID.randomUUID().toString();
                JSONObject ud = UserData.createDefaultUser(uidIn, false);
                if (cmd == ENTRANCE_CMD_DEBUG_TUTORIALEND_DATA
                        || cmd == ENTRANCE_CMD_DEBUG_COMPLETE_DATA) {
                    JSONArray tuts = new JSONArray();
                    for (int i = 1; i <= 5; i++) {
                        tuts.put(i);
                    }
                    ud.put("end_tutorial_ids", tuts);
                }
                if (cmd == ENTRANCE_CMD_DEBUG_COMPLETE_DATA) {
                    ud.put("gmoney", 999999);
                    ud.getJSONArray("room_edits").getJSONObject(0).put("gmoney", 999999);
                    ud.put("freerm", 9999);
                }
                store.save(uidIn, ud);

                JSONObject resp = makeResponse(cmd);
                resp.put("uuid", uidIn);
                resp.put("sessionId", sessionId);
                resp.put("addr", JSONObject.NULL);
                resp.put("first_login", true);
                resp.put("userdata", UserData.serializeUserData(ud));
                return resp;
            }
            default:
                return makeResponse(cmd, RESPONSE_INVALID_REQUEST);
        }
    }

    public static synchronized JSONObject handleMain(
            JsonStore store, int cmd, Object params, String uid, boolean debug) throws JSONException {
        switch (cmd) {
            case MAIN_CMD_SESSION_CHECK:
                return makeResponse(MAIN_CMD_SESSION_CHECK);

            case MAIN_CMD_GET_ALL: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject resp = makeResponse(MAIN_CMD_GET_ALL);
                resp.put("userdata", UserData.serializeUserData(ud));
                return resp;
            }
            case MAIN_CMD_UPDATE_USERDATA: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject resp = makeResponse(MAIN_CMD_UPDATE_USERDATA);
                resp.put("userdata", UserData.serializeUserData(ud));
                return resp;
            }
            case MAIN_CMD_SAVE_USERDATA:
                return makeResponse(MAIN_CMD_SAVE_USERDATA);

            case MAIN_CMD_GET_RM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int freerm = ud.optInt("freerm", 100);
                int rmoney = ud.optInt("rmoney", 0);
                JSONObject resp = makeResponse(MAIN_CMD_GET_RM);
                resp.put("free_rm", freerm);
                resp.put("freerm", freerm);
                resp.put("rmoney", rmoney);
                return resp;
            }
            case MAIN_CMD_GET_GM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int gm = ud.optInt("gmoney", 5000);
                JSONObject resp = makeResponse(MAIN_CMD_GET_GM);
                resp.put("gm", gm);
                resp.put("gmoney", gm);
                return resp;
            }
            case MAIN_CMD_LOAD_CONF: {
                JSONObject conf = new JSONObject();
                conf.put("GameRule", GameSettings.getGameRule().toString());
                conf.put("ConditionSetting", "[]");
                JSONObject resp = makeResponse(MAIN_CMD_LOAD_CONF);
                resp.put("conf", conf);
                return resp;
            }
            case MAIN_CMD_SEND_LOG:
                return makeResponse(MAIN_CMD_SEND_LOG);

            case MAIN_CMD_CLIENT_REPORT:
            case MAIN_CMD_REGISTER_TOKEN:
                return makeResponse(cmd);

            case MAIN_CMD_END_TUTORIAL: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray existing = ud.optJSONArray("end_tutorial_ids");
                if (existing == null) {
                    existing = new JSONArray();
                    ud.put("end_tutorial_ids", existing);
                }
                JSONArray toAdd = new JSONArray();
                if (params instanceof JSONObject) {
                    JSONObject obj = (JSONObject) params;
                    JSONArray ids = obj.optJSONArray("ids");
                    if (ids != null) {
                        toAdd = ids;
                    } else if (obj.has("id")) {
                        toAdd.put(obj.optInt("id"));
                    }
                } else if (params instanceof Number) {
                    toAdd.put(((Number) params).intValue());
                } else if (params instanceof JSONArray) {
                    toAdd = (JSONArray) params;
                }
                boolean changed = false;
                for (int i = 0; i < toAdd.length(); i++) {
                    int tid = toAdd.optInt(i);
                    boolean found = false;
                    for (int j = 0; j < existing.length(); j++) {
                        if (existing.optInt(j) == tid) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        existing.put(tid);
                        changed = true;
                    }
                }
                if (changed) {
                    store.save(uid, ud);
                }
                JSONObject resp = makeResponse(MAIN_CMD_END_TUTORIAL);
                resp.put("new_panel_mission_ids", "[]");
                resp.put("set_panel_mission_id", -1);
                return resp;
            }
            case MAIN_CMD_TUTORIAL_ADD_HAPINESS: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                addGm(ud, 500);
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_TUTORIAL_ADD_HAPINESS);
            }
            case MAIN_CMD_INPUT_PLAYERINFO: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                if (params instanceof JSONObject) {
                    JSONObject obj = (JSONObject) params;
                    if (obj.has("name")) {
                        ud.put("name", obj.optString("name", "Player"));
                    }
                    if (obj.has("sex")) {
                        ud.put("sex", obj.optInt("sex", 0));
                    }
                    store.save(uid, ud);
                }
                return makeResponse(MAIN_CMD_INPUT_PLAYERINFO);
            }
            case MAIN_CMD_SELECT_FIRST_COSTUME: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int idx = extractIntParam(params, "idx", 0);
                int cosId = (idx >= 0 && idx < FIRST_COSTUME_IDS.length)
                        ? FIRST_COSTUME_IDS[idx]
                        : FIRST_COSTUME_IDS[0];
                ensureCostume(ud, cosId);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_SELECT_FIRST_COSTUME);
                resp.put("costume_id", cosId);
                return resp;
            }
            case MAIN_CMD_WORK_START: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int costumeId;
                int selection;
                if (params instanceof JSONArray) {
                    JSONArray a = (JSONArray) params;
                    costumeId = a.optInt(0, -1);
                    selection = a.optInt(1, 0);
                } else {
                    costumeId = extractIntParam(params, "costume_id", -1);
                    selection = extractIntParam(params, "work_id",
                            extractIntParam(params, "action_index", 0));
                }
                JSONObject costume = findCostume(ud, costumeId);
                long now = UserData.gameServerTime();
                int[] actions = WorkCatalog.ACTIONS.get(costumeId);
                int workId = actions != null && selection >= 0 && selection < actions.length
                        ? actions[selection] : -1;
                WorkCatalog.Setting setting = workSetting(workId);
                if (costume != null && setting != null && workData(costume) == null
                        && costume.optInt("health", 0) >= setting.health) {
                    costume.put("health", costume.optInt("health", 0) - setting.health);
                    JSONObject work = new JSONObject();
                    work.put("state", 1);
                    work.put("start_time", now);
                    work.put("costume_id", costumeId);
                    work.put("work_id", workId);
                    work.put("room_id", 1);
                    costume.put("work_data", work);
                    store.save(uid, ud);
                    JSONObject resp = makeResponse(MAIN_CMD_WORK_START);
                    resp.put("work_id", workId);
                    resp.put("start_time", now);
                    return resp;
                }
                JSONObject resp = makeResponse(MAIN_CMD_WORK_START);
                resp.put("work_id", -1);
                resp.put("start_time", now);
                return resp;
            }
            case MAIN_CMD_WORK_UPDATE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int costumeId = params instanceof JSONArray
                        ? ((JSONArray) params).optInt(0, -1)
                        : extractIntParam(params, "costume_id", -1);
                JSONObject work = workData(findCostume(ud, costumeId));
                int id = work != null ? work.optInt("work_id", -1) : -1;
                WorkCatalog.Setting setting = workSetting(id);
                long remaining = work != null && setting != null
                        ? Math.max(0L, work.optLong("start_time", 0L) + setting.time
                                - UserData.gameServerTime()) : 0L;
                JSONObject resp = makeResponse(MAIN_CMD_WORK_UPDATE);
                resp.put("remaining_time", remaining);
                if (remaining > 0) resp.put("ret", -9);
                return resp;
            }
            case MAIN_CMD_WORK_COMPLETE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int costumeId = params instanceof JSONArray
                        ? ((JSONArray) params).optInt(0, -1)
                        : extractIntParam(params, "costume_id", -1);
                JSONObject costume = findCostume(ud, costumeId);
                JSONObject work = workData(costume);
                int id = work != null ? work.optInt("work_id", -1) : -1;
                long now = UserData.gameServerTime();
                WorkCatalog.Setting setting = workSetting(id);
                if (work == null || setting == null
                        || work.optLong("start_time", 0L) + setting.time > now) {
                    JSONObject resp = makeResponse(MAIN_CMD_WORK_COMPLETE);
                    resp.put("work_id", id);
                    resp.put("reward_index", -1);
                    return resp;
                }
                JSONObject rewards = ud.optJSONObject("work_rewards");
                if (rewards == null) { rewards = new JSONObject(); ud.put("work_rewards", rewards); }
                JSONObject byWork = rewards.optJSONObject(String.valueOf(costumeId));
                if (byWork == null) { byWork = new JSONObject(); rewards.put(String.valueOf(costumeId), byWork); }
                JSONArray collected = byWork.optJSONArray(String.valueOf(id));
                int[] reward = selectWorkReward(collected, id);
                if (collected == null) { collected = new JSONArray(); byWork.put(String.valueOf(id), collected); }
                if (reward[0] >= 0) collected.put(reward[0]);
                int uid0 = allocUid(ud);
                int uid1 = allocUid(ud);
                int uid2 = allocUid(ud);
                int uid3 = allocUid(ud);
                addGm(ud, setting.gm + (reward[1] == 3 ? reward[3] : 0));
                costume.put("exp", costume.optInt("exp", 0) + setting.costumeExp);
                int targetRoomUid = reward[1] == 5 ? defaultRoomUid(ud) : 0;
                int roomId = work.optInt("room_id", 1);
                if (reward[1] == 2) ud.put("freerm", ud.optInt("freerm", 100) + reward[3]);
                else if (reward[1] == 5) {
                    JSONArray furniture = ud.optJSONArray("furnitures");
                    if (furniture == null) { furniture = new JSONArray(); ud.put("furnitures", furniture); }
                    furniture.put(UserData.makeFurniture(reward[2], uid3, targetRoomUid));
                } else if (reward[1] == 9) {
                    JSONArray chars = ud.optJSONArray("characters");
                    Integer mappedCharacter = WorkCatalog.CHARACTERS.get(costumeId);
                    int characterId = mappedCharacter != null ? mappedCharacter : costumeId / 1000;
                    if (chars != null) for (int i = 0; i < chars.length(); i++) {
                        JSONObject ch = chars.optJSONObject(i);
                        if (ch != null && ch.optInt("id", -1) == characterId) {
                            JSONArray motions = ch.optJSONArray("motions");
                            if (motions == null) { motions = new JSONArray(); ch.put("motions", motions); }
                            boolean found = false;
                            for (int j = 0; j < motions.length(); j++) if (motions.optInt(j) == reward[2]) found = true;
                            if (!found) motions.put(reward[2]);
                        }
                    }
                }
                costume.remove("work_data");
                JSONObject resp = makeResponse(MAIN_CMD_WORK_COMPLETE);
                resp.put("work_id", id);
                resp.put("reward_index", reward[0]);
                store.save(uid, ud);
                JSONArray reward0 = new JSONArray();
                reward0.put(uid0); reward0.put(11); reward0.put(costumeId);
                reward0.put(setting.costumeExp); reward0.put(costumeId);
                JSONArray reward1 = new JSONArray();
                reward1.put(uid1); reward1.put(13); reward1.put(roomId);
                reward1.put(setting.roomExp); reward1.put(roomId);
                JSONArray reward2 = new JSONArray();
                reward2.put(uid2); reward2.put(3); reward2.put(0);
                reward2.put(setting.gm); reward2.put(0);
                JSONArray reward3 = new JSONArray();
                reward3.put(uid3); reward3.put(reward[1]); reward3.put(reward[2]);
                reward3.put(reward[3]); reward3.put(targetRoomUid);
                resp.put("reward0", reward0.toString());
                resp.put("reward1", reward1.toString());
                resp.put("reward2", reward2.toString());
                resp.put("reward3", reward3.toString());
                return resp;
            }
            case MAIN_CMD_WORK_CANCEL: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int costumeId = params instanceof JSONArray
                        ? ((JSONArray) params).optInt(0, -1)
                        : extractIntParam(params, "costume_id", -1);
                JSONObject costume = findCostume(ud, costumeId);
                JSONObject work = workData(costume);
                int id = work != null ? work.optInt("work_id", -1) : -1;
                if (work != null) {
                    WorkCatalog.Setting setting = workSetting(id);
                    if (setting != null) {
                        costume.put("health", Math.min(maxCostumeHealth(costume),
                                costume.optInt("health", 0) + setting.health));
                    }
                    costume.remove("work_data");
                    store.save(uid, ud);
                }
                JSONObject resp = makeResponse(MAIN_CMD_WORK_CANCEL);
                resp.put("work_id", id);
                return resp;
            }
            case MAIN_CMD_WORK_SHORTENING: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int costumeId = params instanceof JSONArray
                        ? ((JSONArray) params).optInt(0, -1)
                        : extractIntParam(params, "costume_id", -1);
                JSONObject work = workData(findCostume(ud, costumeId));
                int id = work != null ? work.optInt("work_id", -1) : -1;
                WorkCatalog.Setting setting = workSetting(id);
                long remaining = work != null && setting != null
                        ? Math.max(0L, work.optLong("start_time", 0L) + setting.time
                                - UserData.gameServerTime()) : 0L;
                int cost = remaining > 0 ? (int) (remaining / 180L) + 1 : 0;
                int free = Math.min(ud.optInt("freerm", 100), cost);
                if (cost > 0 && free + ud.optInt("rmoney", 0) >= cost) {
                    ud.put("freerm", ud.optInt("freerm", 100) - free);
                    ud.put("rmoney", ud.optInt("rmoney", 0) - (cost - free));
                    work.put("start_time", work.optLong("start_time", 0L) - remaining);
                    store.save(uid, ud);
                }
                JSONObject resp = makeResponse(MAIN_CMD_WORK_SHORTENING);
                resp.put("work_id", id);
                resp.put("rmoney", ud.optInt("rmoney", 0));
                resp.put("freerm", ud.optInt("freerm", 100));
                return resp;
            }
            case MAIN_CMD_LEVEL_UP_COSTUME: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int cosId = extractIntParam(params, "costume_id", -1);
                JSONObject costume = findCostume(ud, cosId);
                if (costume == null) {
                    JSONObject err = makeResponse(MAIN_CMD_LEVEL_UP_COSTUME, RESPONSE_ERROR_OTHERS);
                    err.put("costume_level", 0);
                    return err;
                }
                int startLevel = costume.optInt("level", 1);
                int exp = costume.optInt("exp", 0);
                int maxExp = UserData.costumeMaxExp(cosId, startLevel);
                if (maxExp < 0 || exp < maxExp) {
                    JSONObject err = makeResponse(MAIN_CMD_LEVEL_UP_COSTUME, RESPONSE_ERROR_OTHERS);
                    err.put("costume_level", 0);
                    return err;
                }
                int levelsGained = 0;
                JSONArray motions = costume.optJSONArray("motions");
                if (motions == null) {
                    motions = new JSONArray();
                    costume.put("motions", motions);
                }
                while (maxExp >= 0 && exp >= maxExp) {
                    levelsGained++;
                    exp -= maxExp;
                    int nextLevel = startLevel + levelsGained;
                    int[] unlockedMotions = RELEASE_MOTIONS.get(nextLevel);
                    if (unlockedMotions != null) {
                        for (int mid : unlockedMotions) {
                            if (!hasInt(motions, mid)) motions.put(mid);
                        }
                    }
                    maxExp = UserData.costumeMaxExp(cosId, nextLevel);
                }
                int finalLevel = startLevel + levelsGained;
                costume.put("level", finalLevel);
                costume.put("exp", exp);
                costume.put("health", UserData.maxCostumeHealth(cosId, finalLevel));
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_LEVEL_UP_COSTUME);
                resp.put("costume_level", levelsGained);
                return resp;
            }
            case MAIN_CMD_PAT_COSTUME: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                long now = UserData.gameServerTime();
                int cosId = extractIntParam(params, "costume_id", -1);
                if (cosId >= 0) {
                    JSONObject c = findCostume(ud, cosId);
                    if (c != null) {
                        c.put("pat_time", now);
                    }
                    store.save(uid, ud);
                }
                return makeResponse(MAIN_CMD_PAT_COSTUME);
            }
            case MAIN_CMD_RENTAL_COSTUME: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int costumeId = -1;
                int rentalId = -1;
                int clientPrice = -1;
                if (params instanceof JSONArray) {
                    JSONArray arr = (JSONArray) params;
                    costumeId = arr.optInt(0, -1);
                    rentalId = arr.optInt(1, -1);
                    clientPrice = arr.optInt(2, -1);
                } else if (params instanceof JSONObject) {
                    JSONObject obj = (JSONObject) params;
                    costumeId = obj.optInt("costume_id", -1);
                    rentalId = obj.optInt("rental_id", -1);
                    clientPrice = obj.optInt("rental_price", -1);
                }
                int[] rentalCfg = RENTAL_SETTINGS.get(rentalId);
                if (rentalCfg == null) {
                    return makeResponse(MAIN_CMD_RENTAL_COSTUME, RESPONSE_ERROR_OTHERS);
                }
                int rentalCostumeId = rentalCfg[0];
                int duration = rentalCfg[1];
                int price = rentalCfg[2];
                if (clientPrice >= 0 && clientPrice != price) {
                    return makeResponse(MAIN_CMD_RENTAL_COSTUME, RESPONSE_ERROR_OTHERS);
                }
                if (costumeId <= 0) costumeId = rentalCostumeId;
                int charaId = RoomCatalog.characterForCostume(costumeId);
                if (charaId <= 0 || ud.optInt("gmoney", 0) < price) {
                    return makeResponse(MAIN_CMD_RENTAL_COSTUME, RESPONSE_ERROR_OTHERS);
                }
                long now = UserData.gameServerTime();
                long timeLimit = now + duration;
                addGm(ud, -price);
                JSONObject ch = ensureCharacter(ud, charaId);
                JSONObject rentals = ch.optJSONObject("rentals");
                if (rentals == null) {
                    rentals = new JSONObject();
                    ch.put("rentals", rentals);
                }
                JSONObject rentalObj = new JSONObject();
                rentalObj.put("id", rentalCostumeId);
                rentalObj.put("time_limit", timeLimit);
                rentals.put(String.valueOf(costumeId), rentalObj);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_RENTAL_COSTUME);
                resp.put("time_limit", timeLimit);
                resp.put("server_time", now);
                return resp;
            }
            case MAIN_CMD_COSTUMEREQUEST_RECIEVE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                int costumeId = obj.optInt("costume_id", -1);
                int questId = obj.optInt("quest_id", obj.optInt("request_id", -1));
                int eventIndex = obj.optInt("event_index", -1);
                if (costumeId <= 0 || questId <= 0) {
                    return makeResponse(MAIN_CMD_COSTUMEREQUEST_RECIEVE, RESPONSE_ERROR_OTHERS);
                }
                JSONArray requests = ud.optJSONArray("costume_requests");
                if (requests == null) {
                    requests = new JSONArray();
                    ud.put("costume_requests", requests);
                }
                long now = UserData.gameServerTime();
                JSONObject existing = null;
                for (int i = 0; i < requests.length(); i++) {
                    JSONObject item = requests.optJSONObject(i);
                    if (item != null && item.optInt("costume_id", -1) == costumeId
                            && item.optInt("id", -1) == questId) {
                        existing = item;
                        break;
                    }
                }
                if (existing == null) {
                    existing = new JSONObject();
                    existing.put("id", questId);
                    existing.put("costume_id", costumeId);
                    existing.put("start_time", now);
                    existing.put("target_id", obj.optInt("target_id", -1));
                    requests.put(existing);
                }
                existing.put("state", 2);
                existing.put("event_index", eventIndex);
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_COSTUMEREQUEST_RECIEVE);
            }
            case MAIN_CMD_COSTUMEREQUEST_TIMEOUT: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                JSONArray cosIds = obj.optJSONArray("costume_ids");
                JSONArray reqIds = obj.optJSONArray("request_ids");
                JSONArray requests = ud.optJSONArray("costume_requests");
                if (requests != null && cosIds != null && reqIds != null) {
                    long now = UserData.gameServerTime();
                    boolean changed = false;
                    int count = Math.min(cosIds.length(), reqIds.length());
                    for (int i = requests.length() - 1; i >= 0; i--) {
                        JSONObject item = requests.optJSONObject(i);
                        if (item == null) continue;
                        int cid = item.optInt("costume_id", -1);
                        int rid = item.optInt("id", -1);
                        long start = item.optLong("start_time", now);
                        for (int j = 0; j < count; j++) {
                            if (cosIds.optInt(j, -1) == cid && reqIds.optInt(j, -1) == rid
                                    && now - start >= 3600L) {
                                requests.remove(i);
                                changed = true;
                                break;
                            }
                        }
                    }
                    if (changed) store.save(uid, ud);
                }
                return makeResponse(MAIN_CMD_COSTUMEREQUEST_TIMEOUT);
            }
            case MAIN_CMD_COSTUMEREQUEST_FIRST: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                int costumeId = obj.optInt("costume_id", -1);
                int questId = obj.optInt("quest_id", obj.optInt("request_id", 1));
                if (costumeId > 0) {
                    JSONArray requests = ud.optJSONArray("costume_requests");
                    if (requests == null) {
                        requests = new JSONArray();
                        ud.put("costume_requests", requests);
                    }
                    boolean exists = false;
                    for (int i = 0; i < requests.length(); i++) {
                        JSONObject item = requests.optJSONObject(i);
                        if (item != null && item.optInt("costume_id", -1) == costumeId
                                && item.optInt("id", -1) == questId) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        JSONObject req = new JSONObject();
                        req.put("id", questId);
                        req.put("costume_id", costumeId);
                        req.put("start_time", UserData.gameServerTime());
                        req.put("target_id", obj.optInt("target_id", -1));
                        req.put("state", 1);
                        req.put("event_index", -1);
                        requests.put(req);
                        store.save(uid, ud);
                    }
                }
                return makeResponse(MAIN_CMD_COSTUMEREQUEST_FIRST);
            }

            case MAIN_CMD_PRODUCT_UPDATE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                long now = UserData.gameServerTime();
                boolean[] changed = {false};
                JSONArray list = productionList(ud, now, changed);
                if (changed[0]) store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_PRODUCT_UPDATE);
                resp.put("production_list", list);
                return resp;
            }
            case MAIN_CMD_PRODUCT_START: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                int furnitureUid = productUid(params);
                JSONObject furniture = findFurniture(ud, furnitureUid);
                int productionId = furniture != null
                        ? productionSettingId(furniture.optInt("furniture_id", -1)) : -1;
                int duration = productTime(productionId);
                if (furniture == null || duration < 0 || furniture.optJSONObject("product") != null) {
                    return makeResponse(MAIN_CMD_PRODUCT_START, RESPONSE_ERROR_OTHERS);
                }
                JSONArray rawCostumes = obj.optJSONArray("costumeIds");
                JSONArray costumeIds = new JSONArray();
                if (rawCostumes != null) {
                    int limit = Math.min(rawCostumes.length(), 20);
                    for (int i = 0; i < limit; i++) {
                        int cid = rawCostumes.optInt(i, -1);
                        if (cid <= 0 || findCostume(ud, cid) == null) {
                            return makeResponse(MAIN_CMD_PRODUCT_START, RESPONSE_ERROR_OTHERS);
                        }
                        costumeIds.put(cid);
                    }
                }
                if (costumeIds.length() == 0) {
                    return makeResponse(MAIN_CMD_PRODUCT_START, RESPONSE_ERROR_OTHERS);
                }
                // Check that none of the assigned costumes are busy in another active production
                JSONArray allFurnitures = ud.optJSONArray("furnitures");
                if (allFurnitures != null) {
                    for (int i = 0; i < allFurnitures.length(); i++) {
                        JSONObject other = allFurnitures.optJSONObject(i);
                        JSONObject otherProd = other != null ? other.optJSONObject("product") : null;
                        if (otherProd == null || otherProd.optInt("type", -1) != 1) continue;
                        JSONArray busy = UserData.parseIntArray(otherProd.opt("costume_id_list"));
                        for (int j = 0; j < costumeIds.length(); j++) {
                            if (hasInt(busy, costumeIds.optInt(j))) {
                                return makeResponse(MAIN_CMD_PRODUCT_START, RESPONSE_ERROR_OTHERS);
                            }
                        }
                    }
                }
                long now = UserData.gameServerTime();
                JSONArray rewardStates = productionRewardStates();
                JSONObject product = new JSONObject();
                product.put("uid", furnitureUid);
                product.put("type", 1);
                product.put("id", productionId);
                product.put("costume_id_list", costumeIds);
                product.put("room_index", obj.optInt("roomIndex", -1));
                product.put("state", 2);
                product.put("start_time", now);
                product.put("product_time", duration);
                product.put("has_motion_reward", false);
                product.put("tapped_num", 0);
                product.put("pool_tap_num", 0);
                product.put("next_rewardstate_time", now + 5L);
                product.put("reward_states", rewardStates);
                furniture.put("product", product);

                int furnitureId = furniture.optInt("furniture_id", -1);
                if (furnitureId == 907 || furnitureId == 10007 || furnitureId == 3607
                        || furnitureId == 10107 || furnitureId == 6606 || furnitureId == 10806
                        || furnitureId == 7006 || furnitureId == 11206 || furnitureId == 7106) {
                    JSONObject mission = panelMission(ud, 101, 10);
                    if (mission != null && !mission.optBoolean("cleared")) {
                        mission.put("progress", Math.max(1, mission.optInt("progress", 0)));
                        mission.put("cleared", true);
                        updatePanel101Completion(ud, mission);
                    }
                }
                store.save(uid, ud);
                JSONObject resp = makeResponse(cmd);
                resp.put("start_time", now);
                resp.put("product_time", duration);
                resp.put("reward_states", rewardStates.toString());
                return resp;
            }
            case MAIN_CMD_PRODUCT_COMPLETE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                int productUid = productUid(params);
                JSONObject furniture = findFurniture(ud, productUid);
                JSONObject product = furniture != null ? furniture.optJSONObject("product") : null;
                long now = UserData.gameServerTime();
                if (product == null || product.optInt("type", -1) != 1
                        || (product.optInt("state", -1) != 3
                                && now < product.optLong("start_time", 0L)
                                        + product.optLong("product_time", 300L))) {
                    return makeResponse(MAIN_CMD_PRODUCT_COMPLETE, RESPONSE_ERROR_OTHERS);
                }
                int rewardGm = 50;
                int rewardExp = 10;
                furniture.put("exp", furniture.optInt("exp", 0) + rewardExp);
                addGm(ud, rewardGm);
                furniture.remove("product");
                store.save(uid, ud);
                JSONArray rewardArr = new JSONArray();
                rewardArr.put(new JSONArray().put(3).put(0).put(rewardGm).put(0).toString());
                rewardArr.put(new JSONArray().put(12).put(0).put(rewardExp).put(productUid).toString());
                JSONObject resp = makeResponse(MAIN_CMD_PRODUCT_COMPLETE);
                resp.put("reward", rewardArr);
                return resp;
            }
            case MAIN_CMD_PRODUCT_SHORTEN: {
                JSONObject ud = store.load(uid);
                if (ud == null) {
                    return makeResponse(MAIN_CMD_PRODUCT_SHORTEN, RESPONSE_ERROR_OTHERS);
                }
                UserData.migrateLegacyState(ud);
                int producerUid = productUid(params);
                JSONObject furniture = findFurniture(ud, producerUid);
                JSONObject product = furniture != null ? furniture.optJSONObject("product") : null;
                Object rawStart = product != null ? product.opt("start_time") : null;
                Object rawDuration = product != null ? product.opt("product_time") : null;
                boolean validProduct = product != null
                        && product.optInt("type", -1) == 1
                        && product.optInt("state", -1) == 2
                        && rawStart instanceof Number
                        && rawDuration instanceof Number;
                double startTime = validProduct ? ((Number) rawStart).doubleValue() : Double.NaN;
                double productTime = validProduct ? ((Number) rawDuration).doubleValue() : Double.NaN;
                validProduct = validProduct && Double.isFinite(startTime) && startTime >= 0
                        && Double.isFinite(productTime) && productTime > 0;
                if (!validProduct) {
                    return makeResponse(MAIN_CMD_PRODUCT_SHORTEN, RESPONSE_ERROR_OTHERS);
                }

                long now = UserData.gameServerTime();
                double remaining = startTime + productTime - now;
                JSONObject gameRule = GameSettings.getGameRule();
                int secondsPerRm = gameRule.optInt("shorten_product_per_sec", 180);
                if (!(remaining > 0) || secondsPerRm <= 0) {
                    return makeResponse(MAIN_CMD_PRODUCT_SHORTEN, RESPONSE_ERROR_OTHERS);
                }
                int cost = productShortenCost(remaining, secondsPerRm);
                Object rawFree = ud.opt("freerm");
                Object rawPaid = ud.opt("rmoney");
                if (!(rawFree instanceof Number) || !(rawPaid instanceof Number)) {
                    return makeResponse(MAIN_CMD_PRODUCT_SHORTEN, RESPONSE_ERROR_OTHERS);
                }
                double freeValue = ((Number) rawFree).doubleValue();
                double paidValue = ((Number) rawPaid).doubleValue();
                if (cost < 0
                        || !Double.isFinite(freeValue) || freeValue < 0
                        || freeValue > Integer.MAX_VALUE || freeValue != Math.floor(freeValue)
                        || !Double.isFinite(paidValue) || paidValue < 0
                        || paidValue > Integer.MAX_VALUE || paidValue != Math.floor(paidValue)) {
                    return makeResponse(MAIN_CMD_PRODUCT_SHORTEN, RESPONSE_ERROR_OTHERS);
                }
                int freeRm = (int) freeValue;
                int paidRm = (int) paidValue;
                if ((long) freeRm + paidRm < cost) {
                    return makeResponse(MAIN_CMD_PRODUCT_SHORTEN, RESPONSE_ERROR_OTHERS);
                }

                int fromFree = Math.min(freeRm, cost);
                ud.put("freerm", freeRm - fromFree);
                ud.put("rmoney", paidRm - (cost - fromFree));
                // Charge for all remaining time, matching the JS server's shorten contract.
                product.put("start_time", startTime - remaining);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_PRODUCT_SHORTEN);
                resp.put("uid", producerUid);
                resp.put("rmoney", ud.optInt("rmoney", 0));
                resp.put("freerm", ud.optInt("freerm", 0));
                return resp;
            }
            case MAIN_CMD_PRODUCT_LEVELUP_START: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                int furnitureUid = productUid(params);
                JSONObject furniture = findFurniture(ud, furnitureUid);
                int furnitureId = furniture != null ? furniture.optInt("furniture_id", -1) : -1;
                int level = furniture != null ? furniture.optInt("level", 1) : -1;
                int exp = furniture != null ? furniture.optInt("exp", 0) : -1;
                int costExp = FurnitureLevelCatalog.exp(level);
                int costGm = FurnitureLevelCatalog.gm(level);
                int duration = FurnitureLevelCatalog.time(level);
                if (furniture == null || furniture.optJSONObject("product") != null
                        || !ShopCatalog.isKnownFurniture(furnitureId)
                        || duration < 0 || exp < costExp || ud.optInt("gmoney", 0) < costGm) {
                    return makeResponse(MAIN_CMD_PRODUCT_LEVELUP_START, RESPONSE_ERROR_OTHERS);
                }
                long now = UserData.gameServerTime();
                JSONObject product = new JSONObject();
                product.put("uid", furnitureUid);
                product.put("type", 2);
                product.put("id", 1);
                product.put("level_expected", level);
                product.put("state", 2);
                product.put("start_time", now);
                product.put("product_time", duration);
                product.put("costume_id_list", new JSONArray());
                product.put("room_index", -1);
                product.put("has_motion_reward", false);
                product.put("reward_states", new JSONArray());
                product.put("tapped_num", 0);
                furniture.put("product", product);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_PRODUCT_LEVELUP_START);
                resp.put("start_time", now);
                resp.put("product_time", duration);
                resp.put("reward_states", "[]");
                return resp;
            }
            case MAIN_CMD_PRODUCT_LEVELUP_COMPLETE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                int furnitureUid = productUid(params);
                JSONObject furniture = findFurniture(ud, furnitureUid);
                JSONObject entry = furniture != null ? furniture.optJSONObject("product") : null;
                if (entry == null || entry.optInt("type", -1) != 2 || entry.optInt("state", -1) != 2
                        || entry.optInt("id", -1) != 1
                        || !ShopCatalog.isKnownFurniture(furniture.optInt("furniture_id", -1))
                        || entry.optLong("start_time", -1L) < 0L
                        || entry.optInt("product_time", -1) <= 0
                        || UserData.gameServerTime() - entry.optLong("start_time")
                                < entry.optInt("product_time")) {
                    return makeResponse(MAIN_CMD_PRODUCT_LEVELUP_COMPLETE, RESPONSE_ERROR_OTHERS);
                }
                int level = entry.has("level_expected")
                        ? entry.optInt("level_expected", -1) : entry.optInt("level", -1);
                int expCost = FurnitureLevelCatalog.exp(level);
                int gmCost = FurnitureLevelCatalog.gm(level);
                if (level < 1 || level >= FurnitureLevelCatalog.maxLevel()
                        || furniture.optInt("level", -1) != level
                        || expCost < 0 || gmCost < 0
                        || furniture.optInt("exp", 0) < expCost
                        || ud.optInt("gmoney", -1) < gmCost) {
                    return makeResponse(MAIN_CMD_PRODUCT_LEVELUP_COMPLETE, RESPONSE_ERROR_OTHERS);
                }
                furniture.put("exp", furniture.optInt("exp") - expCost);
                furniture.put("level", level + 1);
                addGm(ud, -gmCost);
                furniture.remove("product");
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_PRODUCT_LEVELUP_COMPLETE);
            }
            case MAIN_CMD_PRODUCT_DELIVER_COMPLETE:
                return makeResponse(cmd);
            case MAIN_CMD_PRODUCT_FINISH: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                JSONArray uids = obj.optJSONArray("uids");
                JSONArray taps = obj.optJSONArray("pool_taps");
                long now = UserData.gameServerTime();
                boolean changed = false;
                if (uids != null) {
                    int limit = Math.min(uids.length(), 50);
                    for (int i = 0; i < limit; i++) {
                        JSONObject f = findFurniture(ud, uids.optInt(i, -1));
                        JSONObject entry = f != null ? f.optJSONObject("product") : null;
                        if (entry == null || entry.optInt("type", 1) != 1 || entry.optInt("state", 2) != 2) {
                            continue;
                        }
                        long finishTime = entry.optLong("start_time", 0L)
                                + entry.optLong("product_time", 300L);
                        if (now < finishTime) continue;
                        entry.put("state", 3);
                        if (taps != null && i < taps.length()) {
                            entry.put("pool_tap_num", Math.max(0, taps.optInt(i, 0)));
                        }
                        changed = true;
                    }
                }
                if (changed) store.save(uid, ud);
                return makeResponse(MAIN_CMD_PRODUCT_FINISH);
            }
            case MAIN_CMD_PRODUCT_CANCEL: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                int targetUid = productUid(params);
                JSONObject f = findFurniture(ud, targetUid);
                if (f != null && f.optJSONObject("product") != null) {
                    f.remove("product");
                    store.save(uid, ud);
                }
                JSONObject resp = makeResponse(MAIN_CMD_PRODUCT_CANCEL);
                resp.put("uid", targetUid);
                return resp;
            }
            case MAIN_CMD_PRODUCT_RECIEVE_TIMEOUT: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                int targetUid = productUid(params);
                JSONObject f = findFurniture(ud, targetUid);
                JSONObject entry = f != null ? f.optJSONObject("product") : null;
                if (entry != null && entry.optInt("type", 1) == 1
                        && entry.optInt("state", -1) == 3
                        && UserData.gameServerTime() >= entry.optLong("start_time", 0L)
                                + entry.optLong("product_time", 300L)
                                + entry.optLong("receive_timeout", 36000L)) {
                    f.remove("product");
                    store.save(uid, ud);
                }
                JSONObject resp = makeResponse(cmd);
                resp.put("uid", targetUid);
                return resp;
            }
            case MAIN_CMD_PRODUCT_TAP: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                int targetUid = productUid(params);
                JSONObject f = findFurniture(ud, targetUid);
                JSONObject product = f != null ? f.optJSONObject("product") : null;
                int addGmAmount = 0;
                if (product != null && product.optInt("type", -1) == 1
                        && product.optInt("state", -1) == 2) {
                    int prodId = product.optInt("id", -1);
                    int maxTaps = maxTapsForSetting(prodId);
                    JSONArray rewardStates = UserData.parseIntArray(product.opt("reward_states"));
                    long now = UserData.gameServerTime();
                    if (maxTaps > 0
                            && rewardStates.length() > 0 && rewardStates.optInt(0, -1) == 1
                            && product.optInt("tapped_num", 0) < maxTaps
                            && now <= product.optLong("start_time", 0L) + 290L) {
                        product.put("tapped_num", product.optInt("tapped_num", 0) + 1);
                        product.put("pool_tap_num", product.optInt("pool_tap_num", 0) + 1);
                        addGmAmount = 20;
                        addGm(ud, addGmAmount);
                        store.save(uid, ud);
                    }
                }
                JSONObject resp = makeResponse(MAIN_CMD_PRODUCT_TAP);
                resp.put("add_gm", addGmAmount);
                resp.put("bonus_hapiness", 0);
                resp.put("bonus_recover_time", -1);
                return resp;
            }
            case MAIN_CMD_PRODUCT_REWARDSTATE_CHANGE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                UserData.migrateLegacyState(ud);
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                JSONArray uids = obj.optJSONArray("uids");
                JSONArray states = obj.optJSONArray("new_reward_states");
                JSONArray finished = new JSONArray();
                boolean changed = false;
                if (uids != null && states != null) {
                    long now = UserData.gameServerTime();
                    int limit = Math.min(Math.min(uids.length(), states.length()), 50);
                    for (int i = 0; i < limit; i++) {
                        int targetUid = uids.optInt(i, -1);
                        JSONObject f = findFurniture(ud, targetUid);
                        JSONObject product = f != null ? f.optJSONObject("product") : null;
                        if (product == null || product.optInt("type", -1) != 1) continue;
                        JSONArray rewardStates = UserData.parseIntArray(product.opt("reward_states"));
                        if (rewardStates.length() < 2) continue;
                        int current = rewardStates.optInt(0, -1);
                        int next = rewardStates.optInt(1, -1);
                        int newState = states.optInt(i, -1);
                        long startTime = product.optLong("start_time", 0L);
                        long productTime = product.optLong("product_time", 300L);
                        int maxTaps = maxTapsForSetting(product.optInt("id", -1));
                        boolean canAdvance = (current == 0 && now >= startTime + 5L)
                                || (current == 1 && (product.optInt("tapped_num", 0) >= maxTaps
                                        || now >= startTime + 290L))
                                || (current == 2 && now >= startTime + productTime);
                        if (!canAdvance || newState != next) continue;
                        JSONArray shifted = new JSONArray();
                        for (int j = 1; j < rewardStates.length(); j++) {
                            shifted.put(rewardStates.optInt(j));
                        }
                        product.put("reward_states", shifted);
                        product.put("next_rewardstate_time", next < 3 ? now + 5L : -1L);
                        if (newState == 3) {
                            product.put("state", 3);
                            finished.put(product.optInt("uid", targetUid));
                        }
                        changed = true;
                    }
                }
                if (changed) store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_PRODUCT_REWARDSTATE_CHANGE);
                resp.put("finished_uids", finished.length() > 0 ? finished.toString() : JSONObject.NULL);
                return resp;
            }
            case MAIN_CMD_LAYOUT_EDIT:
            case MAIN_CMD_LAYOUT_REMOVE: {
                boolean success = handleFurnitureLayout(store, params, uid, debug,
                        cmd == MAIN_CMD_LAYOUT_REMOVE);
                return makeResponse(cmd, success ? RESPONSE_SUCCEED : RESPONSE_ERROR_OTHERS);
            }

            case MAIN_CMD_LAYOUT_BUY:
            case MAIN_CMD_LAYOUT_BUY_NO_DELIVER: {
                if (!(params instanceof JSONArray)) {
                    return makeResponse(cmd, RESPONSE_ERROR_OTHERS);
                }
                JSONArray args = (JSONArray) params;
                if (args.length() != 6) return makeResponse(cmd, RESPONSE_ERROR_OTHERS);
                Integer shopIdValue = layoutInteger(args.opt(0), false);
                Integer roomIndexValue = layoutInteger(args.opt(1), false);
                Double x = layoutCoordinate(args.opt(2));
                Double y = layoutCoordinate(args.opt(3));
                Double z = layoutCoordinate(args.opt(4));
                Integer angle = layoutInteger(args.opt(5), true);
                if (shopIdValue == null || roomIndexValue == null || x == null || y == null
                        || z == null || angle == null) {
                    return makeResponse(cmd, RESPONSE_ERROR_OTHERS);
                }

                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int shopId = shopIdValue.intValue();
                int roomIndex = roomIndexValue.intValue();
                ShopCatalog.Setting setting = ShopCatalog.shop(shopId);
                JSONObject invalid = makeResponse(cmd, RESPONSE_ERROR_OTHERS);
                if (setting == null || setting.type != 1
                        || (setting.priceType != 0 && setting.priceType != 1)
                        || setting.price < 0) return invalid;

                JSONArray slots = ud.optJSONArray("room_slots");
                JSONObject slot = slots != null && roomIndex < slots.length()
                        ? slots.optJSONObject(roomIndex) : null;
                int roomUid = slot != null ? slot.optInt("room_uid", -1) : -1;
                JSONArray roomEdits = ud.optJSONArray("room_edits");
                JSONObject room = null;
                int roomEditIndex = -1;
                if (roomUid >= 0 && roomEdits != null) {
                    for (int i = 0; i < roomEdits.length(); i++) {
                        JSONObject candidate = roomEdits.optJSONObject(i);
                        if (candidate != null && candidate.optInt("uid", -1) == roomUid) {
                            room = candidate;
                            roomEditIndex = i;
                            break;
                        }
                    }
                }
                if (room == null || (setting.roomId > 0 && setting.roomId != roomUid)) return invalid;

                JSONArray furns = ud.optJSONArray("furnitures");
                int furnitureCount = furns == null ? 0 : furns.length();
                if (furnitureCount >= 1000) return invalid;
                JSONObject records = ud.optJSONObject("purchase_records");
                int purchased = records == null ? 0 : records.optInt(String.valueOf(shopId), 0);
                if (setting.limit >= 0 && purchased >= setting.limit) return invalid;

                boolean firstRoom = roomEditIndex == 0;
                int roomGm = room.has("gmoney") ? room.optInt("gmoney", 0)
                        : (firstRoom ? ud.optInt("gmoney", 0) : 0);
                int freeRm = ud.optInt("freerm", 0);
                int rmoney = ud.optInt("rmoney", 0);
                if (roomGm < 0) roomGm = 0;
                if (freeRm < 0) freeRm = 0;
                if (rmoney < 0) rmoney = 0;
                int spendGm = Math.min(roomGm, setting.price);
                int left = setting.price - spendGm;
                int spendFreeRm = Math.min(freeRm, left);
                left -= spendFreeRm;
                int spendRm = Math.min(rmoney, left);
                left -= spendRm;
                if (left != 0) return invalid;

                // All validation is complete; only now mutate currencies and inventory.
                if (spendGm > 0) {
                    int newRoomGm = roomGm - spendGm;
                    room.put("gmoney", newRoomGm);
                    if (firstRoom) ud.put("gmoney", newRoomGm);
                }
                if (spendFreeRm > 0) ud.put("freerm", freeRm - spendFreeRm);
                if (spendRm > 0) ud.put("rmoney", rmoney - spendRm);
                if (furns == null) {
                    furns = new JSONArray();
                    ud.put("furnitures", furns);
                }
                int buyUid = allocUid(ud);
                JSONObject f = new JSONObject();
                f.put("furniture_id", setting.itemId);
                f.put("uid", buyUid);
                f.put("exp", 0);
                f.put("level", 1);
                f.put("current_view_index", 0);
                f.put("product_type", 0);
                f.put("room_id", roomUid);
                furns.put(f);
                JSONArray layouts = room.optJSONArray("layouts");
                if (layouts == null) {
                    layouts = new JSONArray();
                    room.put("layouts", layouts);
                }
                JSONArray layout = new JSONArray();
                layout.put(buyUid);
                layout.put(x);
                layout.put(y);
                layout.put(z);
                layout.put(angle);
                layouts.put(layout);
                if (setting.limit > 0) {
                    if (records == null) {
                        records = new JSONObject();
                        ud.put("purchase_records", records);
                    }
                    records.put(String.valueOf(shopId), purchased + 1);
                }
                store.save(uid, ud);

                JSONObject resp = makeResponse(cmd);
                resp.put("buy_uid", buyUid);
                if (cmd == MAIN_CMD_LAYOUT_BUY) {
                    resp.put("deliver_start_time", UserData.gameServerTime());
                    resp.put("product_time", 180);
                }
                return resp;
            }
            case MAIN_CMD_USE_ONCE_ITEM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                int itemId = obj.optInt("item_id", -1);
                int targetType = obj.optInt("target_type", -1);
                int targetId = obj.optInt("target_id", -1);
                JSONObject items = ud.optJSONObject("items");
                int owned = items != null ? items.optInt(String.valueOf(itemId), 0) : 0;
                if (items == null || owned <= 0) {
                    return makeResponse(MAIN_CMD_USE_ONCE_ITEM, RESPONSE_ERROR_OTHERS);
                }
                boolean applied = false;
                if (itemId == 1) {
                    if (targetType == 4) {
                        JSONObject costume = findCostume(ud, targetId);
                        JSONObject work = workData(costume);
                        if (work != null) {
                            work.put("start_time", work.optLong("start_time", 0L) - 1800L);
                            applied = true;
                        }
                    } else if (targetType == 5) {
                        UserData.migrateLegacyState(ud);
                        JSONObject f = findFurniture(ud, targetId);
                        JSONObject product = f != null ? f.optJSONObject("product") : null;
                        if (product != null) {
                            product.put("start_time", product.optLong("start_time", 0L) - 1800L);
                            applied = true;
                        }
                    }
                } else if (itemId == 10 && targetType == 11) {
                    JSONObject costume = findCostume(ud, targetId);
                    if (costume != null) {
                        costume.put("exp", costume.optInt("exp", 0) + 100);
                        applied = true;
                    }
                } else if (itemId == 11 && targetType == 12) {
                    JSONObject f = findFurniture(ud, targetId);
                    if (f != null) {
                        f.put("exp", f.optInt("exp", 0) + 100);
                        applied = true;
                    }
                } else if (itemId == 12 && targetType == 13) {
                    JSONObject re = findRoomEdit(ud, targetId);
                    if (re != null) {
                        re.put("exp", re.optInt("exp", 0) + 100);
                        applied = true;
                    }
                } else if (itemId == 20 && targetType == 10) {
                    JSONObject costume = findCostume(ud, targetId);
                    if (costume != null) {
                        int maxHp = maxCostumeHealth(costume);
                        costume.put("health", Math.min(maxHp, costume.optInt("health", 0) + 10));
                        applied = true;
                    }
                }
                if (!applied) {
                    return makeResponse(MAIN_CMD_USE_ONCE_ITEM, RESPONSE_ERROR_OTHERS);
                }
                if (owned == 1) {
                    items.remove(String.valueOf(itemId));
                } else {
                    items.put(String.valueOf(itemId), owned - 1);
                }
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_USE_ONCE_ITEM);
            }
            case MAIN_CMD_USE_BOOST_ITEM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int itemId = extractIntParam(params, "item_id", -1);
                boolean validBoost = itemId == 30 || itemId == 31 || itemId == 32
                        || itemId == 40 || itemId == 41 || itemId == 42;
                JSONObject items = ud.optJSONObject("items");
                int owned = items != null ? items.optInt(String.valueOf(itemId), 0) : 0;
                if (!validBoost || items == null || owned <= 0) {
                    return makeResponse(MAIN_CMD_USE_BOOST_ITEM, RESPONSE_ERROR_OTHERS);
                }
                if (owned == 1) {
                    items.remove(String.valueOf(itemId));
                } else {
                    items.put(String.valueOf(itemId), owned - 1);
                }
                JSONObject boosts = ud.optJSONObject("boost_items");
                if (boosts == null) {
                    boosts = new JSONObject();
                    ud.put("boost_items", boosts);
                }
                boosts.put(String.valueOf(itemId), UserData.gameServerTime());
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_USE_BOOST_ITEM);
            }

            case MAIN_CMD_COMUNICATION_TAP: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                addGm(ud, 20);
                JSONObject taps = panelMission(ud, 101, 20);
                if (taps != null && !taps.optBoolean("cleared")) {
                    taps.put("progress", Math.min(100, taps.optInt("progress", 0) + 1));
                    updatePanel101Completion(ud, taps);
                }
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_COMUNICATION_TAP);
                resp.put("add_gm", 20);
                resp.put("bonus_hapiness", 0);
                resp.put("bonus_recover_time", -1);
                return resp;
            }
            case MAIN_CMD_ADD_POOL_HAPINESS: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                JSONArray furnitureUids = obj.optJSONArray("furniture_uids");
                JSONArray taps = obj.optJSONArray("tap_nums");
                long totalTaps = 0;
                if (furnitureUids != null && taps != null) {
                    int count = Math.min(50, Math.min(furnitureUids.length(), taps.length()));
                    for (int i = 0; i < count; i++) {
                        Object rawTaps = taps.opt(i);
                        if (furnitureUids.optInt(i, 0) == -1 && rawTaps instanceof Number) {
                            double value = ((Number) rawTaps).doubleValue();
                            if (Double.isFinite(value) && value > 0 && value == Math.floor(value)
                                    && value <= Integer.MAX_VALUE) {
                                totalTaps += (long) value;
                            }
                        }
                    }
                }
                long gmPerTap = Math.max(1, roomTapHappiness(ud) / 10);
                long payout = totalTaps * gmPerTap;
                int balance = ud.optInt("gmoney", 5000);
                JSONArray roomEdits = ud.optJSONArray("room_edits");
                JSONObject room = roomEdits != null && roomEdits.length() > 0
                        ? roomEdits.optJSONObject(0) : null;
                int roomBalance = room != null ? room.optInt("gmoney", balance) : balance;
                if (payout > Integer.MAX_VALUE || (long) balance + payout > Integer.MAX_VALUE
                        || (long) roomBalance + payout > Integer.MAX_VALUE) {
                    return makeResponse(MAIN_CMD_ADD_POOL_HAPINESS, RESPONSE_ERROR_OTHERS);
                }
                if (payout > 0) {
                    addGm(ud, (int) payout);
                    store.save(uid, ud);
                }
                // Online JS returns only the standard response; the pool client ignores add_gm.
                return makeResponse(MAIN_CMD_ADD_POOL_HAPINESS);
            }
            case MAIN_CMD_PANELMISSION_SELECT: {
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int panelId = obj.optInt("panel_mission_id", -1);
                JSONArray panels = ud.optJSONArray("panel_missions");
                boolean unlocked = false;
                if (panels != null) for (int i = 0; i < panels.length(); i++) {
                    JSONObject panel = panels.optJSONObject(i);
                    if (panel != null && panel.optInt("id", -1) == panelId
                            && !panel.optBoolean("received_reward")) unlocked = true;
                }
                JSONArray edits = ud.optJSONArray("room_edits");
                if (unlocked && edits != null) {
                    for (int i = 0; i < edits.length(); i++) {
                        JSONObject edit = edits.optJSONObject(i);
                        if (edit != null) edit.put("panel_mission_id", panelId);
                    }
                    store.save(uid, ud);
                }
                return makeResponse(cmd);
            }
            case MAIN_CMD_PANELMISSION_SEND_PROGRESS:
            case MAIN_CMD_PANELMISSION_SETPIECE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                int panelId = obj.optInt("panel_mission_id", -1);
                JSONArray panels = ud.optJSONArray("panel_missions");
                boolean changed = false;
                if (panels != null) {
                    for (int i = 0; i < panels.length(); i++) {
                        JSONObject panel = panels.optJSONObject(i);
                        if (panel == null || (panelId >= 0 && panel.optInt("id", -1) != panelId)) continue;
                        int currentPanelId = panel.optInt("id", -1);
                        JSONArray missions = panel.optJSONArray("missions");
                        JSONArray ids = obj.optJSONArray("mission_ids");
                        if (missions == null || ids == null) continue;
                        JSONArray progresses = obj.optJSONArray("progresses");
                        int count = Math.min(ids.length(), 50);
                        for (int j = 0; j < count; j++) {
                            int missionId = ids.optInt(j, -1);
                            for (int k = 0; k < missions.length(); k++) {
                                JSONObject mission = missions.optJSONObject(k);
                                if (mission == null || mission.optInt("id", -1) != missionId) continue;
                                if (cmd == MAIN_CMD_PANELMISSION_SETPIECE) {
                                    Integer nextMissionId = MISSION_NEXT.get(missionId);
                                    if (nextMissionId != null && mission.optBoolean("cleared")) {
                                        JSONArray prevList = panel.optJSONArray("prev_mid_list");
                                        if (prevList == null) {
                                            prevList = new JSONArray();
                                            panel.put("prev_mid_list", prevList);
                                        }
                                        if (!hasInt(prevList, missionId)) {
                                            prevList.put(missionId);
                                        }
                                        mission.put("id", nextMissionId.intValue());
                                        mission.put("progress", 0);
                                        mission.put("cleared", false);
                                        mission.put("set_piece", false);
                                        panel.put("all_cleared", false);
                                        changed = true;
                                    } else if (mission.optBoolean("cleared")
                                            && !mission.optBoolean("set_piece")) {
                                        mission.put("set_piece", true);
                                        changed = true;
                                    }
                                } else if (!mission.optBoolean("cleared")) {
                                    if (currentPanelId == 101) {
                                        int furnitureId = missionId == 30 ? 8407
                                                : missionId == 40 ? 8402 : -1;
                                        if (furnitureId > 0 && hasFurniturePlaced(ud, furnitureId)) {
                                            mission.put("progress", 1);
                                            mission.put("cleared", true);
                                            updatePanel101Completion(ud, mission);
                                            changed = true;
                                        }
                                    } else if (progresses != null && j < progresses.length()) {
                                        int required = missionThreshold(missionId);
                                        int sent = Math.max(0, progresses.optInt(j, 0));
                                        int clamped = Math.min(required,
                                                Math.max(mission.optInt("progress", 0), sent));
                                        if (clamped != mission.optInt("progress", 0)
                                                || clamped >= required) {
                                            mission.put("progress", clamped);
                                            if (clamped >= required) {
                                                mission.put("cleared", true);
                                            }
                                            recomputePanelAllCleared(panel);
                                            changed = true;
                                        }
                                    }
                                }
                                break;
                            }
                        }
                    }
                }
                if (changed) store.save(uid, ud);
                return makeResponse(cmd);
            }

            case MAIN_CMD_PANELMISSION_SHOWEDEVENT: {
                JSONObject resp = makeResponse(MAIN_CMD_PANELMISSION_SHOWEDEVENT);
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int panelId = obj.optInt("panel_mission_id", -1);
                JSONArray panels = ud.optJSONArray("panel_missions");
                long clearDate = -1;
                if (panels != null) for (int i = 0; i < panels.length(); i++) {
                    JSONObject panel = panels.optJSONObject(i);
                    if (panel == null || panel.optInt("id", -1) != panelId) continue;
                    if (panel.optBoolean("all_cleared")) {
                        clearDate = panel.optLong("clear_date", -1);
                        if (clearDate < 0) {
                            clearDate = UserData.gameServerTime();
                            panel.put("clear_date", clearDate);
                            store.save(uid, ud);
                        }
                    }
                }
                resp.put("clear_date", clearDate);
                return resp;
            }
            case MAIN_CMD_PANELMISSION_RECEIVE_REWARD: {
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int panelId = obj.optInt("panel_mission_id", -1);
                JSONObject panel = findPanel(ud, panelId);
                if (panel == null || !panel.optBoolean("all_cleared")) {
                    return makeResponse(MAIN_CMD_PANELMISSION_RECEIVE_REWARD, RESPONSE_ERROR_OTHERS);
                }
                Integer unlockedObj = NEXT_PANEL.get(panelId);
                int unlockedId = unlockedObj != null ? unlockedObj.intValue() : -1;
                int setPanelId = unlockedId > 0 ? unlockedId : panelId;
                JSONArray newIds = new JSONArray();
                if (!panel.optBoolean("received_reward")) {
                    panel.put("received_reward", true);
                    if (panel.optLong("clear_date", -1) < 0) {
                        panel.put("clear_date", UserData.gameServerTime());
                    }
                    if (unlockedId > 0) {
                        if (ensurePanelMission(ud, unlockedId)) {
                            newIds.put(unlockedId);
                        }
                        JSONArray edits = ud.optJSONArray("room_edits");
                        if (edits != null) {
                            for (int i = 0; i < edits.length(); i++) {
                                JSONObject edit = edits.optJSONObject(i);
                                if (edit == null) continue;
                                int curPm = edit.optInt("panel_mission_id", -1);
                                if (curPm == panelId || (panelId == 101 && curPm < 0)) {
                                    edit.put("panel_mission_id", unlockedId);
                                }
                            }
                        }
                    }
                    store.save(uid, ud);
                }
                JSONObject resp = makeResponse(MAIN_CMD_PANELMISSION_RECEIVE_REWARD);
                resp.put("reward", "[]");
                resp.put("new_panel_mission_ids", newIds.toString());
                resp.put("set_panel_mission_id", setPanelId);
                return resp;
            }
            case MAIN_CMD_SELECT_REPLYKEY: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                if (params instanceof JSONObject) {
                    JSONObject obj = (JSONObject) params;
                    JSONObject replies = ud.optJSONObject("reply_records");
                    if (replies == null) {
                        replies = new JSONObject();
                        ud.put("reply_records", replies);
                    }
                    JSONArray keys = obj.optJSONArray("keys");
                    JSONArray vals = obj.optJSONArray("values");
                    if (keys != null && vals != null) {
                        int n = Math.min(keys.length(), vals.length());
                        for (int i = 0; i < n; i++) {
                            replies.put(String.valueOf(keys.get(i)), String.valueOf(vals.get(i)));
                        }
                        store.save(uid, ud);
                    } else if (obj.has("key")) {
                        replies.put(obj.optString("key", ""), obj.optString("val", ""));
                        store.save(uid, ud);
                    }
                }
                return makeResponse(MAIN_CMD_SELECT_REPLYKEY);
            }
            case MAIN_CMD_RECIEVE_AD_VIDEO_REWARD: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                long now = UserData.gameServerTime();
                ud.put("last_ad_video_watch_time", now);
                ud.put("ad_video_watch_count", ud.optInt("ad_video_watch_count", 0) + 1);
                addGm(ud, 100);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_RECIEVE_AD_VIDEO_REWARD);
                resp.put("last_time", now);
                return resp;
            }
            case MAIN_CMD_ADD_ROOM_CHARA: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int roomIndex = -1;
                boolean autoAdd = false;
                JSONArray adds = new JSONArray();
                if (params instanceof JSONArray) {
                    JSONArray wire = (JSONArray) params;
                    if (wire.length() >= 2) {
                        adds.put(wire.optInt(0, -1));
                        roomIndex = wire.optInt(1, -1);
                    }
                } else if (params instanceof JSONObject) {
                    autoAdd = true;
                    JSONObject wire = (JSONObject) params;
                    roomIndex = wire.optInt("room_index", -1);
                    JSONArray characterIds = wire.optJSONArray("chara_ids");
                    if (characterIds != null) {
                        for (int i = 0; i < characterIds.length(); i++) {
                            int costumeId = RoomCatalog.defaultCostume(characterIds.optInt(i, -1));
                            if (costumeId < 0) return makeResponse(MAIN_CMD_ADD_ROOM_CHARA, -1);
                            adds.put(costumeId);
                        }
                    }
                }
                JSONObject slot = roomSlot(ud, roomIndex);
                JSONArray current = slot == null ? null : residents(slot);
                int roomId = slot == null ? -1 : roomId(ud, slot);
                if (current == null || adds.length() == 0
                        || !validResidentAdds(ud, roomId, current, adds, new JSONArray(), autoAdd)) {
                    return makeResponse(MAIN_CMD_ADD_ROOM_CHARA, -1);
                }
                long now = UserData.gameServerTime();
                int recoveredTotal = 0;
                for (int i = 0; i < adds.length(); i++) {
                    int id = adds.getInt(i);
                    if (autoAdd) ensureCostume(ud, id);
                    JSONObject cos = findCostume(ud, id);
                    int rec = calcRecoverHealth(cos, now);
                    if (rec > 0) {
                        cos.put("health", Math.min(maxCostumeHealth(cos), cos.optInt("health", 0) + rec));
                    }
                    recoveredTotal += rec;
                    cos.put("closet_time", -1);
                    current.put(id);
                }
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_ADD_ROOM_CHARA);
                resp.put("recover_health", recoveredTotal);
                return resp;
            }
            case MAIN_CMD_REMOVE_ROOM_CHARA: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray wire = params instanceof JSONArray ? (JSONArray) params : new JSONArray();
                int costumeId = wire.optInt(0, -1);
                int roomIndex = wire.optInt(1, -1);
                JSONObject slot = roomSlot(ud, roomIndex);
                JSONArray current = slot == null ? null : residents(slot);
                if (current == null || !hasInt(current, costumeId)) {
                    return makeResponse(MAIN_CMD_REMOVE_ROOM_CHARA, -1);
                }
                current.remove(indexOfInt(current, costumeId));
                JSONObject costume = findCostume(ud, costumeId);
                long closetTime = UserData.gameServerTime();
                if (costume != null) costume.put("closet_time", closetTime);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_REMOVE_ROOM_CHARA);
                resp.put("closet_time", closetTime);
                return resp;
            }
            case MAIN_CMD_CHANGE_ROOM_CHARA: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray wire = params instanceof JSONArray ? (JSONArray) params : new JSONArray();
                JSONArray removals = wire.optJSONArray(0);
                JSONArray adds = wire.optJSONArray(1);
                int roomIndex = wire.optInt(2, -1);
                JSONObject slot = roomSlot(ud, roomIndex);
                JSONArray current = slot == null ? null : residents(slot);
                int roomId = slot == null ? -1 : roomId(ud, slot);
                if (removals == null || adds == null || current == null
                        || (removals.length() == 0 && adds.length() == 0)) {
                    return makeResponse(MAIN_CMD_CHANGE_ROOM_CHARA, -1);
                }
                Set<Integer> uniqueRemovals = new HashSet<Integer>();
                for (int i = 0; i < removals.length(); i++) {
                    int removedId = removals.optInt(i, -1);
                    if (!hasInt(current, removedId) || !uniqueRemovals.add(removedId)) {
                        return makeResponse(MAIN_CMD_CHANGE_ROOM_CHARA, -1);
                    }
                }
                if (!validResidentAdds(ud, roomId, current, adds, removals, false)) {
                    return makeResponse(MAIN_CMD_CHANGE_ROOM_CHARA, -1);
                }
                long closetTime = UserData.gameServerTime();
                for (int i = 0; i < removals.length(); i++) {
                    JSONObject costume = findCostume(ud, removals.optInt(i, -1));
                    if (costume != null) costume.put("closet_time", closetTime);
                }
                removeInts(current, removals);
                for (int i = 0; i < adds.length(); i++) current.put(adds.getInt(i));
                JSONArray recovered = new JSONArray();
                for (int i = 0; i < adds.length(); i++) {
                    JSONObject costume = findCostume(ud, adds.optInt(i, -1));
                    int rec = calcRecoverHealth(costume, closetTime);
                    if (costume != null) {
                        if (rec > 0) {
                            costume.put("health", Math.min(maxCostumeHealth(costume),
                                    costume.optInt("health", 0) + rec));
                        }
                        costume.put("closet_time", -1);
                    }
                    recovered.put(rec);
                }
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_CHANGE_ROOM_CHARA);
                resp.put("closet_time", closetTime);
                resp.put("recover_health", recovered.toString());
                return resp;
            }
            case MAIN_CMD_SELL_FURNITURE: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int targetUid = extractIntParam(params, "uid", -1);
                JSONArray oldArr = ud.optJSONArray("furnitures");
                JSONObject target = null;
                if (oldArr != null) {
                    for (int i = 0; i < oldArr.length(); i++) {
                        JSONObject f = oldArr.optJSONObject(i);
                        if (f != null && f.optInt("uid", -1) == targetUid) {
                            target = f;
                            break;
                        }
                    }
                }
                Integer sellPrice = target == null ? null
                        : ShopCatalog.sellPrice(target.optInt("furniture_id", -1));
                if (target == null || sellPrice == null) {
                    return makeResponse(MAIN_CMD_SELL_FURNITURE, -1);
                }
                JSONArray remaining = new JSONArray();
                for (int i = 0; i < oldArr.length(); i++) {
                    JSONObject f = oldArr.optJSONObject(i);
                    if (f != null && f.optInt("uid", -1) != targetUid) remaining.put(f);
                }
                ud.put("furnitures", remaining);
                addGm(ud, sellPrice);
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_SELL_FURNITURE);
            }
            case MAIN_CMD_SELL_ROOM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int roomUid = extractIntParam(params, "uid",
                        extractIntParam(params, "room_uid", -1));
                JSONObject roomEdit = findRoomEdit(ud, roomUid);
                if (roomEdit == null) {
                    return makeResponse(MAIN_CMD_SELL_ROOM, RESPONSE_ERROR_OTHERS);
                }
                // All 5 shipped rooms in rooms.conf.sq inherit sell_enable = 0 (RoomSetting.sk.sq:19).
                return makeResponse(MAIN_CMD_SELL_ROOM, RESPONSE_ERROR_OTHERS);
            }
            case MAIN_CMD_SHOP_BUY: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int shopId = extractIntParam(params, "shop_id",
                        extractIntParam(params, "id", -1));
                int roomIndex = extractIntParam(params, "room_index", -1);
                ShopCatalog.Setting setting = ShopCatalog.shop(shopId);
                JSONObject records = ud.optJSONObject("purchase_records");
                int purchased = records == null ? 0 : records.optInt(String.valueOf(shopId), 0);
                JSONObject invalid = makeResponse(MAIN_CMD_SHOP_BUY, RESPONSE_ERROR_OTHERS);
                invalid.put("reward0", JSONObject.NULL);
                invalid.put("reward1", JSONObject.NULL);
                if (setting == null || setting.price < 0
                        || (setting.limit >= 0 && purchased >= setting.limit)) {
                    return invalid;
                }
                int itemType;
                if (setting.type == 1) itemType = 5;
                else if (setting.type == 2) itemType = 4;
                else if (setting.type == 5) itemType = 8;
                else if (setting.type == 6) itemType = 9;
                else return invalid;

                boolean useRm = setting.priceType == 2;
                boolean useGm = setting.priceType == 0 || setting.priceType == 1;
                if ((!useRm && !useGm)
                        || (useRm && !hasRm(ud, setting.price))
                        || (useGm && ud.optInt("gmoney", 0) < setting.price)) {
                    return invalid;
                }
                if (setting.type == 2 && findCostume(ud, setting.itemId) != null) return invalid;
                JSONObject character = null;
                if (setting.type == 6) {
                    JSONArray characters = ud.optJSONArray("characters");
                    if (characters != null) {
                        for (int i = 0; i < characters.length(); i++) {
                            JSONObject candidate = characters.optJSONObject(i);
                            if (candidate != null && candidate.optInt("id", -1) == setting.targetId) {
                                character = candidate;
                                break;
                            }
                        }
                    }
                    if (character == null || character.optJSONArray("motions") == null) return invalid;
                }

                if (useRm) {
                    deductRm(ud, setting.price);
                } else {
                    addGm(ud, -setting.price);
                }
                int rewardUid = allocUid(ud);
                int wireTargetId = setting.targetId;
                if (setting.type == 1) {
                    int targetRoomUid = resolveTargetRoomUid(ud, setting.roomId, roomIndex);
                    wireTargetId = targetRoomUid;
                    JSONArray furnitures = ud.optJSONArray("furnitures");
                    if (furnitures == null) { furnitures = new JSONArray(); ud.put("furnitures", furnitures); }
                    furnitures.put(UserData.makeFurniture(setting.itemId, rewardUid, targetRoomUid));
                } else if (setting.type == 2) {
                    ensureCostume(ud, setting.itemId);
                } else if (setting.type == 5) {
                    JSONObject items = ud.optJSONObject("items");
                    if (items == null) { items = new JSONObject(); ud.put("items", items); }
                    String ik = String.valueOf(setting.itemId);
                    items.put(ik, items.optInt(ik, 0) + Math.max(1, setting.amount));
                } else if (setting.type == 6) {
                    JSONArray motions = character.getJSONArray("motions");
                    if (!hasInt(motions, setting.itemId)) motions.put(setting.itemId);
                }
                if (records == null) { records = new JSONObject(); ud.put("purchase_records", records); }
                records.put(String.valueOf(shopId), purchased + 1);
                store.save(uid, ud);
                JSONArray r0 = new JSONArray();
                r0.put(rewardUid);
                r0.put(itemType);
                r0.put(setting.itemId);
                r0.put(setting.amount);
                r0.put(wireTargetId);
                r0.put(1);
                JSONObject resp = makeResponse(MAIN_CMD_SHOP_BUY);
                resp.put("reward0", r0.toString());
                resp.put("reward1", JSONObject.NULL);
                return resp;
            }
            case MAIN_CMD_UNLOCK_ROOM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int sid = extractIntParam(params, "shop_id", extractIntParam(params, "id", -1));
                ShopCatalog.Setting setting = ShopCatalog.shop(sid);
                int requestedRoomId = -1;
                if (setting != null && setting.type == 3) {
                    requestedRoomId = RoomCatalog.resolveRoomId(setting.itemId);
                    JSONObject records = ud.optJSONObject("purchase_records");
                    int purchased = records == null ? 0 : records.optInt(String.valueOf(sid), 0);
                    if (setting.limit >= 0 && purchased >= setting.limit) {
                        return makeResponse(MAIN_CMD_UNLOCK_ROOM, RESPONSE_ERROR_OTHERS);
                    }
                    if (setting.price > 0) {
                        if (setting.priceType == 2) {
                            if (!hasRm(ud, setting.price)) {
                                return makeResponse(MAIN_CMD_UNLOCK_ROOM, RESPONSE_ERROR_OTHERS);
                            }
                        } else if (setting.priceType == 0 || setting.priceType == 1) {
                            if (ud.optInt("gmoney", 0) < setting.price) {
                                return makeResponse(MAIN_CMD_UNLOCK_ROOM, RESPONSE_ERROR_OTHERS);
                            }
                        } else {
                            return makeResponse(MAIN_CMD_UNLOCK_ROOM, RESPONSE_ERROR_OTHERS);
                        }
                    }
                } else if (sid >= 1 && sid <= 5) {
                    requestedRoomId = sid;
                } else {
                    requestedRoomId = extractIntParam(params, "room_id", -1);
                }
                JSONObject info = unlockRoomToUser(ud, requestedRoomId);
                if (info == null) {
                    return makeResponse(MAIN_CMD_UNLOCK_ROOM, RESPONSE_ERROR_OTHERS);
                }
                if (setting != null && setting.type == 3) {
                    if (setting.price > 0) {
                        if (setting.priceType == 2) deductRm(ud, setting.price);
                        else addGm(ud, -setting.price);
                    }
                    JSONObject records = ud.optJSONObject("purchase_records");
                    if (records == null) { records = new JSONObject(); ud.put("purchase_records", records); }
                    records.put(String.valueOf(sid), records.optInt(String.valueOf(sid), 0) + 1);
                }
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_UNLOCK_ROOM);
                resp.put("room_ids", new JSONArray().put(info.getInt("room_uid")).toString());
                resp.put("furniture_layouts", info.getJSONArray("furniture_layouts").toString());
                resp.put("new_panel_mission_ids", info.getJSONArray("new_panel_mission_ids").toString());
                resp.put("set_panel_mission_id", info.optInt("first_panel_id", -1));
                return resp;
            }
            case MAIN_CMD_EXECUTE_GACHA: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int gid = -1;
                int idx = -1;
                if (params instanceof JSONArray) {
                    JSONArray arr = (JSONArray) params;
                    if (arr.length() == 2) {
                        gid = arr.optInt(0, -1);
                        idx = arr.optInt(1, -1);
                    }
                } else if (params instanceof JSONObject) {
                    JSONObject obj = (JSONObject) params;
                    gid = obj.optInt("gid", obj.optInt("id", -1));
                    idx = obj.optInt("idx", obj.optInt("index", -1));
                }
                GachaCatalog.Plan plan = GachaCatalog.planNormalGacha(gid, idx, RNG);
                boolean affordable = plan != null && (plan.currency == GachaCatalog.Currency.RM
                        ? hasRm(ud, plan.price)
                        : ud.optInt("gmoney", 0) >= plan.price);
                if (!affordable) {
                    JSONObject err = makeResponse(MAIN_CMD_EXECUTE_GACHA, RESPONSE_ERROR_OTHERS);
                    err.put("reward0", JSONObject.NULL);
                    return err;
                }
                if (plan.currency == GachaCatalog.Currency.RM) deductRm(ud, plan.price);
                else addGm(ud, -plan.price);
                JSONObject rewards = grantGachaRewards(ud, plan.items);
                JSONObject rec = findOrCreateGachaRecord(ud, gid, 1);
                if (rec.optInt("gacha_version", 0) != 1) {
                    rec.put("gacha_version", 1);
                    rec.put("count", 0);
                    rec.put("limit_count", 0);
                }
                rec.put("count", rec.optInt("count", 0) + 1);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_EXECUTE_GACHA);
                for (Iterator<String> it = rewards.keys(); it.hasNext();) {
                    String k = it.next();
                    resp.put(k, rewards.get(k));
                }
                return resp;
            }
            case MAIN_CMD_EXECUTE_LIMIT_GACHA: {
                JSONObject err = makeResponse(MAIN_CMD_EXECUTE_LIMIT_GACHA, RESPONSE_ERROR_OTHERS);
                err.put("st", 0);
                err.put("reward0", JSONObject.NULL);
                return err;
            }
            case MAIN_CMD_EXECUTE_STEP_GACHA: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int gid = extractIntParam(params, "gid", extractIntParam(params, "id", -1));
                long now = UserData.gameServerTime();
                JSONObject existing = null;
                JSONArray gdList = ud.optJSONArray("gacha_data");
                if (gdList != null) {
                    for (int i = 0; i < gdList.length(); i++) {
                        JSONObject item = gdList.optJSONObject(i);
                        if (item != null && item.optInt("id", -1) == gid) {
                            existing = item;
                            break;
                        }
                    }
                }
                GachaCatalog.Plan plan = GachaCatalog.planStepGacha(gid, existing, now, RNG);
                boolean affordable = plan != null && (plan.currency == GachaCatalog.Currency.RM
                        ? hasRm(ud, plan.price)
                        : ud.optInt("gmoney", 0) >= plan.price);
                if (!affordable) {
                    JSONObject err = makeResponse(MAIN_CMD_EXECUTE_STEP_GACHA, RESPONSE_ERROR_OTHERS);
                    err.put("st", 0);
                    err.put("reward0", JSONObject.NULL);
                    return err;
                }
                if (plan.currency == GachaCatalog.Currency.RM) deductRm(ud, plan.price);
                else addGm(ud, -plan.price);
                JSONObject rewards = grantGachaRewards(ud, plan.items);
                JSONObject rec = findOrCreateGachaRecord(ud, gid, plan.version);
                rec.put("gacha_version", plan.version);
                rec.put("count", plan.stepCount + 1);
                rec.put("step_last_time", now);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_EXECUTE_STEP_GACHA);
                resp.put("st", now);
                for (Iterator<String> it = rewards.keys(); it.hasNext();) {
                    String k = it.next();
                    resp.put(k, rewards.get(k));
                }
                return resp;
            }
            case MAIN_CMD_ROOM_BUY: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                int shopId = obj.optInt("shop_id", obj.optInt("id", -1));
                int num = Math.max(1, obj.optInt("num", 1));
                ShopCatalog.Setting setting = ShopCatalog.shop(shopId);
                if (setting == null || setting.type != 3 || num != 1 || setting.price < 0) {
                    JSONObject err = makeResponse(MAIN_CMD_ROOM_BUY, RESPONSE_ERROR_OTHERS);
                    err.put("room_uids", new JSONArray());
                    return err;
                }
                JSONObject records = ud.optJSONObject("purchase_records");
                int purchased = records == null ? 0 : records.optInt(String.valueOf(shopId), 0);
                if (setting.limit >= 0 && purchased >= setting.limit) {
                    JSONObject err = makeResponse(MAIN_CMD_ROOM_BUY, RESPONSE_ERROR_OTHERS);
                    err.put("room_uids", new JSONArray());
                    return err;
                }
                boolean useRm = setting.priceType == 2;
                boolean useGm = setting.priceType == 0 || setting.priceType == 1;
                if ((!useRm && !useGm)
                        || (useRm && !hasRm(ud, setting.price))
                        || (useGm && ud.optInt("gmoney", 0) < setting.price)) {
                    JSONObject err = makeResponse(MAIN_CMD_ROOM_BUY, RESPONSE_ERROR_OTHERS);
                    err.put("room_uids", new JSONArray());
                    return err;
                }
                JSONObject info = unlockRoomToUser(ud, setting.itemId);
                if (info == null) {
                    JSONObject err = makeResponse(MAIN_CMD_ROOM_BUY, RESPONSE_ERROR_OTHERS);
                    err.put("room_uids", new JSONArray());
                    return err;
                }
                if (useRm) deductRm(ud, setting.price);
                else addGm(ud, -setting.price);
                if (records == null) { records = new JSONObject(); ud.put("purchase_records", records); }
                records.put(String.valueOf(shopId), purchased + 1);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_ROOM_BUY);
                resp.put("room_uids", new JSONArray().put(info.getInt("room_uid")));
                return resp;
            }
            case MAIN_CMD_ROOM_UNLOCK_SLOT: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray existing = ud.optJSONArray("unlocked_slot_ids");
                if (existing == null) {
                    existing = new JSONArray();
                    ud.put("unlocked_slot_ids", existing);
                }
                JSONArray toAdd = new JSONArray();
                if (params instanceof JSONObject) {
                    JSONObject obj = (JSONObject) params;
                    JSONArray sids = obj.optJSONArray("room_slot_ids");
                    if (sids != null) {
                        toAdd = sids;
                    } else if (obj.has("slot_id")) {
                        toAdd.put(obj.optInt("slot_id"));
                    }
                }
                JSONArray slots = ud.optJSONArray("room_slots");
                if (slots == null) {
                    slots = new JSONArray();
                    ud.put("room_slots", slots);
                }
                boolean changed = false;
                for (int i = 0; i < toAdd.length(); i++) {
                    int sid = toAdd.optInt(i);
                    if (!hasInt(existing, sid)) {
                        existing.put(sid);
                        JSONObject newSlot = new JSONObject();
                        newSlot.put("room_uid", -1);
                        newSlot.put("reside_charas", new JSONArray());
                        slots.put(newSlot);
                        changed = true;
                    }
                }
                if (changed) {
                    store.save(uid, ud);
                }
                return makeResponse(MAIN_CMD_ROOM_UNLOCK_SLOT);
            }
            case MAIN_CMD_ROOM_SLOT_EDIT: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject obj = params instanceof JSONObject ? (JSONObject) params : new JSONObject();
                int slotIdx = obj.optInt("slot_idx", -1);
                int roomUid = obj.optInt("room_uid", -1);
                JSONObject slot = roomSlot(ud, slotIdx);
                if (slot == null || (roomUid != -1 && findRoomEdit(ud, roomUid) == null)) {
                    return makeResponse(MAIN_CMD_ROOM_SLOT_EDIT, RESPONSE_ERROR_OTHERS);
                }
                slot.put("room_uid", roomUid);
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_ROOM_SLOT_EDIT);
            }
            case MAIN_CMD_ROOM_SLOT_SELECT: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int roomIndex = extractIntParam(params, "room_index", -1);
                if (roomSlot(ud, roomIndex) == null) {
                    return makeResponse(MAIN_CMD_ROOM_SLOT_SELECT, RESPONSE_ERROR_OTHERS);
                }
                ud.put("current_room_index", roomIndex);
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_ROOM_SLOT_SELECT);
            }
            case MAIN_CMD_CHARGE_RM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                String itemId = extractIapItemId(params);
                int[] iap = itemId.length() > 0 ? IAP_RM_ITEMS.get(itemId) : null;
                JSONObject resp = makeResponse(MAIN_CMD_CHARGE_RM);
                if (iap != null && iap[2] > 0) {
                    JSONObject info = unlockRoomToUser(ud, iap[2]);
                    if (info == null) {
                        return makeResponse(MAIN_CMD_CHARGE_RM, RESPONSE_ERROR_OTHERS);
                    }
                    store.save(uid, ud);
                    resp.put("add_room", info.getInt("room_id"));
                    resp.put("add_rm", 0);
                    resp.put("bonus_rm", 0);
                    resp.put("productIds", itemId);
                    resp.put("furniture_layouts", info.getJSONArray("furniture_layouts").toString());
                    resp.put("new_panel_mission_ids", info.getJSONArray("new_panel_mission_ids").toString());
                    resp.put("set_panel_mission_id", info.optInt("first_panel_id", -1));
                    return resp;
                }
                int addRm = iap != null ? iap[0] : 0;
                int bonusRm = iap != null ? iap[1] : 100;
                if (addRm > 0) ud.put("rmoney", ud.optInt("rmoney", 0) + addRm);
                if (bonusRm > 0) ud.put("freerm", ud.optInt("freerm", 100) + bonusRm);
                store.save(uid, ud);
                resp.put("add_room", -1);
                resp.put("add_rm", iap != null ? addRm : 100);
                resp.put("bonus_rm", bonusRm);
                resp.put("productIds", itemId);
                return resp;
            }
            case MAIN_CMD_RESTORE_RM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray unlockedRooms = new JSONArray();
                JSONArray newPanels = new JSONArray();
                JSONArray setPanels = new JSONArray();
                JSONArray furnitureLayouts = new JSONArray();
                StringBuilder pids = new StringBuilder();
                if (params instanceof JSONArray) {
                    JSONArray receipts = (JSONArray) params;
                    for (int i = 0; i < receipts.length(); i++) {
                        String pid = extractIapItemId(receipts.opt(i));
                        int[] iap = pid.length() > 0 ? IAP_RM_ITEMS.get(pid) : null;
                        if (iap == null || iap[2] <= 0) continue;
                        JSONObject info = unlockRoomToUser(ud, iap[2]);
                        if (info == null) continue;
                        if (pids.length() > 0) pids.append(',');
                        pids.append(pid);
                        unlockedRooms.put(info.getInt("room_uid"));
                        int fp = info.optInt("first_panel_id", -1);
                        if (fp > 0) setPanels.put(fp);
                        JSONArray np = info.getJSONArray("new_panel_mission_ids");
                        for (int j = 0; j < np.length(); j++) newPanels.put(np.getInt(j));
                        JSONArray fl = info.getJSONArray("furniture_layouts");
                        for (int j = 0; j < fl.length(); j++) furnitureLayouts.put(fl.getJSONObject(j));
                    }
                }
                JSONObject resp = makeResponse(MAIN_CMD_RESTORE_RM);
                resp.put("add_rm", 0);
                resp.put("bonus_rm", 0);
                resp.put("productIds", pids.toString());
                if (unlockedRooms.length() > 0) {
                    store.save(uid, ud);
                    resp.put("room_ids", unlockedRooms.toString());
                    resp.put("new_panel_mission_ids", newPanels.toString());
                    resp.put("set_panel_mission_ids", setPanels.toString());
                    resp.put("furniture_layouts", furnitureLayouts.toString());
                } else {
                    resp.put("room_ids", JSONObject.NULL);
                }
                return resp;
            }
            case MAIN_CMD_RECEIVE_NEW_MAIL: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONObject resp = makeResponse(MAIN_CMD_RECEIVE_NEW_MAIL);
                resp.put("mails", mailListForWire(mails(ud)));
                store.save(uid, ud);
                return resp;
            }
            case MAIN_CMD_SET_READ_MAIL_FLAG: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray current = mails(ud);
                int mailId = mailId(params);
                JSONObject mail = findMailById(current, mailId);
                JSONObject resp = makeResponse(MAIN_CMD_SET_READ_MAIL_FLAG);
                if (mail != null) {
                    mail.put("is_read", true);
                    store.save(uid, ud);
                }
                return resp;
            }
            case MAIN_CMD_DELETE_MAIL: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray current = mails(ud);
                int mailId = mailId(params);
                for (int i = 0; i < current.length(); i++) {
                    JSONObject mail = current.optJSONObject(i);
                    if (mail != null && mail.optInt("mail_id", mail.optInt("id", -1)) == mailId) {
                        current.remove(i);
                        break;
                    }
                }
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_DELETE_MAIL);
            }

            case MAIN_CMD_RECEIVE_MAIL_ITEM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray current = mails(ud);
                JSONObject resp = makeResponse(MAIN_CMD_RECEIVE_MAIL_ITEM);
                String reward = "";
                int mailId = mailId(params);
                JSONObject mail = findMailById(current, mailId);
                if (mail != null && mailHasItem(mail)) {
                    if (mail.optInt("item_kind", 0) == MAIL_KIND_FURNITURE) {
                        mail.put("_furniture_reward_uid", allocUid(ud));
                    }
                    reward = mailReward(mail, -1);
                    applyMailReward(ud, mail);
                    mail.put("claimed_at", UserData.gameServerTime());
                    mail.put("has_item", false);
                    mail.put("is_read", true);
                    store.save(uid, ud);
                } else if (mail != null && canReplayMail(mail, UserData.gameServerTime())) {
                    reward = mailReward(mail, -1);
                }
                resp.put("reward", reward);
                return resp;
            }
            case MAIN_CMD_RECEIVE_ALL_MAIL_ITEM: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray current = mails(ud);
                int start = rangeValue(params, "start_idx", 0);
                int end = rangeValue(params, "end_idx", current.length() - 1);
                JSONArray rewards = new JSONArray();
                boolean newlyClaimed = false;
                for (int i = Math.max(0, start); i <= Math.min(end, current.length() - 1); i++) {
                    JSONObject mail = current.optJSONObject(i);
                    if (mail == null) continue;
                    if (mailHasItem(mail)) {
                        if (mail.optInt("item_kind", 0) == MAIL_KIND_FURNITURE) {
                            mail.put("_furniture_reward_uid", allocUid(ud));
                        }
                        rewards.put(mailReward(mail, i));
                        applyMailReward(ud, mail);
                        mail.put("claimed_at", UserData.gameServerTime());
                        mail.put("has_item", false);
                        mail.put("is_read", true);
                        newlyClaimed = true;
                    } else if (canReplayMail(mail, UserData.gameServerTime())) {
                        rewards.put(mailReward(mail, i));
                    }
                }
                if (newlyClaimed) store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_RECEIVE_ALL_MAIL_ITEM);
                resp.put("rewards", rewards);
                return resp;
            }
            case MAIN_CMD_DELETE_MAILS: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                JSONArray current = mails(ud);
                int start = rangeValue(params, "start_idx", 0);
                int end = rangeValue(params, "end_idx", current.length() - 1);
                JSONArray deleted = new JSONArray();
                for (int i = Math.min(end, current.length() - 1); i >= Math.max(0, start); i--) {
                    JSONObject mail = current.optJSONObject(i);
                    if (mail == null || mailHasItem(mail)) continue;
                    current.remove(i);
                    deleted.put(i);
                }
                if (deleted.length() > 0) store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_DELETE_MAILS);
                resp.put("idxes", deleted);
                return resp;
            }
            case MAIN_CMD_CHARA_MOTION_REWARD: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                int charaId = extractIntParam(params, "chara_id", extractIntParam(params, "id", -1));
                JSONObject character = null;
                JSONArray characters = ud.optJSONArray("characters");
                if (characters != null) {
                    for (int i = 0; i < characters.length(); i++) {
                        JSONObject ch = characters.optJSONObject(i);
                        if (ch != null && ch.optInt("id", -1) == charaId) {
                            character = ch;
                            break;
                        }
                    }
                }
                if (character == null) {
                    return makeResponse(MAIN_CMD_CHARA_MOTION_REWARD, RESPONSE_ERROR_OTHERS);
                }
                int[] needMotions = {1, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
                int nextIdx = character.optInt("received_motion_reward_index", -1) + 1;
                JSONArray motions = character.optJSONArray("motions");
                int motionCount = motions != null ? motions.length() : 0;
                if (nextIdx < 0 || nextIdx >= needMotions.length || motionCount < needMotions[nextIdx]) {
                    return makeResponse(MAIN_CMD_CHARA_MOTION_REWARD, RESPONSE_ERROR_OTHERS);
                }
                character.put("received_motion_reward_index", nextIdx);
                ud.put("freerm", ud.optInt("freerm", 100) + 50);
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_CHARA_MOTION_REWARD);
            }

            case MAIN_CMD_UPDATE_CAPTURE_TIME: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                long nextTime = UserData.gameServerTime() + 3600L;
                ud.put("capture_hapiness_time", nextTime);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_UPDATE_CAPTURE_TIME);
                resp.put("next", nextTime);
                return resp;
            }
            case MAIN_CMD_EXECUTE_CAPTURE_HAPINESS: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                long nextTime = UserData.gameServerTime() + 3600L;
                ud.put("capture_hapiness_time", nextTime);
                addGm(ud, 100);
                store.save(uid, ud);
                JSONObject resp = makeResponse(MAIN_CMD_EXECUTE_CAPTURE_HAPINESS);
                resp.put("reward", 100);
                resp.put("next", nextTime);
                return resp;
            }
            case MAIN_CMD_RECEIVE_SHARE_BONUS: {
                JSONObject ud = UserData.loadOrCreateUser(store, uid, debug).userData;
                addGm(ud, 100);
                store.save(uid, ud);
                return makeResponse(MAIN_CMD_RECEIVE_SHARE_BONUS);
            }
            default:
                return makeResponse(cmd);
        }
    }
}

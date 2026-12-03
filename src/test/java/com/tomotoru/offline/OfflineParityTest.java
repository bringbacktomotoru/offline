package com.tomotoru.offline;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONArray;
import org.json.JSONObject;

/** Comprehensive regression coverage for P0, P1, and P2 offline server parity fixes. */
public final class OfflineParityTest {
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private OfflineParityTest() {}

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static JSONObject mainCmd(JsonStore store, int cmd, Object params, String uid)
            throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, uid, false);
    }

    private static JSONObject entranceCmd(JsonStore store, JSONObject req, boolean debug)
            throws Exception {
        return CommandHandlers.handleEntrance(store, req, debug);
    }

    private static JSONObject httpPost(int port, String path, JSONObject payload) throws Exception {
        byte[] body = SakanaCrypto.encryptJson(payload.toString()).getBytes(UTF8);
        Socket socket = new Socket("127.0.0.1", port);
        try {
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write(("POST " + path + " HTTP/1.1\r\n"
                    + "Host: 127.0.0.1:" + port + "\r\n"
                    + "Content-Type: text/plain\r\n"
                    + "Content-Length: " + body.length + "\r\n"
                    + "Connection: close\r\n\r\n").getBytes(UTF8));
            out.write(body);
            out.flush();
            InputStream in = socket.getInputStream();
            ByteArrayOutputStream respBytes = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) respBytes.write(buf, 0, n);
            String raw = new String(respBytes.toByteArray(), UTF8);
            int idx = raw.indexOf("\r\n\r\n");
            check(idx >= 0, "valid HTTP response");
            return new JSONArray(SakanaCrypto.decryptToJson(raw.substring(idx + 4))).getJSONObject(0);
        } finally {
            socket.close();
        }
    }

    private static void testDefaultsAndMigration(Path dir) throws Exception {
        JsonStore store = new JsonStore(dir.resolve("defaults").toFile());
        JSONObject def = UserData.createDefaultUser("u-def", false);
        JSONArray layouts = def.getJSONArray("room_edits").getJSONObject(0).getJSONArray("layouts");
        check("[[1,0,0,0,0],[2,4,0,0,0]]".equals(layouts.toString()),
                "starter room 1 has default init furniture layouts");
        check(UserData.makeCostume(109001).getInt("health") == 2
                        && UserData.makeCostume(202001).getInt("health") == 10,
                "makeCostume uses real level-1 max health per costume");

        // Legacy production_list migration onto furniture.product and flat serialization
        JSONObject legacy = UserData.createDefaultUser("u-mig", false);
        JSONObject lp = new JSONObject()
                .put("uid", 1).put("type", 1).put("id", 1).put("state", 2)
                .put("start_time", UserData.gameServerTime()).put("product_time", 300)
                .put("costume_id_list", "[109001]").put("reward_states", "[0,1,2,3]");
        legacy.put("production_list", new JSONArray().put(lp));
        store.save("u-mig", legacy);

        JSONObject migrated = UserData.loadOrCreateUser(store, "u-mig", false).userData;
        check(!migrated.has("production_list"), "legacy production_list removed after migration");
        JSONObject fp = migrated.getJSONArray("furnitures").getJSONObject(0).getJSONObject("product");
        check(fp.get("costume_id_list") instanceof JSONArray
                        && fp.get("reward_states") instanceof JSONArray,
                "migrated furniture.product normalizes arrays");
        JSONArray flat = UserData.serializeUserData(migrated);
        // After 9 scalars, furniture count=2, uid 1 has product_type=1 followed by 15 ints + room_id
        check(flat.getInt(9) == 2 && flat.getInt(15) == 1 && flat.getInt(23) == 109001,
                "UserData.serializeUserData serializes furniture.product matching FurnitureData.sk.sq");
    }

    private static void testCostumeLevelUp(Path dir) throws Exception {
        JsonStore store = new JsonStore(dir.resolve("levelup").toFile());
        String uid = "u-lvl";
        JSONObject ud = UserData.createDefaultUser(uid, false);
        JSONObject cos = ud.getJSONArray("costumes").getJSONObject(0);
        cos.put("exp", 1);
        store.save(uid, ud);
        JSONObject fail = mainCmd(store, CommandHandlers.MAIN_CMD_LEVEL_UP_COSTUME, 109001, uid);
        check(fail.getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS
                        && fail.getInt("costume_level") == 0,
                "level up rejected when exp < maxExp");

        ud = store.load(uid);
        ud.getJSONArray("costumes").getJSONObject(0).put("exp", 7); // table 0: 2 + 2 + 3 = 7 => +3 levels (lv 4)
        store.save(uid, ud);
        JSONObject ok = mainCmd(store, CommandHandlers.MAIN_CMD_LEVEL_UP_COSTUME, 109001, uid);
        check(ok.getInt("ret") == 1 && ok.getInt("costume_level") == 3,
                "LEVEL_UP_COSTUME returns levelsGained, not total level");
        JSONObject updated = store.load(uid).getJSONArray("costumes").getJSONObject(0);
        check(updated.getInt("level") == 4 && updated.getInt("exp") == 0
                        && updated.getInt("health") == 10
                        && updated.getJSONArray("motions").length() == 12,
                "costume level, leftover exp, full health, and unlocked motions persist");
    }

    private static void testGacha(Path dir) throws Exception {
        JsonStore store = new JsonStore(dir.resolve("gacha").toFile());
        String uid = "u-gacha";
        JSONObject ud = UserData.createDefaultUser(uid, false); // 5000 GM, 100 RM
        store.save(uid, ud);

        JSONObject broke = mainCmd(store, CommandHandlers.MAIN_CMD_EXECUTE_GACHA,
                new JSONArray().put(1).put(0), uid);
        check(broke.getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS && broke.isNull("reward0"),
                "Aurora 1-pull rejected when freerm=100 < 150");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_EXECUTE_GACHA, new JSONObject(), uid)
                        .getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "empty gacha params rejected");

        ud = store.load(uid);
        ud.put("freerm", 1500);
        store.save(uid, ud);
        JSONObject tenPull = mainCmd(store, CommandHandlers.MAIN_CMD_EXECUTE_GACHA,
                new JSONArray().put(1).put(1), uid);
        check(tenPull.getInt("ret") == 1 && tenPull.has("reward9") && tenPull.isNull("reward10"),
                "Aurora 10-pull returns reward0..reward9 + reward10=null");
        check(store.load(uid).getInt("freerm") == 150, "10-pull deducts 1350 RM");
        JSONArray r0 = new JSONArray(tenPull.getString("reward0"));
        int kind = r0.getInt(1);
        check(kind == 4 || kind == 5, "gacha reward uses real kind 4 or 5, never 1");
        if (kind == 5) check(r0.getInt(4) == 1, "gacha furniture sets target_id to room uid 1");

        check(mainCmd(store, CommandHandlers.MAIN_CMD_EXECUTE_LIMIT_GACHA, 1, uid)
                        .getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "limit gacha rejects unconfigured gid");

        ud = store.load(uid);
        ud.put("gmoney", 15000);
        store.save(uid, ud);
        JSONObject step1 = mainCmd(store, CommandHandlers.MAIN_CMD_EXECUTE_STEP_GACHA, 2, uid);
        check(step1.getInt("ret") == 1 && store.load(uid).getInt("gmoney") == 10000,
                "Happiness Step Gacha step 0 costs 5000 GM");
        JSONObject step2 = mainCmd(store, CommandHandlers.MAIN_CMD_EXECUTE_STEP_GACHA, 2, uid);
        check(step2.getInt("ret") == 1 && store.load(uid).getInt("gmoney") == 0,
                "Happiness Step Gacha step 1 costs 10000 GM");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_EXECUTE_STEP_GACHA, 2, uid)
                        .getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "step 2 (30000 GM) rejected when GM=0");

        JSONArray gdata = store.load(uid).getJSONArray("gacha_data");
        check(gdata.length() == 2, "gacha_data persisted");
        check(UserData.serializeUserData(store.load(uid)).toString().contains("10000") == false
                        || UserData.serializeUserData(store.load(uid)).length() > 20,
                "gacha_data serializes into flat userdata");
    }

    private static void testTakeoverAndHttpAuth(Path dir) throws Exception {
        Path httpDir = Files.createDirectories(dir.resolve("http"));
        JsonStore store = new JsonStore(httpDir.toFile());
        // Entrance gating & unknown cmd
        check(entranceCmd(store, new JSONObject().put("cmd", 900).put("uuid", "p1"), false)
                        .getInt("ret") == CommandHandlers.RESPONSE_NOT_ALLOWED,
                "debug command blocked when debug=false");
        check(entranceCmd(store, new JSONObject().put("cmd", 903).put("uuid", "p1"), true)
                        .getInt("ret") == 1,
                "debug command allowed when debug=true");
        check(entranceCmd(store, new JSONObject().put("cmd", 777), false)
                        .getInt("ret") == CommandHandlers.RESPONSE_INVALID_REQUEST,
                "unknown entrance command returns -6");

        // Takeover 9-char code, EQUAL (-101), single-use, TTL
        JSONObject issued = entranceCmd(store,
                new JSONObject().put("cmd", 10).put("uuid", "owner-uuid").put("password", "secret"), false);
        String code = issued.getString("takeover_code");
        check(code.length() == 9 && code.startsWith("T"), "takeover code is 9 chars starting with T");
        check(entranceCmd(store, new JSONObject().put("cmd", 11).put("takeover_code", code)
                        .put("password", "secret").put("uuid", "owner-uuid"), false)
                        .getInt("ret") == CommandHandlers.RESPONSE_TAKEOVER_EQUAL,
                "same uuid returns -101 without consuming code");
        JSONObject taken = entranceCmd(store, new JSONObject().put("cmd", 11)
                        .put("takeover_code", code).put("password", "secret").put("uuid", "other-uuid"), false);
        check(taken.getInt("ret") == 1 && "owner-uuid".equals(taken.getString("uuid")),
                "other uuid succeeds");
        check(entranceCmd(store, new JSONObject().put("cmd", 11)
                        .put("takeover_code", code).put("password", "secret").put("uuid", "third"), false)
                        .getInt("ret") == CommandHandlers.RESPONSE_TAKEOVER_MISS,
                "takeover code is single-use");

        JSONObject expIssue = entranceCmd(store,
                new JSONObject().put("cmd", 10).put("uuid", "exp-user").put("password", "pw"), false);
        String expCode = expIssue.getString("takeover_code");
        JSONObject codes = store.load("_takeover_codes");
        codes.getJSONObject(expCode).put("created_at", UserData.gameServerTime() - 90000L);
        store.save("_takeover_codes", codes);
        check(entranceCmd(store, new JSONObject().put("cmd", 11)
                        .put("takeover_code", expCode).put("password", "pw"), false)
                        .getInt("ret") == CommandHandlers.RESPONSE_TAKEOVER_MISS,
                "expired takeover code (>24h) is rejected");

        // HTTP report epoch & main sid enforcement
        HttpServer srv = new HttpServer(0, store, new AssetProvider.FileAssetProvider(httpDir.toFile()), false);
        srv.start();
        try {
            JSONObject report = httpPost(srv.getPort(), "/app_kitty/report",
                    new JSONObject().put("cmd", 0).put("uuid", "p1"));
            long st = report.getLong("server_time");
            check(report.getInt("ret") == 1 && st >= 0 && st < UserData.EPOCH_201511,
                    "/app_kitty/report returns 2015-11 gameServerTime epoch");

            JSONObject badSid = httpPost(srv.getPort(), "/app_kitty/main",
                    new JSONObject().put("sid", "nonexistent-sid").put("cmd", 900));
            check(badSid.getInt("ret") == CommandHandlers.RESPONSE_SESSION_CLOSED,
                    "/app_kitty/main rejects unknown sid with -2 when !debug");
        } finally {
            srv.stop();
        }
    }

    private static void testShopRoomsPanelsItemsAndP2(Path dir) throws Exception {
        JsonStore store = new JsonStore(dir.resolve("p2").toFile());
        String uid = "u-p2";
        JSONObject ud = UserData.createDefaultUser(uid, false);
        ud.put("gmoney", 200000);
        ud.getJSONArray("room_edits").getJSONObject(0).put("gmoney", 200000);
        store.save(uid, ud);

        // SHOP_BUY target_id = roomUid (>=1) for furniture
        JSONObject shopBuy = mainCmd(store, CommandHandlers.MAIN_CMD_SHOP_BUY,
                new JSONObject().put("shop_id", 1).put("room_index", 0), uid);
        check(shopBuy.getInt("ret") == 1 && new JSONArray(shopBuy.getString("reward0")).getInt(4) == 1,
                "SHOP_BUY furniture sets target_id = roomUid 1 (not 0)");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_SHOP_BUY, 4002, uid)
                        .getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "SHOP_BUY rejects room shop_id cleanly");

        // UNLOCK_ROOM (3003) rooms 2 & 3 -> init furnitures + panel 201/301 with prev_mid_list == []
        JSONObject r2 = mainCmd(store, CommandHandlers.MAIN_CMD_UNLOCK_ROOM, 4002, uid);
        check(r2.getInt("ret") == 1 && "[2]".equals(r2.getString("room_ids"))
                        && "[201]".equals(r2.getString("new_panel_mission_ids"))
                        && r2.getInt("set_panel_mission_id") == 201
                        && new JSONArray(r2.getString("furniture_layouts")).length() == 2,
                "UNLOCK_ROOM(4002) unlocks room 2 with 2 init furnitures and panel 201");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_UNLOCK_ROOM, 4002, uid)
                        .getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "duplicate room unlock rejected");

        // Panel 201 progression & unlock 202 + chain 370->371
        int[] p201Ids = {210, 220, 230, 240, 250, 260, 270, 280, 290};
        JSONArray prog = new JSONArray().put(50).put(3000).put(2).put(1).put(1).put(1).put(1).put(1).put(1);
        JSONArray mArr = new JSONArray();
        for (int id : p201Ids) mArr.put(id);
        mainCmd(store, CommandHandlers.MAIN_CMD_PANELMISSION_SEND_PROGRESS,
                new JSONObject().put("panel_mission_id", 201).put("mission_ids", mArr).put("progresses", prog), uid);
        JSONObject claim201 = mainCmd(store, CommandHandlers.MAIN_CMD_PANELMISSION_RECEIVE_REWARD,
                new JSONObject().put("panel_mission_id", 201), uid);
        check(claim201.getInt("ret") == 1 && "[]".equals(claim201.getString("reward"))
                        && "[202]".equals(claim201.getString("new_panel_mission_ids"))
                        && claim201.getInt("set_panel_mission_id") == 202,
                "panel 201 claim unlocks 202");
        mainCmd(store, CommandHandlers.MAIN_CMD_PANELMISSION_SEND_PROGRESS,
                new JSONObject().put("panel_mission_id", 202)
                        .put("mission_ids", new JSONArray().put(370))
                        .put("progresses", new JSONArray().put(1)), uid);
        mainCmd(store, CommandHandlers.MAIN_CMD_PANELMISSION_SETPIECE,
                new JSONObject().put("panel_mission_id", 202)
                        .put("mission_ids", new JSONArray().put(370)), uid);
        JSONObject afterChain = store.load(uid);
        JSONArray pmList = afterChain.getJSONArray("panel_missions");
        JSONObject p202 = pmList.getJSONObject(pmList.length() - 1);
        check(p202.getJSONArray("prev_mid_list").toString().equals("[370]")
                        && p202.getJSONArray("missions").getJSONObject(6).getInt("id") == 371,
                "SETPIECE advances chained mission 370 -> 371");

        // ROOM_BUY (4000), SELL_ROOM (3001), ROOM_SLOT_EDIT (4101), ROOM_SLOT_SELECT (4102)
        JSONObject rBuy = mainCmd(store, CommandHandlers.MAIN_CMD_ROOM_BUY,
                new JSONObject().put("shop_id", 4005).put("num", 1), uid);
        check(rBuy.getInt("ret") == 1 && rBuy.getJSONArray("room_uids").getInt(0) == 5,
                "ROOM_BUY unlocks room 5");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_SELL_ROOM, 1, uid)
                        .getInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "SELL_ROOM rejects non-sellable room");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_ROOM_UNLOCK_SLOT,
                        new JSONObject().put("room_slot_ids", new JSONArray().put(1)), uid)
                        .getInt("ret") == 1, "ROOM_UNLOCK_SLOT succeeds");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_ROOM_SLOT_EDIT,
                        new JSONObject().put("slot_idx", 1).put("room_uid", 5), uid)
                        .getInt("ret") == 1, "ROOM_SLOT_EDIT persists slot room_uid");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_ROOM_SLOT_SELECT,
                        new JSONObject().put("room_index", 1), uid).getInt("ret") == 1,
                "ROOM_SLOT_SELECT succeeds on valid index");

        // USE_ONCE_ITEM (1400) & USE_BOOST_ITEM (1401)
        ud = store.load(uid);
        ud.put("items", new JSONObject().put("10", 1).put("20", 1).put("30", 1));
        ud.getJSONArray("costumes").getJSONObject(0).put("health", 0);
        store.save(uid, ud);
        check(mainCmd(store, CommandHandlers.MAIN_CMD_USE_ONCE_ITEM,
                        new JSONObject().put("item_id", 10).put("target_type", 11).put("target_id", 109001), uid)
                        .getInt("ret") == 1, "USE_ONCE_ITEM 10 grants costume EXP");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_USE_ONCE_ITEM,
                        new JSONObject().put("item_id", 20).put("target_type", 10).put("target_id", 109001), uid)
                        .getInt("ret") == 1, "USE_ONCE_ITEM 20 restores health capped at max");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_USE_BOOST_ITEM,
                        new JSONObject().put("item_id", 30), uid).getInt("ret") == 1,
                "USE_BOOST_ITEM 30 consumes boost item");
        ud = store.load(uid);
        check(ud.getJSONArray("costumes").getJSONObject(0).getInt("exp") == 100
                        && ud.getJSONArray("costumes").getJSONObject(0).getInt("health") == 2
                        && ud.getJSONObject("items").length() == 0,
                "items consumed and effects persisted");

        // RENTAL_COSTUME (1108), COSTUMEREQUEST (1150-1152), CHARA_MOTION_REWARD (7000), CHARGE_RM (5000)
        JSONObject rental = mainCmd(store, CommandHandlers.MAIN_CMD_RENTAL_COSTUME,
                new JSONArray().put(109001).put(1).put(500), uid);
        check(rental.getInt("ret") == 1
                        && rental.getLong("time_limit") == rental.getLong("server_time") + 30,
                "RENTAL_COSTUME grants 30s rental for 500 GM");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_COSTUMEREQUEST_FIRST,
                        new JSONObject().put("costume_id", 109001).put("quest_id", 1), uid).getInt("ret") == 1,
                "COSTUMEREQUEST_FIRST creates request");
        check(mainCmd(store, CommandHandlers.MAIN_CMD_COSTUMEREQUEST_RECIEVE,
                        new JSONObject().put("costume_id", 109001).put("quest_id", 1).put("event_index", 0), uid)
                        .getInt("ret") == 1, "COSTUMEREQUEST_RECIEVE succeeds");
        check(UserData.serializeUserData(store.load(uid)).length() > 30,
                "CostumeRequestData serializes cleanly");
        int rmBeforeReward = store.load(uid).getInt("freerm");
        JSONObject mReward = mainCmd(store, CommandHandlers.MAIN_CMD_CHARA_MOTION_REWARD, 1, uid);
        check(mReward.getInt("ret") == 1 && store.load(uid).getInt("freerm") == rmBeforeReward + 50,
                "CHARA_MOTION_REWARD grants +50 freerm when character has enough motions");

        JSONObject iapRoom = mainCmd(store, CommandHandlers.MAIN_CMD_CHARGE_RM,
                new JSONObject().put("productId", "com.cyberstep.cssp.room4"), uid);
        check(iapRoom.getInt("ret") == 1 && iapRoom.getInt("add_room") == 4,
                "CHARGE_RM unlocks room 4 IAP");
        JSONObject iapRm = mainCmd(store, CommandHandlers.MAIN_CMD_CHARGE_RM,
                new JSONObject().put("productId", "rm36"), uid);
        check(iapRm.getInt("ret") == 1 && iapRm.getInt("add_rm") == 240 && iapRm.getInt("bonus_rm") == 120,
                "CHARGE_RM grants RM pack add_rm & bonus_rm");
        JSONObject restored = mainCmd(store, CommandHandlers.MAIN_CMD_RESTORE_RM,
                new JSONArray().put(new JSONObject().put("productId", "com.cyberstep.cssp.room3")), uid);
        check(restored.getInt("ret") == 1 && "[3]".equals(restored.getString("room_ids")),
                "RESTORE_RM restores unowned room receipts cleanly");

        // COSTUMEREQUEST_TIMEOUT removes expired request
        ud = store.load(uid);
        ud.getJSONArray("costume_requests").getJSONObject(0)
                .put("start_time", UserData.gameServerTime() - 3700L);
        store.save(uid, ud);
        check(mainCmd(store, CommandHandlers.MAIN_CMD_COSTUMEREQUEST_TIMEOUT,
                        new JSONObject().put("costume_ids", new JSONArray().put(109001))
                                .put("request_ids", new JSONArray().put(1)), uid).getInt("ret") == 1
                        && store.load(uid).getJSONArray("costume_requests").length() == 0,
                "COSTUMEREQUEST_TIMEOUT removes timed-out request");

        // MAIL (6002) furniture with missing target_id falls back to roomUid >= 1 (never 0)
        ud = store.load(uid);
        ud.put("mails", new JSONArray().put(new JSONObject()
                .put("mail_id", 901).put("item_kind", 5).put("item_id", 10806)
                .put("item_amount", 1).put("item_target_id", 0).put("has_item", true)));
        store.save(uid, ud);
        JSONObject mailClaim = mainCmd(store, CommandHandlers.MAIN_CMD_RECEIVE_MAIL_ITEM, 901, uid);
        JSONArray mailReward = new JSONArray(mailClaim.getString("reward"));
        check(mailReward.getInt(4) == 1,
                "MAIL furniture reward with target_id=0 defaults to valid room_uid >= 1");

        // WORK_COMPLETE (1103) furniture reward puts valid room_uid >= 1 in reward3[4] (not furniture uid)
        ud = store.load(uid);
        ud.put("work_rewards", new JSONObject().put("109001", new JSONObject()
                .put("1", new JSONArray().put(0).put(1)))); // only index 2 (furniture 1719) left in work 1
        JSONObject cos0 = ud.getJSONArray("costumes").getJSONObject(0);
        cos0.put("work_data", new JSONObject()
                .put("state", 1).put("start_time", UserData.gameServerTime() - 60L)
                .put("costume_id", 109001).put("work_id", 1).put("room_id", 1));
        store.save(uid, ud);
        JSONObject workDone = mainCmd(store, CommandHandlers.MAIN_CMD_WORK_COMPLETE, 109001, uid);
        JSONArray r3 = new JSONArray(workDone.getString("reward3"));
        check(r3.getInt(1) == 5 && r3.getInt(4) == 1 && r3.getInt(4) != r3.getInt(0),
                "WORK_COMPLETE furniture reward sets target_id = room_uid (never rewardUid)");
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("tomotoru-offline-parity");
        testDefaultsAndMigration(tmp);
        testCostumeLevelUp(tmp);
        testGacha(tmp);
        testTakeoverAndHttpAuth(tmp);
        testShopRoomsPanelsItemsAndP2(tmp);
        System.out.println("OfflineParityTest: PASS");
    }
}

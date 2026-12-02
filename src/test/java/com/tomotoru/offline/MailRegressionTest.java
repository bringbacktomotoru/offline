package com.tomotoru.offline;

import java.io.File;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Persistence/protocol regression for mail item reception.
 *
 * <p>Covers: credit exactly once per mail, second claim does not re-credit,
 * persistence across a reload (new JsonStore over the same dir), and batch
 * reception (MAIN_CMD_RECEIVE_ALL_MAIL_ITEM).
 *
 * <p>Compile main sources except AndroidAssetProvider, OfflineServer, and
 * ScreenshotHelper, plus this test, with org.json on the classpath; then run
 * MailRegressionTest.
 */
public final class MailRegressionTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static JSONObject mail(int mailId, int kind, int id, int amount, int targetId) {
        JSONObject mail = new JSONObject();
        mail.put("mail_id", mailId);
        mail.put("limit_time", 123456L);
        mail.put("message_type", 7);
        mail.put("title", "t");
        mail.put("message", "m");
        mail.put("item_kind", kind);
        mail.put("item_id", id);
        mail.put("item_amount", amount);
        mail.put("item_target_id", targetId);
        mail.put("is_read", false);
        mail.put("has_item", true);
        return mail;
    }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("tomotoru-mail-regression").toFile();
        JsonStore store = new JsonStore(dir);
        String uid = "mail-regression";

        // Default user already contains one costume (109001), one character (id 1,
        // motions 5/9/10), and two furnitures (ids 8401 uid 1, 1703 uid 2).
        JSONObject user = UserData.createDefaultUser(uid, false);
        JSONArray mails = new JSONArray();
        // 1: GM +120
        mails.put(mail(1, 3, 0, 120, 0));
        // 2: FREERM +50
        mails.put(mail(2, 2, 0, 50, 0));
        // 3: ITEM id 27 amount 12
        mails.put(mail(3, 8, 27, 12, 0));
        // 4: COSTUME id 108002 (ensure)
        mails.put(mail(4, 4, 108002, 1, 0));
        // 5: FURNITURE id 5000 room target 3
        mails.put(mail(5, 5, 5000, 1, 3));
        // 6: MOTION id 77 on character target 1
        mails.put(mail(6, 9, 77, 1, 1));
        // 7: HEALTH +30 on costume target 109001
        mails.put(mail(7, 10, 0, 30, 109001));
        // 8: COSTUME_EXP +100 on costume target 109001
        mails.put(mail(8, 11, 0, 100, 109001));
        // 9: FURNITURE_EXP +25 on furniture UID 1
        mails.put(mail(9, 12, 0, 25, 1));
        user.put("mails", mails);
        store.save(uid, user);

        // ---------- Individual claims, credit exactly once ----------
        int[] gmBeforeAfter = null;
        for (int i = 0; i < mails.length(); i++) {
            JSONObject m = mails.optJSONObject(i);
            int mailId = m.optInt("mail_id");
            JSONObject claimed = CommandHandlers.handleMain(store,
                    CommandHandlers.MAIN_CMD_RECEIVE_MAIL_ITEM, mailId, uid, false);
            String expected = "[" + mailId + "," + m.optInt("item_kind") + ","
                    + m.optInt("item_id") + "," + m.optInt("item_amount") + ","
                    + m.optInt("item_target_id") + "]";
            if (m.optInt("item_kind") == 5) {
                expected = "[" + store.load(uid).getJSONArray("mails").getJSONObject(i)
                        .optInt("_furniture_reward_uid") + ",5," + m.optInt("item_id") + ","
                        + m.optInt("item_amount") + "," + m.optInt("item_target_id") + "]";
            }
            check(expected.equals(claimed.getString("reward")),
                    "claim " + mailId + " must return the stored reward tuple");
        }

        // Second claim round must not pay again (has_item already false).
        for (int i = 0; i < mails.length(); i++) {
            int mailId = mails.optJSONObject(i).optInt("mail_id");
            JSONObject repeated = CommandHandlers.handleMain(store,
                    CommandHandlers.MAIN_CMD_RECEIVE_MAIL_ITEM, mailId, uid, false);
            JSONObject m = mails.optJSONObject(i);
            String expected = "[" + mailId + "," + m.optInt("item_kind") + ","
                    + m.optInt("item_id") + "," + m.optInt("item_amount") + ","
                    + m.optInt("item_target_id") + "]";
            if (m.optInt("item_kind") == 5) {
                expected = "[" + store.load(uid).getJSONArray("mails").getJSONObject(i)
                        .optInt("_furniture_reward_uid") + ",5," + m.optInt("item_id") + ","
                        + m.optInt("item_amount") + "," + m.optInt("item_target_id") + "]";
            }
            check(expected.equals(repeated.getString("reward")),
                    "recent repeat claim " + mailId + " must replay without paying twice");
        }

        JsonStore replayStore = new JsonStore(dir);
        JSONObject replayed = CommandHandlers.handleMain(replayStore,
                CommandHandlers.MAIN_CMD_RECEIVE_MAIL_ITEM, 1, uid, false);
        check("[1,3,0,120,0]".equals(replayed.getString("reward")),
                "recent individual retry must return the tuple after reload");
        check(replayStore.load(uid).optInt("gmoney", 0) == 5000 + 120,
                "recent individual retry must not credit again");
        JSONObject listed = CommandHandlers.handleMain(replayStore,
                CommandHandlers.MAIN_CMD_RECEIVE_NEW_MAIL, null, uid, false);
        JSONObject listedMail = listed.getJSONArray("mails").getJSONObject(0);
        check(!listedMail.has("claimed_at") && listedMail.has("mail_id")
                        && listedMail.has("item_amount") && !listedMail.optBoolean("has_item", true)
                        && !listedMail.has("_furniture_reward_uid"),
                "mail listing must omit internal metadata and preserve normal fields");

        // ---------- Verify exact credit ----------
        user = store.load(uid);
        check(user.optInt("gmoney", 0) == 5000 + 120, "gmoney must be credited once");
        check(user.optInt("freerm", 0) == 100 + 50, "freerm must be credited once");

        JSONObject items = user.optJSONObject("items");
        check(items != null && items.optInt("27", 0) == 12, "item 27 must be credited once");

        boolean costumeFound = false;
        JSONArray costumes = user.optJSONArray("costumes");
        if (costumes != null) {
            for (int i = 0; i < costumes.length(); i++) {
                JSONObject c = costumes.optJSONObject(i);
                if (c != null && c.optInt("id", -1) == 108002) costumeFound = true;
            }
        }
        check(costumeFound, "costume 108002 must be ensured once");

        boolean furnitureFound = false;
        JSONArray furnitures = user.optJSONArray("furnitures");
        int newFurnitureUid = -1;
        if (furnitures != null) {
            for (int i = 0; i < furnitures.length(); i++) {
                JSONObject f = furnitures.optJSONObject(i);
                if (f != null && f.optInt("furniture_id", -1) == 5000) {
                    furnitureFound = true;
                    newFurnitureUid = f.optInt("uid", -1);
                    check(f.optInt("room_id", -1) == 3, "furniture room target must be 3");
                    break;
                }
            }
        }
        check(furnitureFound, "furniture 5000 must be added once with new uid");
        JSONObject furnitureMail = user.getJSONArray("mails").getJSONObject(4);
        check(newFurnitureUid != 5
                        && furnitureMail.optInt("_furniture_reward_uid", -1) == newFurnitureUid,
                "mail ID must be separate from the persisted furniture instance UID");
        boolean furnitureExpCredited = false;
        if (furnitures != null) {
            for (int i = 0; i < furnitures.length(); i++) {
                JSONObject f = furnitures.optJSONObject(i);
                if (f != null && f.optInt("uid", -1) == 1) {
                    check(f.optInt("exp", 0) == 25, "furniture exp must target uid 1 once");
                    furnitureExpCredited = true;
                }
            }
        }
        check(furnitureExpCredited, "furniture exp target uid must exist");

        boolean motionFound = false;
        JSONArray characters = user.optJSONArray("characters");
        if (characters != null) {
            for (int i = 0; i < characters.length(); i++) {
                JSONObject ch = characters.optJSONObject(i);
                if (ch != null && ch.optInt("id", -1) == 1) {
                    JSONArray motions = ch.optJSONArray("motions");
                    if (motions != null) {
                        for (int j = 0; j < motions.length(); j++) {
                            if (motions.optInt(j) == 77) motionFound = true;
                        }
                    }
                }
            }
        }
        check(motionFound, "motion 77 must be added to character 1 once");

        JSONObject costume109001 = null;
        if (costumes != null) {
            for (int i = 0; i < costumes.length(); i++) {
                JSONObject c = costumes.optJSONObject(i);
                if (c != null && c.optInt("id", -1) == 109001) costume109001 = c;
            }
        }
        check(costume109001 != null, "costume 109001 must exist");
        int maxHealth = maxCostumeHealth(costume109001);
        check(costume109001.optInt("health", 0) == Math.min(2 + 30, maxHealth),
                "health must be credited once (capped at max)");
        check(costume109001.optInt("exp", 0) == 100, "costume exp must be credited once");

        // ---------- Persistence across reload (new JsonStore over same dir) ----------
        JsonStore store2 = new JsonStore(dir);
        JSONObject reloaded = store2.load(uid);
        check(reloaded != null, "userdata must persist to disk");
        check(reloaded.optInt("gmoney", 0) == 5000 + 120, "gmoney must persist across reload");
        check(reloaded.optInt("freerm", 0) == 100 + 50, "freerm must persist across reload");
        JSONObject reItems = reloaded.optJSONObject("items");
        check(reItems != null && reItems.optInt("27", 0) == 12, "item 27 must persist across reload");
        JSONArray reFurnitures = reloaded.optJSONArray("furnitures");
        boolean reFurnitureFound = false;
        if (reFurnitures != null) {
            for (int i = 0; i < reFurnitures.length(); i++) {
                JSONObject f = reFurnitures.optJSONObject(i);
                if (f != null && f.optInt("furniture_id", -1) == 5000
                        && f.optInt("uid", -1) == newFurnitureUid) {
                    reFurnitureFound = true;
                    break;
                }
            }
        }
        check(reFurnitureFound, "furniture 5000 with same uid must persist across reload");
        JSONObject furnitureReplay = CommandHandlers.handleMain(store2,
                CommandHandlers.MAIN_CMD_RECEIVE_MAIL_ITEM, 5, uid, false);
        check(("[" + newFurnitureUid + ",5,5000,1,3]")
                        .equals(furnitureReplay.getString("reward")),
                "individual furniture replay must preserve its instance UID after reload");
        check(!CommandHandlers.handleMain(store2, CommandHandlers.MAIN_CMD_RECEIVE_NEW_MAIL,
                null, uid, false).getJSONArray("mails").getJSONObject(4)
                .has("_furniture_reward_uid"), "internal furniture UID must not be listed");
        JSONArray reMails = reloaded.optJSONArray("mails");
        boolean allConsumed = true;
        if (reMails != null) {
            for (int i = 0; i < reMails.length(); i++) {
                JSONObject m = reMails.optJSONObject(i);
                if (m != null && m.optBoolean("has_item", true)) allConsumed = false;
            }
        }
        check(allConsumed, "all mails must be marked consumed across reload");

        // ---------- Batch reception (RECEIVE_ALL_MAIL_ITEM) ----------
        // Fresh user with 3 consumable mails; claim all at once.
        String uid2 = "mail-batch";
        JSONObject user2 = UserData.createDefaultUser(uid2, false);
        JSONArray mails2 = new JSONArray();
        mails2.put(mail(21, 3, 0, 77, 0));   // GM +77
        mails2.put(mail(22, 2, 0, 33, 0));   // FREERM +33
        mails2.put(mail(23, 8, 5, 9, 0));    // ITEM id 5 amount 9
        mails2.put(mail(26, 5, 5001, 1, 3)); // FURNITURE, distinct ID and room target
        JSONObject expired = mail(24, 3, 0, 99, 0);
        expired.put("has_item", false);
        expired.put("claimed_at", UserData.gameServerTime() - 600L);
        mails2.put(expired);
        JSONObject legacy = mail(25, 3, 0, 88, 0);
        legacy.put("has_item", false);
        mails2.put(legacy);
        user2.put("mails", mails2);
        store.save(uid2, user2);

        JSONObject params = new JSONObject();
        params.put("start_idx", 0);
        params.put("end_idx", 3);
        JSONObject batch = CommandHandlers.handleMain(store,
                CommandHandlers.MAIN_CMD_RECEIVE_ALL_MAIL_ITEM, params, uid2, false);
        JSONArray rewards = batch.getJSONArray("rewards");
        check(rewards.length() == 4, "batch must return 4 rewards");

        user2 = store.load(uid2);
        check(user2.optInt("gmoney", 0) == 5000 + 77, "batch gmoney credited");
        check(user2.optInt("freerm", 0) == 100 + 33, "batch freerm credited");
        JSONObject bItems = user2.optJSONObject("items");
        check(bItems != null && bItems.optInt("5", 0) == 9, "batch item 5 credited");
        int batchFurnitureUid = user2.getJSONArray("mails").getJSONObject(3)
                .optInt("_furniture_reward_uid", -1);
        check(("[" + batchFurnitureUid + ",5,5001,1,3,3]")
                        .equals(rewards.getString(3)),
                "batch furniture tuple must use allocated UID and separate mail index");

        // Second batch claim must not re-credit.
        JSONObject batch2 = CommandHandlers.handleMain(store,
                CommandHandlers.MAIN_CMD_RECEIVE_ALL_MAIL_ITEM, params, uid2, false);
        JSONArray replayRewards = batch2.getJSONArray("rewards");
        check(replayRewards.length() == 4, "recent batch retry must replay all tuples");
        check("[21,3,0,77,0,0]".equals(replayRewards.getString(0))
                        && "[22,2,0,33,0,1]".equals(replayRewards.getString(1))
                        && "[23,8,5,9,0,2]".equals(replayRewards.getString(2))
                        && ("[" + batchFurnitureUid + ",5,5001,1,3,3]")
                                .equals(replayRewards.getString(3)),
                "batch retry must preserve wire tuple and current index");
        user2 = store.load(uid2);
        check(user2.optInt("gmoney", 0) == 5000 + 77
                        && user2.optInt("freerm", 0) == 100 + 33
                        && user2.optJSONObject("items").optInt("5", 0) == 9,
                "batch retry must not credit again");
        JSONObject oldParams = new JSONObject();
        oldParams.put("start_idx", 4);
        oldParams.put("end_idx", 5);
        check(CommandHandlers.handleMain(store, CommandHandlers.MAIN_CMD_RECEIVE_ALL_MAIL_ITEM,
                oldParams, uid2, false).getJSONArray("rewards").length() == 0,
                "expired and legacy claims must not replay");

        for (File file : dir.listFiles()) Files.deleteIfExists(file.toPath());
        Files.deleteIfExists(dir.toPath());
        System.out.println("MailRegressionTest passed");
    }

    private static int maxCostumeHealth(JSONObject costume) {
        int costumeId = costume.optInt("id", -1);
        int table;
        if (costumeId >= 202001 && costumeId <= 207107) table = 1;
        else table = 0;
        int[][] health = {
            {2, 3, 4, 10, 50, 100, 150, 200, 230, 250, 270, 290, 310, 340, 370, 410, 450, 500, 550, 600},
            {10, 15, 20, 40, 70, 110, 160, 200, 230, 250, 270, 290, 310, 340, 370, 410, 450, 500, 550, 600}
        };
        int level = Math.max(1, Math.min(20, costume.optInt("level", 1)));
        return health[table][level - 1];
    }
}

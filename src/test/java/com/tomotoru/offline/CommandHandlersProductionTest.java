package com.tomotoru.offline;

import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONArray;
import org.json.JSONObject;

/** JVM regression coverage for persisted furniture production commands unified on furniture.product. */
public final class CommandHandlersProductionTest {
    private static final String UID = "production-regression";

    private CommandHandlersProductionTest() {}

    private static JSONObject command(JsonStore store, int cmd, Object params) throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, UID, false);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static JSONObject furnitureByUid(JSONObject ud, int uid) {
        JSONArray furnitures = ud.getJSONArray("furnitures");
        for (int i = 0; i < furnitures.length(); i++) {
            JSONObject f = furnitures.getJSONObject(i);
            if (f.optInt("uid") == uid) return f;
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        Path saves = Files.createTempDirectory("tomotoru-production-test");
        JsonStore store = new JsonStore(saves.toFile());
        JSONObject start = new JSONObject();
        start.put("uid", 1);
        start.put("costumeIds", new JSONArray().put(109001));
        start.put("roomIndex", 0);

        JSONObject started = command(store, CommandHandlers.MAIN_CMD_PRODUCT_START, start);
        check(started.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED, "valid start succeeds");
        check(started.optInt("product_time") == 300, "catalog production time is returned");
        check("[0,1,2,3]".equals(started.optString("reward_states")),
                "initial state order matches FurnitureProductData");
        JSONObject persistedProduct = furnitureByUid(store.load(UID), 1).getJSONObject("product");
        check(persistedProduct.get("reward_states") instanceof JSONArray
                        && persistedProduct.get("costume_id_list") instanceof JSONArray,
                "reward_states and costume_id_list are stored as JSONArrays on furniture.product");

        JSONObject update = command(store, CommandHandlers.MAIN_CMD_PRODUCT_UPDATE, null);
        JSONArray products = update.optJSONArray("production_list");
        check(products != null && products.length() == 1, "start is persisted and listed");
        JSONObject product = products.optJSONObject(0);
        check(product.optInt("id") == 1, "8401 maps to production setting 1");
        check(product.optInt("type") == 1, "production type matches client enum");
        check("[109001]".equals(product.optString("costume_id_list"))
                        && "[0,1,2,3]".equals(product.optString("reward_states")),
                "PRODUCT_UPDATE returns JSON-encoded costume_id_list and reward_states strings");

        JSONObject levelupUser = store.load(UID);
        JSONObject levelupFurniture = levelupUser.getJSONArray("furnitures").getJSONObject(1);
        levelupFurniture.put("exp", 4);
        store.save(UID, levelupUser);
        int gmBeforeLevelup = store.load(UID).optInt("gmoney");
        JSONObject levelupParams = new JSONObject().put("uid", 2);
        JSONObject levelupStart = command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_START,
                levelupParams);
        check(levelupStart.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED
                        && levelupStart.optInt("product_time") == 60
                        && "[]".equals(levelupStart.optString("reward_states")),
                "level 1 upgrade uses table 1 timing and the Squirrel response fields");
        JSONObject persistedLevelup = furnitureByUid(store.load(UID), 2).getJSONObject("product");
        check(persistedLevelup.optInt("type") == 2 && persistedLevelup.optInt("id") == 1
                        && persistedLevelup.optInt("level_expected") == 1,
                "level-up is persisted on furniture.product at wire id 1");
        check(store.load(UID).optInt("gmoney") == gmBeforeLevelup
                        && store.load(UID).getJSONArray("furnitures").getJSONObject(1)
                                .optInt("level") == 1,
                "starting an upgrade neither charges nor changes level");
        JSONObject earlyLevelup = command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_COMPLETE,
                levelupParams);
        check(earlyLevelup.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "level-up cannot complete before its table duration");

        levelupUser = store.load(UID);
        persistedLevelup = furnitureByUid(levelupUser, 2).getJSONObject("product");
        persistedLevelup.put("start_time", UserData.gameServerTime() - 61L);
        levelupUser.put("gmoney", 0);
        store.save(UID, levelupUser);
        JSONObject afterReload = command(store, CommandHandlers.MAIN_CMD_PRODUCT_UPDATE, new JSONObject());
        JSONObject listedUpgrade = afterReload.getJSONArray("production_list").getJSONObject(1);
        check(listedUpgrade.getInt("state") == 2
                        && new JSONArray(listedUpgrade.getString("costume_id_list")).length() == 0,
                "reconnect lists an upgrade with the data the client decodes");
        check(command(store, CommandHandlers.MAIN_CMD_PRODUCT_COMPLETE, levelupParams).optInt("ret")
                        != CommandHandlers.RESPONSE_SUCCEED,
                "the standard production claim cannot remove an upgrade");
        JSONObject brokeLevelup = command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_COMPLETE,
                levelupParams);
        check(brokeLevelup.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED
                        && store.load(UID).getJSONArray("furnitures").getJSONObject(1)
                                .optInt("level") == 1,
                "upgrade with insufficient completion funds leaves level and job intact");
        levelupUser = store.load(UID);
        levelupUser.put("gmoney", gmBeforeLevelup);
        store.save(UID, levelupUser);
        JSONObject levelupComplete = command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_COMPLETE,
                levelupParams);
        check(levelupComplete.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED
                        && !levelupComplete.has("reward"),
                "completed level-up has no unsupported reward tuple");
        levelupFurniture = store.load(UID).getJSONArray("furnitures").getJSONObject(1);
        check(levelupFurniture.optInt("level") == 2 && levelupFurniture.optInt("exp") == 0
                        && !levelupFurniture.has("product")
                        && store.load(UID).optInt("gmoney") == gmBeforeLevelup - 1,
                "level-up completion charges GM, clears product, and consumes required furniture exp");
        check(command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_COMPLETE, levelupParams).optInt("ret")
                        != CommandHandlers.RESPONSE_SUCCEED && store.load(UID).optInt("gmoney") == gmBeforeLevelup - 1,
                "an upgrade can only charge once");
        levelupUser = store.load(UID);
        levelupUser.getJSONArray("furnitures").getJSONObject(1).put("exp", 4);
        store.save(UID, levelupUser);
        JSONObject secondLevelStart = command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_START,
                levelupParams);
        check(secondLevelStart.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED
                        && secondLevelStart.optInt("product_time") == 60,
                "level 2 uses its own table entry");
        levelupUser = store.load(UID);
        persistedLevelup = furnitureByUid(levelupUser, 2).getJSONObject("product");
        check(persistedLevelup.optInt("level_expected") == 2, "level 2 persists the expected level");
        command(store, CommandHandlers.MAIN_CMD_PRODUCT_CANCEL, levelupParams);
        levelupUser = store.load(UID);
        levelupFurniture = levelupUser.getJSONArray("furnitures").getJSONObject(1);
        levelupFurniture.put("level", 3).put("exp", 6);
        store.save(UID, levelupUser);
        JSONObject thirdLevelStart = command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_START,
                levelupParams);
        check(thirdLevelStart.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED
                        && thirdLevelStart.optInt("product_time") == 180,
                "level 3 uses its distinct table duration");
        levelupUser = store.load(UID);
        persistedLevelup = furnitureByUid(levelupUser, 2).getJSONObject("product");
        persistedLevelup.put("start_time", UserData.gameServerTime() - 181L);
        store.save(UID, levelupUser);
        check(command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_COMPLETE, levelupParams).optInt("ret")
                        == CommandHandlers.RESPONSE_SUCCEED && store.load(UID).optInt("gmoney") == gmBeforeLevelup - 6,
                "level 3 charges its distinct table GM cost");

        JSONObject extraFurnitureUser = store.load(UID);
        extraFurnitureUser.getJSONArray("costumes").put(UserData.makeCostume(108002));
        extraFurnitureUser.getJSONArray("furnitures")
                .put(new JSONObject().put("uid", 200).put("furniture_id", 104)
                        .put("product_type", 0).put("room_id", 1));
        store.save(UID, extraFurnitureUser);
        // Starting with busy costume (109001 already on uid 1) or unowned costume (999999) fails.
        check(command(store, CommandHandlers.MAIN_CMD_PRODUCT_START,
                new JSONObject().put("uid", 200).put("costumeIds", new JSONArray().put(109001)))
                .optInt("ret") != CommandHandlers.RESPONSE_SUCCEED, "busy costume rejected");
        check(command(store, CommandHandlers.MAIN_CMD_PRODUCT_START,
                new JSONObject().put("uid", 200).put("costumeIds", new JSONArray().put(999999)))
                .optInt("ret") != CommandHandlers.RESPONSE_SUCCEED, "unowned costume rejected");

        JSONObject levelFourStart = command(store, CommandHandlers.MAIN_CMD_PRODUCT_START,
                new JSONObject().put("uid", 200).put("costumeIds", new JSONArray().put(108002))
                        .put("roomIndex", 0));
        check(levelFourStart.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "furniture catalog entry with production_id 4 starts with owned non-busy costume");
        JSONObject levelFour = furnitureByUid(store.load(UID), 200).getJSONObject("product");
        check(levelFour.optInt("id") == 4, "furniture ID resolves to setting 4");

        JSONObject tooEarly = command(store, CommandHandlers.MAIN_CMD_PRODUCT_COMPLETE,
                new JSONObject().put("uid", 1));
        check(tooEarly.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "production cannot be claimed before catalog duration");

        JSONObject duplicate = command(store, CommandHandlers.MAIN_CMD_PRODUCT_START, start);
        check(duplicate.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "duplicate start is rejected");

        JSONObject invalidFurniture = new JSONObject(start.toString()).put("uid", 2);
        JSONObject invalid = command(store, CommandHandlers.MAIN_CMD_PRODUCT_START, invalidFurniture);
        check(invalid.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "furniture without production catalog is rejected");

        JSONObject persisted = store.load(UID);
        furnitureByUid(persisted, 1).getJSONObject("product")
                .put("start_time", UserData.gameServerTime() - 301L);
        store.save(UID, persisted);

        JSONObject finishParams = new JSONObject();
        finishParams.put("uids", new JSONArray().put(1));
        finishParams.put("pool_taps", new JSONArray().put(4));
        JSONObject finished = command(store, CommandHandlers.MAIN_CMD_PRODUCT_FINISH, finishParams);
        check(finished.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "completed production can be batch-finished");
        check(furnitureByUid(store.load(UID), 1).getJSONObject("product").optInt("state") == 3,
                "finish persists the finished state");

        int gmBeforeClaim = store.load(UID).optInt("gmoney");
        JSONObject completed = command(store, CommandHandlers.MAIN_CMD_PRODUCT_COMPLETE,
                new JSONObject().put("uid", 1));
        check(completed.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "completed production can be claimed");
        JSONArray rewardArr = completed.optJSONArray("reward");
        check(rewardArr != null && rewardArr.length() == 2
                        && "[3,0,50,0]".equals(rewardArr.getString(0))
                        && "[12,0,10,1]".equals(rewardArr.getString(1)),
                "PRODUCT_COMPLETE returns GM (+50) and furniture EXP (+10) rewards");
        JSONObject afterClaimUser = store.load(UID);
        check(!furnitureByUid(afterClaimUser, 1).has("product")
                        && furnitureByUid(afterClaimUser, 1).optInt("exp") == 10
                        && afterClaimUser.optInt("gmoney") == gmBeforeClaim + 50,
                "claim clears furniture.product and grants EXP & GM");

        JSONObject duplicateClaim = command(store, CommandHandlers.MAIN_CMD_PRODUCT_COMPLETE,
                new JSONObject().put("uid", 1));
        check(duplicateClaim.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "repeated claim cannot duplicate rewards");

        // Advance uid 200 to state 1 before tapping (start + 5s) and verify PRODUCT_TAP + REWARDSTATE_CHANGE
        JSONObject tapPrep = store.load(UID);
        furnitureByUid(tapPrep, 200).getJSONObject("product")
                .put("start_time", UserData.gameServerTime() - 6L);
        store.save(UID, tapPrep);
        JSONObject advanceTo1 = command(store, CommandHandlers.MAIN_CMD_PRODUCT_REWARDSTATE_CHANGE,
                new JSONObject().put("uids", new JSONArray().put(200))
                        .put("new_reward_states", new JSONArray().put(1)));
        check(advanceTo1.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED
                        && advanceTo1.isNull("finished_uids"),
                "advancing 0->1 succeeds and finished_uids is null");

        int gmBeforeTap = store.load(UID).optInt("gmoney");
        JSONObject productTap = command(store, CommandHandlers.MAIN_CMD_PRODUCT_TAP,
                new JSONObject().put("uid", 200));
        JSONObject afterTapUser = store.load(UID);
        check(productTap.optInt("add_gm") == 20
                        && afterTapUser.optInt("gmoney") == gmBeforeTap + 20
                        && furnitureByUid(afterTapUser, 200).getJSONObject("product").optInt("tapped_num") == 1
                        && furnitureByUid(afterTapUser, 200).getJSONObject("product").optInt("pool_tap_num") == 1,
                "PRODUCT_TAP increments tapped_num/pool_tap_num and pays 20 GM");

        // Advance 1->2->3 cleanly when time elapses
        JSONObject finish200 = store.load(UID);
        furnitureByUid(finish200, 200).getJSONObject("product")
                .put("start_time", UserData.gameServerTime() - 301L);
        store.save(UID, finish200);
        check(command(store, CommandHandlers.MAIN_CMD_PRODUCT_REWARDSTATE_CHANGE,
                new JSONObject().put("uids", new JSONArray().put(200))
                        .put("new_reward_states", new JSONArray().put(2)))
                .isNull("finished_uids"), "advancing 1->2 keeps finished_uids null");
        JSONObject advanceTo3 = command(store, CommandHandlers.MAIN_CMD_PRODUCT_REWARDSTATE_CHANGE,
                new JSONObject().put("uids", new JSONArray().put(200))
                        .put("new_reward_states", new JSONArray().put(3)));
        check("[200]".equals(advanceTo3.optString("finished_uids"))
                        && furnitureByUid(store.load(UID), 200).getJSONObject("product").optInt("state") == 3,
                "advancing 2->3 returns finished_uids as a JSON string and sets state = 3");

        int gmBeforePool = store.load(UID).optInt("gmoney");
        JSONObject poolUser = store.load(UID);
        JSONArray furniture = poolUser.getJSONArray("furnitures");
        furniture.put(new JSONObject().put("uid", 201).put("furniture_id", 104));
        furniture.put(new JSONObject().put("uid", 202).put("furniture_id", 105));
        furniture.put(new JSONObject().put("uid", 203).put("furniture_id", 107));
        furniture.put(new JSONObject().put("uid", 204).put("furniture_id", 10801)
                .put("room_id", 1)); // Owned by this room, but not placed in a layout.
        furniture.put(new JSONObject().put("uid", 205).put("furniture_id", 10805)
                .put("room_id", 1)); // Another unplaced property.
        furniture.put(new JSONObject().put("uid", 206).put("furniture_id", 100004)
                .put("room_id", 1)); // Purin's FurnitureSetting base_tap_gm override is zero.
        furniture.put(new JSONObject().put("uid", 207).put("furniture_id", 10901)
                .put("room_id", 2)); // Furniture assigned to a different room is excluded.
        JSONArray layouts = poolUser.getJSONArray("room_edits").getJSONObject(0)
                .getJSONArray("layouts");
        layouts.put(new JSONArray().put(201));
        layouts.put(new JSONArray().put(202));
        layouts.put(new JSONArray().put(203));
        store.save(UID, poolUser);
        JSONObject poolParams = new JSONObject()
                .put("furniture_uids", new JSONArray().put(-1))
                .put("tap_nums", new JSONArray().put(3));
        JSONObject pool = command(store, CommandHandlers.MAIN_CMD_ADD_POOL_HAPINESS, poolParams);
        check(pool.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "pool endpoint matches the online standard response");
        check(store.load(UID).optInt("gmoney") == gmBeforePool + 9,
                "pool payout counts unplaced first-room inventory, excludes other room and zero-base Purin");

        JSONObject overflowUser = store.load(UID);
        overflowUser.put("gmoney", Integer.MAX_VALUE);
        overflowUser.getJSONArray("room_edits").getJSONObject(0).put("gmoney", Integer.MAX_VALUE);
        store.save(UID, overflowUser);
        JSONObject tooLargePool = command(store, CommandHandlers.MAIN_CMD_ADD_POOL_HAPINESS,
                new JSONObject().put("furniture_uids", new JSONArray().put(-1))
                        .put("tap_nums", new JSONArray().put(Integer.MAX_VALUE)));
        check(tooLargePool.optInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS
                        && store.load(UID).optInt("gmoney") == Integer.MAX_VALUE,
                "pool payout overflow is rejected without changing balances");

        JSONObject cancelStart = command(store, CommandHandlers.MAIN_CMD_PRODUCT_START, start);
        check(cancelStart.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED, "job can restart");
        JSONObject cancelled = command(store, CommandHandlers.MAIN_CMD_PRODUCT_CANCEL,
                new JSONObject().put("uid", 1));
        check(cancelled.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED
                        && cancelled.optInt("uid") == 1,
                "cancel response includes the producer uid");
        command(store, CommandHandlers.MAIN_CMD_PRODUCT_CANCEL, new JSONObject().put("uid", 200));
        check(!furnitureByUid(store.load(UID), 1).has("product")
                        && !furnitureByUid(store.load(UID), 200).has("product"),
                "cancel removes furniture.product");

        System.out.println("CommandHandlersProductionTest: PASS");
    }
}

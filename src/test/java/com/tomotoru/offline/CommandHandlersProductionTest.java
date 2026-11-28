package com.tomotoru.offline;

import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONArray;
import org.json.JSONObject;

/** JVM regression coverage for persisted furniture production commands. */
public final class CommandHandlersProductionTest {
    private static final String UID = "production-regression";

    private CommandHandlersProductionTest() {}

    private static JSONObject command(JsonStore store, int cmd, Object params) throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, UID, false);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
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

        JSONObject update = command(store, CommandHandlers.MAIN_CMD_PRODUCT_UPDATE, null);
        JSONArray products = update.optJSONArray("production_list");
        check(products != null && products.length() == 1, "start is persisted and listed");
        JSONObject product = products.optJSONObject(0);
        check(product.optInt("id") == 1, "8401 maps to production setting 1");
        check(product.optInt("type") == 1, "production type matches client enum");
        check("[10]".equals(product.optString("wait_taps")), "setting 1 wait taps");
        check("[30]".equals(product.optString("tap_nums")), "setting 1 tap count");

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
        JSONObject persistedLevelup = store.load(UID).getJSONArray("production_list").getJSONObject(1);
        check(persistedLevelup.optInt("type") == 2 && persistedLevelup.optInt("id") == 1
                        && persistedLevelup.optInt("level") == 1,
                "level-up is persisted separately from regular production at wire id 1");
        check(store.load(UID).optInt("gmoney") == gmBeforeLevelup
                        && store.load(UID).getJSONArray("furnitures").getJSONObject(1)
                                .optInt("level") == 1,
                "starting an upgrade neither charges nor changes level");
        JSONObject earlyLevelup = command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_COMPLETE,
                levelupParams);
        check(earlyLevelup.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "level-up cannot complete before its table duration");

        levelupUser = store.load(UID);
        persistedLevelup = levelupUser.getJSONArray("production_list").getJSONObject(1);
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
                        && store.load(UID).optInt("gmoney") == gmBeforeLevelup - 1,
                "level-up completion charges GM and consumes the level's required furniture exp");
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
        persistedLevelup = levelupUser.getJSONArray("production_list")
                .getJSONObject(levelupUser.getJSONArray("production_list").length() - 1);
        check(persistedLevelup.optInt("level") == 2, "level 2 persists the expected level");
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
        persistedLevelup = levelupUser.getJSONArray("production_list")
                .getJSONObject(levelupUser.getJSONArray("production_list").length() - 1);
        persistedLevelup.put("start_time", UserData.gameServerTime() - 181L);
        store.save(UID, levelupUser);
        check(command(store, CommandHandlers.MAIN_CMD_PRODUCT_LEVELUP_COMPLETE, levelupParams).optInt("ret")
                        == CommandHandlers.RESPONSE_SUCCEED && store.load(UID).optInt("gmoney") == gmBeforeLevelup - 6,
                "level 3 charges its distinct table GM cost");

        JSONObject extraFurnitureUser = store.load(UID);
        extraFurnitureUser.getJSONArray("furnitures")
                .put(new JSONObject().put("uid", 200).put("furniture_id", 104)
                        .put("product_type", 0).put("room_id", 1));
        store.save(UID, extraFurnitureUser);
        JSONObject levelFourStart = command(store, CommandHandlers.MAIN_CMD_PRODUCT_START,
                new JSONObject().put("uid", 200).put("costumeIds", new JSONArray())
                        .put("roomIndex", 0));
        check(levelFourStart.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "furniture catalog entry with production_id 4 starts");
        JSONObject levelFour = command(store, CommandHandlers.MAIN_CMD_PRODUCT_UPDATE, null)
                .getJSONArray("production_list").getJSONObject(1);
        check(levelFour.optInt("id") == 4, "furniture ID resolves to setting 4");
        check("[20,40,60]".equals(levelFour.optString("wait_taps")),
                "setting 4 uses its own wait-tap table");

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
        product = persisted.getJSONArray("production_list").getJSONObject(0);
        product.put("start_time", UserData.gameServerTime() - 301L);
        store.save(UID, persisted);

        JSONObject finishParams = new JSONObject();
        finishParams.put("uids", new JSONArray().put(1));
        finishParams.put("pool_taps", new JSONArray().put(4));
        JSONObject finished = command(store, CommandHandlers.MAIN_CMD_PRODUCT_FINISH, finishParams);
        check(finished.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "completed production can be batch-finished");
        check(store.load(UID).getJSONArray("production_list").getJSONObject(0).optInt("state") == 3,
                "finish persists the finished state");

        JSONObject completed = command(store, CommandHandlers.MAIN_CMD_PRODUCT_COMPLETE,
                new JSONObject().put("uid", 1));
        check(completed.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "completed production can be claimed");
        check(completed.optJSONArray("reward") != null
                        && completed.optJSONArray("reward").length() == 0,
                "release client/catalog provide no final item-payout table; claim remains empty");
        JSONArray afterClaim = store.load(UID).getJSONArray("production_list");
        check(afterClaim.length() == 1 && afterClaim.getJSONObject(0).optInt("uid") == 200,
                "claim removes only the claimed job atomically");

        JSONObject duplicateClaim = command(store, CommandHandlers.MAIN_CMD_PRODUCT_COMPLETE,
                new JSONObject().put("uid", 1));
        check(duplicateClaim.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "repeated claim cannot duplicate rewards");

        JSONObject beforeTap = store.load(UID);
        int gmBeforeTap = beforeTap.optInt("gmoney");
        JSONObject productTap = command(store, CommandHandlers.MAIN_CMD_PRODUCT_TAP,
                new JSONObject().put("uid", 200));
        check(productTap.optInt("add_gm") == 0
                        && store.load(UID).optInt("gmoney") == gmBeforeTap,
                "product tap has no unsupported payout");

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
        layouts.put(new JSONArray().put(1));
        layouts.put(new JSONArray().put(2));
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
        check(store.load(UID).optInt("gmoney") == gmBeforeTap + 9,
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
        check(store.load(UID).getJSONArray("production_list").length() == 0,
                "cancel removes the persisted job");

        System.out.println("CommandHandlersProductionTest: PASS");
    }
}

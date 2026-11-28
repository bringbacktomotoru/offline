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
                "catalog has no item reward entries; claim remains empty");
        JSONArray afterClaim = store.load(UID).getJSONArray("production_list");
        check(afterClaim.length() == 1 && afterClaim.getJSONObject(0).optInt("uid") == 200,
                "claim removes only the claimed job atomically");

        JSONObject duplicateClaim = command(store, CommandHandlers.MAIN_CMD_PRODUCT_COMPLETE,
                new JSONObject().put("uid", 1));
        check(duplicateClaim.optInt("ret") != CommandHandlers.RESPONSE_SUCCEED,
                "repeated claim cannot duplicate rewards");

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

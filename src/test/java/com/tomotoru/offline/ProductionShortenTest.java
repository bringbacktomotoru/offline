package com.tomotoru.offline;

import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONArray;
import org.json.JSONObject;

/** Regression coverage for production shortening fees, RM priority, and rejection atomicity. */
public final class ProductionShortenTest {
    private ProductionShortenTest() {}

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static JsonStore storeWithProduct(String uid, long startTime, int productTime,
            int state, int freeRm, int paidRm) throws Exception {
        Path dir = Files.createTempDirectory("tomotoru-production-shorten");
        JsonStore store = new JsonStore(dir.toFile());
        JSONObject user = UserData.createDefaultUser(uid, false);
        user.put("freerm", freeRm);
        user.put("rmoney", paidRm);
        JSONObject product = new JSONObject();
        product.put("uid", 1);
        product.put("type", 1);
        product.put("id", 1);
        product.put("state", state);
        product.put("start_time", startTime);
        product.put("product_time", productTime);
        product.put("costume_id_list", new JSONArray().put(109001));
        product.put("room_index", 0);
        product.put("reward_states", new JSONArray().put(0).put(1).put(2).put(3));
        user.getJSONArray("furnitures").getJSONObject(0).put("product", product);
        store.save(uid, user);
        return store;
    }

    private static JSONObject shorten(JsonStore store, String uid, int producerUid)
            throws Exception {
        return CommandHandlers.handleMain(store, CommandHandlers.MAIN_CMD_PRODUCT_SHORTEN,
                new JSONObject().put("uid", producerUid), uid, false);
    }

    private static JSONObject storedProduct(JsonStore store, String uid) {
        return store.load(uid).getJSONArray("furnitures").getJSONObject(0).getJSONObject("product");
    }

    private static void assertUnchanged(JsonStore store, String uid, String before) {
        check(before.equals(store.load(uid).toString()), "invalid shortening must not mutate save");
    }

    public static void main(String[] args) throws Exception {
        check(CommandHandlers.productShortenCost(180, 180) == 2,
                "the exact 180-second boundary costs two RM");
        check(CommandHandlers.productShortenCost(179, 180) == 1
                        && CommandHandlers.productShortenCost(181, 180) == 2,
                "shortening cost follows floor(remaining / 180) + 1");

        String successUid = "shorten-boundary";
        long now = UserData.gameServerTime();
        JsonStore successStore = storeWithProduct(successUid, now, 181, 2, 1, 2);
        JSONObject success = shorten(successStore, successUid, 1);
        check(success.optInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "180 remaining seconds is a valid shortening request");
        check(success.optInt("cmd") == CommandHandlers.MAIN_CMD_PRODUCT_SHORTEN
                        && success.optInt("uid") == 1,
                "success response matches the wire command and producer uid");
        check(success.optInt("freerm") == 0 && success.optInt("rmoney") == 1,
                "the exact 180-second fee is 2 RM and free RM is spent first");
        JSONObject shortened = storedProduct(successStore, successUid);
        check(shortened.optInt("state") == 2
                        && shortened.optInt("product_time") == 181
                        && shortened.getJSONArray("reward_states").toString().equals("[0,1,2,3]"),
                "shortening preserves active product state and reward data");
        long newFinishTime = shortened.optLong("start_time") + shortened.optLong("product_time");
        check(newFinishTime <= success.optLong("server_time")
                        && newFinishTime >= success.optLong("server_time") - 1,
                "shortening moves the finish timestamp to request time");

        String afterSuccess = successStore.load(successUid).toString();
        JSONObject repeated = shorten(successStore, successUid, 1);
        check(repeated.optInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "repeating shortening after completion is rejected with -1");
        assertUnchanged(successStore, successUid, afterSuccess);

        String unaffordableUid = "shorten-unaffordable";
        JsonStore unaffordableStore = storeWithProduct(
                unaffordableUid, UserData.gameServerTime(), 181, 2, 0, 0);
        String beforeUnaffordable = unaffordableStore.load(unaffordableUid).toString();
        JSONObject unaffordable = shorten(unaffordableStore, unaffordableUid, 1);
        check(unaffordable.optInt("ret") == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "181 remaining seconds costs 2 RM and is rejected when unaffordable");
        assertUnchanged(unaffordableStore, unaffordableUid, beforeUnaffordable);

        String missingUid = "shorten-missing";
        JsonStore missingStore = storeWithProduct(
                missingUid, UserData.gameServerTime(), 180, 2, 10, 10);
        String beforeMissing = missingStore.load(missingUid).toString();
        check(shorten(missingStore, missingUid, 999).optInt("ret")
                        == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "missing producer is rejected");
        assertUnchanged(missingStore, missingUid, beforeMissing);

        String finishedUid = "shorten-finished";
        JsonStore finishedStore = storeWithProduct(
                finishedUid, UserData.gameServerTime(), 180, 3, 10, 10);
        String beforeFinished = finishedStore.load(finishedUid).toString();
        check(shorten(finishedStore, finishedUid, 1).optInt("ret")
                        == CommandHandlers.RESPONSE_ERROR_OTHERS,
                "finished production is rejected");
        assertUnchanged(finishedStore, finishedUid, beforeFinished);

        System.out.println("ProductionShortenTest: PASS");
    }
}

package com.tomotoru.offline;

import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONArray;
import org.json.JSONObject;

/** Regression coverage for catalog-backed furniture sales and shop purchases. */
public final class ShopGameplayTest {
    private static final String UID = "shop-regression";

    private ShopGameplayTest() {}

    private static JSONObject command(JsonStore store, int cmd, Object params) throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, UID, false);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Path saves = Files.createTempDirectory("tomotoru-shop-test");
        JsonStore store = new JsonStore(saves.toFile());
        JSONObject user = UserData.createDefaultUser(UID, false);
        store.save(UID, user);

        JSONObject bought = command(store, CommandHandlers.MAIN_CMD_SHOP_BUY,
                new JSONObject().put("shop_id", 1));
        check(bought.optInt("ret") == 1, "catalog furniture purchase succeeds");
        JSONArray reward = new JSONArray(bought.getString("reward0"));
        check(reward.optInt(1) == 5 && reward.optInt(2) == 10806 && reward.optInt(3) == 1,
                "furniture purchase returns the client reward tuple");
        user = store.load(UID);
        check(user.optInt("gmoney") == 4850 && user.getJSONObject("purchase_records").optInt("1") == 1,
                "purchase debits its catalog price and records the shop ID");
        JSONObject purchased = null;
        JSONArray furniture = user.getJSONArray("furnitures");
        for (int i = 0; i < furniture.length(); i++) {
            JSONObject candidate = furniture.getJSONObject(i);
            if (candidate.optInt("furniture_id") == 10806) purchased = candidate;
        }
        check(purchased != null && purchased.optInt("uid") == reward.optInt(0),
                "purchased furniture is persisted under the returned uid");
        check(UserData.serializeUserData(user).length() > 0,
                "shop changes remain compatible with the client flat userdata");

        JSONObject limited = command(store, CommandHandlers.MAIN_CMD_SHOP_BUY,
                new JSONObject().put("id", 1000));
        check(limited.optInt("ret") == 1, "limited catalog item can be purchased once");
        user = store.load(UID);
        int balance = user.optInt("gmoney");
        int nextUid = user.optInt("next_uid");
        JSONObject duplicate = command(store, CommandHandlers.MAIN_CMD_SHOP_BUY, 1000);
        check(duplicate.optInt("ret") != 1
                        && store.load(UID).optInt("gmoney") == balance
                        && store.load(UID).optInt("next_uid") == nextUid,
                "limited duplicate is rejected without charging or allocating a uid");

        user = store.load(UID);
        user.put("gmoney", 10);
        store.save(UID, user);
        JSONObject unaffordable = command(store, CommandHandlers.MAIN_CMD_SHOP_BUY, 1);
        check(unaffordable.optInt("ret") != 1 && store.load(UID).optInt("gmoney") == 10,
                "insufficient balance rejects the purchase without mutation");
        JSONObject unsupported = command(store, CommandHandlers.MAIN_CMD_SHOP_BUY, 4001);
        check(unsupported.optInt("ret") != 1, "unsupported historical reward types are not granted");

        user = store.load(UID);
        user.put("gmoney", 0);
        store.save(UID, user);
        JSONObject sold = command(store, CommandHandlers.MAIN_CMD_SELL_FURNITURE,
                new JSONObject().put("uid", 1));
        user = store.load(UID);
        check(sold.optInt("ret") == 1 && user.optInt("gmoney") == 3
                        && user.getJSONArray("furnitures").length() == 2,
                "selling an owned sell-enabled furniture credits catalog price and removes it");
        JSONObject unknown = command(store, CommandHandlers.MAIN_CMD_SELL_FURNITURE,
                new JSONObject().put("uid", 999999));
        check(unknown.optInt("ret") != 1 && store.load(UID).optInt("gmoney") == 3,
                "unknown furniture uid cannot create currency");

        System.out.println("ShopGameplayTest: PASS");
    }
}

package com.tomotoru.offline;

import java.io.File;
import org.json.JSONArray;
import org.json.JSONObject;

/** Regression coverage for the layout-panel furniture purchase contract. */
public final class FurnitureLayoutPurchaseTest {
    private static final String UID = "layout-purchase";

    private FurnitureLayoutPurchaseTest() {}

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static final class CountingStore extends JsonStore {
        int saves;
        CountingStore(File directory) { super(directory); }
        @Override public synchronized void save(String key, JSONObject data) {
            saves++;
            super.save(key, data);
        }
    }

    private static JSONObject userFixture() throws Exception {
        JSONObject ud = UserData.createDefaultUser(UID, false);
        JSONObject firstRoom = ud.getJSONArray("room_edits").getJSONObject(0);
        firstRoom.put("gmoney", 900);
        ud.put("gmoney", 900);
        ud.getJSONArray("room_slots").put(new JSONObject().put("room_uid", 2));
        ud.getJSONArray("room_edits").put(new JSONObject().put("uid", 2)
                .put("room_id", 4).put("gmoney", 400).put("layouts", new JSONArray()));
        ud.put("freerm", 20);
        ud.put("rmoney", 30);
        return ud;
    }

    private static JSONObject buy(CountingStore store, int cmd, JSONArray params) throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, UID, false);
    }

    private static JSONArray params(int shopId, int roomIndex) {
        return new JSONArray().put(shopId).put(roomIndex).put(1.25).put(-2.5).put(3.75).put(-45);
    }

    private static void testPlacedShopPurchaseAndReload() throws Exception {
        File directory = File.createTempFile("layout-buy", ".dir");
        check(directory.delete() && directory.mkdir(), "create isolated store");
        try {
            CountingStore store = new CountingStore(directory);
            JSONObject fixture = userFixture();
            store.save(UID, fixture);
            store.saves = 0;
            JSONObject response = buy(store, CommandHandlers.MAIN_CMD_LAYOUT_BUY, params(1, 0));
            check(response.getInt("ret") == 1 && response.has("buy_uid"),
                    "layout buy succeeds with uid");
            check(response.has("deliver_start_time") && response.getInt("product_time") == 180,
                    "deliver response fields remain on LAYOUT_BUY");
            JSONObject reloaded = new JsonStore(directory).load(UID);
            JSONArray furnitures = reloaded.getJSONArray("furnitures");
            JSONObject purchased = furnitures.getJSONObject(furnitures.length() - 1);
            int buyUid = response.getInt("buy_uid");
            check(purchased.getInt("uid") == buyUid && purchased.getInt("furniture_id") == 10806
                    && purchased.getInt("room_id") == 1, "catalog furniture and room ownership persist");
            JSONArray firstRoomLayouts = reloaded.getJSONArray("room_edits").getJSONObject(0)
                    .getJSONArray("layouts");
            JSONArray layout = firstRoomLayouts.getJSONArray(firstRoomLayouts.length() - 1);
            check(layout.length() == 5 && layout.getInt(0) == buyUid
                    && layout.getDouble(1) == 1.25 && layout.getDouble(2) == -2.5
                    && layout.getDouble(3) == 3.75 && layout.getInt(4) == -45,
                    "purchase places exact layout data");
            check(reloaded.getInt("gmoney") == 750
                    && reloaded.getJSONArray("room_edits").getJSONObject(0).getInt("gmoney") == 750,
                    "first-room GM purchase is synchronized");
            check(!reloaded.getJSONObject("purchase_records").has("1"),
                    "unlimited catalog purchase is not recorded");

            response = buy(store, CommandHandlers.MAIN_CMD_LAYOUT_BUY_NO_DELIVER, params(100, 1));
            check(response.getInt("ret") == 1 && response.has("buy_uid")
                    && !response.has("deliver_start_time") && !response.has("product_time"),
                    "no-delivery variant has only buy uid");
            reloaded = new JsonStore(directory).load(UID);
            check(reloaded.getJSONArray("room_edits").getJSONObject(1).getInt("gmoney") == 0
                    && reloaded.getInt("freerm") == 0 && reloaded.getInt("rmoney") == 0,
                    "room GM, free RM, and RM are debited in order");
            check(reloaded.getJSONArray("room_edits").getJSONObject(0).getInt("gmoney") == 750
                    && reloaded.getInt("gmoney") == 750,
                    "non-first-room purchase leaves first-room GM unchanged");
            JSONObject lastFurniture = reloaded.getJSONArray("furnitures").getJSONObject(
                    reloaded.getJSONArray("furnitures").length() - 1);
            check(lastFurniture.getInt("room_id") == 2, "shop 100 furniture belongs to room UID 2");
            check(store.saves == 2, "each successful purchase saves once");
        } finally {
            File[] files = directory.listFiles();
            if (files != null) for (File file : files) file.delete();
            directory.delete();
        }
    }

    private static void testRejectedPurchasesDoNotMutate() throws Exception {
        File directory = File.createTempFile("layout-buy-invalid", ".dir");
        check(directory.delete() && directory.mkdir(), "create isolated invalid store");
        try {
            CountingStore store = new CountingStore(directory);
            JSONObject fixture = userFixture();
            store.save(UID, fixture);
            store.saves = 0;
            String original = store.load(UID).toString();
            check(buy(store, CommandHandlers.MAIN_CMD_LAYOUT_BUY,
                    new JSONArray().put(1)).getInt("ret") == -1,
                    "legacy payload is rejected");
            check(buy(store, CommandHandlers.MAIN_CMD_LAYOUT_BUY,
                    params(100, 0)).getInt("ret") == -1,
                    "catalog room mismatch is rejected");
            check(store.saves == 0 && original.equals(store.load(UID).toString()),
                    "rejected requests neither save nor mutate");

            JSONObject lowFunds = store.load(UID);
            lowFunds.getJSONArray("room_edits").getJSONObject(1).put("gmoney", 400);
            lowFunds.put("freerm", 20);
            lowFunds.put("rmoney", 29);
            store.save(UID, lowFunds);
            store.saves = 0;
            original = store.load(UID).toString();
            check(buy(store, CommandHandlers.MAIN_CMD_LAYOUT_BUY_NO_DELIVER,
                    params(100, 1)).getInt("ret") == -1,
                    "insufficient aggregate funds are rejected");
            check(store.saves == 0 && original.equals(store.load(UID).toString()),
                    "insufficient funds leave all data unchanged");
        } finally {
            File[] files = directory.listFiles();
            if (files != null) for (File file : files) file.delete();
            directory.delete();
        }
    }

    public static void main(String[] args) throws Exception {
        testPlacedShopPurchaseAndReload();
        testRejectedPurchasesDoNotMutate();
        System.out.println("FurnitureLayoutPurchaseTest: PASS");
    }
}

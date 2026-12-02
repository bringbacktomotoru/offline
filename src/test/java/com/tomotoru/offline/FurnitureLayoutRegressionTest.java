package com.tomotoru.offline;

import java.io.File;
import org.json.JSONArray;
import org.json.JSONObject;

/** Regression coverage for furniture placement, removal, and persisted wire data. */
public final class FurnitureLayoutRegressionTest {
    private FurnitureLayoutRegressionTest() {}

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

    private static JSONObject furniture(int uid, int roomId, int view) throws Exception {
        return new JSONObject().put("uid", uid).put("furniture_id", 8401)
                .put("exp", 0).put("level", 1).put("current_view_index", view)
                .put("product_type", 0).put("room_id", roomId);
    }

    private static JSONObject room(int uid, int catalogId) throws Exception {
        return new JSONObject().put("uid", uid).put("room_id", catalogId)
                .put("layouts", "not-an-array").put("panel_mission_id", -1);
    }

    private static JSONObject fixture() throws Exception {
        JSONArray slots = new JSONArray().put(new JSONObject().put("room_uid", 71))
                .put(new JSONObject().put("room_uid", 93));
        JSONArray rooms = new JSONArray().put(room(71, 4)).put(room(93, 1));
        JSONArray furniture = new JSONArray().put(furniture(501, 93, 0));
        return new JSONObject().put("version", 3).put("friend_code", 123)
                .put("room_slots", slots).put("room_edits", rooms)
                .put("furnitures", furniture).put("room_layout", new JSONArray())
                .put("unlocked_slot_ids", new JSONArray()).put("gmoney", 5000);
    }

    private static JSONObject call(CountingStore store, int cmd, JSONArray args) throws Exception {
        return CommandHandlers.handleMain(store, cmd, args, "layout-player", false);
    }

    private static void testPlacementAndRemoval() throws Exception {
        File directory = File.createTempFile("furniture-layout", ".dir");
        check(directory.delete() && directory.mkdir(), "create isolated directory");
        try {
            CountingStore store = new CountingStore(directory);
            store.save("layout-player", fixture());
            store.saves = 0;

            check(call(store, CommandHandlers.MAIN_CMD_LAYOUT_EDIT,
                    new JSONArray().put(501).put(1).put(1.25).put(-2.5).put(3.75).put(-45).put(2))
                    .getInt("ret") == 1, "place succeeds");
            check(call(store, CommandHandlers.MAIN_CMD_LAYOUT_EDIT,
                    new JSONArray().put(501).put(1).put(9.125).put(8.5).put(7.25).put(180).put(3))
                    .getInt("ret") == 1, "move succeeds");
            JSONObject reloaded = new JsonStore(directory).load("layout-player");
            JSONArray layouts = reloaded.getJSONArray("room_edits").getJSONObject(1)
                    .getJSONArray("layouts");
            check(layouts.length() == 1, "move upserts without duplicates");
            JSONArray layout = layouts.getJSONArray(0);
            check(layout.length() == 5, "stored layout has exactly five fields");
            check(layout.getInt(0) == 501 && layout.getDouble(1) == 9.125
                    && layout.getDouble(2) == 8.5 && layout.getDouble(3) == 7.25
                    && layout.getInt(4) == 180, "layout values and decimal coordinates persist");
            JSONObject savedFurniture = reloaded.getJSONArray("furnitures").getJSONObject(0);
            check(savedFurniture.getInt("current_view_index") == 3
                    && savedFurniture.getInt("room_id") == 93, "view and ownership persist");
            JSONArray wire = UserData.serializeUserData(reloaded);
            check(wire.length() > 9, "userdata serializes");
            check(wire.toString().contains("9.125") && wire.toString().contains("3"),
                    "serialized userdata includes layout and view");

            check(call(store, CommandHandlers.MAIN_CMD_LAYOUT_REMOVE,
                    new JSONArray().put(501).put(1)).getInt("ret") == 1, "remove succeeds");
            reloaded = new JsonStore(directory).load("layout-player");
            check(reloaded.getJSONArray("room_edits").getJSONObject(1)
                    .getJSONArray("layouts").length() == 0, "remove persisted after reload");
            savedFurniture = reloaded.getJSONArray("furnitures").getJSONObject(0);
            check(savedFurniture.getInt("uid") == 501 && savedFurniture.getInt("room_id") == 93
                    && savedFurniture.getInt("current_view_index") == 3,
                    "remove preserves furniture ownership and view");
            int saveCount = store.saves;
            check(call(store, CommandHandlers.MAIN_CMD_LAYOUT_REMOVE,
                    new JSONArray().put(501).put(1)).getInt("ret") == 1
                    && store.saves == saveCount, "removing an unplaced owned item is a no-op");
        } finally {
            File[] files = directory.listFiles();
            if (files != null) for (File file : files) file.delete();
            directory.delete();
        }
    }

    private static void testInvalidRequestsDoNotSave() throws Exception {
        File directory = File.createTempFile("furniture-invalid", ".dir");
        check(directory.delete() && directory.mkdir(), "create invalid test directory");
        try {
            CountingStore store = new CountingStore(directory);
            store.save("layout-player", fixture());
            store.saves = 0;
            check(call(store, CommandHandlers.MAIN_CMD_LAYOUT_EDIT,
                    new JSONArray().put(501).put(1).put(1.0).put(2.0).put("not-a-number")
                            .put(0).put(0)).getInt("ret") == -1, "non-finite coordinate rejected");
            check(call(store, CommandHandlers.MAIN_CMD_LAYOUT_REMOVE,
                    new JSONArray().put(501).put(0)).getInt("ret") == -1,
                    "item owned by a different room rejected");
            check(call(store, CommandHandlers.MAIN_CMD_LAYOUT_EDIT,
                    new JSONArray().put(501).put(1).put(1).put(2).put(3).put(0))
                    .getInt("ret") == -1, "wrong argument count rejected");
            check(store.saves == 0, "invalid requests do not save");
        } finally {
            File[] files = directory.listFiles();
            if (files != null) for (File file : files) file.delete();
            directory.delete();
        }
    }

    public static void main(String[] args) throws Exception {
        testPlacementAndRemoval();
        testInvalidRequestsDoNotSave();
        System.out.println("FurnitureLayoutRegressionTest: PASS");
    }
}

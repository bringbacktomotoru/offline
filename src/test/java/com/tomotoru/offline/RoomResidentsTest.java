package com.tomotoru.offline;

import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONArray;
import org.json.JSONObject;

/** Persistence and wire regression coverage for resident operations. */
public final class RoomResidentsTest {
    private static final String UID = "room-residents-regression";

    private RoomResidentsTest() {}

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static JSONObject command(JsonStore store, int cmd, Object params) throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, UID, false);
    }

    public static void main(String[] args) throws Exception {
        Path saves = Files.createTempDirectory("tomotoru-room-residents-test");
        JsonStore store = new JsonStore(saves.toFile());
        JSONObject user = UserData.createDefaultUser(UID, false);
        user.getJSONArray("costumes").put(UserData.makeCostume(108002));
        user.getJSONArray("costumes").put(UserData.makeCostume(111101));
        user.getJSONArray("costumes").put(UserData.makeCostume(108003));
        user.getJSONArray("room_slots").put(new JSONObject().put("room_uid", 2));
        user.getJSONArray("room_edits").put(new JSONObject().put("uid", 2).put("room_id", 2)
                .put("layouts", new JSONArray()).put("panel_mission_id", -1).put("gmoney", 5000));
        user.getJSONArray("room_slots").put(new JSONObject().put("room_uid", 3));
        user.getJSONArray("room_edits").put(new JSONObject().put("uid", 3).put("room_id", 1)
                .put("layouts", new JSONArray()).put("panel_mission_id", -1).put("gmoney", 5000));
        user.getJSONArray("room_slots").put(new JSONObject().put("room_uid", 4));
        user.getJSONArray("room_edits").put(new JSONObject().put("uid", 4).put("room_id", 1)
                .put("layouts", new JSONArray()).put("panel_mission_id", -1).put("gmoney", 5000));
        store.save(UID, user);

        JSONObject added = command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                new JSONArray().put(108002).put(1));
        check(added.optInt("ret") == 1 && added.optInt("recover_health", -1) == 0,
                "scalar ADD succeeds without inventing health recovery");
        user = store.load(UID);
        check(user.getJSONArray("room_slots").getJSONObject(1).getJSONArray("reside_charas")
                        .toString().equals("[108002]"),
                "scalar ADD persists resident costume ID in the addressed room");

        JSONObject batch = command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                new JSONObject().put("room_index", 2).put("chara_ids", new JSONArray().put(1)));
        check(batch.optInt("ret") == 1, "client batch ADD wire succeeds");
        user = store.load(UID);
        JSONArray residents = user.getJSONArray("room_slots").getJSONObject(2)
                .getJSONArray("reside_charas");
        check(residents.length() == 1 && residents.optInt(0) == 109001,
                "batch ADD maps a catalog character to its default costume");
        check(command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                        new JSONObject().put("room_index", 2)
                                .put("chara_ids", new JSONArray().put(105))).optInt("ret") != 1,
                "batch ADD rejects characters outside the room's chara_ids");

        check(command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                        new JSONObject().put("room_index", 1)
                                .put("chara_ids", new JSONArray().put(1))).optInt("ret") != 1,
                "batch ADD honors release_chara_conditions");
        user = store.load(UID);
        user.getJSONArray("panel_missions").put(new JSONObject().put("id", 201)
                .put("clear_date", -1));
        store.save(UID, user);
        check(command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                        new JSONObject().put("room_index", 1)
                                .put("chara_ids", new JSONArray().put(1))).optInt("ret") != 1,
                "a panel without a completed clear_date does not release its resident");
        user = store.load(UID);
        user.getJSONArray("panel_missions").getJSONObject(1).put("clear_date", 10);
        store.save(UID, user);
        check(command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                        new JSONObject().put("room_index", 1)
                                .put("chara_ids", new JSONArray().put(1))).optInt("ret") == 1,
                "a nonnegative clear_date releases the catalog resident");

        JSONObject manualUnowned = command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                new JSONArray().put(101102).put(1));
        check(manualUnowned.optInt("ret") != 1,
                "manual ADD cannot create a costume the player does not own");
        check(command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                        new JSONArray().put(109001).put(3)).optInt("ret") == 1,
                "a slot with no reside_charas supports legacy ADD and initializes the list");
        check(UserData.serializeUserData(store.load(UID)).length() > 0,
                "residents remain represented in the client flat userdata");

        JSONObject owned = store.load(UID);
        owned.getJSONArray("costumes").put(UserData.makeCostume(202001).put("closet_time", 12));
        store.save(UID, owned);
        check(command(store, CommandHandlers.MAIN_CMD_ADD_ROOM_CHARA,
                        new JSONArray().put(108002).put(0)).optInt("ret") == 1,
                "manual ADD uses ownership rather than the automatic release gate");

        JSONArray changeWire = new JSONArray()
                .put(new JSONArray().put(109001).put(108002))
                .put(new JSONArray().put(108002).put(202001))
                .put(0);
        JSONObject changed = command(store, CommandHandlers.MAIN_CMD_CHANGE_ROOM_CHARA, changeWire);
        JSONArray recovered = new JSONArray(changed.getString("recover_health"));
        check(changed.optInt("ret") == 1 && recovered.length() == 2
                        && recovered.optInt(0, -1) == 0 && recovered.optInt(1, -1) == 0,
                "multi-change returns configured zero recovery per added resident");
        user = store.load(UID);
        residents = user.getJSONArray("room_slots").getJSONObject(0).getJSONArray("reside_charas");
        check(residents.length() == 2 && residents.optInt(0) == 108002
                        && residents.optInt(1) == 202001,
                "multi-change persists exactly the requested resident set");
        JSONArray costumes = user.getJSONArray("costumes");
        check(costumes.getJSONObject(costumes.length() - 1).getLong("closet_time") == -1L,
                "returning an owned alternate costume clears its closet timestamp");

        String beforeFailure = user.toString();
        JSONObject failedChange = command(store, CommandHandlers.MAIN_CMD_CHANGE_ROOM_CHARA,
                new JSONArray().put(new JSONArray().put(108002).put(999999))
                        .put(new JSONArray().put(109001)).put(0));
        check(failedChange.optInt("ret") != 1
                        && beforeFailure.equals(store.load(UID).toString()),
                "invalid multi-change fails without partial save or mutation");

        JSONObject removed = command(store, CommandHandlers.MAIN_CMD_REMOVE_ROOM_CHARA,
                new JSONArray().put(108002).put(0));
        check(removed.optInt("ret") == 1, "scalar REMOVE wire succeeds");
        user = store.load(UID);
        residents = user.getJSONArray("room_slots").getJSONObject(0).getJSONArray("reside_charas");
        check(residents.length() == 1 && residents.optInt(0) == 202001,
                "REMOVE persists the remaining resident");
        JSONObject missing = command(store, CommandHandlers.MAIN_CMD_REMOVE_ROOM_CHARA,
                new JSONArray().put(108002).put(0));
        check(missing.optInt("ret") != 1, "removing a non-resident is rejected");

        System.out.println("RoomResidentsTest: PASS");
    }
}

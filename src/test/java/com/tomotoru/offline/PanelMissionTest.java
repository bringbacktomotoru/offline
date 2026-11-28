package com.tomotoru.offline;

import java.io.File;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/** Regression coverage for the confirmed opening diary-panel progression. */
public final class PanelMissionTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static JSONObject command(JsonStore store, int cmd, Object params, String uid)
            throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, uid, false);
    }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("tomotoru-panel-regression").toFile();
        JsonStore store = new JsonStore(dir);
        String uid = "panel-regression";
        JSONObject user = UserData.createDefaultUser(uid, false);
        JSONArray furniture = user.getJSONArray("furnitures");
        furniture.put(new JSONObject().put("uid", 3).put("furniture_id", 8407));
        furniture.put(new JSONObject().put("uid", 4).put("furniture_id", 8402));
        furniture.put(new JSONObject().put("uid", 5).put("furniture_id", 907));
        user.getJSONArray("room_edits").getJSONObject(0).getJSONArray("layouts")
                .put(new JSONArray().put(3).put(0).put(0).put(0).put(0))
                .put(new JSONArray().put(4).put(1).put(0).put(0).put(0));
        store.save(uid, user);

        command(store, CommandHandlers.MAIN_CMD_PANELMISSION_SELECT,
                new JSONObject().put("panel_mission_id", 101), uid);
        command(store, CommandHandlers.MAIN_CMD_PANELMISSION_SEND_PROGRESS,
                new JSONObject().put("panel_mission_id", 101)
                        .put("mission_ids", new JSONArray().put(30).put(40))
                        .put("progresses", new JSONArray().put(1).put(1)), uid);
        for (int i = 0; i < 100; i++) {
            command(store, CommandHandlers.MAIN_CMD_COMUNICATION_TAP, null, uid);
        }
        JSONObject started = command(store, CommandHandlers.MAIN_CMD_PRODUCT_START,
                new JSONObject().put("uid", 5).put("costumeIds", new JSONArray().put(109001)), uid);
        check(started.getInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                "starting production on a type-13 plant succeeds");
        user = store.load(uid);
        JSONObject panel = user.getJSONArray("panel_missions").getJSONObject(0);
        check(panel.getBoolean("all_cleared"), "observable actions complete the opening panel");
        check(panel.getJSONArray("missions").getJSONObject(0).getInt("progress") == 1,
                "plant production progress is persisted");
        check(UserData.serializeUserData(user).length() > 0, "panel state serializes to client userdata");

        JSONObject showed = command(store, CommandHandlers.MAIN_CMD_PANELMISSION_SHOWEDEVENT,
                new JSONObject().put("panel_mission_id", 101), uid);
        check(showed.getLong("clear_date") >= 0, "showed event persists a valid clear date");
        JSONObject claim = command(store, CommandHandlers.MAIN_CMD_PANELMISSION_RECEIVE_REWARD,
                new JSONObject().put("panel_mission_id", 101), uid);
        check("[]".equals(claim.getString("reward"))
                        && "[102]".equals(claim.getString("new_panel_mission_ids"))
                        && claim.getInt("set_panel_mission_id") == 102,
                "claim unlocks panel 102 without inventing a reward");
        JSONObject repeat = command(store, CommandHandlers.MAIN_CMD_PANELMISSION_RECEIVE_REWARD,
                new JSONObject().put("panel_mission_id", 101), uid);
        check("[]".equals(repeat.getString("new_panel_mission_ids")),
                "repeated claim does not duplicate panel 102");
        user = store.load(uid);
        check(user.getJSONArray("panel_missions").length() == 2
                        && user.getJSONArray("panel_missions").getJSONObject(1)
                                .getJSONArray("missions").length() == 9
                        && user.getJSONArray("room_edits").getJSONObject(0)
                                .getInt("panel_mission_id") == 102,
                "panel 102 objectives and selected room panel persist");

        for (File file : dir.listFiles()) Files.deleteIfExists(file.toPath());
        Files.deleteIfExists(dir.toPath());
        System.out.println("PanelMission passed");
    }
}

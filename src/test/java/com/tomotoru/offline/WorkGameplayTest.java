package com.tomotoru.offline;

import java.io.File;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/** End-to-end regression for work commands, rewards, and the client flat save. */
public final class WorkGameplayTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static JSONObject command(JsonStore store, int cmd, Object params, String uid)
            throws Exception {
        return CommandHandlers.handleMain(store, cmd, params, uid, false);
    }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("tomotoru-work-regression").toFile();
        JsonStore store = new JsonStore(dir);
        String uid = "work-regression";

        JSONObject user = UserData.createDefaultUser(uid, false);
        JSONObject costume = user.getJSONArray("costumes").getJSONObject(0);
        check(costume.getInt("health") == 2, "initial costume health uses the shipped level-one max");
        store.save(uid, user);

        JSONObject started = command(store, CommandHandlers.MAIN_CMD_WORK_START,
                new JSONArray().put(109001).put(0), uid);
        check(started.getInt("ret") == CommandHandlers.RESPONSE_SUCCEED
                        && started.getInt("work_id") == 1, "costume action index resolves to preset work id");
        user = store.load(uid);
        costume = user.getJSONArray("costumes").getJSONObject(0);
        check(costume.getInt("health") == 1 && costume.has("work_data"),
                "starting work consumes the configured health and persists active work");
        JSONArray savedFlat = UserData.serializeUserData(user);
        check(savedFlat.length() > 0, "active work is serialized into the client userdata");

        JSONObject update = command(store, CommandHandlers.MAIN_CMD_WORK_UPDATE, 109001, uid);
        check(update.getInt("ret") == -9 && update.getLong("remaining_time") > 0,
                "incomplete work uses the client's RESPONSE_INCOMPLETE code");

        check(WorkCatalog.SETTINGS.size() == 57
                        && WorkCatalog.ACTIONS.get(108002)[2] == 4,
                "catalog includes shipped action ids and costume-specific mappings");
        command(store, CommandHandlers.MAIN_CMD_WORK_SHORTENING, 109001, uid);
        user = store.load(uid);
        check(user.getInt("freerm") == 99
                        && command(store, CommandHandlers.MAIN_CMD_WORK_UPDATE, 109001, uid)
                                .getLong("remaining_time") == 0,
                "shortening charges the expected free currency and completes the timer");

        command(store, CommandHandlers.MAIN_CMD_WORK_CANCEL, 109001, uid);
        user = store.load(uid);
        costume = user.getJSONArray("costumes").getJSONObject(0);
        check(costume.getInt("health") == 2 && !costume.has("work_data"),
                "cancelling work restores health up to the costume's real max");

        started = command(store, CommandHandlers.MAIN_CMD_WORK_START,
                new JSONArray().put(109001).put(0), uid);
        user = store.load(uid);
        costume = user.getJSONArray("costumes").getJSONObject(0);
        costume.getJSONObject("work_data").put("start_time", UserData.gameServerTime() - 31);
        store.save(uid, user);

        int balanceBefore = store.load(uid).optInt("gmoney");
        JSONObject completed = command(store, CommandHandlers.MAIN_CMD_WORK_COMPLETE, 109001, uid);
        check(completed.getInt("ret") == 1 && completed.getInt("work_id") == 1,
                "finished work completes successfully");
        check(completed.has("reward0") && completed.has("reward1")
                        && completed.has("reward2") && completed.has("reward3"),
                "completion returns all four reward tuples consumed by GameSession");
        user = store.load(uid);
        check(!user.getJSONArray("costumes").getJSONObject(0).has("work_data")
                        && user.getInt("gmoney") >= balanceBefore + 3,
                "completion clears work and grants configured guaranteed GM");

        int balanceAfter = user.getInt("gmoney");
        JSONObject repeated = command(store, CommandHandlers.MAIN_CMD_WORK_COMPLETE, 109001, uid);
        check(repeated.getInt("reward_index") == -1
                        && store.load(uid).getInt("gmoney") == balanceAfter,
                "repeated completion cannot collect the same reward twice");

        for (File file : dir.listFiles()) Files.deleteIfExists(file.toPath());
        Files.deleteIfExists(dir.toPath());
        System.out.println("WorkGameplay passed");
    }
}

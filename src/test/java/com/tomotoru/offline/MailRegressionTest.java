package com.tomotoru.offline;

import java.io.File;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Persistence/protocol regression.
 * Compile main sources except AndroidAssetProvider, OfflineServer, and ScreenshotHelper,
 * plus this test, with org.json on the classpath; then run MailRegression.
 */
public final class MailRegressionTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("tomotoru-mail-regression").toFile();
        JsonStore store = new JsonStore(dir);
        String uid = "mail-regression";
        JSONObject user = UserData.createDefaultUser(uid, false);
        JSONObject mail = new JSONObject();
        mail.put("mail_id", 451);
        mail.put("limit_time", 123456L);
        mail.put("message_type", 7);
        mail.put("title", "Stored title");
        mail.put("message", "Stored sender/message");
        mail.put("item_kind", 3);
        mail.put("item_id", 27);
        mail.put("item_amount", 12);
        mail.put("item_target_id", 9);
        mail.put("is_read", false);
        mail.put("has_item", true);
        JSONArray mails = new JSONArray().put(mail);
        user.put("mails", mails);
        store.save(uid, user);

        JSONObject listed = CommandHandlers.handleMain(store,
                CommandHandlers.MAIN_CMD_RECEIVE_NEW_MAIL, null, uid, false);
        check(listed.getJSONArray("mails").length() == 1, "stored mail must be listed");

        CommandHandlers.handleMain(store, CommandHandlers.MAIN_CMD_SET_READ_MAIL_FLAG,
                451, uid, false);
        user = store.load(uid);
        mail = user.getJSONArray("mails").getJSONObject(0);
        check(mail.getBoolean("is_read"), "read flag must persist by mail_id");

        JSONObject claimed = CommandHandlers.handleMain(store,
                CommandHandlers.MAIN_CMD_RECEIVE_MAIL_ITEM, 451, uid, false);
        check("[451,3,27,12,9]".equals(claimed.getString("reward")),
                "claim must return the stored reward tuple");
        JSONObject repeated = CommandHandlers.handleMain(store,
                CommandHandlers.MAIN_CMD_RECEIVE_MAIL_ITEM, 451, uid, false);
        check("".equals(repeated.getString("reward")), "repeat claim must not pay twice");

        user = store.load(uid);
        mail = user.getJSONArray("mails").getJSONObject(0);
        check(!mail.getBoolean("has_item"), "claim state must persist");
        check(mail.getInt("item_amount") == 12 && mail.getInt("item_id") == 27,
                "claim must retain original attachment data");
        JSONArray flat = UserData.serializeUserData(user);
        int mailIdAt = -1;
        for (int i = 0; i < flat.length(); i++) {
            if (flat.optInt(i, -1) == 451) {
                mailIdAt = i;
                break;
            }
        }
        check(mailIdAt >= 0
                        && flat.optLong(mailIdAt + 1, -1) == 123456L
                        && flat.optInt(mailIdAt + 2, -1) == 7
                        && "Stored title".equals(flat.optString(mailIdAt + 3))
                        && "Stored sender/message".equals(flat.optString(mailIdAt + 4))
                        && flat.optInt(mailIdAt + 5, -1) == 3
                        && flat.optInt(mailIdAt + 6, -1) == 27
                        && flat.optInt(mailIdAt + 7, -1) == 12
                        && flat.optInt(mailIdAt + 8, -1) == 9
                        && flat.optBoolean(mailIdAt + 9, false)
                        && flat.optBoolean(mailIdAt + 10, true) == false,
                "reloaded mail must retain the original client field order, types, and values");

        for (File file : dir.listFiles()) Files.deleteIfExists(file.toPath());
        Files.deleteIfExists(dir.toPath());
        System.out.println("MailRegression passed");
    }
}

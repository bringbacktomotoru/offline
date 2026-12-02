package com.tomotoru.offline;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONObject;

/** Regression tests for missing and unreadable JSON saves. */
public final class JsonStoreLoadTest {
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private JsonStoreLoadTest() {}

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectFailure(Runnable operation, String message) {
        try {
            operation.run();
            throw new AssertionError(message);
        } catch (IllegalStateException expected) {
            // Expected: corrupt and non-file saves must not be treated as absent.
        }
    }

    public static void main(String[] args) throws Exception {
        Path saves = Files.createTempDirectory("tomotoru-json-store-load-test");
        try {
            JsonStore store = new JsonStore(saves.toFile());
            String newUid = "new-user";
            check(!Files.exists(saves.resolve("new-user.json")), "new UID starts absent");
            UserData.LoadResult created = UserData.loadOrCreateUser(store, newUid, false);
            check(created.isNew, "missing UID creates a default user");
            UserData.LoadResult reloaded = UserData.loadOrCreateUser(store, newUid, false);
            check(!reloaded.isNew && reloaded.userData.has("friend_code"),
                    "created UID reloads from disk");

            byte[] corruptBytes = "{\"truncated\":".getBytes(UTF8);
            Path corruptFile = saves.resolve("corrupt-user.json");
            Files.write(corruptFile, corruptBytes);
            expectFailure(new Runnable() {
                @Override
                public void run() {
                    try {
                        UserData.loadOrCreateUser(store, "corrupt-user", false);
                    } catch (org.json.JSONException e) {
                        throw new AssertionError(e);
                    }
                }
            }, "corrupt save must fail instead of creating defaults");
            check(java.util.Arrays.equals(corruptBytes, Files.readAllBytes(corruptFile)),
                    "corrupt save bytes remain intact");

            Files.createDirectory(saves.resolve("blocked-user.json"));
            expectFailure(new Runnable() {
                @Override
                public void run() {
                    store.load("blocked-user");
                }
            }, "directory at save path must fail instead of returning null");
        } finally {
            Files.deleteIfExists(saves.resolve("new-user.json"));
            Files.deleteIfExists(saves.resolve("corrupt-user.json"));
            Files.deleteIfExists(saves.resolve("blocked-user.json"));
            Files.deleteIfExists(saves);
        }

        System.out.println("JsonStoreLoadTest: PASS");
    }
}

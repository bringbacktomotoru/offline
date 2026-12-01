package com.tomotoru.offline;

import java.io.File;
import java.nio.file.Files;
import org.json.JSONObject;

public final class ResponseCommandTest {
    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("tomotoru-response-command").toFile();
        try {
            JsonStore store = new JsonStore(dir);
            int[] commands = {
                CommandHandlers.MAIN_CMD_CLIENT_REPORT,
                CommandHandlers.MAIN_CMD_REGISTER_TOKEN
            };
            for (int cmd : commands) {
                JSONObject response = CommandHandlers.handleMain(store, cmd, null, "test", false);
                if (response.getInt("cmd") != cmd) {
                    throw new AssertionError("response command mismatch for " + cmd + ": " + response);
                }
            }
            System.out.println("ResponseCommandTest: PASS");
        } finally {
            Files.deleteIfExists(dir.toPath());
        }
    }
}

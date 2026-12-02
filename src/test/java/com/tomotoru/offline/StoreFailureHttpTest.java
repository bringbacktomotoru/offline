package com.tomotoru.offline;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONObject;

/** Exercises storage failures through the real loopback HTTP server. */
public final class StoreFailureHttpTest {
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private StoreFailureHttpTest() {}

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static JSONObject post(int port, String path, JSONObject request) throws Exception {
        byte[] body = SakanaCrypto.encryptJson(request.toString()).getBytes(UTF8);
        Socket socket = new Socket("127.0.0.1", port);
        try {
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write(("POST " + path + " HTTP/1.1\r\n"
                    + "Host: 127.0.0.1:" + port + "\r\n"
                    + "Content-Type: text/plain\r\n"
                    + "Content-Length: " + body.length + "\r\n"
                    + "Connection: close\r\n\r\n").getBytes(UTF8));
            out.write(body);
            out.flush();
            InputStream in = socket.getInputStream();
            ByteArrayOutputStream response = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) response.write(buf, 0, n);
            byte[] bytes = response.toByteArray();
            String raw = new String(bytes, UTF8);
            check(raw.startsWith("HTTP/1.1 200 "), "gameplay request returns HTTP 200: " + raw);
            int bodyStart = raw.indexOf("\r\n\r\n");
            check(bodyStart >= 0, "HTTP response has a body");
            JSONArray result = new JSONArray(SakanaCrypto.decryptToJson(raw.substring(bodyStart + 4)));
            check(result.length() == 1, "response is one-item Sakana array");
            return result.getJSONObject(0);
        } finally {
            socket.close();
        }
    }

    private static JSONObject request(int cmd, String uid) throws Exception {
        JSONObject req = new JSONObject();
        req.put("cmd", cmd);
        req.put("uuid", uid);
        return req;
    }

    private static void assertFailure(JSONObject response, int cmd) throws Exception {
        check(response.length() == 3, "failure response has exactly three fields");
        check(response.getInt("cmd") == cmd, "failure echoes cmd");
        check(response.getInt("ret") == -5, "failure ret is -5");
        check(response.getLong("server_time") == UserData.gameServerTime(),
                "failure has game server time");
        check(!response.has("sid") && !response.has("uuid") && !response.has("userdata"),
                "failure has no session, UID, or userdata");
    }

    public static void main(String[] args) throws Exception {
        Path saves = Files.createTempDirectory("tomotoru-store-failure-http");
        Path corruptFile = saves.resolve("broken-user.json");
        byte[] original = "{\"truncated\":".getBytes(UTF8);
        Files.write(corruptFile, original);
        HttpServer server = new HttpServer(0, new JsonStore(saves.toFile()),
                new AssetProvider.FileAssetProvider(saves.toFile()), false);
        try {
            server.start();
            assertFailure(post(server.getPort(), "/app_kitty/entrance",
                    request(0, "broken-user")), 0);
            assertFailure(post(server.getPort(), "/app_kitty/main",
                    request(900, "broken-user")), 900);
            check(Arrays.equals(original, Files.readAllBytes(corruptFile)),
                    "corrupt save bytes remain intact");
            check(!Files.exists(saves.resolve("broken-user.json.tmp")),
                    "no temporary save was created");

            JSONObject success = post(server.getPort(), "/app_kitty/entrance",
                    request(0, "healthy-user"));
            check(success.getInt("ret") == CommandHandlers.RESPONSE_SUCCEED,
                    "AUTH for a different UID still succeeds");
            check(success.has("sessionId") && success.has("uuid") && success.has("userdata"),
                    "successful AUTH returns session, UID, and userdata");
            check(Files.isRegularFile(saves.resolve("healthy-user.json")),
                    "successful AUTH persists the different UID");
        } finally {
            server.stop();
            Files.deleteIfExists(saves.resolve("healthy-user.json"));
            Files.deleteIfExists(corruptFile);
            Files.deleteIfExists(saves);
        }
        System.out.println("StoreFailureHttpTest: PASS");
    }
}

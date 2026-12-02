package com.tomotoru.offline;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import org.json.JSONObject;

/** Regression coverage for durable save replacement and backup recovery. */
public final class JsonStoreSaveTest {
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private JsonStoreSaveTest() {}

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void write(File file, byte[] bytes) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(bytes);
        } finally {
            out.close();
        }
    }

    private static byte[] read(File file) throws IOException {
        FileInputStream in = new FileInputStream(file);
        try {
            byte[] bytes = new byte[(int) file.length()];
            int offset = 0;
            while (offset < bytes.length) {
                int count = in.read(bytes, offset, bytes.length - offset);
                if (count < 0) break;
                offset += count;
            }
            if (offset == bytes.length) return bytes;
            byte[] trimmed = new byte[offset];
            System.arraycopy(bytes, 0, trimmed, 0, offset);
            return trimmed;
        } finally {
            in.close();
        }
    }

    private static File tempDirectory() throws IOException {
        File dir = File.createTempFile("tomotoru-json-save", ".dir");
        check(dir.delete() && dir.mkdir(), "create isolated test directory");
        return dir;
    }

    private static void removeTree(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (int i = 0; i < children.length; i++) removeTree(children[i]);
            }
        }
        file.delete();
    }

    private static JSONObject object(String value) throws Exception {
        JSONObject result = new JSONObject();
        result.put("value", value);
        return result;
    }

    private static final class FallbackStore extends JsonStore {
        private int stage;
        private final boolean failInstallAndRollback;

        FallbackStore(File dir, boolean failInstallAndRollback) {
            super(dir);
            this.failInstallAndRollback = failInstallAndRollback;
        }

        @Override
        boolean rename(File source, File target) {
            String sourceName = source.getName();
            if (stage == 0 && sourceName.endsWith(".tmp")
                    && target.getName().equals("player.json")) {
                stage = 1;
                return false;
            }
            if (stage == 1 && sourceName.equals("player.json")
                    && target.getName().equals("player.json.bak")) {
                stage = 2;
                return source.renameTo(target);
            }
            if (stage == 2 && sourceName.endsWith(".tmp")
                    && target.getName().equals("player.json")) {
                stage = 3;
                return !failInstallAndRollback && source.renameTo(target);
            }
            if (stage == 3 && failInstallAndRollback
                    && sourceName.equals("player.json.bak")
                    && target.getName().equals("player.json")) {
                stage = 4;
                return false;
            }
            return source.renameTo(target);
        }
    }

    private static void testFallbackReplacement() throws Exception {
        File dir = tempDirectory();
        try {
            new JsonStore(dir).save("player", object("old"));
            FallbackStore store = new FallbackStore(dir, false);
            store.save("player", object("new"));
            check("new".equals(store.load("player").getString("value")),
                    "fallback replacement persists updated data");
            check(!new File(dir, "player.json.bak").exists(),
                    "successful fallback removes backup");
        } finally {
            removeTree(dir);
        }
    }

    private static void testFailedInstallAndRollback() throws Exception {
        File dir = tempDirectory();
        byte[] original = object("original").toString().getBytes(UTF8);
        try {
            write(new File(dir, "player.json"), original);
            FallbackStore store = new FallbackStore(dir, true);
            try {
                store.save("player", object("replacement"));
                throw new AssertionError("failed install and rollback must throw");
            } catch (JsonStore.StorageException expected) {
                check("Unable to persist stored data".equals(expected.getMessage()),
                        "persistence exception message is fixed");
            }
            File backup = new File(dir, "player.json.bak");
            check(backup.isFile() && java.util.Arrays.equals(original, read(backup)),
                    "failed rollback preserves original bytes in backup");
            check(!new File(dir, "player.json").exists(),
                    "failed rollback leaves missing primary");
            check("original".equals(store.load("player").getString("value")),
                    "load recovers data from backup");
        } finally {
            removeTree(dir);
        }
    }

    private static void testDirectoryDestinationPreserved() throws Exception {
        File dir = tempDirectory();
        try {
            File target = new File(dir, "blocked.json");
            check(target.mkdir(), "create directory at destination");
            File marker = new File(target, "marker");
            byte[] original = "keep".getBytes(UTF8);
            write(marker, original);
            try {
                new JsonStore(dir).save("blocked", object("data"));
                throw new AssertionError("directory destination must fail");
            } catch (JsonStore.StorageException expected) {
                check("Unable to persist stored data".equals(expected.getMessage()),
                        "directory failure message is fixed");
            }
            check(target.isDirectory() && java.util.Arrays.equals(original, read(marker)),
                    "destination directory and contents remain untouched");
        } finally {
            removeTree(dir);
        }
    }

    public static void main(String[] args) throws Exception {
        testFallbackReplacement();
        testFailedInstallAndRollback();
        testDirectoryDestinationPreserved();
        System.out.println("JsonStoreSaveTest: PASS");
    }
}

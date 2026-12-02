package com.tomotoru.offline;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import org.json.JSONObject;

/**
 * Thread-safe atomic JSON file store for offline player saves.
 * Mirrors tools/server/persistence/json_store.py.
 */
public class JsonStore {
    public static final class StorageException extends IllegalStateException {
        public StorageException(String message) {
            super(message);
        }

        public StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private final File baseDir;

    public JsonStore(File baseDir) {
        this.baseDir = baseDir;
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }
    }

    private File fileForKey(String key) {
        StringBuilder safe = new StringBuilder(key.length());
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if ((c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_'
                    || c == '-') {
                safe.append(c);
            } else {
                safe.append('_');
            }
        }
        return new File(baseDir, safe.toString() + ".json");
    }

    public synchronized JSONObject load(String key) {
        File file = fileForKey(key);
        if (!file.exists()) {
            return loadBackup(file);
        }
        return loadFile(file);
    }

    private JSONObject loadBackup(File file) {
        return loadFile(new File(file.getParentFile(), file.getName() + ".bak"));
    }

    private JSONObject loadFile(File file) {
        if (!file.exists()) {
            return null;
        }
        if (!file.isFile()) {
            throw new StorageException("Stored data is not a regular file");
        }
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return new JSONObject(new String(baos.toByteArray(), UTF8));
        } catch (Exception e) {
            throw new StorageException("Unable to read stored data", e);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public synchronized void save(String key, JSONObject data) {
        File target = fileForKey(key);
        File backup = new File(baseDir, target.getName() + ".bak");
        File tmp = null;
        FileOutputStream fos = null;
        try {
            if (!baseDir.exists() && !baseDir.mkdirs() && !baseDir.isDirectory()) {
                throw persistenceFailure();
            }
            if (target.exists() && !target.isFile()) {
                throw persistenceFailure();
            }
            tmp = File.createTempFile(target.getName() + ".", ".tmp", baseDir);
            fos = new FileOutputStream(tmp);
            fos.write(data.toString().getBytes(UTF8));
            fos.getFD().sync();
            fos.close();
            fos = null;

            if (rename(tmp, target)) {
                deleteBestEffort(backup);
                return;
            }

            if (!target.exists()) {
                throw persistenceFailure();
            }
            if (!target.isFile() || backup.exists()) {
                throw persistenceFailure();
            }
            if (!rename(target, backup)) {
                throw persistenceFailure();
            }
            if (rename(tmp, target)) {
                deleteBestEffort(backup);
                return;
            }
            if (!rename(backup, target)) {
                throw persistenceFailure();
            }
            throw persistenceFailure();
        } catch (StorageException e) {
            throw e;
        } catch (Exception e) {
            throw persistenceFailure();
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException ignored) {
                }
            }
            if (tmp != null) {
                deleteBestEffort(tmp);
            }
        }
    }

    boolean rename(File source, File target) {
        return source.renameTo(target);
    }

    private static void deleteBestEffort(File file) {
        try {
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception ignored) {
        }
    }

    private static StorageException persistenceFailure() {
        return new StorageException("Unable to persist stored data");
    }
}

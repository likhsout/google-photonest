package app.morphe.extension.shared.patches.backup.health;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.patches.toolkit.StorageScanner;

/**
 * Read-only scan of the active account's Photos database for local items with no cloud copy.
 * Opens the database {@code OPEN_READONLY}, writes nothing, and only runs when the user opens
 * the "Not backed up" screen with Backup Health switched on.
 */
public final class BackupPendingScanner {

    /** Rows listed on screen; the total count is always reported separately. */
    public static final int MAX_LISTED = 300;
    private static final int STATUS_CHUNK = 150;

    private BackupPendingScanner() {}

    public static final class Result {
        public final List<BackupPendingPlanner.Item> items = new ArrayList<>();
        public int totalNotBackedUp;
        public int accountId = -1;
        public String error = "";
        /** One line per DCIM subfolder other than Camera: how many of its items Photos has flagged as camera items. */
        public String dcimFolderCheck = "";
    }

    public static Result scan(Context context) {
        Result result = new Result();
        if (context == null || !BackupHealth.isEnabled(context)) {
            result.error = "Backup Health is off";
            return result;
        }
        StorageScanner.AccountInfo account;
        try {
            account = StorageScanner.getActiveAccount(context);
        } catch (Throwable t) {
            result.error = "Could not find the signed-in account";
            return result;
        }
        if (account == null || account.dbPath == null) {
            result.error = "No Photos library database found yet";
            return result;
        }
        result.accountId = account.accountId;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(account.dbPath, null, SQLiteDatabase.OPEN_READONLY)) {
            Set<String> local = columns(db, "local_media"), remote = columns(db, "remote_media");
            if (!local.contains("dedup_key") || !remote.contains("dedup_key")) {
                result.error = "This Google Photos version stores its library differently; the list is unavailable";
                return result;
            }
            String where = (local.contains("state") ? "(lm.state = 0 OR lm.state IS NULL)" : "1=1")
                    + (local.contains("trash_timestamp") ? " AND (lm.trash_timestamp IS NULL OR lm.trash_timestamp = 0)" : "")
                    + " AND lm.dedup_key IS NOT NULL AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = lm.dedup_key"
                    + (remote.contains("state") ? " AND rm.state = 0" : "")
                    + (remote.contains("media_key") ? " AND rm.media_key IS NOT NULL AND rm.media_key NOT LIKE 'local:%'" : "")
                    + ")";
            // Photos records the cloud key of everything this device has uploaded in its own status
            // table. Such an item is backed up even when its remote row is filed under another key
            // (seen with large videos), so it must not be listed here.
            Set<String> statusCols = columns(db, "backup_item_status");
            if (statusCols.contains("dedup_key") && statusCols.contains("media_key_on_upload")) {
                where += " AND NOT EXISTS (SELECT 1 FROM backup_item_status bs WHERE bs.dedup_key = lm.dedup_key"
                        + " AND bs.media_key_on_upload IS NOT NULL AND bs.media_key_on_upload != ''"
                        + (statusCols.contains("try_reupload_if_remote_exists") ? " AND bs.try_reupload_if_remote_exists = 0" : "")
                        + ")";
            }
            try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM local_media lm WHERE " + where, null)) {
                if (c != null && c.moveToFirst()) result.totalNotBackedUp = c.getInt(0);
            }

            String pathCol = first(local, "filepath", "_data", "file_path");
            String timeCol = first(local, "capture_timestamp", "utc_timestamp", "timestamp");
            String mimeCol = first(local, "mime_type", "content_type");
            String sql = "SELECT lm.dedup_key, "
                    + (local.contains("filename") ? "lm.filename" : "NULL") + ", "
                    + (pathCol != null ? "lm." + pathCol : "NULL") + ", "
                    + (local.contains("size_bytes") ? "COALESCE(lm.size_bytes, 0)" : "0") + ", "
                    + (timeCol != null ? "COALESCE(lm." + timeCol + ", 0)" : "0") + ", "
                    + (local.contains("folder_name") ? "lm.folder_name" : "NULL") + ", "
                    + (local.contains("in_camera_folder") ? "COALESCE(lm.in_camera_folder, 0)" : "1") + ", "
                    + (mimeCol != null ? "lm." + mimeCol : "NULL")
                    + " FROM local_media lm WHERE " + where
                    + (timeCol != null ? " ORDER BY lm." + timeCol + " DESC" : "")
                    + " LIMIT " + MAX_LISTED;

            List<Object[]> rows = new ArrayList<>();
            List<String> keys = new ArrayList<>();
            try (Cursor c = db.rawQuery(sql, null)) {
                while (c != null && c.moveToNext()) {
                    String key = c.getString(0), path = c.isNull(2) ? null : c.getString(2);
                    String name = c.isNull(1) ? null : c.getString(1);
                    if ((name == null || name.isEmpty()) && path != null) name = new File(path).getName();
                    String folder = c.isNull(5) ? null : c.getString(5);
                    if ((folder == null || folder.isEmpty()) && path != null) {
                        File parent = new File(path).getParentFile();
                        folder = parent != null ? parent.getName() : "";
                    }
                    boolean exists = path == null || !path.startsWith("/") || new File(path).exists();
                    rows.add(new Object[]{key, name, folder, c.getLong(3), c.getLong(4), c.getInt(6) != 0,
                            BackupPendingPlanner.isVideoName(name, c.isNull(7) ? null : c.getString(7)), exists});
                    keys.add(key);
                }
            }

            result.dcimFolderCheck = dcimFolderCheck(db, local, pathCol);
            Map<String, String> status = queueStatus(db, keys);
            // The status table keeps a row for finished items too; the real queue is backup_queue.
            Set<String> queued = queuedKeys(db, keys);
            for (Object[] r : rows) {
                String key = (String) r[0];
                result.items.add(new BackupPendingPlanner.Item(key, (String) r[1], (String) r[2], (Long) r[3], (Long) r[4],
                        (Boolean) r[5], (Boolean) r[6], (Boolean) r[7],
                        queued != null ? queued.contains(key) : status.containsKey(key), status.get(key)));
            }
        } catch (Throwable t) {
            result.error = "Scan failed: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
        }
        return result;
    }

    /** Keys currently in Photos' backup queue, or null when this version has no such table. */
    private static Set<String> queuedKeys(SQLiteDatabase db, List<String> keys) {
        if (!columns(db, "backup_queue").contains("dedup_key")) return null;
        Set<String> out = new HashSet<>();
        for (int i = 0; i < keys.size(); i += STATUS_CHUNK) {
            List<String> chunk = keys.subList(i, Math.min(i + STATUS_CHUNK, keys.size()));
            StringBuilder marks = new StringBuilder();
            for (int k = 0; k < chunk.size(); k++) marks.append(k == 0 ? "?" : ",?");
            try (Cursor c = db.rawQuery("SELECT dedup_key FROM backup_queue WHERE dedup_key IN (" + marks + ")",
                    chunk.toArray(new String[0]))) {
                while (c != null && c.moveToNext()) out.add(c.getString(0));
            } catch (Throwable ignored) {}
        }
        return out;
    }

    /** Photos' own per-item backup status row, rendered as raw {@code column=value} pairs (numbers only). */
    private static Map<String, String> queueStatus(SQLiteDatabase db, List<String> keys) {
        Map<String, String> out = new HashMap<>();
        if (keys.isEmpty() || !columns(db, "backup_item_status").contains("dedup_key")) return out;
        for (int i = 0; i < keys.size(); i += STATUS_CHUNK) {
            List<String> chunk = keys.subList(i, Math.min(i + STATUS_CHUNK, keys.size()));
            StringBuilder marks = new StringBuilder();
            for (int k = 0; k < chunk.size(); k++) marks.append(k == 0 ? "?" : ",?");
            try (Cursor c = db.rawQuery("SELECT * FROM backup_item_status WHERE dedup_key IN (" + marks + ")",
                    chunk.toArray(new String[0]))) {
                int keyIdx = c != null ? c.getColumnIndex("dedup_key") : -1;
                while (c != null && keyIdx >= 0 && c.moveToNext()) {
                    StringBuilder detail = new StringBuilder();
                    for (int col = 0; col < c.getColumnCount(); col++) {
                        if (col == keyIdx || c.getType(col) != Cursor.FIELD_TYPE_INTEGER) continue;
                        long v = c.getLong(col);
                        if (v == 0L) continue;
                        if (detail.length() > 0) detail.append(", ");
                        detail.append(c.getColumnName(col)).append('=').append(v);
                    }
                    out.put(c.getString(keyIdx), detail.toString());
                }
            } catch (Throwable ignored) {}
        }
        return out;
    }

    private static String dcimFolderCheck(SQLiteDatabase db, Set<String> local, String pathCol) {
        if (pathCol == null || !local.contains("in_camera_folder") || !local.contains("folder_name")) return "";
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT folder_name, COUNT(*), SUM(CASE WHEN in_camera_folder != 0 THEN 1 ELSE 0 END) FROM local_media"
                + " WHERE LOWER(" + pathCol + ") LIKE '%/dcim/%' AND LOWER(" + pathCol + ") NOT LIKE '%/dcim/camera/%'"
                + (local.contains("trash_timestamp") ? " AND (trash_timestamp IS NULL OR trash_timestamp = 0)" : "")
                + " GROUP BY folder_name ORDER BY COUNT(*) DESC LIMIT 12";
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c != null && c.moveToNext()) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(c.isNull(0) ? "(no name)" : c.getString(0)).append(": ").append(c.getInt(2)).append(" of ")
                        .append(c.getInt(1)).append(" flagged as camera");
            }
        } catch (Throwable ignored) {}
        return sb.toString();
    }

    private static Set<String> columns(SQLiteDatabase db, String table) {
        Set<String> cols = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int idx = c != null ? c.getColumnIndex("name") : -1;
            while (c != null && idx >= 0 && c.moveToNext()) cols.add(c.getString(idx));
        } catch (Throwable ignored) {}
        return cols;
    }

    private static String first(Set<String> cols, String... candidates) {
        for (String c : candidates) if (cols.contains(c)) return c;
        return null;
    }
}

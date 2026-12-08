package app.morphe.extension.shared.patches.library;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.shared.Logger;

/**
 * Runtime manager for Library Power v1:
 * <ul>
 *   <li>Stock-first toggle ({@link #PREF_KEY_ENABLED}, default {@code false})</li>
 *   <li>Strictly read-only scan of {@link MediaStore.Files} + read-only {@code gphotos*.db}
 *       {@code remote_media} cross-reference + readable adjacent Takeout {@code .json} sidecars</li>
 *   <li>Atomic, bounded v1 JSON manifest export into app-private {@code files/morphe_exports/}</li>
 * </ul>
 *
 * <p>Zero destructive mutations and zero Locked Folder reads.
 */
public final class LibraryPowerManager {

    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_ENABLED = "morphe_library_power_enabled";

    private static final String EXPORTS_DIR = "morphe_exports";
    private static final String MANIFEST_PREFIX = "library_manifest_";
    private static final String MANIFEST_SUFFIX = ".json";

    public static final int MAX_SCAN_ITEMS = 10_000;
    private static final int MAX_CLOUD_INDEX_ROWS = 150_000;
    private static final int MAX_EXPORT_FILES = 10;
    private static final long MAX_SIDECAR_BYTES = 64L * 1024L;

    private LibraryPowerManager() {
    }

    public static final class ScanResult {
        public final List<LibraryDateParser.MediaRecord> records;
        public final LibraryDateParser.LibrarySummary summary;
        public final long scannedAtMs;
        public final String cloudLedgerDb;
        public final boolean truncated;
        public final String warning;

        public ScanResult(List<LibraryDateParser.MediaRecord> records,
                          LibraryDateParser.LibrarySummary summary,
                          long scannedAtMs,
                          String cloudLedgerDb,
                          boolean truncated,
                          String warning) {
            this.records = records != null
                    ? Collections.unmodifiableList(new ArrayList<>(records))
                    : Collections.emptyList();
            this.summary = summary != null ? summary : LibraryDateParser.summarize(this.records);
            this.scannedAtMs = scannedAtMs;
            this.cloudLedgerDb = cloudLedgerDb != null ? cloudLedgerDb : "Unavailable";
            this.truncated = truncated;
            this.warning = warning;
        }
    }

    private static final class CloudBackupIndex {
        final Set<Long> backedUpMediaIds = new HashSet<>();
        final Set<String> backedUpPaths = new HashSet<>();
        final Set<String> backedUpNameSizes = new HashSet<>();
        final Set<String> backedUpNamesFallback = new HashSet<>();
        String primaryDb = "Unavailable";
        int primaryDbRows = 0;

        boolean isBackedUp(long mediaStoreId, String dataPath, String filename, long sizeBytes) {
            if (mediaStoreId > 0L && backedUpMediaIds.contains(mediaStoreId)) {
                return true;
            }
            if (dataPath != null && !dataPath.isEmpty() && backedUpPaths.contains(dataPath)) {
                return true;
            }
            if (filename != null && !filename.isEmpty()) {
                String lower = filename.toLowerCase(Locale.US);
                if (sizeBytes > 0L && backedUpNameSizes.contains(lower + "|" + sizeBytes)) {
                    return true;
                }
                if (backedUpNamesFallback.contains(lower)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        return prefs(context).getBoolean(PREF_KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(PREF_KEY_ENABLED, enabled).apply();
    }

    public static String getSummary(Context context) {
        return isEnabled(context)
                ? "Smart filters, date-drift audit & v1 manifest export active"
                : "Off — stock Google Photos library";
    }

    /**
     * Performs a read-only local audit of up to {@value #MAX_SCAN_ITEMS} newest images and videos
     * from {@link MediaStore.Files}, cross-referencing read-only {@code gphotos*.db}
     * {@code remote_media} rows and adjacent readable Takeout {@code .json} sidecars.
     */
    public static ScanResult scanLocalLibrary(Context context) {
        long now = System.currentTimeMillis();
        if (context == null) {
            return new ScanResult(Collections.emptyList(), LibraryDateParser.summarize(null),
                    now, "Unavailable", false, "Context unavailable");
        }

        Context appContext = context.getApplicationContext();
        CloudBackupIndex cloudIndex = buildReadOnlyCloudIndex(appContext);

        List<LibraryDateParser.MediaRecord> records = new ArrayList<>();
        boolean truncated = false;
        String warning = null;

        try {
            ContentResolver resolver = appContext.getContentResolver();
            Uri uri = MediaStore.Files.getContentUri("external");
            // Use API-1/API-11 column constants so query remains 100% minSdk 23 safe.
            String[] projection = new String[]{
                    MediaStore.Files.FileColumns._ID,
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Files.FileColumns.MIME_TYPE,
                    MediaStore.Files.FileColumns.SIZE,
                    MediaStore.Images.Media.DATE_TAKEN,
                    MediaStore.Files.FileColumns.DATA
            };
            String selection = "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                    + " OR " + MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO + ")";
            String sortOrder = MediaStore.Files.FileColumns.DATE_ADDED + " DESC";

            try (Cursor cursor = resolver.query(uri, projection, selection, null, sortOrder)) {
                if (cursor == null) {
                    warning = "MediaStore query returned no cursor (storage permission may be restricted)";
                } else {
                    int idCol = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID);
                    int nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
                    int bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                    int mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE);
                    int sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE);
                    int takenCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
                    int dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA);

                    while (cursor.moveToNext()) {
                        if (records.size() >= MAX_SCAN_ITEMS) {
                            truncated = true;
                            break;
                        }

                        long mediaId = (idCol >= 0 && !cursor.isNull(idCol)) ? cursor.getLong(idCol) : -1L;
                        String dataPath = (dataCol >= 0 && !cursor.isNull(dataCol)) ? cursor.getString(dataCol) : null;
                        String filename = (nameCol >= 0 && !cursor.isNull(nameCol)) ? cursor.getString(nameCol) : null;
                        if ((filename == null || filename.isEmpty()) && dataPath != null && !dataPath.isEmpty()) {
                            filename = new File(dataPath).getName();
                        }
                        if (filename == null) {
                            filename = "";
                        }
                        // Skip pending/trashed temporary MediaStore entries.
                        if (filename.startsWith(".trashed-") || filename.startsWith(".pending-")) {
                            continue;
                        }

                        String bucket = (bucketCol >= 0 && !cursor.isNull(bucketCol)) ? cursor.getString(bucketCol) : "";
                        if ((bucket == null || bucket.isEmpty()) && dataPath != null && !dataPath.isEmpty()) {
                            File parent = new File(dataPath).getParentFile();
                            bucket = parent != null ? parent.getName() : "";
                        }
                        String mime = (mimeCol >= 0 && !cursor.isNull(mimeCol)) ? cursor.getString(mimeCol) : "";
                        long sizeBytes = (sizeCol >= 0 && !cursor.isNull(sizeCol)) ? Math.max(0L, cursor.getLong(sizeCol)) : 0L;
                        long dateTakenMs = (takenCol >= 0 && !cursor.isNull(takenCol)) ? Math.max(0L, cursor.getLong(takenCol)) : 0L;

                        boolean cloudBackedUp = cloudIndex.isBackedUp(mediaId, dataPath, filename, sizeBytes);

                        LibraryDateParser.ParsedDate parsedDate = tryParseAdjacentTakeoutSidecar(dataPath);
                        if (parsedDate == null) {
                            parsedDate = LibraryDateParser.parseFromFilename(filename);
                        }
                        boolean hasDrift = parsedDate != null
                                && LibraryDateParser.hasDateDrift(dateTakenMs, parsedDate.epochMs);

                        records.add(new LibraryDateParser.MediaRecord(
                                filename,
                                bucket != null ? bucket : "",
                                mime != null ? mime : "",
                                sizeBytes,
                                dateTakenMs,
                                cloudBackedUp,
                                parsedDate,
                                hasDrift));
                    }
                }
            }
        } catch (SecurityException se) {
            warning = "Media read permission not granted (" + se.getClass().getSimpleName() + ")";
            Logger.printDebug(() -> "LibraryPowerManager.scanLocalLibrary permission denied: " + se.getMessage());
        } catch (Throwable t) {
            warning = "MediaStore scan error: " + t.getMessage();
            Logger.printException(() -> "LibraryPowerManager.scanLocalLibrary failed", t);
        }

        LibraryDateParser.LibrarySummary summary = LibraryDateParser.summarize(records);
        return new ScanResult(records, summary, now, cloudIndex.primaryDb, truncated, warning);
    }

    /**
     * Atomically writes a versioned v1 JSON manifest to
     * {@code files/morphe_exports/library_manifest_<ts>.json} and prunes older manifests beyond
     * {@value #MAX_EXPORT_FILES}.
     */
    public static File saveManifestToPrivateDir(Context context, List<LibraryDateParser.MediaRecord> records) {
        if (context == null) {
            return null;
        }
        File tmp = null;
        try {
            File dir = new File(context.getApplicationContext().getFilesDir(), EXPORTS_DIR);
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }

            long now = System.currentTimeMillis();
            String json = LibraryDateParser.exportManifestJson(records, now);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

            tmp = new File(dir, "." + MANIFEST_PREFIX + now + ".tmp");
            File target = new File(dir, MANIFEST_PREFIX + now + MANIFEST_SUFFIX);

            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(bytes);
                fos.flush();
                try {
                    fos.getFD().sync();
                } catch (Throwable ignored) {
                }
            }

            if (!tmp.renameTo(target)) {
                tmp.delete();
                return null;
            }
            tmp = null;
            pruneOldExports(dir);
            return target;
        } catch (Throwable t) {
            if (tmp != null && tmp.exists()) {
                tmp.delete();
            }
            Logger.printException(() -> "LibraryPowerManager.saveManifestToPrivateDir failed", t);
            return null;
        }
    }

    private static CloudBackupIndex buildReadOnlyCloudIndex(Context context) {
        CloudBackupIndex index = new CloudBackupIndex();
        try {
            String[] dbs = context.databaseList();
            if (dbs == null) return index;

            for (String dbName : dbs) {
                if (dbName == null || !dbName.startsWith("gphotos") || !dbName.endsWith(".db")) {
                    continue;
                }
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.exists() || !dbFile.canRead()) {
                    continue;
                }

                SQLiteDatabase db = null;
                try {
                    db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY);
                    if (!hasTable(db, "remote_media")) {
                        continue;
                    }
                    int dbRows = 0;
                    String stateCond = hasColumn(db, "remote_media", "state") ? "rm.state = 0" : "1=1";

                    // 1. Exact join from local_media -> remote_media via dedup_key (highest precision).
                    if (hasTable(db, "local_media")
                            && hasColumn(db, "local_media", "dedup_key")
                            && hasColumn(db, "remote_media", "dedup_key")) {
                        boolean hasContentUri = hasColumn(db, "local_media", "content_uri");
                        String pathCol = firstExistingColumn(db, "local_media", "filepath", "_data", "file_path");
                        String idCol = firstExistingColumn(db, "local_media", "media_store_id", "local_media_store_id");

                        StringBuilder cols = new StringBuilder();
                        if (hasContentUri) cols.append("lm.content_uri");
                        else cols.append("NULL");
                        cols.append(", ");
                        if (pathCol != null) cols.append("lm.").append(pathCol);
                        else cols.append("NULL");
                        cols.append(", ");
                        if (idCol != null) cols.append("lm.").append(idCol);
                        else cols.append("NULL");

                        String sql = "SELECT " + cols
                                + " FROM local_media lm INNER JOIN remote_media rm ON lm.dedup_key = rm.dedup_key"
                                + " WHERE " + stateCond
                                + " LIMIT " + MAX_CLOUD_INDEX_ROWS;
                        try (Cursor c = db.rawQuery(sql, null)) {
                            if (c != null) {
                                while (c.moveToNext()) {
                                    dbRows++;
                                    String contentUri = !c.isNull(0) ? c.getString(0) : null;
                                    String path = !c.isNull(1) ? c.getString(1) : null;
                                    long storeId = !c.isNull(2) ? c.getLong(2) : -1L;
                                    if (storeId > 0L) {
                                        index.backedUpMediaIds.add(storeId);
                                    }
                                    long uriId = extractTrailingLongId(contentUri);
                                    if (uriId > 0L) {
                                        index.backedUpMediaIds.add(uriId);
                                    }
                                    if (path != null && !path.isEmpty()) {
                                        index.backedUpPaths.add(path);
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }

                    // 2. Fallback remote_media filename + size_bytes index.
                    if (hasColumn(db, "remote_media", "filename")) {
                        boolean hasSize = hasColumn(db, "remote_media", "size_bytes");
                        String sql = "SELECT rm.filename" + (hasSize ? ", rm.size_bytes" : ", 0")
                                + " FROM remote_media rm WHERE " + stateCond
                                + " AND rm.filename IS NOT NULL AND rm.filename != ''"
                                + " LIMIT " + MAX_CLOUD_INDEX_ROWS;
                        try (Cursor c = db.rawQuery(sql, null)) {
                            if (c != null) {
                                while (c.moveToNext()) {
                                    dbRows++;
                                    String fn = c.getString(0);
                                    long sz = !c.isNull(1) ? c.getLong(1) : 0L;
                                    if (fn == null || fn.isEmpty()) continue;
                                    String lower = fn.toLowerCase(Locale.US);
                                    if (hasSize && sz > 0L) {
                                        index.backedUpNameSizes.add(lower + "|" + sz);
                                    } else if (!hasSize) {
                                        index.backedUpNamesFallback.add(lower);
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }

                    if (dbRows > index.primaryDbRows || "Unavailable".equals(index.primaryDb)) {
                        index.primaryDbRows = dbRows;
                        index.primaryDb = dbName;
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (db != null) {
                        try {
                            db.close();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return index;
    }

    private static LibraryDateParser.ParsedDate tryParseAdjacentTakeoutSidecar(String mediaPath) {
        if (mediaPath == null || mediaPath.isEmpty()) {
            return null;
        }
        String[] candidates = buildSidecarCandidates(mediaPath);
        for (String candidatePath : candidates) {
            if (candidatePath == null) continue;
            try {
                File f = new File(candidatePath);
                if (!f.isFile() || !f.canRead()) continue;
                long len = f.length();
                if (len <= 0L || len > MAX_SIDECAR_BYTES) continue;
                String json = readSmallUtf8File(f, (int) len);
                LibraryDateParser.ParsedDate parsed = LibraryDateParser.parseFromTakeoutSidecarJson(json);
                if (parsed != null) {
                    return parsed;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String[] buildSidecarCandidates(String mediaPath) {
        String withoutExt = null;
        int dot = mediaPath.lastIndexOf('.');
        int slash = Math.max(mediaPath.lastIndexOf('/'), mediaPath.lastIndexOf('\\'));
        if (dot > slash && dot > 0) {
            withoutExt = mediaPath.substring(0, dot) + ".json";
        }
        return new String[]{
                mediaPath + ".json",
                mediaPath + ".supplemental-metadata.json",
                withoutExt
        };
    }

    private static String readSmallUtf8File(File file, int size) throws Exception {
        byte[] buf = new byte[size];
        try (FileInputStream fis = new FileInputStream(file)) {
            int offset = 0;
            while (offset < buf.length) {
                int read = fis.read(buf, offset, buf.length - offset);
                if (read < 0) break;
                offset += read;
            }
            return new String(buf, 0, offset, StandardCharsets.UTF_8);
        }
    }

    private static void pruneOldExports(File dir) {
        File[] files = dir.listFiles((d, name) -> name.startsWith(MANIFEST_PREFIX) && name.endsWith(MANIFEST_SUFFIX));
        if (files != null && files.length > MAX_EXPORT_FILES) {
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (int i = MAX_EXPORT_FILES; i < files.length; i++) {
                files[i].delete();
            }
        }
        File[] temps = dir.listFiles((d, name) -> name.startsWith("." + MANIFEST_PREFIX) && name.endsWith(".tmp"));
        if (temps != null) {
            for (File t : temps) {
                t.delete();
            }
        }
    }

    private static boolean hasTable(SQLiteDatabase db, String table) {
        try (Cursor c = db.rawQuery(
                "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
                new String[]{table})) {
            return c != null && c.moveToFirst();
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean hasColumn(SQLiteDatabase db, String table, String column) {
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            if (c != null) {
                int nameIdx = c.getColumnIndex("name");
                while (c.moveToNext()) {
                    if (nameIdx >= 0 && column.equalsIgnoreCase(c.getString(nameIdx))) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static String firstExistingColumn(SQLiteDatabase db, String table, String... candidates) {
        for (String col : candidates) {
            if (hasColumn(db, table, col)) {
                return col;
            }
        }
        return null;
    }

    private static long extractTrailingLongId(String uri) {
        if (uri == null || uri.isEmpty()) return -1L;
        int slash = uri.lastIndexOf('/');
        if (slash < 0 || slash + 1 >= uri.length()) return -1L;
        String tail = uri.substring(slash + 1);
        for (int i = 0; i < tail.length(); i++) {
            char c = tail.charAt(i);
            if (c < '0' || c > '9') return -1L;
        }
        try {
            return Long.parseLong(tail);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}

import app.morphe.extension.shared.patches.backup.health.BackupFailureParser;
import app.morphe.extension.shared.patches.developer.FlagSnapshotCodec;
import app.morphe.extension.shared.patches.network.FullSpeedSchedule;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Offline unit & invariant regression tests for GPhotos Ultimate features:
 * - Full-Speed Background Network scheduler & policy gates
 * - Backup Health failure classifier & summary counts
 * - Developer Mode Phenotype flag snapshot codec & diff engine
 * - Repository manifest, settings, and hygiene invariants
 */
public final class UltimateFeaturesTest {
    private static int checks = 0;

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }

    private static void testFullSpeedSchedule() {
        // 1. Normalization
        check(FullSpeedSchedule.normalizeMinutes(0) == 0, "normalize 0");
        check(FullSpeedSchedule.normalizeMinutes(1439) == 1439, "normalize 1439");
        check(FullSpeedSchedule.normalizeMinutes(1440) == 0, "normalize 1440 wraps to 0");
        check(FullSpeedSchedule.normalizeMinutes(-60) == 1380, "normalize -60 wraps to 23:00");
        check(FullSpeedSchedule.normalizeMinutes(1500) == 60, "normalize 1500 wraps to 01:00");

        // 2. Same-day window: 09:00 (540) to 17:00 (1020)
        check(!FullSpeedSchedule.isWithinWindow(539, 540, 1020), "08:59 outside 09:00-17:00");
        check(FullSpeedSchedule.isWithinWindow(540, 540, 1020), "09:00 inclusive in 09:00-17:00");
        check(FullSpeedSchedule.isWithinWindow(720, 540, 1020), "12:00 inside 09:00-17:00");
        check(FullSpeedSchedule.isWithinWindow(1019, 540, 1020), "16:59 inside 09:00-17:00");
        check(!FullSpeedSchedule.isWithinWindow(1020, 540, 1020), "17:00 exclusive in 09:00-17:00");
        check(!FullSpeedSchedule.isWithinWindow(0, 540, 1020), "00:00 outside 09:00-17:00");

        // 3. Overnight wrap-around window: 23:00 (1380) to 07:00 (420)
        check(!FullSpeedSchedule.isWithinWindow(1379, 1380, 420), "22:59 outside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(1380, 1380, 420), "23:00 inclusive in 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(1439, 1380, 420), "23:59 inside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(0, 1380, 420), "00:00 inside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(180, 1380, 420), "03:00 inside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(419, 1380, 420), "06:59 inside 23:00-07:00");
        check(!FullSpeedSchedule.isWithinWindow(420, 1380, 420), "07:00 exclusive in 23:00-07:00");
        check(!FullSpeedSchedule.isWithinWindow(720, 1380, 420), "12:00 outside 23:00-07:00");

        // 4. 24-hour window (start == end)
        check(FullSpeedSchedule.isWithinWindow(0, 600, 600), "equal start/end is always active (00:00)");
        check(FullSpeedSchedule.isWithinWindow(600, 600, 600), "equal start/end is always active (10:00)");
        check(FullSpeedSchedule.isWithinWindow(1439, 0, 0), "00:00-00:00 always active");

        // 5. Minutes until next transition
        check(FullSpeedSchedule.minutesUntilNextTransition(600, 540, 1020) == 420, "10:00 -> 17:00 = 420m");
        check(FullSpeedSchedule.minutesUntilNextTransition(1200, 540, 1020) == 780, "20:00 -> next 09:00 = 780m");
        check(FullSpeedSchedule.minutesUntilNextTransition(1410, 1380, 420) == 450, "23:30 -> 07:00 = 450m");
        check(FullSpeedSchedule.minutesUntilNextTransition(120, 1380, 420) == 300, "02:00 -> 07:00 = 300m");
        check(FullSpeedSchedule.minutesUntilNextTransition(720, 1380, 420) == 660, "12:00 -> 23:00 = 660m");
        check(FullSpeedSchedule.minutesUntilNextTransition(300, 600, 600) == 0, "24h window has 0 transition");

        // 6. Policy gate evaluation & strict stock-first OFF invariant
        check(!FullSpeedSchedule.shouldBoostNow(false, false, 720, 1380, 420, false, true, false, true),
                "Master OFF must always disable boost");
        check(!FullSpeedSchedule.shouldBoostNow(false, true, 1400, 1380, 420, false, true, false, true),
                "Master OFF must ignore active schedule window");
        check(FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, true, true, false, false),
                "Master ON + always + Wi-Fi connected => boost active");
        check(!FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, true, false, false, true),
                "Wi-Fi only guard blocks boost on mobile data");
        check(FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, false, false, false, false),
                "Wi-Fi only OFF allows boost on mobile data");
        check(!FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, false, true, true, false),
                "Charging only guard blocks boost on battery");
        check(FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, true, true, true, true),
                "Wi-Fi + charging guards satisfied => boost active");
        check(!FullSpeedSchedule.shouldBoostNow(true, true, 720, 1380, 420, true, true, false, false),
                "Scheduled mode outside window => standby");
        check(FullSpeedSchedule.shouldBoostNow(true, true, 1400, 1380, 420, true, true, false, false),
                "Scheduled mode inside overnight window => active");

        // 7. Formatting helpers
        check("00:00".equals(FullSpeedSchedule.formatTime(0)), "format 00:00");
        check("07:05".equals(FullSpeedSchedule.formatTime(425)), "format 07:05");
        check("23:00".equals(FullSpeedSchedule.formatTime(1380)), "format 23:00");
        check("23:00 – 07:00".equals(FullSpeedSchedule.formatWindow(1380, 420)), "format overnight window");
        check("24h (Always)".equals(FullSpeedSchedule.formatWindow(0, 0)), "format 24h window");
        check(FullSpeedSchedule.formatBytes(0).equals("0 B"), "format 0 B");
        check(FullSpeedSchedule.formatBytes(1536).contains("KB"), "format KB");
        check(FullSpeedSchedule.formatBytes(5 * 1024 * 1024L).contains("MB"), "format MB");
        check(FullSpeedSchedule.formatBytesPerSec(2 * 1024 * 1024L).contains("MB/s"), "format MB/s");
    }

    private static void testBackupFailureParser() {
        check(BackupFailureParser.parse(null).isEmpty(), "null log lines return empty");
        check(BackupFailureParser.parse(Collections.emptyList()).isEmpty(), "empty log lines return empty");

        List<String> lines = Arrays.asList(
                "12-07 10:00:00.000 I/MORPHE_BACKUP: [sanitizeGmsBackupSettings] SUCCESS: enabled=true",
                "12-07 10:00:01.000 E/OtherTag: Unrelated error",
                "12-07 10:00:02.000 E/MORPHE_BACKUP: Pixel spoof identity mismatch failed",
                "12-07 10:00:03.000 E/MORPHE_BACKUP: resolveBackupAccount returned -1 for GmsCore auth error",
                "12-07 10:00:04.000 E/MORPHE_BACKUP: Storage full quota exceeded error",
                "12-07 10:00:05.000 E/MORPHE_BACKUP: SecurityException permission denied reading media",
                "12-07 10:00:06.000 E/MORPHE_BACKUP: Socket timeout while connecting to upload host",
                "12-07 10:00:07.000 E/MORPHE_BACKUP: HTTP 503 server unavailable rejected upload",
                "12-07 10:00:08.000 E/MORPHE_BACKUP: Unexpected exception during stage"
        );
        List<BackupFailureParser.Failure> parsed = BackupFailureParser.parse(lines);
        check(parsed.size() == 7, "expected 7 parsed errors, got " + parsed.size());
        check(BackupFailureParser.CATEGORY_IDENTITY.equals(parsed.get(0).category), "cat Identity");
        check(BackupFailureParser.CATEGORY_ACCOUNT.equals(parsed.get(1).category), "cat Account");
        check(BackupFailureParser.CATEGORY_QUOTA.equals(parsed.get(2).category), "cat Quota");
        check(BackupFailureParser.CATEGORY_PERMISSION.equals(parsed.get(3).category), "cat Permission");
        check(BackupFailureParser.CATEGORY_NETWORK.equals(parsed.get(4).category), "cat Network");
        check(BackupFailureParser.CATEGORY_SERVER.equals(parsed.get(5).category), "cat Server");
        check(BackupFailureParser.CATEGORY_OTHER.equals(parsed.get(6).category), "cat Other");

        Map<String, Integer> summary = BackupFailureParser.summarizeByCategory(parsed);
        check(summary.size() == 7, "summary has 7 distinct categories");
        check(Integer.valueOf(1).equals(summary.get(BackupFailureParser.CATEGORY_NETWORK)), "network count = 1");
    }

    private static void testFlagSnapshotCodec() {
        Map<String, Object> base = new LinkedHashMap<>();
        base.put("45763041", Boolean.TRUE);
        base.put("3013", Long.valueOf(1L));
        base.put("3649", Float.valueOf(-1.672f));
        base.put("45659267", "hello \"quoted\"\nline2");
        base.put("_internal_skip", Boolean.TRUE);

        String json = FlagSnapshotCodec.encode("Before test", 1733590000000L, base);
        check(json.contains("\"label\":\"Before test\""), "snapshot includes label");
        check(!json.contains("_internal_skip"), "internal _ keys excluded from snapshots");

        FlagSnapshotCodec.Snapshot decoded = FlagSnapshotCodec.decode(json);
        check(decoded != null, "decode succeeds");
        check("Before test".equals(decoded.label), "decoded label matches");
        check(decoded.timestampMs == 1733590000000L, "decoded timestamp matches");
        check(Boolean.TRUE.equals(decoded.flags.get("45763041")), "decoded boolean matches");
        check(Long.valueOf(1L).equals(decoded.flags.get("3013")), "decoded long matches");
        check("hello \"quoted\"\nline2".equals(decoded.flags.get("45659267")), "decoded escaped string matches");

        Map<String, Object> current = new LinkedHashMap<>();
        current.put("45763041", Boolean.FALSE); // changed
        current.put("3013", Long.valueOf(1L));  // unchanged
        current.put("45754250", Boolean.FALSE); // added
        // 3649 and 45659267 removed

        FlagSnapshotCodec.Diff diff = FlagSnapshotCodec.diff(decoded.flags, current);
        check(diff.added.size() == 1 && diff.added.containsKey("45754250"), "diff added = 1");
        check(diff.removed.size() == 2 && diff.removed.containsKey("3649") && diff.removed.containsKey("45659267"), "diff removed = 2");
        check(diff.changed.size() == 1 && diff.changed.containsKey("45763041"), "diff changed = 1");
        check(!diff.isEmpty(), "diff non-empty");

        FlagSnapshotCodec.Diff emptyDiff = FlagSnapshotCodec.diff(decoded.flags, decoded.flags);
        check(emptyDiff.isEmpty(), "identical maps produce empty diff");
    }

    private static void testRepositoryInvariants(Path repoDir) throws Exception {
        String sharedPatch = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/extension/SharedExtensionPatch.kt"),
                StandardCharsets.UTF_8);
        check(sharedPatch.contains("FullSpeedNetworkService"), "SharedExtensionPatch must declare FullSpeedNetworkService");
        check(sharedPatch.contains("FullSpeedScheduleReceiver"), "SharedExtensionPatch must declare FullSpeedScheduleReceiver");
        check(sharedPatch.contains("dataSync"), "FullSpeedNetworkService must declare dataSync foregroundServiceType");

        String settingsScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/MorpheSettingsScreen.java"),
                StandardCharsets.UTF_8);
        check(settingsScreen.contains("mjyoke1111/gphotos-ultimate"), "MorpheSettingsScreen GITHUB_URL must point to gphotos-ultimate");
        check(settingsScreen.contains("Full-Speed Background Network"), "MorpheSettingsScreen must expose Full-Speed Background Network");
        check(settingsScreen.contains("Flag Snapshots"), "MorpheSettingsScreen must expose Developer Flag Snapshots");

        String verifyScript = Files.readString(repoDir.resolve("scripts/verify-bindings.sh"), StandardCharsets.UTF_8);
        check(!verifyScript.contains("/home/akashsriram/"), "verify-bindings.sh must not hardcode developer paths");

        // Regression guards for Android cold-start startForegroundService() 5-second timeout safety
        String netManager = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/network/FullSpeedNetworkManager.java"),
                StandardCharsets.UTF_8);
        check(netManager.contains("postDelayed") && netManager.contains("sInitScheduled"),
                "FullSpeedNetworkManager.init must defer cold-start syncState onto main looper once");
        check(netManager.contains("if (sServiceRunning)") && netManager.contains("refreshIfRunning()"),
                "FullSpeedNetworkManager.startService must avoid redundant startForegroundService calls");
        check(netManager.contains("catch (IllegalStateException"),
                "FullSpeedNetworkManager.startService must try startService() first and fall back on IllegalStateException");
        check(netManager.contains("public static void applyConfig("),
                "FullSpeedNetworkManager must expose atomic applyConfig");

        String netService = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/network/FullSpeedNetworkService.java"),
                StandardCharsets.UTF_8);
        int onCreateIdx = netService.indexOf("public void onCreate()");
        int onStartIdx = netService.indexOf("public int onStartCommand(");
        check(onCreateIdx >= 0 && onStartIdx > onCreateIdx
                        && netService.substring(onCreateIdx, onStartIdx).contains("startAsForeground("),
                "FullSpeedNetworkService.onCreate must promote to foreground immediately");
        check(!netService.contains("return START_STICKY;"),
                "FullSpeedNetworkService must use START_NOT_STICKY to avoid cold-restart RemoteServiceException loops");
        check(!netService.contains("getApplicationInfo().icon"),
                "FullSpeedNetworkService must use a monochrome vector status-bar icon, not launcher adaptive icon");
        check(netService.contains("public void onTimeout(int startId, int fgsType)"),
                "FullSpeedNetworkService must handle Android 15+ dataSync FGS timeout gracefully");
    }

    public static void main(String[] args) throws Exception {
        Path repoDir = Paths.get("").toAbsolutePath();
        testFullSpeedSchedule();
        testBackupFailureParser();
        testFlagSnapshotCodec();
        testRepositoryInvariants(repoDir);
        System.out.println("Passed " + checks + " GPhotos Ultimate checks.");
    }
}

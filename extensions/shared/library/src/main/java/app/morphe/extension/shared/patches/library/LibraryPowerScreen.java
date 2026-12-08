package app.morphe.extension.shared.patches.library;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Material 3 dialog for Library Power v1:
 * Smart Local Filters, Filename/Takeout Date-Drift Dry-Run Preview, and Versioned Manifest Exporter.
 *
 * <p>100% read-only local analysis + app-private/clipboard export. Zero destructive mutations.
 */
public final class LibraryPowerScreen {

    private static final int MAX_PREVIEW_DRIFT_EXAMPLES = 5;

    private LibraryPowerScreen() {
    }

    public static void showLibraryPowerDialog(Activity activity, Theme theme, Runnable onUpdated) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        Theme effectiveTheme = theme != null ? theme : Theme.get(activity);
        float density = activity.getResources().getDisplayMetrics().density;

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (18 * density));
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (420 * density)));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (20 * density));
        scroll.addView(layout);

        // Master stock-first switch row
        addMasterSwitchRow(activity, layout, density, effectiveTheme, onUpdated);

        // 1. Smart Library Views Card
        TextView tvViewsBody = addInfoCard(activity, layout, density, effectiveTheme,
                "Smart Library Views",
                "Scanning local MediaStore & read-only Photos ledger...");

        // 2. Date-Restore Preview Card (Dry-Run)
        TextView tvDriftBody = addInfoCard(activity, layout, density, effectiveTheme,
                "Date-Restore Preview (Dry-Run)",
                "Scanning local MediaStore & read-only Photos ledger...");

        // 3. Migration Manifest (v1) Card + Pill button
        LinearLayout manifestCard = createCardContainer(activity, density, effectiveTheme);
        TextView tvManifestTitle = createCardTitle(activity, effectiveTheme, "Migration Manifest (v1)");
        manifestCard.addView(tvManifestTitle);

        TextView tvManifestSub = createCardBody(activity, density, effectiveTheme,
                "Exports a read-only Immich/PhotoPrism-ready JSON manifest to app-private storage (files/morphe_exports/) and copies a summary to your clipboard.");
        manifestCard.addView(tvManifestSub);

        TextView btnExportPill = new TextView(activity);
        btnExportPill.setText("Export Manifest");
        btnExportPill.setTextSize(13f);
        btnExportPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btnExportPill.setGravity(Gravity.CENTER);
        btnExportPill.setTextColor(effectiveTheme.onPrimary);
        int pillPadH = (int) (16 * density);
        int pillPadV = (int) (10 * density);
        btnExportPill.setPadding(pillPadH, pillPadV, pillPadH, pillPadV);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setCornerRadius(18 * density);
        pillBg.setColor(effectiveTheme.primary);
        btnExportPill.setBackground(pillBg);
        btnExportPill.setClickable(true);
        btnExportPill.setFocusable(true);
        btnExportPill.setAlpha(0.55f);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.setMargins(0, (int) (10 * density), 0, 0);
        btnExportPill.setLayoutParams(pillLp);
        manifestCard.addView(btnExportPill);
        layout.addView(manifestCard);

        // Provenance footer
        TextView provenance = new TextView(activity);
        provenance.setText("Read-only local analysis of Android MediaStore & Photos SQLite (Locked Folder excluded). Zero media files or cloud timestamps are modified.");
        provenance.setTextSize(11f);
        provenance.setTextColor(effectiveTheme.textSecondary);
        provenance.setLineSpacing(0, 1.2f);
        layout.addView(provenance);

        final AtomicBoolean dismissed = new AtomicBoolean(false);
        final AtomicBoolean exporting = new AtomicBoolean(false);
        final AtomicReference<LibraryPowerManager.ScanResult> scanRef = new AtomicReference<>(null);
        final Handler mainHandler = new Handler(Looper.getMainLooper());

        btnExportPill.setOnClickListener(v -> {
            LibraryPowerManager.ScanResult current = scanRef.get();
            if (current == null) {
                Toast.makeText(activity, "Scan still in progress — please wait", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!exporting.compareAndSet(false, true)) {
                return;
            }
            btnExportPill.setText("Exporting...");
            btnExportPill.setAlpha(0.65f);
            Context appCtx = activity.getApplicationContext();

            new Thread(() -> {
                File exported = LibraryPowerManager.saveManifestToPrivateDir(appCtx, current.records);
                mainHandler.post(() -> {
                    exporting.set(false);
                    if (dismissed.get() || activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    btnExportPill.setText("Export Manifest");
                    btnExportPill.setAlpha(1.0f);
                    if (exported != null) {
                        String clipSummary = "GPhotos Ultimate Manifest v" + LibraryDateParser.MANIFEST_VERSION
                                + " | items=" + current.summary.totalItems
                                + " | driftedDates=" + current.summary.driftedDateCount
                                + " | path=" + exported.getAbsolutePath();
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("GPhotos Ultimate Library Manifest", clipSummary));
                        }
                        tvManifestSub.setText("Saved: " + exported.getName()
                                + "\nPath: " + exported.getAbsolutePath()
                                + "\nSummary & path copied to clipboard.");
                        Toast.makeText(activity,
                                "Manifest exported (" + current.summary.totalItems + " items) & copied to clipboard",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(activity, "Failed to save library manifest", Toast.LENGTH_SHORT).show();
                    }
                });
            }, "MorpheLibraryManifestExport").start();
        });

        Dialog dialog = PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Library Power",
                scroll,
                "Rescan",
                () -> showLibraryPowerDialog(activity, effectiveTheme, onUpdated)
        );
        dialog.setOnDismissListener(d -> dismissed.set(true));
        dialog.show();

        // Async live read-only scan on open
        Context appCtx = activity.getApplicationContext();
        new Thread(() -> {
            LibraryPowerManager.ScanResult result = LibraryPowerManager.scanLocalLibrary(appCtx);
            mainHandler.post(() -> {
                if (dismissed.get() || activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                scanRef.set(result);
                btnExportPill.setAlpha(1.0f);
                tvViewsBody.setText(formatSmartViewsText(result));
                tvDriftBody.setText(formatDateDriftPreviewText(result));
            });
        }, "MorpheLibraryPowerScan").start();
    }

    private static String formatSmartViewsText(LibraryPowerManager.ScanResult result) {
        LibraryDateParser.LibrarySummary s = result.summary;
        StringBuilder sb = new StringBuilder();
        sb.append("Screenshots: ").append(s.screenshotCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.screenshotBytes)).append(")\n");
        sb.append("Messaging Media (WhatsApp/Telegram): ").append(s.messagingCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.messagingBytes)).append(")\n");
        sb.append("Large Videos (>50 MB): ").append(s.largeVideoCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.largeVideoBytes)).append(")\n");
        sb.append("Local-Only Unbacked-Up: ").append(s.localOnlyCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.localOnlyBytes)).append(")\n");
        sb.append("Total Local Library: ").append(s.totalItems)
                .append(" items (").append(LibraryDateParser.formatBytes(s.totalBytes)).append(')');
        if (result.truncated) {
            sb.append(" [newest ").append(LibraryPowerManager.MAX_SCAN_ITEMS).append("]");
        }
        sb.append("\nCloud Ledger: ").append(result.cloudLedgerDb);
        if (result.warning != null && !result.warning.isEmpty()) {
            sb.append("\nNote: ").append(result.warning);
        }
        return sb.toString();
    }

    private static String formatDateDriftPreviewText(LibraryPowerManager.ScanResult result) {
        LibraryDateParser.LibrarySummary s = result.summary;
        if (s.driftedDateCount == 0) {
            return "0 items with >24h capture-date drift detected across " + s.totalItems
                    + " scanned local items (filename & Takeout sidecar vs MediaStore DATE_TAKEN).";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(s.driftedDateCount).append(" item").append(s.driftedDateCount == 1 ? "" : "s")
                .append(" with >24h capture-date drift (dry-run preview):\n");

        List<LibraryDateParser.MediaRecord> samples = s.driftedSamples;
        int limit = Math.min(MAX_PREVIEW_DRIFT_EXAMPLES, samples.size());
        for (int i = 0; i < limit; i++) {
            LibraryDateParser.MediaRecord rec = samples.get(i);
            String currentStr = rec.dateTakenMs > 0L
                    ? LibraryDateParser.formatUtc(rec.dateTakenMs)
                    : "Missing DATE_TAKEN";
            String parsedStr = rec.parsedDate != null
                    ? rec.parsedDate.formattedUtc + " [" + rec.parsedDate.source + "]"
                    : "Unknown";
            sb.append("\n• ").append(rec.filename)
                    .append("\n  ").append(currentStr).append(" → ").append(parsedStr);
        }
        if (s.driftedDateCount > limit) {
            sb.append("\n\n+ ").append(s.driftedDateCount - limit)
                    .append(" more drifted items included in v1 manifest export.");
        }
        return sb.toString();
    }

    private static void addMasterSwitchRow(Activity activity, LinearLayout parent, float density,
                                           Theme theme, Runnable onUpdated) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (4 * density), 0, (int) (10 * density));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Enable Library Power");
        tvTitle.setTextSize(14.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.textPrimary);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(LibraryPowerManager.getSummary(activity));
        tvSub.setTextSize(12f);
        tvSub.setTextColor(theme.textSecondary);
        tvSub.setLineSpacing(0, 1.15f);
        textCol.addView(tvSub);

        Switch sw = new Switch(activity);
        sw.setChecked(LibraryPowerManager.isEnabled(activity));
        sw.setOnCheckedChangeListener((btn, checked) -> {
            LibraryPowerManager.setEnabled(activity, checked);
            tvSub.setText(LibraryPowerManager.getSummary(activity));
            if (onUpdated != null) {
                onUpdated.run();
            }
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins((int) (10 * density), 0, 0, 0);
        sw.setLayoutParams(swLp);

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        parent.addView(row);
    }

    private static LinearLayout createCardContainer(Activity activity, float density, Theme theme) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (13 * density);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(12 * density);
        bg.setColor(theme.surfaceContainer);
        bg.setStroke((int) (1 * density), theme.isDark ? 0x22FFFFFF : 0x14000000);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (10 * density));
        card.setLayoutParams(lp);
        return card;
    }

    private static TextView createCardTitle(Activity activity, Theme theme, String title) {
        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(14f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.primary);
        return tvTitle;
    }

    private static TextView createCardBody(Activity activity, float density, Theme theme, String body) {
        TextView tvBody = new TextView(activity);
        tvBody.setText(body);
        tvBody.setTextSize(12.2f);
        tvBody.setTextColor(theme.textPrimary);
        tvBody.setLineSpacing(0, 1.25f);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.setMargins(0, (int) (4 * density), 0, 0);
        tvBody.setLayoutParams(bLp);
        return tvBody;
    }

    private static TextView addInfoCard(Activity activity, LinearLayout parent, float density,
                                        Theme theme, String title, String body) {
        LinearLayout card = createCardContainer(activity, density, theme);
        card.addView(createCardTitle(activity, theme, title));
        TextView tvBody = createCardBody(activity, density, theme, body);
        card.addView(tvBody);
        parent.addView(card);
        return tvBody;
    }
}

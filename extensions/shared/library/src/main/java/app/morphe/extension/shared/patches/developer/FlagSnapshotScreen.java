package app.morphe.extension.shared.patches.developer;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Material 3 dialog for Developer Mode Phenotype Flag Snapshots, live Diff, and 1-Tap Rollback.
 */
public final class FlagSnapshotScreen {

    private FlagSnapshotScreen() {
    }

    public static void showSnapshotsDialog(Activity activity, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        List<FlagSnapshotManager.SavedSnapshot> snapshots = FlagSnapshotManager.listSnapshots(activity);

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (360 * density)));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (12 * density));
        scroll.addView(layout);

        TextView intro = new TextView(activity);
        intro.setText("Save your active Phenotype overrides before experimenting. Tap any snapshot to diff changes against current state or restore in one tap.");
        intro.setTextSize(12.5f);
        intro.setTextColor(theme.textSecondary);
        intro.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams introLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        introLp.setMargins(0, 0, 0, (int) (12 * density));
        intro.setLayoutParams(introLp);
        layout.addView(intro);

        if (snapshots.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText("No snapshots saved yet. Tap \"Save Snapshot\" below to capture your current Phenotype flag state.");
            empty.setTextSize(13f);
            empty.setTextColor(theme.textPrimary);
            layout.addView(empty);
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.US);
            for (FlagSnapshotManager.SavedSnapshot saved : snapshots) {
                FlagSnapshotCodec.Diff diff = FlagSnapshotManager.diffAgainstCurrent(activity, saved.snapshot);

                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                int pad = (int) (12 * density);
                card.setPadding(pad, pad, pad, pad);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(12 * density);
                bg.setColor(theme.surfaceContainer);
                bg.setStroke((int) (1 * density), theme.isDark ? 0x22FFFFFF : 0x16000000);
                card.setBackground(bg);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.setMargins(0, 0, 0, (int) (8 * density));
                card.setLayoutParams(clp);

                TextView title = new TextView(activity);
                title.setText(saved.snapshot.label);
                title.setTextSize(14.5f);
                title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                title.setTextColor(theme.textPrimary);
                card.addView(title);

                String delta = diff.isEmpty()
                        ? "Matches current flags"
                        : "+" + diff.added.size() + " added • -" + diff.removed.size() + " removed • ~" + diff.changed.size() + " modified";
                TextView sub = new TextView(activity);
                sub.setText(sdf.format(new Date(saved.snapshot.timestampMs))
                        + " • " + saved.snapshot.flags.size() + " flags\n" + delta);
                sub.setTextSize(12f);
                sub.setTextColor(theme.textSecondary);
                sub.setLineSpacing(0, 1.15f);
                card.addView(sub);

                card.setClickable(true);
                card.setOnClickListener(v -> showDiffAndRestoreDialog(activity, theme, saved, diff));
                layout.addView(card);
            }
        }

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Flag Snapshots & Diff",
                scroll,
                "Save Snapshot",
                () -> {
                    FlagSnapshotManager.SavedSnapshot created = FlagSnapshotManager.saveSnapshot(activity, null);
                    if (created != null) {
                        Toast.makeText(activity,
                                "Saved snapshot (" + created.snapshot.flags.size() + " flags)",
                                Toast.LENGTH_SHORT).show();
                        showSnapshotsDialog(activity, theme);
                    } else {
                        Toast.makeText(activity, "Failed to save flag snapshot", Toast.LENGTH_SHORT).show();
                    }
                }
        ).show();
    }

    private static void showDiffAndRestoreDialog(Activity activity, Theme theme,
                                                 FlagSnapshotManager.SavedSnapshot saved,
                                                 FlagSnapshotCodec.Diff diff) {
        float density = activity.getResources().getDisplayMetrics().density;
        StringBuilder sb = new StringBuilder();
        sb.append("Snapshot: ").append(saved.snapshot.label)
                .append(" (").append(saved.snapshot.flags.size()).append(" flags)\n\n");
        if (diff.isEmpty()) {
            sb.append("Current Phenotype overrides are identical to this snapshot.");
        } else {
            if (!diff.added.isEmpty()) {
                sb.append("ADDED SINCE SNAPSHOT (").append(diff.added.size()).append("):\n");
                for (Map.Entry<String, Object> e : diff.added.entrySet()) {
                    sb.append("  + ").append(e.getKey()).append(" = ").append(e.getValue())
                            .append(" [").append(FlagSnapshotCodec.getRiskLevel(e.getKey())).append("]\n");
                }
                sb.append('\n');
            }
            if (!diff.changed.isEmpty()) {
                sb.append("MODIFIED SINCE SNAPSHOT (").append(diff.changed.size()).append("):\n");
                for (Map.Entry<String, FlagSnapshotCodec.Change> e : diff.changed.entrySet()) {
                    sb.append("  ~ ").append(e.getKey()).append(": ")
                            .append(e.getValue().before).append(" → ").append(e.getValue().after)
                            .append(" [").append(FlagSnapshotCodec.getRiskLevel(e.getKey())).append("]\n");
                }
                sb.append('\n');
            }
            if (!diff.removed.isEmpty()) {
                sb.append("REMOVED SINCE SNAPSHOT (").append(diff.removed.size()).append("):\n");
                for (Map.Entry<String, Object> e : diff.removed.entrySet()) {
                    sb.append("  - ").append(e.getKey()).append(" (was ").append(e.getValue()).append(")\n");
                }
            }
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (300 * density)));
        TextView tv = new TextView(activity);
        tv.setText(sb.toString());
        tv.setTextSize(12f);
        tv.setTextColor(theme.textPrimary);
        tv.setPadding((int) (18 * density), (int) (6 * density), (int) (18 * density), (int) (12 * density));
        tv.setTextIsSelectable(true);
        scroll.addView(tv);

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Snapshot Diff",
                scroll,
                "Restore & Restart",
                () -> {
                    int count = FlagSnapshotManager.restoreSnapshot(activity, saved.snapshot);
                    Toast.makeText(activity, "Restored " + count + " flags! Restarting Photos...", Toast.LENGTH_SHORT).show();
                    DeviceSpoofHelper.restartApp(activity);
                }
        ).show();
    }
}

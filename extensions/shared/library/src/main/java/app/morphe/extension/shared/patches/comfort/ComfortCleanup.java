package app.morphe.extension.shared.patches.comfort;

import android.content.Context;
import android.content.SharedPreferences;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;

/**
 * Comfort & Cleanup — curated declutter toggles backed by registered Phenotype flags.
 *
 * <p>Every flag ID below is verified in {@code PhotoFlagsRegistry} / {@code FLAGS_348_CLASSIFICATION.md}.
 * The master switch defaults OFF. Individual choices are stored separately and their Phenotype
 * overrides are applied only while the master switch is ON; turning it off restores stock surfaces
 * without losing the user's filter selections.
 */
public final class ComfortCleanup {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    public static final String PREF_KEY_ENABLED = "morphe_comfort_cleanup_enabled";

    /** Memories: stacked Explore (Video Lane) feed card. */
    public static final String FLAG_MEMORIES_EXPLORE = "45763041";
    /** Memories: "Photo Puzzle — Let's play" mini-game card. */
    public static final String FLAG_PHOTO_PUZZLE = "45762615";
    /** Create tab: rotating storefront hero banner. */
    public static final String FLAG_HERO_BANNER = "45754250";
    /** Create tab: quick-action suggestion chips. */
    public static final String FLAG_SUGGESTION_CHIPS = "45774010";
    /** Create tab: Made For You promo carousel & suggestions shelf. */
    public static final String FLAG_MFY_PROMO_SHELF = "45815129";
    /** Account avatar: Google One subscriber ring highlight. */
    public static final String FLAG_GOOGLE_ONE_RING = "45531621";
    /** Account avatar: Google One blue aura subscriber ring. */
    public static final String FLAG_BLUE_AURA_RING = "45781251";

    public static final String[] ALL_DECLUTTER_FLAGS = new String[]{
            FLAG_MEMORIES_EXPLORE,
            FLAG_PHOTO_PUZZLE,
            FLAG_HERO_BANNER,
            FLAG_SUGGESTION_CHIPS,
            FLAG_MFY_PROMO_SHELF,
            FLAG_GOOGLE_ONE_RING,
            FLAG_BLUE_AURA_RING
    };

    private ComfortCleanup() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        migrateLegacySettings(context);
        return LocalLibraryIndex.morphePrefs(context).getBoolean(PREF_KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        migrateLegacySettings(context);
        SharedPreferences settings = LocalLibraryIndex.morphePrefs(context);
        SharedPreferences.Editor flagsEdit = PhenotypeFlagManager.getPrefs(context).edit();
        for (String flag : ALL_DECLUTTER_FLAGS) {
            if (enabled && settings.getBoolean(flag, false)) {
                flagsEdit.putBoolean(flag, false);
            } else {
                flagsEdit.remove(flag);
            }
        }
        flagsEdit.apply();
        settings.edit().putBoolean(PREF_KEY_ENABLED, enabled).apply();
    }

    /** Preserve previously selected filters while moving their master control to Morphe settings. */
    private static void migrateLegacySettings(Context context) {
        SharedPreferences settings = LocalLibraryIndex.morphePrefs(context);
        if (settings.contains(PREF_KEY_ENABLED)) return;
        SharedPreferences flags = PhenotypeFlagManager.getPrefs(context);
        SharedPreferences.Editor settingsEdit = settings.edit();
        SharedPreferences.Editor flagsEdit = flags.edit();
        boolean anySelected = false;
        for (String flag : ALL_DECLUTTER_FLAGS) {
            if (!flags.contains(flag)) continue;
            try {
                boolean selected = !flags.getBoolean(flag, true);
                settingsEdit.putBoolean(flag, selected);
                if (selected) {
                    anySelected = true;
                    flagsEdit.putBoolean(flag, false);
                } else {
                    flagsEdit.remove(flag);
                }
            } catch (ClassCastException ignored) {
                flagsEdit.remove(flag);
            }
        }
        settingsEdit.putBoolean(PREF_KEY_ENABLED, anySelected).apply();
        flagsEdit.apply();
    }

    /**
     * @return true when the user selected this filter, regardless of the master switch state.
     */
    public static boolean isQuiet(Context context, String flagId) {
        if (context == null || flagId == null) return false;
        migrateLegacySettings(context);
        return LocalLibraryIndex.morphePrefs(context).getBoolean(flagId, false);
    }

    public static void setQuiet(Context context, String flagId, boolean quiet) {
        if (context == null || flagId == null) return;
        migrateLegacySettings(context);
        SharedPreferences settings = LocalLibraryIndex.morphePrefs(context);
        settings.edit().putBoolean(flagId, quiet).apply();
        if (settings.getBoolean(PREF_KEY_ENABLED, false)) {
            SharedPreferences.Editor edit = PhenotypeFlagManager.getPrefs(context).edit();
            if (quiet) edit.putBoolean(flagId, false); else edit.remove(flagId);
            edit.apply();
        }
    }

    public static int activeCount(Context context) {
        int count = 0;
        for (String flag : ALL_DECLUTTER_FLAGS) {
            if (isQuiet(context, flag)) {
                count++;
            }
        }
        return count;
    }

    public static boolean anyActive(Context context) {
        return isEnabled(context) && activeCount(context) > 0;
    }

    public static void clearAll(Context context) {
        if (context == null) return;
        migrateLegacySettings(context);
        SharedPreferences.Editor settingsEdit = LocalLibraryIndex.morphePrefs(context).edit()
                .putBoolean(PREF_KEY_ENABLED, false);
        SharedPreferences.Editor flagsEdit = PhenotypeFlagManager.getPrefs(context).edit();
        for (String flag : ALL_DECLUTTER_FLAGS) {
            settingsEdit.remove(flag);
            flagsEdit.remove(flag);
        }
        settingsEdit.apply();
        flagsEdit.apply();
    }

    public static String getSummary(Context context) {
        if (!isEnabled(context)) {
            return "Off — stock Google Photos surfaces";
        }
        int count = activeCount(context);
        if (count == 0) {
            return "On — no declutter filters selected";
        }
        return count + " of " + ALL_DECLUTTER_FLAGS.length + " declutter filters active";
    }
}

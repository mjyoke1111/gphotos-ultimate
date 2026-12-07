package app.morphe.extension.shared.patches.comfort;

import android.content.Context;
import android.content.SharedPreferences;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;

/**
 * Comfort & Cleanup — declutter toggles.
 *
 * <p>Each toggle flips a single Phenotype flag that the app gates a noisy surface on
 * (Memories Explore lane, Photo Puzzle card, Create-tab hero banner, suggestion chips).
 * The flag ids are the ones already registered in {@code PhotoFlagsRegistry}, so the
 * mechanism is exactly the one the in-app Flag Manager uses — no new injection path.
 *
 * <p>Stock-first contract: nothing is written until the user toggles something. Turning a
 * toggle back off removes the override instead of writing the stock value, so the app
 * returns to whatever Google ships.
 */
public final class ComfortCleanup {

    /** Memories: stacked Explore (Video Lane) feed card. */
    public static final String FLAG_MEMORIES_EXPLORE = "45763041";
    /** Memories: "Photo Puzzle — Let's play" mini-game card. */
    public static final String FLAG_PHOTO_PUZZLE = "45762615";
    /** Create tab: dynamic hero banner. */
    public static final String FLAG_HERO_BANNER = "45754250";
    /** Create tab: quick-action suggestion chips. */
    public static final String FLAG_SUGGESTION_CHIPS = "45774010";

    private ComfortCleanup() {
    }

    /**
     * @return true when the suppression override is active for this flag.
     */
    public static boolean isQuiet(Context context, String flagId) {
        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
        if (!prefs.contains(flagId)) {
            return false;
        }
        try {
            return !prefs.getBoolean(flagId, true);
        } catch (ClassCastException e) {
            return false;
        }
    }

    public static void setQuiet(Context context, String flagId, boolean quiet) {
        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
        if (quiet) {
            prefs.edit().remove(flagId).putBoolean(flagId, false).apply();
        } else {
            prefs.edit().remove(flagId).apply();
        }
    }

    public static boolean anyActive(Context context) {
        return isQuiet(context, FLAG_MEMORIES_EXPLORE)
                || isQuiet(context, FLAG_PHOTO_PUZZLE)
                || isQuiet(context, FLAG_HERO_BANNER)
                || isQuiet(context, FLAG_SUGGESTION_CHIPS);
    }
}

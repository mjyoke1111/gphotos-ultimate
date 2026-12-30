/*
 * Adapted from https://github.com/MorpheApp/morphe-patches/pull/6876
 * GPL-3.0 + Section 7.
 */
package app.morphe.extension.shared.patches;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextThemeWrapper;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;

/**
 * Shown instead of the main activity when only legacy MicroG 7.x or older
 * ({@code app.revanced.android.gms}) is installed and Morphe MicroG 8.0+
 * ({@code app.morphe.android.gms}) is missing.
 */
public class OldMicroGActivity extends Activity {
    @Nullable
    private AlertDialog dialog;

    static void replaceApp(Activity mainActivity) {
        mainActivity.getApplicationContext().startActivity(
                Intent.makeRestartActivityTask(new ComponentName(mainActivity, OldMicroGActivity.class)));
        mainActivity.finish();
        System.exit(0);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Context themed = new ContextThemeWrapper(this, android.R.style.Theme_Material_NoActionBar);
            AlertDialog.Builder builder = new AlertDialog.Builder(themed)
                    .setTitle("New MicroG required")
                    .setMessage("This app now needs the new Morphe MicroG (8.0+), and no longer works "
                            + "with the old MicroG you have installed.\n\n"
                            + "The old MicroG cannot update to the new one. Tap below to open the website, "
                            + "then download and install the new MicroG.\n\n"
                            + "Do not uninstall the old MicroG first, so your accounts can be copied to "
                            + "the new MicroG.")
                    .setCancelable(false)
                    .setPositiveButton("Open Website", (d, w) -> GmsCoreSupportPatch.openGmsCoreDownload());
            dialog = MorpheUiPrimitives.showStyledAlertDialog(themed, builder);
            if (dialog != null) dialog.setCancelable(false);
        } catch (Exception ex) {
            Logger.printException(() -> "OldMicroGActivity onCreate failure", ex);
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
        super.onDestroy();
    }
}

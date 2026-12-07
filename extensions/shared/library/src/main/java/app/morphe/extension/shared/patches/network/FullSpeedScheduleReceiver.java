package app.morphe.extension.shared.patches.network;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import app.morphe.extension.shared.Logger;

/**
 * Non-exported broadcast receiver triggered at Full-Speed Network schedule window boundaries.
 */
public final class FullSpeedScheduleReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) return;
        Logger.printDebug(() -> "FullSpeedScheduleReceiver triggered: " + (intent != null ? intent.getAction() : "null"));
        FullSpeedNetworkManager.syncState(context);
    }
}

package app.morphe.extension.shared.patches.network;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import app.morphe.extension.shared.Logger;

/**
 * Non-exported broadcast receiver triggered at Full-Speed Network schedule window boundaries
 * ({@link FullSpeedNetworkManager#ACTION_SCHEDULE_TICK}) and timed boost expiration
 * ({@link FullSpeedNetworkManager#ACTION_TIMED_EXPIRE}).
 */
public final class FullSpeedScheduleReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) return;
        String action = intent != null ? intent.getAction() : "null";
        Logger.printDebug(() -> "FullSpeedScheduleReceiver triggered: " + action);
        FullSpeedNetworkManager.syncState(context);
    }
}

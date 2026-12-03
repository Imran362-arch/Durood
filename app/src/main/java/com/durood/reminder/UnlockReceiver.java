package com.durood.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class UnlockReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!context.getSharedPreferences("durood", Context.MODE_PRIVATE)
                .getBoolean("unlock", true)) {
            return;
        }
        // Use the same auto-trigger gate as accessibility app-open events.
        Intent play = new Intent(context, DuroodAudioService.class)
                .setAction("AUTO_PLAY");
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(play);
            } else {
                context.startService(play);
            }
        } catch (Exception ignored) {}
    }
}

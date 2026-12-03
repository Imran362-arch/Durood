package com.durood.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Plays the recitation only when Android reports that the user unlocked the phone. */
public class UnlockReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_USER_PRESENT.equals(intent.getAction())) {
            return;
        }
        if (!context.getSharedPreferences("durood", Context.MODE_PRIVATE)
                .getBoolean("unlock", true)) {
            return;
        }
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

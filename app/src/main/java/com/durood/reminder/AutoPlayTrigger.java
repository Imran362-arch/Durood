package com.durood.reminder;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;

/** Shared one-shot gate for USER_PRESENT and Accessibility unlock detection. */
final class AutoPlayTrigger {
    private static final String PREFS = "durood";
    private static final String LAST = "last_unlock_trigger_elapsed";
    private static final long DUPLICATE_WINDOW_MS = 5000L;

    private AutoPlayTrigger() {}

    static boolean request(Context context, String source) {
        Context app = context.getApplicationContext();
        if (!app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean("unlock", true)) return false;

        long now = SystemClock.elapsedRealtime();
        android.content.SharedPreferences prefs =
                app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        synchronized (AutoPlayTrigger.class) {
            long previous = prefs.getLong(LAST, 0L);
            if (previous > 0L && now - previous < DUPLICATE_WINDOW_MS) {
                prefs.edit().putString("last_unlock_result", "duplicate ignored: " + source).apply();
                return false;
            }
            // Record before dispatch so the two independent unlock signals cannot race.
            prefs.edit().putLong(LAST, now).putString("last_unlock_result", "dispatching: " + source).apply();
        }

        Intent play = new Intent(app, DuroodAudioService.class).setAction("AUTO_PLAY");
        try {
            if (Build.VERSION.SDK_INT >= 26) app.startForegroundService(play);
            else app.startService(play);
            prefs.edit().putString("last_unlock_result", "service start requested: " + source).apply();
            return true;
        } catch (Throwable error) {
            prefs.edit().putString("last_unlock_result",
                    "service start failed: " + error.getClass().getSimpleName() + ": " + error.getMessage()).apply();
            return false;
        }
    }
}

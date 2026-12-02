package com.durood.reminder;

import android.content.*;

public class UnlockReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!context.getSharedPreferences("durood",0).getBoolean("unlock",true)) return;
        Intent play = new Intent(context, DuroodAudioService.class).setAction("PLAY");
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(play);
            else context.startService(play);
        } catch (Exception ignored) {}
    }
}

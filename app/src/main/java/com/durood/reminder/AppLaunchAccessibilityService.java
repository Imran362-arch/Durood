package com.durood.reminder;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;
import android.os.SystemClock;

public class AppLaunchAccessibilityService extends AccessibilityService {
    private long lastLaunch = 0;
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        if (!getSharedPreferences("durood",0).getBoolean("apps",true)) return;
        String pkg = event.getPackageName() == null ? "" : event.getPackageName().toString();
        if (pkg.equals(getPackageName()) || pkg.startsWith("com.android.systemui")) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastLaunch < 25000) return; // prevents rapid repeated playback while app-switching
        lastLaunch = now;
        Intent play = new Intent(this,DuroodAudioService.class).setAction("PLAY");
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(play);
            else startService(play);
        } catch (Exception ignored) {}
    }
    @Override public void onInterrupt() {}
}

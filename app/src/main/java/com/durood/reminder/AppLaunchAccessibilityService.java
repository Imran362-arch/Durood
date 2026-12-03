package com.durood.reminder;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;

/** Uses screen-off as the locked edge and the first post-keyguard window event as unlock. */
public class AppLaunchAccessibilityService extends AccessibilityService {
    private boolean screenWentOff = false;
    private BroadcastReceiver screenReceiver;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        screenWentOff = km != null && km.isKeyguardLocked();
        screenReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) screenWentOff = true;
            }
        };
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(screenReceiver, filter);
        getSharedPreferences("durood", MODE_PRIVATE).edit()
                .putString("accessibility_status", "connected").apply();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        if (!getSharedPreferences("durood", MODE_PRIVATE).getBoolean("unlock", true)) return;
        if (!screenWentOff) return;
        KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null || km.isKeyguardLocked()) return;

        // Consume the locked->unlocked edge before dispatching; later app changes are ignored.
        screenWentOff = false;
        AutoPlayTrigger.request(this, "ACCESSIBILITY_KEYGUARD_EXIT");
    }

    @Override public void onInterrupt() {}

    @Override public void onDestroy() {
        if (screenReceiver != null) {
            try { unregisterReceiver(screenReceiver); } catch (IllegalArgumentException ignored) {}
            screenReceiver = null;
        }
        super.onDestroy();
    }
}

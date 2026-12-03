package com.durood.reminder;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

import java.util.List;

/** Plays only on a real foreground package transition, never on a timer. */
public class AppLaunchAccessibilityService extends AccessibilityService {
    private String lastForegroundPackage = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }
        if (!getSharedPreferences("durood", MODE_PRIVATE).getBoolean("apps", true)) {
            return;
        }

        CharSequence packageChars = event.getPackageName();
        if (packageChars == null || packageChars.length() == 0) return;
        String packageName = packageChars.toString();

        // System overlays and keyboards are not app launches. Ignore them without
        // changing the remembered foreground app, so closing an overlay won't replay.
        if (isSystemOverlay(packageName) || isKeyboard(packageName)) return;

        // The first observed window is only a baseline (service enabling or
        // process reconnection is not itself an app launch).
        if (lastForegroundPackage.isEmpty()) {
            lastForegroundPackage = packageName;
            return;
        }
        boolean packageChanged = !packageName.equals(lastForegroundPackage);
        lastForegroundPackage = packageName;
        if (!packageChanged) return; // duplicate activity/window events for same app

        // The home/launcher is a state transition, but not a target app launch.
        if (isHomeLauncher(packageName)) return;

        // Durood's own screens and non-launchable packages must never trigger it.
        if (packageName.equals(getPackageName()) || !hasLauncherActivity(packageName)) return;

        Intent autoPlay = new Intent(this, DuroodAudioService.class)
                .setAction("AUTO_PLAY");
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(autoPlay);
            else startService(autoPlay);
        } catch (Exception ignored) {
            // Android may deny a background start; a later real transition can retry.
        }
    }

    private boolean isSystemOverlay(String pkg) {
        return "android".equals(pkg)
                || "com.android.systemui".equals(pkg)
                || "com.android.keyguard".equals(pkg);
    }

    private boolean isKeyboard(String pkg) {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm == null) return false;
            List<InputMethodInfo> methods = imm.getEnabledInputMethodList();
            for (InputMethodInfo method : methods) {
                if (pkg.equals(method.getPackageName())) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private boolean isHomeLauncher(String pkg) {
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            android.content.pm.ResolveInfo info = getPackageManager()
                    .resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
            return info != null && info.activityInfo != null
                    && pkg.equals(info.activityInfo.packageName);
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean hasLauncherActivity(String pkg) {
        try {
            return getPackageManager().getLaunchIntentForPackage(pkg) != null;
        } catch (Exception ignored) {
            return false;
        }
    }

    @Override
    public void onInterrupt() {}
}

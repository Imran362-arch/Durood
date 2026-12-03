package com.durood.reminder;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/** Intentionally disabled: Durood plays only after the phone is unlocked. */
public class AppLaunchAccessibilityService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Deliberately do nothing. Opening or switching apps must never trigger audio.
    }

    @Override
    public void onInterrupt() {}
}

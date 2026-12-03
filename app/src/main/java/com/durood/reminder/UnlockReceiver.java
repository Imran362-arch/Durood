package com.durood.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Receives Android's definitive post-unlock broadcast. */
public class UnlockReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_USER_PRESENT.equals(intent.getAction())) return;
        AutoPlayTrigger.request(context, "USER_PRESENT");
    }
}

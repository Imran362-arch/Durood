package com.durood.reminder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

public class DuroodAudioService extends Service {
    static final String CHANNEL = "durood_playback";
    private static final long AUTO_TRIGGER_DEBOUNCE_MS = 8000L;
    private MediaPlayer player;

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? "PLAY" : intent.getAction();

        if ("STOP".equals(action)) {
            stopAudio();
            stopForeground(true);
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        // Never restart/overlap a recitation that is already playing.
        if (player != null) {
            try {
                if (player.isPlaying()) {
                    return START_NOT_STICKY;
                }
            } catch (IllegalStateException ignored) {}
        }

        // Unlock and accessibility can report the same user action. A shared
        // short debounce suppresses that duplicate; it is NOT a repeat timer.
        if ("AUTO_PLAY".equals(action)) {
            long now = System.currentTimeMillis();
            long last = getSharedPreferences("durood", MODE_PRIVATE)
                    .getLong("last_auto_play_wallclock", 0L);
            if (now >= last && now - last < AUTO_TRIGGER_DEBOUNCE_MS) {
                stopSelf(startId);
                return START_NOT_STICKY;
            }
            getSharedPreferences("durood", MODE_PRIVATE).edit()
                    .putLong("last_auto_play_wallclock", now).apply();
        }

        startForeground(7, notification());
        stopAudio();
        player = MediaPlayer.create(this, R.raw.durood);
        if (player != null) {
            player.setOnCompletionListener(mp -> {
                stopAudio();
                stopForeground(true);
                stopSelf();
            });
            player.setOnErrorListener((mp, what, extra) -> {
                stopAudio();
                stopForeground(true);
                stopSelf();
                return true;
            });
            player.start();
        } else {
            stopForeground(true);
            stopSelf(startId);
        }
        return START_NOT_STICKY;
    }

    private void stopAudio() {
        if (player != null) {
            try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) {}
            try { player.release(); } catch (Exception ignored) {}
            player = null;
        }
    }

    private Notification notification() {
        Intent stop = new Intent(this, DuroodAudioService.class).setAction("STOP");
        PendingIntent pi = PendingIntent.getService(this, 2, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL)
                : new Notification.Builder(this);
        return builder
                .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
                .setContentTitle("Durood – درود شریف")
                .setContentText("Playing your selected recitation")
                .setOngoing(true)
                .addAction(android.R.drawable.ic_media_pause, "Stop", pi)
                .build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL,
                    "Durood playback", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        stopAudio();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}

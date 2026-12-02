package com.durood.reminder;

import android.app.*;
import android.content.*;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

public class DuroodAudioService extends Service {
    static final String CHANNEL = "durood_playback";
    private MediaPlayer player;
    @Override public void onCreate() {
        super.onCreate();
        createChannel();
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? "PLAY" : intent.getAction();
        if ("STOP".equals(action)) {
            stopAudio();
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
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
                stopAudio(); stopForeground(true); stopSelf(); return true;
            });
            player.start();
        } else {
            stopForeground(true); stopSelf();
        }
        return START_NOT_STICKY;
    }
    private void stopAudio() {
        if (player != null) {
            try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) {}
            player.release(); player = null;
        }
    }
    private Notification notification() {
        Intent stop = new Intent(this, DuroodAudioService.class).setAction("STOP");
        PendingIntent pi = PendingIntent.getService(this, 2, stop,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("Durood – درود شریف")
            .setContentText("Playing your selected recitation")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", pi)
            .build();
    }
    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CHANNEL, "Durood playback",
                NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
    }
    @Override public void onDestroy() { stopAudio(); super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}

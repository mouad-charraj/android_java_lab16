package com.example.lab16;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ChronometreService extends Service {

    // Binder personnalisé avec suffixe _mouad
    private final IBinder binder_mouad = new LocalBinderMouad();
    
    private int secondes_mouad = 0;                    
    private boolean isRunning_mouad = false;           
    private ScheduledExecutorService executor_mouad;   
    private static final int NOTIFICATION_ID_MOUAD = 1001;
    private NotificationManager notificationManager_mouad;

    public class LocalBinderMouad extends Binder {
        public ChronometreService getServiceMouad() {
            return ChronometreService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        notificationManager_mouad = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        creerNotificationChannelMouad();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action_mouad = (intent != null) ? intent.getAction() : null;

        if ("STOP_MOUAD".equals(action_mouad)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if (!isRunning_mouad) {
            isRunning_mouad = true;
            startForeground(NOTIFICATION_ID_MOUAD, creerNotificationMouad());
            demarrerChronometreMouad();
        }
        return START_STICKY;
    }

    private void demarrerChronometreMouad() {
        executor_mouad = Executors.newSingleThreadScheduledExecutor();
        executor_mouad.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                secondes_mouad++;
                updateNotificationMouad();
            }
        }, 0, 1, TimeUnit.SECONDS);
    }

    private void creerNotificationChannelMouad() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel_mouad = new NotificationChannel(
                    "chrono_channel_mouad",
                    "Chronomètre Service Mouad",
                    NotificationManager.IMPORTANCE_LOW
            );
            notificationManager_mouad.createNotificationChannel(channel_mouad);
        }
    }

    private Notification creerNotificationMouad() {
        return new NotificationCompat.Builder(this, "chrono_channel_mouad")
                .setContentTitle("Chrono Mouad en cours")
                .setContentText("Temps écoulé : " + formatTempsMouad(secondes_mouad))
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void updateNotificationMouad() {
        notificationManager_mouad.notify(NOTIFICATION_ID_MOUAD, creerNotificationMouad());
    }

    private String formatTempsMouad(int sec) {
        int minutes = sec / 60;
        int secondesRest = sec % 60;
        return String.format("%02d:%02d", minutes, secondesRest);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder_mouad;
    }

    @Override
    public void onDestroy() {
        isRunning_mouad = false;
        if (executor_mouad != null) {
            executor_mouad.shutdown();
        }
        stopForeground(true);
        super.onDestroy();
    }

    // Méthode pour obtenir le temps actuel pour l'UI
    public String getTempsFormateMouad() {
        return formatTempsMouad(secondes_mouad);
    }
}

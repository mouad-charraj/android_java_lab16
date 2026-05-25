package com.example.lab16;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvTemps_mouad;
    private Button btnStart_mouad, btnStop_mouad;
    private ChronometreService chronometreService_mouad;
    private boolean isBound_mouad = false;
    private Handler updateHandler_mouad = new Handler(Looper.getMainLooper());

    // Connexion personnalisée au service
    private final ServiceConnection connection_mouad = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ChronometreService.LocalBinderMouad binder_mouad = (ChronometreService.LocalBinderMouad) service;
            chronometreService_mouad = binder_mouad.getServiceMouad();
            isBound_mouad = true;
            demarrerMiseAJourUIMouad();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound_mouad = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTemps_mouad = findViewById(R.id.tvTemps_mouad);
        btnStart_mouad = findViewById(R.id.btnStart_mouad);
        btnStop_mouad = findViewById(R.id.btnStop_mouad);

        btnStart_mouad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                lancerLeServiceMouad();
            }
        });

        btnStop_mouad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                arrêterLeServiceMouad();
            }
        });
    }

    private void lancerLeServiceMouad() {
        Intent intent_mouad = new Intent(this, ChronometreService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent_mouad);
        } else {
            startService(intent_mouad);
        }
        bindService(intent_mouad, connection_mouad, Context.BIND_AUTO_CREATE);
    }

    private void arrêterLeServiceMouad() {
        Intent intent_mouad = new Intent(this, ChronometreService.class);
        intent_mouad.setAction("STOP_MOUAD");
        startService(intent_mouad); // Envoie l'action STOP au service

        if (isBound_mouad) {
            unbindService(connection_mouad);
            isBound_mouad = false;
        }
        tvTemps_mouad.setText("00:00");
        updateHandler_mouad.removeCallbacksAndMessages(null);
    }

    private void demarrerMiseAJourUIMouad() {
        updateHandler_mouad.post(new Runnable() {
            @Override
            public void run() {
                if (isBound_mouad && chronometreService_mouad != null) {
                    tvTemps_mouad.setText(chronometreService_mouad.getTempsFormateMouad());
                }
                updateHandler_mouad.postDelayed(this, 1000);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (isBound_mouad) {
            unbindService(connection_mouad);
        }
        updateHandler_mouad.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}

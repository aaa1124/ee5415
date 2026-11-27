package com.example.lab.background;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public class DemoService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            Intent tick = new Intent(BackgroundActivity.ACTION_TICK);
            tick.setPackage(getPackageName());
            tick.putExtra("msg", "Service finished (startId " + startId + ")");
            sendBroadcast(tick);
            stopSelf(startId);
        }, "demo-service").start();
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

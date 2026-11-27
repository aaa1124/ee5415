package com.example.lab.background;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab.R;

public class BackgroundActivity extends AppCompatActivity {
    static final String ACTION_TICK = "com.example.lab.TICK";

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String message = intent.getStringExtra("msg");
            status.setText(message == null ? "Tick" : message);
        }
    };
    private boolean registered;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background);

        status = findViewById(R.id.background_status);

        findViewById(R.id.background_start).setOnClickListener(v ->
                startService(new Intent(this, DemoService.class)));
        findViewById(R.id.background_stop).setOnClickListener(v ->
                stopService(new Intent(this, DemoService.class)));
        findViewById(R.id.background_register).setOnClickListener(v ->
                status.setText("Receiver " + (registered ? "registered" : "not registered")));
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(ACTION_TICK);
        registerReceiver(receiver, filter);
        registered = true;
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (registered) {
            unregisterReceiver(receiver);
            registered = false;
        }
    }
}

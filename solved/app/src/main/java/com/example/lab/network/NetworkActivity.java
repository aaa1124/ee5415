package com.example.lab.network;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab.R;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network);

        status = findViewById(R.id.network_status);

        findViewById(R.id.network_load).setOnClickListener(v -> loadRaw());
        findViewById(R.id.network_load_url).setOnClickListener(v -> loadUrl());
    }

    /** Read a bundled JSON file off the UI thread, then post the summary back. */
    private void loadRaw() {
        status.setText("Loading...");
        io.execute(() -> {
            String summary;
            try (InputStream in = getResources().openRawResource(R.raw.rates)) {
                String body = readAll(in);
                summary = summarize(new JSONObject(body));
            } catch (Exception e) {
                summary = "Error: " + e.getClass().getSimpleName();
            }
            final String text = summary;
            main.post(() -> status.setText(text));
        });
    }

    /** Optional: a real HTTP GET. Needs the INTERNET permission. */
    private void loadUrl() {
        status.setText("Loading URL...");
        io.execute(() -> {
            String summary;
            HttpURLConnection connection = null;
            try {
                URL url = new URL("https://www.floatrates.com/daily/hkd.json");
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setRequestMethod("GET");
                int code = connection.getResponseCode();
                if (code != 200) {
                    throw new IllegalStateException("HTTP " + code);
                }
                try (InputStream in = connection.getInputStream()) {
                    summary = summarize(new JSONObject(readAll(in)));
                }
            } catch (Exception e) {
                summary = "Error: " + e.getClass().getSimpleName();
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
            final String text = summary;
            main.post(() -> status.setText(text));
        });
    }

    private static String readAll(InputStream in) throws Exception {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    /** Takes the first three top-level keys so the display stays short. */
    private static String summarize(JSONObject object) {
        StringBuilder builder = new StringBuilder("Keys: " + object.length());
        Iterator<String> keys = object.keys();
        int shown = 0;
        while (keys.hasNext() && shown < 3) {
            String key = keys.next();
            builder.append("\n").append(key);
            JSONObject value = object.optJSONObject(key);
            if (value != null) {
                String name = value.optString("name", "");
                if (!name.isEmpty()) {
                    builder.append(" → ").append(name);
                }
            }
            shown++;
        }
        return builder.toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}

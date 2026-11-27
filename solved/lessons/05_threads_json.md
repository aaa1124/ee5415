# Lesson 05 — Threads + JSON

**Goal:** read a JSON file off the main thread, parse it, and update the UI safely.
**Time:** 30–40 minutes.
**You need:** Lesson 01 (a working Activity) and `res/raw/rates.json` (already in the lab).

File: `app/src/main/java/com/example/lab/network/NetworkActivity.java`

## 1. What you are building

```text
Load button
   |
   v
executor  ->  read res/raw/rates.json  ->  JSONObject
   |
   v
Handler(main).post  ->  TextView
```

The UI thread must stay free. A worker does the I/O and parsing; the result is posted
back to the main thread.

## 2. Add the executor

At the top of `NetworkActivity`:

```java
private final ExecutorService io = Executors.newSingleThreadExecutor();
```

Imports:

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;
```

Change the load listener to:

```java
findViewById(R.id.network_load).setOnClickListener(v -> loadRates());
```

## 3. Add the load methods

```java
private void loadRates() {
    io.execute(() -> {
        try {
            String body = readRaw();
            JSONObject root = new JSONObject(body);
            double rate = root.getJSONObject("usd").getDouble("inverseRate");
            main.post(() -> status.setText("USD inverse rate: " + rate));
        } catch (Exception e) {
            main.post(() -> status.setText("Error: " + e.getMessage()));
        }
    });
}

private String readRaw() throws IOException {
    StringBuilder sb = new StringBuilder();
    try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                    getResources().openRawResource(R.raw.rates),
                    StandardCharsets.UTF_8))) {
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
    }
    return sb.toString();
}
```

`main` is the `Handler(Looper.getMainLooper())` field already in the starter.

Add cleanup:

```java
@Override
protected void onDestroy() {
    io.shutdownNow();
    main.removeCallbacksAndMessages(null);
    super.onDestroy();
}
```

## 4. Run checkpoint

- Tap **Load rates (res/raw)**.
- The status shows **USD inverse rate: 7.85**.
- The UI does not freeze; a second tap still works.
- If you temporarily point the code at a missing key, the status shows an error and
  the app does not crash.

The file is:

```json
{
  "usd": {"rate": 0.127, "inverseRate": 7.85},
  "eur": {"rate": 0.118, "inverseRate": 8.47},
  "jpy": {"rate": 19.2, "inverseRate": 0.052}
}
```

## 5. Optional: HTTP

`HttpURLConnection` follows the same shape:

```java
private String fetch(String url) throws IOException {
    HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
    try {
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        if (conn.getResponseCode() != 200) {
            throw new IOException("HTTP " + conn.getResponseCode());
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    } finally {
        conn.disconnect();
    }
}
```

The `INTERNET` permission is already in the manifest. Use HTTPS; cleartext HTTP is
blocked by default on modern Android. `https://example.com/data.json` is a placeholder,
not a working endpoint.

## 6. What just happened

- `ExecutorService` runs the read/parse on a worker thread.
- `openRawResource` reads a read-only file bundled in the APK.
- `JSONObject` parses the text; `getJSONObject("usd").getDouble("inverseRate")` follows
  the nested keys.
- `main.post` puts the view update back on the UI thread.
- `shutdownNow` stops the executor when the Activity dies; the handler cleanup prevents
  a late callback from touching a dead view.

## 7. Common errors

| Symptom | Cause |
|---|---|
| `NetworkOnMainThreadException` | HTTP/DB work on the UI thread |
| Nothing appears | `main.post` missing, or wrong `TextView` id |
| `JSONException` | Wrong key or malformed JSON |
| `FileNotFoundException` | Wrong raw resource name |
| HTTP 403/404 | Wrong URL or missing API key |
| Cleartext error | `http://` on API 28+; use HTTPS |

## 8. Your turn

- Show all three rates (`usd`, `eur`, `jpy`) in the status.
- Add a progress message before the load and a “Done” after it.
- Make the optional URL button use `fetch` and a real endpoint you control.

# 07 — Network, HTTP, JSON

**Use this page when the paper says:** "download", "fetch from the server", "API", "JSON", "parse the response", "POST", "10.0.2.2", or gives you an `http://` or `https://` URL.

**Package:** every listing uses `com.example.lab`. Replace it with the package Android Studio generated for your project, and keep the folder under `app/src/main/java/` in step with it.

**Project:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById`. The only new dependency on this page is the optional Gson line in section 8; `org.json` is built into Android.

## The 30-second version

| Question | Answer |
|---|---|
| Permission? | `<uses-permission android:name="android.permission.INTERNET" />`, once in the manifest. |
| Which thread? | A worker: `ExecutorService`, then post the result to main. |
| Which client? | `HttpURLConnection` from `java.net`. |
| Timeouts? | `setConnectTimeout(8000)` and `setReadTimeout(8000)`. |
| Charset? | `StandardCharsets.UTF_8` on the `InputStreamReader`. |
| Status check? | `getResponseCode()`; 2xx reads `getInputStream()`, else `getErrorStream()`. |
| Parse? | `new JSONObject(body)` or `new JSONArray(body)`. |
| Emulator host? | `http://10.0.2.2:8080/...` reaches the development machine. |
| Lab network down? | Show the last cached body and label it as cached. |

**Files on this page**

| File | Role |
|---|---|
| `AndroidManifest.xml` | `INTERNET`, cleartext flag, one Activity |
| `res/layout/activity_network.xml` | URL field, GET, POST, status |
| `NetworkActivity.java` | the complete GET + POST + parse + cache screen |
| `GsonRates.java` | optional Gson alternative |

## 1. Manifest

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:allowBackup="true"
        android:label="Network"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.DarkActionBar"
        android:usesCleartextTraffic="true">

        <activity
            android:name=".NetworkActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

<details><summary>Why</summary>

`INTERNET` is a **normal** permission: declaring it is enough, there is no runtime dialog and no `requestPermissions` call. Without it the socket fails with a `SecurityException` or `EPERM`, which is easy to misread as a server problem.

Cleartext (`http://`) is blocked by default when `targetSdkVersion` is 28 or higher. `android:usesCleartextTraffic="true"` re-enables it for the whole app; keep it only while the paper gives you an `http://` URL, and delete it for an `https://` URL. The stricter alternative is a network security config referenced with `android:networkSecurityConfig="@xml/network_security_config"`, which can allow one domain instead of all of them.

</details>

**What to change**

- Delete `android:usesCleartextTraffic="true"` if every URL in the paper is `https://`.
- Keep your generated `android:theme` if it names a theme from `res/values/themes.xml`.
- If you add a second screen, register it here; the launcher filter stays on the first one.

**Check it works**

- The app installs and opens; Logcat shows no `SecurityException` when you tap GET.
- With an `https://` URL and the cleartext flag removed, GET still works.

**Traps**

- `INTERNET` goes under `<manifest>`, not inside `<application>`; a misplaced tag does not grant the permission.
- On API 28+ an `http://` URL fails with `IOException: Cleartext HTTP traffic to ... not permitted`, not with a timeout.
- A missing `android:exported` on the launcher Activity fails the build on `targetSdk` 31+.
- `usesCleartextTraffic` is ignored below API 23; those devices allow cleartext anyway.

## 2. The screen

**`app/src/main/res/layout/activity_network.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <EditText
            android:id="@+id/network_url"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="https://example.com/rates.json"
            android:inputType="textUri"
            android:maxLines="1" />

        <Button
            android:id="@+id/network_get"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="GET and parse" />

        <Button
            android:id="@+id/network_post"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="POST JSON" />

        <ProgressBar
            android:id="@+id/network_progress"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="center_horizontal"
            android:layout_marginTop="12dp"
            android:visibility="gone" />

        <TextView
            android:id="@+id/network_status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="Ready"
            android:textIsSelectable="true"
            android:textSize="14sp"
            android:typeface="monospace" />
    </LinearLayout>
</ScrollView>
```

**What to change**

- Rename ids only if you rename them in the Activity too.
- Add an `EditText` for a search term or an ID when the URL needs one; build the URL string before starting the worker.
- For a list of many records, replace the `TextView` with a `RecyclerView` and update the adapter in the main-thread callback.

**Check it works**

- The field is pre-filled with the default URL after `onCreate`.
- Rotating the screen keeps the typed URL (an `EditText` with an id restores its own text).

**Traps**

- `textUri` gives the URL keyboard but does not validate the URL; `new URL(...)` still throws.
- A `ScrollView` accepts exactly one direct child; the `LinearLayout` is that child.
- `textIsSelectable="true"` on the status view lets you copy the body during the exam.

## 3. The full Activity

**`app/src/main/java/com/example/lab/NetworkActivity.java`**

```java
package com.example.lab;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkActivity extends AppCompatActivity {
    private static final String DEFAULT_URL = "https://www.floatrates.com/daily/hkd.json";
    private static final String POST_URL = "https://httpbin.org/post";
    // Emulator only: 10.0.2.2 is the host machine, not the emulated device.
    // private static final String DEFAULT_URL = "http://10.0.2.2:8080/rates.json";
    private static final int TIMEOUT_MS = 8000;
    private static final String PREFS = "net";
    private static final String KEY_LAST_BODY = "last_body";

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private EditText urlInput;
    private TextView status;
    private ProgressBar progress;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network);

        urlInput = findViewById(R.id.network_url);
        status = findViewById(R.id.network_status);
        progress = findViewById(R.id.network_progress);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        urlInput.setText(DEFAULT_URL);

        findViewById(R.id.network_get).setOnClickListener(v -> loadGet());
        findViewById(R.id.network_post).setOnClickListener(v -> loadPost());
    }

    // ---------------------------------------------------------------- GET

    private void loadGet() {
        String address = urlInput.getText().toString().trim();
        if (TextUtils.isEmpty(address)) {
            urlInput.setError("Enter a URL");
            return;
        }
        setBusy("GET " + address);
        io.execute(() -> {
            String text;
            try {
                String body = httpGet(address);
                prefs.edit().putString(KEY_LAST_BODY, body).apply();
                text = "HTTP 2xx - " + body.length() + " chars\n\n" + format(body);
            } catch (Exception e) {
                text = offlineText(e);
            }
            final String result = text;
            main.post(() -> show(result));
        });
    }

    private String offlineText(Exception error) {
        String cached = prefs.getString(KEY_LAST_BODY, null);
        if (cached == null) {
            return "Network failed: " + describe(error) + "\nNo cached response.";
        }
        return "Offline - showing cached response.\n"
                + describe(error) + "\n\n" + format(cached);
    }

    // --------------------------------------------------------------- POST

    private void loadPost() {
        setBusy("POST " + POST_URL);
        io.execute(() -> {
            String text;
            try {
                JSONObject payload = new JSONObject();
                payload.put("student", "com.example.lab");
                payload.put("answer", 42);
                String body = httpPost(POST_URL, payload.toString());
                text = "POST ok - " + body.length() + " chars\n\n" + trim(body);
            } catch (Exception e) {
                text = "POST failed: " + describe(e);
            }
            final String result = text;
            main.post(() -> show(result));
        });
    }

    // --------------------------------------------------------------- HTTP

    private String httpGet(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            return readResponse(connection);
        } finally {
            connection.disconnect();
        }
    }

    private String httpPost(String address, String jsonBody) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(bytes.length);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            try (OutputStream out = connection.getOutputStream()) {
                out.write(bytes);
            }
            return readResponse(connection);
        } finally {
            connection.disconnect();
        }
    }

    /** Reads 2xx from getInputStream, everything else from getErrorStream. */
    private String readResponse(HttpURLConnection connection) throws IOException {
        int code = connection.getResponseCode();
        boolean ok = code >= 200 && code < 300;
        InputStream stream = ok ? connection.getInputStream() : connection.getErrorStream();
        String body = stream == null ? "" : readAll(stream);
        if (!ok) {
            throw new IOException("HTTP " + code
                    + (body.isEmpty() ? "" : " - " + trim(body)));
        }
        return body;
    }

    private static String readAll(InputStream in) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }

    // --------------------------------------------------------------- JSON

    /** Handles three shapes: object with "rates" array, flat map of objects, or array. */
    private static String format(String body) {
        String text = body.trim();
        try {
            StringBuilder out = new StringBuilder();
            if (text.startsWith("[")) {
                appendArray(new JSONArray(text), out);
            } else {
                JSONObject root = new JSONObject(text);
                JSONArray array = root.optJSONArray("rates");
                if (array != null) {
                    appendArray(array, out);
                } else {
                    appendMap(root, out);
                }
            }
            return out.length() == 0 ? "(no rows)" : out.toString().trim();
        } catch (JSONException e) {
            return "Not JSON: " + trim(body);
        }
    }

    private static void appendArray(JSONArray array, StringBuilder out) throws JSONException {
        int limit = Math.min(array.length(), 10);
        for (int i = 0; i < limit; i++) {
            JSONObject row = array.getJSONObject(i);
            String code = row.optString("code",
                    row.optString("alphaCode", row.optString("name", "?")));
            double rate = row.optDouble("rate", Double.NaN);
            out.append(code).append(" = ").append(fmt(rate)).append('\n');
        }
        if (array.length() > limit) {
            out.append("... ").append(array.length()).append(" rows");
        }
    }

    private static void appendMap(JSONObject root, StringBuilder out) {
        Iterator<String> keys = root.keys();
        int seen = 0;
        int shown = 0;
        while (keys.hasNext() && shown < 10 && seen < 300) {
            String key = keys.next();
            seen++;
            JSONObject value = root.optJSONObject(key);
            if (value == null) {
                continue;
            }
            double rate = value.optDouble("rate", Double.NaN);
            if (Double.isNaN(rate)) {
                rate = value.optDouble("inverseRate", Double.NaN);
            }
            out.append(key).append(" = ").append(fmt(rate)).append('\n');
            shown++;
        }
        if (seen < root.length()) {
            out.append("... ").append(root.length()).append(" keys total");
        }
    }

    private static String fmt(double value) {
        return Double.isNaN(value) ? "n/a" : String.format(Locale.US, "%.4f", value);
    }

    private static String trim(String text) {
        String oneLine = text.replace('\n', ' ').trim();
        return oneLine.length() <= 120 ? oneLine : oneLine.substring(0, 120) + "...";
    }

    private static String describe(Throwable error) {
        String message = error.getMessage();
        return error.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    // ------------------------------------------------------------- UI state

    private void setBusy(String message) {
        progress.setVisibility(View.VISIBLE);
        findViewById(R.id.network_get).setEnabled(false);
        findViewById(R.id.network_post).setEnabled(false);
        status.setText(message);
    }

    private void show(String text) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        progress.setVisibility(View.GONE);
        findViewById(R.id.network_get).setEnabled(true);
        findViewById(R.id.network_post).setEnabled(true);
        status.setText(text);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
        main.removeCallbacksAndMessages(null);
    }
}
```

**Method map**

| Method | Pattern | Section |
|---|---|---|
| `loadGet()` → `httpGet()` | GET with timeouts and code check | 4 |
| `loadPost()` → `httpPost()` | POST with a JSON body and headers | 5 |
| `readResponse()` | 2xx vs error stream | 4 |
| `format()` and helpers | `JSONObject` / `JSONArray` parsing | 6 |
| `offlineText()` | cached fallback | 7 |
| `show()` | executor → main handoff + destroy guard | 4 |

## 4. Pattern: GET

`httpGet` is four steps: open, configure, read the code, read the body.

| Setting | Value used here | Why |
|---|---|---|
| `setRequestMethod("GET")` | GET | default is GET, but explicit reads better |
| `setConnectTimeout` | 8000 ms | bounds a dead host |
| `setReadTimeout` | 8000 ms | bounds a server that accepts but never answers |
| `setRequestProperty("Accept", ...)` | `application/json` | servers may content-negotiate |
| charset | UTF-8 | matches JSON's defined encoding |

<details><summary>Why</summary>

`HttpURLConnection` is a thin wrapper over the platform's HTTP stack; `openConnection()` does not connect yet. The connection is established on `getResponseCode()` (or on the first stream access), which is why the timeouts must be set **before** that call. `disconnect()` in `finally` releases the socket even when parsing or reading throws.

The response code is the only reliable signal of success. `getInputStream()` on a 404 throws `FileNotFoundException` on many stacks, hiding the server's error message; reading `getErrorStream()` instead gives you the body the server sent, which is what you want to show when debugging a wrong URL or a missing API key.

</details>

**What to change**

- Replace `DEFAULT_URL` with the URL from the paper, or keep the field editable and let the user type it.
- If the JSON has a different shape, change `format` (section 6) rather than the HTTP code.
- If the endpoint needs a key, add `connection.setRequestProperty("Authorization", "Bearer " + key);` before `getResponseCode()`.

**Check it works**

- Tap **GET and parse** with the default URL: "HTTP 2xx - N chars", then rows such as `usd = 0.1270`.
- Put the emulator in airplane mode and tap again: "Offline - showing cached response." with the same rows and the exception text.
- On a fresh install with airplane mode on: "Network failed: ... No cached response." and no crash.
- Type `https://example.com` (HTML): "Not JSON: ..." and no crash.

**Traps**

- Network on the main thread throws `NetworkOnMainThreadException`; this Activity never does it because the call is inside `io.execute`.
- `getInputStream()` before checking the code is the classic 404 bug; always branch on the code first.
- `http://` on `targetSdk` 28+ fails as cleartext; use `https://` or the manifest flag.
- `10.0.2.2` only works on the emulator. On a real phone it is an unrelated address; use the machine's LAN IP.

## 5. Pattern: POST with a JSON body

The order matters: method, timeouts, `setDoOutput(true)`, headers, write the bytes, then read the response.

```text
setRequestMethod("POST") -> setDoOutput(true) -> Content-Type header
   -> getOutputStream().write(bytes) -> getResponseCode() -> read body
```

<details><summary>Why</summary>

`setDoOutput(true)` is what turns the request into one that carries a body; without it, `getOutputStream()` throws `ProtocolException`. The body must be written **before** `getResponseCode()`, because asking for the code commits the request headers and starts the exchange.

`setFixedLengthStreamingMode(bytes.length)` sends `Content-Length` up front and avoids buffering the whole body in memory. The length is the **byte** count: a String with non-ASCII characters is longer in UTF-8 than its `length()`, so encode first and measure the array.

</details>

**What to change**

- Build the `JSONObject` from the form fields, read on the main thread before `io.execute`.
- Change `POST_URL` to the paper's endpoint; `https://httpbin.org/post` is a public echo service used only for the check.
- Add or remove headers to match the API (`Authorization`, `X-Api-Key`, `Accept-Language`).
- For form-encoded posts instead of JSON, change `Content-Type` to `application/x-www-form-urlencoded` and write `a=1&b=2`.

**Check it works**

- Tap **POST JSON**: "POST ok - N chars" followed by the echoed JSON containing `"student": "com.example.lab"`.
- If the lab blocks httpbin: "POST failed: ..." and no crash; the GET path is unaffected.
- The GET button is disabled while the POST runs and re-enabled when it finishes.

**Traps**

- Writing the body after `getResponseCode()` sends an empty request; some servers answer 400.
- `setRequestProperty` after `getOutputStream()` is ignored; set headers first.
- A 301/302 on POST can drop the body; use the final URL the server gives you.
- `getOutputStream()` must be closed (the `try`-with-resources does it) or the request may hang.

## 6. Pattern: JSON with `org.json`

`org.json` is part of the Android framework: no Gradle line, no download. It parses an object into `JSONObject` and an array into `JSONArray`.

| The body | The call |
|---|---|
| `{"name":"Ada"}` | `new JSONObject(body).getString("name")` |
| `{"usd":{"rate":0.127}}` | `new JSONObject(body).getJSONObject("usd").getDouble("rate")` |
| `{"rates":[{"code":"USD"}]}` | `new JSONObject(body).getJSONArray("rates").getJSONObject(0).getString("code")` |
| `[{"code":"USD"}]` | `new JSONArray(body).getJSONObject(0).getString("code")` |
| optional key | `optString("x", "")`, `optDouble("x", 0)`, `optJSONArray("x")` |

The `format` method in the Activity accepts all three common roots, so an unknown endpoint still displays something:

- root array → `appendArray`
- root object with a `rates` array → `appendArray`
- root object whose values are objects (floatrates style) → `appendMap`

<details><summary>Why</summary>

`getString` and `getDouble` throw `JSONException` when the key is absent or the type is wrong; `optString` and `optDouble` return a fallback instead. In an exam, a missing key is the most likely server difference, so `opt*` on anything optional keeps the screen alive.

`JSONException` is a **checked** exception. Inside the worker lambda there is no `throws` clause, so it must be caught there — the Activity catches `Exception` around the whole GET, which covers both `IOException` and `JSONException`. If you parse in `onCreate` or a click listener, wrap it in `try`/`catch (JSONException e)` explicitly.

</details>

**What to change**

- Point `format` at the paper's keys: replace `optDouble("rate", 0)` with the key you actually need.
- If a number arrives as a string (`"7.85"`), `getDouble`/`optDouble` still parse it; if it arrives with a currency symbol, strip it first.
- To show a single value instead of a list, return `root.getString("key")` from `format` and skip the helpers.

**Check it works**

- GET on the default URL lists ten currency rows plus "... N keys total".
- GET on an endpoint with a `rates` array lists `code = rate` rows.
- Malformed JSON shows "Not JSON: ..." and the app stays responsive.
- A missing optional key shows the fallback instead of throwing.

**Traps**

- `new JSONObject("[...]")` throws; arrays need `new JSONArray(...)`.
- `getString("rate")` on a numeric value returns its string form, but `getInt` on `0.127` truncates to 0; match the type.
- Iterating `keys()` gives no order; sort the output yourself if the paper wants alphabetical order.
- A UTF-8 BOM or leading whitespace breaks the `startsWith("[")` check; call `trim()` first.

## 7. Pattern: offline and error fallback

The Activity writes every successful body to `SharedPreferences` and reads it back when the request fails.

```text
success -> prefs.edit().putString("last_body", body).apply()
failure -> prefs.getString("last_body", null)
             null      -> "No cached response."
             present   -> parse it and label it "Offline - showing cached response."
```

<details><summary>Why</summary>

Lab networks fail: the proxy blocks the host, the emulator loses DNS, the endpoint is down. An app that shows only "error" loses marks for robustness; an app that shows the last good data with a clear label demonstrates error handling without pretending the data is live.

`apply()` writes to memory immediately and to disk asynchronously, which is enough for a cache. Use `commit()` only when you must know the write succeeded before continuing. One key is enough; do not build a cache eviction scheme under exam time pressure.

</details>

**What to change**

- Cache per URL if the paper fetches more than one endpoint (key = the URL).
- For a hardcoded offline list, return it when `prefs.getString("last_body", null)` is null instead of the "No cached response" message.
- Show the error text in a smaller line under the data so the marker can see both.

**Check it works**

- Load once with the network on.
- Turn on airplane mode, tap GET: cached rows plus the exception text.
- Clear the app's data (or reinstall) with airplane mode still on: "No cached response." — no crash.
- Turn the network back on: the next GET replaces the cache.

**Traps**

- `apply()` is asynchronous; do not read the value back on another thread in the same millisecond and expect it.
- Caching an error body poisons the cache; only store 2xx responses.
- Showing stale data without the "cached" label is misleading; keep the label.
- `SharedPreferences` is fine for one body; a large JSON list belongs in a file.

## 8. Gson alternative

Add this line to the `dependencies { }` block of `app/build.gradle`, then **Sync Now**:

```text
implementation 'com.google.code.gson:gson:2.10.1'
```

**`app/src/main/java/com/example/lab/GsonRates.java`**

```java
package com.example.lab;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class GsonRates {
    public static class Rate {
        public String code;
        public String name;
        public double rate;
    }

    public static class Response {
        public String base;
        public List<Rate> rates;
    }

    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Rate>>() { }.getType();

    private GsonRates() {
    }

    /** Returns an empty list instead of throwing when the shape does not match. */
    public static List<Rate> parse(String json) {
        try {
            Response response = GSON.fromJson(json, Response.class);
            if (response != null && response.rates != null && !response.rates.isEmpty()) {
                return response.rates;
            }
        } catch (JsonSyntaxException ignored) {
            // Not an object with a "rates" array; try the flat map below.
        }
        try {
            Map<String, Rate> map = GSON.fromJson(json, MAP_TYPE);
            if (map == null) {
                return Collections.emptyList();
            }
            List<Rate> out = new ArrayList<>();
            for (Map.Entry<String, Rate> entry : map.entrySet()) {
                Rate rate = entry.getValue();
                if (rate == null) {
                    continue;
                }
                if (rate.code == null) {
                    rate.code = entry.getKey();
                }
                out.add(rate);
            }
            return out;
        } catch (JsonSyntaxException e) {
            return Collections.emptyList();
        }
    }

    public static String format(List<Rate> rates) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < rates.size() && i < 10; i++) {
            Rate rate = rates.get(i);
            out.append(rate.code == null ? "?" : rate.code)
                    .append(" = ")
                    .append(String.format(Locale.US, "%.4f", rate.rate))
                    .append('\n');
        }
        return out.toString().trim();
    }
}
```

<details><summary>Why</summary>

Gson maps JSON keys to Java fields by name, so a response class is just fields — no `getString` calls and no `JSONException` handling at each access. That is faster to write once the shape is known and fixed.

The catch is exactly that: the shape must be known. `fromJson` happily returns an object whose fields are all null when the keys differ, so a silent empty screen is the usual Gson failure. Field names that differ from the JSON need `@SerializedName("alphaCode")`; a field renamed by obfuscation needs a keep rule in a release build (the exam's debug build does not minify).

The `MAP_TYPE` branch is what makes this file work with floatrates, whose root is `{"usd": {...}, "eur": {...}}` rather than an object with a `rates` array. `TypeToken` captures the generic `Map<String, Rate>` type that Java erases at runtime.

</details>

**What to change**

- After adding the dependency, change one line in `loadGet`: replace `format(body)` with `GsonRates.format(GsonRates.parse(body))`, and the same in `offlineText`.
- Add fields to `Rate` to match the JSON keys you need (`date`, `inverseRate`); names must match exactly.
- For a different key name, annotate the field: `@SerializedName("alphaCode") public String code;` and import `com.google.gson.annotations.SerializedName`.
- Delete the class if the sync fails; the `org.json` path still works.

**Check it works**

- Sync completes with no "package com.google.gson does not exist".
- GET shows the same ten rows as the `org.json` path.
- A body with the `rates` array shape also displays rows.
- Removing the Gradle line and rebuilding fails only in `GsonRates.java`, proving nothing else depends on it.

**Traps**

- Gson returns null fields on a shape mismatch; an empty screen with no exception is the symptom.
- `List<Rate>` needs the `TypeToken` form only when it is the root; a field inside `Response` is fine.
- The dependency is not in a fresh project; without the Gradle line the import fails.
- Gson cannot parse a top-level array into `Response`; the second branch then fails too and you get an empty list, not a crash.

## 9. Final checklist

- `<uses-permission android:name="android.permission.INTERNET" />` is in the manifest.
- The URL is `https://`, or the cleartext flag is set and the URL is `http://`.
- `httpGet`/`httpPost` run inside `io.execute`, never in `onCreate`.
- `setConnectTimeout` and `setReadTimeout` are both set, before `getResponseCode()`.
- The code is checked before reading; non-2xx reads `getErrorStream()`.
- The reader uses `StandardCharsets.UTF_8`.
- The result reaches the views only through `main.post`.
- The last good body is cached and labelled when the network fails.
- On the emulator, the host is `10.0.2.2`, not `localhost`.
- `onDestroy` calls `io.shutdownNow()`.

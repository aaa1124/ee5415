# A04 — AI/API: programming-exam card

**Full code tour:** [`../a04_ai_api.md`](../a04_ai_api.md) · **Other cards:**
[A02](a02_bmi_exam.md) · [A03](a03_enhanced_bmi_exam.md) ·
[A05](a05_storage_exam.md)


*Copied from the private course checkout (`courses/EE5415_Mobile_Apps/assignments/tutorials/exam/`). Paths such as `projects/BMI/...` refer to that checkout, not to this repo; the same patterns are in `../../solved` and the numbered pages.*

**Use this when** the paper says “call an API”, “fetch JSON”, or “show data without
freezing the screen”. The AI feature itself is A04; **HTTP + threading + states** is
what transfers.

**Bridge from what you know.** `ExecutorService` is a worker; `main.post` is the
`setState` that must run on the UI thread; `onSaveInstanceState` is the state that
survives a remount.

**Source status:** reliable. The A04 snapshot is
`assignments/assignment_04/60198185_HouManIP_Assignment04/source/BMI/`; the same Java
code is in `projects/BMI/`. The Java files cited below are identical in both copies;
`app/build.gradle` differs only in the version fields and the A05 `omitLlmKey` switch.

## The whole app in 60 seconds

1. `ReportActivity` creates a `ReportPresenter` with a background executor and a
   main-thread executor.
2. `attach` calculates the local BMI and calls `view.showResult` immediately. The
   local result never waits for the network.
3. It builds a `HealthQuery`. If a cached answer exists, it shows that; otherwise it
   calls `loadAdvice`.
4. `loadAdvice` runs `advisor.fetchAdvice` on the background thread.
5. `LlmHealthAdvisor` sends the HTTP POST, checks the status code, parses the JSON
   reply, and maps failures to an `AdvisorException.Kind`.
6. The result is posted back to the main thread; the Activity shows advice, or an
   error with a retry button.
7. `onSaveInstanceState` caches the advice so rotation does not send a second request.

**5-minute route:** §1 → §3 → §5 → §8.

## Find it fast

- [1. The minimum shape](#1-the-minimum-shape)
- [2. The A04 seam](#2-the-a04-seam)
- [3. HTTP](#3-http)
- [4. JSON](#4-json)
- [5. Loading, error, retry](#5-loading-error-retry)
- [6. Rotation cache](#6-rotation-cache)
- [7. The key](#7-the-key)
- [8. Exam checklist](#8-exam-checklist)
- [9. Do not copy](#9-do-not-copy)

## 1. The minimum shape

**What it is.** A background task that fetches a string, then a main-thread update
that puts it on screen.

**Why it is needed.** Android has **one UI thread**. Network and database work on that
thread blocks drawing and can throw `NetworkOnMainThreadException`; touching a `View`
from any other thread throws `CalledFromWrongThreadException`. So the work goes to a
worker, and only the result comes back to the UI thread.

**How it works.**

1. `Executors.newSingleThreadExecutor()` creates one worker thread with a queue.
2. `io.execute(() -> { ... })` runs the lambda on that worker.
3. `new Handler(Looper.getMainLooper())` creates a `Handler` bound to the UI thread's
   message loop.
4. `main.post(() -> status.setText(text))` queues the UI update on the main thread.

**In the exam:** this 10-line pattern is the core of any “fetch and show” question.
Everything else is request details and error handling.

```java
private final ExecutorService io = Executors.newSingleThreadExecutor();
private final Handler main = new Handler(Looper.getMainLooper());

private void load() {
    status.setText("Loading...");
    io.execute(() -> {
        try {
            String text = fetch(url);
            main.post(() -> status.setText(text));
        } catch (Exception e) {
            main.post(() -> status.setText("Error: " + e.getMessage()));
        }
    });
}

@Override
protected void onDestroy() {
    io.shutdownNow();
    super.onDestroy();
}
```

**Reference:** `ReportPresenter.java`, lines 67–106 (`loadAdvice`) — the same shape,
with a `detached` flag instead of `onDestroy`.

**Trap:** `io.execute` returns immediately. The code after it runs before the fetch
finishes; the result must be handled inside the lambda or the posted callback.

**Trap:** `shutdownNow()` stops new tasks but cannot interrupt a blocking socket read
instantly. The callback still checks `detached`/`destroyed` before touching views.

## 2. The A04 seam

**What it is.** MVP: **Model** (calculation/data), **View** (rendering), **Presenter**
(orchestration). The View is an interface, not the Activity class.

**Why it exists.** The Presenter can be unit-tested without an emulator: a fake View
records which methods were called. The Presenter never touches `Context` or
`R.string`, so it has no Android dependency.

**How it works.**

1. `ReportContract.View` lists what the screen can render: result, loading, advice,
   error, retry visibility.
2. `ReportContract.Presenter` lists what the screen can ask for: attach, detach,
   retry.
3. `ReportActivity implements ReportContract.View`; it forwards the attach call and
   implements each render method.
4. `ReportPresenter` holds a `View` reference. `detach()` sets it to `null`, so a
   late callback cannot touch a dead Activity.

```java
interface View {
    void showResult(BmiResult result);
    void showAiLoading();
    void showAiAdvice(String advice);
    void showAiError(AdvisorException.Kind kind);
    void setRetryVisible(boolean visible);
}

interface Presenter {
    void attach(View view, double heightCm, double weightKg, int age,
                String gender, boolean chinese, String cachedAdvice);
    void detach();
    void retry();
}
```

**Reference:** `ReportContract.java`, lines 10–31; `ReportPresenter.java`, lines 34–52
(`attach`), 54–58 (`detach`).

**Trap:** an interface with one implementation is not architecture by itself. The
value is the **test seam** and the missing `Context`; if you cannot explain that, a
single Activity is the better exam choice.

## 3. HTTP

**What it is.** `HttpURLConnection` is the JDK's manual HTTP client. A request has a
method, URL, headers and optional body; a response has a status code and a body.

**How it works.**

1. `url.openConnection()` creates the connection; cast it to `HttpURLConnection`.
2. `setRequestMethod("POST")` chooses the method. `setDoOutput(true)` is required
   before writing a body.
3. Timeouts bound the wait. Without them, a bad network can hang the spinner forever.
4. Headers describe the body (`Content-Type`) and authenticate (`Authorization`).
5. `getResponseCode()` returns the status; the request has been sent by then. 2xx is
   success; 4xx/5xx are failures.
6. Read the body from `getInputStream()` on success. On an error status,
   `getInputStream()` throws; use `getErrorStream()` if you need the error body.
7. `disconnect()` releases the socket. Put it in `finally`.

**In the exam:** always add the `INTERNET` permission; it is the most common silent
failure.

```java
HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
try {
    c.setRequestMethod("POST");
    c.setConnectTimeout(15000);
    c.setReadTimeout(30000);
    c.setDoOutput(true);
    c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
    c.setRequestProperty("Authorization", "Bearer " + key);

    try (OutputStream out = c.getOutputStream()) {
        out.write(body.toString().getBytes(StandardCharsets.UTF_8));
    }

    int code = c.getResponseCode();
    if (code < 200 || code >= 300) {
        throw new IOException("HTTP " + code);
    }
    String response = readText(c.getInputStream()); // small BufferedReader loop
} finally {
    c.disconnect();
}
```

**Reference:** `LlmHealthAdvisor.java`, lines 24–76 (`fetchAdvice`); `readText` is a
private `BufferedReader` helper in the same class.

**Trap:** the `INTERNET` permission is required:
`<uses-permission android:name="android.permission.INTERNET" />`.

**Trap:** on a 4xx/5xx, `getInputStream()` throws. Read `getErrorStream()` if you
need the error body; the source maps 401/403/429 before reading.

## 4. JSON

**What it is.** JSON is a text format for objects (`{ "key": value }`) and arrays
(`[ ... ]`). Android's built-in `JSONObject` and `JSONArray` parse it without a
library.

**How it works.**

1. The request body mirrors the API's expected shape. For an OpenAI-compatible chat
   API: `model`, `messages`, and optional `temperature`/`max_tokens`.
2. `messages` is an array of objects, each with a `role` (`system` or `user`) and
   `content`.
3. The response has a `choices` array. The answer is at
   `choices[0].message.content`.
4. `optString("content", "")` returns a default when the key is absent;
   `getString("content")` throws instead.

**In the exam:** check `choices != null` and `choices.length() > 0` before reading
index 0. An API error response often has no `choices` at all.

```java
JSONObject body = new JSONObject();
body.put("model", "deepseek-chat");
JSONArray messages = new JSONArray();
messages.put(new JSONObject()
        .put("role", "system")
        .put("content", "Reply in English"));
messages.put(new JSONObject()
        .put("role", "user")
        .put("content", prompt));
body.put("messages", messages);
```

```java
JSONObject root = new JSONObject(response);
JSONArray choices = root.optJSONArray("choices");
if (choices == null || choices.length() == 0) {
    throw new IOException("No choices");
}
JSONObject message = choices.getJSONObject(0).optJSONObject("message");
String content = message == null ? "" : message.optString("content", "");
```

**Reference:** `LlmHealthAdvisor.java`, lines 78–94 (`buildRequestBody`), 96–109
(`parseContent`).

**Trap:** `getString` throws `JSONException` when the key is absent; `optString`
returns a default. Check array length before `getJSONObject(0)`.

## 5. Loading, error, retry

**What it is.** Four mutually exclusive UI states: loading, content, error, retry.
Only one should be visible at a time.

**Why it matters.** A network call has a visible wait and can fail. Without a loading
state the screen looks frozen; without an error and retry state the user is stuck.

**How it works.**

1. A single `showState(View visible)` helper sets each group `VISIBLE` or `GONE`
   based on which one is passed.
2. `showAiLoading` sets loading visible and hides the advice/error/retry.
3. `showAiAdvice` stores the text and shows the content.
4. `showAiError` shows the localized error and a retry button.
5. The local BMI result is rendered **before** any of this, so a network failure never
   hides data the app already has.

```java
private void showState(View visible) {
    loadingGroup.setVisibility(visible == loadingGroup ? View.VISIBLE : View.GONE);
    contentGroup.setVisibility(visible == contentGroup ? View.VISIBLE : View.GONE);
    errorGroup.setVisibility(visible == errorGroup ? View.VISIBLE : View.GONE);
    retryButton.setVisibility(visible == errorGroup ? View.VISIBLE : View.GONE);
}
```

**Reference:** `ReportActivity.java`, lines 192–248 (AI state methods).

**Trap:** the loading indicator must be cleared on **both** success and failure.
Forgetting the error path leaves a spinner that never stops.

**Trap:** render the local result first, then start the network call. A failed request
must not hide data the app already has.

## 6. Rotation cache

**What it is.** Rotation destroys and recreates the Activity. `onSaveInstanceState`
carries small values across that recreation.

**Why it matters.** Without a cache, rotating after a successful call sends the
request again, costs time/tokens, and flashes the loading state.

**How it works.**

1. `onSaveInstanceState(Bundle out)` runs before destruction. Put the advice string
   there.
2. `onCreate(Bundle savedInstanceState)` receives the same bundle. Read the string.
3. Pass it to `presenter.attach(..., cachedAdvice)`.
4. The presenter shows the cached advice and does not call the network.

**What is not cached:** the loading state itself. Rotating while the request is still
running gives the new Activity no advice, so it starts a new request. Say that
explicitly if the paper asks.

```java
@Override
protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
    if (adviceText != null) {
        out.putString("advice", adviceText);
    }
}

// onCreate
String cached = savedInstanceState == null
        ? null : savedInstanceState.getString("advice");
```

**Reference:** `ReportActivity.java`, lines 100–107 (`onSaveInstanceState`).

**Trap:** only a **completed** result is cached. Do not claim “rotation never
re-sends” without that condition.

## 7. The key

**What it is.** A build-time constant generated from a local properties file, not a
string in the source.

**How it works.**

1. `local.properties` (gitignored) holds `LLM_API_KEY=...`.
2. Gradle reads it during the build.
3. `buildConfigField` writes the value into the generated `BuildConfig` class.
4. Java reads `BuildConfig.LLM_API_KEY`.

**Why it matters.** A key in source is committed and shared. An APK built with a key
also exposes it to anyone with the file; do not distribute such a build.

```groovy
def key = localProperties.getProperty('LLM_API_KEY', '')
buildConfigField "String", "LLM_API_KEY", "\"${key}\""
```

**Reference:** `app/build.gradle`, lines 5–30 (key, endpoint, model);
`local.properties` is local and gitignored.

**Trap:** `BuildConfig` is generated. After adding the key, sync/rebuild; the old
value stays until you do.

**Trap:** never hardcode a key in an exam submission. If the paper provides one, read
it from the paper's instructions or a build constant, and say where it came from.

## 8. Exam checklist

- **`INTERNET` permission is in the manifest.** Without it, the call fails.
- **No network call on the main thread.** Use the executor.
- **Every View update runs on the main thread.** Use the handler.
- **Loading clears on success and failure.** Both paths.
- **Timeouts are set.** Connect and read.
- **Response parsing handles missing keys and empty arrays.**
- **Rotation does not crash.** An in-flight request is handled deliberately.
- **The API key is not in source.**

## 9. Do not copy

- The AI feature, prompt text or key unless the paper asks for an LLM.
- `android.support.*` imports.
- The full MVP scaffold if a single Activity is enough under time pressure.

## Source gaps

- `projects/BMI` is the final A05 app; the A04 folder is the reliable A04 snapshot.
- The exact Canvas brief is not in the repo; requirements come from the A04 README,
  which is the student's own summary.
- The endpoint/key is environment-specific; do not assume it works in the lab.

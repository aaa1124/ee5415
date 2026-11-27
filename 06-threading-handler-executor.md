# 06 — Threads, Handler, Executor

**Use this page when the paper says:** "in the background", "do not freeze the screen", "the UI must stay responsive", "show progress while it loads", "read a file or the database", "update the screen when it finishes".

**Package:** every listing uses `com.example.lab`. Replace it with the package Android Studio generated for your project, and keep the folder under `app/src/main/java/` in step with it.

**Project:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById`. This page adds no Gradle dependency.

## The 30-second version

| Question | Answer |
|---|---|
| Which thread may touch a view? | The main (UI) thread only. |
| How does work get off it? | `ExecutorService`, `Thread`, or legacy `AsyncTask`. |
| How does the result get back? | `Handler(Looper.getMainLooper()).post(...)` or `runOnUiThread(...)`. |
| Where is the executor created? | Once, as an Activity field. |
| Where is it stopped? | `onDestroy()`, with `shutdownNow()`. |
| What guards a late callback? | `isFinishing()` / `isDestroyed()` check |

**Pattern picker**

| The paper wants | Use | Section |
|---|---|---|
| One background job, then update a view | `ExecutorService` + `Handler` | 5 |
| A single throw-away background job | `Thread` + `runOnUiThread` | 6 |
| A file or SQLite read/write off the UI thread | Executor, same shape | 7 |
| The course's `AsyncTask` form | `AsyncTask` (deprecated) | 9 |
| A Kotlin/coroutines question | note only | 10 |

**Files on this page**

| File | Role |
|---|---|
| `AndroidManifest.xml` | registers both Activities |
| `res/layout/activity_threads.xml` | executor / thread / file screen |
| `ThreadsActivity.java` | the full working example |
| `res/layout/activity_async_task.xml` | AsyncTask screen |
| `AsyncTaskActivity.java` | legacy AsyncTask form |

## 1. The rule

Android's view toolkit is **not thread-safe**. A view hierarchy belongs to the thread that created it — the main thread — and only that thread may call its methods. A worker that calls `setText` throws:

```text
android.view.ViewRootImpl$CalledFromWrongThreadException:
Only the original thread that created a view hierarchy can touch its views.
```

The main thread also runs input dispatch, lifecycle callbacks, `Handler` messages and drawing. Block it and the app stops responding; Android shows an ANR after roughly five seconds without input handling.

```text
main thread ── click ──► io.execute(task)
                             │  worker: file / DB / network / decode
                             ▼
main thread ◄── main.post(result) ── Handler(Looper.getMainLooper())
```

Three handoffs, all valid from an Activity:

| Call | Notes |
|---|---|
| `runOnUiThread(runnable)` | Activity method; runs immediately if already on main. |
| `view.post(runnable)` | Queues on the view's thread; useful when you only hold the view. |
| `new Handler(Looper.getMainLooper()).post(runnable)` | Reusable field; cancellable with `removeCallbacksAndMessages(null)`. |

<details><summary>Why</summary>

A `View` is a plain object with mutable fields, and the toolkit does not synchronize them. If a worker writes `text` while the main thread is measuring or drawing, the view can render a half-updated state, or a listener can observe a field mid-change. Instead of locking every view, Android checks the thread at the point of the call and throws. That is why the rule is absolute rather than advisory: the exception is the framework refusing an unsafe write, not a style warning.

The check is about the **view hierarchy's** thread, which for a normal app is the main thread of the process. A `Handler` does not create a thread; it only enqueues a message onto the `Looper` of the thread it was built on. `Handler(Looper.getMainLooper())` therefore runs its `Runnable` on main whenever that `Runnable` was posted from.

</details>

**Traps**

- Blocking the main thread does not throw; it freezes the app and ends in an ANR.
- `Toast.makeText(...).show()` from a worker is not reliable: without a `Looper` on that thread it can throw `RuntimeException: Can't toast on a thread that has not called Looper.prepare()`. Post it.
- `runOnUiThread` after `finish()` still runs — the view is merely detached. Guard it.
- A `Handler` built on a worker thread that has no `Looper` throws at construction.

## 2. Register both screens

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="Threads"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.DarkActionBar">

        <activity
            android:name=".AsyncTaskActivity"
            android:exported="false" />

        <activity
            android:name=".ThreadsActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**What to change**

- Keep your generated `android:theme` line if it names a theme in `res/values/themes.xml`; `Theme.AppCompat.Light.DarkActionBar` is used here because it always resolves with AppCompat.
- If `ThreadsActivity` is not the launcher, move the `<intent-filter>` to your real first screen.
- Add `android:icon="@mipmap/ic_launcher"` if you want the template icon back.

**Check it works**

- The app installs and opens on the executor screen; the title bar reads "Threads".
- Only one launcher icon exists; `AsyncTaskActivity` has no intent filter, so it can only be opened with an Intent.

**Traps**

- A missing `<activity>` entry throws `ActivityNotFoundException` only when you navigate to it.
- `android:exported` is required on any component with an intent filter once `targetSdk` is 31+.
- A package mismatch between `namespace` and `package com.example.lab;` shows up as `R` not found.

## 3. The screen

**`app/src/main/res/layout/activity_threads.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/threads_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Ready"
        android:textSize="18sp" />

    <ProgressBar
        android:id="@+id/threads_progress"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center_horizontal"
        android:layout_marginTop="12dp"
        android:visibility="gone" />

    <Button
        android:id="@+id/threads_executor"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Load with Executor" />

    <Button
        android:id="@+id/threads_thread"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Load with Thread" />

    <Button
        android:id="@+id/threads_file"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Read a file off the UI thread" />

    <Button
        android:id="@+id/threads_clear"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Clear" />
</LinearLayout>
```

**What to change**

- Rename ids only if you also rename them in `ThreadsActivity`.
- Add an `EditText` above the buttons when the work needs an input; read it **before** starting the worker, because views are main-thread only.

**Check it works**

- The screen shows the status line, four buttons and no spinner.
- Rotating the empty screen keeps every button visible and does not crash.

**Traps**

- `android:layout_gravity` on the `ProgressBar` only centres it inside a `LinearLayout`.
- A `ScrollView` root would need exactly one child; this layout does not need scrolling.
- A view with a duplicate id in the same layout fails at inflation.

## 4. The full Activity

**`app/src/main/java/com/example/lab/ThreadsActivity.java`**

```java
package com.example.lab;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadsActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private TextView status;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_threads);

        status = findViewById(R.id.threads_status);
        progress = findViewById(R.id.threads_progress);

        findViewById(R.id.threads_executor).setOnClickListener(v -> loadWithExecutor());
        findViewById(R.id.threads_thread).setOnClickListener(v -> loadWithThread());
        findViewById(R.id.threads_file).setOnClickListener(v -> loadFile());
        findViewById(R.id.threads_clear).setOnClickListener(v -> status.setText("Ready"));
    }

    /** Executor + Handler: the default choice for one background job. */
    private void loadWithExecutor() {
        status.setText("Working on an executor...");
        progress.setVisibility(View.VISIBLE);
        io.execute(() -> {
            String result = slowWork("executor");
            main.post(() -> showResult(result));
        });
    }

    /** Plain Thread + runOnUiThread: shorter, but no queue and no reuse. */
    private void loadWithThread() {
        status.setText("Working on a thread...");
        progress.setVisibility(View.VISIBLE);
        new Thread(() -> {
            String result = slowWork("thread");
            runOnUiThread(() -> showResult(result));
        }, "worker").start();
    }

    /** File IO on the same executor; SQLite would go in exactly the same place. */
    private void loadFile() {
        status.setText("Reading a file...");
        progress.setVisibility(View.VISIBLE);
        io.execute(() -> {
            String result;
            try {
                result = fileRoundTrip();
            } catch (IOException e) {
                result = "File error: " + e.getMessage();
            }
            final String text = result;
            main.post(() -> showResult(text));
        });
    }

    /** Stands in for a database query, a network call or a bitmap decode. */
    private String slowWork(String tag) {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return tag + " interrupted";
        }
        return tag + " finished at " + System.currentTimeMillis();
    }

    /** Writes on the first run, reads on later runs, so persistence is visible. */
    private String fileRoundTrip() throws IOException {
        try {
            return "File read: " + readText("result.txt");
        } catch (FileNotFoundException e) {
            writeText("result.txt", "created " + System.currentTimeMillis());
            return "File created: " + readText("result.txt");
        }
    }

    private void writeText(String name, String text) throws IOException {
        try (FileOutputStream out = openFileOutput(name, MODE_PRIVATE)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String readText(String name) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (FileInputStream in = openFileInput(name);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    /** Runs on the main thread; the guard drops results for a dead Activity. */
    private void showResult(String text) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        progress.setVisibility(View.GONE);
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
| `loadWithExecutor()` | `ExecutorService` + `Handler` | 5 |
| `loadWithThread()` | `Thread` + `runOnUiThread` | 6 |
| `loadFile()` | file IO off the UI thread | 7 |
| `showResult()` | main-thread handoff + destroy guard | 5 |
| `onDestroy()` | `shutdownNow()` + handler cleanup | 8 |

## 5. Pattern: ExecutorService + Handler

The whole shape is three lines: create the executor once, `execute` a lambda, do the work, `post` the result.

```text
field:   io   = Executors.newSingleThreadExecutor()
field:   main = new Handler(Looper.getMainLooper())

click -> io.execute(() -> { result = slow(); main.post(() -> view.setText(result)); })
```

<details><summary>Why</summary>

Creating an OS thread costs stack allocation and a system call; `newSingleThreadExecutor()` creates one worker and reuses it for every task. A single-thread executor also **serialises** the tasks, which is what you want for SQLite writes and for "load, then reload" flows: two taps cannot interleave their database work.

`execute` returns immediately, so the click handler finishes and the main thread goes back to draining input. `Handler.post` puts the `Runnable` at the tail of the main queue; it runs after the current lifecycle callback and after any pending input, never in the middle of one.

</details>

**What to change**

- Replace the body of `slowWork(...)` with the real work and keep the return value a `String` (or another immutable object) so it can cross threads safely.
- If you update two views, do both inside the single `main.post` lambda.
- To pass a number, `final int value = ...;` before posting, or use a field; a lambda can only capture effectively final locals.

**Check it works**

- Tap **Load with Executor**: status shows "Working on an executor...", the spinner appears, and after about 1.5 s the status shows `executor finished at ...`.
- While it runs, tap **Clear**: the status changes immediately, proving the UI thread is free; the worker's result replaces it when it arrives.
- Tap twice quickly: two tasks queue on the one worker and complete in order.

**Traps**

- `status.setText(...)` directly inside `io.execute` throws `CalledFromWrongThreadException`.
- Creating the executor inside the click listener leaks a thread per tap and never shuts them down.
- `main.post` after `shutdownNow()` can still run if it was already queued; `removeCallbacksAndMessages(null)` removes queued posts but not the running task.
- An uncaught exception on a worker thread reaches the default handler and kills the process; catch `Exception` and post the error text.

## 6. Pattern: Thread + runOnUiThread

```text
new Thread(() -> { result = slow(); runOnUiThread(() -> view.setText(result)); }).start();
```

<details><summary>Why</summary>

A `Thread` is the smallest unit the OS schedules; `start()` hands it to the scheduler and returns, while `run()` would execute the body on the calling thread. `runOnUiThread` is an `Activity` convenience that posts to the main queue when called from a worker, and executes inline when called from main. That inline behaviour is why the destroy guard still matters: a queued `runOnUiThread` body runs even if the Activity has since been destroyed.

Use a bare `Thread` for a single one-shot job you will never repeat. As soon as you need a queue, ordering, or reuse, the executor is shorter to reason about.

</details>

**What to change**

- Swap the body inside `loadWithThread` for your work; keep `start()`, never `run()`.
- Give the thread a name (second argument) so Logcat is readable.

**Check it works**

- Tap **Load with Thread**: same spinner and timing as the executor path.
- Tap **Clear** while it runs; the status changes at once, then the result arrives.

**Traps**

- `thread.run()` on the main thread runs `slowWork` on main and freezes the UI; no exception, just an ANR.
- A new thread per tap has no queue and no bound; ten taps means ten concurrent workers.
- `runOnUiThread` from a worker still runs after `onDestroy`; guard inside it.
- An uncaught exception in the thread kills the app; wrap the body.

## 7. Pattern: file and SQLite IO off the UI thread

`loadFile()` uses the same executor as any other slow call. `openFileOutput` / `openFileInput` are `Context` methods and are safe to call from a worker; they touch the app's private directory, so no permission is needed.

For SQLite, the calls go in exactly the same place:

| Call | Thread |
|---|---|
| `new NoteDb(this)` | main is acceptable; it does not open the file yet |
| `getWritableDatabase()`, `insert`, `update`, `delete` | worker |
| `query(...)` and the `Cursor` loop | worker |
| `cursor.close()` | worker, in `try`-with-resources |
| `adapter.notifyDataSetChanged()` or `textView.setText(...)` | main, inside `main.post` |

<details><summary>Why</summary>

File and database calls block on disk. A small write on a fast emulator may take a millisecond, which hides the bug; the same code on a cold device or a large table takes hundreds of milliseconds and drops frames, and a big query can pass the 5 s ANR limit.

SQLite is safe across threads but not free: one `SQLiteDatabase` connection serialises writes internally. Using a single-thread executor keeps the order of your operations the same as the order of the taps, which avoids "insert then query returns the old list" races.

</details>

**What to change**

- Change the filename and the text to your data.
- For SQLite: open the helper in the worker, build a `List<Note>` there, and pass the finished list to `main.post`, where the adapter is updated.
- Keep the progress indicator on while the worker runs and hide it in the same `main.post`.

**Check it works**

- First tap: `File created: created 1732...`.
- Second tap: `File read: created 1732...` with the **same** number, proving it came from disk.
- Close the app from Recents, reopen, tap again: same number again — the file survived process death.
- Rotate during the read: no crash.

**Traps**

- `FileNotFoundException` on the first run is normal, not an error; branch on it.
- `getWritableDatabase()` in `onCreate` can ANR on a large database; open it in the worker.
- A `Cursor` left open leaks; close it in `try`-with-resources.
- Do not keep an Activity in a static field for a long-lived DB helper; use `getApplicationContext()` if it must outlive the screen.

## 8. Pattern: shutdown in onDestroy

The end of the complete file above is the cleanup: `super.onDestroy()`, then `io.shutdownNow()`, then `main.removeCallbacksAndMessages(null)`. Those three calls are the whole pattern.

<details><summary>Why</summary>

The lambda passed to `execute` holds a reference to the Activity (through `status`, `showResult`, `this`). Until the task finishes, that reference keeps the destroyed Activity alive — a leak, and on rotation one leaked instance per rotation.

`shutdownNow()` drains the queue, interrupts the running task and returns the tasks that never ran. `shutdown()` would let queued tasks finish, which is wrong when the screen is gone. Neither method can force a task to stop: a thread blocked in a socket read only notices the interrupt when the read returns or the read timeout fires, which is another reason for `setReadTimeout`.

</details>

**What to change**

- Keep the cleanup calls in every Activity that owns an executor or a handler.
- If the executor is shared app-wide (a singleton), do **not** shut it down per Activity; only remove the handler callbacks.

**Check it works**

- Start a load, press Back immediately: no crash, no `ViewRootImpl` exception in Logcat.
- Rotate during a load: the new screen shows "Ready" (the old result is dropped), and Logcat shows no leak warning from the old instance.

**Traps**

- `shutdownNow()` does not guarantee the task stopped; the destroy guard is still required.
- `removeCallbacksAndMessages(null)` removes every post on that handler, including ones you wanted; that is fine only because this handler is owned by the Activity.
- After `shutdownNow()`, `execute` throws `RejectedExecutionException`; do not reuse the executor.

## 9. Pattern: AsyncTask (legacy form)

`AsyncTask` still compiles on `compileSdk 32`, but it is deprecated. Use it only when the paper or the lecture explicitly names it; otherwise the executor form is less code and no more fragile across rotation.

**`app/src/main/res/layout/activity_async_task.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/async_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Ready"
        android:textSize="18sp" />

    <ProgressBar
        android:id="@+id/async_progress"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:max="100"
        android:progress="0"
        android:visibility="gone" />

    <Button
        android:id="@+id/async_start"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Start AsyncTask" />
</LinearLayout>
```

**`app/src/main/java/com/example/lab/AsyncTaskActivity.java`**

```java
package com.example.lab;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

@SuppressWarnings("deprecation")
public class AsyncTaskActivity extends AppCompatActivity {
    private TextView status;
    private ProgressBar progress;
    private LoadTask task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_async_task);

        status = findViewById(R.id.async_status);
        progress = findViewById(R.id.async_progress);

        findViewById(R.id.async_start).setOnClickListener(v -> startTask());
    }

    private void startTask() {
        if (task != null && task.getStatus() == AsyncTask.Status.RUNNING) {
            return;
        }
        task = new LoadTask();
        task.execute();
    }

    /** Params = Void, Progress = Integer, Result = String. */
    private class LoadTask extends AsyncTask<Void, Integer, String> {
        @Override
        protected void onPreExecute() {
            status.setText("Working...");
            progress.setProgress(0);
            progress.setVisibility(View.VISIBLE);
        }

        @Override
        protected String doInBackground(Void... params) {
            for (int step = 1; step <= 4; step++) {
                if (isCancelled()) {
                    return null;
                }
                sleep(400);
                publishProgress(step * 20);
            }
            return "AsyncTask done after 4 steps";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            progress.setProgress(values[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            progress.setVisibility(View.GONE);
            if (result != null) {
                status.setText(result);
            }
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    protected void onDestroy() {
        if (task != null) {
            task.cancel(true);
        }
        super.onDestroy();
    }
}
```

<details><summary>Why</summary>

The four callbacks are the whole contract: `onPreExecute` (main) → `doInBackground` (worker, `publishProgress` allowed) → `onProgressUpdate` (main) → `onPostExecute` (main). Only `doInBackground` is off the UI thread, so only it may block, and it may not touch views.

`AsyncTask` was deprecated in API 30 because the task is tied to one Activity instance: rotation destroys that instance while the task keeps running, and `onPostExecute` then writes to a dead view. `cancel(true)` plus the `isCancelled()` check is the minimum defence. Since API 11, tasks also run **serially** on one background thread unless you pass an explicit executor, so it is not a parallelism tool.

</details>

**What to change**

- Replace the loop in `doInBackground` with the real work; call `publishProgress(20)`, `publishProgress(40)` and so on only if you need a bar.
- Return the type your screen needs, and update the `onPostExecute` parameter to match.
- Change `AsyncTask<Void, Integer, String>` consistently: the `extends` clause and each callback's parameter type.

**Check it works**

- Tap **Start AsyncTask**: status "Working...", bar advances 20 → 40 → 60 → 80, then "AsyncTask done after 4 steps" and the bar hides.
- Press Back mid-run: no crash and no `onPostExecute` on the destroyed instance (the task was cancelled).
- Rotate mid-run: same, because `onDestroy` cancels the old task.

**Traps**

- Touching `status` inside `doInBackground` throws `CalledFromWrongThreadException`.
- A non-static inner `LoadTask` holds the Activity; without `cancel` a rotation leaks it.
- `execute()` must be called on the main thread; call it from `onCreate` or a click listener.
- Deprecated means "compiles with a warning", not "removed"; do not mix it with the executor pattern for the same job.

## 10. Coroutines note (Kotlin only)

This project is Java, so there is nothing to paste here. Keep the vocabulary for a theory question, or for the case where the paper lets you choose Kotlin.

| Idea | Meaning |
|---|---|
| `Dispatchers.Main` | UI thread |
| `Dispatchers.IO` | network, file, database |
| `Dispatchers.Default` | CPU-bound work |
| `launch` | starts a coroutine, returns a `Job` |
| `async` | returns a `Deferred`, read with `await()` |
| `runBlocking` | blocks the calling thread; tests and `main()` only |

```kotlin
// Reference only: Kotlin, not part of the Java project.
lifecycleScope.launch {
    val body = withContext(Dispatchers.IO) { fetch(url) }
    status.text = body
}
```

A coroutine suspends rather than blocking: the function gives up its thread at `withContext` and resumes on the dispatcher it asked for, so the `status.text` line is already back on main. `lifecycleScope` cancels the coroutine when the Activity is destroyed, which is the leak protection the Java version implements by hand.

**Traps**

- Coroutines need the Kotlin plugin; a Java-only project cannot compile this file.
- `GlobalScope` is not tied to the Activity and leaks like an un-cancelled thread.
- `runBlocking` on the main thread freezes the UI, exactly like `Thread.sleep`.

## 11. Rotation, leaks and the final check

A background task does not survive rotation with its Activity. The old instance is destroyed, the task finishes, `showResult` sees `isDestroyed()` and drops the result, and the new instance shows "Ready". That is safe, but the user loses the answer.

If the paper rotates or backgrounds the app mid-load, persist the result where the new instance can read it: write it to a file, a preference or SQLite inside the worker **before** posting, and read it in `onCreate`. A `ViewModel` also survives rotation, but not process death, so it does not replace storage.

**Symptom → cause**

| Symptom | Cause |
|---|---|
| `CalledFromWrongThreadException` | a view was touched on a worker |
| UI freezes, then ANR | `Thread.sleep`, network or a big query on main |
| Nothing updates | missing `main.post`, or the wrong view id |
| Result disappears after rotation | destroy guard dropped it; persist and reload |
| Crash after leaving the screen | post to a destroyed Activity, or no `shutdownNow()` |

**Final 60-second check**

- `ExecutorService io` and `Handler main` are fields, created once.
- Every view write is inside `main.post` / `runOnUiThread` / the click listener.
- `showResult` starts with `isFinishing() || isDestroyed()`.
- `onDestroy` calls `io.shutdownNow()`.
- Slow work is never in `onCreate`, a click listener body, or `onPostExecute`.

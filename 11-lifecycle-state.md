# 11 — Lifecycle and state

**Use this page when** the paper says *rotate*, *survive*, *remember*, *Back*, *timer*, or *reopen*. Rotation is the single most common source of lost marks: the app works in the demo, the marker rotates the emulator, the result disappears.

Every listing uses `com.example.lab`; replace it with your project package.

## 1. Callback order

| Situation | Callbacks, in order | Ends in |
|---|---|---|
| First launch | `onCreate` → `onStart` → `onResume` | Resumed |
| Home / app to background | `onPause` → `onStop` → (`onSaveInstanceState`) | Stopped |
| Return from Home, same process | `onRestart` → `onStart` → `onResume` | Resumed |
| Another Activity covers it, then Back | `onPause` → `onStop` → *other Activity* → `onRestart` → `onStart` → `onResume` | Resumed |
| Dialog-themed Activity on top (translucent) | `onPause` → `onResume` | Resumed |
| **Rotate** | `onPause` → `onStop` → `onSaveInstanceState` → `onDestroy` → `onCreate` → `onStart` → `onRestoreInstanceState` → `onResume` | Resumed |
| Back / `finish()` | `onPause` → `onStop` → `onDestroy` | Destroyed |
| Process killed in the background, then return | `onCreate` → `onStart` → `onRestoreInstanceState` → `onResume` | Resumed |

Notes:

- `onRestart` runs **only** when coming back from Stopped, never from Paused. Use it for a refresh (re-read the database), not for one-time setup.
- `onSaveInstanceState` runs after `onStop` when your app targets API 28+ (this project targets 32). Do not depend on the exact slot; the point is that it runs before `onDestroy` on a rotation.
- `onRestoreInstanceState` is optional to override; most apps restore in `onCreate` from the same `Bundle`.
- A dialog-hosted Activity pauses the one below but does not stop it, so `onStart` does not run again when the dialog closes.
- A plain `AlertDialog` is a window owned by the Activity, not an Activity of its own: showing it does not pause or stop anything. The row above is for a translucent, dialog-themed **Activity**.

<details><summary>Why</summary>

The Activity object is **destroyed and rebuilt** on rotation. It is not the same object with a new size: `onCreate` runs again, fields are re-initialised, and any value you computed is gone unless you saved it.

`onPause` means “not focused”, not “invisible” — a dialog still shows the Activity behind it. `onStop` means invisible. `onDestroy` is the end of the instance, but it is **not** a reliable save point: the process can be killed while stopped, without `onDestroy`.

The saved `Bundle` is the system's mechanism for “rebuild this screen as it was”. It is delivered to `onCreate` and `onRestoreInstanceState` of the new instance.

</details>

## 2. What survives what

“Kept” means restored, not the same object.

| Thing | Rotation | Process death (system kill) | Back / finish | Reopen app later |
|---|---|---|---|---|
| Activity fields | lost | lost | lost | lost |
| `EditText` text (view has an id) | kept automatically | kept via the Bundle | lost | lost |
| `onSaveInstanceState` Bundle | kept | kept | not called | no |
| ViewModel | kept | **lost** | cleared | lost |
| `static` field | kept (same process) | **lost** | kept until the process dies | maybe |
| SharedPreferences, file, SQLite | kept | kept | kept | kept |
| Intent extras | kept (intent redelivered) | kept | n/a | only if launched with them |

<details><summary>Why</summary>

A `static` field looks like it survives rotation, and it does — as long as the process lives. It is shared by every instance, leaks the old Activity if it holds one, and disappears on process death. It is not persistence.

A `ViewModel` survives rotation because it is stored outside the Activity instance, and it is cleared when the Activity is finished for real. It does **not** survive process death; for that use `onSaveInstanceState` (small) or a file/database (durable).

The `onSaveInstanceState` Bundle survives rotation and system-initiated process death. It is not durable storage: Back does not save it, and the app being swiped away usually discards it.

`EditText` restores its own text because the view hierarchy state is saved into the same Bundle when the view has an id. That is convenience, not a design: a computed result in a `TextView`, a selected spinner item, or a counter still needs explicit saving.

</details>

## 3. Pattern — save a counter and an `EditText` value

**Files:** `res/layout/activity_state.xml`, `StateActivity.java`, one `<activity>` entry.

### `res/layout/activity_state.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/name_input"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Name"
        android:inputType="textPersonName" />

    <Button
        android:id="@+id/greet"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Greet" />

    <TextView
        android:id="@+id/count_view"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="24dp"
        android:text="Count: 0"
        android:textSize="24sp" />

    <Button
        android:id="@+id/increment"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="+1" />

</LinearLayout>
```

### `StateActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StateActivity extends AppCompatActivity {

    private static final String KEY_COUNT = "count";
    private static final String KEY_NAME = "name";

    private int count;
    private EditText nameInput;
    private TextView countView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_state);

        nameInput = findViewById(R.id.name_input);
        countView = findViewById(R.id.count_view);

        if (savedInstanceState != null) {
            count = savedInstanceState.getInt(KEY_COUNT, 0);
            nameInput.setText(savedInstanceState.getString(KEY_NAME, ""));
        }
        showCount();

        findViewById(R.id.increment).setOnClickListener(v -> {
            count++;
            showCount();
        });

        findViewById(R.id.greet).setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Type a name first", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Hello, " + name, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCount() {
        countView.setText("Count: " + count);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_COUNT, count);
        outState.putString(KEY_NAME, nameInput.getText().toString());
    }
}
```

```xml
<!-- AndroidManifest.xml, inside <application> -->
<activity
    android:name=".StateActivity"
    android:exported="false" />
```

Make it the launcher (move the `MAIN`/`LAUNCHER` filter from `MainActivity`) or open it from `MainActivity` with `startActivity(new Intent(this, StateActivity.class));`.

<details><summary>Why</summary>

The `int` is not a view, so nothing restores it automatically. `onSaveInstanceState` copies it into the Bundle, and `onCreate` reads it when `savedInstanceState != null`.

The `EditText` would usually restore itself, but saving it explicitly makes the rule visible and survives the case where the view's automatic state is unavailable. It also shows the type contract: `putInt`/`getInt`, `putString`/`getString`.

`savedInstanceState != null` means **this is a recreation**, not “the user has used the app before”. On a cold first launch it is `null`. It can also be non-null after process death, which is exactly when you want the values back.

`setContentView` must run before `findViewById`. The restore block sits after both, so the views exist.

</details>

**What to change**

- The key names and value types. Every `putX` needs the matching `getX` with a default.
- The widgets; for a `Spinner`, save the selected position (`putInt`) and call `setSelection` on restore. For a `RadioGroup`, save `getCheckedRadioButtonId()`.
- If you replace the generated `MainActivity`, keep its inset/edge-to-edge block or accept the layout drawing under the status bar.

**Check it works**

1. Type a name, tap **+1** three times: “Count: 3”.
2. Rotate: the name and “Count: 3” are still there.
3. Tap **+1**: “Count: 4”.
4. Enable **Developer options → Don't keep activities**, press Home, then return: the count and name are restored from the Bundle (this simulates process death).
5. Swipe the app from Recents and reopen: count 0, name empty. That is correct — a deliberate exit is not a restore.

**Traps**

- Saving in `onDestroy` is too late: the process can die without it.
- Putting a `View`, a `Context`, or a callback in the Bundle throws `NotSerializableException` or `BadParcelableException`. Save primitives, strings, and small `Parcelable`s.
- The Bundle has a practical limit around 1 MB; a large bitmap or list gives `TransactionTooLargeException`.
- `onSaveInstanceState` is not called on Back, so “restore after Back” is impossible; write durable data when the user confirms, or in `onStop`.
- A `TextView` result is not an `EditText`: it does not save itself. Save the value that produced it.
- `android:configChanges="orientation|screenSize"` is not a fix; it hides the problem and breaks other configuration changes. Do not use it to avoid state handling.

## 4. Pattern — intercept Back with `onBackPressedDispatcher`

Paste this method into the Activity and call `setupBackHandler();` at the end of `onCreate`.

```java
private void setupBackHandler() {
    getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            new AlertDialog.Builder(StateActivity.this)
                    .setTitle("Leave this screen?")
                    .setMessage("The counter will be lost.")
                    .setPositiveButton("Leave", (dialog, which) -> finish())
                    .setNegativeButton("Stay", null)
                    .show();
        }
    });
}
```

Imports:

```java
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
```

<details><summary>Why</summary>

`getOnBackPressedDispatcher()` is the modern Back API. A callback is registered with the Activity as the `LifecycleOwner`, so it is active only while the Activity is alive, and the dispatcher runs callbacks in reverse order of registration (last added wins).

Overriding `onBackPressed()` still compiles but is deprecated on API 33+, and it does not compose with fragments that register their own callbacks. Use the dispatcher.

To run the **default** Back behaviour after your code, disable the callback and re-dispatch:

```java
OnBackPressedCallback callback = new OnBackPressedCallback(true) {
    @Override
    public void handleOnBackPressed() {
        setEnabled(false);
        getOnBackPressedDispatcher().onBackPressed();
    }
};
getOnBackPressedDispatcher().addCallback(this, callback);
```

Without `setEnabled(false)`, `onBackPressed()` calls the same callback again and you loop.

</details>

**What to change**

- The dialog text and buttons; use `finish()` for “leave”, `null` for “stay”.
- `StateActivity.this` in the dialog builder; use your own Activity's name.
- The double-press-to-exit variant: keep a `boolean backPressedOnce` field, show a Toast on the first press, and `finish()` on the second.
- If the paper does not ask, do not intercept Back at all; the default is correct.

**Check it works**

1. Press Back: the dialog appears; the Activity stays behind it.
2. Tap **Stay**: the dialog closes, the Activity remains.
3. Press Back, tap **Leave**: the Activity finishes.
4. Rotate with the dialog open: the dialog disappears and the screen rebuilds; pressing Back again shows a fresh dialog.

**Traps**

- Registering a callback in `onCreate` and never disabling it means the user can never leave with Back; that is the point here, so give a working Leave button.
- A `Toast` on the first Back needs a Handler delay to reset the flag; a stale flag lets the second Back exit much later.
- Do not hold an `AlertDialog` in a field without dismissing it in `onDestroy`; a leaked window crashes on rotation.

## 5. Keeping a timer across rotation

A `Thread`, `Handler`, or `CountDownTimer` tied to the Activity dies with it, and a callback posted to the old Activity crashes or leaks. The smallest fix: save the **start time**, rebuild the ticker, and compute elapsed time.

Add these members to the Activity:

```java
private static final String KEY_START = "start_elapsed";

private long startElapsed;
private TextView timerView;
private final Handler ticker = new Handler(Looper.getMainLooper());

private final Runnable tick = new Runnable() {
    @Override
    public void run() {
        long seconds = (SystemClock.elapsedRealtime() - startElapsed) / 1000;
        timerView.setText(seconds + " s");
        ticker.postDelayed(this, 1000);
    }
};
```

Lifecycle lines:

```java
// end of onCreate, after timerView is assigned from your layout
if (savedInstanceState != null) {
    startElapsed = savedInstanceState.getLong(KEY_START, SystemClock.elapsedRealtime());
} else {
    startElapsed = SystemClock.elapsedRealtime();
}

@Override
protected void onStart() {
    super.onStart();
    ticker.post(tick);
}

@Override
protected void onStop() {
    ticker.removeCallbacks(tick);
    super.onStop();
}

@Override
protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putLong(KEY_START, startElapsed);
}
```

<details><summary>Why</summary>

`SystemClock.elapsedRealtime()` is milliseconds since boot and keeps counting while the app is stopped, so the displayed time stays correct across a rotation and even a short trip to the background. Only the start time needs saving; the current value is derived.

Updating the view in `onStart` and removing the callbacks in `onStop` means the ticker does not run while the screen is invisible. Because the elapsed time is computed from `startElapsed`, skipping ticks costs nothing.

If the timer must keep running while the user is in another app, a Handler is not enough: the process can be killed. That needs a foreground service (page 10). For an exam, “survives rotation” is almost always the requirement, not “runs forever”.

A `ViewModel` is the alternative: hold `startElapsed` and a `MutableLiveData<Long>` there, and let the Activity observe. The timer survives rotation without the Bundle, but not process death, so you still save the start time if that matters.

</details>

**What to change**

- The `Runnable` body; keep the `postDelayed(this, 1000)` or the timer runs once.
- The interval and the display format.
- If the timer must pause when the user leaves, save **elapsed** instead of the start time and reset the base in `onStart`.

**Check it works**

1. Start the screen; the text counts up once per second.
2. Rotate after 5 seconds: the count continues from about 5, not 0.
3. Press Home for 3 seconds, return: the count jumps forward by the time spent away.
4. Leave the screen: no crash and no “Handler on a dead Activity” in logcat.

**Traps**

- `ticker.postDelayed` from a background thread is fine (the Handler is main), but touching the view from a background thread is not.
- Forgetting `removeCallbacks` in `onStop` keeps updating a stopped view and leaks the Activity.
- `Thread.sleep` on the main thread freezes the UI; the Handler is not a worker thread.
- A `Timer`/`TimerTask` also needs cancelling, and it runs on its own thread; post to the main thread before touching a view.

## 6. `isFinishing()` and `isDestroyed()`

Inside a main-thread callback that arrived late (`main` is the main-thread Handler, `resultView` is an Activity field):

```java
main.post(() -> {
    if (isFinishing() || isDestroyed()) {
        return;
    }
    resultView.setText(result);
});
```

<details><summary>Why</summary>

`isFinishing()` is `true` after `finish()` or the user pressed Back: the Activity is on its way out. `isDestroyed()` is `true` after `onDestroy` has run (API 17+). Either means “do not touch these views”.

The important trap: **`isFinishing()` is `false` during a rotation.** The old Activity is being destroyed, but it is not finishing; the app is being recreated. The guard prevents a crash if the callback lands after `onDestroy`, but it does not stop the leak (the executor still holds the old Activity until the task ends), and it does not deliver the result to the new Activity. For rotation, use a `ViewModel`, or detach the callback and let the new screen re-request.

`isChangingConfigurations()` is `true` during a rotation or another configuration change; it is useful for logging, not for saving.

</details>

**What to change**

- The guard belongs **inside** the main-thread callback, after the background work, not before it.
- Shut down the executor in `onDestroy`; a guard alone does not cancel the work.

**Check it works**

- Tap a button that starts slow work, then immediately press Back: no crash.
- Rotate during the work: no crash, and the result may be dropped; the new screen must be able to re-request it.

**Traps**

- Checking `isFinishing()` on a background thread is a data race; post to main first.
- `isDestroyed()` on API < 17 does not exist, but minSdk 21 is fine.
- A `static` reference to the Activity or a view survives the guard and leaks; do not add one to “fix” state.

## 7. Exam checklist

- [ ] Every value the marker can see after a rotation is either a view with an id (auto) or saved in `onSaveInstanceState`.
- [ ] Restore happens after `setContentView` and `findViewById`.
- [ ] `savedInstanceState != null` guards the restore, not the first-run setup.
- [ ] A timer saves its start time and rebuilds its Handler; callbacks are removed in `onStop`/`onDestroy`.
- [ ] Back is either untouched or handled with `OnBackPressedDispatcher` and a way out.
- [ ] Durable data (records, high scores) is in preferences/SQLite, not in a static field.
- [ ] Rotate the emulator once before submitting, on every screen that holds state.

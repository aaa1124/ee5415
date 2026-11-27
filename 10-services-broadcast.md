# 10 — Services and broadcast receivers

**Use this page when** the paper says *background*, *keep running*, *service*, *broadcast*, *battery*, or *system event*. These are **low-probability** exam features — the course tutorials barely use them. Build the core screen first, then add a service or a receiver if the paper names one.

Every listing uses `com.example.lab`; replace it with your project package.

## 1. Three service shapes

| Shape | Started with | Stops when | Use |
|---|---|---|---|
| Started | `startService(intent)` | `stopSelf()` / `stopService()` | fire-and-forget work, no result back to the UI |
| Bound | `bindService(...)` | all clients unbind | the Activity calls methods on the service |
| Foreground | `startForegroundService(...)` + `startForeground(...)` | stopped, or the user stops it | must keep running while the app is not visible |

The exam almost certainly wants the **started** form. A Service is a component, **not a thread**: `onCreate`, `onStartCommand`, and `onDestroy` run on the main thread, so long work needs an executor.

## 2. Pattern — a started service, complete

**Files:** `DemoService.java`, one `<service>` entry, one `<activity>` entry, `res/layout/activity_service.xml`, `ServiceActivity.java`.

### `DemoService.java`

```java
package com.example.lab;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DemoService extends Service {

    public static final String EXTRA_MESSAGE = "message";
    private static final String TAG = "DemoService";

    private ExecutorService worker;

    @Override
    public void onCreate() {
        super.onCreate();
        worker = Executors.newSingleThreadExecutor();
        Log.d(TAG, "onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String message = intent == null
                ? "(null intent)"
                : intent.getStringExtra(EXTRA_MESSAGE);
        Log.d(TAG, "onStartCommand startId=" + startId + " message=" + message);

        final int id = startId;
        worker.execute(() -> {
            // Stand-in for real work. Never sleep on the main thread of a Service.
            SystemClock.sleep(2000);
            Log.d(TAG, "work finished for startId=" + id);
            stopSelf(id);
        });

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        worker.shutdownNow();
        Log.d(TAG, "onDestroy");
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
```

### `AndroidManifest.xml` — inside `<application>`

```xml
<service
    android:name=".DemoService"
    android:exported="false" />
```

### `res/layout/activity_service.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <Button
        android:id="@+id/start_service"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Start service" />

    <Button
        android:id="@+id/stop_service"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Stop service" />

    <TextView
        android:id="@+id/service_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="16dp"
        android:text="Idle"
        android:textSize="18sp" />

</LinearLayout>
```

### `ServiceActivity.java`

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ServiceActivity extends AppCompatActivity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);

        status = findViewById(R.id.service_status);

        findViewById(R.id.start_service).setOnClickListener(v -> {
            Intent intent = new Intent(this, DemoService.class);
            intent.putExtra(DemoService.EXTRA_MESSAGE, "hello from the activity");
            startService(intent);
            status.setText("Service started");
        });

        findViewById(R.id.stop_service).setOnClickListener(v -> {
            stopService(new Intent(this, DemoService.class));
            status.setText("Service stopped");
        });
    }
}
```

### `AndroidManifest.xml` — the Activity entry

```xml
<activity
    android:name=".ServiceActivity"
    android:exported="false" />
```

Make it the launcher (move the `MAIN`/`LAUNCHER` filter from `MainActivity`) or open it from `MainActivity` with `startActivity(new Intent(this, ServiceActivity.class));`.

<details><summary>Why</summary>

`startService` creates the service if it does not exist, calls `onCreate`, then `onStartCommand` for every start request. `stopService` stops it from outside; `stopSelf(startId)` stops it from inside, but only if `startId` is the most recent start request. That guard matters when the user taps Start twice: the first task finishing must not kill the second start. The no-arg `stopSelf()` ignores that check and stops everything.

`START_NOT_STICKY` tells the system: do not recreate this service after a kill; there is no unfinished work worth resuming. It is the safe choice for finite work. `START_STICKY` recreates the service with a **null** intent, which is why `onStartCommand` checks `intent == null`. `START_REDELIVER_INTENT` replays the last intent.

The executor is created in `onCreate` and shut down in `onDestroy`; a `Service` object can receive several `onStartCommand` calls, so create the thread pool once, not per start.

</details>

**What to change**

- `DemoService` class name and `android:name=".DemoService"`; both must match.
- `EXTRA_MESSAGE` and the value; a null extra is fine.
- The 2000 ms sleep; replace it with the real work or delete it and call `stopSelf(id)` at the end.
- The status text; it is not wired to the service, it only reports the button tap.

**Check it works**

1. Run `adb logcat -s DemoService` in a terminal.
2. Tap **Start service**: logcat shows `onCreate`, then `onStartCommand startId=1`.
3. About two seconds later: `work finished for startId=1`, then `onDestroy`.
4. Tap **Start**, then immediately **Stop service**: `onDestroy` appears; no crash.
5. Tap **Start** twice quickly: two `startId` values; the first finish does not stop the second.

**Traps**

- Missing `<service>` gives `Unable to start service Intent ... not found` and usually a crash.
- Long work in `onStartCommand` blocks the UI and can ANR. Use the executor.
- `onBind` is abstract; a started-only service returns `null`.
- `startService` from the background throws `IllegalStateException: Not allowed to start service Intent` on Android 8+. Start it from a visible Activity.
- Do not call `stopSelf()` before the work finishes, or the process may be killed mid-task.
- `stopService` returns `false` if the service was not running; that is not an error.

## 3. Pattern — a runtime receiver in `onStart` / `onStop`

**Files:** `BatteryReceiver.java`, `res/layout/activity_receiver.xml`, `ReceiverActivity.java`, one `<activity>` entry.

### `BatteryReceiver.java`

```java
package com.example.lab;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;

public class BatteryReceiver extends BroadcastReceiver {

    public interface Listener {
        void onBattery(boolean charging, int percent);
    }

    private final Listener listener;

    public BatteryReceiver(Listener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;

        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int percent = (level < 0 || scale <= 0) ? -1 : level * 100 / scale;

        listener.onBattery(charging, percent);
    }
}
```

### `res/layout/activity_receiver.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/battery_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Battery: unknown"
        android:textSize="20sp" />

</LinearLayout>
```

### `ReceiverActivity.java`

```java
package com.example.lab;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ReceiverActivity extends AppCompatActivity
        implements BatteryReceiver.Listener {

    private BatteryReceiver batteryReceiver;
    private TextView batteryStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver);

        batteryStatus = findViewById(R.id.battery_status);
        batteryReceiver = new BatteryReceiver(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerReceiver(batteryReceiver,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    @Override
    protected void onStop() {
        unregisterReceiver(batteryReceiver);
        super.onStop();
    }

    @Override
    public void onBattery(boolean charging, int percent) {
        String state = charging ? "Charging" : "Not charging";
        batteryStatus.setText(percent >= 0 ? state + ", " + percent + "%" : state);
    }
}
```

<details><summary>Why</summary>

`onStart`/`onStop` is the visibility pair: register when the screen becomes visible, unregister when it is no longer visible. A receiver registered in `onCreate` and never unregistered keeps the Activity alive and logs `IntentReceiverLeaked`; registered in `onStart` but unregistered in `onDestroy` is the same leak with a longer life.

`ACTION_BATTERY_CHANGED` is a **sticky** broadcast: the system remembers the last one, so `registerReceiver` delivers it immediately and the TextView updates without waiting for a battery change.

The receiver is a thin adapter: it decodes the intent and calls the Activity through an interface. `onReceive` runs on the main thread and must return quickly (about 10 seconds before an ANR). Anything slow goes to an executor, and the receiver must not hold a `View`.

</details>

Declare the Activity in the manifest:

```xml
<activity
    android:name=".ReceiverActivity"
    android:exported="false" />
```

**What to change**

- The broadcast action. Battery is the easiest demo; a custom action needs the flags note in Section 5.
- The extras; `EXTRA_LEVEL`/`EXTRA_SCALE` are not present on every broadcast.
- The status text; localize it if the paper asks.

**Check it works**

1. Launch the screen: the TextView immediately shows “Not charging” or “Charging”, plus a percentage.
2. `adb shell dumpsys battery set ac 1` then `adb shell dumpsys battery set ac 0`; the text changes (or changes when the emulator battery state changes). Reset with `adb shell dumpsys battery reset`.
3. Rotate or press Home and return: no `IntentReceiverLeaked` in logcat.
4. Close the Activity: no crash.

**Traps**

- Registering twice without unregistering throws `IllegalArgumentException: Receiver not registered` on the second unregister, or delivers twice.
- Unregistering in `onStop` a receiver that was never registered (e.g. an early crash) throws; register and unregister in the same lifecycle pair.
- `onReceive` is main-thread; a database write or network call there can ANR.
- The broadcast's extras are not guaranteed; always use a default.
- The receiver instance must be a field, not a local variable, or `onStop` cannot unregister it.

## 4. Pattern — a manifest receiver with an intent filter

**Files:** `PingReceiver.java`, one `<receiver>` entry, and the updated layout/Activity from Section 3 with a **Send ping** button.

### `PingReceiver.java`

```java
package com.example.lab;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

public class PingReceiver extends BroadcastReceiver {

    public static final String ACTION_PING = "com.example.lab.action.PING";
    public static final String EXTRA_MESSAGE = "message";
    private static final String TAG = "PingReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String message = intent.getStringExtra(EXTRA_MESSAGE);
        Log.d(TAG, "received: " + message);
        Toast.makeText(context, "Ping: " + message, Toast.LENGTH_SHORT).show();
    }
}
```

### `AndroidManifest.xml` — inside `<application>`

```xml
<receiver
    android:name=".PingReceiver"
    android:exported="false">
    <intent-filter>
        <action android:name="com.example.lab.action.PING" />
    </intent-filter>
</receiver>
```

### `res/layout/activity_receiver.xml` — the same file with one button added

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/battery_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Battery: unknown"
        android:textSize="20sp" />

    <Button
        android:id="@+id/send_ping"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Send ping" />

</LinearLayout>
```

### `ReceiverActivity.java` — the same file with the send block added

```java
package com.example.lab;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ReceiverActivity extends AppCompatActivity
        implements BatteryReceiver.Listener {

    private BatteryReceiver batteryReceiver;
    private TextView batteryStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver);

        batteryStatus = findViewById(R.id.battery_status);
        batteryReceiver = new BatteryReceiver(this);

        findViewById(R.id.send_ping).setOnClickListener(v -> {
            Intent intent = new Intent(PingReceiver.ACTION_PING);
            intent.setPackage(getPackageName());
            intent.putExtra(PingReceiver.EXTRA_MESSAGE, "Ping from the activity");
            sendBroadcast(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerReceiver(batteryReceiver,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    @Override
    protected void onStop() {
        unregisterReceiver(batteryReceiver);
        super.onStop();
    }

    @Override
    public void onBattery(boolean charging, int percent) {
        String state = charging ? "Charging" : "Not charging";
        batteryStatus.setText(percent >= 0 ? state + ", " + percent + "%" : state);
    }
}
```

<details><summary>Why</summary>

A manifest receiver exists as a declared component, so the system can deliver to it even when no Activity is running, and it can start the app process if needed. The `<intent-filter>` decides which broadcasts it accepts; the `android:name` must match the class and the action string must match the sender exactly.

`android:exported="false"` means only your own app (same UID) can trigger it. That is correct for an internal action and avoids other apps poking your receiver.

The send uses `setPackage(getPackageName())` to target this app. Without a package or component, the broadcast is implicit, and Android 8+ restricts implicit broadcasts to manifest receivers when the app is in the background (Section 5). The tap happens in a visible Activity, so delivery is immediate here.

A manifest receiver is a fresh object created by the system for the broadcast. It has no reference to your Activity and must not touch its views; it logs, posts a notification, or writes to storage.

</details>

**What to change**

- The action string in `PingReceiver.ACTION_PING` **and** in the `<action>` element. Keep them identical; changing the package in one place only is the classic silent failure.
- The extra key and the message.
- `exported`: keep `false` unless another app must send it (then add a permission).

**Check it works**

1. Launch the receiver screen.
2. Tap **Send ping**: logcat shows `PingReceiver: received: Ping from the activity`, and a Toast appears.
3. Put the app in the background (Home), then trigger the send from a visible screen again; it still arrives while the app is foreground.
4. No `SecurityException`, no “Unable to start receiver”.

**Traps**

- Action typo: no error, no delivery. Copy the constant into the XML.
- `android:exported` is required on targetSdk 31+ when the receiver has an intent filter; missing it fails the install with a manifest merger error.
- `onReceive` runs on the main thread and the receiver may live for only that call; no long work, no Activity fields.
- A manifest receiver does not fire for an implicit broadcast while your app is in the background on Android 8+.
- If the receiver touches `findViewById`, it will not compile or will crash; there is no Activity.

## 5. Android 8+ and implicit manifest broadcasts

Since Android 8.0 (API 26), an app cannot rely on its **manifest** receiver for most **implicit** broadcasts while the app is in the background. The system drops them silently.

| Still works | Does not work in the background |
|---|---|
| Runtime-registered receivers (`registerReceiver` in `onStart`) | A custom implicit action to a manifest receiver |
| Explicit broadcasts (`intent.setClass(...)` or a component) | Most system actions not on the exemption list |
| A short exemption list, e.g. `BOOT_COMPLETED`, `LOCALE_CHANGED`, `MY_PACKAGE_REPLACED` | Everything else |

Rules of thumb:

- The Activity must react while visible → **runtime receiver** in `onStart`/`onStop`.
- Must work while the app is not running → manifest receiver, but use an **explicit** intent or an exempt action.
- Sending to your own app → `intent.setPackage(getPackageName())` and send from a visible screen, as above.
- On targetSdk 33+, registering a runtime receiver for a **non-protected** action needs flags: `ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);`. `ACTION_BATTERY_CHANGED` is protected, so the plain call above is fine.

## 6. Foreground service, in one paragraph

Only if the paper says the work must continue while the user leaves the app. Declare `<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />`, call `ContextCompat.startForegroundService(this, intent)` (API 26+; `startService` below that), and inside the service call `startForeground(NOTIFICATION_ID, notification)` within about **5 seconds**, or the system throws `RemoteServiceException: Context.startForegroundService() did not then call Service.startForeground()`. Build the notification with `NotificationCompat.Builder` and a channel on API 26+ (page 08). Android 12+ restricts starting a foreground service from the background, so start it from a visible Activity. Stop with `stopForeground(true)` + `stopSelf()`. This is a lot of setup for an exam; a normal started service plus an executor covers “does work in the background while the app is open”.

## 7. ContentProvider, one line

You almost never write one; a client reads someone else's provider like this:

```java
Cursor cursor = getContentResolver().query(uri, projection, selection, selectionArgs, sortOrder);
```

Close the cursor, check for `null`, and remember that reading contacts/calendar also needs the matching runtime permission. The exam's own data belongs in SQLite or preferences (page 05), not in a custom provider.

## 8. Exam checklist

- [ ] Service declared in the manifest with `android:exported="false"`.
- [ ] `onStartCommand` returns `START_NOT_STICKY`; `onBind` returns `null`.
- [ ] Service work on an executor; `stopSelf(startId)` when done.
- [ ] Runtime receiver registered in `onStart`, unregistered in `onStop`, receiver kept in a field.
- [ ] Manifest receiver: action string identical in Java and XML; `exported="false"`.
- [ ] No view access and no long work in `onReceive`.
- [ ] If the paper does not mention services or broadcasts, skip both and secure the core flow.

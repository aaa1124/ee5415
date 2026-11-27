# Lesson 08 — Service + BroadcastReceiver

**Goal:** start and stop a started Service, and receive a system broadcast while the
Activity is visible.
**Time:** 30–40 minutes.
**You need:** a working app; `DemoService` is already declared in the manifest.

Files:

- `app/src/main/java/com/example/lab/background/DemoService.java`
- `app/src/main/java/com/example/lab/background/BackgroundActivity.java`

## 1. What you are building

```text
Start button  ->  startService(DemoService)  ->  onStartCommand
Stop button   ->  stopService(DemoService)

onStart       ->  registerReceiver(battery)
onStop        ->  unregisterReceiver(battery)
```

A **started** Service runs until stopped; it has no UI. It is **not** a thread: its
callbacks run on the main thread unless you create a worker. A **bound** Service is a
different pattern (`onBind` returns a binder); this lesson only uses the started form.

## 2. Implement the service

Replace `DemoService.java`:

```java
package com.example.lab.background;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

public class DemoService extends Service {
    private static final String TAG = "DemoService";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "started");
        // A real service would do finite work here, then stopSelf(startId).
        stopSelf(startId);
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
```

`stopSelf(startId)` stops only this start request; for a long-running service, stop
when the work is done. `START_NOT_STICKY` means Android does not recreate the service
after a kill unless a new start request arrives.

## 3. Wire the buttons

In `BackgroundActivity.onCreate`:

```java
findViewById(R.id.background_start).setOnClickListener(v ->
        startService(new Intent(this, DemoService.class)));

findViewById(R.id.background_stop).setOnClickListener(v ->
        stopService(new Intent(this, DemoService.class)));
```

Imports:

```java
import android.content.Intent;
```

`startService` on a modern Android version may be restricted when the app is in the
background; start it from a visible Activity in this lesson.

## 4. Receive the battery broadcast

The starter already declares a `receiver` field with a TODO body. Replace its
`onReceive` with this (do not add a second field):

```java
private final BroadcastReceiver receiver = new BroadcastReceiver() {
    @Override
    public void onReceive(Context context, Intent intent) {
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;
        TextView view = findViewById(R.id.background_status);
        view.setText(charging ? "Charging" : "Not charging");
    }
};
```

Pair registration with the visible lifecycle:

```java
@Override
protected void onStart() {
    super.onStart();
    registerReceiver(receiver,
            new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
}

@Override
protected void onStop() {
    unregisterReceiver(receiver);
    super.onStop();
}
```

Imports:

```java
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.widget.TextView;
```

`ACTION_BATTERY_CHANGED` is a protected system broadcast, so the plain
`registerReceiver` call is acceptable. For an external/non-protected broadcast on
Android 13+, use `ContextCompat.registerReceiver(..., RECEIVER_NOT_EXPORTED)` or the
platform flags.

## 5. Run checkpoint

- Tap **Start service**; `adb logcat -s DemoService` shows `started`.
- Tap **Stop service**; no crash.
- The status text shows “Charging” or “Not charging” from the battery broadcast.
- Rotate/leave the screen and return; no `IntentReceiverLeaked` warning in logcat.

## 6. What just happened

- A Service is a component, not a thread; long work still needs an executor.
- `startService` creates/keeps the service; `stopService` stops it.
- `onStartCommand` returns a restart policy; `START_NOT_STICKY` is the safe default
  for finite work.
- `registerReceiver`/`unregisterReceiver` are paired in `onStart`/`onStop` so the
  receiver does not leak when the Activity is not visible.
- A `BroadcastReceiver` is short-lived; do not do long work in `onReceive`.

## 7. Common errors

| Symptom | Cause |
|---|---|
| `Unable to start service` | Service missing from the manifest, or wrong class name |
| Service runs on the UI thread | Service callbacks are main-thread; use an executor for long work |
| `IntentReceiverLeaked` | Registered but never unregistered |
| No battery update | Wrong action, or receiver registered after the broadcast |
| `SecurityException` on register | Android 13+ flags for a non-protected broadcast |
| App crashes after closing | Receiver or handler touching a dead Activity |

## 8. Your turn

- Log start/stop in `onCreate`/`onDestroy` of the service.
- Add a `stopSelf(startId)` only after a simulated 2-second task on an executor.
- Read the guide’s §5.7 for the started/bound/foreground distinction.

# Lesson 07 — Menu, dialog, notification

**Goal:** put an item in the toolbar menu, show a modal dialog, and post a notification
with the API 33 permission.
**Time:** 30–40 minutes.
**You need:** a working app; `UiActivity` already has a toolbar and two buttons.

File: `app/src/main/java/com/example/lab/ui/UiActivity.java`

## 1. What you are building

- **Options menu:** an action in the toolbar, inflated from `res/menu/ui_menu.xml`.
- **Dialog:** a modal `AlertDialog` that blocks the screen until dismissed.
- **Notification:** a status-bar message from a channel, with a runtime permission on
  Android 13+.

## 2. Options menu

The menu resource is already there:

```xml
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">
    <item
        android:id="@+id/action_about"
        android:title="@string/menu_about"
        app:showAsAction="never" />
</menu>
```

Add these overrides to `UiActivity`:

```java
@Override
public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.ui_menu, menu);
    return true;
}

@Override
public boolean onOptionsItemSelected(MenuItem item) {
    if (item.getItemId() == R.id.action_about) {
        Toast.makeText(this, "D8 about", Toast.LENGTH_SHORT).show();
        return true;
    }
    return super.onOptionsItemSelected(item);
}
```

Imports:

```java
import android.view.Menu;
import android.view.MenuItem;
```

The 3-dot menu should appear in the toolbar. If the toolbar is not set as the support
action bar, the menu has nowhere to appear; the starter already calls
`setSupportActionBar(toolbar)`.

## 3. Dialog

Replace the dialog listener:

```java
findViewById(R.id.ui_dialog).setOnClickListener(v ->
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setMessage(R.string.dialog_message)
                .setPositiveButton(android.R.string.ok, null)
                .show());
```

Import:

```java
import androidx.appcompat.app.AlertDialog;
```

## 4. Notification

Replace the notification listener:

```java
findViewById(R.id.ui_notify).setOnClickListener(v -> showNotification());
```

Add:

```java
private static final String CHANNEL = "lab";
private static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";

private void showNotification() {
    if (Build.VERSION.SDK_INT >= 33
            && ActivityCompat.checkSelfPermission(this, POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(this,
                new String[]{POST_NOTIFICATIONS}, 1);
        return;
    }

    NotificationManager nm =
            (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
    if (Build.VERSION.SDK_INT >= 26) {
        nm.createNotificationChannel(new NotificationChannel(
                CHANNEL, "Lab", NotificationManager.IMPORTANCE_DEFAULT));
    }

    Notification notification = new NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .build();
    nm.notify(1, notification);
}
```

Imports:

```java
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
```

The permission is declared in `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

`POST_NOTIFICATIONS` is used as a string because the lab compiles against SDK 32; the
constant in `Manifest.permission` appears in SDK 33. The string is the same value.

## 5. Run checkpoint

- The toolbar shows a 3-dot menu; opening it shows **About**; tapping it shows a Toast.
- **Show dialog** opens a modal dialog; OK dismisses it.
- **Show notification** asks for notification permission on Android 13+; grant it,
  then tap again. A notification appears in the shade.
- No crash if the permission is denied; the app simply does not post.

## 6. What just happened

- `onCreateOptionsMenu` inflates the menu; returning `true` makes it visible.
- `onOptionsItemSelected` is called for the item; return `true` when you handle it.
- A dialog is a separate window; the Activity stays visible underneath.
- A notification needs a channel on API 26+ and a runtime permission on API 33+.
- `NotificationCompat` builds a notification consistently across versions.

## 7. Common errors

| Symptom | Cause |
|---|---|
| Menu not visible | Toolbar not set as support action bar, or `onCreateOptionsMenu` returns false |
| Dialog crashes | Using the wrong `this` (e.g. inside a listener without the Activity context) |
| Notification silent | Permission not granted, or channel not created |
| `NoSuchMethodError` for `POST_NOTIFICATIONS` | Using `Manifest.permission.POST_NOTIFICATIONS` on compileSdk 32; use the string |
| Notification has no icon | Missing `setSmallIcon` |
| Notification does not appear | `notify` not called, or wrong channel id |

## 8. Your turn

- Make the About action open a dialog instead of a Toast.
- Add a second menu item that changes the notification text.
- Add a `PendingIntent` so tapping the notification opens `UiActivity` (optional).

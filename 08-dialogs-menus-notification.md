# 08 — Dialogs, Menus, Notification, Toolbar, Drawer

**Use this page when the paper says:** "confirm before deleting", "let the user choose", "pick a date/time", "menu", "overflow", "long-press", "notify the user", "toolbar", "navigation drawer".

**Package:** every listing uses `com.example.lab`. Replace it with the package Android Studio generated for your project, and keep the folder under `app/src/main/java/` in step with it.

**Project:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById`. The drawer is the only part that needs two Gradle lines; they are in section 8.

## The 30-second version

| The paper wants | Widget | Section |
|---|---|---|
| "Are you sure?" | `AlertDialog` positive/negative | 2 |
| Pick exactly one | `setSingleChoiceItems` | 2 |
| Pick any number | `setMultiChoiceItems` | 2 |
| A form inside a dialog | `setView(inflated layout)` | 2 |
| Pick a date / a time | `DatePickerDialog` / `TimePickerDialog` | 3 |
| A 3-dot overflow menu | options menu + `Toolbar` | 4 |
| Long-press actions | context menu | 5 |
| A menu under a button | `PopupMenu` | 6 |
| A status-bar message | channel + `NotificationCompat` + `notify` | 7 |
| A side drawer | `DrawerLayout` + `NavigationView` | 8 |

**Files on this page**

| File | Role |
|---|---|
| `AndroidManifest.xml` | theme, permission, four Activities |
| `res/layout/activity_dialogs.xml` | six dialog buttons |
| `res/layout/dialog_input.xml` | the custom dialog's view |
| `DialogsActivity.java` | confirm, single, multi, custom, date, time |
| `res/layout/activity_menus.xml` | Toolbar, popup anchor, long-press target |
| `res/menu/options_menu.xml` | overflow items |
| `MenusActivity.java` | options, context and popup menus |
| `res/menu/context_menu.xml` | long-press items |
| `res/menu/popup_menu.xml` | popup items |
| `res/layout/activity_notify.xml` | two notification buttons |
| `NotifyActivity.java` | channel, permission, post, cancel |
| `res/layout/activity_drawer.xml` | drawer + navigation view |
| `res/menu/drawer_menu.xml` | drawer items |
| `DrawerActivity.java` | open/close, item clicks, back |

## 1. Manifest and theme

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:label="Dialogs and menus"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.NoActionBar">

        <activity
            android:name=".DialogsActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".MenusActivity"
            android:exported="false" />
        <activity
            android:name=".NotifyActivity"
            android:exported="false" />
        <activity
            android:name=".DrawerActivity"
            android:exported="false" />
    </application>
</manifest>
```

<details><summary>Why</summary>

The theme is `NoActionBar` because two screens on this page install their own `Toolbar` with `setSupportActionBar`. If the theme also draws an action bar you get two bars, one above the other, and the menu appears in the wrong one. Keeping one theme for all four screens is simpler than per-Activity themes.

`POST_NOTIFICATIONS` is declared here even though it is only needed on API 33+; an unused permission on an older device is harmless, and the runtime request is guarded by `Build.VERSION.SDK_INT >= 33` in the Activity.

</details>

**What to change**

- If the paper's first screen is not `DialogsActivity`, move the `<intent-filter>` there.
- To preview another screen, change the launcher filter, or start it with `startActivity(new Intent(this, MenusActivity.class));` from an existing button.
- If your generated project already uses a `NoActionBar` theme from `themes.xml`, keep that name instead.

**Check it works**

- The app opens on the dialog screen with no title bar (the screen draws its own heading).
- Every Activity in the manifest resolves; no `ActivityNotFoundException` when you start one.

**Traps**

- With a `DarkActionBar` theme, the `Toolbar` example shows two bars and the menu looks broken.
- `POST_NOTIFICATIONS` must be outside `<application>`.
- A missing Activity entry only fails when you navigate to it.
- A `NoActionBar` theme means no automatic title; add a `TextView` heading or a Toolbar.

## 2. Pattern: AlertDialog

Four variants share one screen. Confirm is a question with two or three buttons; single-choice and multi-choice add a list; the custom variant puts a layout inside the dialog.

**`app/src/main/res/layout/activity_dialogs.xml`**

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

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Dialogs and pickers"
            android:textSize="20sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/dialogs_status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="No choice yet"
            android:textSize="18sp" />

        <Button
            android:id="@+id/btn_confirm"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Confirm" />

        <Button
            android:id="@+id/btn_single"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Single choice" />

        <Button
            android:id="@+id/btn_multi"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Multi choice" />

        <Button
            android:id="@+id/btn_custom"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Custom view" />

        <Button
            android:id="@+id/btn_date"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Pick a date" />

        <Button
            android:id="@+id/btn_time"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Pick a time" />
    </LinearLayout>
</ScrollView>
```

**`app/src/main/res/layout/dialog_input.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp">

    <EditText
        android:id="@+id/dialog_name"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Name"
        android:inputType="textPersonName"
        android:maxLines="1" />
</LinearLayout>
```

**`app/src/main/java/com/example/lab/DialogsActivity.java`**

```java
package com.example.lab;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class DialogsActivity extends AppCompatActivity {
    private static final String[] LEVELS = {"Low", "Normal", "High"};
    private static final String[] TOPICS = {"Threads", "Network", "Storage"};

    private final boolean[] pickedTopics = {true, false, false};
    private TextView status;
    private int level = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dialogs);

        status = findViewById(R.id.dialogs_status);

        findViewById(R.id.btn_confirm).setOnClickListener(v -> showConfirm());
        findViewById(R.id.btn_single).setOnClickListener(v -> showSingleChoice());
        findViewById(R.id.btn_multi).setOnClickListener(v -> showMultiChoice());
        findViewById(R.id.btn_custom).setOnClickListener(v -> showCustom());
        findViewById(R.id.btn_date).setOnClickListener(v -> showDate());
        findViewById(R.id.btn_time).setOnClickListener(v -> showTime());
    }

    private void showConfirm() {
        new AlertDialog.Builder(this)
                .setTitle("Delete item")
                .setMessage("This cannot be undone. Continue?")
                .setPositiveButton("Delete", (dialog, which) -> status.setText("Deleted"))
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Later", (dialog, which) -> status.setText("Kept"))
                .show();
    }

    private void showSingleChoice() {
        new AlertDialog.Builder(this)
                .setTitle("Priority")
                .setSingleChoiceItems(LEVELS, level, (dialog, which) -> {
                    level = which;
                    status.setText("Priority: " + LEVELS[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showMultiChoice() {
        // Work on a copy so Cancel leaves the saved selection untouched.
        final boolean[] working = pickedTopics.clone();
        new AlertDialog.Builder(this)
                .setTitle("Topics")
                .setMultiChoiceItems(TOPICS, working,
                        (dialog, which, isChecked) -> working[which] = isChecked)
                .setPositiveButton("OK", (dialog, which) -> {
                    System.arraycopy(working, 0, pickedTopics, 0, working.length);
                    status.setText("Picked: " + joinPicked());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String joinPicked() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < TOPICS.length; i++) {
            if (!pickedTopics[i]) {
                continue;
            }
            if (out.length() > 0) {
                out.append(", ");
            }
            out.append(TOPICS[i]);
        }
        return out.length() == 0 ? "none" : out.toString();
    }

    private void showCustom() {
        View content = getLayoutInflater().inflate(R.layout.dialog_input, null, false);
        EditText name = content.findViewById(R.id.dialog_name);
        new AlertDialog.Builder(this)
                .setTitle("Your name")
                .setView(content)
                .setPositiveButton("Save", (dialog, which) -> {
                    String text = name.getText().toString().trim();
                    if (text.isEmpty()) {
                        Toast.makeText(this, "Empty name", Toast.LENGTH_SHORT).show();
                    } else {
                        status.setText("Hello " + text);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDate() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> status.setText(
                        String.format(Locale.US, "Date: %04d-%02d-%02d",
                                year, month + 1, dayOfMonth)),
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTime() {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this,
                (view, hourOfDay, minute) -> status.setText(
                        String.format(Locale.US, "Time: %02d:%02d", hourOfDay, minute)),
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true).show();
    }
}
```

<details><summary>Why</summary>

`AlertDialog.Builder` collects settings; nothing is shown until `show()`. The dialog is a separate window, so the Activity stays resumed underneath and does not get `onPause` — a dialog is not a screen change.

`setSingleChoiceItems` does **not** dismiss on tap: it only reports the index, so the listener calls `dialog.dismiss()` to close it. `setMultiChoiceItems` writes into the `boolean[]` you pass; that is why the code edits a clone and copies it back only on OK. Pressing Cancel otherwise leaves the array changed even though the user cancelled.

`setView` measures the layout with the dialog's width, so `match_parent` inside `dialog_input.xml` means "the dialog's content width", not the screen's.

</details>

**What to change**

- Replace `LEVELS`, `TOPICS` and the button texts with the paper's options.
- For a two-button yes/no, drop the neutral button and use `setPositiveButton` / `setNegativeButton`.
- To keep the dialog open after an invalid custom input, call `dialog.getButton(DialogInterface.BUTTON_POSITIVE)` after `show()` and override its click listener; for exam speed, dismiss and show a Toast instead.
- Persist the chosen value (`SharedPreferences` or the DB) inside the positive listener.

**Check it works**

- **Confirm** shows three buttons; Delete sets "Deleted", Cancel does nothing, Later sets "Kept".
- **Single choice** opens with Normal preselected; tapping High sets "Priority: High" and closes the dialog.
- **Multi choice** opens with Threads checked; tick Storage, press OK → "Picked: Threads, Storage". Reopen, tick Network, press Cancel, reopen: the old selection is unchanged.
- **Custom view** opens with a Name field; Save with text sets "Hello Ada"; Save empty shows the Toast.
- Every dialog closes without leaving the Activity.

**Traps**

- Import `androidx.appcompat.app.AlertDialog`, not `android.app.AlertDialog`; the framework one ignores the AppCompat theme.
- `setSingleChoiceItems` needs an explicit `dialog.dismiss()`; without it the list stays open.
- The multi-choice `boolean[]` is mutated immediately; clone it if Cancel must discard changes.
- Inside an anonymous listener `this` is the listener, not the Activity; with a lambda it is still the Activity. When in doubt, use `DialogsActivity.this`.

## 3. Pattern: DatePickerDialog and TimePickerDialog

`showDate()` and `showTime()` in the complete file are the whole pattern: read the current fields from a `Calendar`, pass them to the dialog constructor, and call `show()`.

| Dialog | Constructor arguments |
|---|---|
| `DatePickerDialog` | `this, listener, year, month, dayOfMonth` — month is 0-based |
| `TimePickerDialog` | `this, listener, hourOfDay, minute, is24HourView` |

The listener receives the same fields back: `(view, year, month, dayOfMonth)` and `(view, hourOfDay, minute)`.

<details><summary>Why</summary>

`Calendar.MONTH` is **0-based**: January is 0 and December is 11. The picker takes and returns the same 0-based month, so the only bug is when you print or store it — add 1 there, as `showDate` does with `month + 1`.

The last `TimePickerDialog` argument is `is24HourView`, not "is AM". Passing `true` shows 00:00–23:59; `false` shows a 12-hour clock with an AM/PM toggle. `Calendar.HOUR_OF_DAY` is always 0–23 regardless of the display mode.

Both dialogs are framework classes (`android.app`), not AndroidX; they still pick up the AppCompat theme on API 21+.

</details>

**What to change**

- Format the result the way the paper wants: `%04d-%02d-%02d` for SQLite-style dates, `%02d:%02d` for times.
- To pre-select a stored date, parse it into a `Calendar` and pass its fields instead of `now`.
- For a date range, call `dialog.getDatePicker().setMaxDate(System.currentTimeMillis())` on the shown `DatePickerDialog`.

**Check it works**

- **Pick a date** opens on today; choosing 5 Dec 2026 sets "Date: 2026-12-05".
- **Pick a time** opens in 24-hour mode on the current time; choosing 14:05 sets "Time: 14:05".
- Rotating with a picker open dismisses the dialog when the Activity is recreated; no crash.

**Traps**

- Printing `month` without `+ 1` prints one month too low: January prints as 0, December as 11.
- `Calendar.HOUR` is 12-hour and returns 0–11; use `HOUR_OF_DAY` for storage.
- Storing the display string instead of the fields breaks sorting; store `year * 10000 + (month + 1) * 100 + day` or an ISO string.
- The listener runs after the dialog closes; do not call `dismiss()` on it again.

## 4. Pattern: Toolbar + options menu

The options menu lives in the action bar. With a `NoActionBar` theme there is no action bar until you install a `Toolbar`.

**`app/src/main/res/layout/activity_menus.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/menus_toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar"
        app:popupTheme="@style/ThemeOverlay.AppCompat.Light" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/menus_status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="No menu action yet"
            android:textSize="18sp" />

        <Button
            android:id="@+id/btn_popup"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Show popup menu" />

        <TextView
            android:id="@+id/context_target"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:background="?android:attr/selectableItemBackground"
            android:padding="16dp"
            android:text="Long-press this row for the context menu"
            android:textSize="18sp" />
    </LinearLayout>
</LinearLayout>
```

**`app/src/main/res/menu/options_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <item
        android:id="@+id/action_refresh"
        android:title="Refresh"
        app:showAsAction="ifRoom" />

    <item
        android:id="@+id/action_about"
        android:title="About"
        app:showAsAction="never" />
</menu>
```

**`app/src/main/java/com/example/lab/MenusActivity.java`**

```java
package com.example.lab;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MenusActivity extends AppCompatActivity {
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Menus");
        setContentView(R.layout.activity_menus);

        Toolbar toolbar = findViewById(R.id.menus_toolbar);
        setSupportActionBar(toolbar);

        status = findViewById(R.id.menus_status);

        registerForContextMenu(findViewById(R.id.context_target));

        findViewById(R.id.btn_popup).setOnClickListener(this::showPopup);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            status.setText("Options: refresh");
            return true;
        }
        if (id == R.id.action_about) {
            status.setText("Options: about");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.context_target) {
            menu.setHeaderTitle("Row actions");
            getMenuInflater().inflate(R.menu.context_menu, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            status.setText("Context: edit");
            return true;
        }
        if (id == R.id.action_delete) {
            status.setText("Context: delete");
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showPopup(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            status.setText("Popup: " + item.getTitle());
            return true;
        });
        popup.show();
    }
}
```

<details><summary>Why</summary>

`setSupportActionBar(toolbar)` tells the Activity to use that `Toolbar` as its action bar; from then on `onCreateOptionsMenu` and `onOptionsItemSelected` are delivered as usual, and the overflow button is drawn by the toolbar. Without the call the menu is inflated but has nowhere to render, so the app looks like it ignored the code.

`onCreateOptionsMenu` must return `true`; returning `false` means "no menu". `onOptionsItemSelected` must return `true` for an item you handled, otherwise the event falls through to the Activity's default handling.

`app:showAsAction` comes from the app namespace because it is an AppCompat attribute. `ifRoom` puts the item on the bar when it fits; `never` always puts it in the overflow.

</details>

**What to change**

- Replace the two items with the paper's actions, keeping `android:id` unique.
- Add icons with `android:icon="@android:drawable/ic_menu_refresh"` if the paper wants an action icon instead of text.
- If there is no `Toolbar` in your layout, add one at the top of the root and keep the root id `@+id/main`.

**Check it works**

- The toolbar shows "Menus" and a 3-dot overflow containing **About**; **Refresh** may appear as text on the bar.
- Tapping Refresh sets "Options: refresh"; tapping About sets "Options: about".
- The menu does not appear twice and there is no second action bar.

**Traps**

- `setSupportActionBar` after `setContentView`; the `findViewById` returns null before it.
- A `DarkActionBar` theme plus a `Toolbar` gives two bars; use `NoActionBar`.
- Using `switch` on `R.id` values fails with AGP 8 because they are no longer compile-time constants; use `if`.
- Returning `super.onOptionsItemSelected(item)` for an item you already handled makes the click appear to do nothing.

## 5. Pattern: context menu

Register the view, inflate on long-press, handle the item.

**`app/src/main/res/menu/context_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">

    <item
        android:id="@+id/action_edit"
        android:title="Edit" />

    <item
        android:id="@+id/action_delete"
        android:title="Delete" />
</menu>
```

The registration and both overrides are already in `MenusActivity`:

```text
onCreate:                 registerForContextMenu(findViewById(R.id.context_target));
long-press:               onCreateContextMenu(...) -> inflate(R.menu.context_menu, menu)
item tap:                 onContextItemSelected(item) -> compare item.getItemId()
```

<details><summary>Why</summary>

`registerForContextMenu(view)` installs a long-click listener on that view. On long-press the framework calls `onCreateContextMenu`; inflating there (rather than in `onCreate`) keeps the menu scoped to the view that was pressed. The same Activity can register several views and branch on `v.getId()` to inflate different menus.

`onContextItemSelected` receives items from **any** registered view. In a `ListView` the position comes from `menuInfo`, not from the item id, so read `AdapterView.AdapterContextMenuInfo.position` when the action is per-row.

</details>

**What to change**

- Register every row or the whole list you want long-pressable.
- For a `ListView`, cast `menuInfo` to `AdapterView.AdapterContextMenuInfo` to get the row position.
- Replace the two actions with the paper's (copy, delete, rename); confirm destructive ones with the AlertDialog from section 2.

**Check it works**

- Long-press the text row: a menu titled **Row actions** appears with Edit and Delete.
- Tapping Edit sets "Context: edit"; Delete sets "Context: delete".
- Long-press the button: no context menu (it was never registered).

**Traps**

- Forgetting `registerForContextMenu` means no long-press menu at all.
- `registerForContextMenu` sets the long-click listener for you; a `TextView` does not need `longClickable` in XML.
- `onContextItemSelected` fires for items from other menus too; check the id before acting.
- Returning `false` lets the event fall through to the superclass, which usually means nothing happens.

## 6. Pattern: popup menu

A `PopupMenu` is anchored to a view and is not part of the action bar.

**`app/src/main/res/menu/popup_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">

    <item
        android:id="@+id/action_copy"
        android:title="Copy" />

    <item
        android:id="@+id/action_share"
        android:title="Share" />
</menu>
```

The handler is `showPopup(View anchor)` in `MenusActivity`:

```text
PopupMenu popup = new PopupMenu(this, anchor);
popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());
popup.setOnMenuItemClickListener(item -> { handle; return true; });
popup.show();
```

<details><summary>Why</summary>

`PopupMenu` shows a `Menu` in a floating window next to the anchor view. The anchor must be attached to the window, which is why it is the clicked button: it exists and has coordinates by the time the listener runs.

The menu is inflated into `popup.getMenu()`, not into the Activity's options menu. The item-click listener returns a boolean like `onOptionsItemSelected`; returning `true` marks the event consumed.

</details>

**What to change**

- Pass whichever view the paper wants the menu attached to (a row's overflow button, an image).
- Read the item's id inside the listener to branch between actions.
- To show icons in the popup, use `popup.getMenuInflater()` plus `MenuItem.setIcon`; the default popup may hide icons.

**Check it works**

- Tapping **Show popup menu** opens a small menu under the button with Copy and Share.
- Choosing Copy sets "Popup: Copy"; the menu closes.
- Tapping outside closes it without changing the status.

**Traps**

- Passing a view that is not attached (or is null) throws or shows nothing.
- Inflating with `getMenuInflater().inflate(id, null)` loses the menu; pass `popup.getMenu()`.
- Forgetting `popup.show()` builds the menu and displays nothing.
- The listener must return `true`, otherwise the click is treated as unhandled.

## 7. Pattern: notification

**`app/src/main/res/layout/activity_notify.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Notification"
        android:textSize="20sp"
        android:textStyle="bold" />

    <TextView
        android:id="@+id/notify_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:text="Ready"
        android:textSize="18sp" />

    <Button
        android:id="@+id/btn_notify"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Post notification" />

    <Button
        android:id="@+id/btn_cancel"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Cancel notification" />
</LinearLayout>
```

**`app/src/main/java/com/example/lab/NotifyActivity.java`**

```java
package com.example.lab;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

public class NotifyActivity extends AppCompatActivity {
    private static final String CHANNEL_ID = "lab";
    private static final int NOTIFICATION_ID = 1;
    private static final int REQUEST_POST_NOTIFICATIONS = 100;
    private static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";

    private TextView status;
    private NotificationManager manager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notify);

        status = findViewById(R.id.notify_status);
        manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        createChannel();

        findViewById(R.id.btn_notify).setOnClickListener(v -> postOrRequest());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> {
            manager.cancel(NOTIFICATION_ID);
            status.setText("Notification cancelled");
        });
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Lab alerts", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Messages from the lab app");
            manager.createNotificationChannel(channel);
        }
    }

    private void postOrRequest() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{POST_NOTIFICATIONS}, REQUEST_POST_NOTIFICATIONS);
            return;
        }
        post();
    }

    private void post() {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("EE5415")
                .setContentText("The background task finished")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build();
        manager.notify(NOTIFICATION_ID, notification);
        status.setText("Notification posted");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_POST_NOTIFICATIONS) {
            return;
        }
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            post();
        } else {
            status.setText("Notifications denied - enable them in Settings");
        }
    }
}
```

<details><summary>Why</summary>

A notification belongs to a **channel** on API 26+. The channel carries the importance, sound and vibration settings; the builder only fills one message. Creating the channel is idempotent, so calling it in `onCreate` on every launch is fine — and changing the importance later has no effect until the user changes it in Settings, or the app is reinstalled.

On API 33+ posting also needs the runtime `POST_NOTIFICATIONS` permission. The code does not use `Manifest.permission.POST_NOTIFICATIONS` because that constant is compiled from SDK 33, and this project compiles against 32; the string literal has the same value and resolves on every SDK. `requestPermissions` is asynchronous: `post()` runs from `onRequestPermissionsResult`, not immediately after the request.

Below API 26 no channel is created, and the builder's channel id is ignored, which is why the same code works on API 21.

</details>

**What to change**

- Change the title, text, channel name and icon.
- Use a different `NOTIFICATION_ID` per notification if they should stack; the same id replaces the previous one.
- If the paper wants a tap action, add a `PendingIntent` with `setContentIntent(...)`; without one, tapping the notification does nothing.
- To cancel all, `manager.cancelAll()`.

**Check it works**

- On API 33+: first tap shows the permission dialog; granting it posts immediately; the shade shows "EE5415 / The background task finished".
- Denying it sets "Notifications denied" and the app does not crash.
- **Cancel** removes the notification from the shade.
- On API 21–25: the notification posts on the first tap with no permission dialog and no channel.

**Traps**

- Without `setSmallIcon` the notification is rejected or shown blank.
- A missing channel on API 26+ means `notify` silently does nothing.
- Posting right after `requestPermissions` does nothing, because the grant has not arrived yet.
- Using `Manifest.permission.POST_NOTIFICATIONS` on `compileSdk 32` does not compile; use the string.

## 8. Pattern: DrawerLayout + NavigationView

Add these two lines to `dependencies { }` in `app/build.gradle`, then Sync:

```text
implementation 'androidx.drawerlayout:drawerlayout:1.1.1'
implementation 'com.google.android.material:material:1.6.1'
```

`material:1.6.1` is the last line that works with `compileSdk 32`; 1.7+ requires 33.

**`app/src/main/res/layout/activity_drawer.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.drawerlayout.widget.DrawerLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/drawer_layout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fitsSystemWindows="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/drawer_toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="?attr/colorPrimary"
            android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar"
            app:popupTheme="@style/ThemeOverlay.AppCompat.Light" />

        <TextView
            android:id="@+id/drawer_content"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:padding="16dp"
            android:text="Open the drawer and pick a screen."
            android:textSize="18sp" />
    </LinearLayout>

    <com.google.android.material.navigation.NavigationView
        android:id="@+id/nav_view"
        android:layout_width="wrap_content"
        android:layout_height="match_parent"
        android:layout_gravity="start"
        android:fitsSystemWindows="true"
        app:menu="@menu/drawer_menu" />
</androidx.drawerlayout.widget.DrawerLayout>
```

**`app/src/main/res/menu/drawer_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">

    <group android:checkableBehavior="single">
        <item
            android:id="@+id/nav_dialogs"
            android:title="Dialogs" />
        <item
            android:id="@+id/nav_menus"
            android:title="Menus" />
        <item
            android:id="@+id/nav_notify"
            android:title="Notifications" />
    </group>
</menu>
```

**`app/src/main/java/com/example/lab/DrawerActivity.java`**

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class DrawerActivity extends AppCompatActivity {
    private DrawerLayout drawer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Drawer");
        setContentView(R.layout.activity_drawer);

        Toolbar toolbar = findViewById(R.id.drawer_toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
        }

        drawer = findViewById(R.id.drawer_layout);
        NavigationView navigation = findViewById(R.id.nav_view);
        navigation.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dialogs) {
                startActivity(new Intent(this, DialogsActivity.class));
            } else if (id == R.id.nav_menus) {
                startActivity(new Intent(this, MenusActivity.class));
            } else if (id == R.id.nav_notify) {
                startActivity(new Intent(this, NotifyActivity.class));
            }
            drawer.closeDrawers();
            return true;
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            drawer.openDrawer(GravityCompat.START);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawers();
        } else {
            super.onBackPressed();
        }
    }
}
```

<details><summary>Why</summary>

`DrawerLayout` is a two-child container: the first child is the content, the second is the drawer. `android:layout_gravity="start"` is what makes the second child a drawer and what edge it slides from; without it the `NavigationView` is laid out as normal content and the drawer never opens.

`setDisplayHomeAsUpEnabled(true)` turns the toolbar's title into an up arrow. That arrow sends `android.R.id.home` to `onOptionsItemSelected`, which is where the drawer is opened — this is the standard hamburger wiring and needs no custom drawable.

`onBackPressed` checks the drawer first: Back should close an open drawer rather than leave the screen. `GravityCompat.START` resolves to the left edge in LTR and the right edge in RTL, so the drawer follows the locale.

`NavigationView` comes from the Material library even though the theme stays AppCompat; the dependency is what matters, not the theme family.

</details>

**What to change**

- To make this the app shell, move the launcher `<intent-filter>` to `DrawerActivity`.
- Replace the three items with the paper's screens; keep one `startActivity` per item.
- Add an `app:headerLayout="@layout/nav_header"` to the `NavigationView` if the paper wants a profile header.
- For a permanent drawer on tablets, call `drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_OPEN)`; skip it for the exam.

**Check it works**

- Start `DrawerActivity` (change the launcher, or launch it with an Intent): the toolbar shows "Drawer" with an up arrow.
- Tapping the arrow slides the drawer in from the left with Dialogs, Menus, Notifications.
- Tapping a row opens that Activity and closes the drawer.
- Pressing Back with the drawer open closes it; Back again leaves the screen.
- Rotating with the drawer open resets it closed; no crash.

**Traps**

- Without `layout_gravity="start"` the `NavigationView` is not a drawer.
- `NavigationView` needs the Material dependency; without it the Java import and the XML tag do not resolve.
- A theme with an action bar plus a `Toolbar` gives two bars; keep `NoActionBar`.
- Calling `openDrawer` before `setContentView` (or before the layout is attached) does nothing.

## 9. Final checklist

- `POST_NOTIFICATIONS` is declared in the manifest.
- The theme is `NoActionBar` wherever a `Toolbar` is used.
- `setSupportActionBar(toolbar)` runs after `setContentView`.
- `onCreateOptionsMenu` returns `true`; handled items return `true` from `onOptionsItemSelected`.
- Context menus are registered with `registerForContextMenu`.
- The notification channel is created before `notify`, guarded by `Build.VERSION.SDK_INT >= 26`.
- The runtime permission is requested with the string `"android.permission.POST_NOTIFICATIONS"`, and posting happens in `onRequestPermissionsResult`.
- The drawer has exactly two children, and the second has `android:layout_gravity="start"`.
- Back closes the drawer before it leaves the Activity.

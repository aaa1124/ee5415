# 16 — Imports, API levels, shortcuts, build errors

**Use this page when** a symbol is red, a method is "deprecated", or the build fails and you need the one-line fix. Every import below is the exact line to paste; do not trust an IDE auto-import for the ambiguous names in section 3.

**Fastest workflow:** click the red symbol → `Alt+Enter` / `Opt+Enter` → **Import class**. Use this page when the IDE offers two classes with the same name and you are not sure which one the repo uses.

## 1. Imports used in this repo — exact lines

| Class | Import line | Note |
|---|---|---|
| `Activity` | `import android.app.Activity;` | Base class. Screens here extend `AppCompatActivity`, not this. |
| `AppCompatActivity` | `import androidx.appcompat.app.AppCompatActivity;` | Every screen. Gives `setContentView`, `getSupportFragmentManager`, AppCompat theming. |
| `Bundle` | `import android.os.Bundle;` | `onCreate(Bundle savedInstanceState)`, `getIntent().getExtras()`. |
| `Intent` | `import android.content.Intent;` | Explicit navigation and extras. |
| `View` | `import android.view.View;` | The `v` in a click listener; superclass of every widget. |
| `ViewGroup` | `import android.view.ViewGroup;` | The `parent` in `onCreateViewHolder(ViewGroup parent, int viewType)`. |
| `LayoutInflater` | `import android.view.LayoutInflater;` | `inflate(R.layout.item_row, parent, false)`. |
| `TextView` | `import android.widget.TextView;` | Labels and output fields. `setText(String)`, not `setText(int)`. |
| `EditText` | `import android.widget.EditText;` | `getText().toString().trim()`; always validate the string. |
| `Button` | `import android.widget.Button;` | A `TextView` with a click listener. |
| `ImageView` | `import android.widget.ImageView;` | `setImageResource(R.drawable.x)`; scale types go in XML. |
| `CheckBox` | `import android.widget.CheckBox;` | `isChecked()`, `setOnCheckedChangeListener`. |
| `RadioGroup` | `import android.widget.RadioGroup;` | `getCheckedRadioButtonId()` returns `-1` when nothing is selected. |
| `RadioButton` | `import android.widget.RadioButton;` | Usually found by id, not held as a field. |
| `Spinner` | `import android.widget.Spinner;` | `setAdapter`, `setOnItemSelectedListener`, `getSelectedItem()`. |
| `ArrayAdapter` | `import android.widget.ArrayAdapter;` | `new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items)`. |
| `SeekBar` | `import android.widget.SeekBar;` | `getProgress()` is an `int`; `setOnSeekBarChangeListener`. |
| `Switch` | `import android.widget.Switch;` | Or `androidx.appcompat.widget.SwitchCompat`; pick one and match the XML tag. |
| `ProgressBar` | `import android.widget.ProgressBar;` | `setProgress(int)`; horizontal bars need `style="?android:attr/progressBarStyleHorizontal"`. |
| `CalendarView` | `import android.widget.CalendarView;` | `setOnDateChangeListener((view, year, month, day) -> ...)`; month is 0-based. |
| `Toast` | `import android.widget.Toast;` | `Toast.makeText(this, "x", Toast.LENGTH_SHORT).show();` |
| `Snackbar` | `import com.google.android.material.snackbar.Snackbar;` | Needs `com.google.android.material`. `Snackbar.make(root, "x", LENGTH_SHORT).show()`. |
| `AlertDialog` | `import androidx.appcompat.app.AlertDialog;` | **Not** `android.app.AlertDialog`. Use `new AlertDialog.Builder(this)`. |
| `DatePickerDialog` | `import android.app.DatePickerDialog;` | `new DatePickerDialog(this, listener, year, month, day)`; month is 0-based. |
| `TimePickerDialog` | `import android.app.TimePickerDialog;` | `new TimePickerDialog(this, listener, hour, minute, true)`; last flag = 24-hour. |
| `RecyclerView` | `import androidx.recyclerview.widget.RecyclerView;` | Needs the `recyclerview` dependency. |
| `LinearLayoutManager` | `import androidx.recyclerview.widget.LinearLayoutManager;` | `setLayoutManager(new LinearLayoutManager(this))` — a list without one is blank. |
| `GridLayoutManager` | `import androidx.recyclerview.widget.GridLayoutManager;` | `new GridLayoutManager(this, 2)` for two columns. |
| `RecyclerView.Adapter` / `ViewHolder` | `import androidx.recyclerview.widget.RecyclerView;` | Nested types come with the outer import: `extends RecyclerView.Adapter<MyAdapter.VH>`. |
| `SharedPreferences` | `import android.content.SharedPreferences;` | `getSharedPreferences("prefs", MODE_PRIVATE)`. |
| `FileInputStream` | `import java.io.FileInputStream;` | Usually `openFileInput("name")` returns one. |
| `FileOutputStream` | `import java.io.FileOutputStream;` | Usually `openFileOutput("name", MODE_PRIVATE)` returns one. |
| `SQLiteDatabase` | `import android.database.sqlite.SQLiteDatabase;` | `getWritableDatabase()`, `rawQuery`, `insert`, `update`, `delete`. |
| `ContentValues` | `import android.content.ContentValues;` | `put("column", value)` then `insert(table, null, values)`. |
| `Cursor` | `import android.database.Cursor;` | `moveToFirst()`, `getString(getColumnIndexOrThrow("col"))`; always close it. |
| `SQLiteOpenHelper` | `import android.database.sqlite.SQLiteOpenHelper;` | Extend it; implement `onCreate(SQLiteDatabase)` and `onUpgrade(...)`. |
| `Handler` | `import android.os.Handler;` | `new Handler(Looper.getMainLooper())` to post back to the UI thread. |
| `Looper` | `import android.os.Looper;` | `Looper.getMainLooper()`, `Looper.myLooper()`. |
| `ExecutorService` | `import java.util.concurrent.ExecutorService;` | `Executors.newSingleThreadExecutor()`; `shutdown()` in `onDestroy`. |
| `Executors` | `import java.util.concurrent.Executors;` | Factory for the executor; `newFixedThreadPool(n)` also works. |
| `HttpURLConnection` | `import java.net.HttpURLConnection;` | Cast `new URL(url).openConnection()`; set connect/read timeouts. |
| `URL` | `import java.net.URL;` | `new URL("https://...")`; throws `MalformedURLException`. |
| `BufferedReader` | `import java.io.BufferedReader;` | Wrap the input stream reader and read line by line. |
| `InputStreamReader` | `import java.io.InputStreamReader;` | `new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)`. |
| `StandardCharsets` | `import java.nio.charset.StandardCharsets;` | Avoids the checked `UnsupportedEncodingException` of a string encoding name. |
| `JSONObject` | `import org.json.JSONObject;` | `new JSONObject(body)`, `optString("key", "")`, `getJSONArray("items")`. |
| `JSONArray` | `import org.json.JSONArray;` | `length()`, `getJSONObject(i)`; guard against a missing key. |
| `NotificationCompat` | `import androidx.core.app.NotificationCompat;` | `new NotificationCompat.Builder(this, CHANNEL_ID)`; channel id is ignored below API 26. |
| `NotificationChannel` | `import android.app.NotificationChannel;` | API 26+. Create it before notifying, inside an SDK guard. |
| `NotificationManager` | `import android.app.NotificationManager;` | `getSystemService(NotificationManager.class)`; `notify(id, notification)`. |
| `BroadcastReceiver` | `import android.content.BroadcastReceiver;` | Extend it or use an anonymous subclass; `onReceive(Context, Intent)`. |
| `IntentFilter` | `import android.content.IntentFilter;` | `new IntentFilter(ACTION_X)`; register in `onStart`, unregister in `onStop`. |
| `Service` | `import android.app.Service;` | Extend it; implement `onBind` (return `null` for a started-only service). |
| `IBinder` | `import android.os.IBinder;` | The return type of `onBind`; `null` when binding is not supported. |
| `Fragment` | `import androidx.fragment.app.Fragment;` | **Not** `android.app.Fragment` (deprecated, different manager). |
| `FragmentManager` | `import androidx.fragment.app.FragmentManager;` | `getSupportFragmentManager()`; `beginTransaction().replace(...).commit()`. |
| `ViewModel` | `import androidx.lifecycle.ViewModel;` | Survives rotation. Comes via appcompat/fragment; if red, add `androidx.lifecycle:lifecycle-viewmodel:2.6.2`. |
| `LiveData` | `import androidx.lifecycle.LiveData;` | Observable, lifecycle-aware holder. If red, add `androidx.lifecycle:lifecycle-livedata:2.6.2`. |
| `MutableLiveData` | `import androidx.lifecycle.MutableLiveData;` | `setValue` on the main thread, `postValue` from a worker. Same dependency as `LiveData`. |
| `ViewModelProvider` | `import androidx.lifecycle.ViewModelProvider;` | `new ViewModelProvider(this).get(MyViewModel.class)`. |
| `Log` | `import android.util.Log;` | `Log.d(TAG, "msg")`; `TAG` is a `private static final String`. |
| `Build` | `import android.os.Build;` | `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU`. |
| `PackageManager` | `import android.content.pm.PackageManager;` | `PackageManager.PERMISSION_GRANTED` for permission checks. |

## 2. Imports you will also need (same repo, not in the list above)

| Class | Import line | Note |
|---|---|---|
| `Context` | `import android.content.Context;` | Adapter constructors, `Toast.makeText(context, ...)`. |
| `Manifest` | `import android.Manifest;` | For `Manifest.permission.POST_NOTIFICATIONS` and `INTERNET`. |
| `Uri` | `import android.net.Uri;` | Intent data, FileProvider, MediaStore. |
| `ContextCompat` | `import androidx.core.content.ContextCompat;` | `checkSelfPermission`, `getColor`, `registerReceiver` with flags. |
| `ActivityCompat` | `import androidx.core.app.ActivityCompat;` | `requestPermissions(...)` on any API level. |
| `Environment` | `import android.os.Environment;` | `getExternalStorageState()`; avoid public directories on API 29+. |
| `IOException` | `import java.io.IOException;` | Every file and network call. |
| `InputStream` | `import java.io.InputStream;` | `openFileInput`, `getInputStream`. |
| `OutputStreamWriter` | `import java.io.OutputStreamWriter;` | Text files without a `PrintWriter`. |
| `List` | `import java.util.List;` | Declare `List<Note>`, not `ArrayList<Note>`, in fields. |
| `ArrayList` | `import java.util.ArrayList;` | The concrete list behind an adapter. |
| `Collections` | `import java.util.Collections;` | `Collections.sort(list)`, `emptyList()`. |
| `Locale` | `import java.util.Locale;` | `String.format(Locale.US, "%.2f", x)` — avoids comma decimals. |
| `SimpleDateFormat` | `import java.text.SimpleDateFormat;` | minSdk 21-safe date formatting (`java.time` needs API 26). |
| `Date` | `import java.util.Date;` | `new Date()`, `getTime()`. |
| `Calendar` | `import java.util.Calendar;` | Date arithmetic without `java.time`. |
| `TextUtils` | `import android.text.TextUtils;` | `TextUtils.isEmpty(s)` — null-safe. |
| `ActivityResultLauncher` | `import androidx.activity.result.ActivityResultLauncher;` | The modern replacement for `startActivityForResult`. |
| `ActivityResultContracts` | `import androidx.activity.result.contract.ActivityResultContracts;` | `StartActivityForResult`, `RequestPermission`. |
| `OnBackPressedCallback` | `import androidx.activity.OnBackPressedCallback;` | The API 33 replacement for `onBackPressed()`. |
| `NotificationManagerCompat` | `import androidx.core.app.NotificationManagerCompat;` | `areNotificationsEnabled()`, `notify` with the compat check. |
| `DateFormat` | `import android.text.format.DateFormat;` | Only if formatting for a View; otherwise `java.text.SimpleDateFormat`. |

## 3. Same name, wrong package

| Symbol | Wrong (compiles, misbehaves) | Right |
|---|---|---|
| `Fragment` | `android.app.Fragment` | `androidx.fragment.app.Fragment` |
| `FragmentManager` | `android.app.FragmentManager` | `androidx.fragment.app.FragmentManager` |
| `AlertDialog` | `android.app.AlertDialog` | `androidx.appcompat.app.AlertDialog` |
| `Notification.Builder` | `android.app.Notification.Builder` | `androidx.core.app.NotificationCompat.Builder` |
| `Switch` | mixing `android.widget.Switch` with a `SwitchCompat` XML tag | one or the other, matching the XML tag |
| `R` | `android.R` | `com.example.lab.R` — the only legal `android.R` use is `android.R.layout.simple_list_item_1` |
| `simple_list_item_1` | `R.layout.simple_list_item_1` | `android.R.layout.simple_list_item_1` (framework resource) |
| `DateFormat` | `java.text.DateFormat` when a View needs `android.text.format.DateFormat` | pick by what the API expects; both compile |

<details>
<summary>Why the wrong package compiles</summary>

`android.app.AlertDialog` and `androidx.appcompat.app.AlertDialog` are different classes with the same simple name; both exist in the SDK. The framework one builds, but it does not pick up AppCompat styling and, if you later use AppCompat widgets inside it, the theme check fails. `android.app.Fragment` is deprecated and its manager is not the one `getSupportFragmentManager()` returns — mixing them gives "Fragment cannot be cast" or a transaction that does nothing.

</details>

## 4. API levels that change your code

`minSdk 21` means the code must run on API 21 and up. Guard anything newer with `Build.VERSION.SDK_INT`.

| Change | Since | What to write |
|---|---|---|
| **Notification channel is mandatory** | API 26 (Android 8.0) | Create a `NotificationChannel` once and pass its id to `NotificationCompat.Builder`. Below 26 the id is ignored, so the same code works if the creation is guarded. |
| **`POST_NOTIFICATIONS` runtime permission** | API 33 (Android 13) | Declare it in the manifest **and** request it at runtime. Below 33 it is granted at install, so the request call is harmless. |
| **`registerReceiver` flags** | API 33 (targetSdk 33+) | Registering for a non-system broadcast without `RECEIVER_EXPORTED` / `RECEIVER_NOT_EXPORTED` throws `SecurityException`. Use `ContextCompat.registerReceiver(...)`, which handles old levels. |
| **`getExternalFilesDir` / scoped storage** | API 19+, enforced 29–30 | `getExternalFilesDir(null)` needs no permission and is deleted on uninstall. `getExternalStoragePublicDirectory` and `WRITE_EXTERNAL_STORAGE` do not work for shared storage on API 30+. For the exam use `getFilesDir()`. |
| **Cleartext HTTP blocked** | targetSdk 28+ | `http://` fails with `Cleartext HTTP traffic not permitted`. Fix: `android:usesCleartextTraffic="true"` on `<application>`, or use `https://`. The emulator host is `10.0.2.2`. |
| **`startActivityForResult` deprecated** | API 30 / activity 1.2 | Still compiles. Replacement: `registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> ...)`, then `launcher.launch(intent)`. |
| **`onBackPressed` deprecated** | API 33 | Still works. Replacement: `getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) { ... })`. Do not spend exam time on this unless the paper asks. |

**Exact notification-channel block (API 26 guard, works on 21+):**

```java
private static final String CHANNEL_ID = "lab_channel";

private void createChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Lab", NotificationManager.IMPORTANCE_DEFAULT);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }
}
```

**Exact runtime permission block (API 33 guard):**

```java
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED) {
    ActivityCompat.requestPermissions(this,
            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
}
```

**Exact receiver registration that works on every level:**

```java
ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
```

### Also trips people up

| Change | Since | What to write |
|---|---|---|
| `java.time` (`LocalDate`, `DateTimeFormatter`) | API 26 | On minSdk 21 use `Calendar` + `SimpleDateFormat`, or enable core-library desugaring in Gradle |
| `Context.getColor(int)` | API 23 | `ContextCompat.getColor(this, R.color.x)` |
| `getParcelableExtra(String)` deprecated | API 33 | `getParcelableExtra("key", MyClass.class)` on 33+, or keep the old call and ignore the warning |
| Edge-to-edge template | activity 1.8+ | Keep `EdgeToEdge.enable(this)` and `R.id.main`, or delete the block — see page 01 |

## 5. Android Studio shortcuts

Lab PCs are usually Windows. The macOS column is for a personal machine.

| Action | Windows / Linux | macOS | Note |
|---|---|---|---|
| **Generate** (constructor, override, getters) | `Alt+Insert` | `Cmd+N` | In a class body: Override Methods, Constructor, Getter and Setter |
| **Reformat code** | `Ctrl+Alt+L` | `Cmd+Opt+L` | Fixes indentation; does not fix unbalanced braces |
| **Run** | `Shift+F10` | `Ctrl+R` | Runs the selected configuration on the selected device |
| **Debug** | `Shift+F9` | `Ctrl+D` | Click the gutter to set a breakpoint |
| **Build / Make Project** | `Ctrl+F9` | `Cmd+F9` | Fastest way to regenerate `R` and binding classes |
| Rebuild project | Build menu → Rebuild Project | same | Use when resources look stale |
| **Find in files** | `Ctrl+Shift+F` | `Cmd+Shift+F` | Searches Java and XML across the project |
| Find class | `Ctrl+N` | `Cmd+O` | Type `MainActivity` |
| Find file | `Ctrl+Shift+N` | `Cmd+Shift+O` | Type `activity_main` |
| Search everywhere | `Shift` `Shift` | `Shift` `Shift` | Classes, files, actions, settings |
| **Logcat** | `Alt+6` (or View → Tool Windows → Logcat) | `Cmd+6` | Filter box: `package:mine`, `tag:MyTag`, `level:error` |
| **Emulator** | Run ▶ → device dropdown | same | Start it before the build, not after |
| Toggle comment | `Ctrl+/` | `Cmd+/` | Works on a selected block |
| Duplicate line | `Ctrl+D` | `Cmd+D` | Fast way to copy a listener |
| Delete line | `Ctrl+Y` | `Cmd+Backspace` | |
| Quick fix / import | `Alt+Enter` | `Opt+Enter` | The fix for a red symbol |
| Optimize imports | `Ctrl+Alt+O` | `Ctrl+Opt+O` | Removes unused imports, sorts the rest |
| Rename | `Shift+F6` | `Shift+F6` | Renames every usage; use it for ids too |
| Extract variable | `Ctrl+Alt+V` | `Cmd+Opt+V` | Pulls a long expression into a local |
| Go to declaration | `Ctrl+B` or `Ctrl+Click` | `Cmd+B` or `Cmd+Click` | Read the real signature instead of guessing |

**Logcat filters that work in the current Logcat window:**

- `package:mine` — only your app (do this first; the emulator is noisy).
- `tag:MainActivity` — one tag.
- `level:error` — errors and above.
- Combine with spaces: `package:mine level:error`.
- Clear with the broom icon before each run, so the crash you are reading is the current one.

## 6. The 10 compile errors most likely in a timed build

Read the **first** error only. `javac` reports one real error and ten consequences.

| # | Error (as shown) | Usual cause | One-line fix |
|---|---|---|---|
| 1 | `cannot find symbol: class R` | The build failed earlier, or the `package` line does not match the folder | **Build → Make Project**; if it persists, fix the `package` declaration |
| 2 | `cannot find symbol: variable main` | The root layout lost `android:id="@+id/main"` | Add `android:id="@+id/main"` to the root, or delete the generated inset block |
| 3 | `package androidx.recyclerview.widget does not exist` | The dependency is missing or not synced | Add `implementation 'androidx.recyclerview:recyclerview:1.3.2'` → **Sync Now** |
| 4 | `incompatible types: possible lossy conversion from double to int` | Assigning a `double` result to an `int` | Cast `(int)` at the assignment, or declare the variable `double` |
| 5 | `Android resource linking failed` + `resource string/foo not found` | XML references a typo or a resource you never created | Create it in `strings.xml` / `colors.xml`, or fix the `@string/...` name |
| 6 | `Manifest merger failed: android:exported needs to be explicitly specified` | An intent-filter component has no `android:exported` | Add `android:exported="false"`; `true` only for the launcher activity |
| 7 | `method does not override or implement a method from a supertype` | Wrong signature, e.g. `void onCreate()` or `onClick()` | Use `protected void onCreate(Bundle savedInstanceState)` / `public void onClick(View v)` |
| 8 | `cannot find symbol: class AlertDialog` or `no suitable constructor` | Wrong package imported | `import androidx.appcompat.app.AlertDialog;` |
| 9 | `duplicate class: com.example.lab.X` | The same class exists in two files, or a dependency is listed twice | Delete the duplicate file or dependency line |
| 10 | `illegal start of expression` / `';' expected` | Unbalanced brace or a half-pasted block | `Ctrl+Alt+L`, find the unmatched brace, paste the complete method |

**If the error is not in the table:**

- `cannot find symbol: method getSupportFragmentManager()` → the class extends `Activity`; change it to `AppCompatActivity`.
- `non-static variable ... cannot be referenced from a static context` → remove `static` from the field, or call it on an instance.
- `variable x might not have been assigned` → initialise the field to `0` / `""`, or assign it in both branches.
- `class X is public, should be declared in a file named X.java` → rename the file or drop `public`.

**Top three runtime crashes (not compile errors):**

| Crash | Cause | Fix |
|---|---|---|
| `NullPointerException` at `findViewById(...).setText(...)` | Wrong id, or `findViewById` before `setContentView` | Call `setContentView` first; check the id exists in **that** layout |
| `Only the original thread that created a view hierarchy can touch its views` | UI update from a worker thread | Wrap it in `runOnUiThread(() -> ...)` or post with `new Handler(Looper.getMainLooper())` |
| `Resources$NotFoundException: String resource ID #0x...` | `setText(someInt)` treats the int as a resource id | `setText(String.valueOf(someInt))` |

## 7. Build hygiene for the last hour

1. One change → one run. Batched changes make the failing change ambiguous.
2. After adding a layout id or a new layout, **Build → Make Project** before trusting a red `R` or binding class.
3. Never edit `local.properties`, the Gradle wrapper, or the root plugin version to "fix" something at 11:30.
4. If the IDE disagrees with reality (red symbols but the app builds), run Gradle from the terminal once, or **File → Invalidate Caches** as a last resort — it costs several minutes.
5. Before submission: **Build → Rebuild Project**, then run the app once from a cold start, then check the APK path in `app/build/outputs/apk/debug/`.

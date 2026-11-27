# 03 — Activities, intents, navigation

**Package.** Every listing uses `com.example.lab`. Replace it with the package Android Studio generated (shown in `MainActivity.java` and as `namespace` in `app/build.gradle`).

**Assumed settings:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById` — no ViewBinding.

**What this page builds.** One app, four screens: `MainActivity` (launcher, form and buttons) → `DetailActivity` (reads extras, Up and CLEAR_TOP) and `EditorActivity` (returns a result); `ShareActivity` receives text from other apps. Every file below is complete: manifest → resources → each screen's Java and layout → the object class and the share target. The manifest has no `package` attribute: with AGP 8 the package comes from `namespace` in `app/build.gradle`.

**Ctrl+F:** second activity · explicit intent · extras · putExtra · getStringExtra · getIntExtra · Serializable · Parcelable · result · registerForActivityResult · startActivityForResult · finish · back stack · CLEAR_TOP · parentActivityName · up navigation · ACTION_VIEW · ACTION_DIAL · intent filter · exported

## AndroidManifest.xml — complete file

`app/src/main/AndroidManifest.xml`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Lab">

        <activity
            android:name=".DetailActivity"
            android:exported="false"
            android:label="@string/detail_title"
            android:parentActivityName=".MainActivity" />

        <activity
            android:name=".EditorActivity"
            android:exported="false" />

        <activity
            android:name=".ShareActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.SEND" />
                <category android:name="android.intent.category.DEFAULT" />
                <data android:mimeType="text/plain" />
            </intent-filter>
        </activity>

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**What to change:** activity names, `android:label`, and which activity is the launcher.
**Check it works:** the app installs and opens `MainActivity`; the other three are declared but not exported except `ShareActivity`.
**Traps:**
- A missing `<activity>` entry gives `ActivityNotFoundException` at `startActivity`.
- On API 31+, every activity with an `<intent-filter>` needs an explicit `android:exported`; the launcher is `true`, a share target is `true`.
- `android:parentActivityName` takes the full class name (`.MainActivity`), not a label.

<details><summary>Why</summary>

The manifest is the app's component registry. An explicit intent still needs the target declared. `exported` controls whether other apps may launch the component; the launcher and a share target must be exported, internal screens must not.

</details>

## res/values/strings.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Intent Lab</string>
    <string name="main_title">MainActivity</string>
    <string name="detail_title">DetailActivity</string>

    <string name="hint_name">Name</string>
    <string name="hint_age">Age</string>
    <string name="hint_score">Score</string>

    <string name="btn_detail">Open Detail (extras)</string>
    <string name="btn_student">Open Detail (Serializable)</string>
    <string name="btn_pick">Pick text (result)</string>
    <string name="btn_dial">Dial</string>
    <string name="btn_browse">Browse</string>
    <string name="btn_home">Back to Main (CLEAR_TOP)</string>
    <string name="btn_close">Close</string>
    <string name="btn_save">Save</string>
    <string name="btn_cancel">Cancel</string>

    <string name="picked_default">No text yet</string>
    <string name="editor_hint">Type something</string>
    <string name="msg_no_name">Enter a name</string>
    <string name="msg_bad_age">Age must be a number</string>
    <string name="msg_bad_score">Score must be a number</string>
    <string name="msg_no_app">No app for this action</string>
    <string name="msg_no_share">Nothing shared</string>
</resources>
```

**What to change:** the labels; keep every key the layouts and Java reference.
**Check it works:** no red `@string/...` references after the files below are added.
**Traps:**
- Apostrophes need escaping (`Don\'t`).
- `@string/detail_title` is also the activity label in the manifest.
- A key defined only in a locale folder does not exist for the default locale.

<details><summary>Why</summary>

One default `values/strings.xml` keeps the manifest, layouts, and Java pointing at names instead of literals, so a label change is one edit and a translation is one new folder.

</details>

## res/values/themes.xml — complete file (ActionBar for Up)

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Lab" parent="Theme.AppCompat.DayNight.DarkActionBar">
        <item name="colorPrimary">#3F51B5</item>
        <item name="colorPrimaryDark">#303F9F</item>
        <item name="colorAccent">#FF4081</item>
    </style>
</resources>
```

**What to change:** the three colours, or keep the theme Android Studio generated.
**Check it works:** each activity shows a coloured app bar with its title; `DetailActivity` shows a left arrow.
**Traps:**
- A `NoActionBar` theme makes `getSupportActionBar()` return `null`; the Up arrow has nowhere to draw.
- If you keep the generated theme, point `android:theme` in the manifest at it instead of `Theme.Lab`.
- Do not mix `android:colorPrimary` with the AppCompat attribute name; the items above are AppCompat attributes.

<details><summary>Why</summary>

`parentActivityName` only declares the relationship. The visible Up arrow belongs to the app bar, so the activity needs a theme that provides one and a call to `setDisplayHomeAsUpEnabled(true)`.

</details>

## Explicit Intent — second Activity

The core pattern: name the target class, add extras, call `startActivity`.

```java
Intent intent = new Intent(this, DetailActivity.class);
intent.putExtra(DetailActivity.EXTRA_NAME, "Ada");
startActivity(intent);
```

`MainActivity.java` (next section) is the complete version. `DetailActivity` must be in the manifest.

**What to change:** the target class and the extras; the key constants belong to the target.
**Check it works:** tapping the button opens `DetailActivity`; Back returns to `MainActivity`.
**Traps:**
- `new Intent(this, DetailActivity.class)` is explicit; a wrong class name fails to compile.
- `startActivity` from a non-Activity `Context` needs `FLAG_ACTIVITY_NEW_TASK`.
- The target's constructor must be the no-argument one the system calls.

<details><summary>Why</summary>

An explicit intent names the component, so the system does not search: it starts exactly that Activity in your app. The target runs in the same task, on top of the caller.

</details>

## MainActivity.java — complete file

```java
package com.example.lab;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText name;
    private EditText age;
    private EditText score;
    private TextView picked;

    private final ActivityResultLauncher<Intent> editorLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String text = result.getData().getStringExtra(EditorActivity.EXTRA_TEXT);
                    picked.setText(text == null || text.isEmpty()
                            ? getString(R.string.picked_default) : text);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        name = findViewById(R.id.name);
        age = findViewById(R.id.age);
        score = findViewById(R.id.score);
        picked = findViewById(R.id.picked);

        findViewById(R.id.open_detail).setOnClickListener(v -> openDetail());
        findViewById(R.id.open_student).setOnClickListener(v -> openStudent());
        findViewById(R.id.pick_text).setOnClickListener(v -> pickText());
        findViewById(R.id.dial).setOnClickListener(v -> dial());
        findViewById(R.id.browse).setOnClickListener(v -> browse());
    }

    private void openDetail() {
        String nameText = name.getText().toString().trim();
        if (nameText.isEmpty()) {
            name.setError(getString(R.string.msg_no_name));
            return;
        }

        int ageValue;
        try {
            ageValue = Integer.parseInt(age.getText().toString().trim());
        } catch (NumberFormatException e) {
            age.setError(getString(R.string.msg_bad_age));
            return;
        }

        double scoreValue;
        try {
            scoreValue = Double.parseDouble(score.getText().toString().trim());
        } catch (NumberFormatException e) {
            score.setError(getString(R.string.msg_bad_score));
            return;
        }

        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_NAME, nameText);
        intent.putExtra(DetailActivity.EXTRA_AGE, ageValue);
        intent.putExtra(DetailActivity.EXTRA_SCORE, scoreValue);
        intent.putExtra(DetailActivity.EXTRA_VIP, scoreValue >= 80.0);
        intent.putExtra(DetailActivity.EXTRA_TIME, System.currentTimeMillis());
        startActivity(intent);
    }

    private void openStudent() {
        Student student = new Student("Ada", 21, 91.5, true);
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_STUDENT, student);
        startActivity(intent);
    }

    private void pickText() {
        editorLauncher.launch(new Intent(this, EditorActivity.class));
    }

    private void dial() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:12345678"));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void browse() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cityu.edu.hk"));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
```

**What to change:** the extras and their types, the validation limits, and the `tel:`/`https:` values.
**Check it works:** each button opens the expected screen; `Pick text` updates `picked`; `Dial` opens the dialer; `Browse` opens a browser.
**Traps:**
- `RESULT_OK` and `RESULT_CANCELED` are inherited from `Activity`; do not redeclare them.
- `registerForActivityResult` at field level runs before `onCreate`; registering later inside a condition can throw.
- `picked` is assigned in `onCreate`, and the result callback cannot run before that.

<details><summary>Why</summary>

The registration is made before `onCreate` and restored across recreation, so the result reaches the rebuilt instance. Each click builds a fresh `Intent`; extras live in that `Intent`, not in shared memory.

</details>

## res/layout/activity_main.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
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
            android:text="@string/main_title"
            android:textSize="22sp"
            android:textStyle="bold" />

        <EditText
            android:id="@+id/name"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:hint="@string/hint_name"
            android:inputType="textPersonName"
            android:maxLines="1" />

        <EditText
            android:id="@+id/age"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_age"
            android:inputType="number"
            android:maxLength="3" />

        <EditText
            android:id="@+id/score"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_score"
            android:inputType="numberDecimal"
            android:maxLength="6" />

        <Button
            android:id="@+id/open_detail"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="@string/btn_detail" />

        <Button
            android:id="@+id/open_student"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_student" />

        <Button
            android:id="@+id/pick_text"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_pick" />

        <Button
            android:id="@+id/dial"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_dial" />

        <Button
            android:id="@+id/browse"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_browse" />

        <TextView
            android:id="@+id/picked"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/picked_default"
            android:textSize="18sp" />
    </LinearLayout>
</ScrollView>
```

**What to change:** the number of fields and buttons; keep the ids used in `MainActivity`.
**Check it works:** all five buttons are reachable by scrolling; the picked text starts as “No text yet”.
**Traps:**
- A `ScrollView` takes exactly one direct child; the `LinearLayout` is that child.
- A missing `@+id/...` makes `findViewById` return `null` and the listener call crash.
- `numberDecimal` allows one dot; `number` rejects it.

<details><summary>Why</summary>

The layout is only the view tree. `MainActivity` binds ids to fields once, then listeners call methods; no business logic lives in XML.

</details>

## DetailActivity.java — complete file

Reads every common extra type with a default, and handles Up and CLEAR_TOP.

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NavUtils;

import java.io.Serializable;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_AGE = "extra_age";
    public static final String EXTRA_SCORE = "extra_score";
    public static final String EXTRA_VIP = "extra_vip";
    public static final String EXTRA_TIME = "extra_time";
    public static final String EXTRA_STUDENT = "extra_student";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String name = getIntent().getStringExtra(EXTRA_NAME);
        int age = getIntent().getIntExtra(EXTRA_AGE, -1);
        double score = getIntent().getDoubleExtra(EXTRA_SCORE, -1.0);
        boolean vip = getIntent().getBooleanExtra(EXTRA_VIP, false);
        long time = getIntent().getLongExtra(EXTRA_TIME, -1L);

        Student student = null;
        Serializable raw = getIntent().getSerializableExtra(EXTRA_STUDENT);
        if (raw instanceof Student) {
            student = (Student) raw;
        }

        StringBuilder text = new StringBuilder();
        if (name != null) {
            text.append("Name: ").append(name).append('\n');
        } else if (student != null) {
            text.append("Name: ").append(student.getName()).append('\n');
        } else {
            text.append("Name: (missing)\n");
        }

        if (age != -1) {
            text.append("Age: ").append(age).append('\n');
        }
        if (score >= 0) {
            text.append("Score: ")
                    .append(String.format(Locale.US, "%.1f", score))
                    .append('\n');
        }
        if (getIntent().hasExtra(EXTRA_VIP)) {
            text.append("VIP: ").append(vip ? "yes" : "no").append('\n');
        }
        if (time > 0) {
            text.append("Sent at: ").append(time).append('\n');
        }
        if (student != null) {
            text.append("Student: ").append(student.getName())
                    .append(", ").append(student.getAge())
                    .append(", ").append(String.format(Locale.US, "%.1f", student.getScore()))
                    .append(student.isVip() ? ", VIP" : "")
                    .append('\n');
        }

        TextView view = findViewById(R.id.detail_text);
        view.setText(text.toString());

        findViewById(R.id.detail_home).setOnClickListener(v -> goHome());
    }

    private void goHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
```

**What to change:** the key constants, the defaults, and the display format.
**Check it works:** `Open Detail (extras)` shows name, age, score, VIP, and timestamp. `Open Detail (Serializable)` shows the student. The Up arrow returns to Main; the bottom button clears Detail from the stack.
**Traps:**
- `getIntExtra(key, -1)` cannot distinguish “missing” from a real `-1`; use `hasExtra(key)` when `-1` is valid.
- `getSerializableExtra` returns `Serializable`; check `instanceof` before the cast.
- Without an ActionBar theme, `getSupportActionBar()` is `null` and the Up arrow never appears.
- `NavUtils` reads `parentActivityName`; without it, Up does nothing useful.

<details><summary>Why</summary>

Extras live in the target's `Intent`. Every getter takes a default because the key may be missing; the default is what the screen shows for a direct launch or a malformed caller. `instanceof` protects the cast when a different type was stored under the same key.

</details>

## res/layout/activity_detail.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/detail_text"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:lineSpacingExtra="4dp"
            android:textSize="18sp" />

        <Button
            android:id="@+id/detail_home"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/btn_home" />
    </LinearLayout>
</ScrollView>
```

**What to change:** the text size and the button label; keep `detail_text` and `detail_home`.
**Check it works:** the summary fills the width and the page scrolls if it grows.
**Traps:**
- `ShareActivity` reuses this layout, so both ids must stay.
- A `ScrollView` with two direct children fails at inflation.
- `android:text` here is a default; Java replaces it.

<details><summary>Why</summary>

The same detail layout serves both the internal screen and the share target, which is why its button is wired differently by each Activity but its ids stay stable.

</details>

## EditorActivity.java — complete file

The child screen that returns a result.

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class EditorActivity extends AppCompatActivity {

    public static final String EXTRA_TEXT = "extra_text";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        EditText input = findViewById(R.id.editor_input);
        String initial = getIntent().getStringExtra(EXTRA_TEXT);
        if (initial != null) {
            input.setText(initial);
            input.setSelection(initial.length());
        }

        findViewById(R.id.editor_save).setOnClickListener(v -> {
            Intent data = new Intent();
            data.putExtra(EXTRA_TEXT, input.getText().toString().trim());
            setResult(RESULT_OK, data);
            finish();
        });

        findViewById(R.id.editor_cancel).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}
```

**What to change:** `EXTRA_TEXT` and the input handling; the result contract stays the same.
**Check it works:** Save returns the typed text to `MainActivity.picked`; Cancel returns `RESULT_CANCELED`.
**Traps:**
- `setResult` must come before `finish()`.
- Back without Save/Cancel returns `RESULT_CANCELED` and no data.
- `getStringExtra` can be `null`; the `if` guard prevents `setText(null)` surprises.

<details><summary>Why</summary>

The child does not know who launched it. It writes a result `Intent` and a result code; the caller's callback reads them. `finish()` is what delivers the result and pops the screen.

</details>

## res/layout/activity_editor.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/editor_input"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:gravity="top|start"
        android:hint="@string/editor_hint"
        android:inputType="textMultiLine" />

    <Button
        android:id="@+id/editor_save"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/btn_save" />

    <Button
        android:id="@+id/editor_cancel"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/btn_cancel" />
</LinearLayout>
```

**What to change:** the hint and button labels; keep the three ids.
**Check it works:** the input fills the screen above the two buttons.
**Traps:**
- `0dp` + `layout_weight="1"` fills the leftover height in a vertical `LinearLayout`; without the weight the field is zero-height.
- `gravity="top|start"` puts the cursor at the top-left; without it multiline text starts centred.
- The root height must be `match_parent` for the weight to have space to share.

<details><summary>Why</summary>

A weight distributes the space left after the buttons are measured. `match_parent` on the root gives the weight something to divide, so the editor expands on any screen.

</details>

## Extras — every common type

| Type | Write | Read | Default if missing |
|---|---|---|---|
| `String` | `putExtra(KEY, "Ada")` | `getStringExtra(KEY)` | `null` |
| `int` | `putExtra(KEY, 42)` | `getIntExtra(KEY, -1)` | the default you pass |
| `long` | `putExtra(KEY, 42L)` | `getLongExtra(KEY, -1L)` | the default you pass |
| `double` | `putExtra(KEY, 1.5)` | `getDoubleExtra(KEY, 0.0)` | the default you pass |
| `float` | `putExtra(KEY, 1.5f)` | `getFloatExtra(KEY, 0f)` | the default you pass |
| `boolean` | `putExtra(KEY, true)` | `getBooleanExtra(KEY, false)` | the default you pass |
| `String[]` | `putExtra(KEY, new String[]{"a"})` | `getStringArrayExtra(KEY)` | `null` |
| `ArrayList<String>` | `putStringArrayListExtra(KEY, list)` | `getStringArrayListExtra(KEY)` | `null` |
| `Serializable` | `putExtra(KEY, student)` | `getSerializableExtra(KEY)` | `null` |
| `Parcelable` | `putExtra(KEY, parcelable)` | `getParcelableExtra(KEY)` | `null` |

`hasExtra(KEY)` tells you whether a key exists at all. `getExtras()` returns the whole `Bundle`, or `null` if the Intent has none.

**What to change:** the key constant and the default; match the getter to the `putExtra` type.
**Check it works:** the value you wrote appears on the target screen; a directly launched target shows the defaults.
**Traps:**
- The key is a plain string: a typo silently reads the default.
- The getter type must match the stored type; a mismatch also yields the default and a logcat warning.
- A default such as `-1` is ambiguous when `-1` is valid data; use `hasExtra`.
- Very large extras can throw `TransactionTooLargeException`; keep the `Bundle` small.

<details><summary>Why</summary>

`putExtra` writes into a `Bundle` owned by the `Intent`; the system copies that `Bundle` to the target process. The getter reads the same key with a type; there is no schema, so key and type are your only contract.

</details>

## Missing and null guards

`getIntent()` in an Activity is never `null`, but its extras may be absent:

```java
String name = getIntent().getStringExtra(DetailActivity.EXTRA_NAME);
if (name == null) {
    name = "unknown";
}

int age = getIntent().getIntExtra(DetailActivity.EXTRA_AGE, -1);
if (age == -1) {
    // missing, or the caller sent -1
}

if (getIntent().hasExtra(DetailActivity.EXTRA_VIP)) {
    boolean vip = getIntent().getBooleanExtra(DetailActivity.EXTRA_VIP, false);
}
```

**What to change:** pick a default that cannot collide with a real value, or branch on `hasExtra`.
**Check it works:** launching `DetailActivity` directly (no extras) shows “(missing)” and does not crash.
**Traps:**
- `getStringExtra` returns `null`, not `""`; calling `.trim()` on it crashes.
- `getExtras()` can be `null`; `getExtras().getString(...)` is an NPE.
- `getSerializableExtra` can return an object of another class; check `instanceof`.

<details><summary>Why</summary>

An Intent is a message from an untrusted caller, including another app or a stale shortcut. A missing key is normal, not an error, so every read needs a defined fallback.

</details>

## Return a result — registerForActivityResult

Four parts, all visible in `MainActivity` and `EditorActivity`:

1. **Register once, at field level**, before `onCreate` finishes. The Activity Result API needs the registration before the Activity is `STARTED`.
2. **Launch** with `launcher.launch(intent)` instead of `startActivity`.
3. **The child sets the result** and calls `finish()`: `setResult(RESULT_OK, data); finish();`.
4. **The callback checks the code and the data**: `RESULT_OK` and `getData() != null`.

```java
private final ActivityResultLauncher<Intent> editorLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                String text = result.getData().getStringExtra(EditorActivity.EXTRA_TEXT);
            }
        });

editorLauncher.launch(new Intent(this, EditorActivity.class));
```

**What to change:** the contract (`StartActivityForResult`), the request logic, and the result keys.
**Check it works:** Save returns the typed text to `picked`; Cancel or Back leaves `picked` unchanged.
**Traps:**
- Registering inside `onCreate` under an `if` can throw “attempting to register while current state is RESUMED”; keep it unconditional.
- `result.getData()` is `null` when the user pressed Back or the child set no data.
- Do not call `startActivityForResult` and the new launcher for the same flow; pick one.
- The callback runs on the main thread after the child finishes.

<details><summary>Why</summary>

The launcher registers a callback with the Activity's result registry. The system stores the result against that registration, so a recreated Activity still receives it; the old request-code API relies on an integer you must manage yourself.

</details>

## Old startActivityForResult (deprecated, reference only)

Deprecated in API 30, still runs. Do not paste this into the new pattern; it is here because older tutorials and your own past submissions use it.

```java
private static final int REQUEST_EDIT = 1;

// caller
startActivityForResult(new Intent(this, EditorActivity.class), REQUEST_EDIT);

// caller, callback
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK && data != null) {
        String text = data.getStringExtra(EditorActivity.EXTRA_TEXT);
    }
}
```

**What to change:** the request code must be unique per flow; check both `requestCode` and `resultCode`.
**Check it works:** the same Save/Cancel behaviour as the new API.
**Traps:**
- Forgetting `super.onActivityResult(...)` breaks other callbacks.
- The method is deprecated, not removed; it still compiles with a warning.
- Back returns `RESULT_CANCELED` and usually `data == null`.

<details><summary>Why</summary>

The old API maps an integer request code to a callback after the child finishes. The new API replaces the integer with a typed launcher, which is why it survives recreation and needs no request-code constants.

</details>

## finish() and the back stack

- `startActivity` pushes the target onto the current task's back stack. The caller is stopped, not destroyed.
- Back pops the top Activity: the target is destroyed, the caller goes `onRestart → onStart → onResume`.
- `finish()` closes the current Activity immediately, with the same stack effect as Back.
- `finishAffinity()` closes every Activity in the task.
- A result screen that calls `finish()` without `setResult` returns `RESULT_CANCELED`.

| Action | Back stack after | Caller state |
|---|---|---|
| `startActivity(Detail)` | Main → Detail | `onPause`, `onStop` |
| Back from Detail | Main | `onRestart`, `onStart`, `onResume` |
| `finish()` in Detail | Main | same as Back |
| `finishAffinity()` in Detail | empty, task closes | destroyed |
| CLEAR_TOP to Main | Main only | recreated, or `onNewIntent` with SINGLE_TOP |

**What to change:** choose `finish()` for “done with this screen”; let Back do it when no result is needed.
**Check it works:** Back from Detail returns to the same Main instance with its fields still filled.
**Traps:**
- A stopped Activity can still be killed by the system under memory pressure; fields are not a persistence guarantee.
- `finish()` does not clear the whole stack; use `finishAffinity()` for that.
- Calling `finish()` before `setResult` discards the result.

<details><summary>Why</summary>

The back stack is a task-level list of Activity records. Back and `finish()` pop one record; `CLEAR_TOP` pops everything above the target; `finishAffinity` pops the task.

</details>

## FLAG_ACTIVITY_CLEAR_TOP

Use it to return to an Activity that is already lower in the stack without stacking a second copy:

```java
Intent intent = new Intent(this, MainActivity.class);
intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
startActivity(intent);
```

Without `SINGLE_TOP`, the existing `MainActivity` is finished and a new one is created, so its fields reset. With `SINGLE_TOP`, the existing instance receives `onNewIntent` instead.

**What to change:** the target class and whether you want the old instance reused.
**Check it works:** from Detail, the button returns to Main and Back exits the app (Detail is gone).
**Traps:**
- `CLEAR_TOP` alone recreates the target on a standard launch; add `SINGLE_TOP` to keep it.
- `onNewIntent` must call `setIntent(intent)` if later code reads `getIntent()`.
- The flag affects the task, not a single Intent's extras; a recreated target loses unsaved fields.

<details><summary>Why</summary>

`CLEAR_TOP` finds the target Activity record and removes everything above it. `SINGLE_TOP` decides whether that record is reused (`onNewIntent`) or replaced (destroy + create).

</details>

## Up navigation — android:parentActivityName

The manifest declares the parent:

```xml
<activity
    android:name=".DetailActivity"
    android:exported="false"
    android:parentActivityName=".MainActivity" />
```

The Activity enables the arrow and handles it:

```java
if (getSupportActionBar() != null) {
    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
}

@Override
public boolean onOptionsItemSelected(MenuItem item) {
    if (item.getItemId() == android.R.id.home) {
        NavUtils.navigateUpFromSameTask(this);
        return true;
    }
    return super.onOptionsItemSelected(item);
}
```

**What to change:** the parent class and the Activity that shows the arrow.
**Check it works:** a left arrow appears in Detail's app bar; tapping it returns to Main.
**Traps:**
- The arrow needs an ActionBar theme; with `NoActionBar`, `getSupportActionBar()` is `null`.
- Return `true` when handled, otherwise the event falls through to `super`.
- Up is not identical to Back: `NavUtils` may recreate the parent if it is not in the task.
- The parent must be declared, or `NavUtils` has nothing to navigate to.

<details><summary>Why</summary>

`parentActivityName` records the hierarchical parent. The app bar turns that into an Up button; `NavUtils` builds the parent Intent with `CLEAR_TOP`, so Up behaves like “go to my parent”, not “undo the last screen”.

</details>

## Implicit intents — ACTION_VIEW and ACTION_DIAL

No target class: the system finds an app that can handle the action and data.

```java
Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cityu.edu.hk"));
Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:12345678"));
```

```java
try {
    startActivity(view);
} catch (ActivityNotFoundException e) {
    Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show();
}
```

**What to change:** the `Uri` scheme (`https:`, `tel:`, `geo:`, `mailto:`) and the action.
**Check it works:** Browse opens a browser; Dial opens the dialer with the number filled in.
**Traps:**
- `ACTION_DIAL` needs no permission; `ACTION_CALL` needs `CALL_PHONE` and a runtime grant.
- A device with no handler throws `ActivityNotFoundException`; always catch it.
- On API 30+, `resolveActivity` can return `null` because of package visibility even when a handler exists; catching the exception is the robust check.
- Do not put a `file:` URI in an implicit intent on API 24+; it throws `FileUriExposedException`.

<details><summary>Why</summary>

An implicit intent describes an action and data, not a component. The package manager matches it against installed filters and shows a chooser if several apps qualify; `ACTION_VIEW` + `https` is the standard “open this link”.

</details>

## Intent filter — receive shared text

Manifest entry (already in the complete manifest above):

```xml
<activity
    android:name=".ShareActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.SEND" />
        <category android:name="android.intent.category.DEFAULT" />
        <data android:mimeType="text/plain" />
    </intent-filter>
</activity>
```

`ShareActivity.java` — complete file.

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ShareActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        TextView view = findViewById(R.id.detail_text);
        Intent intent = getIntent();
        String shared = intent.getStringExtra(Intent.EXTRA_TEXT);

        if (Intent.ACTION_SEND.equals(intent.getAction())
                && "text/plain".equals(intent.getType())
                && shared != null) {
            view.setText(shared);
        } else {
            view.setText(getString(R.string.msg_no_share));
        }

        Button home = findViewById(R.id.detail_home);
        home.setText(R.string.btn_close);
        home.setOnClickListener(v -> finish());
    }
}
```

**What to change:** the action and `mimeType`; read `EXTRA_TEXT` for text, `EXTRA_STREAM` for an image.
**Check it works:** select text in a browser or another app, Share, and choose this app; the text appears.
**Traps:**
- `android:exported="true"` is required for another app to launch it on API 31+.
- The `DEFAULT` category is required for an implicit launch; a filter without it is ignored.
- `getAction()` and `getType()` can be `null`; compare with the constant on the left.
- The receiving app must declare the filter; `startActivity` from the sender does the rest.

<details><summary>Why</summary>

An intent filter advertises what a component accepts. The system matches action, category, and data, then lets the user pick your app from the share sheet; your Activity reads the same extras the sender wrote.

</details>

## Passing a small object — two ways

### Way 1: individual extras

Already in `MainActivity.openDetail` and `DetailActivity`:

```java
intent.putExtra(DetailActivity.EXTRA_NAME, nameText);
intent.putExtra(DetailActivity.EXTRA_AGE, ageValue);
intent.putExtra(DetailActivity.EXTRA_SCORE, scoreValue);
```

Pros: every field is typed, no extra class, easy to read in the target. Cons: verbose, and the target must know each key.

### Way 2: Serializable

`Student.java` — complete file.

```java
package com.example.lab;

import java.io.Serializable;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int age;
    private final double score;
    private final boolean vip;

    public Student(String name, int age, double score, boolean vip) {
        this.name = name;
        this.age = age;
        this.score = score;
        this.vip = vip;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getScore() {
        return score;
    }

    public boolean isVip() {
        return vip;
    }
}
```

Write and read:

```java
Student student = new Student("Ada", 21, 91.5, true);
intent.putExtra(DetailActivity.EXTRA_STUDENT, student);

Serializable raw = getIntent().getSerializableExtra(DetailActivity.EXTRA_STUDENT);
Student received = raw instanceof Student ? (Student) raw : null;
```

Pros: one key, one object, easy to grow. Cons: reflection-based, slower than `Parcelable`, and the class must be on both sides (same app, so fine).

**Parcelable note.** `Parcelable` is the Android-native, faster interface; implementing it by hand needs `describeContents()`, `writeToParcel(Parcel, int)`, and a `CREATOR` field (about 30–40 lines). For a small exam object, `Serializable` is shorter. A `Parcelable` read uses `getParcelableExtra(KEY)`.

**What to change:** the class name and fields; keep `serialVersionUID` stable while testing.
**Check it works:** `Open Detail (Serializable)` shows the student's name, age, score, and VIP flag.
**Traps:**
- The key and the type must match. `getStringExtra("student")` on a `Student` extra returns `null`, and the screen silently shows the default.
- A field that is not `Serializable` throws `NotSerializableException` when the Intent is sent.
- Changing the class without a fixed `serialVersionUID` can throw `InvalidClassException` after a reinstall; keep `1L`.
- `getSerializableExtra` is deprecated in API 33 but is the right call at `compileSdk 32`.

<details><summary>Why</summary>

`Serializable` writes the object graph with Java serialization; `Parcelable` writes fields explicitly for Android's shared memory. Both travel inside the Intent's `Bundle`, so the receiving Activity must cast to the exact class that was written.

</details>

## Copy-paste checklist

- [ ] Every Activity is in the manifest; internal screens `exported="false"`, launcher/share target `true`.
- [ ] Extras use `public static final` key constants from the target class.
- [ ] The getter matches the `putExtra` type, and a missing key has a safe default.
- [ ] `registerForActivityResult` is a field initializer, not inside an `if` in `onCreate`.
- [ ] The child calls `setResult(...)` **before** `finish()`.
- [ ] `parentActivityName` is declared and the theme has an ActionBar for the Up arrow.
- [ ] Implicit intents are wrapped in `try/catch (ActivityNotFoundException)`.
- [ ] Back from the second screen returns to the same first-screen instance with its fields intact.

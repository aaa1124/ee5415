# ALL — every page in one file

<!-- 00-baseline-copy-paste.md -->

# 00 — Baseline: a complete app, every file

**Use this when the paper starts and you have an empty screen.** Nine files, about ten minutes, and you have a running project you can grow. Every listing is the whole file.

Replace `com.example.lab` with the package Android Studio generated for your project. Everywhere.

---

## 1. `settings.gradle` (project root)

```groovy
pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "ExamApp"
include ':app'
```

## 2. `build.gradle` (project root)

```groovy
plugins {
    id 'com.android.application' version '7.3.1' apply false
}
```

<details><summary>Why this version</summary>
Android Studio's own new-project wizard writes a version that matches its bundled Gradle. If your lab PC generates a different one, **keep the generated file** — do not paste this over it. This listing exists only so you can see the shape.
</details>

## 3. `app/build.gradle`

```groovy
plugins {
    id 'com.android.application'
}

android {
    namespace 'com.example.lab'
    compileSdk 32

    defaultConfig {
        applicationId "com.example.lab"
        minSdk 21
        targetSdk 32
        versionCode 1
        versionName "1.0"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.4.1'
    implementation 'androidx.fragment:fragment:1.3.6'
    implementation 'androidx.recyclerview:recyclerview:1.2.1'
    testImplementation 'junit:junit:4.13.2'
}
```

Add these only when the paper needs them:

```groovy
    implementation 'com.google.android.material:material:1.6.1'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
```

## 4. `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
```

## 5. `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.DarkActionBar">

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

Every extra Activity you create needs its own `<activity android:name=".SecondActivity" android:exported="false" />`.

## 6. `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">ExamApp</string>
    <string name="input_hint">Enter a number</string>
    <string name="calculate">Calculate</string>
    <string name="output_default">Result appears here</string>
</resources>
```

## 7. `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/input"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="@string/input_hint"
        android:inputType="numberDecimal" />

    <Button
        android:id="@+id/calculate"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="@string/calculate" />

    <TextView
        android:id="@+id/output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/output_default"
        android:textSize="24sp" />
</LinearLayout>
```

**Keep `android:id="@+id/main"` on the root.** The generated `MainActivity` calls `findViewById(R.id.main)` for edge-to-edge insets; delete the id and the app can crash on launch.

## 8. `app/src/main/java/com/example/lab/MainActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText input;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        input = findViewById(R.id.input);
        output = findViewById(R.id.output);

        findViewById(R.id.calculate).setOnClickListener(v -> calculate());
    }

    private void calculate() {
        String raw = input.getText().toString().trim();
        if (raw.isEmpty()) {
            Toast.makeText(this, "Enter a value", Toast.LENGTH_SHORT).show();
            return;
        }

        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Not a number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            Toast.makeText(this, "Use a positive number", Toast.LENGTH_SHORT).show();
            return;
        }

        output.setText(String.format(java.util.Locale.US, "%.2f", value * 2));
    }
}
```

## 9. What the wizard already made for you

| Path | What it is |
|---|---|
| `app/src/main/java/.../MainActivity.java` | The launcher Activity |
| `app/src/main/res/layout/activity_main.xml` | Its layout |
| `app/src/main/res/values/themes.xml` | The app theme |
| `app/src/main/res/mipmap-*/ic_launcher*` | The icon |
| `local.properties` | Your SDK path — machine-specific, never commit it |

`local.properties` is generated by the wizard. If you copy a project instead, create it:

```properties
sdk.dir=/Users/you/Library/Android/sdk
```

## Cold start, ten minutes

1. Android Studio → **New Project** → **Empty Views Activity** (not Compose).
2. Name, package, **Java**, minimum SDK **21** → Finish.
3. Start the emulator now, while Gradle syncs.
4. Wait for "Gradle sync finished". **Run once** and see the generated screen.
5. Replace `activity_main.xml` and `MainActivity` with §7 and §8.
6. Run again. You now have the baseline.

## Traps

- Creating the project on a never-built SDK: if sync fails, open **SDK Manager** and install the missing platform; do not change AGP mid-exam.
- "Empty Activity" (Compose) has no XML layout. Choose **Empty Views Activity**.
- A fresh project is AndroidX. Old tutorial code with `android.support.*` will not compile; convert the imports.
- `setContentView` before `findViewById`, always.

---

Next: [04 — RecyclerView](04-recyclerview-list.md) · [03 — Intents](03-activity-intent-navigation.md) · [FIND](FIND.md)


---

<!-- 04-recyclerview-list.md -->

# 04 — RecyclerView: any list, in one page

**If the paper says "display a list", "show records", "history", "items", "results" — this is the page.** The adapter is the part people lose time on, so the whole chain is here: row XML → model → adapter → Activity.

Package in the listings: `com.example.lab`. Replace it.

---

## 1. The chain

```text
row XML  ->  ViewHolder  ->  Adapter  ->  RecyclerView + LayoutManager
```

Five things must all exist or the list is blank:

1. `<androidx.recyclerview.widget.RecyclerView android:id="@+id/list" ...>` in the layout.
2. A row layout with real ids.
3. A `ViewHolder` that binds those ids.
4. An adapter with `onCreateViewHolder`, `onBindViewHolder`, `getItemCount`.
5. `setLayoutManager(...)` **and** `setAdapter(...)` in the Activity.

## 2. Dependency

The new-project template usually includes it. If not:

```groovy
implementation 'androidx.recyclerview:recyclerview:1.2.1'
```

Sync, or nothing resolves.

## 3. `res/layout/item_row.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:padding="16dp">

    <TextView
        android:id="@+id/row_text"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="18sp" />
</LinearLayout>
```

## 4. The model — `data/Note.java`

```java
package com.example.lab.data;

public class Note {
    public final long id;
    public final String body;

    public Note(long id, String body) {
        this.id = id;
        this.body = body;
    }
}
```

## 5. The adapter — `NoteAdapter.java`

```java
package com.example.lab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteHolder> {

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
    }

    private final List<Note> items = new ArrayList<>();
    private final OnNoteClickListener clickListener;
    private final OnNoteClickListener longClickListener;

    public NoteAdapter(OnNoteClickListener clickListener,
                       OnNoteClickListener longClickListener) {
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    public void submit(List<Note> notes) {
        items.clear();
        items.addAll(notes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new NoteHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteHolder holder, int position) {
        Note note = items.get(position);
        holder.text.setText(note.body);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onNoteClick(note);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onNoteClick(note);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class NoteHolder extends RecyclerView.ViewHolder {
        final TextView text;

        NoteHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.row_text);
        }
    }
}
```

<details><summary>Why each line matters</summary>
- `inflate(R.layout.item_row, parent, false)` — `false` means "do not attach yet"; `true` returns the parent and crashes the layout.
- `getItemCount()` controls the row count. Returning 0 is the usual cause of a blank list.
- `onBindViewHolder` runs for recycled rows, so **every** field must be set each time or stale values appear.
- Click listeners are set in `onBind`, not in the holder constructor, so each row gets its own note.
</details>

## 6. The Activity — `ListActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;
import com.example.lab.data.NoteDb;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private NoteDb db;
    private NoteAdapter adapter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        db = new NoteDb(this);
        empty = findViewById(R.id.empty);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(
                note -> Toast.makeText(this, note.body, Toast.LENGTH_SHORT).show(),
                this::confirmDelete);
        list.setAdapter(adapter);

        findViewById(R.id.add_sample).setOnClickListener(v -> addSample());
        reload();
    }

    private void addSample() {
        String body = "Sample " + (adapter.getItemCount() + 1);
        io.execute(() -> {
            db.insert(body);
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void reload() {
        io.execute(() -> {
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void confirmDelete(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete \"" + note.body + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> delete(note))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void delete(Note note) {
        io.execute(() -> {
            db.delete(note.id);
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void updateEmpty() {
        empty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}
```

## 7. The layout with an empty state — `res/layout/activity_list.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <Button
        android:id="@+id/add_sample"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Add sample item" />

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/list"
            android:layout_width="match_parent"
            android:layout_height="match_parent" />

        <TextView
            android:id="@+id/empty"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:text="No items yet" />
    </FrameLayout>
</LinearLayout>
```

## 8. Grid instead of a list

```java
list.setLayoutManager(new GridLayoutManager(this, 2));
```

Nothing else changes. For a horizontal carousel:

```java
list.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
```

## 9. `ListAdapter` + `DiffUtil` (only if the paper names it)

```java
package com.example.lab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;

public class NoteListAdapter extends ListAdapter<Note, NoteListAdapter.Holder> {

    public NoteListAdapter() {
        super(DIFF);
    }

    private static final DiffUtil.ItemCallback<Note> DIFF =
            new DiffUtil.ItemCallback<Note>() {
                @Override
                public boolean areItemsTheSame(@NonNull Note a, @NonNull Note b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Note a, @NonNull Note b) {
                    return a.body.equals(b.body);
                }
            };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new Holder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.text.setText(getItem(position).body);
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView text;

        Holder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.row_text);
        }
    }
}
```

Then `adapter.submitList(notes);` instead of `submit(...)`. The list must be a **new** list each time, or DiffUtil compares an object with itself.

## 10. Multiple row types (only if the paper asks)

```java
@Override
public int getItemViewType(int position) {
    return items.get(position).body.length() > 20 ? 1 : 0;
}

@NonNull
@Override
public NoteHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    int layout = viewType == 1 ? R.layout.item_row_large : R.layout.item_row;
    View row = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
    return new NoteHolder(row);
}
```

## 11. `ListView` fallback

If RecyclerView will not resolve and you are out of time:

```java
ListView list = findViewById(R.id.list);
ArrayAdapter<String> adapter = new ArrayAdapter<>(
        this, android.R.layout.simple_list_item_1, items);
list.setAdapter(adapter);
list.setOnItemClickListener((parent, view, position, id) ->
        Toast.makeText(this, items.get(position), Toast.LENGTH_SHORT).show());
```

It is a partial solution if the paper names RecyclerView, but a visible list beats a blank one.

## Traps

- Blank list: no `LayoutManager`, or `getItemCount()` returns 0.
- `inflate(..., true)` throws `IllegalStateException` — the child already has a parent.
- `R.id.row_text` missing from the row layout → `NullPointerException` in `onBind`.
- Recycled rows keep old values if you skip a field in `onBind`.
- Calling `notifyDataSetChanged()` after mutating the same `List` object works; after replacing the object, pass the new one to the adapter.
- Adapter and Activity must agree on the item type; `List<Object>` and casts is how that goes wrong.

---

Next: [05 — Storage](05-storage-sqlite-preferences-files.md) · [01 — Setup](01-setup-gradle-manifest.md) · [FIND](FIND.md)


---

<!-- 05-storage-sqlite-preferences-files.md -->

# 05 — Storage: prefs, files, SQLite, Room

**Pick by the wording of the paper:**

| Paper says | Use |
|---|---|
| "remember", "last value", "settings", "small" | SharedPreferences |
| "save a note", "export", "read a text file" | Internal file |
| "records", "list survives restart", "history", "query", "delete" | SQLite |
| "use Room" (named explicitly) | Room |

When in doubt, use **SQLite**: it also handles the list case, and the paper usually wants rows.

---

## 1. SharedPreferences — complete helper

`data/Prefs.java`

```java
package com.example.lab.data;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String FILE = "app_prefs";
    private static final String KEY_NAME = "name";
    private static final String KEY_COUNT = "count";
    private static final String KEY_LAST = "last_result";

    private final SharedPreferences prefs;

    public Prefs(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public void saveName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public String loadName() {
        return prefs.getString(KEY_NAME, "");
    }

    public void saveCount(int count) {
        prefs.edit().putInt(KEY_COUNT, count).apply();
    }

    public int loadCount() {
        return prefs.getInt(KEY_COUNT, 0);
    }

    public void saveLast(double value) {
        prefs.edit().putFloat(KEY_LAST, (float) value).apply();
    }

    public double loadLast() {
        return prefs.getFloat(KEY_LAST, 0f);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
```

**In the Activity**

```java
Prefs prefs = new Prefs(this);

// on create: restore
nameInput.setText(prefs.loadName());
countView.setText(String.valueOf(prefs.loadCount()));

// when a valid value exists: save
prefs.saveName(nameInput.getText().toString().trim());
```

<details><summary>Why</summary>
`apply()` writes asynchronously and is the normal choice; `commit()` blocks and returns a boolean. The second argument of every getter is the value returned when the key is absent — it is not a default that gets written. Preferences store primitives only (plus `StringSet`); a list must be serialised or put in SQLite.
</details>

---

## 2. Internal file — complete helper

`data/FileStore.java`

```java
package com.example.lab.data;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class FileStore {
    private static final String FILE = "note.txt";

    private final Context context;

    public FileStore(Context context) {
        this.context = context;
    }

    public void save(String text) throws IOException {
        try (FileOutputStream out = context.openFileOutput(FILE, Context.MODE_PRIVATE)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    /** @return "" when the file does not exist yet. */
    public String load() throws IOException {
        try (FileInputStream in = context.openFileInput(FILE)) {
            byte[] buffer = new byte[in.available()];
            int read = in.read(buffer);
            return new String(buffer, 0, Math.max(read, 0), StandardCharsets.UTF_8);
        } catch (FileNotFoundException e) {
            return "";
        }
    }

    public void append(String line) throws IOException {
        try (FileOutputStream out =
                     context.openFileOutput(FILE, Context.MODE_PRIVATE | Context.MODE_APPEND)) {
            out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
        }
    }

    public boolean delete() {
        return context.deleteFile(FILE);
    }

    public String[] list() {
        return context.fileList();
    }
}
```

**In the Activity**

```java
FileStore store = new FileStore(this);

try {
    store.save(noteInput.getText().toString());
    status.setText("Saved");
} catch (IOException e) {
    status.setText("Save failed: " + e.getClass().getSimpleName());
}
```

The file lands in `/data/data/<package>/files/note.txt`. No permission is needed. `FileNotFoundException` on the first read is normal.

---

## 3. SQLite — the full helper

This is the version to type when the paper wants a list that survives closing the app. It is the one from the `solved/` project.

`data/Note.java`

```java
package com.example.lab.data;

public class Note {
    public final long id;
    public final String body;

    public Note(long id, String body) {
        this.id = id;
        this.body = body;
    }
}
```

`data/NoteDb.java`

```java
package com.example.lab.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class NoteDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "notes.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "notes";

    public NoteDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "body TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No migration for this lab.
    }

    public long insert(String body) {
        ContentValues values = new ContentValues();
        values.put("body", body);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public List<Note> queryAll() {
        List<Note> notes = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(
                TABLE,
                new String[]{"_id", "body"},
                null, null, null, null,
                "_id DESC");
        try {
            int idColumn = cursor.getColumnIndexOrThrow("_id");
            int bodyColumn = cursor.getColumnIndexOrThrow("body");
            while (cursor.moveToNext()) {
                notes.add(new Note(cursor.getLong(idColumn), cursor.getString(bodyColumn)));
            }
        } finally {
            cursor.close();
        }
        return notes;
    }

    public int update(long id, String body) {
        ContentValues values = new ContentValues();
        values.put("body", body);
        return getWritableDatabase().update(
                TABLE, values, "_id = ?", new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete(
                TABLE, "_id = ?", new String[]{String.valueOf(id)});
    }

    public int count() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE, null);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }
}
```

**Call it off the UI thread** (see [06](06-threading-handler-executor.md)):

```java
ExecutorService io = Executors.newSingleThreadExecutor();
Handler main = new Handler(Looper.getMainLooper());

io.execute(() -> {
    db.insert(body);
    List<Note> fresh = db.queryAll();
    main.post(() -> adapter.submit(fresh));
});
```

### 3a. Query with a condition

```java
Cursor cursor = getReadableDatabase().query(
        TABLE,
        new String[]{"_id", "body"},
        "body LIKE ?",                 // WHERE
        new String[]{"%" + term + "%"}, // args, one per ?
        null, null,
        "_id DESC",                    // ORDER BY
        "50");                         // LIMIT
```

### 3b. Upsert — "the same day replaces the old row" (A05 pattern)

```java
public void saveOrReplace(String day, double bmi) {
    ContentValues values = new ContentValues();
    values.put("day", day);
    values.put("bmi", bmi);
    getWritableDatabase().insertWithOnConflict(
            "history", null, values, SQLiteDatabase.CONFLICT_REPLACE);
}
```

With a unique index on `day`:

```java
db.execSQL("CREATE TABLE history ("
        + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
        + "day TEXT NOT NULL UNIQUE, "
        + "bmi REAL NOT NULL)");
```

`CONFLICT_REPLACE` deletes the conflicting row and inserts the new one, so the `_id` changes. If the app must keep the id, use `CONFLICT_IGNORE` then `update`.

### 3c. Date-range query — "last 30 days"

```java
String since = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .format(new Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000));

Cursor cursor = db.query("history",
        new String[]{"_id", "day", "bmi"},
        "day >= ?", new String[]{since},
        null, null, "day ASC");
```

## 4. Room (only when the paper names it)

Add to `app/build.gradle`:

```groovy
    implementation 'androidx.room:room-runtime:2.4.3'
    annotationProcessor 'androidx.room:room-compiler:2.4.3'
```

`data/Note.java` — the entity

```java
package com.example.lab.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String body;

    public Note(String body) {
        this.body = body;
    }
}
```

`data/NoteDao.java`

```java
package com.example.lab.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NoteDao {
    @Insert
    long insert(Note note);

    @Query("SELECT * FROM notes ORDER BY id DESC")
    List<Note> queryAll();

    @Delete
    void delete(Note note);
}
```

`data/AppDatabase.java`

```java
package com.example.lab.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Note.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;

    public abstract NoteDao noteDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "app.db").build();
                }
            }
        }
        return instance;
    }
}
```

Usage: `AppDatabase.get(this).noteDao().insert(new Note(body));` — still off the UI thread.

<details><summary>Why Room is usually the wrong choice in a timed test</summary>
It adds an annotation processor, a sync, and three files. Room's advantage is compile-checked queries. If the paper does not say "Room", plain `SQLiteOpenHelper` is fewer moving parts and no build risk.
</details>

## 5. External files and media

App-private external (no permission, disappears on uninstall):

```java
File dir = getExternalFilesDir(null);
File file = new File(dir, "note.txt");
```

Public media on Android 10+ requires `MediaStore`, and on API 33+ the `READ_MEDIA_*` permissions. Do not start here unless the paper explicitly says "gallery" or "public storage".

## 6. Which to save: a checklist

- Save on **valid** input only, after validation passes.
- Restore in `onCreate`, before the user can interact.
- Restore UI text from the store in `onCreate`, not in `onResume`, unless the screen must refresh when returning from another Activity.
- If the value is also shown in a list, saving means "insert row + reload list", not "update a TextView".
- Rotation is not a reason to use storage — use `onSaveInstanceState` for that ([11](11-lifecycle-state.md)).

## Traps

- Table or column name mismatch → `SQLiteException: no such column`.
- Forgetting `cursor.close()` leaks a cursor per load.
- `getColumnIndexOrThrow` with a name not in the projection.
- Preferences returning the default because the key string differs by a character.
- Writing to storage on the main thread: fine for one small write, not for a list of rows.
- `MODE_APPEND` alone overwrites; it must be OR-ed with `MODE_PRIVATE`.

---

Next: [04 — RecyclerView](04-recyclerview-list.md) · [06 — Threads](06-threading-handler-executor.md) · [FIND](FIND.md)


---

<!-- 13-errors-debugging.md -->

# 13 — Error cookbook: message → cause → fix

**Open this the moment something goes red.** In a three-hour build, ten of these account for almost all lost time.

---

## Build / Gradle

| Message | Cause | Fix |
|---|---|---|
| `Cannot resolve symbol 'R'` | XML error, or a missing/invalid id, or the resource file failed to compile | Open the **Build** tab, find the first XML error. Fix the XML, then **Build → Clean Project** and rebuild |
| `error: resource android:attr/lStar not found` | Old `appcompat`/`core` against a newer SDK | Raise the AndroidX versions in `app/build.gradle`, sync |
| `Plugin [id: 'com.android.application'] was not found` | Wrong repository in `settings.gradle` | Keep `google()` and `mavenCentral()` in both blocks |
| `Minimum supported Gradle version is X` | AGP and Gradle wrapper mismatch | Use the wrapper the wizard generated; do not upgrade mid-exam |
| `Unsupported class file major version` | Wrong JDK | File → Settings → Build → Gradle → **Gradle JDK 11** |
| `Duplicate class ...` | Two libraries provide the same class | Remove one dependency; `implementation` not `api` where possible |
| `Manifest merger failed` / `android:exported needs to be explicitly specified` | API 31+ requires `exported` | Add `android:exported="true"` to the launcher, `false` to the rest |
| `Execution failed for task ':app:mergeDebugResources'` | Bad XML in `res/` | The message names the file and line; fix that file |
| `AAPT: error: resource drawable/x not found` | Referenced a file that is not in `res/drawable` | Create it or fix the reference; file names are lowercase, no dashes |
| `Gradle sync failed: Could not find method implementation()` | Pasted a dependency into the wrong `build.gradle` | Dependencies go in `app/build.gradle`, inside `dependencies { }` |

## Java

| Message | Cause | Fix |
|---|---|---|
| `cannot find symbol: class RecyclerView` | Dependency missing, or no import | Add `androidx.recyclerview:recyclerview`, then `Alt+Enter` on the type |
| `incompatible types: Object cannot be converted to ...` | Raw type or a cast missing | Give the generic type: `List<Note>`, `Adapter<VH>` |
| `non-static variable ... cannot be referenced from a static context` | `static` method touching an Activity field | Remove `static`, or pass the value as a parameter |
| `variable ... is accessed from within inner class; needs to be final or effectively final` | Lambda captures a reassigned local | Copy to a new `final` local before the lambda |
| `missing return statement` | A branch does not return | Return in every path |
| `method does not override ...` | Wrong signature | `@Override` is telling you the name or parameters differ |

## Runtime

| Logcat | Cause | Fix |
|---|---|---|
| `NullPointerException` at `setText` | `findViewById` returned null — wrong id, wrong layout, or `setContentView` after it | Check the id exists in **this** layout and `setContentView` runs first |
| `NullPointerException` in `onBindViewHolder` | Row layout lacks the id | Add `@+id/row_text` to the row XML |
| `Resources$NotFoundException` | Layout/drawable/string missing or misspelled | Check the `R.` reference and the file |
| `ClassCastException` | Wrong widget type for the id | `findViewById` must match the XML tag |
| `IllegalStateException: Could not find method ...` | A layout `android:onClick` names a method that is missing or has the wrong signature | Remove `android:onClick`, use `setOnClickListener`, or add `public void name(View v)` |
| `IllegalStateException: Fragment ... not attached` | Used `getContext()` too early | Move the call into `onViewCreated`/`onCreateView` |
| `IllegalStateException: Can not perform this action after onSaveInstanceState` | Fragment transaction after the Activity was saved | Use `commitAllowingStateLoss()` or move it earlier |
| `android.view.InflateException` | Bad layout: wrong class name, missing attribute, a `View` with a constructor that needs `Context` | The stack trace names the layout line |
| `Activity ... has leaked window` | Dialog/Toast shown after the Activity finished | Check `isFinishing()` before showing |
| `Only the original thread that created a view hierarchy can touch its views` | UI touched from a background thread | Post to `Handler(Looper.getMainLooper())` or `runOnUiThread` |
| `NetworkOnMainThreadException` | HTTP on the UI thread | Move it into an `Executor` |
| `Permission denied (missing INTERNET permission?)` | Permission missing | `<uses-permission android:name="android.permission.INTERNET" />` |
| `Cleartext HTTP traffic to ... not permitted` | HTTP on API 28+ | Use `https://`, or `android:usesCleartextTraffic="true"` only for a lab demo |
| `android.database.sqlite.SQLiteException: no such table` | `onCreate` never ran, or the name differs | Uninstall the app and run again; check the table name string |
| `no such column: x` | Column name mismatch | Use the exact name from `CREATE TABLE` |
| `Index -1 requested` | Cursor moved before `moveToFirst()` | Call `moveToFirst()` and check the boolean |
| `Cannot start service ... app is in background` | Background-start limit on API 26+ | Start it from a visible Activity |
| `MissingForegroundServiceTypeException` | Foreground service without a type on API 34+ | Avoid foreground services; use a background thread |
| `Cannot post notification` / nothing appears | No channel on API 26+, or `POST_NOTIFICATIONS` denied on API 33+ | Create the channel and request the permission |
| `Binary XML file line #N: Error inflating class <unknown>` | Custom view has no `(Context, AttributeSet)` constructor | Add both constructors, or use a standard view |

## Manifest / components

| Message | Cause | Fix |
|---|---|---|
| `Unable to instantiate activity ... ClassNotFoundException` | Activity not in the manifest, or wrong package in `android:name` | Add `<activity android:name=".SecondActivity" android:exported="false" />` |
| `Didn't find class "..." on path: DexPathList` | `applicationId`/namespace mismatch after a copy | Match the package and the manifest name |
| `App has stopped` with no useful line | Missing `super.onCreate` | Call `super.onCreate(savedInstanceState)` first |

## Debugging routine (do this, in order)

1. **Read the first `Caused by:`** — the last one in the chain is rarely the cause.
2. Note the **file and line**; open that line.
3. Reproduce with a **breakpoint** on that line (click the gutter, run **Debug**).
4. If it is layout-related, open **Layout Inspector** or temporarily replace the layout with a single `TextView` to isolate it.
5. Logcat filter: type `package:mine` in the search box, level **Error**.
6. If the app will not build, **Build → Clean Project → Rebuild** once, then read the first error only.

## Ten-minute rule

If a feature is still broken after ten minutes:

- Comment out the failing block, confirm the rest still runs, and keep building.
- Replace the mechanism only where the paper does not name it (a `ListView` instead of a broken RecyclerView is a partial answer; a broken RecyclerView is no answer).
- Never leave the project in a non-building state at the end.

---

Next: [14 — Requirement router](14-requirement-router.md) · [FIND](FIND.md)


---

<!-- 14-requirement-router.md -->

# 14 — Requirement router: paper sentence → pattern

**Read the whole paper first, underline the requirement verbs, then come here.** Left column is the wording you are likely to see; right column is what to build and where the code is.

## Screens and navigation

| Paper says | Build | Page |
|---|---|---|
| "The app has two screens" / "a detail screen" | Second Activity + explicit Intent | [03](03-activity-intent-navigation.md) |
| "Show the result on a new screen" | `putExtra` + read with a null guard | [03](03-activity-intent-navigation.md) |
| "Return to the first screen" / "Back keeps the data" | `finish()`, or reload in `onResume` | [03](03-activity-intent-navigation.md) |
| "The second screen can add an item to the first" | `registerForActivityResult` + reload from the store | [03](03-activity-intent-navigation.md) |
| "The screen must survive rotation" | `onSaveInstanceState` / restore | [11](11-lifecycle-state.md) |
| "Tabs" / "split screen" | Two fragments or a `ViewPager2` | [09](09-fragments.md) |

## Input and validation

| Paper says | Build | Page |
|---|---|---|
| "The user enters …" | `EditText` with the right `inputType` | [02](02-ui-layouts-widgets.md) |
| "Validate the input" | empty → parse → range → NaN guards, then Toast | [02](02-ui-layouts-widgets.md) |
| "Show an error message" | `Toast` (quick) or `setError` on the field | [02](02-ui-layouts-widgets.md) |
| "Ask before deleting" | `AlertDialog` with positive/negative | [08](08-dialogs-menus-notification.md) |
| "Choose from a list" | `Spinner` + `android:entries` | [02](02-ui-layouts-widgets.md) |
| "Choose one of two/three" | `RadioGroup` + `RadioButton` | [02](02-ui-layouts-widgets.md) |
| "Multiple selections" | `CheckBox` per option | [02](02-ui-layouts-widgets.md) |
| "Pick a date / time" | `DatePickerDialog` / `TimePickerDialog` | [08](08-dialogs-menus-notification.md) |
| "A slider / rating" | `SeekBar` / `RatingBar` | [02](02-ui-layouts-widgets.md) |

## Lists

| Paper says | Build | Page |
|---|---|---|
| "Display a list of …" | RecyclerView + adapter + row | [04](04-recyclerview-list.md) |
| "Each row shows several fields" | Row layout with several ids, bound in `onBind` | [04](04-recyclerview-list.md) |
| "Tap a row to …" | `setOnClickListener` in `onBind` | [04](04-recyclerview-list.md) |
| "Long-press to delete" | `setOnLongClickListener` + confirm dialog + DB delete | [04](04-recyclerview-list.md) |
| "Empty list message" | `TextView` over the RecyclerView, toggled by `getItemCount()` | [04](04-recyclerview-list.md) |
| "Grid" | `GridLayoutManager(this, 2)` | [04](04-recyclerview-list.md) |
| "Two kinds of row" | `getItemViewType` + two holders | [04](04-recyclerview-list.md) |

## Persistence

| Paper says | Build | Page |
|---|---|---|
| "Remember the last …" | SharedPreferences | [05](05-storage-sqlite-preferences-files.md) |
| "Save the entries so they survive restart" | SQLite table + list reload | [05](05-storage-sqlite-preferences-files.md) |
| "Edit an existing entry" | `UPDATE ... WHERE _id = ?` | [05](05-storage-sqlite-preferences-files.md) |
| "The same day replaces the old value" | `CONFLICT_REPLACE` + unique column | [05](05-storage-sqlite-preferences-files.md) |
| "Show the last 30 days" | date-range `WHERE` | [05](05-storage-sqlite-preferences-files.md) |
| "Export to a file" / "read a text file" | `openFileOutput` / `openFileInput` | [05](05-storage-sqlite-preferences-files.md) |
| "Use Room" | entity + DAO + database | [05](05-storage-sqlite-preferences-files.md) |

## Background and network

| Paper says | Build | Page |
|---|---|---|
| "Loading must not freeze the UI" | Executor + Handler | [06](06-threading-handler-executor.md) |
| "Fetch data from the internet" | `HttpURLConnection` GET in an Executor | [07](07-network-http-json.md) |
| "Parse the JSON" | `JSONObject` / `JSONArray` | [07](07-network-http-json.md) |
| "Send data to a server" | POST with a JSON body | [07](07-network-http-json.md) |
| "Handle no connection" | try/catch + offline message + default data | [07](07-network-http-json.md) |
| "Run something when the app is closed" | Service (note the background limits) | [10](10-services-broadcast.md) |
| "React to a system event" | `BroadcastReceiver` | [10](10-services-broadcast.md) |
| "Remind the user" | Notification + channel | [08](08-dialogs-menus-notification.md) |

## Everything else

| Paper says | Build | Page |
|---|---|---|
| "Add a menu" | options menu XML + `onCreateOptionsMenu` | [08](08-dialogs-menus-notification.md) |
| "Navigation drawer" | `DrawerLayout` + `NavigationView` | [08](08-dialogs-menus-notification.md) |
| "Use MVP / MVVM / ViewModel" | Contract + Presenter, or ViewModel + LiveData | [12](12-architecture.md) |
| "Switch language" | `values-zh/strings.xml` + locale | [02](02-ui-layouts-widgets.md) |
| "Support landscape" | `res/layout-land/` | [02](02-ui-layouts-widgets.md) |
| "Save and restore state" | `onSaveInstanceState` | [11](11-lifecycle-state.md) |
| "Unit-test the calculation" | pure static method + JUnit in `src/test` | [16](16-imports-api-shortcuts.md) |
| "Explain your design" | one paragraph: screens → data → storage → threading | [12](12-architecture.md) |

## Decision order when the paper is vague

1. **How many screens?** One Activity unless the paper says otherwise; a second is cheap.
2. **What data enters?** Every field is a validation site.
3. **Where does it go?** In-memory if the paper never says "save"; otherwise storage.
4. **Does a list appear?** RecyclerView, even for three rows.
5. **Does anything load or compute slowly?** Executor, always.
6. **What are the marked features?** Build those first; polish last.

## Phrase → package shortcut

| Word in the paper | Class |
|---|---|
| "record", "entry", "item" | your model class |
| "list", "history", "results" | `RecyclerView` |
| "save", "store", "remember" | `SharedPreferences` or `SQLiteOpenHelper` |
| "delete", "remove" | `DELETE` + confirm dialog |
| "search", "filter" | `LIKE` query or `List` filter |
| "refresh", "reload" | query again, then `submit(...)` |
| "validate" | empty + parse + range |
| "load", "fetch", "download" | `Executor` + HTTP |
| "show a message" | `Toast` |
| "confirm" | `AlertDialog` |

---

Next: [15 — Walkthroughs](15-walkthroughs.md) · [FIND](FIND.md)


---

<!-- 15-walkthroughs.md -->

# 15 — Two complete walkthroughs

Two apps that cover the shapes a paper is likely to use. The first is the smallest complete app worth building (form → result). The second is the full one (form → validation → storage → list).

Both are assembled from the `solved/` project in this repo, which compiles.

Package: `com.example.lab`. Replace it.

---

## Walkthrough A — Split Bill (60–90 minutes, must-tier)

**Requirements it satisfies:** two screens, numeric input, validation, calculation, result passed to a second screen, Back returns.

### A1. `MainActivity` — the form

`res/layout/activity_form.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/bill"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Bill amount"
        android:inputType="numberDecimal" />

    <EditText
        android:id="@+id/people"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="People"
        android:inputType="number" />

    <EditText
        android:id="@+id/tip"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Tip %"
        android:inputType="numberDecimal" />

    <Button
        android:id="@+id/calculate"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Calculate" />

    <TextView
        android:id="@+id/output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:textSize="20sp" />
</LinearLayout>
```

`MainActivity.java`

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText bill;
    private EditText people;
    private EditText tip;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        bill = findViewById(R.id.bill);
        people = findViewById(R.id.people);
        tip = findViewById(R.id.tip);
        output = findViewById(R.id.output);

        findViewById(R.id.calculate).setOnClickListener(v -> calculateAndShow());
    }

    private void calculateAndShow() {
        String billText = bill.getText().toString().trim();
        String peopleText = people.getText().toString().trim();
        String tipText = tip.getText().toString().trim();

        if (billText.isEmpty() || peopleText.isEmpty() || tipText.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double billValue;
        int peopleCount;
        double tipPercent;
        try {
            billValue = Double.parseDouble(billText);
            peopleCount = Integer.parseInt(peopleText);
            tipPercent = Double.parseDouble(tipText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Numbers only", Toast.LENGTH_SHORT).show();
            return;
        }

        if (peopleCount <= 0 || billValue < 0 || tipPercent < 0
                || Double.isNaN(billValue) || Double.isInfinite(billValue)
                || Double.isNaN(tipPercent) || Double.isInfinite(tipPercent)) {
            Toast.makeText(this, "Use positive values", Toast.LENGTH_SHORT).show();
            return;
        }

        double tipAmount = billValue * tipPercent / 100.0;
        double total = billValue + tipAmount;
        double perPerson = total / peopleCount;
        String summary = String.format(Locale.US,
                "Tip: %.2f\nTotal: %.2f\nPer person: %.2f",
                tipAmount, total, perPerson);

        output.setText(summary);

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("result", summary);
        startActivity(intent);
    }
}
```

### A2. `ResultActivity` — the second screen

`res/layout/activity_result.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/result"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="24sp" />
</LinearLayout>
```

`ResultActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        String result = getIntent().getStringExtra("result");
        TextView view = findViewById(R.id.result);
        view.setText(result == null ? "No result" : result);
    }
}
```

### A3. Manifest entries

```xml
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".ResultActivity"
            android:exported="false" />
```

### A4. Check it

1. Run → enter 100 / 4 / 10 → Calculate → "Per person: 27.50".
2. Press Back → the form still has its values (the Activity was not destroyed).
3. Empty field → Toast, no crash.
4. Letters in the bill field → "Numbers only", no crash.
5. People = 0 → "Use positive values".

---

## Walkthrough B — Notes with storage (the full shape, ~2.5–3 hours)

**Requirements it satisfies:** form → validation → save → list → delete → data survives restart. This is the A05 pattern and the most likely full paper.

All files are already complete in this repo:

| File | Where |
|---|---|
| `data/Note.java` | [05 §3](05-storage-sqlite-preferences-files.md) |
| `data/NoteDb.java` | [05 §3](05-storage-sqlite-preferences-files.md) |
| `NoteAdapter.java` | [04 §5](04-recyclerview-list.md) |
| `ListActivity.java` | [04 §6](04-recyclerview-list.md) |
| `item_row.xml` | [04 §3](04-recyclerview-list.md) |
| `activity_list.xml` | [04 §7](04-recyclerview-list.md) |

### B1. The data path

```text
EditText -> validate -> db.insert(body)
                            |
                            v
                     db.queryAll()  (executor)
                            |
                            v
                 adapter.submit(list)  (main thread)
                            |
                            v
                    RecyclerView row
```

### B2. The add screen

Reuse the form layout from Walkthrough A. Replace the calculation with:

```java
private void save() {
    String body = input.getText().toString().trim();
    if (body.isEmpty()) {
        Toast.makeText(this, "Enter a note", Toast.LENGTH_SHORT).show();
        return;
    }
    io.execute(() -> {
        db.insert(body);
        main.post(() -> {
            input.setText("");
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        });
    });
}
```

### B3. Two screens, one store

The list screen owns the query; the add screen only inserts. That means returning from add must refresh the list:

```java
@Override
protected void onResume() {
    super.onResume();
    reload();
}
```

`onResume` is the cheap fix. `registerForActivityResult` is the clean one; `onResume` is the one that fits in a timed build.

### B4. What the marker checks without reading every line

- Empty input does not crash.
- A saved note appears immediately.
- Killing and reopening the app still shows the notes.
- Deleting asks first, then removes the row.
- Rotating does not lose the typed text.

### B5. Rotate check

```java
@Override
protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putString("draft", input.getText().toString());
}

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_form);
    input = findViewById(R.id.input);
    if (savedInstanceState != null) {
        input.setText(savedInstanceState.getString("draft", ""));
    }
}
```

---

## Timed mock prompt (use only if you have spare time tonight)

Build, from an empty project, in 90 minutes:

> A plant watering log. Add a plant with a name, the date it was last watered, and a watering interval in days. Validate that the interval is a positive whole number. Show all plants in a list with the name, the last-watered date and whether it is due today. Save the plants so they survive closing the app. Add a **Water now** button that updates that plant's date and saves it.

Self-check:

- [ ] Runs from a cold start
- [ ] Empty/invalid input handled
- [ ] List shows all rows
- [ ] Data survives app restart
- [ ] Update works and the list reflects it
- [ ] Rotation does not lose the draft
- [ ] Build is clean at the end

---

Next: [13 — Errors](13-errors-debugging.md) · [14 — Router](14-requirement-router.md) · [FIND](FIND.md)


---

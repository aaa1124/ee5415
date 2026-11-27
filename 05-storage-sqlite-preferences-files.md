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

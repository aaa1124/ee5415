# Lesson 04 — SQLite

**Goal:** replace the hardcoded list with rows stored in SQLite, reload them after a
restart, and delete a row by `_id`.
**Time:** 30–45 minutes.
**You need:** Lesson 02 (RecyclerView) and Lesson 03 (preferences is optional).

Files:

- `app/src/main/java/com/example/lab/data/Note.java` (create)
- `app/src/main/java/com/example/lab/data/NoteDb.java` (replace the stub)
- `app/src/main/java/com/example/lab/NoteAdapter.java` (create)
- `app/src/main/java/com/example/lab/ListActivity.java` (replace)

## 1. What you are building

```text
Add button
   |
   v
NoteDb.insert()  ->  SQLite file  ->  NoteDb.all()  ->  NoteAdapter  ->  RecyclerView
```

The database work runs on a worker executor; the adapter is updated on the main thread.

## 2. Create the row type

`app/src/main/java/com/example/lab/data/Note.java`:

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

The `id` is the database `_id`. Keep it even though the list only displays `body`;
you need it to delete or update the right row.

## 3. Replace `NoteDb.java`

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
    public NoteDb(Context context) {
        super(context, "notes.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE notes ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "body TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No migration for this lesson.
    }

    public long insert(String body) {
        ContentValues values = new ContentValues();
        values.put("body", body);
        return getWritableDatabase().insert("notes", null, values);
    }

    public List<Note> all() {
        List<Note> notes = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                "notes", new String[]{"_id", "body"},
                null, null, null, null, "_id DESC")) {
            while (c.moveToNext()) {
                notes.add(new Note(c.getLong(0), c.getString(1)));
            }
        }
        return notes;
    }

    public void delete(long id) {
        getWritableDatabase().delete("notes", "_id = ?",
                new String[]{String.valueOf(id)});
    }
}
```

A no-op `onUpgrade` is safe only while the schema version never changes. If you change
the table, bump the version and add a migration, or uninstall/reinstall the app.

## 4. Create `NoteAdapter.java`

```java
package com.example.lab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.VH> {
    private final List<Note> notes;

    public NoteAdapter(List<Note> notes) {
        this.notes = notes;
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView text;

        VH(View row) {
            super(row);
            text = row.findViewById(R.id.row_text);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new VH(row);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.text.setText(notes.get(position).body);
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }
}
```

## 5. Replace `ListActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;
import com.example.lab.data.NoteDb;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Note> notes = new ArrayList<>();

    private NoteAdapter adapter;
    private NoteDb db;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        db = new NoteDb(this);
        empty = findViewById(R.id.empty);

        RecyclerView list = findViewById(R.id.list);
        adapter = new NoteAdapter(notes);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.add_sample).setOnClickListener(v -> addNote());
        loadNotes();
    }

    private void addNote() {
        String body = "Note " + System.currentTimeMillis();
        io.execute(() -> {
            db.insert(body);
            loadNotesOnWorker();
        });
    }

    private void loadNotes() {
        io.execute(this::loadNotesOnWorker);
    }

    private void loadNotesOnWorker() {
        List<Note> loaded = db.all();
        main.post(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            notes.clear();
            notes.addAll(loaded);
            adapter.notifyDataSetChanged();
            empty.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    protected void onDestroy() {
        io.shutdownNow();
        main.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
```

## 6. Run checkpoint

1. Tap **Add sample item** three times; three rows appear, newest first.
2. Rotate; the rows stay.
3. Close the app and reopen it; the rows are still there.
4. Check that the UI does not freeze while the DB work runs.

## 7. What just happened

- `SQLiteOpenHelper` creates the database file on first use; `onCreate` runs once.
- `ContentValues` maps column names to values; `insert` returns the new row id, or `-1`.
- `query` returns a `Cursor`; you must move through it and close it.
- `_id` is the identity. Deleting by `body` would delete duplicates; delete by `_id`.
- The executor keeps DB work off the main thread; `Handler` posts the result back.
- `onDestroy` shuts down the executor and clears pending callbacks.

## 8. Common errors

| Symptom | Cause |
|---|---|
| `no such table: notes` | `onCreate` SQL missing or table name mismatch |
| `no such column` | Column name mismatch between SQL and `ContentValues`/query |
| List never updates | Forgot `notifyDataSetChanged()` or posted to the wrong thread |
| App freezes | DB work on the main thread |
| Cursor leak warning | Cursor not closed; use try-with-resources |
| Delete removes the wrong row | Deleting by `body` instead of `_id` |
| Duplicate rows after reinstall | Old DB file; uninstall or bump the version |

## 9. Your turn

- Add a long-press delete: expose `NoteDb.delete(note.id)` and call it from the
  adapter’s row long-click, then reload.
- Add a “Clear all” button with `db.getWritableDatabase().delete("notes", null, null)`.
- Stretch: add an `update` method and edit a row’s body. Now it is full CRUD.

The guide’s §5.3 has the compact reference; do not put DB work back on the main thread.

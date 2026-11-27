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

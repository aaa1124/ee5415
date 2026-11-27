# Lesson 02 — RecyclerView

**Goal:** display a list of strings in a `RecyclerView`, add an item, and refresh the list.
**Time:** 25–35 minutes.
**You need:** Lesson 01 (or a working project) and the lab open.

Files:

- `app/src/main/res/layout/activity_list.xml` (already has `RecyclerView` id `list`)
- `app/src/main/res/layout/item_row.xml` (you create)
- `app/src/main/java/com/example/lab/RowAdapter.java` (you create)
- `app/src/main/java/com/example/lab/ListActivity.java` (replace the starter)

## 1. What you are building

```text
List<String> items
      |
      v
RowAdapter  ->  ViewHolder  ->  item_row.xml
      |
      v
RecyclerView (LinearLayoutManager)
```

`RecyclerView` recycles rows that scroll off screen. The adapter creates a row view
(`onCreateViewHolder`) and fills it with data (`onBindViewHolder`).

## 2. Create the row layout

Create `app/src/main/res/layout/item_row.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/row_text"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:padding="16dp"
    android:textSize="18sp" />
```

One row is one `TextView` for this lesson. A real row can be a `LinearLayout` with
several views; the adapter pattern is the same.

## 3. Create `RowAdapter.java`

```java
package com.example.lab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RowAdapter extends RecyclerView.Adapter<RowAdapter.VH> {
    private final List<String> data;

    public RowAdapter(List<String> data) {
        this.data = data;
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
        holder.text.setText(data.get(position));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }
}
```

The three required methods:

- `onCreateViewHolder` inflates one row and wraps it in a `ViewHolder`.
- `onBindViewHolder` fills a recycled row with the item at `position`.
- `getItemCount` tells the list how many rows exist.

## 4. Replace `ListActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ListActivity extends AppCompatActivity {
    private final List<String> items = new ArrayList<>(Arrays.asList(
            "Sample one", "Sample two", "Sample three"));
    private RowAdapter adapter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        empty = findViewById(R.id.empty);
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        RecyclerView list = findViewById(R.id.list);
        adapter = new RowAdapter(items);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.add_sample).setOnClickListener(v -> {
            items.add("Sample " + (items.size() + 1));
            adapter.notifyDataSetChanged();
            empty.setVisibility(View.GONE);
        });
    }
}
```

## 5. Run checkpoint

- The list shows “Sample one”, “Sample two”, “Sample three”.
- “Add sample item” adds a fourth row.
- The list scrolls if you add several items.
- There is no blank screen and no “No items yet” overlay.

## 6. What just happened

- `LinearLayoutManager` decides vertical list placement; without it the list is blank.
- `inflate(R.layout.item_row, parent, false)` creates the row with the parent’s
  layout parameters but does **not** attach it. `true` would attach it and return the
  parent, which is wrong here.
- `ViewHolder` caches the `TextView` lookup, so scrolling does not call
  `findViewById` for every row.
- `getItemCount` must match the data size; if it returns 0, nothing shows.
- `notifyDataSetChanged()` tells the adapter the data changed. It is fine for this
  lesson; `ListAdapter`/`DiffUtil` is the next step but not required now.

## 7. Common errors

| Symptom | Cause |
|---|---|
| Blank list | No `LayoutManager` |
| Blank list | `getItemCount` returns 0 |
| Crash on scroll | Inflated with `parent, true` or returned the wrong view |
| Old values after adding | Forgot `notifyDataSetChanged()` |
| “No items yet” over the list | Forgot to hide the `empty` view |
| `Cannot resolve symbol RecyclerView` | Dependency/sync; it is already in `app/build.gradle` |

## 8. Your turn

- Add a click listener to a row and show the row text in a `Toast`.
- Change the sample data to numbers and show `"Item " + position`.
- Stretch: replace the plain adapter with `ListAdapter` + `DiffUtil` after you have
  the basic version working. The guide’s §5.1 has the shape.

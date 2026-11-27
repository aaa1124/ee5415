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

# Lesson 01 — Form → Result

**Goal:** enter bill/people/tip, validate, compute the split, open a second screen with an Intent extra, and show the summary.
**Time:** 30–40 minutes.
**You need:** Lesson 00 (or a working project) and the lab open.

Files:

- `app/src/main/java/com/example/lab/FormActivity.java`
- `app/src/main/res/layout/activity_form.xml`
- `ResultActivity.java` and `activity_result.xml` (you create them)

## 1. What you are building

```text
FormActivity (bill, people, tip, Calculate)
        |
        | Intent + putExtra("result", summary)
        v
ResultActivity (TextView shows the summary)
```

The concepts: `findViewById` gets a view by its XML id; a listener runs code on a tap; an `Intent` starts another Activity; `putExtra`/`getStringExtra` pass data.

## 2. Check the layout ids

Open `activity_form.xml`. The ids are:

`bill`, `people`, `tip`, `calculate`, `output`.

The layout is already there. You do not need to change it for the basic lesson.

## 3. Replace `FormActivity.java`

The starter shows a TODO toast. Replace the file with this and read it once before running:

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class FormActivity extends AppCompatActivity {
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

## 4. Create `ResultActivity`

1. Right-click `com.example.lab` → **New → Activity → Empty Views Activity**.
2. Name it `ResultActivity`, finish.
3. Replace `activity_result.xml` with:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="24dp">

    <TextView
        android:id="@+id/result"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="22sp" />
</LinearLayout>
```

4. Replace `ResultActivity.java`:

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

The wizard adds this to `AndroidManifest.xml`:

```xml
<activity
    android:name=".ResultActivity"
    android:exported="false" />
```

If you wrote the class by hand, add that line yourself. Without it, `startActivity` throws `ActivityNotFoundException`.

## 5. Run checkpoint

Enter **100**, **4**, **10**:

- Tip **10.00**
- Total **110.00**
- Per person **27.50**

Then test:

- Empty field → “Fill all fields”, no crash.
- Text → “Numbers only”, no crash.
- 0 people → “Use positive values”.
- Back from the result → the form still has its values.

Why Back keeps the values: `ResultActivity` is pushed onto the task back stack; `FormActivity` is stopped, not destroyed. Back finishes the result and resumes the **same** form instance. If the system killed it, you need saved state/preferences — that is Lesson 03.

## 6. What just happened

- `setContentView` inflates the XML.
- `findViewById` returns the view with that id; the field keeps a reference.
- The lambda is the click callback.
- `Double.parseDouble`/`Integer.parseInt` convert text to numbers; both throw `NumberFormatException` on bad input.
- `Double.isNaN`/`isInfinite` reject values such as `NaN` and `Infinity`; the course targets API 21, so use these rather than `Double.isFinite`.
- `String.format(Locale.US, ...)` keeps a dot decimal separator.
- `new Intent(this, ResultActivity.class)` is an **explicit** Intent: it names the target.
- `putExtra("result", summary)` stores a string; `getStringExtra("result")` reads it.
- `startActivity` pushes the result screen; `activity_result.xml` must contain `@+id/result`.

## 7. Common errors

| Symptom | Cause |
|---|---|
| `findViewById` returns null / NPE | Wrong id, or called before `setContentView` |
| `ActivityNotFoundException` | `ResultActivity` is missing from the manifest |
| `NumberFormatException` | Empty or non-numeric input parsed before validation |
| Result screen blank | Key mismatch (`"result"`) or a null extra |
| `Cannot resolve symbol R` | Sync/build failed; check the package and ids |
| Decimal comma | `String.format` without `Locale.US` |

## 8. Your turn

Change the output to show only the per-person amount, then add a “tip percentage must be ≤ 100” check.
Do not copy the lesson into D2; type each change yourself.

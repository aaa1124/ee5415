# Lesson 09 — Widgets, files, landscape, locale

**Goal:** read a Spinner/RadioGroup/CheckBox, save and load an internal file, add a
landscape layout, and see localized strings.
**Time:** 30–40 minutes.
**You need:** a working app; the D10 layout and `values-zh` are already in the lab.

File: `app/src/main/java/com/example/lab/breadth/BreadthActivity.java`

## 1. Read the widgets

Replace the three TODO listeners with:

```java
Spinner spinner = findViewById(R.id.breadth_spinner);
RadioGroup group = findViewById(R.id.breadth_radio_group);
CheckBox check = findViewById(R.id.breadth_check);
EditText note = findViewById(R.id.breadth_note);
TextView status = findViewById(R.id.breadth_status);

findViewById(R.id.breadth_show).setOnClickListener(v -> {
    int checked = group.getCheckedRadioButtonId();
    String radio = checked == -1
            ? "none"
            : ((RadioButton) findViewById(checked)).getText().toString();
    status.setText("Spinner: " + spinner.getSelectedItem()
            + "\nRadio: " + radio
            + "\nCheck: " + check.isChecked());
});
```

Imports:

```java
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
```

`getCheckedRadioButtonId()` returns `-1` when nothing is selected. A RadioGroup
guarantees at most one selection, but not one selection.

## 2. Save and load a file

```java
findViewById(R.id.breadth_save).setOnClickListener(v -> {
    try (FileOutputStream out = openFileOutput("note.txt", MODE_PRIVATE)) {
        out.write(note.getText().toString().getBytes(StandardCharsets.UTF_8));
        status.setText("Saved");
    } catch (IOException e) {
        status.setText("Save failed: " + e.getMessage());
    }
});

findViewById(R.id.breadth_load).setOnClickListener(v -> {
    try (FileInputStream in = openFileInput("note.txt")) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[1024];
        int n;
        while ((n = in.read(chunk)) != -1) {
            buffer.write(chunk, 0, n);
        }
        note.setText(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
        status.setText("Loaded");
    } catch (FileNotFoundException e) {
        status.setText("No file yet");
    } catch (IOException e) {
        status.setText("Load failed: " + e.getMessage());
    }
});
```

Imports:

```java
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
```

`openFileOutput("note.txt", MODE_PRIVATE)` writes to the app-private
`/data/data/<package>/files/` directory. No permission is needed. This is **internal**
storage; external app-private files use `getExternalFilesDir()`, and public media uses
`MediaStore` with permissions.

## 3. Landscape

Create `app/src/main/res/layout-land/activity_breadth.xml`.

The safe method: copy `activity_breadth.xml` into the `layout-land` folder and keep
**every id** (`breadth_spinner`, `breadth_radio_group`, `breadth_radio_a`,
`breadth_radio_b`, `breadth_check`, `breadth_note`, `breadth_show`, `breadth_save`,
`breadth_load`, `breadth_status`). Then rearrange the views into a two-column
horizontal layout. If an id is missing in one orientation, `findViewById` returns
`null` and the screen crashes when that view is used.

Rotate the emulator and check that both orientations show the same controls.

## 4. Locale

`res/values-zh/strings.xml` already translates the D10 strings. To see it:

1. Emulator Settings → System → Languages & input → Languages → add **中文（简体）**
   or **中文（繁體）**, and move it to the top.
2. Reopen the app; the D10 title/labels should be Chinese.
3. Change back to English to compare.

The OS selects the best matching `values-zh` resource; missing keys fall back to
`values/strings.xml`.

## 5. Run checkpoint

- Show values: Spinner, Radio, Check display correctly; select “Option B” and see it.
- Save a note, close the app, reopen, load it; the text returns.
- Rotate: the landscape layout works and all ids resolve.
- Switch the emulator to Chinese; the D10 labels change.

## 6. What just happened

- `Spinner.getSelectedItem()` returns the selected entry.
- `RadioGroup.getCheckedRadioButtonId()` returns the selected button’s id or `-1`.
- `CheckBox.isChecked()` is a boolean.
- `openFileOutput`/`openFileInput` are scoped to the app; `MODE_PRIVATE` is the normal mode.
- `FileNotFoundException` on first load is expected, not a crash.
- Resource qualifiers (`layout-land`, `values-zh`) let the same code use different
  resources per configuration.

## 7. Common errors

| Symptom | Cause |
|---|---|
| `NullPointerException` after rotation | An id exists in portrait but not in `layout-land` |
| Load crashes | `FileNotFoundException` not caught |
| File is empty | Forgot to flush/close; try-with-resources handles it |
| Chinese not shown | Locale not applied, or string missing from `values-zh` |
| Spinner empty | `android:entries` missing, or adapter not set |
| Radio value wrong | Reading the wrong id, or not checking `-1` |

## 8. Your turn

- Add a “Clear” button that deletes `note.txt` with `deleteFile("note.txt")`.
- Add a `RatingBar` or `DatePickerDialog` to the layout and read its value.
- Stretch: move the note to `getExternalFilesDir(null)` and compare the paths.

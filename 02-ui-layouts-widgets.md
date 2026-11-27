# 02 — UI layouts and widgets

**Package.** Every listing uses `com.example.lab`. Replace it with the package Android Studio generated (shown in `MainActivity.java` and as `namespace` in `app/build.gradle`).

**Assumed settings:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById` — no ViewBinding.

**How to use this page.** Each layout file listing is a complete replacement for `res/layout/activity_main.xml`. Each full Java listing is a complete replacement for `MainActivity.java`. Copy one section, run it, move on. No manifest edit is needed because `MainActivity` is already the launcher. Per-widget blocks are the exact XML element or Java lines to paste into an existing layout or the complete class; the full widget files are in [Widget playground](#widget-playground-complete-files).

**Ctrl+F:** linear layout · relative · frame · table · scrollview · constraint · textview · edittext · inputtype · button · imageview · checkbox · radiogroup · spinner · switch · seekbar · ratingbar · progressbar · calendarview · datepicker · validation · toast · snackbar · dp sp · 0dp · landscape · values-zh · shape · setimageresource · strings

## strings.xml (all keys used here)

`res/values/strings.xml` — copy this once. Every `@string/...` below resolves against it.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">UI Lab</string>

    <string name="hint_name">Your name</string>
    <string name="btn_hello">Say hello</string>
    <string name="msg_hello">Hello from the layout</string>
    <string name="msg_required">Required</string>

    <string name="label_email">Email</string>
    <string name="hint_email">name@example.com</string>
    <string name="btn_send">Send</string>

    <string name="label_overlay">Overlay label</string>
    <string name="cd_star">Star image</string>
    <string name="cd_heart">Heart image</string>

    <string name="col_item">Item</string>
    <string name="col_price">Price</string>

    <string name="body_scroll">Line 1: a ScrollView has exactly one direct child.\nLine 2: put a LinearLayout inside for a long column.\nLine 3: the child scrolls when it is taller than the screen.\nLine 4: add more lines to test scrolling.\nLine 5: the last line is reachable.</string>

    <string name="title_constraint">ConstraintLayout</string>
    <string name="btn_continue">Continue</string>

    <string name="title_widgets">Widgets</string>
    <string name="label_textview">A TextView shows text.</string>
    <string name="hint_age">Age</string>
    <string name="btn_read">Read all widgets</string>
    <string name="check_agree">I agree</string>
    <string name="radio_small">Small</string>
    <string name="radio_large">Large</string>
    <string name="switch_wifi">Wi-Fi</string>
    <string name="size_small">Small</string>
    <string name="size_medium">Medium</string>
    <string name="size_large">Large</string>

    <string name="hint_bill">Bill amount</string>
    <string name="hint_people">People</string>
    <string name="hint_tip">Tip %</string>
    <string name="btn_calculate">Calculate</string>
    <string name="msg_empty">Fill all fields</string>
    <string name="msg_bad_number">Numbers only</string>
    <string name="msg_positive">Use positive values</string>
    <string name="msg_saved">Saved</string>
    <string name="action_undo">UNDO</string>

    <string name="title_calendar">CalendarView</string>
    <string name="title_datepicker">DatePicker</string>

        <string name="hint_note">Note</string>
    <string name="btn_save_note">Save note</string>
    <string name="status_ready">Ready</string>

</resources>
```

**What to change:** keep `app_name`; rename or add keys, but never delete a key a layout still references.
**Check it works:** `strings.xml` has no red underline and the app builds after a layout edit.
**Traps:**
- Apostrophes must be escaped: `Don\'t`.
- The resource name must match the `name` attribute exactly.
- A key present only in `values-zh` does not exist for an English device.

<details><summary>Why</summary>

Strings live outside the layout so one XML serves every locale and a missing translation is visible.

</details>

## Drawables: shape and vector icons

### Shape drawable (rounded card)

`res/drawable/bg_card.xml` — a complete drawable.

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="12dp" />
    <stroke
        android:width="1dp"
        android:color="#BDBDBD" />
</shape>
```

Apply it with `android:background="@drawable/bg_card"`; the playground `output` below already uses it.

**What to change:** `solid` colour, `corners` radius, `stroke` width/colour.
**Check it works:** the TextView has a white rounded rectangle with a grey border and a shadow.
**Traps:**
- `android:background` on a `Button` replaces the theme's button shape; use a `TextView`/`LinearLayout` card, or `android:backgroundTint` for buttons.
- `elevation` needs a background to cast a shadow; it is API 21+.
- A shape's `<padding>` adds to the view's `android:padding`; prefer one of them.

<details><summary>Why</summary>

A shape drawable is resolution-independent XML: one file draws at any density.

</details>

### Vector drawables (ic_star, ic_heart)

`res/drawable/ic_star.xml` — a complete vector.

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFC107"
        android:pathData="M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z" />
</vector>
```

`res/drawable/ic_heart.xml` — a complete vector.

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#E91E63"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

**What to change:** `fillColor`, `viewportWidth`/`viewportHeight`, `width`/`height`.
**Check it works:** `@drawable/ic_star` previews as a yellow star in the layout editor.
**Traps:**
- `pathData` is a compact path string; a missing comma or letter breaks the build.
- Vector drawables are native on API 21+, so no extra library is needed.
- `android:width`/`height` is the intrinsic size; `ImageView` `scaleType` decides the drawn size.

<details><summary>Why</summary>

A vector is a path plus a viewport, rasterised at the requested size; one file replaces five PNG buckets.

</details>

## LinearLayout (vertical form)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/name"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="@string/hint_name"
        android:inputType="textPersonName"
        android:maxLines="1" />

    <Button
        android:id="@+id/say_hello"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/btn_hello" />

    <TextView
        android:id="@+id/output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/msg_hello"
        android:textSize="18sp" />
</LinearLayout>
```

`MainActivity.java` — complete file.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText name = findViewById(R.id.name);
        TextView output = findViewById(R.id.output);

        findViewById(R.id.say_hello).setOnClickListener(v -> {
            String text = name.getText().toString().trim();
            if (text.isEmpty()) {
                name.setError(getString(R.string.msg_required));
                return;
            }
            output.setText(getString(R.string.msg_hello) + ": " + text);
        });
    }
}
```

**What to change:** `orientation`, `padding`, the ids, and the `@string/...` labels.
**Check it works:** Run; type a name, tap **Say hello**, and the output line ends with the name.
**Traps:**
- `orientation` defaults to `horizontal`; a form needs `vertical`.
- `layout_weight` shares only the space left after fixed sizes; it is not a percentage.
- Margin is outside the view; padding is inside. Mixing them up shifts the wrong box.

<details><summary>Why</summary>

`LinearLayout` measures children along one axis; two or three levels are cheap, deep nesting is not.

</details>

## RelativeLayout (label and field)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp">

    <TextView
        android:id="@+id/label_email"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="@string/label_email"
        android:textSize="16sp" />

    <EditText
        android:id="@+id/email"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_below="@id/label_email"
        android:layout_marginTop="4dp"
        android:hint="@string/hint_email"
        android:inputType="textEmailAddress"
        android:maxLines="1" />

    <Button
        android:id="@+id/send"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_below="@id/email"
        android:layout_alignParentEnd="true"
        android:layout_marginTop="16dp"
        android:text="@string/btn_send" />
</RelativeLayout>
```

**What to change:** the `layout_below`/`layout_alignParentEnd` rules; ids referenced with `@id/...` must already be declared above.
**Check it works:** the field sits under the label, the button is under the field on the right edge.
**Traps:**
- A child with `layout_width="match_parent"` ignores `layout_toEndOf`; it still spans the parent and overlaps the label.
- Reference an id above with `@id/name`; `@+id/name` creates a second declaration.
- `layout_alignParentEnd` is API 17+; fine at `minSdk 21`.

<details><summary>Why</summary>

`RelativeLayout` positions each child against the parent or a sibling; the rules are order-sensitive.

</details>

## FrameLayout (stacked views)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:padding="16dp">

    <ImageView
        android:id="@+id/photo"
        android:layout_width="match_parent"
        android:layout_height="240dp"
        android:background="#EEEEEE"
        android:contentDescription="@string/cd_star"
        android:scaleType="centerInside"
        android:src="@drawable/ic_star" />

    <TextView
        android:id="@+id/overlay"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|start"
        android:layout_margin="12dp"
        android:background="#99000000"
        android:padding="8dp"
        android:text="@string/label_overlay"
        android:textColor="#FFFFFF" />

</FrameLayout>
```

**What to change:** `layout_gravity` on the overlay; the first child is the back layer.
**Check it works:** the label sits over the bottom-left corner of the image.
**Traps:**
- Children stack in document order; the last one is on top.
- `layout_gravity` positions the child inside the FrameLayout; `gravity` positions content inside the child.
- A `wrap_content` FrameLayout sizes itself to its largest child; `match_parent` fills the screen.

<details><summary>Why</summary>

`FrameLayout` stacks children at one origin; `layout_gravity` moves each one.

</details>

## TableLayout (rows and columns)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<TableLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp"
    android:stretchColumns="1">

    <TableRow>
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="@string/col_item"
            android:textStyle="bold" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="@string/col_price"
            android:textStyle="bold" />
    </TableRow>

    <TableRow>
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="Apple" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="1.20" />
    </TableRow>

    <TableRow>
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="Bread" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="2.50" />
    </TableRow>
</TableLayout>
```

**What to change:** `stretchColumns` (0-based column index), row cells, `padding`.
**Check it works:** two aligned columns; the price column absorbs the spare width.
**Traps:**
- Direct children of `TableLayout` should be `TableRow`; a bare view becomes a one-cell row.
- Column count is the widest row; a short row leaves empty cells.
- `stretchColumns` is a column index list, not a boolean.

<details><summary>Why</summary>

`TableLayout` aligns rows by their widest cell; for a real list use `RecyclerView`.

</details>

## ScrollView (one-child rule)

`res/layout/activity_main.xml` — complete file.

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
            android:id="@+id/body"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:lineSpacingExtra="8dp"
            android:text="@string/body_scroll"
            android:textSize="16sp" />
    </LinearLayout>
</ScrollView>
```

**What to change:** the inner `LinearLayout` content; keep exactly one direct child.
**Check it works:** shorten the emulator window or add lines; the text scrolls inside the page.
**Traps:**
- Two direct children fail at inflation: `ScrollView can host only one direct child`.
- A child with `match_parent` height fills the viewport and cannot scroll; use `wrap_content`.
- `ScrollView` scrolls vertically only; use `HorizontalScrollView` for width.

<details><summary>Why</summary>

`ScrollView` measures its one child unbounded, then shows a window onto it.

</details>

## ConstraintLayout (worked example)

`res/layout/activity_main.xml` — complete file. `app:` is the ConstraintLayout namespace.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp">

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="@string/title_constraint"
        android:textSize="24sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <EditText
        android:id="@+id/name"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:hint="@string/hint_name"
        android:inputType="textPersonName"
        android:maxLines="1"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/title" />

    <Button
        android:id="@+id/continue_button"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/btn_continue"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintHorizontal_bias="0.5"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/name" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

**What to change:** the anchors and `0dp` widths; every view needs at least one horizontal and one vertical constraint.
**Check it works:** title and field span the padded width; the button is centred under the field.
**Traps:**
- `0dp` means "match constraints", not zero: it needs both start and end (or top and bottom) anchors.
- A view with no vertical constraint jumps to the top-left (0,0).
- `layout_constraintHorizontal_bias` only matters when both sides are constrained.
- Missing `xmlns:app` makes every `app:` attribute fail to compile.

<details><summary>Why</summary>

Each `layout_constraint<Side>_to<Side>Of` pins an edge to an anchor. Two anchors plus `0dp` stretch; bias slides a `wrap_content` view.

</details>

## dp vs sp and 0dp

| Value | Use for | Example |
|---|---|---|
| `dp` | width, height, margin, padding, radius, elevation | `android:layout_width="48dp"` |
| `sp` | `textSize` only | `android:textSize="16sp"` |
| `wrap_content` | as big as the content | a label, a button |
| `match_parent` | as big as the parent | a full-width field |
| `0dp` | LinearLayout: share leftover space with `layout_weight`; ConstraintLayout: match constraints | `layout_width="0dp"` + two anchors |

`px = dp × dpi / 160`. At 160 dpi, 1 dp = 1 px; at 440 dpi, 16 dp ≈ 44 px and 16 sp is also scaled by the user's font setting.

**What to change:** replace any `px` with `dp`, any text size in `dp` with `sp`.
**Check it works:** on a second AVD with a different density, the form keeps the same physical size and the text respects Settings → Display → Font size.
**Traps:**
- `0dp` without two anchors collapses in ConstraintLayout.
- `0dp` in a `LinearLayout` is zero width unless `layout_weight` is set.
- `sp` for a button height makes the button grow with the font and can clip.

<details><summary>Why</summary>

`dp` follows density; `sp` also follows the user's font scale, so only text uses it.

</details>

## Widget playground (complete files)

`res/layout/activity_main.xml` — complete file with the input widgets used below.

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
            android:text="@string/title_widgets"
            android:textSize="22sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/text_view"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/label_textview"
            android:textSize="16sp" />

        <EditText
            android:id="@+id/edit_name"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="@string/hint_name"
            android:inputType="textPersonName"
            android:maxLines="1" />

        <EditText
            android:id="@+id/edit_age"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="@string/hint_age"
            android:inputType="number"
            android:maxLength="3" />

        <Button
            android:id="@+id/button_tap"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/btn_read" />

        <ImageView
            android:id="@+id/image"
            android:layout_width="match_parent"
            android:layout_height="120dp"
            android:background="#EEEEEE"
            android:contentDescription="@string/cd_star"
            android:scaleType="centerInside"
            android:src="@drawable/ic_star" />

        <CheckBox
            android:id="@+id/check_agree"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/check_agree" />

        <RadioGroup
            android:id="@+id/radio_group"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">

            <RadioButton
                android:id="@+id/radio_small"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/radio_small" />

            <RadioButton
                android:id="@+id/radio_large"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:text="@string/radio_large" />
        </RadioGroup>

        <Spinner
            android:id="@+id/spinner"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:entries="@array/sizes" />

        <Spinner
            android:id="@+id/spinner_custom"
            android:layout_width="match_parent"
            android:layout_height="wrap_content" />

        <Switch
            android:id="@+id/switch_wifi"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/switch_wifi" />

        <SeekBar
            android:id="@+id/seek"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:max="100"
            android:progress="30" />

        <RatingBar
            android:id="@+id/rating"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:numStars="5"
            android:rating="3"
            android:stepSize="0.5" />

        <ProgressBar
            android:id="@+id/progress"
            style="?android:attr/progressBarStyleHorizontal"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:indeterminate="false"
            android:max="100"
            android:progress="40" />

        <TextView
            android:id="@+id/output"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_card"
            android:padding="12dp"
            android:textSize="16sp" />
    </LinearLayout>
</ScrollView>
```

`res/values/arrays.xml` — complete file for the `entries` spinner.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string-array name="sizes">
        <item>@string/size_small</item>
        <item>@string/size_medium</item>
        <item>@string/size_large</item>
    </string-array>
</resources>
```

`MainActivity.java` — complete file that reads every control in that layout.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private boolean showingHeart = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Spinner sizes = findViewById(R.id.spinner);
        Spinner colors = findViewById(R.id.spinner_custom);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Red", "Green", "Blue"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colors.setAdapter(adapter);

        TextView output = findViewById(R.id.output);

        findViewById(R.id.button_tap).setOnClickListener(v -> {
            TextView text = findViewById(R.id.text_view);
            EditText name = findViewById(R.id.edit_name);
            EditText age = findViewById(R.id.edit_age);
            CheckBox agree = findViewById(R.id.check_agree);
            RadioGroup group = findViewById(R.id.radio_group);
            Switch wifi = findViewById(R.id.switch_wifi);
            SeekBar seek = findViewById(R.id.seek);
            RatingBar rating = findViewById(R.id.rating);
            ProgressBar progress = findViewById(R.id.progress);
            ImageView image = findViewById(R.id.image);

            String radio = "none";
            int checkedId = group.getCheckedRadioButtonId();
            if (checkedId != -1) {
                RadioButton button = findViewById(checkedId);
                radio = button.getText().toString();
            }

            output.setText(text.getText()
                    + " | " + name.getText()
                    + " | " + age.getText()
                    + " | " + agree.isChecked()
                    + " | " + radio
                    + " | " + sizes.getSelectedItem()
                    + " | " + colors.getSelectedItem()
                    + " | " + wifi.isChecked()
                    + " | " + seek.getProgress()
                    + " | " + rating.getRating()
                    + " | " + progress.getProgress());

            showingHeart = !showingHeart;
            image.setImageResource(showingHeart ? R.drawable.ic_heart : R.drawable.ic_star);
            image.setContentDescription(getString(
                    showingHeart ? R.string.cd_heart : R.string.cd_star));
            progress.setProgress(seek.getProgress());
        });
    }
}
```

**What to change:** delete the widgets you do not need; keep the ids you read in Java.
**Check it works:** tap **Read all widgets**; the output lists the text, checks, spinner values, switch state, seek value, stars, and progress. The image swaps.
**Traps:**
- A `Spinner` with `android:entries` and a Java adapter is redundant; `setAdapter` replaces the entries.
- `getSelectedItem()` can be `null` if the adapter is empty; guard before `.toString()`.
- `setProgress` on the default indeterminate ProgressBar is invisible; use the horizontal style.

<details><summary>Why</summary>

Every widget is a `View` inflated from XML; `findViewById` returns it as the declared type.

</details>

## TextView

```xml
<TextView
    android:id="@+id/text_view"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/label_textview"
    android:textSize="16sp" />
```

```java
TextView text = findViewById(R.id.text_view);
text.setText("New text");
String value = text.getText().toString();
```

**What to change:** `text`, `textSize`, and the id.
**Check it works:** `setText` replaces the label on screen.
**Traps:**
- `getText()` returns `CharSequence`, not `String`; call `.toString()`.
- `setText(42)` treats 42 as a string resource id and crashes if it is not; use `String.valueOf(42)`.
- `textAllCaps` is true on buttons in some themes, not on a plain TextView.

<details><summary>Why</summary>

`TextView` stores a `CharSequence` and draws it with `textSize`, `textColor`, and `textStyle`.

</details>

## EditText and inputType

Two complete elements for the playground layout:

```xml
<EditText
    android:id="@+id/edit_name"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="@string/hint_name"
    android:inputType="textPersonName"
    android:maxLines="1" />

<EditText
    android:id="@+id/edit_age"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="@string/hint_age"
    android:inputType="number"
    android:maxLength="3" />
```

```java
EditText name = findViewById(R.id.edit_name);
String text = name.getText().toString().trim();
if (text.isEmpty()) {
    name.setError("Required");
}
```

| `android:inputType` | Keyboard / behaviour |
|---|---|
| `text` | ordinary text |
| `textPersonName` | words, capitalised |
| `textEmailAddress` | email keyboard, `@` and `.` |
| `textPassword` | dots, no suggestions |
| `phone` | dial pad |
| `number` | digits only, no decimal point |
| `numberDecimal` | digits and one decimal point |
| `textMultiLine` | Enter inserts a newline |
| `textCapSentences` | capitalises sentences |

**What to change:** `inputType`; add `android:maxLength` for a digit limit.
**Check it works:** tapping the name field opens a text keyboard, the age field a numeric one; `setError` shows a red marker.
**Traps:**
- `number` rejects a decimal point; a price field needs `numberDecimal`.
- `inputType` is a hint, not validation: `getText()` can still be empty or contain letters from a paste.
- `android:maxLength` counts characters, not digits; a leading `-` uses one.

<details><summary>Why</summary>

`inputType` picks the keyboard and allowed characters; it never replaces parsing.

</details>

## Button

```xml
<Button
    android:id="@+id/button_tap"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/btn_read" />
```

```java
Button button = findViewById(R.id.button_tap);
button.setOnClickListener(v -> {
    // runs on the UI thread at tap time
});
button.setEnabled(false);
```

**What to change:** the id and label; keep one listener per action.
**Check it works:** tapping runs the lambda once per tap; a disabled button does not respond.
**Traps:**
- `findViewById` before `setContentView` returns `null` and crashes on the listener call.
- A long click needs `setOnLongClickListener`, not a second click listener.
- Disable the button during a long operation, then re-enable it in the callback.

<details><summary>Why</summary>

`Button` is a clickable `TextView`; the listener runs on the UI thread after the tap.

</details>

## ImageView (bundled drawable, setImageResource)

```xml
<ImageView
    android:id="@+id/image"
    android:layout_width="match_parent"
    android:layout_height="120dp"
    android:background="#EEEEEE"
    android:contentDescription="@string/cd_star"
    android:scaleType="centerInside"
    android:src="@drawable/ic_star" />
```

```java
ImageView image = findViewById(R.id.image);
image.setImageResource(R.drawable.ic_star);
image.setContentDescription(getString(R.string.cd_star));

// later: swap to the other bundled image
image.setImageResource(R.drawable.ic_heart);
```

**What to change:** `src`, `scaleType` (`centerCrop` fills and crops, `fitCenter` fits inside), and the two drawable ids.
**Check it works:** the star is visible; the second call swaps it for the heart.
**Traps:**
- `android:src` is the image; `android:background` is behind it.
- `setImageResource` replaces `src`; `setBackgroundResource` paints behind it.
- Rotation restores the XML `src`, not the swapped image; save the boolean in `onSaveInstanceState`.
- An ImageView without `contentDescription` is invisible to TalkBack and lint warns.

<details><summary>Why</summary>

`ImageView` draws a drawable scaled by `scaleType`; `setImageResource` replaces `src` and requests a redraw.

</details>

## CheckBox

```xml
<CheckBox
    android:id="@+id/check_agree"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/check_agree" />
```

```java
CheckBox agree = findViewById(R.id.check_agree);
boolean accepted = agree.isChecked();
agree.setOnCheckedChangeListener((buttonView, isChecked) -> {
    // isChecked is the new state
});
```

**What to change:** the label and the id; checkboxes are independent.
**Check it works:** tapping toggles the tick and `isChecked()` follows it.
**Traps:**
- `isChecked()` is the state now; the listener argument is the state after the change.
- A checkbox is not mutually exclusive; a group of choices needs `RadioGroup`.
- Restoring a checkbox after rotation needs saved state; the widget does not save it for you.

<details><summary>Why</summary>

`CheckBox` is a `CompoundButton` with a boolean state.

</details>

## RadioGroup + RadioButton

```xml
<RadioGroup
    android:id="@+id/radio_group"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal">

    <RadioButton
        android:id="@+id/radio_small"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="@string/radio_small" />

    <RadioButton
        android:id="@+id/radio_large"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="16dp"
        android:text="@string/radio_large" />
</RadioGroup>
```

```java
RadioGroup group = findViewById(R.id.radio_group);
int checkedId = group.getCheckedRadioButtonId();
String choice = "none";
if (checkedId != -1) {
    RadioButton button = findViewById(checkedId);
    choice = button.getText().toString();
}
```

**What to change:** `orientation`; give each `RadioButton` a unique id.
**Check it works:** choosing one button clears the other; `checkedId` changes.
**Traps:**
- `getCheckedRadioButtonId()` returns `-1` when nothing is selected; a RadioGroup guarantees **at most** one, not exactly one.
- `findViewById(checkedId)` returns the selected button; casting is unnecessary.
- A `RadioButton` outside a `RadioGroup` behaves like a checkbox.

<details><summary>Why</summary>

`RadioGroup` clears the previous child when another is selected; the selected id is the state.

</details>

## Spinner (dropdown with android:entries)

```xml
<Spinner
    android:id="@+id/spinner"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:entries="@array/sizes" />
```

```java
Spinner sizes = findViewById(R.id.spinner);
String selected = sizes.getSelectedItem().toString();
int position = sizes.getSelectedItemPosition();
```

`res/values/arrays.xml` is the complete file shown in [Widget playground](#widget-playground-complete-files).

**What to change:** the array name and items; `entries` needs no Java adapter.
**Check it works:** tapping opens the list; the chosen item appears in the closed spinner and in the output.
**Traps:**
- `android:entries` must point to a `string-array`, not a `string`.
- `getSelectedItemPosition()` is 0-based; it is `-1` only when the adapter is empty.
- Do not also call `setAdapter`; the last adapter set wins.

<details><summary>Why</summary>

`Spinner` shows one item and opens a popup; `entries` supplies the adapter.

</details>

## Spinner with a custom ArrayAdapter

```xml
<Spinner
    android:id="@+id/spinner_custom"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

```java
Spinner colors = findViewById(R.id.spinner_custom);
ArrayAdapter<String> adapter = new ArrayAdapter<>(
        this,
        android.R.layout.simple_spinner_item,
        new String[]{"Red", "Green", "Blue"});
adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
colors.setAdapter(adapter);

// later, after changing the list:
adapter.add("Yellow");
adapter.notifyDataSetChanged();
```

**What to change:** the item type and the initial array; `simple_spinner_item` is the closed view, `simple_spinner_dropdown_item` the list row.
**Check it works:** the custom spinner shows Red/Green/Blue; adding an item and notifying updates the list.
**Traps:**
- `setDropDownViewResource` changes only the open list; forgetting it gives a cramped dropdown.
- `notifyDataSetChanged()` must be called on the UI thread.
- A custom object needs `toString()` for the default row layout to show something readable.

<details><summary>Why</summary>

`ArrayAdapter` binds each object with `toString()`; `simple_spinner_item` is a `TextView`.

</details>

## Switch

```xml
<Switch
    android:id="@+id/switch_wifi"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/switch_wifi" />
```

```java
Switch wifi = findViewById(R.id.switch_wifi);
boolean on = wifi.isChecked();
wifi.setOnCheckedChangeListener((buttonView, isChecked) -> {
    // isChecked is the new state
});
```

**What to change:** the label and id; use `SwitchCompat` only if you need an AndroidX backport.
**Check it works:** tapping slides the thumb and flips `isChecked()`.
**Traps:**
- `android:showText` is deprecated; put the state in a nearby TextView instead.
- The framework `Switch` and `androidx.appcompat.widget.SwitchCompat` are different classes; match the XML tag to the Java type.
- A `Switch` is not a checkbox visually; do not use it for a multi-select list.

<details><summary>Why</summary>

`Switch` is a `CompoundButton` drawn as a two-state thumb.

</details>

## SeekBar

```xml
<SeekBar
    android:id="@+id/seek"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:max="100"
    android:progress="30" />
```

```java
SeekBar seek = findViewById(R.id.seek);
int value = seek.getProgress();
seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        // progress is 0..getMax(); fromUser is false for setProgress
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
    }
});
```

**What to change:** `max`, the initial `progress`, and the listener body.
**Check it works:** dragging updates the number; `getProgress()` matches the thumb.
**Traps:**
- The default `max` is 100; set it before relying on a percentage.
- The listener has three methods, so a lambda does not compile; use an anonymous class.
- `onProgressChanged` also fires for `setProgress` with `fromUser == false`.

<details><summary>Why</summary>

`SeekBar` maps a drag to an integer between 0 and `max`; the three callbacks split the drag events.

</details>

## RatingBar

```xml
<RatingBar
    android:id="@+id/rating"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:numStars="5"
    android:rating="3"
    android:stepSize="0.5" />
```

```java
RatingBar rating = findViewById(R.id.rating);
float stars = rating.getRating();
TextView output = findViewById(R.id.output);
rating.setOnRatingBarChangeListener((bar, value, fromUser) ->
        output.setText("Stars: " + value));
```

**What to change:** `numStars`, `stepSize` (1 = whole stars, 0.5 = halves), and the initial `rating`.
**Check it works:** tapping a star updates `getRating()`; dragging selects a half star when `stepSize="0.5"`.
**Traps:**
- `getRating()` returns `float`, not `int`.
- `setRating` triggers the change listener.
- `android:isIndicator="true"` makes it read-only.

<details><summary>Why</summary>

`RatingBar` maps a touch to a star value in `stepSize` increments.

</details>

## ProgressBar

```xml
<ProgressBar
    android:id="@+id/progress"
    style="?android:attr/progressBarStyleHorizontal"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:indeterminate="false"
    android:max="100"
    android:progress="40" />
```

```java
ProgressBar progress = findViewById(R.id.progress);
progress.setMax(100);
progress.setProgress(40);
```

**What to change:** `max`, `progress`, and the style; remove `style` for the spinning indeterminate bar.
**Check it works:** the bar fills to 40% and `setProgress` moves it.
**Traps:**
- Without the horizontal style, `setProgress` is invisible (the default bar is a spinner).
- `setProgress` must run on the UI thread.
- `android:indeterminate="true"` ignores the progress value.

<details><summary>Why</summary>

`ProgressBar` draws a value between 0 and `max`; the horizontal style is the visible bar.

</details>

## CalendarView and DatePicker (complete files)

Both widgets on one screen; the two listeners are independent.

`res/layout/activity_main.xml` — complete file.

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
            android:text="@string/title_calendar"
            android:textSize="22sp"
            android:textStyle="bold" />

        <CalendarView
            android:id="@+id/calendar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp" />

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/title_datepicker"
            android:textSize="22sp"
            android:textStyle="bold" />

        <DatePicker
            android:id="@+id/date_picker"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:datePickerMode="spinner" />

        <TextView
            android:id="@+id/output"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:textSize="18sp" />
    </LinearLayout>
</ScrollView>
```

`MainActivity.java` — complete file.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.DatePicker;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView output = findViewById(R.id.output);
        CalendarView calendar = findViewById(R.id.calendar);
        DatePicker picker = findViewById(R.id.date_picker);

        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) ->
                output.setText(format(year, month, dayOfMonth)));

        picker.setOnDateChangedListener((view, year, monthOfYear, dayOfMonth) ->
                output.setText(format(year, monthOfYear, dayOfMonth)));
    }

    private String format(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
    }
}
```

### CalendarView

**What to change:** `android:id`, the listener body.
**Check it works:** tap a day; the output shows `2026-11-28` style text.
**Traps:**
- `month` is 0-based (January = 0); add 1 before printing.
- `getDate()` returns epoch milliseconds, not a `Calendar`.
- The listener fires for a tap on a day, not for a swipe to another month.

<details><summary>Why</summary>

`CalendarView` reports year, zero-based month, and day directly.

</details>

### DatePicker

**What to change:** `datePickerMode` (`calendar` or `spinner`); the listener is already wired.
**Check it works:** changing the spinner/calendar updates the output; `getYear()`, `getMonth()`, `getDayOfMonth()` agree.
**Traps:**
- `getMonth()` is 0-based; `getDayOfMonth()` is 1-based.
- `updateDate(year, month, day)` also takes a zero-based month.
- A `DatePicker` in calendar mode is tall; the `ScrollView` keeps it reachable.

<details><summary>Why</summary>

`DatePicker` reports the same three integers as its getters, in calendar or spinner mode.

</details>

## Validation (empty, number, NaN, positive)

`res/layout/activity_main.xml` — complete file.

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

        <EditText
            android:id="@+id/bill"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:hint="@string/hint_bill"
            android:inputType="numberDecimal"
            android:maxLines="1" />

        <EditText
            android:id="@+id/people"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_people"
            android:inputType="number"
            android:maxLength="3" />

        <EditText
            android:id="@+id/tip"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_tip"
            android:inputType="numberDecimal"
            android:maxLength="5" />

        <Button
            android:id="@+id/calculate"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="@string/btn_calculate" />

        <TextView
            android:id="@+id/output"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:textSize="18sp" />
    </LinearLayout>
</ScrollView>
```

`MainActivity.java` — complete file.

```java
package com.example.lab;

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
        setContentView(R.layout.activity_main);

        bill = findViewById(R.id.bill);
        people = findViewById(R.id.people);
        tip = findViewById(R.id.tip);
        output = findViewById(R.id.output);

        findViewById(R.id.calculate).setOnClickListener(v -> calculate());
    }

    private void calculate() {
        String billText = bill.getText().toString().trim();
        String peopleText = people.getText().toString().trim();
        String tipText = tip.getText().toString().trim();

        if (billText.isEmpty() || peopleText.isEmpty() || tipText.isEmpty()) {
            toast(getString(R.string.msg_empty));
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
            toast(getString(R.string.msg_bad_number));
            return;
        }

        if (Double.isNaN(billValue) || Double.isInfinite(billValue)
                || Double.isNaN(tipPercent) || Double.isInfinite(tipPercent)
                || billValue < 0 || tipPercent < 0 || tipPercent > 100
                || peopleCount <= 0) {
            toast(getString(R.string.msg_positive));
            return;
        }

        double tipAmount = billValue * tipPercent / 100.0;
        double total = billValue + tipAmount;
        double perPerson = total / peopleCount;
        output.setText(String.format(Locale.US,
                "Tip: %.2f\nTotal: %.2f\nPer person: %.2f",
                tipAmount, total, perPerson));
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
```

**What to change:** field ids, the positive limits, and the output format.
**Check it works:** `100 / 4 / 10` gives Tip 10.00, Total 110.00, Per person 27.50. Empty → "Fill all fields"; `abc` → "Numbers only"; `0` people or `NaN` bill → "Use positive values". The result appears under the button.
**Traps:**
- `Double.parseDouble("NaN")` and `"Infinity"` **do not throw**; they return NaN/Infinity, so the explicit guards are required.
- `Integer.parseInt` throws on `""`, `"1.5"`, and overflow; parse only after the empty check.
- `Double.isFinite` is API 24+; use `isNaN` + `isInfinite` at `minSdk 21`.
- `String.format` without `Locale.US` prints a decimal comma on some devices.

<details><summary>Why</summary>

Validate in order: presence, syntax, range. Each failure returns before the calculation, so NaN, Infinity, zero people, and negatives never reach the maths.

</details>

## Toast

```java
Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
```

**What to change:** the text and `LENGTH_SHORT`/`LENGTH_LONG`.
**Check it works:** the message appears briefly and does not block the screen.
**Traps:**
- Without `.show()` nothing appears.
- `Toast.makeText(this, 42, ...)` treats `42` as a string resource id; pass a `String` for a number.
- Creating a Toast from a background thread crashes; post it to the main thread.

<details><summary>Why</summary>

A Toast is a system window, not a view; it shows briefly and ignores taps.

</details>

## Snackbar

```java
Snackbar.make(findViewById(R.id.root), R.string.msg_saved, Snackbar.LENGTH_LONG)
        .setAction(R.string.action_undo, v -> {
            // undo the action here
        })
        .show();
```

**What to change:** the root view (a `CoordinatorLayout` gives swipe-to-dismiss), the message, and the action.
**Check it works:** a bar slides in at the bottom; UNDO runs the lambda and dismisses it.
**Traps:**
- `Snackbar` is in `com.google.android.material`; the Empty Views template includes it, but a stripped project may not.
- The first argument must be a view already attached to the window; `findViewById` before `setContentView` returns `null`.
- Only one Snackbar shows at a time; a new one replaces the old.

<details><summary>Why</summary>

A material bar attached to a view, with an optional action and swipe-to-dismiss.

</details>

## Landscape layout (res/layout-land)

Portrait: `res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/note"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:hint="@string/hint_note"
        android:inputType="textMultiLine"
        android:maxLines="4" />

    <Button
        android:id="@+id/save"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/btn_save_note" />

    <TextView
        android:id="@+id/status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/status_ready"
        android:textSize="16sp" />
</LinearLayout>
```

Landscape: `res/layout-land/activity_main.xml` — same filename, same ids, different arrangement.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="horizontal"
    android:padding="16dp">

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="match_parent"
        android:layout_weight="1"
        android:orientation="vertical">

        <EditText
            android:id="@+id/note"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_marginTop="8dp"
            android:layout_weight="1"
            android:gravity="top|start"
            android:hint="@string/hint_note"
            android:inputType="textMultiLine" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="match_parent"
        android:layout_weight="1"
        android:layout_marginStart="16dp"
        android:orientation="vertical">

        <Button
            android:id="@+id/save"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/btn_save_note" />

        <TextView
            android:id="@+id/status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/status_ready"
            android:textSize="16sp" />
    </LinearLayout>
</LinearLayout>
```

**What to change:** rearrange the landscape file only; keep every id from portrait.
**Check it works:** rotate with `Ctrl+F11`; the form becomes two columns and still finds `note`, `save`, `status`.
**Traps:**
- The file name must match portrait exactly (`activity_main.xml`).
- Any id missing from `layout-land` makes `findViewById` return `null` and crashes when used.
- `0dp` + `layout_weight` shares width in the horizontal parent; without weight it is zero.

<details><summary>Why</summary>

Android picks a resource by configuration: `layout-land` wins in landscape, `layout` is the fallback.

</details>

## Localized strings (values-zh)

`res/values-zh/strings.xml` — complete file. Missing keys fall back to `values/strings.xml`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">界面实验</string>
    <string name="hint_name">你的名字</string>
    <string name="btn_hello">打招呼</string>
    <string name="msg_hello">来自布局的问候</string>
    <string name="title_widgets">控件</string>
    <string name="btn_read">读取所有控件</string>
    <string name="btn_calculate">计算</string>
    <string name="msg_empty">请填写所有字段</string>
    <string name="msg_bad_number">只能输入数字</string>
    <string name="msg_positive">请使用正数</string>
</resources>
```

**What to change:** the folder qualifier (`values-zh`, `values-zh-rCN`, `values-fr`) and the translated values.
**Check it works:** Settings → System → Languages & input → Languages → add Chinese and move it to the top; reopen the app; the translated labels appear.
**Traps:**
- Folder names are lowercase and hyphenated: `values-zh`, not `values-ZH` or `values_zh`.
- The `name` must match the default file exactly; a typo creates an unused string.
- `values-zh` matches any Chinese variant; `values-zh-rCN` only China.

<details><summary>Why</summary>

The system picks the most specific qualifier and falls back key by key; the layout keeps `@string/...`.

</details>

## Copy-paste checklist

- [ ] Package line replaced in every Java file; `namespace` in `app/build.gradle` matches.
- [ ] `setContentView(R.layout.activity_main)` comes before every `findViewById`.
- [ ] Every `R.id.<name>` exists in the layout you are actually using.
- [ ] Every `@string` and `@drawable` reference exists; no red resource names.
- [ ] `dp` for sizes, `sp` for text, `0dp` only with anchors or weight.
- [ ] `layout-land/activity_main.xml` has every id used by Java.
- [ ] Validation: empty → parse → NaN/Infinite → range, each with `return`.
- [ ] Run once in portrait and once rotated before submitting.

# A03 — Enhanced BMI: programming-exam card

**Full code tour:** [`../a03_enhanced_bmi.md`](../a03_enhanced_bmi.md) · **Other cards:**
[A02](a02_bmi_exam.md) · [A04](a04_ai_api_exam.md) · [A05](a05_storage_exam.md)


*Copied from the private course checkout (`courses/EE5415_Mobile_Apps/assignments/tutorials/exam/`). Paths such as `projects/BMI/...` refer to that checkout, not to this repo; the same patterns are in `../../solved` and the numbered pages.*

**Use this when** the paper asks for a dropdown, age-dependent rules, a lookup table,
or state that survives rotation.

**Bridge from what you know.** A `Spinner` is a `<select>`. A `double[][]` table is a
constant array indexed by `age - 6`. `SharedPreferences` is `localStorage`.

**Source status:** the A03 brief and snapshot are not in the repo. The code is the A05
descendant in `projects/BMI/`; the requirements are **reconstructed**, not quoted.

## The whole app in 60 seconds

1. The form has height, weight, age and gender.
2. `resultClickHandler` validates the fields and calls `BmiCalculator.calculate`.
3. `calculate` computes BMI once, then chooses adult or child by age.
4. Adults use fixed cutoffs. Children use a **BMI-for-age** table indexed by sex and
   age.
5. `BmiResult` carries the number, a `child` flag, and both category values.
6. `ReportActivity` renders the matching branch; severe categories show a warning.
7. `SharedPreferences` restores height/age/gender on a cold start.

**5-minute route:** §1 → §2 → §3 → §4.

## Find it fast

- [1. Spinner](#1-spinner)
- [2. Age input and validation](#2-age-input-and-validation)
- [3. Adult or child](#3-adult-or-child)
- [4. The lookup table](#4-the-lookup-table)
- [5. Render the right branch](#5-render-the-right-branch)
- [6. Rotation and the warning](#6-rotation-and-the-warning)
- [7. Persist the inputs](#7-persist-the-inputs)
- [8. Return a result](#8-return-a-result)
- [9. Exam checklist](#9-exam-checklist)
- [10. Do not copy](#10-do-not-copy)

## 1. Spinner

**What it is.** A `Spinner` is a dropdown: it shows one item and opens a list when
tapped. It is the usual choice when the paper says “select one of …”.

**How it works.**

1. `android:entries="@array/gender"` points at a string array in `res/values/`.
   Android fills the dropdown from that array; you do not need an adapter for simple
   text.
2. The user picks a row. `getSelectedItem()` returns the text of that row.
3. `getSelectedItemPosition()` returns its index (`0`, `1`, …), not the text.

**In the exam:** prefer `getSelectedItem().toString()` over the index. The index is
fragile: adding or reordering an array entry silently changes which value the code
uses.

```xml
<Spinner
    android:id="@+id/gender"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:entries="@array/gender" />
```

`res/values/arrays.xml`:

```xml
<string-array name="gender">
    <item>Male</item>
    <item>Female</item>
</string-array>
```

Read the selected item:

```java
String chosenGender = String.valueOf(gender.getSelectedItem());
```

The source maps the position instead:

```java
String chosenGender = gender.getSelectedItemPosition() == 1 ? "Female" : "Male";
```

**Reference:** `activity_main.xml`, line 112 (`gender`); `MainActivity.java`, line 78.

**Trap:** position mapping silently breaks the day someone adds a third entry or
reorders the array. `getSelectedItem().toString()` does not.

## 2. Age input and validation

**What it is.** Age is a whole number, so it is parsed with `Integer.parseInt`, not
`Double.parseDouble`.

**How it works.**

1. `trim()` removes spaces.
2. `Integer.parseInt` converts inside a `try/catch`. It throws
   `NumberFormatException` for empty text, letters, or a decimal such as `"7.5"`.
3. A range check rejects ages the table cannot handle. The source rejects only
   `years < 6`; the child table covers 6–18.

**In the exam:** validate the age before the table lookup. An out-of-range age that
reaches `table[age - 6]` crashes with an index error.

```java
String sAge = age.getText().toString().trim();
int years;
try {
    years = Integer.parseInt(sAge);
} catch (NumberFormatException e) {
    Toast.makeText(this, "Age must be a whole number", Toast.LENGTH_SHORT).show();
    return;
}
if (years < 6) {
    Toast.makeText(this, "Age must be at least 6", Toast.LENGTH_SHORT).show();
    return;
}
```

**Reference:** `MainActivity.java`, lines 46, 59, 73–76.

**Trap:** `Integer.parseInt("7.5")` throws; it does not round. If the paper allows a
decimal age, parse a `double` and convert deliberately.

## 3. Adult or child

**What it is.** One BMI calculation, two classification rules. The age decides which
rule applies.

**How it works.**

1. Convert height to metres and compute BMI once.
2. If `age <= 18`, call the child classifier and build a `BmiResult` with `child =
   true`.
3. Otherwise build a `BmiResult` with `child = false` and the adult category.
4. The View reads `result.child` to choose its rendering branch; it never recomputes
   the category.

**Why a result object?** The number and the category belong together. Returning both
from one function keeps the calculation in one place and lets the View stay dumb.

```java
double heightM = heightCm / 100.0;
double bmi = weightKg / (heightM * heightM);

if (age <= 18) {
    ChildBmiClassifier.Category child =
            ChildBmiClassifier.classify(bmi, age, gender);
    return new BmiResult(bmi, true, child, adultCategory(bmi));
}
return new BmiResult(bmi, false,
        ChildBmiClassifier.Category.UNSUPPORTED, adultCategory(bmi));
```

**Reference:** `BmiCalculator.java`, lines 14–26.

**Trap:** the boundary is a decision, not a fact — the source uses `<= 18`. State the
boundary in the report or a comment so the marker can see you chose it.

## 4. The lookup table

**What it is.** A two-dimensional array used as a table. Each row is one age; each row
holds four cutoffs that separate five categories.

**How it works.**

1. `BOYS` and `GIRLS` are `double[][]`. Row 0 is age 6, row 1 is age 7, … row 12 is
   age 18. That is why the index is `age - 6`.
2. `classify` picks the table by the gender string, guards the age range, and reads
   `table[age - 6]`.
3. The BMI is rounded to one decimal before comparison, matching the table's
   precision.
4. The four limits are compared in order. The first limit the BMI does not exceed
   selects the category; the final `else` is the most severe category.

**Why four limits?** Five categories need four boundaries: severely underweight,
underweight, acceptable, overweight, severely overweight.

```java
private static final double[][] BOYS = {
        {12.8, 13.1, 18.8, 21.4}, // age 6
        {13.0, 13.3, 19.8, 23.0}, // age 7
        // ... 11 more rows; full table at source
};

double[] limits = table[age - 6];
double chartBmi = Math.round(bmi * 10.0) / 10.0;

if (chartBmi <= limits[0]) return Category.SEVERELY_UNDERWEIGHT;
if (chartBmi <= limits[1]) return Category.UNDERWEIGHT;
if (chartBmi <= limits[2]) return Category.ACCEPTABLE;
if (chartBmi <= limits[3]) return Category.OVERWEIGHT;
return Category.SEVERELY_OVERWEIGHT;
```

**Reference:** `ChildBmiClassifier.java`, lines 7–21 (`BOYS`), 23–37 (`GIRLS`),
51–80 (`classify`).

**Trap:** `table[age - 6]` is the whole indexing scheme. Guard
`age < 6 || age > 18` before indexing; otherwise age 5 reads `table[-1]` and crashes.

**Trap:** `Math.round(bmi * 10.0) / 10.0` keeps one decimal place. Rounding after the
comparison, or not at all, can move a value across a boundary.

## 5. Render the right branch

**What it is.** The report screen chooses a child or adult rendering path, then maps
the category to an image and advice text.

**How it works.**

1. `if (result.child)` selects the child switch.
2. Each `case` sets the image and text, then `return`s. The `return` ends the method,
   so the adult fallback below is not executed.
3. `default` handles an unsupported child category. `break` leaves the switch, and the
   adult renderer runs as a fallback.
4. If the result is not a child at all, the method goes straight to
   `showAdultResult`.

**In the exam:** every branch should produce something. A missing `return` or a
missing `default` is how the wrong image appears.

```java
if (result.child) {
    switch (result.childCategory) {
        case SEVERELY_UNDERWEIGHT:
            imageView.setImageResource(R.drawable.bot_thin);
            adviceView.setText("See a healthcare professional");
            showWarning();
            return;
        case UNDERWEIGHT:
            imageView.setImageResource(R.drawable.bot_thin);
            adviceView.setText("Underweight");
            return;
        case ACCEPTABLE:
            imageView.setImageResource(R.drawable.bot_fit);
            adviceView.setText("Healthy range");
            return;
        case OVERWEIGHT:
            imageView.setImageResource(R.drawable.bot_fat);
            adviceView.setText("Overweight");
            return;
        case SEVERELY_OVERWEIGHT:
            imageView.setImageResource(R.drawable.bot_fat);
            adviceView.setText("See a healthcare professional");
            showWarning();
            return;
        default:
            break; // fall back to the adult scale
    }
}
showAdultResult(result.adultCategory);
```

**Reference:** `ReportActivity.java`, lines 120–155 (`showResult`), 157–177
(`showAdultResult`).

**Trap:** a missing `return` falls through to the next case and can show the wrong
image. The `default` must fall back to the adult branch, not do nothing.

## 6. Rotation and the warning

**What it is.** Rotation destroys and recreates the Activity by default. A plain
boolean field resets to `false`; `onSaveInstanceState` is how small UI state survives.

**How it works.**

1. Before destruction, Android calls `onSaveInstanceState(Bundle)`. Put the flag
   there.
2. After rotation, `onCreate` receives that same `Bundle` as `savedInstanceState`.
3. Read the flag before any dialog can run.
4. `showWarning` checks the flag, sets it, and shows the dialog once.

**Why not `SharedPreferences`?** The flag is transient screen state, not a durable
setting. Saved instance state is the right lifetime; preferences would keep the
warning suppressed after a deliberate restart.

```java
private boolean warningShown;

@Override
protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
    out.putBoolean("warningShown", warningShown);
}

// in onCreate, before any dialog can run
warningShown = savedInstanceState != null
        && savedInstanceState.getBoolean("warningShown", false);

void showWarning() {
    if (warningShown) {
        return;
    }
    warningShown = true;
    new AlertDialog.Builder(this)
            .setTitle("Warning")
            .setMessage("See a healthcare professional")
            .setPositiveButton("OK", null)
            .show();
}
```

**Reference:** `ReportActivity.java`, lines 67–68 (restore), 100–107
(`onSaveInstanceState`), 179–190 (`showWarning`).

**Trap:** forgetting `super.onSaveInstanceState(out)` can drop the views' own saved
state. Call it first.

## 7. Persist the inputs

**What it is.** `SharedPreferences` is a small private key-value store — the Android
equivalent of `localStorage`. It survives app restarts, unlike a field.

**How it works.**

1. `getSharedPreferences("BMI", MODE_PRIVATE)` opens (or creates) a file private to
   the app.
2. `edit()` starts a batch; `putString`/`putInt` add values; `apply()` saves
   asynchronously.
3. `getString("height", "")` reads a value, with a default when the key is absent.
4. Read only when `savedInstanceState == null`. On rotation, Android has already
   restored the view state; reloading preferences would overwrite what the user is
   typing.

```java
private void savePref(String height, String years) {
    getSharedPreferences("BMI", MODE_PRIVATE).edit()
            .putString("height", height)
            .putString("age", years)
            .putInt("gender_position", gender.getSelectedItemPosition())
            .apply();
}

// onCreate
if (savedInstanceState == null) {
    loadPref();
}
```

**Reference:** `MainActivity.java`, lines 27–41.

**Trap:** reading preferences in `onCreate` unconditionally overwrites the view state
that Android just restored after rotation.

**Weight:** the A04 snapshot saved weight too; the A05 app deliberately does not, so
each cold start asks for a fresh measurement. If the paper says “remember the last
inputs”, decide whether weight is one of them and say so.

## 8. Return a result

**What it is.** The caller screen waits for the second screen to send a value back.

**How it works.**

1. `registerForActivityResult` creates a launcher and a callback. Register it in
   `onCreate`; the registry must exist before the Activity is `STARTED`.
2. `launcher.launch(intent)` opens the second screen.
3. The second screen calls `setResult(RESULT_OK, intent)` and `finish()`.
4. The callback runs when the second screen closes. Check `resultCode` and
   `getData() != null` before reading the extra.

```java
ActivityResultLauncher<Intent> launcher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                String value = result.getData().getStringExtra("value");
            }
        });
launcher.launch(new Intent(this, DetailActivity.class));

// in the second screen
setResult(RESULT_OK, new Intent().putExtra("value", value));
finish();
```

**Reference:** not preserved in `projects/BMI`; the app uses one-way extras at
`MainActivity.java` lines 89–96. This is a generic AndroidX pattern.

**Trap:** `startActivityForResult` is deprecated. Use the launcher; the old method
still compiles but is not what current docs show.

## 9. Exam checklist

- **Spinner entries and read logic agree.** Prefer the selected text over the index.
- **Age is an integer.** `parseInt` is inside `try/catch`; impossible ages are
  rejected.
- **The adult/child boundary is explicit.** The source uses `<= 18`.
- **The table index is `age - 6` and is guarded.** No negative index.
- **Every child branch returns.** `default` falls back to adult.
- **Rotation does not re-show the warning or crash.** The flag is in
  `onSaveInstanceState`.
- **Preferences do not overwrite restored view state.** Guard with
  `savedInstanceState == null`.

## 10. Do not copy

- `android.support.*` imports.
- The full 13-row table unless the paper gives the data; the **pattern** is “look up
  by age and sex, then map to categories”.
- The A05 SQLite/AI code unless the paper asks.

## Source gaps

- The A03 brief and snapshot are absent; requirements are reconstructed from the
  course guidance and the final app.
- The exact percentile source and required adult cutoffs are not quoted from an A03
  brief.
- The returned-result requirement is unconfirmed; the preserved app uses one-way
  extras.

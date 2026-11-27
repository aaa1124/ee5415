> **Copied from the private course checkout.** Original path:
> `courses/EE5415_Mobile_Apps/assignments/tutorials/a03_enhanced_bmi.md`.
> Paths such as `projects/BMI/...` refer to that checkout and do not exist in this
> repo. The same patterns are reproduced in [`solved/`](../../solved) and in pages
> 02 — UI, 05 — Storage and 08 — Dialogs.

# Assignment 03 — Enhanced BMI (code tour)

**Source status:** the A03 brief and source snapshot are **not** in this repo. The
reference is the final A05 app in `projects/BMI/`, plus the course guidance. The
requirements below are **reconstructed**, not quoted from a brief; verify them in Canvas.

**Assignment in one line:** extend the BMI app with age/gender-dependent classification,
stronger validation, persisted inputs and a better report flow.

Line numbers below refer to the current checkout; method names are the stable reference.

**TL;DR**

- A03 adds age/gender and child BMI-for-age.
- Key code: `resultClickHandler` (age/gender), `BmiCalculator` (branch), `ChildBmiClassifier` (table).
- Persist height/age/gender; keep weight fresh on a cold start.

**15-minute route:** §3.1 → §3.2 → §3.3 → §3.4. Treat §3.6 as optional/verify.

**How to read:** one idea → one code block → one source line → checkpoint.

## 1. What A03 likely asked for

From the course guidance and the final app:

- add **age** and **gender** inputs
- use adult cutoffs for adults and **BMI-for-age** categories for children
- validate age/height/weight and reject impossible values
- persist the last height/age/gender
- pass the result to the report screen cleanly
- handle rotation and a missing/invalid extra without crashing

The exact cutoffs and whether A03 required a returned result are **unconfirmed**; the
final app does not use a return result, so that part is marked below.

## 2. Reference map

**Path key:** all paths start at `courses/EE5415_Mobile_Apps/`; `...` means
`projects/BMI/app/src/main/java/com/example/bmi` or `projects/BMI/app/src/main/res`.

**`MainActivity.java`** — `projects/BMI/.../MainActivity.java`

- `loadPref`, `savePref` — lines 27–41 — persisted inputs
- `resultClickHandler` — lines 43–97 — age/gender, validation, Intent

**`BmiCalculator.java`** — `projects/BMI/.../data/BmiCalculator.java`

- `calculate` — lines 14–26 — adult/child branch
- `adultCategory` — lines 28–39 — cutoffs

**`ChildBmiClassifier.java`** — `projects/BMI/.../ChildBmiClassifier.java`

- `BOYS`, `GIRLS` — lines 7–38 — BMI-for-age tables
- `classify` — lines 51–80 — category mapping

**`BmiResult.java`** — `projects/BMI/.../data/BmiResult.java`

- `BmiResult` — lines 1–90 — value + categories

**`ReportActivity.java`** — `projects/BMI/.../ReportActivity.java`

- `showResult` — lines 121–155 — child/adult rendering
- `showWarning` — lines 179–189 — warning dialog

**Layouts**

- `activity_main.xml` — `age` 89, `gender` 112
- `activity_report.xml` — `report_*`, `ai_*` 17–86

## 3. Guided tour

### 3.1 Add age and gender

The final form has `age` and `gender`:

```xml
<EditText android:id="@+id/age" ... android:inputType="number" />
<Spinner android:id="@+id/gender" ... />
```

**Reference:** `projects/BMI/app/src/main/res/layout/activity_main.xml`, lines 89–112 (`age` at 89, `gender` at 112).

`MainActivity` reads them, rejects an age below 6, and maps the Spinner position to a
string the classifier understands:

```java
String sAge = age.getText().toString().trim();
...
if (years < 6) {
    toast(R.string.error_age_min);
    return;
}
String chosenGender = gender.getSelectedItemPosition() == 1 ? "Female" : "Male";
double bmi = BmiCalculator.calculate(heightCm, weightKg, years, chosenGender).bmi;
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 46–79 (`resultClickHandler`): `sAge` at 46, age check 73–76, gender 78, calculate 79.

The Spinner entries must match the position mapping (`0 = Male`, `1 = Female`); a
mismatch silently classifies everyone as male. Check `strings.xml`/`arrays.xml`.

### 3.2 Branch adult vs child

`BmiCalculator.calculate` keeps the formula and chooses the scale:

```java
double heightM = heightCm / 100.0;
double bmi = weightKg / (heightM * heightM);

if (age <= 18) {
    ChildBmiClassifier.Category childCategory =
            ChildBmiClassifier.classify(bmi, age, gender);
    return new BmiResult(bmi, true, childCategory, adultCategory(bmi));
}

return new BmiResult(bmi, false, ChildBmiClassifier.Category.UNSUPPORTED,
        adultCategory(bmi));
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/BmiCalculator.java`, lines 14–26 (`calculate`).

The `BmiResult` carries both the number and the category, so the View can render without
recomputing. The `child` flag selects the report branch.

Adult cutoffs in the final app are **Asian** cutoffs:

```java
if (bmi < 18.5) return UNDERWEIGHT;
if (bmi < 23.0) return NORMAL;
if (bmi < 25.0) return OVERWEIGHT;
return OBESE;
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/BmiCalculator.java`, lines 28–39 (`adultCategory`).

T02’s slides use 20/25. Use the brief’s scale; do not silently mix them.

### 3.3 The child table

`ChildBmiClassifier` holds sex-specific BMI-for-age limits for ages 6–18:

```java
private static final double[][] BOYS = {
        {12.8, 13.1, 18.8, 21.4}, // age 6
        ...
};
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/ChildBmiClassifier.java`, lines 7–38 (`BOYS`/`GIRLS` tables).

`classify`:

```java
if (age < 6 || age > 18) return UNSUPPORTED;
double[][] table = "Male".equals(gender) ? BOYS
        : "Female".equals(gender) ? GIRLS : null;
if (table == null) return UNSUPPORTED;
double[] limits = table[age - 6];
double chartBmi = Math.round(bmi * 10.0) / 10.0;
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/ChildBmiClassifier.java`, lines 51–80 (`classify`).

The four limits separate severely underweight / underweight / acceptable / overweight /
severely overweight. The table is the A03-specific part; the formula is unchanged.
The exact percentile source is in the course charts (`BMI_chart_child.pdf`); the table
is the app’s encoding, not a clinical authority.

### 3.4 Persist the last inputs

The final app saves height/age/gender, not weight, so each cold start asks for a fresh
weight:

```java
SharedPreferences pref = getSharedPreferences("BMI", MODE_PRIVATE);
pref.edit()
        .putString("height", height)
        .putString("age", years)
        .putInt("gender_position", gender.getSelectedItemPosition())
        .apply();
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 27–31 (`loadPref`) and 34–40 (`savePref`).

`loadPref` reads them when `savedInstanceState == null`. On rotation, the view state is
restored, so the app does not overwrite an in-progress field. If your A03 brief requires
the weight too, add it and decide whether a fresh weight is still desirable.

### 3.5 Render child vs adult

`ReportActivity.showResult` first checks `result.child`:

```java
if (result.child) {
    switch (result.childCategory) {
        case SEVERELY_UNDERWEIGHT:
            imageView.setImageResource(R.drawable.bot_thin);
            adviceView.setText(R.string.advice_severely_underweight);
            showWarning(R.string.warning_under_weight);
            return;
        ...
    }
}
showAdultResult(result.adultCategory);
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/ReportActivity.java`, lines 121–155 (`showResult`); warning dialog at 179–189.

The warning dialog is guarded by `warningShown` and saved in `onSaveInstanceState` so
rotation does not re-show it. That is a useful robustness pattern, not just UI polish.

### 3.6 Result passing (verify the brief)

The final app uses a **one-way** Intent: the form sends extras, the report displays them,
and Back returns to the form instance. If A03 required the report to return an edited
value, the preserved app does not show it. The generic pattern is:

```java
// In the caller: register before launch
ActivityResultLauncher<Intent> launcher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                // read the returned extra
            }
        });
launcher.launch(new Intent(this, ReportActivity.class));

// In the report: setResult(RESULT_OK, intent); finish();
```

**Reference:** not preserved in `projects/BMI`; the app uses one-way extras at `MainActivity.java` lines 89–96. The Activity Result API is generic; see guide §6.

Mark this as **not preserved in the A05 source**; do not claim A03 used it unless your
brief says so.

## 4. Checkpoint

- Adult: 30 years, male, 170 cm, 65 kg → BMI 22.49, normal on the Asian scale.
- Child: 10 years, male, 140 cm, 50 kg → BMI 25.51; the age-10 boy table puts this in
  the overweight range.
- Age 5 → rejected with a message.
- Empty/invalid fields → message, no crash.
- Rotate → the form/report do not crash.
- Cold start → last height/age/gender return; weight is blank.

## 5. Common errors

| Symptom | Cause |
|---|---|
| Adult classified as child (or reverse) | Age branch (`<= 18`) or missing `child` flag |
| Everyone is male | Spinner position mapping/entries mismatch |
| Child category always unsupported | Age outside 6–18, or gender string not `"Male"`/`"Female"` |
| Rotation re-shows a warning | `warningShown` not saved |
| Wrong adult category | Mixed 20/25 and 18.5/23/25 scales |
| Crash on missing extra | No `extras == null` guard |

## 6. Exam transfer

Reuse:

- a typed result object (`BmiResult`) instead of recomputing in the View
- validate before branching
- keep the adult/child branch explicit
- persist last inputs with `SharedPreferences`
- guard missing extras and rotation

Do not copy:

- the `android.support.*` imports
- the entire child table unless the paper asks for it; the pattern is “look up by age and
  sex, then map to categories”
- the A05 SQLite/AI code unless required

## 7. Source gaps

- A03 brief and source snapshot are absent; requirements are reconstructed from the
  course guidance and the final app.
- The child table’s exact percentile source and the required adult cutoffs are not
  quoted from an A03 brief.
- The returned-result requirement is unconfirmed; the preserved app uses one-way extras.

> **Copied from the private course checkout.** Original path:
> `courses/EE5415_Mobile_Apps/assignments/tutorials/a02_bmi.md`.
> Paths such as `projects/BMI/...` refer to that checkout and do not exist in this
> repo. The same patterns are reproduced in [`solved/`](../../solved) and in pages
> 03 — Intents and 15 — Walkthroughs.

# Assignment 02 — BMI (code tour)

**Source status:** the A02 source folder is **not** in this repo. The evidence is the
APK and screenshots under `assignments/assignment_02/`, plus the T02 tutorial deck. The
code below is the **A05 descendant** in `projects/BMI/`; the A02 subset is marked, and
features added later are called out.

**Assignment in one line:** a two-screen BMI calculator — enter height/weight, open a
report screen, show BMI plus a category/image.

Line numbers below refer to the current checkout; method names are the stable reference.

**TL;DR**

- A02 is the two-screen BMI: inputs → report.
- The core is `resultClickHandler` (Intent/extras), `ReportActivity.onCreate` (guard), and `BmiCalculator.calculate` (formula).
- Age/gender, SQLite and AI are later assignments; ignore them for A02.

**15-minute route:** §3.1 → §3.2 → §3.3 → §3.5. Skip the age/SQLite/AI notes.

**How to read:** one idea → one code block → one source line → checkpoint.

## 1. What A02 asked for

From T02 and the course guide (the exact Canvas brief is not in the repo):

- an input screen with height and weight
- a `Calculate` action that opens a second screen
- BMI = weight (kg) / height (m)²
- a formatted BMI value and a category
- an image/advice that changes with the category
- basic validation so an empty or non-numeric field does not crash

T02 also introduces `SharedPreferences` for the last inputs. Keep that as an optional
A02 extension unless your brief says otherwise.

## 2. Reference map

**Path key:** all paths start at `courses/EE5415_Mobile_Apps/`; `...` means
`app/src/main/java/com/example/bmi` or `app/src/main/res`.

**`MainActivity.java`** — `projects/BMI/.../MainActivity.java`

- `loadPref`, `savePref` — lines 27–41 — preferences
- `resultClickHandler` — lines 43–97 — inputs, Intent, prefs, DB save

**`ReportActivity.java`** — `projects/BMI/.../ReportActivity.java`

- `onCreate` — lines 55–98 — extras/guard, presenter attach
- `showResult`, `showAdultResult` — lines 121–177 — category/image

**`BmiCalculator.java`** — `projects/BMI/.../data/BmiCalculator.java`

- `calculate`, `adultCategory` — lines 14–39 — formula/cutoffs

**Layouts**

- `activity_main.xml` — `heightET` 43, `weightET` 66, `reportBtn` 125; `age`/`gender` are A03
- `activity_report.xml` — `report_result` 26, `report_image` 17, `report_advice` 35

**Evidence**

- `assignments/assignment_02/.../bmi.apk` — install/run
- `main_activity.png`, `report_activity_1.png` — screenshots
- `lectures/lecture_02/2026_EE5415_T02_BMI-final.pdf` — T02 s.35–48

## 3. Guided tour

### 3.1 The form

`activity_main.xml` has `heightET`, `weightET`, an age field and a gender Spinner in the
final app. The A02 subset is the first two:

```xml
<EditText android:id="@+id/heightET" ... android:inputType="numberDecimal" />
<EditText android:id="@+id/weightET" ... android:inputType="numberDecimal" />
<Button android:id="@+id/reportBtn" ... />
```

**Reference:** `projects/BMI/app/src/main/res/layout/activity_main.xml`, lines 43–125 (`heightET` 43, `weightET` 66, `reportBtn` 125; `age`/`gender` are A03).

The final `MainActivity` binds them:

```java
vHeight = findViewById(R.id.heightET);
vWeight = findViewById(R.id.weightET);
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 137–140 (`onCreate`); the A02 subset binds `vHeight`/`vWeight` at 137–138.

A02 would bind only height/weight; the age/gender lines are A03.

### 3.2 Validate before parsing

`MainActivity.resultClickHandler` reads and trims the strings, rejects empty fields,
parses with `Double.parseDouble` inside `try/catch (NumberFormatException)`, and rejects
non-positive/non-finite values:

```java
if (height.isEmpty() || weight.isEmpty()) {
    toast(R.string.error_fields_empty);
    return;
}
try {
    heightCm = Double.parseDouble(height);
    weightKg = Double.parseDouble(weight);
} catch (NumberFormatException e) {
    toast(R.string.error_invalid_number);
    return;
}
if (heightCm <= 0 || weightKg <= 0) {
    toast(R.string.error_values_zero);
    return;
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 43–76 (`resultClickHandler`). The final code adds age at 46, 59 and 73–76 (A03); the A02 subset is the height/weight parts of 44–72.

The final app also reads/validates age here; that is A03. The A02 subset is the
empty/number/positive pattern.

### 3.3 Send the values

The final app builds an explicit Intent and a `Bundle`:

```java
Intent msg = new Intent(getApplicationContext(), ReportActivity.class);
Bundle bundle = new Bundle();
bundle.putString("height", height);
bundle.putString("weight", weight);
bundle.putString("age", sAge);
bundle.putString("gender", chosenGender);
msg.putExtras(bundle);
startActivity(msg);
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 89–96 (`resultClickHandler`, Intent/Bundle). A02 uses height/weight at 91–92; age/gender at 93–94 are A03.

For A02, keep `height` and `weight`; the age/gender extras are A03. `putExtra("height",
height)` is equivalent for a single value; the `Bundle` form is what T02 shows.

### 3.4 Receive and guard

`ReportActivity` reads the extras and refuses to render if they are missing or invalid:

```java
Bundle extras = getIntent().getExtras();
if (extras == null) {
    finish();
    return;
}
double heightCm = parseDouble(extras.getString("height"));
double weightKg = parseDouble(extras.getString("weight"));
...
if (heightCm <= 0 || weightKg <= 0) {
    finish();
    return;
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/ReportActivity.java`, lines 70–82 (`onCreate`). The A02 subset is the null guard plus height/weight checks at 70–77; age at 78–81 is A03.

The final app also parses age and checks `age < 6`; that is A03. The A02 subset is the
null guard plus height/weight validation.

### 3.5 The formula

`BmiCalculator.calculate` is the clean, extracted form of the calculation:

```java
double heightM = heightCm / 100.0;
double bmi = weightKg / (heightM * heightM);
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/BmiCalculator.java`, lines 14–16 (`calculate`); T02 shows the same formula inline in `ReportActivity`.

The T02 tutorial often shows it inline in `ReportActivity`; extracting it into a class
is a later refinement, not a requirement. The `/100` is the classic bug: height is
entered in cm, the formula needs metres.

### 3.6 Category and image

The final app maps adult categories to `bot_thin`, `bot_fit`, `bot_fat` and advice
strings:

```java
switch (category) {
    case UNDERWEIGHT:
        imageView.setImageResource(R.drawable.bot_thin);
        adviceView.setText(R.string.advice_underweight);
        break;
    case NORMAL:
        imageView.setImageResource(R.drawable.bot_fit);
        adviceView.setText(R.string.advice_normal);
        break;
    ...
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/ReportActivity.java`, lines 157–177 (`showAdultResult`); adult cutoffs in `data/BmiCalculator.java` lines 28–39.

A02 likely used the T02 thresholds (20/25). The final app uses Asian adult cutoffs
(18.5/23/25) and child percentiles (A03). **Do not mix them**: use the brief’s thresholds
and label which scale you used.

The final app formats the value with `DecimalFormat("0.00")`; T02 uses the same idea.

## 4. What was added later

| Feature | Assignment | Where |
|---|---|---|
| Age and gender | A03 | `MainActivity` fields, `BmiCalculator` branch |
| Child BMI-for-age | A03 | `ChildBmiClassifier` |
| Preferences | A03 | `loadPref`/`savePref` |
| SQLite history/trend | A05 | `BmiHistoryRepository`, `HistoryActivity` |
| AI suggestions | A04 | `ReportPresenter`, `LlmHealthAdvisor` |
| MVP | A04 | `ReportContract`, `ReportPresenter` |

## 5. Run the evidence

Install the A02 APK (run from `courses/EE5415_Mobile_Apps/`):

```bash
adb install -r assignments/assignment_02/60198185_HouManIP_Assignment02/bmi.apk
```

**Reference:** `assignments/assignment_02/60198185_HouManIP_Assignment02/bmi.apk`; screenshots in the same folder.

Check:

- 170 cm / 70 kg → BMI 24.22; category depends on the A02 thresholds.
- 160 cm / 80 kg → BMI 31.25.
- Empty field → a message, not a crash.
- Back from the report → the form is still there.

The screenshots in `assignments/assignment_02/...` show the expected screens.

## 6. Common errors

| Symptom | Cause |
|---|---|
| BMI is tiny/huge | Height not divided by 100 |
| Crash on empty | `Double.parseDouble("")` before the empty check |
| Report blank | Extra key mismatch (`height`/`weight`) |
| `ActivityNotFoundException` | `ReportActivity` missing from the manifest |
| Wrong image/category | Thresholds mixed between T02 and the final app |
| `DecimalFormat` comma | Locale-dependent formatting; use a fixed format |

## 7. Exam transfer

Reuse:

- the two-screen explicit Intent + extras pattern
- read/trim/validate/parse before calculating
- the `/100` conversion and a formatted result
- a category → image/advice mapping

Do **not** copy:

- `android.support.*` imports; a fresh exam project is AndroidX
- the A05 age/gender/SQLite/AI code unless the paper asks for it
- the API key or the AI client

## 8. Source gaps

- No A02 source folder; this tour reconstructs the subset from T02 and the A05
  descendant.
- The A02 thresholds and whether prefs were required are not confirmed by a brief.
- The A02 APK/screenshots are the best evidence; use them to check the UI, not the code.

# A02 — BMI: programming-exam card

**Full code tour:** [`../a02_bmi.md`](../a02_bmi.md) · **Other cards:**
[A03](a03_enhanced_bmi_exam.md) · [A04](a04_ai_api_exam.md) ·
[A05](a05_storage_exam.md)


*Copied from the private course checkout (`courses/EE5415_Mobile_Apps/assignments/tutorials/exam/`). Paths such as `projects/BMI/...` refer to that checkout, not to this repo; the same patterns are in `../../solved` and the numbered pages.*

**Use this when** the paper asks for a form, a calculation, and a second screen that
shows the answer. The paper will not ask BMI; the **two-screen flow** is what transfers.

**Bridge from what you know.** If you have used React/Next.js: an Activity is a page
component, the layout XML is its markup, `findViewById` is a ref lookup, and an
`Intent` is `router.push` with props. Rotation is a remount;
`onSaveInstanceState` is the state you carry across it.

**Source status:** the A02 source is not in the repo. The code below is the A05
descendant in `projects/BMI/`; the A02 subset is marked. Line numbers are for this
checkout.

## The whole app in 60 seconds

1. `MainActivity` shows `activity_main.xml`: two text boxes and a button.
2. The user taps the button; Android calls `resultClickHandler`.
3. The handler reads the text, converts it to numbers, and checks them.
4. It packs the numbers into an `Intent` and calls `startActivity`.
5. Android creates `ReportActivity`, which reads the numbers from `getIntent()`,
   calculates BMI, and sets the result `TextView`.

That is the entire app. The sections below explain each step.

**5-minute route:** §1 → §2 → §3 → §4.

## Find it fast

- [1. Two screens, one form](#1-two-screens-one-form)
- [2. Validate before you parse](#2-validate-before-you-parse)
- [3. Send the values](#3-send-the-values)
- [4. Receive and guard](#4-receive-and-guard)
- [5. Show the result](#5-show-the-result)
- [6. Back and return](#6-back-and-return)
- [7. Exam checklist](#7-exam-checklist)
- [8. Do not copy](#8-do-not-copy)

## 1. Two screens, one form

**What it is.** An Android screen is an **Activity**: one Java class plus one layout
XML. This app has two — `MainActivity` (the form) and `ReportActivity` (the result).
“Two screens” means two Activity classes, not two XML files inside one Activity.

**How the pieces connect.**

1. `activity_main.xml` declares the widgets: two `EditText`s (text boxes) and a
   `Button`. The `@+id/...` syntax gives each widget a name that Java can look up.
2. `MainActivity.onCreate` calls `setContentView(R.layout.activity_main)`. That
   **inflates** the XML: Android reads the file and creates the real on-screen objects.
3. `findViewById(R.id.heightET)` searches that inflated tree and returns the widget,
   so the field `vHeight` points at the text box the user sees.
4. `android:onClick="resultClickHandler"` on the button is a shortcut. When the button
   is tapped, Android looks for a `public void resultClickHandler(View)` method on the
   Activity and calls it. No listener object is needed.
5. `ReportActivity` must be listed in `AndroidManifest.xml`. Android refuses to start
   an Activity it cannot find, and throws `ActivityNotFoundException`.

**Why two Activities instead of one screen that swaps text?** The second screen gets
its own back-stack entry, so Back returns to the form with its text still there. It
also keeps result rendering separate from input handling.

**In the exam:** right-click the package → **New → Activity → Empty Views Activity**.
That writes the Java class, the layout and the manifest entry in one step. Add the
manifest line by hand only if you created a plain class.

```xml
<!-- activity_main.xml: inside a vertical LinearLayout -->
<!-- @+id/... creates an id that Java can find -->
<EditText
    android:id="@+id/heightET"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="Height (cm)"
    android:inputType="numberDecimal" />

<EditText
    android:id="@+id/weightET"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="Weight (kg)"
    android:inputType="numberDecimal" />

<Button
    android:id="@+id/reportBtn"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Calculate"
    android:onClick="resultClickHandler" />
```

```java
private EditText vHeight, vWeight;

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);   // inflate the XML
    vHeight = findViewById(R.id.heightET);    // find the widget by id
    vWeight = findViewById(R.id.weightET);
}

// public + exactly one View parameter, or android:onClick fails at click time
public void resultClickHandler(View v) {
    ...
}
```

**Reference:** `projects/BMI/app/src/main/res/layout/activity_main.xml`, lines 43–125
(`heightET` 43, `weightET` 66, `reportBtn` 125; `age`/`gender` in that range are A03);
`android:onClick` at 131.
`projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 137–140
(bindings), 43–97 (`resultClickHandler`).

If you create the second screen as a plain class, add the manifest line yourself:

```xml
<activity android:name=".ResultActivity" android:exported="false" />
```

The result layout must contain the id the code looks up:

```xml
<TextView
    android:id="@+id/result"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:textSize="24sp" />
```

**Reference:** `AndroidManifest.xml`, lines 31–36 (`.ReportActivity`,
`.HistoryActivity`).

**Trap:** `setContentView` must run before `findViewById`. Before inflation the view
tree is empty, so `findViewById` returns `null` and the first use crashes with a
`NullPointerException`.

**Trap:** a typo in `android:onClick` fails only when the button is tapped
(“Could not find method…”). `setOnClickListener` fails at compile time, so it is the
safer choice if you are unsure of the signature.

## 2. Validate before you parse

**What it is.** Turning the user's text into numbers, with checks that stop a crash.

**Why it matters.** `EditText.getText()` always returns a `String`, even when the user
typed letters. `Double.parseDouble` throws `NumberFormatException` for `"abc"` or an
empty string. If that exception escapes the click handler, the app crashes. Worse,
`"NaN"` and `"Infinity"` are accepted by `parseDouble` but are not valid measurements,
so a `<= 0` check alone lets them through.

**How it works, in order.**

1. `trim()` removes spaces at both ends.
2. `isEmpty()` catches the blank field before parsing.
3. `try/catch` converts the text and catches bad input.
4. `isFinite` plus `> 0` rejects `NaN`, `Infinity`, zero and negatives.

**In the exam:** do this before any calculation or Intent. A validation bug is a
crash, and a crash can lose the whole question.

```java
String height = vHeight.getText().toString().trim();
String weight = vWeight.getText().toString().trim();

if (height.isEmpty() || weight.isEmpty()) {
    Toast.makeText(this, "Enter height and weight", Toast.LENGTH_SHORT).show();
    return;
}

double heightCm, weightKg;
try {
    heightCm = Double.parseDouble(height);
    weightKg = Double.parseDouble(weight);
} catch (NumberFormatException e) {
    Toast.makeText(this, "Numbers only", Toast.LENGTH_SHORT).show();
    return;
}

if (!isFinite(heightCm) || !isFinite(weightKg)
        || heightCm <= 0 || weightKg <= 0) {
    Toast.makeText(this, "Enter positive values", Toast.LENGTH_SHORT).show();
    return;
}
```

```java
// elsewhere in the Activity
private static boolean isFinite(double value) {
    return !Double.isNaN(value) && !Double.isInfinite(value);
}
```

**Reference:** `MainActivity.java`, lines 44–72 (validation), 99–101 (`isFinite`).

**Trap:** `Double.parseDouble("NaN")` succeeds, and `NaN <= 0` is false, so a
`<= 0` check alone lets it through. `Infinity` behaves the same way.

## 3. Send the values

**What it is.** An `Intent` is Android's message object: “open this screen and carry
these values.” **Extras** are the key-value pairs inside it.

**How it works.**

1. `new Intent(this, ReportActivity.class)` is **explicit**: it names the exact class.
   An **implicit** Intent names an action such as `ACTION_VIEW` and lets Android pick
   a handler; that is for opening a browser or map, not your own second screen.
2. `putExtra("height", height)` stores a string under a key. `putExtras(bundle)`
   stores several at once.
3. `startActivity(i)` hands the Intent to the system. Android creates or reuses the
   target Activity and calls its `onCreate`.
4. The target reads the same keys from `getIntent()`.

**Why not a static variable?** The system, not your code, creates the second Activity.
A static field is global state that breaks on rotation and process death; extras are
the supported contract between screens.

```java
Intent i = new Intent(this, ResultActivity.class);
i.putExtra("height", height);
i.putExtra("weight", weight);
startActivity(i);
```

The source uses a `Bundle`; either form is fine:

```java
Intent msg = new Intent(this, ReportActivity.class);
Bundle bundle = new Bundle();
bundle.putString("height", height);
bundle.putString("weight", weight);
msg.putExtras(bundle);
startActivity(msg);
```

**Reference:** `MainActivity.java`, lines 89–96.

**Trap:** the key is a string. `"height"` on one side and `"Height"` on the other gives
`null` on the receiving side — and no compile error.

## 4. Receive and guard

**What it is.** The second Activity's `onCreate` reads the extras and validates them
again before using them.

**Why guard twice?** The sender checked them, but the receiver cannot assume that. The
Activity can be launched from a stale notification, a test, or a caller with a typo.
`getExtras()` returns `null` when there are no extras, and `getString` returns `null`
when the key is missing.

**How it works.**

1. `getIntent().getExtras()` gets the bundle.
2. A `null` check calls `finish()` and returns. `finish()` closes this screen and
   returns to the caller; `return` stops the rest of `onCreate`.
3. The parse helper turns `null` or bad text into `0`.
4. A range check rejects `0`, so the screen never renders a meaningless result.

```java
Bundle extras = getIntent().getExtras();
if (extras == null) {
    finish();
    return;
}

double heightCm = parseDouble(extras.getString("height"));
double weightKg = parseDouble(extras.getString("weight"));
if (heightCm <= 0 || weightKg <= 0) {
    finish();
    return;
}
```

```java
private static double parseDouble(String value) {
    try {
        return Double.parseDouble(value);
    } catch (NumberFormatException | NullPointerException e) {
        return 0;
    }
}
```

**Reference:** `ReportActivity.java`, lines 70–82 (guard), 261–267 (`parseDouble`).

**Trap:** `finish()` does not stop the method by itself. Without `return`, the code
below it still runs, often with the `0` values it was supposed to reject.

## 5. Show the result

**What it is.** The calculation and the rendering: number → formatted text →
category → image/advice.

**How it works.**

1. Convert cm to metres: `heightCm / 100.0`. The formula is weight divided by height
   squared.
2. `String.format(Locale.US, "%.2f", bmi)` or `DecimalFormat("0.00")` gives two
   decimals. `Locale.US` forces a dot; the device locale may use a comma.
3. A chain of `if/else` maps the number to a category. The final app uses a `switch`
   on an enum, which is the same idea with named constants.
4. `TextView.setText` shows text; `ImageView.setImageResource` swaps the image.

**In the exam:** if the paper gives thresholds, use them and say which scale you used.
Do not mix the T02 20/25 scale with the Asian 18.5/23/25 scale.

```java
double heightM = heightCm / 100.0;
double bmi = weightKg / (heightM * heightM);

resultView.setText(String.format(Locale.US, "BMI %.2f", bmi));

String category;
int image;
if (bmi < 18.5) {
    category = "Underweight";
    image = R.drawable.bot_thin;
} else if (bmi < 23.0) {
    category = "Normal";
    image = R.drawable.bot_fit;
} else if (bmi < 25.0) {
    category = "Overweight";
    image = R.drawable.bot_fat;
} else {
    category = "Obese";
    image = R.drawable.bot_fat;
}
adviceView.setText(category);
imageView.setImageResource(image);
```

**Reference:** `BmiCalculator.java`, lines 14–16 (formula), 28–39 (adult cutoffs);
`ReportActivity.java`, lines 157–177 (`showAdultResult`). The A02 subset is the
adult-only structure; the cutoffs differ (T02 uses 20/25, the descendant uses the
Asian 18.5/23/25 scale).

**Trap:** height is entered in cm and the formula needs metres — the missing `/100.0`
is the classic wrong answer. `String.format` without `Locale.US` can print a comma
decimal on some devices; the source uses `DecimalFormat("0.00")` at
`ReportActivity.java` line 36.

## 6. Back and return

**What it is.** Back navigation, and the optional “return a value” pattern.

**One-way extras (the normal case).** `startActivity` does not wait for a result. When
the user presses Back, Android pops `ReportActivity` and shows the existing
`MainActivity` instance. Its fields are still there, so no reload is needed.

**If the second screen changes data.** Then the caller needs a result callback:

1. `registerForActivityResult(...)` creates a launcher. It must be registered in
   `onCreate` (before the Activity is started), not inside the click handler.
2. `launcher.launch(intent)` opens the screen.
3. The second screen calls `setResult(RESULT_OK, intent)` and `finish()`.
4. The callback checks `resultCode == RESULT_OK` and `getData() != null` before
   reading.

**In the exam:** use the one-way form unless the paper explicitly says the second
screen must send something back. `startActivityForResult` is deprecated; use the
launcher.

```java
// register in onCreate, not inside the click handler
ActivityResultLauncher<Intent> launcher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                String value = result.getData().getStringExtra("value");
                // use value
            }
        });

launcher.launch(new Intent(this, ResultActivity.class));
```

In the second screen:

```java
setResult(RESULT_OK, new Intent().putExtra("value", value));
finish();
```

**Reference:** generic pattern; not preserved in the A02 source. The app uses
one-way extras at `MainActivity.java` lines 89–96. The fuller example is in the
A03 card, §8.

**Trap:** calling `registerForActivityResult` from the click handler throws
`IllegalStateException`; it must run before the Activity is `STARTED`.

## 7. Exam checklist

- **Build before coding.** A broken template wastes the time budget; run the default
  screen once first.
- **Second Activity in the manifest.** Without it, `startActivity` throws
  `ActivityNotFoundException`.
- **Extra keys match.** A typo produces `null`, not a compile error.
- **Input is checked.** Empty, non-numeric, `NaN`, `Infinity` and non-positive values
  are rejected before the calculation.
- **Back and rotation do not crash.** The form keeps its text; the result screen can
  be recreated.
- **The result is formatted.** Two decimals, with an explicit locale.

## 8. Do not copy

- `android.support.*` imports — a fresh exam project is AndroidX
  (`androidx.appcompat.app.AppCompatActivity`). The old imports fail to resolve.
- The A05 age/gender/SQLite/AI code unless the paper asks for it.
- A threshold table without saying which scale it is.

## Source gaps

- No A02 source folder; this card reconstructs the subset from T02 and the A05
  descendant.
- The A02 thresholds and whether preferences were required are not confirmed by a
  brief. The APK and screenshots under `assignments/assignment_02/` are the best
  evidence for the UI.

# Lesson 00 — Cold start

**Goal:** create an empty Android project, run it, add one button, and see a Toast.
**Time:** 15–25 minutes.
**Do this in a disposable project**, not in this lab. The point is the wizard and the toolchain.

## 1. Create the project

1. Android Studio → **New Project**.
2. Choose **Empty Views Activity** (the XML/View template, not Compose).
3. Name it `ColdStart`.
4. Language: **Java**.
5. Minimum SDK: the template default, or API 21.
6. Finish and wait for **Gradle sync**.

## 2. Run the generated app

Press **Run ▶**, choose the `Pixel_6_Pro_API_33` AVD, and wait for the app.
The generated screen should show “Hello World!”.

Record:

- Gradle sync time
- first launch time
- edit → run time

## 3. Add one button

Open `app/src/main/res/layout/activity_main.xml`. Replace the generated `TextView` with:

```xml
<Button
    android:id="@+id/demo_button"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Tap me" />
```

Open `MainActivity.java` and add this inside `onCreate`, after `setContentView`:

```java
findViewById(R.id.demo_button).setOnClickListener(v ->
        Toast.makeText(this, "It works", Toast.LENGTH_SHORT).show());
```

Add the import:

```java
import android.widget.Toast;
```

Run again and tap the button.

## 4. Checkpoint

- The app launches.
- The button shows “It works”.
- You know where `MainActivity.java` and `activity_main.xml` are.
- You know how to run and where the **Build** window is.

## 5. What just happened

`setContentView(R.layout.activity_main)` inflates the XML into the Activity’s window.
`findViewById(R.id.demo_button)` looks up a view by the id you declared with `@+id/...`.
`setOnClickListener` registers a callback; the lambda runs when the user taps.
`Toast` is a short, non-blocking message.

## 6. Common errors

| Symptom | Cause |
|---|---|
| Gradle sync fails on Java version | Set **Gradle JDK** to JDK 11 (the IDE’s embedded JDK) |
| “SDK location not found” | `local.properties` needs `sdk.dir=...` |
| `Cannot resolve symbol R` | Sync/build failed; check the package and XML ids |
| Emulator never boots | Cold boot is slow; start it before running |
| Button not found | Wrong id, or `findViewById` before `setContentView` |

## 7. Your turn

Change the Toast text to your name, run it, then change the button text in XML and run again.
Do not touch the lab yet; Lesson 01 starts there.

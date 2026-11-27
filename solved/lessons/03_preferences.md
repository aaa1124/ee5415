# Lesson 03 — SharedPreferences + rotation

**Goal:** remember the last bill/people/tip values across rotation and across a fresh
launch, then explain the difference between transient UI state and durable settings.
**Time:** 20–25 minutes.
**You need:** Lesson 01 (the form works).

File: `app/src/main/java/com/example/lab/FormActivity.java`

## 1. What you are building

```text
onCreate  ->  loadPrefs()  ->  fields show last values
onPause   ->  savePrefs()  ->  values survive rotation / close / relaunch
```

`SharedPreferences` is a small private key–value file. It is for settings and last
inputs, not for a list of records.

## 2. Add the constants and methods

Add these constants and methods to `FormActivity`:

```java
private static final String PREFS = "lab";
private static final String KEY_BILL = "bill";
private static final String KEY_PEOPLE = "people";
private static final String KEY_TIP = "tip";

private void loadPrefs() {
    SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
    bill.setText(p.getString(KEY_BILL, ""));
    people.setText(p.getString(KEY_PEOPLE, ""));
    tip.setText(p.getString(KEY_TIP, "10"));
}

private void savePrefs() {
    getSharedPreferences(PREFS, MODE_PRIVATE)
            .edit()
            .putString(KEY_BILL, bill.getText().toString())
            .putString(KEY_PEOPLE, people.getText().toString())
            .putString(KEY_TIP, tip.getText().toString())
            .apply();
}
```

Add the import:

```java
import android.content.SharedPreferences;
```

At the end of `onCreate`, after the fields are bound, call:

```java
loadPrefs();
```

Add the lifecycle save:

```java
@Override
protected void onPause() {
    super.onPause();
    savePrefs();
}
```

## 3. Run checkpoint

1. Start the app; the form loads the defaults (empty bill/people, tip `10`).
2. Enter `100`, `4`, `10`; rotate the emulator (`Ctrl`/`Cmd` + arrow, or the rotate
   button). The values must still be there.
3. Close the app and reopen it. The last values must return.
4. Clear the app’s data (Settings → Apps → EE5415 Test Lab → Storage → Clear data).
   Reopen: the defaults return.

## 4. What just happened

- `getSharedPreferences("lab", MODE_PRIVATE)` opens one private file for this app.
- `apply()` writes to memory now and to disk asynchronously.
- `commit()` writes synchronously and returns a boolean; it can block the UI, so
  `apply()` is the usual choice.
- `getString(key, default)` returns the default when the key is absent.
- Rotation destroys and recreates the Activity, so `onCreate` runs again and
  `loadPrefs` restores the fields. A deliberate close/reopen also restores them.
- `onSaveInstanceState` is for transient UI state after system-initiated recreation;
  it is **not** durable storage and does not survive a deliberate clear/exit.

## 5. Common errors

| Symptom | Cause |
|---|---|
| Values reset on rotation | `loadPrefs` not called, or fields not bound before it |
| Values reset on relaunch | `savePrefs` never called, or wrong key |
| First launch shows the wrong default | Wrong default in `getString` |
| Values overwritten while typing | Saving on every `onResume` and loading too aggressively |
| “Cannot resolve symbol SharedPreferences” | Missing import |

## 6. Your turn

- Change the default tip to `15`.
- Store a “last calculated result” string and show it when the form opens.
- Add a “Reset” button that clears the three keys and the fields.

Do not use preferences for the future list of records; Lesson 04 uses SQLite.

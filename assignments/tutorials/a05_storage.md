> **Copied from the private course checkout.** Original path:
> `courses/EE5415_Mobile_Apps/assignments/tutorials/a05_storage.md`.
> Paths such as `projects/BMI/...` refer to that checkout and do not exist in this
> repo. The same patterns are reproduced in [`solved/`](../../solved) and in pages
> 04 — RecyclerView, 05 — Storage and 06 — Threads.

# Assignment 05 — BMI with storage (code tour)

**Source status:** reliable. The app is in `projects/BMI/`; its `README.md` describes the
storage behavior. **Numbering conflict:** the README calls this “Assignment 07: storage”,
while Canvas and the course guide call it **Assignment 05**. Keep both labels; do not
silently pick one.

**Assignment in one line:** remember the last valid height/age/gender, keep a local SQLite
history of BMI readings, and show the last 30 days as a list and trend chart.

Line numbers below refer to the current checkout; method names are the stable reference.

**TL;DR**

- A05 adds preferences + a SQLite history.
- Key code: `BmiHistoryRepository` (date key, upsert, 30-day query), `MainActivity` (save off UI), `HistoryActivity` (list/chart).
- Same-day submit replaces; opening the report or rotating does not add a row.

**15-minute route:** §3.2 → §3.3 → §3.4 → §3.5. The chart/test sections are reference.

**How to read:** one idea → one code block → one source line → checkpoint.

## 1. What the storage assignment required

From `projects/BMI/README.md`:

- SharedPreferences remember the last valid **height, age and gender**.
- A fresh weight is entered on each cold start.
- One local SQLite history per installation.
- The table uses the **device’s local calendar date** as its primary key and stores the
  **unrounded BMI**.
- Submitting again on the same date **replaces** that day’s reading.
- Opening the report or rotating does **not** create another reading.
- “View BMI Trend” shows the last **30 calendar days**, including today, with a line
  chart and a list of dates/values.
- Older readings remain in the database; the history works offline.

## 2. Reference map

**Path key:** all paths start at `courses/EE5415_Mobile_Apps/`; `...` means
`projects/BMI/app/src/main/java/com/example/bmi` or `projects/BMI/app/src/main/res`.

**`MainActivity.java`** — `projects/BMI/.../MainActivity.java`

- `loadPref`, `savePref` — lines 27–41 — persisted inputs
- `resultClickHandler`, `enqueueHistorySave` — lines 43–97, 103–114 — record/save

**`BmiHistoryRepository.java`** — `projects/BMI/.../data/BmiHistoryRepository.java`

- `save` — lines 49–58 — upsert
- `loadLast30Days` — lines 65–82 — 30-day query
- `HistoryDatabase` — lines 94–109 — schema

**`HistoryActivity.java`** — `projects/BMI/.../HistoryActivity.java`

- `loadHistory` — lines 125–163 — worker → main
- `render`, `bindReadings` — lines 165–300 — list/chart

**Supporting code**

- `BmiRecord.java` — lines 1–12 — row type
- `TrendChartView.java` — lines 1–405 — custom chart
- `res/layout/activity_history.xml` — lines 23–254 — history layout
- `res/layout/item_history_reading.xml` — row layout

**Test**

- `projects/BMI/app/src/androidTest/java/com/example/bmi/data/BmiHistoryRepositoryTest.java` — DB behavior

## 3. Guided tour

### 3.1 Preferences: what survives

`MainActivity` saves height/age/gender, not weight:

```java
private void savePref(String height, String years) {
    SharedPreferences pref = getSharedPreferences("BMI", MODE_PRIVATE);
    pref.edit()
            .putString("height", height)
            .putString("age", years)
            .putInt("gender_position", gender.getSelectedItemPosition())
            .apply();
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 27–31 (`loadPref`) and 34–40 (`savePref`).

`loadPref` runs only when `savedInstanceState == null`, so rotation does not overwrite a
field the user is editing. The weight is cleared on a cold start by design; the user is
expected to enter a fresh measurement.

### 3.2 The schema

`BmiHistoryRepository.HistoryDatabase`:

```java
db.execSQL("CREATE TABLE " + TABLE + " (" + DATE + " TEXT NOT NULL PRIMARY KEY, "
        + BMI + " REAL NOT NULL)");
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/BmiHistoryRepository.java`, lines 94–103 (`HistoryDatabase.onCreate`).

- `TABLE = "bmi_history"`, `DATE = "date"`, `BMI = "bmi"`.
- The date is `yyyy-MM-dd` in the device’s local calendar.
- `REAL` keeps the unrounded BMI; formatting happens in the UI.

A date primary key is what makes “one reading per day” enforceable. If you used an
auto-increment `_id`, you would have to query/delete the previous row yourself.

### 3.3 Upsert: same day replaces

`save` uses `insertWithOnConflict(..., CONFLICT_REPLACE)`:

```java
ContentValues values = new ContentValues(2);
values.put(DATE, record.date);
values.put(BMI, record.bmi);
long rowId = database.getWritableDatabase()
        .insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
if (rowId == -1) {
    throw new SQLException("BMI history insert failed");
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/BmiHistoryRepository.java`, lines 49–58 (`save`).

This is the SQLite equivalent of “insert or update on the primary key.” It keeps one row
per date without a separate `UPDATE` branch.

### 3.4 The 30-day query

`loadLast30Days` builds the window and queries ascending:

```java
String latest = formatDay(now);
Calendar oldest = (Calendar) now.clone();
oldest.add(Calendar.DAY_OF_MONTH, -29);
...
try (Cursor cursor = database.getReadableDatabase().query(TABLE,
        new String[]{DATE, BMI}, DATE + " BETWEEN ? AND ?",
        new String[]{formatDay(oldest), latest}, null, null, DATE + " ASC")) {
    while (cursor.moveToNext()) {
        records.add(new BmiRecord(cursor.getString(0), cursor.getDouble(1)));
    }
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/BmiHistoryRepository.java`, lines 65–82 (`loadLast30Days`).

- 30 days including today = `today - 29`.
- `BETWEEN ? AND ?` with date strings works because `yyyy-MM-dd` sorts lexicographically.
- `ASC` gives oldest → newest for the chart.
- The `Cursor` is closed by try-with-resources.
- Older rows are not deleted; they are outside the query window.

### 3.5 Keep the DB off the UI thread

`MainActivity` creates the record and enqueues it:

```java
BmiRecord record = new BmiRecord(BmiHistoryRepository.today(), bmi);
savePref(height, sAge);
enqueueHistorySave(getApplicationContext(), record);
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 85–87 (record + save + enqueue).

`enqueueHistorySave` uses the repository’s single-thread executor and posts an error
toast to the main thread:

```java
repository.execute(() -> {
    try {
        repository.save(record);
    } catch (SQLException e) {
        mainThread.post(() -> Toast.makeText(appContext,
                R.string.history_save_error, Toast.LENGTH_LONG).show());
    }
});
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/MainActivity.java`, lines 103–114 (`enqueueHistorySave`).

The save happens on submit, not on report open or rotation. That is why those actions do
not create a second reading.

### 3.6 The history screen

`HistoryActivity.loadHistory` reads on the repository executor and posts to the main
handler:

```java
currentRepository.execute(() -> {
    List<BmiRecord> records = currentRepository.loadLast30Days();
    mainHandler.post(() -> {
        if (destroyed) return;
        render(records);
    });
});
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/HistoryActivity.java`, lines 125–163 (`loadHistory`).

`render` filters to the 30-day window, computes the latest/previous change, builds
`TrendChartView.Point`s, and binds the list rows. The screen has loading, error, empty
and content states; a DB failure shows a retry button rather than a blank screen.

### 3.7 Tests

`BmiHistoryRepositoryTest` (androidTest) covers insert/query/upsert behavior on a device.
The repository is injectable with a database name, which is how the test gets an isolated
DB. Unit tests can cover the date/window logic if you extract it.

**Reference:** `projects/BMI/app/src/androidTest/java/com/example/bmi/data/BmiHistoryRepositoryTest.java`.

## 4. Checkpoint

- Enter 170/65 today → BMI 22.49; open the report; history has one row.
- Rotate/reopen the report → still one row for today.
- Submit again today with a different weight → today’s row is replaced, not duplicated.
- Close and reopen the app → the history is still there; no network needed.
- The history shows up to 30 days: the chart is oldest → newest, the list is newest first.
- Empty history shows an empty state, not a crash.

## 5. Common errors

| Symptom | Cause |
|---|---|
| Duplicate rows per day | No date primary key, or plain `insert` instead of upsert |
| Same-day submit does nothing | `CONFLICT_IGNORE` or an `UPDATE` that never runs |
| History empty after restart | DB on `getNoBackupFilesDir` but queried from a different path/name |
| UI freezes | DB work on the main thread |
| Chart/list out of order | Query not `ORDER BY date ASC` |
| Date off by one | Mixing UTC and local calendar dates |
| Cursor leak | Cursor not closed |

## 6. Exam transfer

Reuse:

- a small schema with a stable key
- `insertWithOnConflict(...CONFLICT_REPLACE)` for upsert-by-key
- a `BETWEEN` query over sortable date strings
- one executor for DB work + main-thread post
- a list/chart derived from the same query

Do not copy:

- `android.support.*` imports
- the no-backup database path unless the paper asks for it; a normal
  `SQLiteOpenHelper(context, "app.db", ...)` is enough
- the custom `TrendChartView` unless a chart is explicitly required; a list is usually
  enough for the exam

## 7. Source gaps

- The README labels the assignment “07”; Canvas/study guide says A05. Preserve both.
- The exact brief is not in the repo; the behavior above is from the student’s README
  and source.
- The 30-day window and same-day replacement are the app’s design, not necessarily every
  possible storage brief.

# A05 — Storage: programming-exam card

**Full code tour:** [`../a05_storage.md`](../a05_storage.md) · **Other cards:**
[A02](a02_bmi_exam.md) · [A03](a03_enhanced_bmi_exam.md) ·
[A04](a04_ai_api_exam.md)


*Copied from the private course checkout (`courses/EE5415_Mobile_Apps/assignments/tutorials/exam/`). Paths such as `projects/BMI/...` refer to that checkout, not to this repo; the same patterns are in `../../solved` and the numbered pages.*

**Use this when** the paper says “remember”, “save”, “history”, or “show a list that
survives closing the app”.

**Bridge from what you know.** `SharedPreferences` is `localStorage`; SQLite is a
local Postgres table with SQL you already know; a `Cursor` is a result iterator you
advance with `moveToNext()`.

**Source status:** reliable. The app is `projects/BMI/`; its `README.md` calls the
assignment “Assignment 07”, while Canvas and the course guide call it **A05**. Both
labels are preserved.

## The whole app in 60 seconds

1. `MainActivity` saves height/age/gender in `SharedPreferences`.
2. On submit, it builds a `BmiRecord` with today's date and the BMI.
3. `BmiHistoryRepository` inserts with `CONFLICT_REPLACE` on a date primary key, so a
   second submission on the same day replaces the row.
4. A single executor keeps database work off the UI thread.
5. `HistoryActivity` queries the last 30 calendar days, oldest first.
6. It renders a chart (oldest → newest) and a list (newest first), with loading,
   error, empty and content states.

**5-minute route:** §1 → §2 → §3 → §4.

## Find it fast

- [1. SharedPreferences](#1-sharedpreferences)
- [2. Schema](#2-schema)
- [3. Upsert by key](#3-upsert-by-key)
- [4. Query a window](#4-query-a-window)
- [5. Keep the database off the UI thread](#5-keep-the-database-off-the-ui-thread)
- [6. Render the list](#6-render-the-list)
- [7. Exam checklist](#7-exam-checklist)
- [8. Do not copy](#8-do-not-copy)

## 1. SharedPreferences

**What it is.** A small private key-value store — the Android equivalent of
`localStorage`. It is for settings and last-used values, not for lists or relational
data.

**How it works.**

1. `getSharedPreferences("BMI", MODE_PRIVATE)` opens (or creates) a file private to
   the app. `MODE_PRIVATE` means no other app can read it.
2. `edit()` starts a batch of changes.
3. `putString`/`putInt` add values under string keys.
4. `apply()` saves asynchronously; `commit()` saves synchronously and returns a
   boolean.
5. `getString("height", "")` reads a value, returning the default when the key is
   absent.

**In the exam:** read preferences in `onCreate` only when
`savedInstanceState == null`. On rotation, Android has already restored the view
state; reloading preferences would overwrite what the user is typing.

```java
getSharedPreferences("BMI", MODE_PRIVATE).edit()
        .putString("height", height)
        .putString("age", sAge)
        .putInt("gender_position", gender.getSelectedItemPosition())
        .apply();
```

```java
SharedPreferences p = getSharedPreferences("BMI", MODE_PRIVATE);
vHeight.setText(p.getString("height", ""));
age.setText(p.getString("age", ""));
gender.setSelection(p.getInt("gender_position", 0));
```

**Reference:** `MainActivity.java`, lines 27–41 (`loadPref`, `savePref`).

**Trap:** `apply()` writes asynchronously but is fine for UI settings. `commit()`
blocks the calling thread; use it only when the caller must know the write succeeded.

## 2. Schema

**What it is.** `SQLiteOpenHelper` is a small wrapper that creates and upgrades a
SQLite database file. `onCreate` runs when the file is first created;
`onUpgrade` runs when the version number increases.

**How it works.**

1. The constructor receives a context, a file name, a cursor factory (`null` is
   fine), and a version number.
2. `onCreate(SQLiteDatabase db)` runs the `CREATE TABLE` SQL. It runs **once**, not on
   every open.
3. The table has two columns: `date TEXT` and `bmi REAL`. `date` is the **primary
   key**, so the database itself enforces one row per date.
4. `onUpgrade` is where a schema change goes. If the version stays the same, it is
   never called.

**In the exam:** a single table with a stable key is enough. Do not add a version
column or a migration framework unless the paper asks.

```java
private static final class Db extends SQLiteOpenHelper {
    Db(Context c) {
        super(c, "app.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE history ("
                + "date TEXT NOT NULL PRIMARY KEY, "
                + "bmi REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS history");
        onCreate(db);
    }
}
```

**Reference:** `BmiHistoryRepository.java`, lines 94–109 (`HistoryDatabase`).

**Trap:** the source's `onUpgrade` throws
`IllegalStateException("No BMI history schema migration defined")`. Bumping the
database version without a migration crashes on open. For an exam, `DROP` + recreate
is acceptable during development; say that it loses old data.

## 3. Upsert by key

**What it is.** “Upsert” means insert a row, or replace the existing row with the same
primary key. Here the key is the date, so a second submission on the same day
replaces that day's reading.

**How it works.**

1. `ContentValues` is a map of column name → value. It is the safe way to bind values
   (no string concatenation).
2. `insertWithOnConflict(table, null, values, CONFLICT_REPLACE)` attempts the insert.
   On a duplicate primary key, `REPLACE` deletes the old row and inserts the new one.
3. The return value is the new row ID, or `-1` on failure. Check it.

**Why not `UPDATE` first, then `INSERT`?** That is two statements and a race. The
conflict algorithm does it in one call.

```java
ContentValues v = new ContentValues(2);
v.put("date", date);
v.put("bmi", bmi);

long rowId = db.insertWithOnConflict("history", null, v,
        SQLiteDatabase.CONFLICT_REPLACE);
if (rowId == -1) {
    throw new SQLException("insert failed");
}
```

**Reference:** `BmiHistoryRepository.java`, lines 49–58 (`save`).

**Trap:** a plain `insert()` on a duplicate primary key logs the conflict and returns
`-1`; it does not create a duplicate, and code that ignores the return value looks
like it succeeded. `insertOrThrow()` throws instead. `CONFLICT_IGNORE` keeps the old
value silently; `CONFLICT_REPLACE` is the “same day replaces” behavior the app wants.

## 4. Query a window

**What it is.** A `Cursor` is a pointer to the result rows. You move it with
`moveToNext()` and read columns by index or name.

**How it works.**

1. `db.query(table, columns, selection, selectionArgs, groupBy, having, orderBy)`
   builds the `SELECT`. The `?` placeholders are filled by `selectionArgs`; do not
   concatenate user values into the SQL.
2. `date BETWEEN ? AND ?` is inclusive at both ends.
3. `ORDER BY date ASC` gives oldest → newest, which is the chart order.
4. `try (Cursor c = ...)` closes the cursor automatically, even on an exception.
5. `c.getString(0)`/`c.getDouble(1)` read by column index; the index follows the
   `columns` array.

**In the exam:** 30 days **including today** is `today - 29`, not `-30`.

```java
String latest = formatDay(now);
Calendar oldest = (Calendar) now.clone();
oldest.add(Calendar.DAY_OF_MONTH, -29);

try (Cursor c = db.query("history",
        new String[]{"date", "bmi"},
        "date BETWEEN ? AND ?",
        new String[]{formatDay(oldest), latest},
        null, null, "date ASC")) {
    while (c.moveToNext()) {
        list.add(new BmiRecord(c.getString(0), c.getDouble(1)));
    }
}
```

**Reference:** `BmiHistoryRepository.java`, lines 65–82 (`loadLast30Days`), 84–88
(`formatDay`).

**Trap:** `BETWEEN ? AND ?` works with `yyyy-MM-dd` strings because that format sorts
lexicographically. A format like `dd/MM/yyyy` does not.

**Trap:** an unclosed `Cursor` leaks. Try-with-resources closes it even on an
exception.

## 5. Keep the database off the UI thread

**What it is.** The same background-work pattern as A04: a worker does the query, the
UI thread renders.

**Why it is needed.** A database read/write can take long enough to drop frames. On
Android, slow main-thread work causes an “application not responding” dialog.

**How it works.**

1. `Executors.newSingleThreadExecutor()` creates one worker with a queue, so reads and
   writes run in submission order.
2. `io.execute(() -> { ... })` runs the query on the worker.
3. `new Handler(Looper.getMainLooper())` is bound to the UI thread.
4. `main.post(() -> { ... })` queues the render.
5. A `destroyed` flag, set in `onDestroy`, stops the callback from touching a dead
   Activity.

```java
ExecutorService io = Executors.newSingleThreadExecutor();
Handler main = new Handler(Looper.getMainLooper());

io.execute(() -> {
    List<BmiRecord> rows = repository.loadLast30Days();
    main.post(() -> {
        if (destroyed) {
            return;
        }
        render(rows);
    });
});
```

**Reference:** `HistoryActivity.java`, lines 125–163 (`loadHistory`).

**Trap:** one executor for both reads and writes avoids “read before the insert
finishes” races. The source uses a single static executor in the repository.

**Trap:** post to the main thread for every View change, and check the `destroyed`
flag before touching views after `onDestroy`.

## 6. Render the list

**What it is.** The same rows are shown in two orders: the chart is oldest → newest;
the list is newest first.

**How it works.**

1. The query returns `ASC` for the chart. Keep that list.
2. For the list, walk the same list **backwards**:
   `for (int i = readings.size() - 1; i >= 0; i--)`.
3. `showState(View visible)` makes loading, error, empty and content mutually
   exclusive.
4. An empty result is a valid state, not an error: show “no readings yet”, not a retry
   button.

```java
private void showState(View visible) {
    loadingGroup.setVisibility(visible == loadingGroup ? View.VISIBLE : View.GONE);
    errorGroup.setVisibility(visible == errorGroup ? View.VISIBLE : View.GONE);
    emptyGroup.setVisibility(visible == emptyGroup ? View.VISIBLE : View.GONE);
    contentGroup.setVisibility(visible == contentGroup ? View.VISIBLE : View.GONE);
}
```

**Reference:** `HistoryActivity.java`, lines 165–236 (`render`), 265–300
(`bindReadings`), 302–310 (`showState`).

**Trap:** if you use a `ListView`/`RecyclerView` adapter, changing the backing list
without `notifyDataSetChanged()` leaves the screen stale.

**Trap:** the source builds the list with `removeAllViews()` and inflates row views
manually. That is fine for 30 rows; an adapter is better for an unbounded list.

## 7. Exam checklist

- **Preference keys match between write and read.** A typo returns the default.
- **`onUpgrade` does not throw when the version changes.** Migrate or recreate.
- **The write is an upsert, not a plain insert.** Same-day submission replaces.
- **The window is inclusive and the date format sorts correctly.** `today - 29`,
   `yyyy-MM-dd`.
- **The cursor is closed.** Try-with-resources.
- **Database work is off the main thread.** Executor + main handler.
- **Empty, error and loading states all render.**
- **Rotation does not create a second row.** Save on submit, not on render.

## 8. Do not copy

- The custom `TrendChartView` unless a chart is explicitly required; a list is usually
  enough.
- The `getNoBackupFilesDir` path unless the paper asks; a normal
  `SQLiteOpenHelper(context, "app.db", ...)` is enough.
- `android.support.*` imports.
- The “Assignment 07” label as fact; Canvas says A05.

## Source gaps

- The README labels the assignment “07”; Canvas and the course guide say A05.
- The exact brief is not in the repo; behavior comes from the student's README and
  source.
- The 30-day window and same-day replacement are the app's design, not necessarily
  every storage brief.

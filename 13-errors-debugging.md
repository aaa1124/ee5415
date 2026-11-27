# 13 — Error cookbook: message → cause → fix

**Open this the moment something goes red.** In a three-hour build, ten of these account for almost all lost time.

---

## Build / Gradle

| Message | Cause | Fix |
|---|---|---|
| `Cannot resolve symbol 'R'` | XML error, or a missing/invalid id, or the resource file failed to compile | Open the **Build** tab, find the first XML error. Fix the XML, then **Build → Clean Project** and rebuild |
| `error: resource android:attr/lStar not found` | Old `appcompat`/`core` against a newer SDK | Raise the AndroidX versions in `app/build.gradle`, sync |
| `Plugin [id: 'com.android.application'] was not found` | Wrong repository in `settings.gradle` | Keep `google()` and `mavenCentral()` in both blocks |
| `Minimum supported Gradle version is X` | AGP and Gradle wrapper mismatch | Use the wrapper the wizard generated; do not upgrade mid-exam |
| `Unsupported class file major version` | Wrong JDK | File → Settings → Build → Gradle → **Gradle JDK 11** |
| `Duplicate class ...` | Two libraries provide the same class | Remove one dependency; `implementation` not `api` where possible |
| `Manifest merger failed` / `android:exported needs to be explicitly specified` | API 31+ requires `exported` | Add `android:exported="true"` to the launcher, `false` to the rest |
| `Execution failed for task ':app:mergeDebugResources'` | Bad XML in `res/` | The message names the file and line; fix that file |
| `AAPT: error: resource drawable/x not found` | Referenced a file that is not in `res/drawable` | Create it or fix the reference; file names are lowercase, no dashes |
| `Gradle sync failed: Could not find method implementation()` | Pasted a dependency into the wrong `build.gradle` | Dependencies go in `app/build.gradle`, inside `dependencies { }` |

## Java

| Message | Cause | Fix |
|---|---|---|
| `cannot find symbol: class RecyclerView` | Dependency missing, or no import | Add `androidx.recyclerview:recyclerview`, then `Alt+Enter` on the type |
| `incompatible types: Object cannot be converted to ...` | Raw type or a cast missing | Give the generic type: `List<Note>`, `Adapter<VH>` |
| `non-static variable ... cannot be referenced from a static context` | `static` method touching an Activity field | Remove `static`, or pass the value as a parameter |
| `variable ... is accessed from within inner class; needs to be final or effectively final` | Lambda captures a reassigned local | Copy to a new `final` local before the lambda |
| `missing return statement` | A branch does not return | Return in every path |
| `method does not override ...` | Wrong signature | `@Override` is telling you the name or parameters differ |

## Runtime

| Logcat | Cause | Fix |
|---|---|---|
| `NullPointerException` at `setText` | `findViewById` returned null — wrong id, wrong layout, or `setContentView` after it | Check the id exists in **this** layout and `setContentView` runs first |
| `NullPointerException` in `onBindViewHolder` | Row layout lacks the id | Add `@+id/row_text` to the row XML |
| `Resources$NotFoundException` | Layout/drawable/string missing or misspelled | Check the `R.` reference and the file |
| `ClassCastException` | Wrong widget type for the id | `findViewById` must match the XML tag |
| `IllegalStateException: Could not find method ...` | A layout `android:onClick` names a method that is missing or has the wrong signature | Remove `android:onClick`, use `setOnClickListener`, or add `public void name(View v)` |
| `IllegalStateException: Fragment ... not attached` | Used `getContext()` too early | Move the call into `onViewCreated`/`onCreateView` |
| `IllegalStateException: Can not perform this action after onSaveInstanceState` | Fragment transaction after the Activity was saved | Use `commitAllowingStateLoss()` or move it earlier |
| `android.view.InflateException` | Bad layout: wrong class name, missing attribute, a `View` with a constructor that needs `Context` | The stack trace names the layout line |
| `Activity ... has leaked window` | Dialog/Toast shown after the Activity finished | Check `isFinishing()` before showing |
| `Only the original thread that created a view hierarchy can touch its views` | UI touched from a background thread | Post to `Handler(Looper.getMainLooper())` or `runOnUiThread` |
| `NetworkOnMainThreadException` | HTTP on the UI thread | Move it into an `Executor` |
| `Permission denied (missing INTERNET permission?)` | Permission missing | `<uses-permission android:name="android.permission.INTERNET" />` |
| `Cleartext HTTP traffic to ... not permitted` | HTTP on API 28+ | Use `https://`, or `android:usesCleartextTraffic="true"` only for a lab demo |
| `android.database.sqlite.SQLiteException: no such table` | `onCreate` never ran, or the name differs | Uninstall the app and run again; check the table name string |
| `no such column: x` | Column name mismatch | Use the exact name from `CREATE TABLE` |
| `Index -1 requested` | Cursor moved before `moveToFirst()` | Call `moveToFirst()` and check the boolean |
| `Cannot start service ... app is in background` | Background-start limit on API 26+ | Start it from a visible Activity |
| `MissingForegroundServiceTypeException` | Foreground service without a type on API 34+ | Avoid foreground services; use a background thread |
| `Cannot post notification` / nothing appears | No channel on API 26+, or `POST_NOTIFICATIONS` denied on API 33+ | Create the channel and request the permission |
| `Binary XML file line #N: Error inflating class <unknown>` | Custom view has no `(Context, AttributeSet)` constructor | Add both constructors, or use a standard view |

## Manifest / components

| Message | Cause | Fix |
|---|---|---|
| `Unable to instantiate activity ... ClassNotFoundException` | Activity not in the manifest, or wrong package in `android:name` | Add `<activity android:name=".SecondActivity" android:exported="false" />` |
| `Didn't find class "..." on path: DexPathList` | `applicationId`/namespace mismatch after a copy | Match the package and the manifest name |
| `App has stopped` with no useful line | Missing `super.onCreate` | Call `super.onCreate(savedInstanceState)` first |

## Debugging routine (do this, in order)

1. **Read the first `Caused by:`** — the last one in the chain is rarely the cause.
2. Note the **file and line**; open that line.
3. Reproduce with a **breakpoint** on that line (click the gutter, run **Debug**).
4. If it is layout-related, open **Layout Inspector** or temporarily replace the layout with a single `TextView` to isolate it.
5. Logcat filter: type `package:mine` in the search box, level **Error**.
6. If the app will not build, **Build → Clean Project → Rebuild** once, then read the first error only.

## Ten-minute rule

If a feature is still broken after ten minutes:

- Comment out the failing block, confirm the rest still runs, and keep building.
- Replace the mechanism only where the paper does not name it (a `ListView` instead of a broken RecyclerView is a partial answer; a broken RecyclerView is no answer).
- Never leave the project in a non-building state at the end.

---

Next: [14 — Requirement router](14-requirement-router.md) · [FIND](FIND.md)

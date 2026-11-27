# 17 — Lookup: what to Google when it is not in this repo

**Exam rule, before anything else.** Allowed: Google Search, `developer.android.com`, your own Canvas submissions, printed or handwritten notes. **Not allowed: any AI** — ChatGPT, Gemini, Copilot, Claude, an assistant panel in the IDE, AI autocomplete. No remote access, no USB drives. The stated sanction is an F for the exam. Every row below is a route to the official docs, not a substitute for them.

**Why this page exists.** Pages 00–16 cover the tutorial patterns. The topics below are in the syllabus or the lecture slides but are not drilled here, so if the paper asks for one you must read the docs quickly and implement the smallest version.

## How to search in one line

```text
site:developer.android.com <three or four words from the paper>
```

- `site:` removes 2013 blog posts and `android.support.*` snippets.
- The **`/reference/`** page gives the exact signature, constants and "Added in API level".
- The **`/guide/`**, **`/develop/`** or **`/training/`** page gives the steps and the Gradle dependency.
- Set the code-sample language to **Java** where the page offers a selector. If a page is Kotlin-only, the reference page still lists the Java signature.
- If you do not know the API name, search the paper's own sentence; the first result's breadcrumb usually names the class.

## The table

| Need | Query (paste this) | First page to open | Two-line sketch of the answer |
|---|---|---|---|
| **Google Maps / MapView** | `MapView Android Maps SDK site:developers.google.com` | `developers.google.com/maps/documentation/android-sdk/map` — Maps docs are **not** on `developer.android.com` | Add `com.google.android.gms:play-services-maps`, put `<meta-data android:name="com.google.android.geo.API_KEY" .../>` in the manifest, use a `SupportMapFragment` and `getMapAsync(this)`; `onMapReady(GoogleMap map)` gives markers and camera. Needs an API key **and** Play Services — without both the map is grey, so do not pick this under time pressure. |
| **Custom View / Canvas** | `custom view onDraw Canvas site:developer.android.com` | `developer.android.com/develop/ui/views/layout/custom-views/custom-components` | `class DotView extends View` with `(Context, AttributeSet)`, override `onDraw(Canvas c)` and draw with a `Paint`; call `invalidate()` to redraw and `onMeasure` for size. Add the view to XML by its full class name. |
| **Animation** | `view animation ObjectAnimator site:developer.android.com` | `developer.android.com/develop/ui/views/animations/overview` | One-off: `view.animate().translationX(200f).setDuration(300).start()`. Reusable: a `<translate>` / `<alpha>` file in `res/anim/` loaded with `AnimationUtils.loadAnimation(this, R.anim.x)`. |
| **MediaStore / file sharing** | `MediaStore save image scoped storage site:developer.android.com` | `developer.android.com/training/data-storage/shared/media` (sharing: `developer.android.com/training/secure-file-sharing`) | Insert with `getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)`, then `openOutputStream(uri)`. To share: `FileProvider.getUriForFile(...)`, `ACTION_SEND`, `FLAG_GRANT_READ_URI_PERMISSION`. |
| **WorkManager** | `WorkManager getting started site:developer.android.com` | `developer.android.com/develop/background-work/background-tasks/persistent/getting-started` | Add `androidx.work:work-runtime`; enqueue `new OneTimeWorkRequest.Builder(MyWorker.class).build()` via `WorkManager.getInstance(ctx)`. `MyWorker.doWork()` returns `Result.success()`; constraints go in the request. |
| **DataStore** | `DataStore Preferences site:developer.android.com` | `developer.android.com/topic/libraries/architecture/datastore` | Kotlin-first: `val Context.dataStore by preferencesDataStore("x")`, read/write through a `Flow`. In Java it wants RxJava or Guava — use `SharedPreferences` (page 05) and lose nothing on the marking scheme. |
| **Compose** | `Jetpack Compose tutorial site:developer.android.com` | `developer.android.com/develop/ui/compose/tutorial` | `setContent { Text("Hi") }`, `@Composable` functions, state via `remember { mutableStateOf(0) }`. It is a separate UI toolkit that replaces the XML/Activity view tree; switching a Views project to it mid-exam means rebuilding every screen. |
| **Kotlin coroutines** | `coroutines Android lifecycleScope site:developer.android.com` | `developer.android.com/kotlin/coroutines` | `lifecycleScope.launch { val x = withContext(Dispatchers.IO) { fetch() } }`, then update the UI in the same block. Kotlin only; the Java equivalent is `ExecutorService` + `Handler(Looper.getMainLooper())` (page 06). |
| **Room migrations** | `Room migration site:developer.android.com` | `developer.android.com/training/data-storage/room/migrating-db-versions` | Bump `@Database(version = 2)`, add `Migration(1, 2) { execSQL("ALTER TABLE note ADD COLUMN done INTEGER NOT NULL DEFAULT 0") }`, pass it to `.addMigrations(...)`. `fallbackToDestructiveMigration()` wipes rows — only if the paper does not require keeping them. |
| **Content providers** | `content provider create site:developer.android.com` | `developer.android.com/guide/topics/providers/content-provider-creating` (client: `developer.android.com/guide/topics/providers/content-provider-basics`) | Extend `ContentProvider`, implement `onCreate`, `query`, `insert`, `update`, `delete`, `getType`; declare `<provider android:authorities="com.example.lab.provider" android:exported="false">`. A client reads with `getContentResolver().query(uri, ...)` and a `Cursor`. |

## When the table does not cover it

| Situation | Query | First page |
|---|---|---|
| You know the feature, not the class name | `site:developer.android.com <nouns from the paper>` | `developer.android.com/develop` — browse the matching section |
| You need a signature, constant or return type | `site:developer.android.com reference <ClassName>` | `developer.android.com/reference/...` |
| You need the permission name | `site:developer.android.com Manifest.permission <feature>` | `developer.android.com/reference/android/Manifest.permission` |
| You need the runtime-permission flow | `request permissions site:developer.android.com` | `developer.android.com/training/permissions/requesting` |
| You need the artifact or version | `site:developer.android.com androidx <name> release` | `developer.android.com/jetpack/androidx/releases/<name>` |
| You need a lifecycle or storage decision | `site:developer.android.com <topic> overview` | the matching `/guide/` or `/training/` overview page |

## Rules for using a lookup under exam pressure

1. **Documentation and search only.** No AI, no chat window, no "explain this error" assistant. If you would not do it with a printed page, do not do it with a model.
2. **Timebox: 15 minutes per unknown topic.** Read the dependency line, copy the smallest working shape, run it. If it needs Play Services, an API key or a new Gradle plugin, skip the feature and finish the rest of the paper.
3. **Docs beat snippets.** If a blog or forum answer disagrees with `developer.android.com`, the docs win. Check the "Added in API level" line against `minSdk 21` before pasting.
4. **Do not paste `android.support.*`.** Anything with `android.support` is pre-AndroidX and will not compile in a fresh project; convert the import to `androidx.*` or move on.
5. **Do not add a dependency in the last 30 minutes** unless the feature is already working without it. A sync failure at 11:45 costs more than the feature is worth.

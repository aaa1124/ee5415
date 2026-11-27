# solved/ — reference implementation

A working Android app containing every pattern in this repo. **It compiles.** The marker pages are derived from this project, so the listings match code that has been built at least once.

Package: `com.example.lab`.

```bash
# macOS, JDK 11+ required (AGP 7.3.1 does not run on Java 8)
export JAVA_HOME="/Applications/Android Studio.app/Contents/jre/Contents/Home"
./gradlew :app:assembleDebug
```

`local.properties` is not committed; the wizard or Android Studio creates it.

## Modules and files

| Screen | Class | Pattern |
|---|---|---|
| Launcher | `MainActivity` | Eight buttons, one per drill |
| Form → Result | `FormActivity`, `ResultActivity` | Input, validation, Intent extras, second Activity |
| List | `ListActivity`, `NoteAdapter`, `data/NoteDb` | RecyclerView, adapter, SQLite, delete with a dialog |
| Network | `network/NetworkActivity` | Executor, Handler, raw JSON, `HttpURLConnection` |
| Fragments | `fragments/FragmentsActivity`, `DemoFragment` | Static `FragmentContainerView` + dynamic replace |
| UI | `ui/UiActivity` | Toolbar, options menu, dialog, notification + permission |
| Background | `background/BackgroundActivity`, `DemoService` | Started service, runtime receiver |
| Breadth | `breadth/BreadthActivity` | Spinner, RadioGroup, CheckBox, internal file |
| Testing | `testing/TestingActivity`, `core/SplitCalculator` | Pure calculation + JUnit |

## What is deliberately absent

- No ViewBinding: these listings use `findViewById`, which is faster in a timed build.
- No Room: see `../05-storage-sqlite-preferences-files.md` for the Room variant.
- No images or fonts: text-only so the repo stays light.

## Verification

- `./gradlew :app:assembleDebug` — green.
- `./gradlew :app:testDebugUnitTest` — checks `SplitCalculator.perPerson(100, 4, 10) == 27.5`.

This project is not official course material.

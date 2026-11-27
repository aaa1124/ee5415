# EE5415 — Android build reference

**`github.com/aaa1124/ee5415`** — bookmark this, then open `FIND.md`.

**Purpose.** A search-and-copy reference for the Week 13 programming exam: a new Android app, built from an empty project, at tutorial complexity, in three hours.

**How to use it.** Open [`FIND.md`](FIND.md), press `Ctrl+F`, type the thing you need — `sqlite`, `spinner`, `rotate`, `list blank` — and jump. If you do not know the word, open [`14-requirement-router.md`](14-requirement-router.md) and read the paper sentence.

**One Ctrl+F across everything:** [`ALL.md`](ALL.md).

## Exam rules, in five lines

| | |
|---|---|
| When / where | Week 13 Saturday, 09:00–12:10 (10 min setup + 3 h), B7701, lab PC |
| Allowed | Lecture slides, your own Canvas submissions, Google Search, API docs; hardcopy/PC notes |
| Not allowed | USB drives, any AI generation (ChatGPT, Gemini, Copilot), remote access |
| GitHub | Browsing is allowed; do **not** download or clone a whole project |
| Sanction | AI or remote control = F for the exam |

Confirm anything that matters with the TA or invigilator.

## The three-hour clock

| Time | Do |
|---|---|
| 09:00–09:10 | Setup, start the emulator, open the project |
| 09:10–09:25 | New project, run once, read the whole paper |
| 09:25–10:30 | Core flow: form → validation → result |
| 10:30–11:15 | List + storage |
| 11:15–11:45 | Secondary features |
| 11:45–12:00 | Robustness, final build |
| 12:00–12:10 | Submit and verify |

## Page map

| Page | Use it for |
|---|---|
| [`00-baseline-copy-paste.md`](00-baseline-copy-paste.md) | A complete running app, every file |
| [`01-setup-gradle-manifest.md`](01-setup-gradle-manifest.md) | New project, dependencies, manifest, binding |
| [`02-ui-layouts-widgets.md`](02-ui-layouts-widgets.md) | Layouts, widgets, validation, resources, i18n |
| [`03-activity-intent-navigation.md`](03-activity-intent-navigation.md) | Second screen, extras, result back |
| [`04-recyclerview-list.md`](04-recyclerview-list.md) | Any list: adapter, row, click, delete |
| [`05-storage-sqlite-preferences-files.md`](05-storage-sqlite-preferences-files.md) | Save anything: prefs, files, SQLite, Room |
| [`06-threading-handler-executor.md`](06-threading-handler-executor.md) | Work off the UI thread |
| [`07-network-http-json.md`](07-network-http-json.md) | Fetch and parse JSON |
| [`08-dialogs-menus-notification.md`](08-dialogs-menus-notification.md) | Dialog, menu, notification, drawer |
| [`09-fragments.md`](09-fragments.md) | Static and dynamic fragments |
| [`10-services-broadcast.md`](10-services-broadcast.md) | Service and receiver |
| [`11-lifecycle-state.md`](11-lifecycle-state.md) | Rotation, saved state, back press |
| [`12-architecture.md`](12-architecture.md) | MVP, ViewModel, LiveData |
| [`13-errors-debugging.md`](13-errors-debugging.md) | Error message → cause → fix |
| [`14-requirement-router.md`](14-requirement-router.md) | Paper wording → pattern |
| [`15-walkthroughs.md`](15-walkthroughs.md) | Two complete apps, every file |
| [`16-imports-api-shortcuts.md`](16-imports-api-shortcuts.md) | Imports, API levels, Studio shortcuts |
| [`17-lookup-queries.md`](17-lookup-queries.md) | What to Google when it is not here |
| [`assignments/`](assignments/README.md) | Code tours of A02–A05: how each assignment was built |

## Conventions

- All Java is **AndroidX**. A fresh project is AndroidX; old `android.support.*` code must be converted.
- The package in every listing is `com.example.lab`. Replace it with the package Android Studio generated for your project.
- `00` and `15` are copied from [`solved/`](solved/), a project that compiles. The remaining listings are the same patterns in shorter form.
- Nothing here is official course material; it is a personal reference built from the course's own tutorials and assignments.

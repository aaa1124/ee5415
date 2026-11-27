# 14 — Requirement router: paper sentence → pattern

**Read the whole paper first, underline the requirement verbs, then come here.** Left column is the wording you are likely to see; right column is what to build and where the code is.

## Screens and navigation

| Paper says | Build | Page |
|---|---|---|
| "The app has two screens" / "a detail screen" | Second Activity + explicit Intent | [03](03-activity-intent-navigation.md) |
| "Show the result on a new screen" | `putExtra` + read with a null guard | [03](03-activity-intent-navigation.md) |
| "Return to the first screen" / "Back keeps the data" | `finish()`, or reload in `onResume` | [03](03-activity-intent-navigation.md) |
| "The second screen can add an item to the first" | `registerForActivityResult` + reload from the store | [03](03-activity-intent-navigation.md) |
| "The screen must survive rotation" | `onSaveInstanceState` / restore | [11](11-lifecycle-state.md) |
| "Tabs" / "split screen" | Two fragments or a `ViewPager2` | [09](09-fragments.md) |

## Input and validation

| Paper says | Build | Page |
|---|---|---|
| "The user enters …" | `EditText` with the right `inputType` | [02](02-ui-layouts-widgets.md) |
| "Validate the input" | empty → parse → range → NaN guards, then Toast | [02](02-ui-layouts-widgets.md) |
| "Show an error message" | `Toast` (quick) or `setError` on the field | [02](02-ui-layouts-widgets.md) |
| "Ask before deleting" | `AlertDialog` with positive/negative | [08](08-dialogs-menus-notification.md) |
| "Choose from a list" | `Spinner` + `android:entries` | [02](02-ui-layouts-widgets.md) |
| "Choose one of two/three" | `RadioGroup` + `RadioButton` | [02](02-ui-layouts-widgets.md) |
| "Multiple selections" | `CheckBox` per option | [02](02-ui-layouts-widgets.md) |
| "Pick a date / time" | `DatePickerDialog` / `TimePickerDialog` | [08](08-dialogs-menus-notification.md) |
| "A slider / rating" | `SeekBar` / `RatingBar` | [02](02-ui-layouts-widgets.md) |

## Lists

| Paper says | Build | Page |
|---|---|---|
| "Display a list of …" | RecyclerView + adapter + row | [04](04-recyclerview-list.md) |
| "Each row shows several fields" | Row layout with several ids, bound in `onBind` | [04](04-recyclerview-list.md) |
| "Tap a row to …" | `setOnClickListener` in `onBind` | [04](04-recyclerview-list.md) |
| "Long-press to delete" | `setOnLongClickListener` + confirm dialog + DB delete | [04](04-recyclerview-list.md) |
| "Empty list message" | `TextView` over the RecyclerView, toggled by `getItemCount()` | [04](04-recyclerview-list.md) |
| "Grid" | `GridLayoutManager(this, 2)` | [04](04-recyclerview-list.md) |
| "Two kinds of row" | `getItemViewType` + two holders | [04](04-recyclerview-list.md) |

## Persistence

| Paper says | Build | Page |
|---|---|---|
| "Remember the last …" | SharedPreferences | [05](05-storage-sqlite-preferences-files.md) |
| "Save the entries so they survive restart" | SQLite table + list reload | [05](05-storage-sqlite-preferences-files.md) |
| "Edit an existing entry" | `UPDATE ... WHERE _id = ?` | [05](05-storage-sqlite-preferences-files.md) |
| "The same day replaces the old value" | `CONFLICT_REPLACE` + unique column | [05](05-storage-sqlite-preferences-files.md) |
| "Show the last 30 days" | date-range `WHERE` | [05](05-storage-sqlite-preferences-files.md) |
| "Export to a file" / "read a text file" | `openFileOutput` / `openFileInput` | [05](05-storage-sqlite-preferences-files.md) |
| "Use Room" | entity + DAO + database | [05](05-storage-sqlite-preferences-files.md) |

## Background and network

| Paper says | Build | Page |
|---|---|---|
| "Loading must not freeze the UI" | Executor + Handler | [06](06-threading-handler-executor.md) |
| "Fetch data from the internet" | `HttpURLConnection` GET in an Executor | [07](07-network-http-json.md) |
| "Parse the JSON" | `JSONObject` / `JSONArray` | [07](07-network-http-json.md) |
| "Send data to a server" | POST with a JSON body | [07](07-network-http-json.md) |
| "Handle no connection" | try/catch + offline message + default data | [07](07-network-http-json.md) |
| "Run something when the app is closed" | Service (note the background limits) | [10](10-services-broadcast.md) |
| "React to a system event" | `BroadcastReceiver` | [10](10-services-broadcast.md) |
| "Remind the user" | Notification + channel | [08](08-dialogs-menus-notification.md) |

## Everything else

| Paper says | Build | Page |
|---|---|---|
| "Add a menu" | options menu XML + `onCreateOptionsMenu` | [08](08-dialogs-menus-notification.md) |
| "Navigation drawer" | `DrawerLayout` + `NavigationView` | [08](08-dialogs-menus-notification.md) |
| "Use MVP / MVVM / ViewModel" | Contract + Presenter, or ViewModel + LiveData | [12](12-architecture.md) |
| "Switch language" | `values-zh/strings.xml` + locale | [02](02-ui-layouts-widgets.md) |
| "Support landscape" | `res/layout-land/` | [02](02-ui-layouts-widgets.md) |
| "Save and restore state" | `onSaveInstanceState` | [11](11-lifecycle-state.md) |
| "Unit-test the calculation" | pure static method + JUnit in `src/test` | [16](16-imports-api-shortcuts.md) |
| "Explain your design" | one paragraph: screens → data → storage → threading | [12](12-architecture.md) |

## Decision order when the paper is vague

1. **How many screens?** One Activity unless the paper says otherwise; a second is cheap.
2. **What data enters?** Every field is a validation site.
3. **Where does it go?** In-memory if the paper never says "save"; otherwise storage.
4. **Does a list appear?** RecyclerView, even for three rows.
5. **Does anything load or compute slowly?** Executor, always.
6. **What are the marked features?** Build those first; polish last.

## Phrase → package shortcut

| Word in the paper | Class |
|---|---|
| "record", "entry", "item" | your model class |
| "list", "history", "results" | `RecyclerView` |
| "save", "store", "remember" | `SharedPreferences` or `SQLiteOpenHelper` |
| "delete", "remove" | `DELETE` + confirm dialog |
| "search", "filter" | `LIKE` query or `List` filter |
| "refresh", "reload" | query again, then `submit(...)` |
| "validate" | empty + parse + range |
| "load", "fetch", "download" | `Executor` + HTTP |
| "show a message" | `Toast` |
| "confirm" | `AlertDialog` |

---

Next: [15 — Walkthroughs](15-walkthroughs.md) · [FIND](FIND.md)

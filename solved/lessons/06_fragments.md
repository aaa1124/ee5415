# Lesson 06 — Fragments

**Goal:** understand static and dynamic fragments, replace one at runtime, and put the
transaction on the back stack.
**Time:** 25–35 minutes.
**You need:** a working app; `DemoFragment` and `FragmentContainerView` are already in the lab.

File: `app/src/main/java/com/example/lab/fragments/FragmentsActivity.java`

## 1. What you are building

```text
activity_fragments.xml
├── FragmentContainerView  id=fragments_static   -> DemoFragment (XML)
├── FrameLayout            id=fragments_dynamic  -> empty at first
└── Button                 id=fragments_replace  -> replace the dynamic one
```

A Fragment is a reusable piece of UI with its own lifecycle, hosted by an Activity.
A **static** fragment is declared in XML with `android:name`. A **dynamic** fragment is
added or replaced at runtime with a `FragmentTransaction`.

## 2. Read the static half

Open `activity_fragments.xml`:

```xml
<androidx.fragment.app.FragmentContainerView
    android:id="@+id/fragments_static"
    android:name="com.example.lab.fragments.DemoFragment"
    android:layout_width="match_parent"
    android:layout_height="0dp"
    android:layout_weight="1" />
```

`DemoFragment.onCreateView` inflates `fragment_demo.xml`. That is the whole static
recipe: fully qualified class name, container, layout.

## 3. Implement the dynamic replace

Replace the TODO listener in `FragmentsActivity`:

```java
findViewById(R.id.fragments_replace).setOnClickListener(v ->
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragments_dynamic, new DemoFragment())
                .addToBackStack(null)
                .commit());
```

Order: manager → `beginTransaction` → `replace` → `addToBackStack` → `commit`.
Without `commit`, nothing happens. `addToBackStack` lets Back undo the replacement.

## 4. Run checkpoint

- The top half shows “Demo fragment” from the static container.
- Tap **Replace dynamic fragment**; the bottom half shows another “Demo fragment”.
- Press Back; the bottom half becomes empty again.
- Press Back again; the Activity closes.

## 5. What just happened

- `FragmentContainerView` with `android:name` instantiates the fragment during layout
  inflation. The name must be fully qualified.
- `getSupportFragmentManager()` owns the fragment back stack.
- `replace(containerId, fragment)` removes the current fragment in that container and
  adds the new one.
- `addToBackStack(null)` records the transaction so Back reverses it.
- `commit()` schedules the transaction; it does not run synchronously.

Fragment lifecycle, for reference:

```text
onAttach -> onCreate -> onCreateView -> onViewCreated -> onStart -> onResume
onPause -> onStop -> onDestroyView -> onDestroy -> onDetach
```

`onCreateView` inflates; `onViewCreated` is where the view exists and is safe to
initialize; `onDestroyView` means the view is gone but the fragment object can remain.

## 6. Common errors

| Symptom | Cause |
|---|---|
| `InflateException` / class not found | `android:name` is not fully qualified, or the class is not public |
| Nothing happens on tap | Forgot `commit()` |
| Back exits the app | Forgot `addToBackStack` |
| Crash after rotation | Fragment state not restored, or a non-default constructor |
| `NoSuchMethodException` | Fragment has no public no-arg constructor |

## 7. Your turn

- Create a second fragment with a different layout and a button that swaps between them.
- Add `onViewCreated` and set a click listener there instead of in `onCreateView`.
- Read the guide’s §5.6 for the lifecycle table and the `FragmentContainerView` shape.

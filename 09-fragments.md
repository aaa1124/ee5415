# 09 — Fragments

**Use this page when** the paper says *fragment*, *two panes*, *tabs*, or *reusable screen section*. **Skip it** when two Activities will do — a second Activity is less code and fewer crashes in a timed build.

Every listing uses the package `com.example.lab`. Replace it with the package Android Studio generated, **including the `android:name="com.example.lab.HelloFragment"` strings in XML**. A stale package in `android:name` is the classic `InflateException: Binary XML file ... ClassNotFoundException`.

## 1. Static vs dynamic

| | Static | Dynamic |
|---|---|---|
| Declared in | XML | Java transaction |
| Container | `FragmentContainerView` with `android:name`, or legacy `<fragment>` | `FrameLayout` with an id |
| Use | fixed layout, always visible | swap at runtime, tabs, back stack |
| Find it later | `findFragmentById(R.id.container)` | keep the field, or use a tag |

A Fragment is a reusable piece of UI with its own lifecycle, hosted by an Activity. `getSupportFragmentManager()` owns it. The Fragment lifecycle is tied to the host's, but the callbacks are **not** identical and the Fragment can outlive its view.

## 2. Pattern — a static fragment, complete

**Files:** `res/layout/fragment_hello.xml`, `HelloFragment.java`, `res/layout/activity_fragment_host.xml`, `FragmentHostActivity.java`, plus one manifest entry.

### `res/layout/fragment_hello.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:gravity="center"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/fragment_label"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textSize="20sp" />

    <Button
        android:id="@+id/fragment_button"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Send to activity" />

</LinearLayout>
```

### `HelloFragment.java`

```java
package com.example.lab;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HelloFragment extends Fragment {

    private static final String ARG_TEXT = "arg_text";
    private static final String KEY_CLICKS = "clicks";

    private OnHelloListener listener;
    private TextView label;
    private int clicks;

    /** The host Activity implements this. The Fragment never casts to a concrete Activity. */
    public interface OnHelloListener {
        void onHello(String message);
    }

    /** Use this instead of a constructor with arguments. */
    public static HelloFragment newInstance(String text) {
        HelloFragment fragment = new HelloFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TEXT, text);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnHelloListener) {
            listener = (OnHelloListener) context;
        } else {
            throw new ClassCastException(context.getClass().getName()
                    + " must implement HelloFragment.OnHelloListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // container, false: build the view, do not attach it. The FragmentManager attaches it.
        return inflater.inflate(R.layout.fragment_hello, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        label = view.findViewById(R.id.fragment_label);
        Button button = view.findViewById(R.id.fragment_button);

        Bundle args = getArguments();
        String text = args == null ? "Hello" : args.getString(ARG_TEXT, "Hello");
        label.setText(text);

        if (savedInstanceState != null) {
            clicks = savedInstanceState.getInt(KEY_CLICKS, 0);
        }

        button.setOnClickListener(v -> {
            clicks++;
            if (listener != null) {
                listener.onHello("Clicked " + clicks + " time(s)");
            }
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CLICKS, clicks);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        label = null;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    /** Call from the Activity after findFragmentById. Null-safe: the view may be gone. */
    public void showMessage(String message) {
        if (label != null) {
            label.setText(message);
        }
    }
}
```

### `res/layout/activity_fragment_host.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <androidx.fragment.app.FragmentContainerView
        android:id="@+id/static_container"
        android:name="com.example.lab.HelloFragment"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />

    <TextView
        android:id="@+id/host_output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="8dp"
        android:text="No message yet" />

</LinearLayout>
```

### `FragmentHostActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class FragmentHostActivity extends AppCompatActivity
        implements HelloFragment.OnHelloListener {

    private TextView hostOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragment_host);

        hostOutput = findViewById(R.id.host_output);
    }

    @Override
    public void onHello(String message) {
        hostOutput.setText(message);
    }
}
```

### `AndroidManifest.xml`

```xml
<activity
    android:name=".FragmentHostActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

An app has exactly one `MAIN`/`LAUNCHER` activity. Remove that filter from the generated `MainActivity` (or delete the class). If you keep `MainActivity` as the launcher, drop the filter here, set `android:exported="false"`, and start `FragmentHostActivity` from a button.

<details><summary>Why</summary>

`FragmentContainerView` reads `android:name` during layout inflation and instantiates the Fragment for you. That is the whole static recipe: a container, a fully qualified class name, and a Fragment whose `onCreateView` returns its layout.

`onCreateView` returns the view; `onViewCreated` is where the view exists and where you call `findViewById`. Wiring click listeners in `onCreateView` also works, but `onViewCreated` is the point the course deck names for initialization, and the fragment's saved state is available there.

The interface is a contract: the Fragment says *some host can receive this message*, not *my host is `FragmentHostActivity`*. That keeps the Fragment reusable and testable, and it replaces `getActivity()` casts that return null after detach.

</details>

**What to change**

- Package `com.example.lab` in both Java files **and** in `android:name`. If the class moves to a subpackage, use the full name, e.g. `com.example.lab.ui.HelloFragment`.
- Layout names if yours differ; keep the ids `static_container`, `host_output`, `fragment_label`, `fragment_button` or update the Java.
- Put the `<activity>` entry inside `<application>`.
- Text, sizes, padding: cosmetic.

**Check it works**

1. Launch the app: the top half shows “Hello” and a **Send to activity** button.
2. Tap it: `host_output` changes to “Clicked 1 time(s)”.
3. Tap three times: the count increments (the Fragment instance is alive).
4. Rotate: the label and the count survive; the next tap continues from the old count.
5. Logcat has no `ClassCastException` and no `InflateException`.

**Traps**

- `android:name` needs the **fully qualified** class name. `android:name=".HelloFragment"` is not resolved like a manifest name; write `com.example.lab.HelloFragment`.
- The Fragment class must be `public` and `static` if nested, with a **public no-arg constructor**. The FragmentManager recreates it by reflection after rotation.
- Do not pass constructor arguments. Use `newInstance` + `setArguments` (Section 4).
- `onCreateView` must return the inflated view, not `null`, and must not attach it (Section 6).
- The host must implement the interface or `onAttach` throws `ClassCastException`.
- `findFragmentById` takes the id of the **container**, not the Fragment class. A `null` result usually means the wrong id, or a transaction that has not executed yet.
- If `FragmentContainerView` does not resolve, the project is missing a modern `androidx.fragment`; a fresh Views project has it.

## 3. Pattern — dynamic add, replace, back stack

Replace the layout and the Activity from Section 2 with these two files. The Fragment class does not change.

### `res/layout/activity_fragment_host.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <androidx.fragment.app.FragmentContainerView
        android:id="@+id/static_container"
        android:name="com.example.lab.HelloFragment"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />

    <FrameLayout
        android:id="@+id/dynamic_container"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />

    <TextView
        android:id="@+id/host_output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="8dp"
        android:text="No message yet" />

    <Button
        android:id="@+id/replace"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Replace dynamic fragment" />

</LinearLayout>
```

### `FragmentHostActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class FragmentHostActivity extends AppCompatActivity
        implements HelloFragment.OnHelloListener {

    private static final String KEY_REPLACEMENTS = "replacements";

    private TextView hostOutput;
    private int replacements;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragment_host);

        hostOutput = findViewById(R.id.host_output);

        if (savedInstanceState != null) {
            replacements = savedInstanceState.getInt(KEY_REPLACEMENTS, 0);
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.dynamic_container,
                            HelloFragment.newInstance("Dynamic fragment"))
                    .commit();
        }

        findViewById(R.id.replace).setOnClickListener(v -> {
            replacements++;
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.dynamic_container,
                            HelloFragment.newInstance("Dynamic fragment #" + replacements))
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_REPLACEMENTS, replacements);
    }

    @Override
    public void onHello(String message) {
        hostOutput.setText(message);
    }
}
```

<details><summary>Why</summary>

The order is fixed: `getSupportFragmentManager()` → `beginTransaction()` → `add`/`replace` → optional `addToBackStack` → `commit()`. Without `commit()` nothing happens. `commit()` schedules the work for the next main-loop pass; it does not run inside the click handler.

`replace(containerId, fragment)` removes whatever is in that container and adds the new Fragment. `addToBackStack(null)` records the transaction so the system Back key reverses it; without it, Back finishes the Activity and the user loses the screen.

`if (savedInstanceState == null)` is the rotation guard. On the first launch the FragmentManager has nothing to restore, so you add the initial Fragment. On rotation it restores the back stack itself; adding again would create a second Fragment in the same container.

`replacements` is saved because it is Activity state, not Fragment state. The FragmentManager restores the fragments, but not your counter.

</details>

**What to change**

- The container id `dynamic_container` must match in XML and in both transactions (the `add` and the `replace`); `R.id.dynamic_container` is the id of the `FrameLayout`, never the Fragment class.
- If you only need one swap and no Back, remove `.addToBackStack(null)`.
- If the paper wants “Add”, change `replace` to `add`; then the fragments stack on top of each other in the same container, which is rarely what you want visually.
- To pop in code: `getSupportFragmentManager().popBackStack();`.

**Check it works**

1. Launch: top shows “Hello”, bottom shows “Dynamic fragment”.
2. Tap **Replace dynamic fragment**: the bottom label becomes “Dynamic fragment #1”.
3. Press Back: the bottom returns to “Dynamic fragment”; press Back again: the Activity closes.
4. Rotate after one replace: both fragments and “#1” survive; the next replace gives “#2”.
5. Tap a fragment button: `host_output` updates; no crash.

**Traps**

- Forgetting `commit()` is silent: no error, no change.
- Forgetting `addToBackStack` makes the first Back exit the app.
- Committing after `onSaveInstanceState` throws `IllegalStateException: Can not perform this action after onSaveInstanceState`. For a cosmetic swap, `commitAllowingStateLoss()` exists; do not use it to hide a real ordering bug.
- Adding the initial Fragment without the `savedInstanceState == null` guard duplicates it on rotation.
- `findFragmentById` needs the **container** id for a dynamic Fragment; if it returns `null`, you used the wrong id or the transaction has not executed yet.
- A Fragment on the back stack has no view; its fields that point at views must be nulled in `onDestroyView`.

## 4. Passing data: `setArguments` / `getArguments`

Already used above. The rule:

```java
// create
HelloFragment fragment = HelloFragment.newInstance("Total: 42");
getSupportFragmentManager().beginTransaction()
        .replace(R.id.dynamic_container, fragment)
        .commit();

// read, inside the Fragment
Bundle args = getArguments();
String text = args == null ? "" : args.getString("arg_text", "");
```

<details><summary>Why</summary>

The FragmentManager destroys and recreates Fragments on rotation and process death. It does that by calling the **public no-arg constructor**, so a constructor such as `HelloFragment(String text)` is never called and the text is lost (or the recreation crashes with `InstantiationException`). `setArguments` stores the value in a `Bundle` that the manager saves and hands back through `getArguments()`.

`setArguments` must be called **before** the transaction commits. Calling it on an already-added Fragment throws `IllegalStateException: Fragment already active`.

`getArguments()` can return `null` if the Fragment was created without arguments, so keep the null check.

</details>

**What to change**

- Key names; keep them `private static final` in the Fragment so the Activity and Fragment cannot drift.
- Types: `putInt`/`getInt`, `putString`/`getString`, `putBoolean`/`getBoolean`, `putParcelable`/`getParcelable`. The getter signature must match the putter.
- For a large object, pass an id and reload it; a `Bundle` is not for big data.

**Check it works**

- Create two instances with different strings; each shows its own label after rotation.
- Rotate while the second instance is visible; the label is unchanged.

**Traps**

- `getStringExtra`-style keys are easy to mistype; a wrong key returns the default, not an error.
- Do not put an Activity, a View, or a callback in the arguments: they are not parcelable.

## 5. Fragment → Activity, and Activity → Fragment

The interface in `HelloFragment` is the first direction. The Activity implements it and receives `onHello`.

The reverse direction needs a lookup and a null check:

```java
HelloFragment fragment = (HelloFragment)
        getSupportFragmentManager().findFragmentById(R.id.static_container);
if (fragment != null) {
    fragment.showMessage("From the activity");
}
```

<details><summary>Why</summary>

`findFragmentById` returns the Fragment hosted by that container, or `null` if it is not there (wrong id, not added yet, or removed). The cast is safe only if the id really hosts a `HelloFragment`.

For a Fragment added dynamically, a **tag** is more robust than the container id:

```java
getSupportFragmentManager().beginTransaction()
        .replace(R.id.dynamic_container, HelloFragment.newInstance("Tagged"), "dynamic")
        .commit();

HelloFragment fragment = (HelloFragment)
        getSupportFragmentManager().findFragmentByTag("dynamic");
```

Use one mechanism consistently. Do not call a Fragment method from the Activity while the Fragment's view is destroyed; guard with `isAdded()` or keep the method null-safe as `showMessage` does.

</details>

**What to change**

- The id or tag.
- The method you call; keep it null-safe.

**Check it works**

- The Activity can change the static fragment's label; the change is visible immediately.
- After rotation, the lookup still returns a non-null Fragment (the manager restored it).

**Traps**

- Calling `findFragmentById` in `onCreate` before the transaction commits returns `null`; commit first, or look it up in `onStart`/later.
- `getFragmentManager()` is the framework manager; with AndroidX always use `getSupportFragmentManager()`.
- A cast to the wrong Fragment class throws `ClassCastException` at runtime.

## 6. Fragment lifecycle, in order

| # | Callback | View exists? | Use it for |
|---|---|---|---|
| 1 | `onAttach(Context)` | no | get the host, cast the listener, throw if missing |
| 2 | `onCreate(Bundle)` | no | non-view setup; read `getArguments()` |
| 3 | `onCreateView(...)` | being created | inflate and **return** the root, `container, false` |
| 4 | `onViewCreated(view, saved)` | yes | `findViewById`, listeners, restore state |
| 5 | `onStart()` | yes | visible |
| 6 | `onResume()` | yes | interactive |
| 7 | `onPause()` | yes | release focus/camera |
| 8 | `onStop()` | yes | invisible |
| 9 | `onDestroyView()` | going away | drop view references |
| 10 | `onDestroy()` | no | final cleanup |
| 11 | `onDetach()` | no | drop the host/listener reference |

- **Add order:** 1 → 2 → 3 → 4 → 5 → 6.
- **Teardown order:** 7 → 8 → 9 → 10 → 11.
- **Rotation:** the old Fragment runs 7 → 8 → 9 → 10 → 11 (with `onSaveInstanceState` before 9), then the manager creates a new instance and runs 1 → 2 → 3 → 4 → 5 → 6 with the saved state.
- `onActivityCreated` is deprecated legacy; put that code in `onViewCreated`.

<details><summary>Why</summary>

`onAttach` is the first callback and the only one guaranteed to receive the host `Context`. `onCreate` has no view, so `findViewById` there crashes. `onCreateView` should only inflate; initialization belongs in `onViewCreated`, where the view tree is complete.

`onDestroyView` means the Fragment's view is gone but the Fragment object can still be on the back stack. `onDetach` means the host is gone too. A field holding a `TextView` past `onDestroyView` leaks the old view and can crash if the Fragment is reused.

</details>

**What to change**

- Nothing structural; this table is for choosing the right callback.
- If you need a `Context` before `onAttach`, you cannot; move the code later.

**Check it works**

- Put a `Log.d("LIFE", "onCreateView")` in each callback and rotate; the order in logcat matches the table.
- Press Back from a replaced Fragment; the old view is recreated (`onCreateView` again), which proves `onDestroyView` ran.

**Traps**

- `getActivity()` returns `null` after `onDetach`; the listener pattern avoids most of this.
- `getView()` returns `null` outside `onCreateView`–`onDestroyView`; always null-check it.
- `onDestroyView` can run while the Fragment object stays alive on the back stack; do not assume `onDestroy` follows immediately.

## 7. The inflate trap: always `attachToRoot = false`

```java
// WRONG: attaches the fragment view to the container and returns the container.
return inflater.inflate(R.layout.fragment_hello, container, true);

// RIGHT: builds the view, returns it unattached; the FragmentManager adds it.
return inflater.inflate(R.layout.fragment_hello, container, false);
```

<details><summary>Why</summary>

The third parameter is `attachToRoot`. With `true`, `inflate` adds the inflated view to `container` and returns the **container**, not your layout. The FragmentManager then tries to add the Fragment's view to the same container and you get:

```text
java.lang.IllegalStateException: The specified child already has a parent.
You must call removeView() on the child's parent first.
```

With `false`, the inflater still uses `container` to generate the correct `LayoutParams`, but does not attach anything. That is exactly what a Fragment needs: correct params, no parent.

Passing `null` as the container also avoids the crash, but the root loses the container's layout params, which shows up as wrong sizing or ignored `layout_weight`.

</details>

**What to change**

- Every `onCreateView` and every adapter `onCreateViewHolder`: `(parent, false)`.
- Only a dialog or a custom view that genuinely owns the container uses `true`.

**Check it works**

- The Fragment appears once, sized correctly, with no “specified child already has a parent” in logcat.

**Traps**

- `inflate(..., true)` in a RecyclerView adapter returns the parent and binds the wrong view.
- Using `getContext()` as the container instead of the passed `container` loses the parent's params.
- A Fragment layout with `match_parent` height inside a weighted container can collapse to zero if the container is wrong; check the container, not the inflater.

## 8. `<fragment>` vs `FragmentContainerView`

The legacy form still works:

```xml
<fragment
    android:id="@+id/static_fragment"
    android:name="com.example.lab.HelloFragment"
    android:layout_width="match_parent"
    android:layout_height="0dp"
    android:layout_weight="1" />
```

Prefer `FragmentContainerView` in a new project: it is a real `ViewGroup`, it handles the Fragment's view and animations correctly, and it is what the current AndroidX docs and this course's lab use. Whichever you choose, the rules are the same: `android:name` (not `class`) with the fully qualified name, an id for `findFragmentById`, and no other children inside that container.

**Traps**

- `<fragment>` inside a `ScrollView`/`LinearLayout` with `layout_weight` works, but the tag itself is not a `ViewGroup` you can animate or overlay.
- Do not put both a `FragmentContainerView` with `android:name` and a transaction adding a Fragment to the same id; you get two Fragments in one container.
- The id is on the container. `findFragmentById(R.id.static_fragment)` works for the legacy tag because the tag's id becomes the Fragment id; for a `FragmentContainerView` use the container id.

## 9. Exam checklist

- [ ] `androidx.fragment.app.Fragment`, `getSupportFragmentManager()`.
- [ ] Fragment class is `public`, has a public no-arg constructor, uses `newInstance`.
- [ ] `onCreateView` returns `inflater.inflate(layout, container, false)`.
- [ ] `onViewCreated` does the `findViewById` and listeners.
- [ ] Static: `FragmentContainerView` + fully qualified `android:name`.
- [ ] Dynamic: `beginTransaction().replace(containerId, fragment).addToBackStack(null).commit()`.
- [ ] Rotation guard `if (savedInstanceState == null)` around the initial add.
- [ ] Host implements the listener interface; `onAttach` throws a clear `ClassCastException`.
- [ ] View fields nulled in `onDestroyView`; listener nulled in `onDetach`.
- [ ] If the paper does not mention fragments, use Activities and spend the time on the core flow.

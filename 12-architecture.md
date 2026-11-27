# 12 — Architecture: MVP, ViewModel, LiveData

**Read this first.** A plain `Activity` with `findViewById` is an acceptable answer unless the paper explicitly names an architecture. The course's own guide lists MVP/MVVM/MVI as **low priority for the timed build**; the marks are in a working app, not in a Contract interface for one button. If the paper says “use MVP” or “use MVVM”, build exactly that. If it says nothing, keep the Activity small and finish the features.

Every listing uses `com.example.lab`; replace it with your project package.

## 1. What each pattern is for

| Problem | Pattern | Cost |
|---|---|---|
| One screen, a calculation, no reuse | plain Activity + a model class | lowest |
| The paper names Presenter/Contract, or the Activity mixes UI and logic | MVP | one interface + one class |
| The paper names ViewModel/LiveData, or state must survive rotation | MVVM | one ViewModel + LiveData |
| The paper names MVI, or state is a complex state machine | MVI | highest; avoid in the exam |

All three separate the same three concerns: **Model** (data and rules), **View** (widgets), and a middle object (Presenter or ViewModel). The difference is the direction of the arrows.

## 2. Pattern — MVP, complete

The course's Assignment 04 uses exactly this shape: `ReportContract` (nested `View` and `Presenter`), `ReportPresenter` with `attach`/`detach`, and an Activity that implements `View`.

**Files:** `ConverterContract.java`, `TemperatureConverter.java`, `ConverterPresenter.java`, `ConverterActivity.java`, `res/layout/activity_converter.xml`, one `<activity>` entry.

### `ConverterContract.java`

```java
package com.example.lab;

public interface ConverterContract {

    interface View {
        void showResult(String text);

        void showError(String message);

        void setBusy(boolean busy);
    }

    interface Presenter {
        void attach(View view);

        void detach();

        void convert(String celsiusText);
    }
}
```

### `TemperatureConverter.java` — the model

```java
package com.example.lab;

public final class TemperatureConverter {

    private TemperatureConverter() {
    }

    public static double toFahrenheit(double celsius) {
        return celsius * 9.0 / 5.0 + 32.0;
    }
}
```

### `ConverterPresenter.java`

```java
package com.example.lab;

import android.os.Handler;
import android.os.Looper;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConverterPresenter implements ConverterContract.Presenter {

    private final ExecutorService background = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private ConverterContract.View view;

    @Override
    public void attach(ConverterContract.View view) {
        this.view = view;
    }

    @Override
    public void detach() {
        view = null;
        main.removeCallbacksAndMessages(null);
        background.shutdownNow();
    }

    @Override
    public void convert(String celsiusText) {
        ConverterContract.View current = view;
        if (current == null) {
            return;
        }

        String raw = celsiusText == null ? "" : celsiusText.trim();
        if (raw.isEmpty()) {
            current.showError("Enter a temperature");
            return;
        }

        final double celsius;
        try {
            celsius = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            current.showError("Not a number");
            return;
        }
        if (Double.isNaN(celsius) || Double.isInfinite(celsius)) {
            current.showError("Not a finite number");
            return;
        }

        current.setBusy(true);
        background.execute(() -> {
            // Replace this line with the slow call (network, database) and the shape still holds.
            final double fahrenheit = TemperatureConverter.toFahrenheit(celsius);
            final String text = String.format(Locale.US,
                    "%.1f C = %.1f F", celsius, fahrenheit);
            main.post(() -> {
                if (view == null) {
                    return;
                }
                view.setBusy(false);
                view.showResult(text);
            });
        });
    }
}
```

### `ConverterActivity.java` — the View

```java
package com.example.lab;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ConverterActivity extends AppCompatActivity
        implements ConverterContract.View {

    private EditText celsiusInput;
    private TextView resultView;
    private ProgressBar progress;
    private Button convertButton;
    private ConverterContract.Presenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter);

        celsiusInput = findViewById(R.id.celsius_input);
        resultView = findViewById(R.id.result_view);
        progress = findViewById(R.id.progress);
        convertButton = findViewById(R.id.convert_button);

        presenter = new ConverterPresenter();
        presenter.attach(this);

        convertButton.setOnClickListener(v ->
                presenter.convert(celsiusInput.getText().toString()));
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }

    @Override
    public void showResult(String text) {
        resultView.setText(text);
    }

    @Override
    public void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void setBusy(boolean busy) {
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        convertButton.setEnabled(!busy);
    }
}
```

```xml
<!-- AndroidManifest.xml, inside <application> -->
<activity
    android:name=".ConverterActivity"
    android:exported="false" />
```

Make it the launcher (move the `MAIN`/`LAUNCHER` filter from `MainActivity`) or open it from `MainActivity`.

### `res/layout/activity_converter.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/celsius_input"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Celsius"
        android:inputType="numberDecimal" />

    <Button
        android:id="@+id/convert_button"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Convert" />

    <ProgressBar
        android:id="@+id/progress"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:visibility="gone" />

    <TextView
        android:id="@+id/result_view"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="16dp"
        android:textSize="24sp" />

</LinearLayout>
```

<details><summary>Why</summary>

The Activity knows about widgets and intents; the Presenter knows the rules and the threading; the Model knows only the maths. The Presenter never imports `android.widget` or `R`, so it can be tested with a fake `View` and no emulator.

`attach`/`detach` are the lifecycle seam. The Activity attaches in `onCreate` and detaches in `onDestroy`. After `detach`, a late background result checks `view == null` and is dropped instead of touching a dead Activity. Rotation therefore does not crash; it also does not keep the result, because a new Activity creates a new Presenter. If the paper wants the result to survive rotation, cache it in `onSaveInstanceState` (Assignment 04 does this) or move to a ViewModel.

`setBusy(true)` runs before the background work so the user cannot double-submit. `setBusy(false)` runs only on success; a validation error never set it, so the buttons stay enabled.

The executor is created once per Presenter. `detach` shuts it down, so a Presenter is single-use: one Presenter per Activity instance, never a retained singleton.

</details>

**What to change**

- The `View` methods. Keep them coarse: `showResult`, `showError`, `setBusy`. Do not add `getInputText()`; the Activity passes strings in.
- The model call and validation. Every `parse` needs a `try/catch`, and every number that reaches the UI should be finite.
- The class names and layout ids; the wiring is the same.
- For a colour or visibility change, add a `View` method (`showEmptyState()`), not a `findViewById` inside the Presenter.

**Check it works**

1. Enter `100`, tap **Convert**: “100.0 C = 212.0 F”.
2. Enter `0`: “0.0 C = 32.0 F”.
3. Empty input: Toast “Enter a temperature”; no crash.
4. Enter `abc`: Toast “Not a number”.
5. Rotate: the screen is rebuilt, the result is gone (new Presenter); no crash and no “Activity has leaked” warning.
6. Tap Convert and rotate quickly: no crash after `detach`.

The `ProgressBar` may flash too fast to see, because the work is one multiplication; the busy state is there for the slow call. To watch it, temporarily replace the calculation with `SystemClock.sleep(1000)` on the background thread, then remove it.

**Traps**

- The Presenter must take the `View` interface, not `ConverterActivity`. A concrete Activity in the Presenter defeats the pattern and leaks it.
- Forgetting `detach()` leaves the old Activity referenced until the process dies.
- Calling `setBusy(false)` on an error path that never set it is harmless; calling it after `detach` is not. Guard with the `view == null` check.
- A `Presenter` that returns a value synchronously (`double convert(...)`) is just a model method with extra steps; the seam earns its keep when there is async work or a lifecycle.
- `Locale.US` in `String.format` keeps the decimal point stable. For user-facing text, prefer a string resource with a format argument.

## 3. Pattern — ViewModel + LiveData, complete

**Files:** `CounterViewModel.java`, `CounterActivity.java`, `res/layout/activity_counter.xml`, one `<activity>` entry.

### `CounterViewModel.java`

```java
package com.example.lab;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CounterViewModel extends ViewModel {

    private final MutableLiveData<Integer> count = new MutableLiveData<>(0);

    public LiveData<Integer> getCount() {
        return count;
    }

    public void increment() {
        Integer current = count.getValue();
        count.setValue(current == null ? 1 : current + 1);
    }

    public void reset() {
        count.setValue(0);
    }
}
```

### `CounterActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class CounterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counter);

        TextView countView = findViewById(R.id.counter_view);
        CounterViewModel viewModel =
                new ViewModelProvider(this).get(CounterViewModel.class);

        viewModel.getCount().observe(this, value ->
                countView.setText("Count: " + value));

        findViewById(R.id.counter_add).setOnClickListener(v ->
                viewModel.increment());

        findViewById(R.id.counter_reset).setOnClickListener(v ->
                viewModel.reset());
    }
}
```

```xml
<!-- AndroidManifest.xml, inside <application> -->
<activity
    android:name=".CounterActivity"
    android:exported="false" />
```

### `res/layout/activity_counter.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/counter_view"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Count: 0"
        android:textSize="32sp" />

    <Button
        android:id="@+id/counter_add"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="+1" />

    <Button
        android:id="@+id/counter_reset"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Reset" />

</LinearLayout>
```

<details><summary>Why</summary>

`ViewModelProvider` returns the ViewModel tied to this Activity's `ViewModelStore`. On rotation the Activity is new, the store is not, so `new ViewModelProvider(this).get(...)` returns the **same** `CounterViewModel` with the same count. No Bundle code, no `onSaveInstanceState` for this value.

The Activity re-subscribes in every `onCreate`. `observe(this, ...)` uses the Activity as the `LifecycleOwner`: the observer receives the current value immediately when the owner becomes active, and it is removed automatically in `onDestroy`. That is the “lifecycle-aware” part; you do not unregister by hand.

The ViewModel keeps `MutableLiveData` **private** and exposes `LiveData`. `MutableLiveData` adds `setValue`/`postValue`, which are write operations. Only the ViewModel should write; the View should only read and observe. `LiveData` has `getValue()` and `observe()` but no setters.

`setValue` must run on the main thread. From a worker, use `postValue`, which schedules the update on main.

</details>

**What to change**

- The state type and the methods. A form screen usually has one `MutableLiveData<FormState>` rather than five separate fields.
- The Activity's widgets; the observer updates them.
- In a Fragment, `observe(getViewLifecycleOwner(), ...)` instead of `observe(this, ...)`; `this` is the Fragment's lifecycle, which outlives its view and causes duplicate observers after `onCreateView`.
- If `LiveData` or `ViewModelProvider` does not resolve, add `implementation 'androidx.lifecycle:lifecycle-viewmodel:2.5.1'` and `implementation 'androidx.lifecycle:lifecycle-livedata:2.5.1'` to `app/build.gradle`, then sync.

**Check it works**

1. Tap **+1** three times: “Count: 3”.
2. Rotate: still “Count: 3”, and the buttons still work.
3. Tap **Reset**: “Count: 0”.
4. Press Home, then return: the count is unchanged (same process, same ViewModel).
5. Press Back to leave, reopen: count 0 (the ViewModel was cleared with the Activity).

**Traps**

- A ViewModel must not hold an Activity, a View, or a `Context`. It outlives them. If you need a context, use `AndroidViewModel` with the application context.
- Exposing `MutableLiveData` publicly lets the Activity write state behind the ViewModel's back.
- `observe(this, ...)` in a Fragment is the classic duplicate-observer bug; use `getViewLifecycleOwner()`.
- A ViewModel does **not** survive process death. A count that must survive a kill belongs in `onSaveInstanceState`, preferences, or a database.
- Calling `setValue` from an executor thread throws `IllegalStateException: Cannot invoke setValue on a background thread`; use `postValue`.

## 4. MVP vs MVVM vs MVI

| | MVP | MVVM | MVI |
|---|---|---|---|
| Who updates the UI | Presenter calls `view.showX()` | View observes `LiveData` | View renders one `State` |
| Direction | View ↔ Presenter (two-way) | View → ViewModel → LiveData → View | Intent → Model → State → View (one-way) |
| State lives in | Presenter fields | ViewModel + `LiveData` | one immutable State, replaced per change |
| Rotation | detach/attach by hand; state lost unless cached | ViewModel survives; observer re-attaches | ViewModel survives; state re-rendered |
| Testability | fake `View` | no Android types in the ViewModel | pure state transitions |
| Boilerplate | Contract + Presenter | ViewModel + `LiveData` | Intents + state classes |
| Best for | small/medium, explicit UI calls | medium/large, data-driven UI | large, complex, auditable state |
| Exam cost | about 10 minutes | about 10 minutes | 20+ minutes; do not start it |

MVI's “Intent” is **not** `android.content.Intent`; it is a user-action object. If the paper does not use the term, do not introduce it.

## 5. Repository shape

A repository is the single place that owns data access, so the ViewModel/Presenter does not care whether the data is in memory, SQLite, or HTTP. It is optional for one screen; it pays for itself when two screens need the same records.

```java
package com.example.lab;

import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    public interface Callback<T> {
        void onSuccess(T value);

        void onError(Exception error);
    }

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<String> tasks = new ArrayList<>();

    public void load(Callback<List<String>> callback) {
        io.execute(() -> {
            // Replace with a SQLite query or an HTTP call; keep the copy and the main-thread post.
            List<String> copy = new ArrayList<>(tasks);
            main.post(() -> callback.onSuccess(copy));
        });
    }

    public void add(String task, Callback<Integer> callback) {
        io.execute(() -> {
            tasks.add(task);
            int size = tasks.size();
            main.post(() -> callback.onSuccess(size));
        });
    }

    public void shutdown() {
        io.shutdownNow();
        main.removeCallbacksAndMessages(null);
    }
}
```

Call it from the ViewModel/Presenter; the Activity never touches it directly. In this snippet, `tasks` and `message` are `MutableLiveData` fields of the ViewModel:

```java
repository.load(new TaskRepository.Callback<List<String>>() {
    @Override
    public void onSuccess(List<String> value) {
        tasks.setValue(value);
    }

    @Override
    public void onError(Exception error) {
        message.setValue(error.getMessage());
    }
});
```

<details><summary>Why</summary>

The repository owns the thread switch and the storage detail. The ViewModel calls `load`/`add` and receives the result on the main thread, so its own code has no `Executor` and no `Cursor`. Swapping the `ArrayList` for `SQLiteOpenHelper` or `HttpURLConnection` changes one class.

One worker thread means the `ArrayList` is touched by one thread at a time. If you use a pool, guard the list or use a thread-safe collection. The callback is posted to main so the ViewModel can call `setValue` safely.

`shutdown()` is called from the ViewModel's `onCleared()` or the Activity's `onDestroy`, depending on who owns the repository. Do not keep a static repository that holds an Activity context.

</details>

**What to change**

- The list for your entity (`Note`, `Task`, `Record`) and the storage calls.
- The threading if the repository is only called from an already-background thread; then the executor is redundant.
- The error path: the in-memory version cannot fail; a database or network version can, and that is what `onError` is for.

**Check it works**

- Two screens load the same list and see the same records after an add.
- Adding a record updates the ViewModel through the callback; no `NetworkOnMainThreadException` or `SQLiteException` from the UI thread.

**Traps**

- A repository that returns a `LiveData` and also takes a callback duplicates two mechanisms; pick one.
- Returning the internal `ArrayList` lets callers mutate it off-thread; return a copy (as above) or an immutable list.
- A repository is not a place for UI strings or `Toast`; return data or a typed error.

## 6. Choosing under exam time

| The paper says | Build |
|---|---|
| “Use MVP”, or names Presenter/Contract | Section 2 |
| “Use MVVM”, or names ViewModel/LiveData | Section 3 |
| “Separate logic from the UI” and nothing more | Activity + a model class; add a repository only if two screens share data |
| “MVI”, “unidirectional”, “state” | MVI only if you have practised it; otherwise MVP and state the trade-off |
| Nothing about architecture | plain Activity |

**Plain Activity is a legitimate answer.** The published course material does not state that the programming test requires an architecture, and the study guide ranks architecture as low priority for the build. A clear 150-line Activity that works beats a half-built MVP that does not compile.

Order of work:

1. Make the screen work end to end with `findViewById` and direct calls.
2. If the paper names a pattern, extract it **after** the flow works: copy the logic into the Presenter/ViewModel, make the Activity implement the View or observe the LiveData, then re-run.
3. Do not refactor at 11:40. A working plain Activity scores; a broken refactor does not.

**Traps**

- Do not mix patterns: a Presenter that also exposes `LiveData`, plus a repository that also formats strings, is three half-patterns.
- An interface with one implementation and no test is ceremony; add it because the paper asks, not because it feels professional.
- `ViewModelProvider(this)` inside a lambda or a non-owner object does not compile; keep it in `onCreate`.
- The biggest architecture risk in a timed exam is spending 30 minutes on class diagrams and 20 minutes on the actual feature.

## 7. Exam checklist

- [ ] The paper's architecture word, if any, is matched exactly (MVP → Contract + Presenter; MVVM → ViewModel + LiveData).
- [ ] The Activity contains no business calculation when a Presenter/ViewModel exists.
- [ ] `attach` in `onCreate`, `detach` in `onDestroy`; late results check for a null View.
- [ ] `MutableLiveData` private, `LiveData` exposed, `observe` with the right owner.
- [ ] The ViewModel holds no View, Activity, or Context.
- [ ] State that must survive process death is in the Bundle or storage, not only in the ViewModel.
- [ ] If the paper names no architecture, a plain Activity is finished and running before anything is refactored.

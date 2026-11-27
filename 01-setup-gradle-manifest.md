# 01 — Setup: project, Gradle, manifest, ViewBinding

**Use this page at 09:00**, before any feature code. Goal: a project that builds, installs and shows a screen, with every dependency and manifest entry the later pages assume. Nothing here is feature code.

**Time:** 10 minutes if Gradle and the emulator behave, 25 if they do not. Start both before you read the paper.

> Package in every listing: `com.example.lab`. Replace it with the package your project actually uses: `Ctrl+Shift+F` → `com.example.lab` → replace.

## 0. The order that matters

1. Start the emulator (section 2) — cold boot is the slowest thing in the room.
2. New project, **Empty Views Activity**, Java, minSdk 21 (section 1).
3. Wait for **Gradle sync finished**, then press **Run ▶** on the untouched template (section 11).
4. Paste `app/build.gradle`, **Sync Now**, run again.
5. Paste `AndroidManifest.xml`, run again.
6. Only now write the feature code.

<details>
<summary>Why run before writing code</summary>

- The first build downloads the Android Gradle Plugin and every dependency. That can be 1–5 minutes on a lab image.
- The untouched template proves the SDK, the JDK, the emulator, the manifest and the theme all work.
- If the app fails after you have written 300 lines, you cannot tell whether your code or the environment broke it. The template is your control experiment.
- A shown "Hello World!" also means `R` generated correctly. Most "Cannot resolve symbol R" panics are just a failed build.

</details>

## 1. New project — exact clicks

**File → New → New Project.** Pick the template by what it produces, not by its name in your Studio version:

| Wizard field | Value | Why |
|---|---|---|
| Template | **Empty Views Activity** | XML layouts + `MainActivity.java`. The template called "Empty Activity" in current Studio is **Compose**: no XML layout, Kotlin-first, nothing in this repo applies. |
| Name | `Lab` (or the paper's name) | Sets `rootProject.name`; the package defaults to `com.example.lab` |
| Package name | `com.example.lab` | Every listing here uses it; change it once, everywhere |
| Save location | default | Avoid spaces and OneDrive-synced folders |
| Language | **Java** | Kotlin listings do not paste |
| Minimum SDK | **API 21** | Course baseline; every lab emulator image is above it |
| Build configuration language | **Groovy DSL** (`build.gradle`) | Every Gradle snippet here is Groovy. If the wizard offers only Kotlin DSL, see section 5.5. |

Click **Finish**. Gradle sync starts immediately. Do not edit files while the first sync runs; read the paper instead.

> Older Studio: the template may be named "Empty Activity" and offer a Language dropdown. Choose the one that gives you `activity_main.xml` **and** `MainActivity.java`. If the preview shows Compose code (`setContent { ... }`), you picked the wrong template — go back.

## 2. Emulator / AVD — start it first

1. **Tools → Device Manager**.
2. If a device is listed, press its **▶ Play** button and skip to step 6.
3. **+ → Create Virtual Device**.
4. Category **Phone** → **Pixel 6** → **Next**.
5. Choose a system image at or above your `targetSdk` (API 33/34/35). If it is not downloaded, click **Download** and wait. On an Intel lab PC pick the `x86_64` image; on Apple Silicon pick `arm64-v8a`.
6. **Next → Finish**, then **▶** to boot. Wait for the home screen, not just the boot animation.
7. **Run ▶** (`Shift+F10` / `Ctrl+R`): the device dropdown must show the emulator.

| Symptom | Fix |
|---|---|
| "No devices" when running | The emulator is still booting; wait for the home screen |
| Boot hangs for minutes | Device Manager → **⋮ → Cold Boot Now** |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Device Manager → **⋮ → Wipe Data**, or uninstall the app in the emulator |
| Emulator too slow | Close other AVDs; keep one running for the whole exam |
| No AVD and no system image | Ask the TA immediately; downloading an image can take 10+ minutes |

Keep the emulator running for the whole exam. Do not test on a physical phone: USB debugging and drivers are a time sink.

## 3. The generated `MainActivity` and `R.id.main`

The current **Empty Views Activity** template generates this Java class. Your Studio version may differ by a line or two; the shape is what matters.

```java
package com.example.lab;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
```

The generated `activity_main.xml` therefore has this root:

```xml
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent">
```

**Rules that prevent the classic cold-start failure:**

1. Every screen layout you write keeps `android:id="@+id/main"` on its root. If you replace `activity_main.xml` and drop the id, `R.id.main` no longer exists and the project does not compile.
2. If you write a new layout for a new activity, add the id anyway. It costs one line and keeps any generated inset code working.
3. If you delete the `ViewCompat.setOnApplyWindowInsetsListener(...)` block, also delete the `EdgeToEdge`, `Insets`, `ViewCompat` and `WindowInsetsCompat` imports. Unused imports are warnings; missing ones are errors.
4. Never rename `MainActivity` unless you also update the manifest.

<details>
<summary>Why the inset block exists</summary>

`EdgeToEdge.enable(this)` lets the app draw behind the status and navigation bars. The listener reads the system-bar insets and adds them as padding, so content is not hidden under the clock or the gesture bar. The listener is attached to `findViewById(R.id.main)`, which is why that id is load-bearing. If the id is missing, `findViewById` returns `null` and the call crashes (or the build fails first at `R.id.main`).

</details>

### A complete replacement `MainActivity` (findViewById version)

Use this if you prefer to rewrite the class. It is the same app, with a button and a `TextView`.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView output = findViewById(R.id.output);
        Button go = findViewById(R.id.go);

        go.setOnClickListener(v -> {
            output.setText("Hello from the button");
            Toast.makeText(this, "Tapped", Toast.LENGTH_SHORT).show();
        });
    }
}
```

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Hello World!"
        android:textSize="20sp" />

    <Button
        android:id="@+id/go"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Tap me" />
</LinearLayout>
```

This pair is complete: paste both, run, tap. It deliberately drops the edge-to-edge block, which is fine — the system draws normal insets and nothing is hidden.

## 4. What the wizard made — file tree

```text
Lab/
├── build.gradle                         root build file: plugin versions
├── settings.gradle                      module list + repositories
├── gradle.properties                    AndroidX switch, JVM args
├── local.properties                     sdk.dir — machine-generated, never edit
├── gradlew, gradlew.bat                 wrapper scripts
├── gradle/wrapper/gradle-wrapper.properties   Gradle version — do not edit
├── gradle/libs.versions.toml            newer templates only: version catalog
└── app/
    ├── build.gradle                     module build file: SDK levels, dependencies
    ├── proguard-rules.pro               release shrinking rules — ignore
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml      components, permissions, theme
        │   ├── java/com/example/lab/MainActivity.java
        │   └── res/
        │       ├── layout/activity_main.xml
        │       ├── values/strings.xml
        │       ├── values/colors.xml
        │       ├── values/themes.xml
        │       ├── values-night/themes.xml
        │       ├── drawable/            icons, shapes
        │       ├── mipmap-*/            launcher icons
        │       └── xml/                 backup rules (newer templates)
        ├── test/java/.../ExampleUnitTest.java        JUnit, runs on the JVM
        └── androidTest/java/.../ExampleInstrumentedTest.java   needs a device
```

| File | What it does | Touch it? |
|---|---|---|
| `app/src/main/AndroidManifest.xml` | Declares every activity, service and permission; sets the theme | Yes — every new screen needs an entry |
| `MainActivity.java` | The launcher screen | Yes |
| `res/layout/activity_main.xml` | Its layout; inflated by `setContentView` | Yes |
| `res/values/strings.xml` | `app_name` and any text you want to reuse | Optional |
| `res/values/themes.xml` | App theme; `values-night` is the dark variant | Only if changing the look |
| `app/build.gradle` | `compileSdk`, `minSdk`, dependencies, `buildFeatures` | Yes — dependencies and binding |
| `build.gradle` (root) | Android Gradle Plugin version | No — must match the wrapper |
| `settings.gradle` | `include ':app'`, repositories | No, unless sync fails |
| `gradle.properties` | `android.useAndroidX=true`, JVM memory | Rarely |
| `local.properties` | Absolute path to the Android SDK | Never edit by hand |
| `gradle/wrapper/*` | Which Gradle version runs | Never edit |
| `app/src/test/...` | Local JUnit tests | Optional (page on JUnit) |
| `app/src/androidTest/...` | Instrumented tests, need a device | Optional; can be ignored |

Two different files are called `build.gradle`. In the Android view they appear under **Gradle Scripts** as `build.gradle (Project: Lab)` and `build.gradle (Module: app)`. Editing the wrong one is a classic 10-minute loss.

## 5. Gradle files, complete

### 5.1 Root `build.gradle`

```groovy
// Top-level build file. The plugin version must match the Gradle wrapper.
// Copy the version your wizard generated; 8.5.2 is only an example.
plugins {
    id 'com.android.application' version '8.5.2' apply false
}
```

<details>
<summary>Why not just paste a version</summary>

The Android Gradle Plugin, the Gradle wrapper and the JDK are a matched set. AGP 8.x needs JDK 17 and a recent Gradle; AGP 7.3 needs JDK 11 and Gradle 7.4. Replacing the version in a working project makes sync fail with "Minimum supported Gradle version is ...". If the project already syncs, leave this file alone.

</details>

### 5.2 `settings.gradle`

```groovy
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Lab"
include ':app'
```

### 5.3 `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
```

- `android.useAndroidX=true` is mandatory: every import in this repo is `androidx.*`.
- `nonTransitiveRClass=true` means your `R` contains only **your** resources. A library layout such as `simple_list_item_1` must be written `android.R.layout.simple_list_item_1`. It also means `R.id.*` values can be non-final in AGP 8, so **never `switch` on `R.id.x`** — use `if (id == R.id.x)`.

### 5.4 Module `app/build.gradle` — complete

Before pasting, copy your wizard's `compileSdk` and `targetSdk` numbers over the ones below. The wizard's numbers match the SDK platform actually installed on that PC; a mismatch fails sync with "failed to find target with hash string android-XX".

```groovy
plugins {
    id 'com.android.application'
}

android {
    namespace 'com.example.lab'
    compileSdk 34

    defaultConfig {
        applicationId "com.example.lab"
        minSdk 21
        targetSdk 34
        versionCode 1
        versionName "1.0"

        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }

    buildFeatures {
        viewBinding true
        // Uncomment only if you use <layout> roots (DataBinding):
        // dataBinding true
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'com.google.android.material:material:1.12.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.fragment:fragment:1.8.5'
    implementation 'androidx.activity:activity:1.9.3'

    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.2.1'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.6.1'

    // Room: uncomment both lines, then Sync Now.
    // implementation 'androidx.room:room-runtime:2.6.1'
    // annotationProcessor 'androidx.room:room-compiler:2.6.1'

    // Gson: uncomment, then Sync Now.
    // implementation 'com.google.code.gson:gson:2.11.0'
}
```

> **Older lab image (API 33 only):** use `compileSdk 33` / `targetSdk 33` and `appcompat:1.6.1`, `material:1.9.0`, `fragment:1.6.1`, `activity:1.7.2`, `room:2.5.2`. Those are the newest versions that compile against SDK 33. With a newer SDK installed, the file above works unchanged.

After **any** edit to a Gradle file: **Sync Now** in the banner, or the elephant icon. A build started before sync finishes uses the old configuration.

<details>
<summary>Why these lines exist</summary>

- `namespace` and `applicationId` must both be the package. `namespace` names the generated `R`; `applicationId` is the installed identity. If they differ, imports of `R` break.
- `buildFeatures { viewBinding true }` generates one `XxxBinding` class per layout (section 6). It is a compile-time feature: no extra dependency.
- `minSdk 21` is the course baseline. `targetSdk` changes runtime behaviour (permissions, receiver flags, cleartext HTTP) — keep it at the wizard's number.
- `sourceCompatibility 1.8` is required for lambdas (`v -> ...`). AGP 8 defaults to it, but an older or hand-edited file may not.
- `androidx.activity:activity` is what the generated `EdgeToEdge` call needs. The wizard already pulls it in; the line makes the requirement explicit and survives a dependency rewrite.

</details>

### 5.5 If your project uses `build.gradle.kts`

Convert only the lines you need; do not mix Groovy and Kotlin DSL in one file.

| Groovy | Kotlin DSL |
|---|---|
| `compileSdk 34` | `compileSdk = 34` |
| `minSdk 21` | `minSdk = 21` |
| `targetSdk 34` | `targetSdk = 34` |
| `namespace 'com.example.lab'` | `namespace = "com.example.lab"` |
| `applicationId "com.example.lab"` | `applicationId = "com.example.lab"` |
| `viewBinding true` | `viewBinding = true` |
| `implementation 'a:b:1.0'` | `implementation("a:b:1.0")` |
| `testImplementation 'a:b:1.0'` | `testImplementation("a:b:1.0")` |

Newer wizards also generate `gradle/libs.versions.toml` and lines like `implementation(libs.appcompat)`. Replacing the whole `dependencies { }` block with the literal coordinates above is valid and leaves the catalog unused.

> AGP older than 7.3 does not know `namespace`. In that case keep `package="com.example.lab"` on the `<manifest>` tag and delete the `namespace` line.

## 6. ViewBinding

Generates a type-safe class per layout, so you never call `findViewById` and never get a null from a wrong id. Use it when you have more than three views.

**Gradle** (inside `android { }`, not inside `defaultConfig`):

```groovy
buildFeatures {
    viewBinding true
}
```

Then **Sync Now**.

**Layout** — `res/layout/activity_main.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/input"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Value"
        android:inputType="numberDecimal" />

    <Button
        android:id="@+id/calculate"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Calculate" />

    <TextView
        android:id="@+id/output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="24sp" />
</LinearLayout>
```

**Activity** — `MainActivity.java`:

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.calculate.setOnClickListener(v -> {
            String raw = binding.input.getText().toString().trim();
            if (raw.isEmpty()) {
                Toast.makeText(this, "Enter a value", Toast.LENGTH_SHORT).show();
                return;
            }
            binding.output.setText(raw);
        });
    }
}
```

| Rule | Detail |
|---|---|
| Class name | `activity_main.xml` → `ActivityMainBinding` in `com.example.lab.databinding` |
| Id name | `result_text` → field `resultText` (snake_case becomes camelCase) |
| Inflate | `Binding.inflate(getLayoutInflater())`, then `setContentView(binding.getRoot())` |
| Red symbols | The class is generated at build time: **Build → Make Project** (`Ctrl+F9` / `Cmd+F9`) |
| Insets | If you keep the generated edge-to-edge code, use `binding.getRoot()` instead of `findViewById(R.id.main)` |
| When not to | One or two views; `findViewById` is faster to type, and binding costs a sync |

<details>
<summary>Why binding still needs the layout id</summary>

ViewBinding removes `findViewById` from your code, not from the layout. The generated class looks up views by the ids you declared. A missing `android:id` simply produces no field, and the mistake appears as "cannot find symbol: variable foo" at compile time — earlier and clearer than a runtime null.

</details>

## 7. DataBinding

Same generated classes as ViewBinding, plus `@{...}` expressions in XML. Only worth it if the paper asks for binding expressions or `ObservableField`.

**Gradle:**

```groovy
buildFeatures {
    dataBinding true
}
```

`dataBinding true` also generates the ViewBinding-style classes for every layout, so the `viewBinding true` line from section 5.4 can stay or be removed — leave it on; only `dataBinding true` is required for `@{...}` expressions. Then **Sync Now**.

**Layout** — the `<layout>` tag must be the root, and the real root goes inside it:

```xml
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android">

    <data>
        <variable
            name="title"
            type="String" />
    </data>

    <LinearLayout
        android:id="@+id/main"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/output"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@{title}"
            android:textSize="24sp" />

        <Button
            android:id="@+id/go"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Go" />
    </LinearLayout>
</layout>
```

**Activity:**

```java
package com.example.lab;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.lab.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding binding =
                DataBindingUtil.setContentView(this, R.layout.activity_main);

        binding.setTitle("Hello from DataBinding");
        binding.go.setOnClickListener(v -> binding.setTitle("Tapped"));
    }
}
```

| Rule | Detail |
|---|---|
| Root | `<layout>` first; `xmlns` declarations go on `<layout>` |
| Expression | `android:text="@{title}"`; the variable name becomes `setTitle(...)` |
| Set content | `DataBindingUtil.setContentView(this, R.layout.activity_main)` |
| Without expressions | Plain ViewBinding is simpler; DataBinding adds build time |
| Error "cannot find symbol BR" | The layout has no `<data>` block, or the build has not run |

## 8. `AndroidManifest.xml` — complete

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".ResultActivity"
            android:exported="false" />

        <activity
            android:name=".ListActivity"
            android:exported="false" />

        <activity
            android:name=".network.NetworkActivity"
            android:exported="false" />

        <service
            android:name=".background.DemoService"
            android:exported="false" />
    </application>
</manifest>
```

**Delete** any `<activity>` or `<service>` whose class you have not created. A manifest entry for a missing class still builds, but the app crashes the moment something launches it. `android:name=".ResultActivity"` means `<your package>.ResultActivity`; a class in a subpackage keeps the full path after the dot: `.network.NetworkActivity`.

**Export rules** (`android:exported`):

| Component | Value | Reason |
|---|---|---|
| Launcher activity (has `MAIN`/`LAUNCHER`) | `true` | The system must be able to start it |
| Every other activity | `false` | Only your app starts it with an explicit `Intent` |
| Service | `false` | Only your app starts or binds it |
| Manifest receiver with a custom action | `false` unless another app must send it | Keeps the component private |
| Manifest receiver for a system broadcast | `false` works | The system can still deliver protected broadcasts |

Since `targetSdk 31`, **any component with an `<intent-filter>` must declare `android:exported` explicitly**, or the build fails with `Manifest merger failed: android:exported needs to be explicitly specified`. Components without an intent filter default to `false`; write it anyway for clarity.

**Permissions in this manifest:**

- `INTERNET` — install-time permission, no prompt. Required for any `HttpURLConnection`.
- `POST_NOTIFICATIONS` — install-time declaration, but on API 33+ the user must also grant it at runtime (page 16 has the request block).

**Only if you fetch `http://` URLs** (not `https://`), add this attribute to the `<application>` tag:

```xml
android:usesCleartextTraffic="true"
```

Without it, a plain-HTTP request fails with `Cleartext HTTP traffic to ... not permitted` on `targetSdk 28+`. `https://` needs nothing. The emulator reaches your PC at `http://10.0.2.2:PORT/`.

## 9. Theme

The manifest above uses `Theme.AppCompat.Light.NoActionBar`. That style ships with `appcompat`; no `themes.xml` is needed.

| Theme | Needs | Look | Use when |
|---|---|---|---|
| `Theme.AppCompat.Light.NoActionBar` | appcompat | Light, no action bar, plain widgets | **Default for this repo.** Predictable, no dark-mode surprises |
| `Theme.AppCompat.Light.DarkActionBar` | appcompat | Light + action bar | You use `onCreateOptionsMenu` and want the overflow menu visible |
| `Theme.Material3.DayNight.NoActionBar` | material 1.5+ | Material 3, follows system dark mode | The wizard's default; you use Material widgets |
| `Theme.MaterialComponents.DayNight.NoActionBar` | material | Material 2 | Older templates |

**Minimal `res/values/themes.xml`** (only if you want your own name or colours):

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Lab" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="colorPrimary">#3F51B5</item>
        <item name="colorPrimaryDark">#303F9F</item>
        <item name="colorAccent">#FF4081</item>
    </style>
</resources>
```

Then set `android:theme="@style/Theme.Lab"` in the manifest. If the wizard generated `values-night/themes.xml`, either leave it (it only overrides `Theme.Lab`) or change its parent to the same light theme.

**Three theme traps:**

1. **NoActionBar hides the options menu.** `onCreateOptionsMenu` still runs, but with no action bar there is nowhere to show the items. If the paper asks for a menu, use `Theme.AppCompat.Light.DarkActionBar`, or add a `Toolbar` and call `setSupportActionBar(toolbar)`.
2. **Material widgets need a Material theme.** A `com.google.android.material.button.MaterialButton` (or `MaterialCardView`, `TextInputLayout`) inside an AppCompat theme crashes at inflation with "The style on this component requires your app theme to be Theme.MaterialComponents (or a descendant)". With `Theme.AppCompat`, use plain `Button`, `EditText`, `CardView` from `androidx.cardview`.
3. **DayNight + hardcoded colours = invisible text.** If the emulator is in dark mode and you wrote `android:textColor="#000000"`, black text lands on a dark background. Use a Light theme, or take colours from `?attr/colorOnBackground`.

<details>
<summary>Why the theme name must match the dependency</summary>

`Theme.AppCompat.*` is defined in `appcompat`; `Theme.Material3.*` is defined in `com.google.android.material`. A theme name whose library is missing fails at build time with `resource style/Theme.Material3.DayNight.NoActionBar not found`. That is why replacing the dependencies without checking the manifest theme can break a project that used to run.

</details>

## 10. Package rename

You do not have to rename anything. `com.example.lab` is a placeholder that happens to match a project named `Lab`.

If the paper or the starter project requires another package:

1. In the **Android** view, right-click the package `com.example.lab` under `app/java` → **Refactor → Rename**.
2. Choose **Rename package**, type the new name, click **Refactor**.
3. Open `app/build.gradle` and set **both** `namespace` and `applicationId` to the new package.
4. In the manifest, entries stay relative (`.MainActivity`) — no change needed.
5. In subpackages, `R` must be imported: `import com.example.lab.R;`.

> Rename **before** you write feature code. Renaming after ten files works, but every minute of refactor is a minute not spent on the paper.

## 11. Run once before writing code

Press **Run ▶** (`Shift+F10` / `Ctrl+R`) on the untouched project. Expected: the emulator opens the app and shows "Hello World!".

If it does not:

| Check | Action |
|---|---|
| Device dropdown | The emulator must be listed and booted |
| Build window | Fix the first error; later errors are usually consequences |
| Run configuration | `app` module, `MainActivity` as the default activity |
| Logcat | Filter `package:mine`, look for the red `FATAL EXCEPTION` |
| Gradle sync | Banner says "Sync Now" → click it and wait |

Then paste `app/build.gradle` → **Sync Now** → run again. Then paste the manifest → run again. Each step keeps the app runnable, so a failure is always attributable to the last change.

## 12. Gradle sync failures

| Message (approximate) | Cause | Fix |
|---|---|---|
| `SDK location not found` | `local.properties` missing or wrong | Let Studio write it: **File → Sync Project with Gradle Files**; or set `sdk.dir` to the SDK path from **Tools → SDK Manager** |
| `Unsupported class file major version` / `Android Gradle plugin requires Java 17` | Wrong Gradle JDK | **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** → the embedded JDK (17 for AGP 8, 11 for AGP 7.3) |
| `Could not find com.android.application` | Missing `google()` repository or no network | Check `settings.gradle` repositories; retry sync |
| `Could not resolve androidx...` | Coordinate typo, or Offline mode is on | Fix the line; Gradle panel → toggle **Offline work** off |
| `Plugin [id 'com.android.application', version 'x'] was not found` | Invented plugin version | Restore the wizard's version |
| `failed to find target with hash string android-34` | `compileSdk` platform not installed | **Tools → SDK Manager** → install that platform, or use the installed number |
| `Manifest merger failed: android:exported` | Component with intent-filter missing `android:exported` | Add `android:exported="true"` (launcher) or `"false"` |
| `Duplicate class ...` | Same library twice, or a pasted class with the same name | Delete the duplicate file or dependency line |

## 13. 10-minute cold start checklist

- [ ] 09:00 — Emulator booting (**Device Manager → ▶**)
- [ ] 09:01 — **New Project → Empty Views Activity**, Java, minSdk 21, Groovy DSL
- [ ] 09:02 — Sync running; read the whole paper while it finishes
- [ ] 09:05 — **Run ▶** on the untouched template: "Hello World!" appears
- [ ] 09:06 — Paste `app/build.gradle` (dependencies only), **Sync Now**, run again
- [ ] 09:07 — Paste `AndroidManifest.xml`, run again; fix any missing class entry
- [ ] 09:08 — Confirm `@+id/main` is on the root layout; if you rewrote `MainActivity`, confirm it compiles
- [ ] 09:09 — Create the second activity + layout, add the manifest entry, run it
- [ ] 09:10 — Start the core feature. If it is 09:20 already, skip ViewBinding and use `findViewById`

**If the clock is past 09:20 when the project first builds:** skip binding, skip a second activity until the core flow works, and write one screen that does the main calculation. A running simple app scores; a broken ambitious one does not.

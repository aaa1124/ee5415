# ALL — every page in one file

<!-- 00-baseline-copy-paste.md -->

# 00 — Baseline: a complete app, every file

**Use this when the paper starts and you have an empty screen.** Nine files, about ten minutes, and you have a running project you can grow. Every listing is the whole file.

Replace `com.example.lab` with the package Android Studio generated for your project. Everywhere.

---

## 1. `settings.gradle` (project root)

```groovy
pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "ExamApp"
include ':app'
```

## 2. `build.gradle` (project root)

```groovy
plugins {
    id 'com.android.application' version '7.3.1' apply false
}
```

<details><summary>Why this version</summary>
Android Studio's own new-project wizard writes a version that matches its bundled Gradle. If your lab PC generates a different one, **keep the generated file** — do not paste this over it. This listing exists only so you can see the shape.
</details>

## 3. `app/build.gradle`

```groovy
plugins {
    id 'com.android.application'
}

android {
    namespace 'com.example.lab'
    compileSdk 32

    defaultConfig {
        applicationId "com.example.lab"
        minSdk 21
        targetSdk 32
        versionCode 1
        versionName "1.0"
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
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.4.1'
    implementation 'androidx.fragment:fragment:1.3.6'
    implementation 'androidx.recyclerview:recyclerview:1.2.1'
    testImplementation 'junit:junit:4.13.2'
}
```

Add these only when the paper needs them:

```groovy
    implementation 'com.google.android.material:material:1.6.1'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
```

## 4. `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
```

## 5. `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.DarkActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

Every extra Activity you create needs its own `<activity android:name=".SecondActivity" android:exported="false" />`.

## 6. `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">ExamApp</string>
    <string name="input_hint">Enter a number</string>
    <string name="calculate">Calculate</string>
    <string name="output_default">Result appears here</string>
</resources>
```

## 7. `app/src/main/res/layout/activity_main.xml`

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
        android:hint="@string/input_hint"
        android:inputType="numberDecimal" />

    <Button
        android:id="@+id/calculate"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="@string/calculate" />

    <TextView
        android:id="@+id/output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/output_default"
        android:textSize="24sp" />
</LinearLayout>
```

**Keep `android:id="@+id/main"` on the root.** The generated `MainActivity` calls `findViewById(R.id.main)` for edge-to-edge insets; delete the id and the app can crash on launch.

## 8. `app/src/main/java/com/example/lab/MainActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText input;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        input = findViewById(R.id.input);
        output = findViewById(R.id.output);

        findViewById(R.id.calculate).setOnClickListener(v -> calculate());
    }

    private void calculate() {
        String raw = input.getText().toString().trim();
        if (raw.isEmpty()) {
            Toast.makeText(this, "Enter a value", Toast.LENGTH_SHORT).show();
            return;
        }

        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Not a number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            Toast.makeText(this, "Use a positive number", Toast.LENGTH_SHORT).show();
            return;
        }

        output.setText(String.format(java.util.Locale.US, "%.2f", value * 2));
    }
}
```

## 9. What the wizard already made for you

| Path | What it is |
|---|---|
| `app/src/main/java/.../MainActivity.java` | The launcher Activity |
| `app/src/main/res/layout/activity_main.xml` | Its layout |
| `app/src/main/res/values/themes.xml` | The app theme |
| `app/src/main/res/mipmap-*/ic_launcher*` | The icon |
| `local.properties` | Your SDK path — machine-specific, never commit it |

`local.properties` is generated by the wizard. If you copy a project instead, create it:

```properties
sdk.dir=/Users/you/Library/Android/sdk
```

## Cold start, ten minutes

1. Android Studio → **New Project** → **Empty Views Activity** (not Compose).
2. Name, package, **Java**, minimum SDK **21** → Finish.
3. Start the emulator now, while Gradle syncs.
4. Wait for "Gradle sync finished". **Run once** and see the generated screen.
5. Replace `activity_main.xml` and `MainActivity` with §7 and §8.
6. Run again. You now have the baseline.

## Traps

- Creating the project on a never-built SDK: if sync fails, open **SDK Manager** and install the missing platform; do not change AGP mid-exam.
- "Empty Activity" (Compose) has no XML layout. Choose **Empty Views Activity**.
- A fresh project is AndroidX. Old tutorial code with `android.support.*` will not compile; convert the imports.
- `setContentView` before `findViewById`, always.

---

Next: [04 — RecyclerView](04-recyclerview-list.md) · [03 — Intents](03-activity-intent-navigation.md) · [FIND](FIND.md)


---

<!-- 01-setup-gradle-manifest.md -->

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


---

<!-- 02-ui-layouts-widgets.md -->

# 02 — UI layouts and widgets

**Package.** Every listing uses `com.example.lab`. Replace it with the package Android Studio generated (shown in `MainActivity.java` and as `namespace` in `app/build.gradle`).

**Assumed settings:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById` — no ViewBinding.

**How to use this page.** Each layout file listing is a complete replacement for `res/layout/activity_main.xml`. Each full Java listing is a complete replacement for `MainActivity.java`. Copy one section, run it, move on. No manifest edit is needed because `MainActivity` is already the launcher. Per-widget blocks are the exact XML element or Java lines to paste into an existing layout or the complete class; the full widget files are in [Widget playground](#widget-playground-complete-files).

**Ctrl+F:** linear layout · relative · frame · table · scrollview · constraint · textview · edittext · inputtype · button · imageview · checkbox · radiogroup · spinner · switch · seekbar · ratingbar · progressbar · calendarview · datepicker · validation · toast · snackbar · dp sp · 0dp · landscape · values-zh · shape · setimageresource · strings

## strings.xml (all keys used here)

`res/values/strings.xml` — copy this once. Every `@string/...` below resolves against it.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">UI Lab</string>

    <string name="hint_name">Your name</string>
    <string name="btn_hello">Say hello</string>
    <string name="msg_hello">Hello from the layout</string>
    <string name="msg_required">Required</string>

    <string name="label_email">Email</string>
    <string name="hint_email">name@example.com</string>
    <string name="btn_send">Send</string>

    <string name="label_overlay">Overlay label</string>
    <string name="cd_star">Star image</string>
    <string name="cd_heart">Heart image</string>

    <string name="col_item">Item</string>
    <string name="col_price">Price</string>

    <string name="body_scroll">Line 1: a ScrollView has exactly one direct child.\nLine 2: put a LinearLayout inside for a long column.\nLine 3: the child scrolls when it is taller than the screen.\nLine 4: add more lines to test scrolling.\nLine 5: the last line is reachable.</string>

    <string name="title_constraint">ConstraintLayout</string>
    <string name="btn_continue">Continue</string>

    <string name="title_widgets">Widgets</string>
    <string name="label_textview">A TextView shows text.</string>
    <string name="hint_age">Age</string>
    <string name="btn_read">Read all widgets</string>
    <string name="check_agree">I agree</string>
    <string name="radio_small">Small</string>
    <string name="radio_large">Large</string>
    <string name="switch_wifi">Wi-Fi</string>
    <string name="size_small">Small</string>
    <string name="size_medium">Medium</string>
    <string name="size_large">Large</string>

    <string name="hint_bill">Bill amount</string>
    <string name="hint_people">People</string>
    <string name="hint_tip">Tip %</string>
    <string name="btn_calculate">Calculate</string>
    <string name="msg_empty">Fill all fields</string>
    <string name="msg_bad_number">Numbers only</string>
    <string name="msg_positive">Use positive values</string>
    <string name="msg_saved">Saved</string>
    <string name="action_undo">UNDO</string>

    <string name="title_calendar">CalendarView</string>
    <string name="title_datepicker">DatePicker</string>

        <string name="hint_note">Note</string>
    <string name="btn_save_note">Save note</string>
    <string name="status_ready">Ready</string>

</resources>
```

**What to change:** keep `app_name`; rename or add keys, but never delete a key a layout still references.
**Check it works:** `strings.xml` has no red underline and the app builds after a layout edit.
**Traps:**
- Apostrophes must be escaped: `Don\'t`.
- The resource name must match the `name` attribute exactly.
- A key present only in `values-zh` does not exist for an English device.

<details><summary>Why</summary>

Strings live outside the layout so one XML serves every locale and a missing translation is visible.

</details>

## Drawables: shape and vector icons

### Shape drawable (rounded card)

`res/drawable/bg_card.xml` — a complete drawable.

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="12dp" />
    <stroke
        android:width="1dp"
        android:color="#BDBDBD" />
</shape>
```

Apply it with `android:background="@drawable/bg_card"`; the playground `output` below already uses it.

**What to change:** `solid` colour, `corners` radius, `stroke` width/colour.
**Check it works:** the TextView has a white rounded rectangle with a grey border and a shadow.
**Traps:**
- `android:background` on a `Button` replaces the theme's button shape; use a `TextView`/`LinearLayout` card, or `android:backgroundTint` for buttons.
- `elevation` needs a background to cast a shadow; it is API 21+.
- A shape's `<padding>` adds to the view's `android:padding`; prefer one of them.

<details><summary>Why</summary>

A shape drawable is resolution-independent XML: one file draws at any density.

</details>

### Vector drawables (ic_star, ic_heart)

`res/drawable/ic_star.xml` — a complete vector.

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFC107"
        android:pathData="M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z" />
</vector>
```

`res/drawable/ic_heart.xml` — a complete vector.

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#E91E63"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

**What to change:** `fillColor`, `viewportWidth`/`viewportHeight`, `width`/`height`.
**Check it works:** `@drawable/ic_star` previews as a yellow star in the layout editor.
**Traps:**
- `pathData` is a compact path string; a missing comma or letter breaks the build.
- Vector drawables are native on API 21+, so no extra library is needed.
- `android:width`/`height` is the intrinsic size; `ImageView` `scaleType` decides the drawn size.

<details><summary>Why</summary>

A vector is a path plus a viewport, rasterised at the requested size; one file replaces five PNG buckets.

</details>

## LinearLayout (vertical form)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/name"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="@string/hint_name"
        android:inputType="textPersonName"
        android:maxLines="1" />

    <Button
        android:id="@+id/say_hello"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/btn_hello" />

    <TextView
        android:id="@+id/output"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/msg_hello"
        android:textSize="18sp" />
</LinearLayout>
```

`MainActivity.java` — complete file.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText name = findViewById(R.id.name);
        TextView output = findViewById(R.id.output);

        findViewById(R.id.say_hello).setOnClickListener(v -> {
            String text = name.getText().toString().trim();
            if (text.isEmpty()) {
                name.setError(getString(R.string.msg_required));
                return;
            }
            output.setText(getString(R.string.msg_hello) + ": " + text);
        });
    }
}
```

**What to change:** `orientation`, `padding`, the ids, and the `@string/...` labels.
**Check it works:** Run; type a name, tap **Say hello**, and the output line ends with the name.
**Traps:**
- `orientation` defaults to `horizontal`; a form needs `vertical`.
- `layout_weight` shares only the space left after fixed sizes; it is not a percentage.
- Margin is outside the view; padding is inside. Mixing them up shifts the wrong box.

<details><summary>Why</summary>

`LinearLayout` measures children along one axis; two or three levels are cheap, deep nesting is not.

</details>

## RelativeLayout (label and field)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp">

    <TextView
        android:id="@+id/label_email"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="@string/label_email"
        android:textSize="16sp" />

    <EditText
        android:id="@+id/email"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_below="@id/label_email"
        android:layout_marginTop="4dp"
        android:hint="@string/hint_email"
        android:inputType="textEmailAddress"
        android:maxLines="1" />

    <Button
        android:id="@+id/send"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_below="@id/email"
        android:layout_alignParentEnd="true"
        android:layout_marginTop="16dp"
        android:text="@string/btn_send" />
</RelativeLayout>
```

**What to change:** the `layout_below`/`layout_alignParentEnd` rules; ids referenced with `@id/...` must already be declared above.
**Check it works:** the field sits under the label, the button is under the field on the right edge.
**Traps:**
- A child with `layout_width="match_parent"` ignores `layout_toEndOf`; it still spans the parent and overlaps the label.
- Reference an id above with `@id/name`; `@+id/name` creates a second declaration.
- `layout_alignParentEnd` is API 17+; fine at `minSdk 21`.

<details><summary>Why</summary>

`RelativeLayout` positions each child against the parent or a sibling; the rules are order-sensitive.

</details>

## FrameLayout (stacked views)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:padding="16dp">

    <ImageView
        android:id="@+id/photo"
        android:layout_width="match_parent"
        android:layout_height="240dp"
        android:background="#EEEEEE"
        android:contentDescription="@string/cd_star"
        android:scaleType="centerInside"
        android:src="@drawable/ic_star" />

    <TextView
        android:id="@+id/overlay"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|start"
        android:layout_margin="12dp"
        android:background="#99000000"
        android:padding="8dp"
        android:text="@string/label_overlay"
        android:textColor="#FFFFFF" />

</FrameLayout>
```

**What to change:** `layout_gravity` on the overlay; the first child is the back layer.
**Check it works:** the label sits over the bottom-left corner of the image.
**Traps:**
- Children stack in document order; the last one is on top.
- `layout_gravity` positions the child inside the FrameLayout; `gravity` positions content inside the child.
- A `wrap_content` FrameLayout sizes itself to its largest child; `match_parent` fills the screen.

<details><summary>Why</summary>

`FrameLayout` stacks children at one origin; `layout_gravity` moves each one.

</details>

## TableLayout (rows and columns)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<TableLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp"
    android:stretchColumns="1">

    <TableRow>
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="@string/col_item"
            android:textStyle="bold" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="@string/col_price"
            android:textStyle="bold" />
    </TableRow>

    <TableRow>
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="Apple" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="1.20" />
    </TableRow>

    <TableRow>
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="Bread" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:padding="8dp"
            android:text="2.50" />
    </TableRow>
</TableLayout>
```

**What to change:** `stretchColumns` (0-based column index), row cells, `padding`.
**Check it works:** two aligned columns; the price column absorbs the spare width.
**Traps:**
- Direct children of `TableLayout` should be `TableRow`; a bare view becomes a one-cell row.
- Column count is the widest row; a short row leaves empty cells.
- `stretchColumns` is a column index list, not a boolean.

<details><summary>Why</summary>

`TableLayout` aligns rows by their widest cell; for a real list use `RecyclerView`.

</details>

## ScrollView (one-child rule)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/body"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:lineSpacingExtra="8dp"
            android:text="@string/body_scroll"
            android:textSize="16sp" />
    </LinearLayout>
</ScrollView>
```

**What to change:** the inner `LinearLayout` content; keep exactly one direct child.
**Check it works:** shorten the emulator window or add lines; the text scrolls inside the page.
**Traps:**
- Two direct children fail at inflation: `ScrollView can host only one direct child`.
- A child with `match_parent` height fills the viewport and cannot scroll; use `wrap_content`.
- `ScrollView` scrolls vertically only; use `HorizontalScrollView` for width.

<details><summary>Why</summary>

`ScrollView` measures its one child unbounded, then shows a window onto it.

</details>

## ConstraintLayout (worked example)

`res/layout/activity_main.xml` — complete file. `app:` is the ConstraintLayout namespace.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp">

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="@string/title_constraint"
        android:textSize="24sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <EditText
        android:id="@+id/name"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:hint="@string/hint_name"
        android:inputType="textPersonName"
        android:maxLines="1"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/title" />

    <Button
        android:id="@+id/continue_button"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="@string/btn_continue"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintHorizontal_bias="0.5"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/name" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

**What to change:** the anchors and `0dp` widths; every view needs at least one horizontal and one vertical constraint.
**Check it works:** title and field span the padded width; the button is centred under the field.
**Traps:**
- `0dp` means "match constraints", not zero: it needs both start and end (or top and bottom) anchors.
- A view with no vertical constraint jumps to the top-left (0,0).
- `layout_constraintHorizontal_bias` only matters when both sides are constrained.
- Missing `xmlns:app` makes every `app:` attribute fail to compile.

<details><summary>Why</summary>

Each `layout_constraint<Side>_to<Side>Of` pins an edge to an anchor. Two anchors plus `0dp` stretch; bias slides a `wrap_content` view.

</details>

## dp vs sp and 0dp

| Value | Use for | Example |
|---|---|---|
| `dp` | width, height, margin, padding, radius, elevation | `android:layout_width="48dp"` |
| `sp` | `textSize` only | `android:textSize="16sp"` |
| `wrap_content` | as big as the content | a label, a button |
| `match_parent` | as big as the parent | a full-width field |
| `0dp` | LinearLayout: share leftover space with `layout_weight`; ConstraintLayout: match constraints | `layout_width="0dp"` + two anchors |

`px = dp × dpi / 160`. At 160 dpi, 1 dp = 1 px; at 440 dpi, 16 dp ≈ 44 px and 16 sp is also scaled by the user's font setting.

**What to change:** replace any `px` with `dp`, any text size in `dp` with `sp`.
**Check it works:** on a second AVD with a different density, the form keeps the same physical size and the text respects Settings → Display → Font size.
**Traps:**
- `0dp` without two anchors collapses in ConstraintLayout.
- `0dp` in a `LinearLayout` is zero width unless `layout_weight` is set.
- `sp` for a button height makes the button grow with the font and can clip.

<details><summary>Why</summary>

`dp` follows density; `sp` also follows the user's font scale, so only text uses it.

</details>

## Widget playground (complete files)

`res/layout/activity_main.xml` — complete file with the input widgets used below.

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/title_widgets"
            android:textSize="22sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/text_view"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/label_textview"
            android:textSize="16sp" />

        <EditText
            android:id="@+id/edit_name"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="@string/hint_name"
            android:inputType="textPersonName"
            android:maxLines="1" />

        <EditText
            android:id="@+id/edit_age"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="@string/hint_age"
            android:inputType="number"
            android:maxLength="3" />

        <Button
            android:id="@+id/button_tap"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/btn_read" />

        <ImageView
            android:id="@+id/image"
            android:layout_width="match_parent"
            android:layout_height="120dp"
            android:background="#EEEEEE"
            android:contentDescription="@string/cd_star"
            android:scaleType="centerInside"
            android:src="@drawable/ic_star" />

        <CheckBox
            android:id="@+id/check_agree"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/check_agree" />

        <RadioGroup
            android:id="@+id/radio_group"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">

            <RadioButton
                android:id="@+id/radio_small"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/radio_small" />

            <RadioButton
                android:id="@+id/radio_large"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:text="@string/radio_large" />
        </RadioGroup>

        <Spinner
            android:id="@+id/spinner"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:entries="@array/sizes" />

        <Spinner
            android:id="@+id/spinner_custom"
            android:layout_width="match_parent"
            android:layout_height="wrap_content" />

        <Switch
            android:id="@+id/switch_wifi"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/switch_wifi" />

        <SeekBar
            android:id="@+id/seek"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:max="100"
            android:progress="30" />

        <RatingBar
            android:id="@+id/rating"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:numStars="5"
            android:rating="3"
            android:stepSize="0.5" />

        <ProgressBar
            android:id="@+id/progress"
            style="?android:attr/progressBarStyleHorizontal"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:indeterminate="false"
            android:max="100"
            android:progress="40" />

        <TextView
            android:id="@+id/output"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_card"
            android:padding="12dp"
            android:textSize="16sp" />
    </LinearLayout>
</ScrollView>
```

`res/values/arrays.xml` — complete file for the `entries` spinner.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string-array name="sizes">
        <item>@string/size_small</item>
        <item>@string/size_medium</item>
        <item>@string/size_large</item>
    </string-array>
</resources>
```

`MainActivity.java` — complete file that reads every control in that layout.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private boolean showingHeart = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Spinner sizes = findViewById(R.id.spinner);
        Spinner colors = findViewById(R.id.spinner_custom);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Red", "Green", "Blue"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colors.setAdapter(adapter);

        TextView output = findViewById(R.id.output);

        findViewById(R.id.button_tap).setOnClickListener(v -> {
            TextView text = findViewById(R.id.text_view);
            EditText name = findViewById(R.id.edit_name);
            EditText age = findViewById(R.id.edit_age);
            CheckBox agree = findViewById(R.id.check_agree);
            RadioGroup group = findViewById(R.id.radio_group);
            Switch wifi = findViewById(R.id.switch_wifi);
            SeekBar seek = findViewById(R.id.seek);
            RatingBar rating = findViewById(R.id.rating);
            ProgressBar progress = findViewById(R.id.progress);
            ImageView image = findViewById(R.id.image);

            String radio = "none";
            int checkedId = group.getCheckedRadioButtonId();
            if (checkedId != -1) {
                RadioButton button = findViewById(checkedId);
                radio = button.getText().toString();
            }

            output.setText(text.getText()
                    + " | " + name.getText()
                    + " | " + age.getText()
                    + " | " + agree.isChecked()
                    + " | " + radio
                    + " | " + sizes.getSelectedItem()
                    + " | " + colors.getSelectedItem()
                    + " | " + wifi.isChecked()
                    + " | " + seek.getProgress()
                    + " | " + rating.getRating()
                    + " | " + progress.getProgress());

            showingHeart = !showingHeart;
            image.setImageResource(showingHeart ? R.drawable.ic_heart : R.drawable.ic_star);
            image.setContentDescription(getString(
                    showingHeart ? R.string.cd_heart : R.string.cd_star));
            progress.setProgress(seek.getProgress());
        });
    }
}
```

**What to change:** delete the widgets you do not need; keep the ids you read in Java.
**Check it works:** tap **Read all widgets**; the output lists the text, checks, spinner values, switch state, seek value, stars, and progress. The image swaps.
**Traps:**
- A `Spinner` with `android:entries` and a Java adapter is redundant; `setAdapter` replaces the entries.
- `getSelectedItem()` can be `null` if the adapter is empty; guard before `.toString()`.
- `setProgress` on the default indeterminate ProgressBar is invisible; use the horizontal style.

<details><summary>Why</summary>

Every widget is a `View` inflated from XML; `findViewById` returns it as the declared type.

</details>

## TextView

```xml
<TextView
    android:id="@+id/text_view"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/label_textview"
    android:textSize="16sp" />
```

```java
TextView text = findViewById(R.id.text_view);
text.setText("New text");
String value = text.getText().toString();
```

**What to change:** `text`, `textSize`, and the id.
**Check it works:** `setText` replaces the label on screen.
**Traps:**
- `getText()` returns `CharSequence`, not `String`; call `.toString()`.
- `setText(42)` treats 42 as a string resource id and crashes if it is not; use `String.valueOf(42)`.
- `textAllCaps` is true on buttons in some themes, not on a plain TextView.

<details><summary>Why</summary>

`TextView` stores a `CharSequence` and draws it with `textSize`, `textColor`, and `textStyle`.

</details>

## EditText and inputType

Two complete elements for the playground layout:

```xml
<EditText
    android:id="@+id/edit_name"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="@string/hint_name"
    android:inputType="textPersonName"
    android:maxLines="1" />

<EditText
    android:id="@+id/edit_age"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="@string/hint_age"
    android:inputType="number"
    android:maxLength="3" />
```

```java
EditText name = findViewById(R.id.edit_name);
String text = name.getText().toString().trim();
if (text.isEmpty()) {
    name.setError("Required");
}
```

| `android:inputType` | Keyboard / behaviour |
|---|---|
| `text` | ordinary text |
| `textPersonName` | words, capitalised |
| `textEmailAddress` | email keyboard, `@` and `.` |
| `textPassword` | dots, no suggestions |
| `phone` | dial pad |
| `number` | digits only, no decimal point |
| `numberDecimal` | digits and one decimal point |
| `textMultiLine` | Enter inserts a newline |
| `textCapSentences` | capitalises sentences |

**What to change:** `inputType`; add `android:maxLength` for a digit limit.
**Check it works:** tapping the name field opens a text keyboard, the age field a numeric one; `setError` shows a red marker.
**Traps:**
- `number` rejects a decimal point; a price field needs `numberDecimal`.
- `inputType` is a hint, not validation: `getText()` can still be empty or contain letters from a paste.
- `android:maxLength` counts characters, not digits; a leading `-` uses one.

<details><summary>Why</summary>

`inputType` picks the keyboard and allowed characters; it never replaces parsing.

</details>

## Button

```xml
<Button
    android:id="@+id/button_tap"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/btn_read" />
```

```java
Button button = findViewById(R.id.button_tap);
button.setOnClickListener(v -> {
    // runs on the UI thread at tap time
});
button.setEnabled(false);
```

**What to change:** the id and label; keep one listener per action.
**Check it works:** tapping runs the lambda once per tap; a disabled button does not respond.
**Traps:**
- `findViewById` before `setContentView` returns `null` and crashes on the listener call.
- A long click needs `setOnLongClickListener`, not a second click listener.
- Disable the button during a long operation, then re-enable it in the callback.

<details><summary>Why</summary>

`Button` is a clickable `TextView`; the listener runs on the UI thread after the tap.

</details>

## ImageView (bundled drawable, setImageResource)

```xml
<ImageView
    android:id="@+id/image"
    android:layout_width="match_parent"
    android:layout_height="120dp"
    android:background="#EEEEEE"
    android:contentDescription="@string/cd_star"
    android:scaleType="centerInside"
    android:src="@drawable/ic_star" />
```

```java
ImageView image = findViewById(R.id.image);
image.setImageResource(R.drawable.ic_star);
image.setContentDescription(getString(R.string.cd_star));

// later: swap to the other bundled image
image.setImageResource(R.drawable.ic_heart);
```

**What to change:** `src`, `scaleType` (`centerCrop` fills and crops, `fitCenter` fits inside), and the two drawable ids.
**Check it works:** the star is visible; the second call swaps it for the heart.
**Traps:**
- `android:src` is the image; `android:background` is behind it.
- `setImageResource` replaces `src`; `setBackgroundResource` paints behind it.
- Rotation restores the XML `src`, not the swapped image; save the boolean in `onSaveInstanceState`.
- An ImageView without `contentDescription` is invisible to TalkBack and lint warns.

<details><summary>Why</summary>

`ImageView` draws a drawable scaled by `scaleType`; `setImageResource` replaces `src` and requests a redraw.

</details>

## CheckBox

```xml
<CheckBox
    android:id="@+id/check_agree"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/check_agree" />
```

```java
CheckBox agree = findViewById(R.id.check_agree);
boolean accepted = agree.isChecked();
agree.setOnCheckedChangeListener((buttonView, isChecked) -> {
    // isChecked is the new state
});
```

**What to change:** the label and the id; checkboxes are independent.
**Check it works:** tapping toggles the tick and `isChecked()` follows it.
**Traps:**
- `isChecked()` is the state now; the listener argument is the state after the change.
- A checkbox is not mutually exclusive; a group of choices needs `RadioGroup`.
- Restoring a checkbox after rotation needs saved state; the widget does not save it for you.

<details><summary>Why</summary>

`CheckBox` is a `CompoundButton` with a boolean state.

</details>

## RadioGroup + RadioButton

```xml
<RadioGroup
    android:id="@+id/radio_group"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal">

    <RadioButton
        android:id="@+id/radio_small"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="@string/radio_small" />

    <RadioButton
        android:id="@+id/radio_large"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="16dp"
        android:text="@string/radio_large" />
</RadioGroup>
```

```java
RadioGroup group = findViewById(R.id.radio_group);
int checkedId = group.getCheckedRadioButtonId();
String choice = "none";
if (checkedId != -1) {
    RadioButton button = findViewById(checkedId);
    choice = button.getText().toString();
}
```

**What to change:** `orientation`; give each `RadioButton` a unique id.
**Check it works:** choosing one button clears the other; `checkedId` changes.
**Traps:**
- `getCheckedRadioButtonId()` returns `-1` when nothing is selected; a RadioGroup guarantees **at most** one, not exactly one.
- `findViewById(checkedId)` returns the selected button; casting is unnecessary.
- A `RadioButton` outside a `RadioGroup` behaves like a checkbox.

<details><summary>Why</summary>

`RadioGroup` clears the previous child when another is selected; the selected id is the state.

</details>

## Spinner (dropdown with android:entries)

```xml
<Spinner
    android:id="@+id/spinner"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:entries="@array/sizes" />
```

```java
Spinner sizes = findViewById(R.id.spinner);
String selected = sizes.getSelectedItem().toString();
int position = sizes.getSelectedItemPosition();
```

`res/values/arrays.xml` is the complete file shown in [Widget playground](#widget-playground-complete-files).

**What to change:** the array name and items; `entries` needs no Java adapter.
**Check it works:** tapping opens the list; the chosen item appears in the closed spinner and in the output.
**Traps:**
- `android:entries` must point to a `string-array`, not a `string`.
- `getSelectedItemPosition()` is 0-based; it is `-1` only when the adapter is empty.
- Do not also call `setAdapter`; the last adapter set wins.

<details><summary>Why</summary>

`Spinner` shows one item and opens a popup; `entries` supplies the adapter.

</details>

## Spinner with a custom ArrayAdapter

```xml
<Spinner
    android:id="@+id/spinner_custom"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

```java
Spinner colors = findViewById(R.id.spinner_custom);
ArrayAdapter<String> adapter = new ArrayAdapter<>(
        this,
        android.R.layout.simple_spinner_item,
        new String[]{"Red", "Green", "Blue"});
adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
colors.setAdapter(adapter);

// later, after changing the list:
adapter.add("Yellow");
adapter.notifyDataSetChanged();
```

**What to change:** the item type and the initial array; `simple_spinner_item` is the closed view, `simple_spinner_dropdown_item` the list row.
**Check it works:** the custom spinner shows Red/Green/Blue; adding an item and notifying updates the list.
**Traps:**
- `setDropDownViewResource` changes only the open list; forgetting it gives a cramped dropdown.
- `notifyDataSetChanged()` must be called on the UI thread.
- A custom object needs `toString()` for the default row layout to show something readable.

<details><summary>Why</summary>

`ArrayAdapter` binds each object with `toString()`; `simple_spinner_item` is a `TextView`.

</details>

## Switch

```xml
<Switch
    android:id="@+id/switch_wifi"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/switch_wifi" />
```

```java
Switch wifi = findViewById(R.id.switch_wifi);
boolean on = wifi.isChecked();
wifi.setOnCheckedChangeListener((buttonView, isChecked) -> {
    // isChecked is the new state
});
```

**What to change:** the label and id; use `SwitchCompat` only if you need an AndroidX backport.
**Check it works:** tapping slides the thumb and flips `isChecked()`.
**Traps:**
- `android:showText` is deprecated; put the state in a nearby TextView instead.
- The framework `Switch` and `androidx.appcompat.widget.SwitchCompat` are different classes; match the XML tag to the Java type.
- A `Switch` is not a checkbox visually; do not use it for a multi-select list.

<details><summary>Why</summary>

`Switch` is a `CompoundButton` drawn as a two-state thumb.

</details>

## SeekBar

```xml
<SeekBar
    android:id="@+id/seek"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:max="100"
    android:progress="30" />
```

```java
SeekBar seek = findViewById(R.id.seek);
int value = seek.getProgress();
seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        // progress is 0..getMax(); fromUser is false for setProgress
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
    }
});
```

**What to change:** `max`, the initial `progress`, and the listener body.
**Check it works:** dragging updates the number; `getProgress()` matches the thumb.
**Traps:**
- The default `max` is 100; set it before relying on a percentage.
- The listener has three methods, so a lambda does not compile; use an anonymous class.
- `onProgressChanged` also fires for `setProgress` with `fromUser == false`.

<details><summary>Why</summary>

`SeekBar` maps a drag to an integer between 0 and `max`; the three callbacks split the drag events.

</details>

## RatingBar

```xml
<RatingBar
    android:id="@+id/rating"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:numStars="5"
    android:rating="3"
    android:stepSize="0.5" />
```

```java
RatingBar rating = findViewById(R.id.rating);
float stars = rating.getRating();
TextView output = findViewById(R.id.output);
rating.setOnRatingBarChangeListener((bar, value, fromUser) ->
        output.setText("Stars: " + value));
```

**What to change:** `numStars`, `stepSize` (1 = whole stars, 0.5 = halves), and the initial `rating`.
**Check it works:** tapping a star updates `getRating()`; dragging selects a half star when `stepSize="0.5"`.
**Traps:**
- `getRating()` returns `float`, not `int`.
- `setRating` triggers the change listener.
- `android:isIndicator="true"` makes it read-only.

<details><summary>Why</summary>

`RatingBar` maps a touch to a star value in `stepSize` increments.

</details>

## ProgressBar

```xml
<ProgressBar
    android:id="@+id/progress"
    style="?android:attr/progressBarStyleHorizontal"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:indeterminate="false"
    android:max="100"
    android:progress="40" />
```

```java
ProgressBar progress = findViewById(R.id.progress);
progress.setMax(100);
progress.setProgress(40);
```

**What to change:** `max`, `progress`, and the style; remove `style` for the spinning indeterminate bar.
**Check it works:** the bar fills to 40% and `setProgress` moves it.
**Traps:**
- Without the horizontal style, `setProgress` is invisible (the default bar is a spinner).
- `setProgress` must run on the UI thread.
- `android:indeterminate="true"` ignores the progress value.

<details><summary>Why</summary>

`ProgressBar` draws a value between 0 and `max`; the horizontal style is the visible bar.

</details>

## CalendarView and DatePicker (complete files)

Both widgets on one screen; the two listeners are independent.

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/title_calendar"
            android:textSize="22sp"
            android:textStyle="bold" />

        <CalendarView
            android:id="@+id/calendar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp" />

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/title_datepicker"
            android:textSize="22sp"
            android:textStyle="bold" />

        <DatePicker
            android:id="@+id/date_picker"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:datePickerMode="spinner" />

        <TextView
            android:id="@+id/output"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:textSize="18sp" />
    </LinearLayout>
</ScrollView>
```

`MainActivity.java` — complete file.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.DatePicker;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView output = findViewById(R.id.output);
        CalendarView calendar = findViewById(R.id.calendar);
        DatePicker picker = findViewById(R.id.date_picker);

        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) ->
                output.setText(format(year, month, dayOfMonth)));

        picker.setOnDateChangedListener((view, year, monthOfYear, dayOfMonth) ->
                output.setText(format(year, monthOfYear, dayOfMonth)));
    }

    private String format(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
    }
}
```

### CalendarView

**What to change:** `android:id`, the listener body.
**Check it works:** tap a day; the output shows `2026-11-28` style text.
**Traps:**
- `month` is 0-based (January = 0); add 1 before printing.
- `getDate()` returns epoch milliseconds, not a `Calendar`.
- The listener fires for a tap on a day, not for a swipe to another month.

<details><summary>Why</summary>

`CalendarView` reports year, zero-based month, and day directly.

</details>

### DatePicker

**What to change:** `datePickerMode` (`calendar` or `spinner`); the listener is already wired.
**Check it works:** changing the spinner/calendar updates the output; `getYear()`, `getMonth()`, `getDayOfMonth()` agree.
**Traps:**
- `getMonth()` is 0-based; `getDayOfMonth()` is 1-based.
- `updateDate(year, month, day)` also takes a zero-based month.
- A `DatePicker` in calendar mode is tall; the `ScrollView` keeps it reachable.

<details><summary>Why</summary>

`DatePicker` reports the same three integers as its getters, in calendar or spinner mode.

</details>

## Validation (empty, number, NaN, positive)

`res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <EditText
            android:id="@+id/bill"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:hint="@string/hint_bill"
            android:inputType="numberDecimal"
            android:maxLines="1" />

        <EditText
            android:id="@+id/people"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_people"
            android:inputType="number"
            android:maxLength="3" />

        <EditText
            android:id="@+id/tip"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_tip"
            android:inputType="numberDecimal"
            android:maxLength="5" />

        <Button
            android:id="@+id/calculate"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="@string/btn_calculate" />

        <TextView
            android:id="@+id/output"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:textSize="18sp" />
    </LinearLayout>
</ScrollView>
```

`MainActivity.java` — complete file.

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText bill;
    private EditText people;
    private EditText tip;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bill = findViewById(R.id.bill);
        people = findViewById(R.id.people);
        tip = findViewById(R.id.tip);
        output = findViewById(R.id.output);

        findViewById(R.id.calculate).setOnClickListener(v -> calculate());
    }

    private void calculate() {
        String billText = bill.getText().toString().trim();
        String peopleText = people.getText().toString().trim();
        String tipText = tip.getText().toString().trim();

        if (billText.isEmpty() || peopleText.isEmpty() || tipText.isEmpty()) {
            toast(getString(R.string.msg_empty));
            return;
        }

        double billValue;
        int peopleCount;
        double tipPercent;
        try {
            billValue = Double.parseDouble(billText);
            peopleCount = Integer.parseInt(peopleText);
            tipPercent = Double.parseDouble(tipText);
        } catch (NumberFormatException e) {
            toast(getString(R.string.msg_bad_number));
            return;
        }

        if (Double.isNaN(billValue) || Double.isInfinite(billValue)
                || Double.isNaN(tipPercent) || Double.isInfinite(tipPercent)
                || billValue < 0 || tipPercent < 0 || tipPercent > 100
                || peopleCount <= 0) {
            toast(getString(R.string.msg_positive));
            return;
        }

        double tipAmount = billValue * tipPercent / 100.0;
        double total = billValue + tipAmount;
        double perPerson = total / peopleCount;
        output.setText(String.format(Locale.US,
                "Tip: %.2f\nTotal: %.2f\nPer person: %.2f",
                tipAmount, total, perPerson));
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
```

**What to change:** field ids, the positive limits, and the output format.
**Check it works:** `100 / 4 / 10` gives Tip 10.00, Total 110.00, Per person 27.50. Empty → "Fill all fields"; `abc` → "Numbers only"; `0` people or `NaN` bill → "Use positive values". The result appears under the button.
**Traps:**
- `Double.parseDouble("NaN")` and `"Infinity"` **do not throw**; they return NaN/Infinity, so the explicit guards are required.
- `Integer.parseInt` throws on `""`, `"1.5"`, and overflow; parse only after the empty check.
- `Double.isFinite` is API 24+; use `isNaN` + `isInfinite` at `minSdk 21`.
- `String.format` without `Locale.US` prints a decimal comma on some devices.

<details><summary>Why</summary>

Validate in order: presence, syntax, range. Each failure returns before the calculation, so NaN, Infinity, zero people, and negatives never reach the maths.

</details>

## Toast

```java
Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
```

**What to change:** the text and `LENGTH_SHORT`/`LENGTH_LONG`.
**Check it works:** the message appears briefly and does not block the screen.
**Traps:**
- Without `.show()` nothing appears.
- `Toast.makeText(this, 42, ...)` treats `42` as a string resource id; pass a `String` for a number.
- Creating a Toast from a background thread crashes; post it to the main thread.

<details><summary>Why</summary>

A Toast is a system window, not a view; it shows briefly and ignores taps.

</details>

## Snackbar

```java
Snackbar.make(findViewById(R.id.root), R.string.msg_saved, Snackbar.LENGTH_LONG)
        .setAction(R.string.action_undo, v -> {
            // undo the action here
        })
        .show();
```

**What to change:** the root view (a `CoordinatorLayout` gives swipe-to-dismiss), the message, and the action.
**Check it works:** a bar slides in at the bottom; UNDO runs the lambda and dismisses it.
**Traps:**
- `Snackbar` is in `com.google.android.material`; the Empty Views template includes it, but a stripped project may not.
- The first argument must be a view already attached to the window; `findViewById` before `setContentView` returns `null`.
- Only one Snackbar shows at a time; a new one replaces the old.

<details><summary>Why</summary>

A material bar attached to a view, with an optional action and swipe-to-dismiss.

</details>

## Landscape layout (res/layout-land)

Portrait: `res/layout/activity_main.xml` — complete file.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/note"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:hint="@string/hint_note"
        android:inputType="textMultiLine"
        android:maxLines="4" />

    <Button
        android:id="@+id/save"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/btn_save_note" />

    <TextView
        android:id="@+id/status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/status_ready"
        android:textSize="16sp" />
</LinearLayout>
```

Landscape: `res/layout-land/activity_main.xml` — same filename, same ids, different arrangement.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="horizontal"
    android:padding="16dp">

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="match_parent"
        android:layout_weight="1"
        android:orientation="vertical">

        <EditText
            android:id="@+id/note"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_marginTop="8dp"
            android:layout_weight="1"
            android:gravity="top|start"
            android:hint="@string/hint_note"
            android:inputType="textMultiLine" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="match_parent"
        android:layout_weight="1"
        android:layout_marginStart="16dp"
        android:orientation="vertical">

        <Button
            android:id="@+id/save"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/btn_save_note" />

        <TextView
            android:id="@+id/status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/status_ready"
            android:textSize="16sp" />
    </LinearLayout>
</LinearLayout>
```

**What to change:** rearrange the landscape file only; keep every id from portrait.
**Check it works:** rotate with `Ctrl+F11`; the form becomes two columns and still finds `note`, `save`, `status`.
**Traps:**
- The file name must match portrait exactly (`activity_main.xml`).
- Any id missing from `layout-land` makes `findViewById` return `null` and crashes when used.
- `0dp` + `layout_weight` shares width in the horizontal parent; without weight it is zero.

<details><summary>Why</summary>

Android picks a resource by configuration: `layout-land` wins in landscape, `layout` is the fallback.

</details>

## Localized strings (values-zh)

`res/values-zh/strings.xml` — complete file. Missing keys fall back to `values/strings.xml`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">界面实验</string>
    <string name="hint_name">你的名字</string>
    <string name="btn_hello">打招呼</string>
    <string name="msg_hello">来自布局的问候</string>
    <string name="title_widgets">控件</string>
    <string name="btn_read">读取所有控件</string>
    <string name="btn_calculate">计算</string>
    <string name="msg_empty">请填写所有字段</string>
    <string name="msg_bad_number">只能输入数字</string>
    <string name="msg_positive">请使用正数</string>
</resources>
```

**What to change:** the folder qualifier (`values-zh`, `values-zh-rCN`, `values-fr`) and the translated values.
**Check it works:** Settings → System → Languages & input → Languages → add Chinese and move it to the top; reopen the app; the translated labels appear.
**Traps:**
- Folder names are lowercase and hyphenated: `values-zh`, not `values-ZH` or `values_zh`.
- The `name` must match the default file exactly; a typo creates an unused string.
- `values-zh` matches any Chinese variant; `values-zh-rCN` only China.

<details><summary>Why</summary>

The system picks the most specific qualifier and falls back key by key; the layout keeps `@string/...`.

</details>

## Copy-paste checklist

- [ ] Package line replaced in every Java file; `namespace` in `app/build.gradle` matches.
- [ ] `setContentView(R.layout.activity_main)` comes before every `findViewById`.
- [ ] Every `R.id.<name>` exists in the layout you are actually using.
- [ ] Every `@string` and `@drawable` reference exists; no red resource names.
- [ ] `dp` for sizes, `sp` for text, `0dp` only with anchors or weight.
- [ ] `layout-land/activity_main.xml` has every id used by Java.
- [ ] Validation: empty → parse → NaN/Infinite → range, each with `return`.
- [ ] Run once in portrait and once rotated before submitting.


---

<!-- 03-activity-intent-navigation.md -->

# 03 — Activities, intents, navigation

**Package.** Every listing uses `com.example.lab`. Replace it with the package Android Studio generated (shown in `MainActivity.java` and as `namespace` in `app/build.gradle`).

**Assumed settings:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById` — no ViewBinding.

**What this page builds.** One app, four screens: `MainActivity` (launcher, form and buttons) → `DetailActivity` (reads extras, Up and CLEAR_TOP) and `EditorActivity` (returns a result); `ShareActivity` receives text from other apps. Every file below is complete: manifest → resources → each screen's Java and layout → the object class and the share target. The manifest has no `package` attribute: with AGP 8 the package comes from `namespace` in `app/build.gradle`.

**Ctrl+F:** second activity · explicit intent · extras · putExtra · getStringExtra · getIntExtra · Serializable · Parcelable · result · registerForActivityResult · startActivityForResult · finish · back stack · CLEAR_TOP · parentActivityName · up navigation · ACTION_VIEW · ACTION_DIAL · intent filter · exported

## AndroidManifest.xml — complete file

`app/src/main/AndroidManifest.xml`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Lab">

        <activity
            android:name=".DetailActivity"
            android:exported="false"
            android:label="@string/detail_title"
            android:parentActivityName=".MainActivity" />

        <activity
            android:name=".EditorActivity"
            android:exported="false" />

        <activity
            android:name=".ShareActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.SEND" />
                <category android:name="android.intent.category.DEFAULT" />
                <data android:mimeType="text/plain" />
            </intent-filter>
        </activity>

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**What to change:** activity names, `android:label`, and which activity is the launcher.
**Check it works:** the app installs and opens `MainActivity`; the other three are declared but not exported except `ShareActivity`.
**Traps:**
- A missing `<activity>` entry gives `ActivityNotFoundException` at `startActivity`.
- On API 31+, every activity with an `<intent-filter>` needs an explicit `android:exported`; the launcher is `true`, a share target is `true`.
- `android:parentActivityName` takes the full class name (`.MainActivity`), not a label.

<details><summary>Why</summary>

The manifest is the app's component registry. An explicit intent still needs the target declared. `exported` controls whether other apps may launch the component; the launcher and a share target must be exported, internal screens must not.

</details>

## res/values/strings.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Intent Lab</string>
    <string name="main_title">MainActivity</string>
    <string name="detail_title">DetailActivity</string>

    <string name="hint_name">Name</string>
    <string name="hint_age">Age</string>
    <string name="hint_score">Score</string>

    <string name="btn_detail">Open Detail (extras)</string>
    <string name="btn_student">Open Detail (Serializable)</string>
    <string name="btn_pick">Pick text (result)</string>
    <string name="btn_dial">Dial</string>
    <string name="btn_browse">Browse</string>
    <string name="btn_home">Back to Main (CLEAR_TOP)</string>
    <string name="btn_close">Close</string>
    <string name="btn_save">Save</string>
    <string name="btn_cancel">Cancel</string>

    <string name="picked_default">No text yet</string>
    <string name="editor_hint">Type something</string>
    <string name="msg_no_name">Enter a name</string>
    <string name="msg_bad_age">Age must be a number</string>
    <string name="msg_bad_score">Score must be a number</string>
    <string name="msg_no_app">No app for this action</string>
    <string name="msg_no_share">Nothing shared</string>
</resources>
```

**What to change:** the labels; keep every key the layouts and Java reference.
**Check it works:** no red `@string/...` references after the files below are added.
**Traps:**
- Apostrophes need escaping (`Don\'t`).
- `@string/detail_title` is also the activity label in the manifest.
- A key defined only in a locale folder does not exist for the default locale.

<details><summary>Why</summary>

One default `values/strings.xml` keeps the manifest, layouts, and Java pointing at names instead of literals, so a label change is one edit and a translation is one new folder.

</details>

## res/values/themes.xml — complete file (ActionBar for Up)

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Lab" parent="Theme.AppCompat.DayNight.DarkActionBar">
        <item name="colorPrimary">#3F51B5</item>
        <item name="colorPrimaryDark">#303F9F</item>
        <item name="colorAccent">#FF4081</item>
    </style>
</resources>
```

**What to change:** the three colours, or keep the theme Android Studio generated.
**Check it works:** each activity shows a coloured app bar with its title; `DetailActivity` shows a left arrow.
**Traps:**
- A `NoActionBar` theme makes `getSupportActionBar()` return `null`; the Up arrow has nowhere to draw.
- If you keep the generated theme, point `android:theme` in the manifest at it instead of `Theme.Lab`.
- Do not mix `android:colorPrimary` with the AppCompat attribute name; the items above are AppCompat attributes.

<details><summary>Why</summary>

`parentActivityName` only declares the relationship. The visible Up arrow belongs to the app bar, so the activity needs a theme that provides one and a call to `setDisplayHomeAsUpEnabled(true)`.

</details>

## Explicit Intent — second Activity

The core pattern: name the target class, add extras, call `startActivity`.

```java
Intent intent = new Intent(this, DetailActivity.class);
intent.putExtra(DetailActivity.EXTRA_NAME, "Ada");
startActivity(intent);
```

`MainActivity.java` (next section) is the complete version. `DetailActivity` must be in the manifest.

**What to change:** the target class and the extras; the key constants belong to the target.
**Check it works:** tapping the button opens `DetailActivity`; Back returns to `MainActivity`.
**Traps:**
- `new Intent(this, DetailActivity.class)` is explicit; a wrong class name fails to compile.
- `startActivity` from a non-Activity `Context` needs `FLAG_ACTIVITY_NEW_TASK`.
- The target's constructor must be the no-argument one the system calls.

<details><summary>Why</summary>

An explicit intent names the component, so the system does not search: it starts exactly that Activity in your app. The target runs in the same task, on top of the caller.

</details>

## MainActivity.java — complete file

```java
package com.example.lab;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText name;
    private EditText age;
    private EditText score;
    private TextView picked;

    private final ActivityResultLauncher<Intent> editorLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String text = result.getData().getStringExtra(EditorActivity.EXTRA_TEXT);
                    picked.setText(text == null || text.isEmpty()
                            ? getString(R.string.picked_default) : text);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        name = findViewById(R.id.name);
        age = findViewById(R.id.age);
        score = findViewById(R.id.score);
        picked = findViewById(R.id.picked);

        findViewById(R.id.open_detail).setOnClickListener(v -> openDetail());
        findViewById(R.id.open_student).setOnClickListener(v -> openStudent());
        findViewById(R.id.pick_text).setOnClickListener(v -> pickText());
        findViewById(R.id.dial).setOnClickListener(v -> dial());
        findViewById(R.id.browse).setOnClickListener(v -> browse());
    }

    private void openDetail() {
        String nameText = name.getText().toString().trim();
        if (nameText.isEmpty()) {
            name.setError(getString(R.string.msg_no_name));
            return;
        }

        int ageValue;
        try {
            ageValue = Integer.parseInt(age.getText().toString().trim());
        } catch (NumberFormatException e) {
            age.setError(getString(R.string.msg_bad_age));
            return;
        }

        double scoreValue;
        try {
            scoreValue = Double.parseDouble(score.getText().toString().trim());
        } catch (NumberFormatException e) {
            score.setError(getString(R.string.msg_bad_score));
            return;
        }

        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_NAME, nameText);
        intent.putExtra(DetailActivity.EXTRA_AGE, ageValue);
        intent.putExtra(DetailActivity.EXTRA_SCORE, scoreValue);
        intent.putExtra(DetailActivity.EXTRA_VIP, scoreValue >= 80.0);
        intent.putExtra(DetailActivity.EXTRA_TIME, System.currentTimeMillis());
        startActivity(intent);
    }

    private void openStudent() {
        Student student = new Student("Ada", 21, 91.5, true);
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_STUDENT, student);
        startActivity(intent);
    }

    private void pickText() {
        editorLauncher.launch(new Intent(this, EditorActivity.class));
    }

    private void dial() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:12345678"));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void browse() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cityu.edu.hk"));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
```

**What to change:** the extras and their types, the validation limits, and the `tel:`/`https:` values.
**Check it works:** each button opens the expected screen; `Pick text` updates `picked`; `Dial` opens the dialer; `Browse` opens a browser.
**Traps:**
- `RESULT_OK` and `RESULT_CANCELED` are inherited from `Activity`; do not redeclare them.
- `registerForActivityResult` at field level runs before `onCreate`; registering later inside a condition can throw.
- `picked` is assigned in `onCreate`, and the result callback cannot run before that.

<details><summary>Why</summary>

The registration is made before `onCreate` and restored across recreation, so the result reaches the rebuilt instance. Each click builds a fresh `Intent`; extras live in that `Intent`, not in shared memory.

</details>

## res/layout/activity_main.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/main_title"
            android:textSize="22sp"
            android:textStyle="bold" />

        <EditText
            android:id="@+id/name"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:hint="@string/hint_name"
            android:inputType="textPersonName"
            android:maxLines="1" />

        <EditText
            android:id="@+id/age"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_age"
            android:inputType="number"
            android:maxLength="3" />

        <EditText
            android:id="@+id/score"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_score"
            android:inputType="numberDecimal"
            android:maxLength="6" />

        <Button
            android:id="@+id/open_detail"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="@string/btn_detail" />

        <Button
            android:id="@+id/open_student"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_student" />

        <Button
            android:id="@+id/pick_text"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_pick" />

        <Button
            android:id="@+id/dial"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_dial" />

        <Button
            android:id="@+id/browse"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="@string/btn_browse" />

        <TextView
            android:id="@+id/picked"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/picked_default"
            android:textSize="18sp" />
    </LinearLayout>
</ScrollView>
```

**What to change:** the number of fields and buttons; keep the ids used in `MainActivity`.
**Check it works:** all five buttons are reachable by scrolling; the picked text starts as “No text yet”.
**Traps:**
- A `ScrollView` takes exactly one direct child; the `LinearLayout` is that child.
- A missing `@+id/...` makes `findViewById` return `null` and the listener call crash.
- `numberDecimal` allows one dot; `number` rejects it.

<details><summary>Why</summary>

The layout is only the view tree. `MainActivity` binds ids to fields once, then listeners call methods; no business logic lives in XML.

</details>

## DetailActivity.java — complete file

Reads every common extra type with a default, and handles Up and CLEAR_TOP.

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NavUtils;

import java.io.Serializable;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_AGE = "extra_age";
    public static final String EXTRA_SCORE = "extra_score";
    public static final String EXTRA_VIP = "extra_vip";
    public static final String EXTRA_TIME = "extra_time";
    public static final String EXTRA_STUDENT = "extra_student";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String name = getIntent().getStringExtra(EXTRA_NAME);
        int age = getIntent().getIntExtra(EXTRA_AGE, -1);
        double score = getIntent().getDoubleExtra(EXTRA_SCORE, -1.0);
        boolean vip = getIntent().getBooleanExtra(EXTRA_VIP, false);
        long time = getIntent().getLongExtra(EXTRA_TIME, -1L);

        Student student = null;
        Serializable raw = getIntent().getSerializableExtra(EXTRA_STUDENT);
        if (raw instanceof Student) {
            student = (Student) raw;
        }

        StringBuilder text = new StringBuilder();
        if (name != null) {
            text.append("Name: ").append(name).append('\n');
        } else if (student != null) {
            text.append("Name: ").append(student.getName()).append('\n');
        } else {
            text.append("Name: (missing)\n");
        }

        if (age != -1) {
            text.append("Age: ").append(age).append('\n');
        }
        if (score >= 0) {
            text.append("Score: ")
                    .append(String.format(Locale.US, "%.1f", score))
                    .append('\n');
        }
        if (getIntent().hasExtra(EXTRA_VIP)) {
            text.append("VIP: ").append(vip ? "yes" : "no").append('\n');
        }
        if (time > 0) {
            text.append("Sent at: ").append(time).append('\n');
        }
        if (student != null) {
            text.append("Student: ").append(student.getName())
                    .append(", ").append(student.getAge())
                    .append(", ").append(String.format(Locale.US, "%.1f", student.getScore()))
                    .append(student.isVip() ? ", VIP" : "")
                    .append('\n');
        }

        TextView view = findViewById(R.id.detail_text);
        view.setText(text.toString());

        findViewById(R.id.detail_home).setOnClickListener(v -> goHome());
    }

    private void goHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
```

**What to change:** the key constants, the defaults, and the display format.
**Check it works:** `Open Detail (extras)` shows name, age, score, VIP, and timestamp. `Open Detail (Serializable)` shows the student. The Up arrow returns to Main; the bottom button clears Detail from the stack.
**Traps:**
- `getIntExtra(key, -1)` cannot distinguish “missing” from a real `-1`; use `hasExtra(key)` when `-1` is valid.
- `getSerializableExtra` returns `Serializable`; check `instanceof` before the cast.
- Without an ActionBar theme, `getSupportActionBar()` is `null` and the Up arrow never appears.
- `NavUtils` reads `parentActivityName`; without it, Up does nothing useful.

<details><summary>Why</summary>

Extras live in the target's `Intent`. Every getter takes a default because the key may be missing; the default is what the screen shows for a direct launch or a malformed caller. `instanceof` protects the cast when a different type was stored under the same key.

</details>

## res/layout/activity_detail.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/detail_text"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:lineSpacingExtra="4dp"
            android:textSize="18sp" />

        <Button
            android:id="@+id/detail_home"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/btn_home" />
    </LinearLayout>
</ScrollView>
```

**What to change:** the text size and the button label; keep `detail_text` and `detail_home`.
**Check it works:** the summary fills the width and the page scrolls if it grows.
**Traps:**
- `ShareActivity` reuses this layout, so both ids must stay.
- A `ScrollView` with two direct children fails at inflation.
- `android:text` here is a default; Java replaces it.

<details><summary>Why</summary>

The same detail layout serves both the internal screen and the share target, which is why its button is wired differently by each Activity but its ids stay stable.

</details>

## EditorActivity.java — complete file

The child screen that returns a result.

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class EditorActivity extends AppCompatActivity {

    public static final String EXTRA_TEXT = "extra_text";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        EditText input = findViewById(R.id.editor_input);
        String initial = getIntent().getStringExtra(EXTRA_TEXT);
        if (initial != null) {
            input.setText(initial);
            input.setSelection(initial.length());
        }

        findViewById(R.id.editor_save).setOnClickListener(v -> {
            Intent data = new Intent();
            data.putExtra(EXTRA_TEXT, input.getText().toString().trim());
            setResult(RESULT_OK, data);
            finish();
        });

        findViewById(R.id.editor_cancel).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}
```

**What to change:** `EXTRA_TEXT` and the input handling; the result contract stays the same.
**Check it works:** Save returns the typed text to `MainActivity.picked`; Cancel returns `RESULT_CANCELED`.
**Traps:**
- `setResult` must come before `finish()`.
- Back without Save/Cancel returns `RESULT_CANCELED` and no data.
- `getStringExtra` can be `null`; the `if` guard prevents `setText(null)` surprises.

<details><summary>Why</summary>

The child does not know who launched it. It writes a result `Intent` and a result code; the caller's callback reads them. `finish()` is what delivers the result and pops the screen.

</details>

## res/layout/activity_editor.xml — complete file

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/editor_input"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:gravity="top|start"
        android:hint="@string/editor_hint"
        android:inputType="textMultiLine" />

    <Button
        android:id="@+id/editor_save"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/btn_save" />

    <Button
        android:id="@+id/editor_cancel"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/btn_cancel" />
</LinearLayout>
```

**What to change:** the hint and button labels; keep the three ids.
**Check it works:** the input fills the screen above the two buttons.
**Traps:**
- `0dp` + `layout_weight="1"` fills the leftover height in a vertical `LinearLayout`; without the weight the field is zero-height.
- `gravity="top|start"` puts the cursor at the top-left; without it multiline text starts centred.
- The root height must be `match_parent` for the weight to have space to share.

<details><summary>Why</summary>

A weight distributes the space left after the buttons are measured. `match_parent` on the root gives the weight something to divide, so the editor expands on any screen.

</details>

## Extras — every common type

| Type | Write | Read | Default if missing |
|---|---|---|---|
| `String` | `putExtra(KEY, "Ada")` | `getStringExtra(KEY)` | `null` |
| `int` | `putExtra(KEY, 42)` | `getIntExtra(KEY, -1)` | the default you pass |
| `long` | `putExtra(KEY, 42L)` | `getLongExtra(KEY, -1L)` | the default you pass |
| `double` | `putExtra(KEY, 1.5)` | `getDoubleExtra(KEY, 0.0)` | the default you pass |
| `float` | `putExtra(KEY, 1.5f)` | `getFloatExtra(KEY, 0f)` | the default you pass |
| `boolean` | `putExtra(KEY, true)` | `getBooleanExtra(KEY, false)` | the default you pass |
| `String[]` | `putExtra(KEY, new String[]{"a"})` | `getStringArrayExtra(KEY)` | `null` |
| `ArrayList<String>` | `putStringArrayListExtra(KEY, list)` | `getStringArrayListExtra(KEY)` | `null` |
| `Serializable` | `putExtra(KEY, student)` | `getSerializableExtra(KEY)` | `null` |
| `Parcelable` | `putExtra(KEY, parcelable)` | `getParcelableExtra(KEY)` | `null` |

`hasExtra(KEY)` tells you whether a key exists at all. `getExtras()` returns the whole `Bundle`, or `null` if the Intent has none.

**What to change:** the key constant and the default; match the getter to the `putExtra` type.
**Check it works:** the value you wrote appears on the target screen; a directly launched target shows the defaults.
**Traps:**
- The key is a plain string: a typo silently reads the default.
- The getter type must match the stored type; a mismatch also yields the default and a logcat warning.
- A default such as `-1` is ambiguous when `-1` is valid data; use `hasExtra`.
- Very large extras can throw `TransactionTooLargeException`; keep the `Bundle` small.

<details><summary>Why</summary>

`putExtra` writes into a `Bundle` owned by the `Intent`; the system copies that `Bundle` to the target process. The getter reads the same key with a type; there is no schema, so key and type are your only contract.

</details>

## Missing and null guards

`getIntent()` in an Activity is never `null`, but its extras may be absent:

```java
String name = getIntent().getStringExtra(DetailActivity.EXTRA_NAME);
if (name == null) {
    name = "unknown";
}

int age = getIntent().getIntExtra(DetailActivity.EXTRA_AGE, -1);
if (age == -1) {
    // missing, or the caller sent -1
}

if (getIntent().hasExtra(DetailActivity.EXTRA_VIP)) {
    boolean vip = getIntent().getBooleanExtra(DetailActivity.EXTRA_VIP, false);
}
```

**What to change:** pick a default that cannot collide with a real value, or branch on `hasExtra`.
**Check it works:** launching `DetailActivity` directly (no extras) shows “(missing)” and does not crash.
**Traps:**
- `getStringExtra` returns `null`, not `""`; calling `.trim()` on it crashes.
- `getExtras()` can be `null`; `getExtras().getString(...)` is an NPE.
- `getSerializableExtra` can return an object of another class; check `instanceof`.

<details><summary>Why</summary>

An Intent is a message from an untrusted caller, including another app or a stale shortcut. A missing key is normal, not an error, so every read needs a defined fallback.

</details>

## Return a result — registerForActivityResult

Four parts, all visible in `MainActivity` and `EditorActivity`:

1. **Register once, at field level**, before `onCreate` finishes. The Activity Result API needs the registration before the Activity is `STARTED`.
2. **Launch** with `launcher.launch(intent)` instead of `startActivity`.
3. **The child sets the result** and calls `finish()`: `setResult(RESULT_OK, data); finish();`.
4. **The callback checks the code and the data**: `RESULT_OK` and `getData() != null`.

```java
private final ActivityResultLauncher<Intent> editorLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                String text = result.getData().getStringExtra(EditorActivity.EXTRA_TEXT);
            }
        });

editorLauncher.launch(new Intent(this, EditorActivity.class));
```

**What to change:** the contract (`StartActivityForResult`), the request logic, and the result keys.
**Check it works:** Save returns the typed text to `picked`; Cancel or Back leaves `picked` unchanged.
**Traps:**
- Registering inside `onCreate` under an `if` can throw “attempting to register while current state is RESUMED”; keep it unconditional.
- `result.getData()` is `null` when the user pressed Back or the child set no data.
- Do not call `startActivityForResult` and the new launcher for the same flow; pick one.
- The callback runs on the main thread after the child finishes.

<details><summary>Why</summary>

The launcher registers a callback with the Activity's result registry. The system stores the result against that registration, so a recreated Activity still receives it; the old request-code API relies on an integer you must manage yourself.

</details>

## Old startActivityForResult (deprecated, reference only)

Deprecated in API 30, still runs. Do not paste this into the new pattern; it is here because older tutorials and your own past submissions use it.

```java
private static final int REQUEST_EDIT = 1;

// caller
startActivityForResult(new Intent(this, EditorActivity.class), REQUEST_EDIT);

// caller, callback
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK && data != null) {
        String text = data.getStringExtra(EditorActivity.EXTRA_TEXT);
    }
}
```

**What to change:** the request code must be unique per flow; check both `requestCode` and `resultCode`.
**Check it works:** the same Save/Cancel behaviour as the new API.
**Traps:**
- Forgetting `super.onActivityResult(...)` breaks other callbacks.
- The method is deprecated, not removed; it still compiles with a warning.
- Back returns `RESULT_CANCELED` and usually `data == null`.

<details><summary>Why</summary>

The old API maps an integer request code to a callback after the child finishes. The new API replaces the integer with a typed launcher, which is why it survives recreation and needs no request-code constants.

</details>

## finish() and the back stack

- `startActivity` pushes the target onto the current task's back stack. The caller is stopped, not destroyed.
- Back pops the top Activity: the target is destroyed, the caller goes `onRestart → onStart → onResume`.
- `finish()` closes the current Activity immediately, with the same stack effect as Back.
- `finishAffinity()` closes every Activity in the task.
- A result screen that calls `finish()` without `setResult` returns `RESULT_CANCELED`.

| Action | Back stack after | Caller state |
|---|---|---|
| `startActivity(Detail)` | Main → Detail | `onPause`, `onStop` |
| Back from Detail | Main | `onRestart`, `onStart`, `onResume` |
| `finish()` in Detail | Main | same as Back |
| `finishAffinity()` in Detail | empty, task closes | destroyed |
| CLEAR_TOP to Main | Main only | recreated, or `onNewIntent` with SINGLE_TOP |

**What to change:** choose `finish()` for “done with this screen”; let Back do it when no result is needed.
**Check it works:** Back from Detail returns to the same Main instance with its fields still filled.
**Traps:**
- A stopped Activity can still be killed by the system under memory pressure; fields are not a persistence guarantee.
- `finish()` does not clear the whole stack; use `finishAffinity()` for that.
- Calling `finish()` before `setResult` discards the result.

<details><summary>Why</summary>

The back stack is a task-level list of Activity records. Back and `finish()` pop one record; `CLEAR_TOP` pops everything above the target; `finishAffinity` pops the task.

</details>

## FLAG_ACTIVITY_CLEAR_TOP

Use it to return to an Activity that is already lower in the stack without stacking a second copy:

```java
Intent intent = new Intent(this, MainActivity.class);
intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
startActivity(intent);
```

Without `SINGLE_TOP`, the existing `MainActivity` is finished and a new one is created, so its fields reset. With `SINGLE_TOP`, the existing instance receives `onNewIntent` instead.

**What to change:** the target class and whether you want the old instance reused.
**Check it works:** from Detail, the button returns to Main and Back exits the app (Detail is gone).
**Traps:**
- `CLEAR_TOP` alone recreates the target on a standard launch; add `SINGLE_TOP` to keep it.
- `onNewIntent` must call `setIntent(intent)` if later code reads `getIntent()`.
- The flag affects the task, not a single Intent's extras; a recreated target loses unsaved fields.

<details><summary>Why</summary>

`CLEAR_TOP` finds the target Activity record and removes everything above it. `SINGLE_TOP` decides whether that record is reused (`onNewIntent`) or replaced (destroy + create).

</details>

## Up navigation — android:parentActivityName

The manifest declares the parent:

```xml
<activity
    android:name=".DetailActivity"
    android:exported="false"
    android:parentActivityName=".MainActivity" />
```

The Activity enables the arrow and handles it:

```java
if (getSupportActionBar() != null) {
    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
}

@Override
public boolean onOptionsItemSelected(MenuItem item) {
    if (item.getItemId() == android.R.id.home) {
        NavUtils.navigateUpFromSameTask(this);
        return true;
    }
    return super.onOptionsItemSelected(item);
}
```

**What to change:** the parent class and the Activity that shows the arrow.
**Check it works:** a left arrow appears in Detail's app bar; tapping it returns to Main.
**Traps:**
- The arrow needs an ActionBar theme; with `NoActionBar`, `getSupportActionBar()` is `null`.
- Return `true` when handled, otherwise the event falls through to `super`.
- Up is not identical to Back: `NavUtils` may recreate the parent if it is not in the task.
- The parent must be declared, or `NavUtils` has nothing to navigate to.

<details><summary>Why</summary>

`parentActivityName` records the hierarchical parent. The app bar turns that into an Up button; `NavUtils` builds the parent Intent with `CLEAR_TOP`, so Up behaves like “go to my parent”, not “undo the last screen”.

</details>

## Implicit intents — ACTION_VIEW and ACTION_DIAL

No target class: the system finds an app that can handle the action and data.

```java
Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cityu.edu.hk"));
Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:12345678"));
```

```java
try {
    startActivity(view);
} catch (ActivityNotFoundException e) {
    Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show();
}
```

**What to change:** the `Uri` scheme (`https:`, `tel:`, `geo:`, `mailto:`) and the action.
**Check it works:** Browse opens a browser; Dial opens the dialer with the number filled in.
**Traps:**
- `ACTION_DIAL` needs no permission; `ACTION_CALL` needs `CALL_PHONE` and a runtime grant.
- A device with no handler throws `ActivityNotFoundException`; always catch it.
- On API 30+, `resolveActivity` can return `null` because of package visibility even when a handler exists; catching the exception is the robust check.
- Do not put a `file:` URI in an implicit intent on API 24+; it throws `FileUriExposedException`.

<details><summary>Why</summary>

An implicit intent describes an action and data, not a component. The package manager matches it against installed filters and shows a chooser if several apps qualify; `ACTION_VIEW` + `https` is the standard “open this link”.

</details>

## Intent filter — receive shared text

Manifest entry (already in the complete manifest above):

```xml
<activity
    android:name=".ShareActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.SEND" />
        <category android:name="android.intent.category.DEFAULT" />
        <data android:mimeType="text/plain" />
    </intent-filter>
</activity>
```

`ShareActivity.java` — complete file.

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ShareActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        TextView view = findViewById(R.id.detail_text);
        Intent intent = getIntent();
        String shared = intent.getStringExtra(Intent.EXTRA_TEXT);

        if (Intent.ACTION_SEND.equals(intent.getAction())
                && "text/plain".equals(intent.getType())
                && shared != null) {
            view.setText(shared);
        } else {
            view.setText(getString(R.string.msg_no_share));
        }

        Button home = findViewById(R.id.detail_home);
        home.setText(R.string.btn_close);
        home.setOnClickListener(v -> finish());
    }
}
```

**What to change:** the action and `mimeType`; read `EXTRA_TEXT` for text, `EXTRA_STREAM` for an image.
**Check it works:** select text in a browser or another app, Share, and choose this app; the text appears.
**Traps:**
- `android:exported="true"` is required for another app to launch it on API 31+.
- The `DEFAULT` category is required for an implicit launch; a filter without it is ignored.
- `getAction()` and `getType()` can be `null`; compare with the constant on the left.
- The receiving app must declare the filter; `startActivity` from the sender does the rest.

<details><summary>Why</summary>

An intent filter advertises what a component accepts. The system matches action, category, and data, then lets the user pick your app from the share sheet; your Activity reads the same extras the sender wrote.

</details>

## Passing a small object — two ways

### Way 1: individual extras

Already in `MainActivity.openDetail` and `DetailActivity`:

```java
intent.putExtra(DetailActivity.EXTRA_NAME, nameText);
intent.putExtra(DetailActivity.EXTRA_AGE, ageValue);
intent.putExtra(DetailActivity.EXTRA_SCORE, scoreValue);
```

Pros: every field is typed, no extra class, easy to read in the target. Cons: verbose, and the target must know each key.

### Way 2: Serializable

`Student.java` — complete file.

```java
package com.example.lab;

import java.io.Serializable;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int age;
    private final double score;
    private final boolean vip;

    public Student(String name, int age, double score, boolean vip) {
        this.name = name;
        this.age = age;
        this.score = score;
        this.vip = vip;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getScore() {
        return score;
    }

    public boolean isVip() {
        return vip;
    }
}
```

Write and read:

```java
Student student = new Student("Ada", 21, 91.5, true);
intent.putExtra(DetailActivity.EXTRA_STUDENT, student);

Serializable raw = getIntent().getSerializableExtra(DetailActivity.EXTRA_STUDENT);
Student received = raw instanceof Student ? (Student) raw : null;
```

Pros: one key, one object, easy to grow. Cons: reflection-based, slower than `Parcelable`, and the class must be on both sides (same app, so fine).

**Parcelable note.** `Parcelable` is the Android-native, faster interface; implementing it by hand needs `describeContents()`, `writeToParcel(Parcel, int)`, and a `CREATOR` field (about 30–40 lines). For a small exam object, `Serializable` is shorter. A `Parcelable` read uses `getParcelableExtra(KEY)`.

**What to change:** the class name and fields; keep `serialVersionUID` stable while testing.
**Check it works:** `Open Detail (Serializable)` shows the student's name, age, score, and VIP flag.
**Traps:**
- The key and the type must match. `getStringExtra("student")` on a `Student` extra returns `null`, and the screen silently shows the default.
- A field that is not `Serializable` throws `NotSerializableException` when the Intent is sent.
- Changing the class without a fixed `serialVersionUID` can throw `InvalidClassException` after a reinstall; keep `1L`.
- `getSerializableExtra` is deprecated in API 33 but is the right call at `compileSdk 32`.

<details><summary>Why</summary>

`Serializable` writes the object graph with Java serialization; `Parcelable` writes fields explicitly for Android's shared memory. Both travel inside the Intent's `Bundle`, so the receiving Activity must cast to the exact class that was written.

</details>

## Copy-paste checklist

- [ ] Every Activity is in the manifest; internal screens `exported="false"`, launcher/share target `true`.
- [ ] Extras use `public static final` key constants from the target class.
- [ ] The getter matches the `putExtra` type, and a missing key has a safe default.
- [ ] `registerForActivityResult` is a field initializer, not inside an `if` in `onCreate`.
- [ ] The child calls `setResult(...)` **before** `finish()`.
- [ ] `parentActivityName` is declared and the theme has an ActionBar for the Up arrow.
- [ ] Implicit intents are wrapped in `try/catch (ActivityNotFoundException)`.
- [ ] Back from the second screen returns to the same first-screen instance with its fields intact.


---

<!-- 04-recyclerview-list.md -->

# 04 — RecyclerView: any list, in one page

**If the paper says "display a list", "show records", "history", "items", "results" — this is the page.** The adapter is the part people lose time on, so the whole chain is here: row XML → model → adapter → Activity.

Package in the listings: `com.example.lab`. Replace it.

---

## 1. The chain

```text
row XML  ->  ViewHolder  ->  Adapter  ->  RecyclerView + LayoutManager
```

Five things must all exist or the list is blank:

1. `<androidx.recyclerview.widget.RecyclerView android:id="@+id/list" ...>` in the layout.
2. A row layout with real ids.
3. A `ViewHolder` that binds those ids.
4. An adapter with `onCreateViewHolder`, `onBindViewHolder`, `getItemCount`.
5. `setLayoutManager(...)` **and** `setAdapter(...)` in the Activity.

## 2. Dependency

The new-project template usually includes it. If not:

```groovy
implementation 'androidx.recyclerview:recyclerview:1.2.1'
```

Sync, or nothing resolves.

## 3. `res/layout/item_row.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:padding="16dp">

    <TextView
        android:id="@+id/row_text"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="18sp" />
</LinearLayout>
```

## 4. The model — `data/Note.java`

```java
package com.example.lab.data;

public class Note {
    public final long id;
    public final String body;

    public Note(long id, String body) {
        this.id = id;
        this.body = body;
    }
}
```

## 5. The adapter — `NoteAdapter.java`

```java
package com.example.lab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteHolder> {

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
    }

    private final List<Note> items = new ArrayList<>();
    private final OnNoteClickListener clickListener;
    private final OnNoteClickListener longClickListener;

    public NoteAdapter(OnNoteClickListener clickListener,
                       OnNoteClickListener longClickListener) {
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    public void submit(List<Note> notes) {
        items.clear();
        items.addAll(notes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new NoteHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteHolder holder, int position) {
        Note note = items.get(position);
        holder.text.setText(note.body);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onNoteClick(note);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onNoteClick(note);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class NoteHolder extends RecyclerView.ViewHolder {
        final TextView text;

        NoteHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.row_text);
        }
    }
}
```

<details><summary>Why each line matters</summary>
- `inflate(R.layout.item_row, parent, false)` — `false` means "do not attach yet"; `true` returns the parent and crashes the layout.
- `getItemCount()` controls the row count. Returning 0 is the usual cause of a blank list.
- `onBindViewHolder` runs for recycled rows, so **every** field must be set each time or stale values appear.
- Click listeners are set in `onBind`, not in the holder constructor, so each row gets its own note.
</details>

## 6. The Activity — `ListActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;
import com.example.lab.data.NoteDb;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private NoteDb db;
    private NoteAdapter adapter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        db = new NoteDb(this);
        empty = findViewById(R.id.empty);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(
                note -> Toast.makeText(this, note.body, Toast.LENGTH_SHORT).show(),
                this::confirmDelete);
        list.setAdapter(adapter);

        findViewById(R.id.add_sample).setOnClickListener(v -> addSample());
        reload();
    }

    private void addSample() {
        String body = "Sample " + (adapter.getItemCount() + 1);
        io.execute(() -> {
            db.insert(body);
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void reload() {
        io.execute(() -> {
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void confirmDelete(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete \"" + note.body + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> delete(note))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void delete(Note note) {
        io.execute(() -> {
            db.delete(note.id);
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void updateEmpty() {
        empty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}
```

## 7. The layout with an empty state — `res/layout/activity_list.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <Button
        android:id="@+id/add_sample"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Add sample item" />

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/list"
            android:layout_width="match_parent"
            android:layout_height="match_parent" />

        <TextView
            android:id="@+id/empty"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:text="No items yet" />
    </FrameLayout>
</LinearLayout>
```

## 8. Grid instead of a list

```java
list.setLayoutManager(new GridLayoutManager(this, 2));
```

Nothing else changes. For a horizontal carousel:

```java
list.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
```

## 9. `ListAdapter` + `DiffUtil` (only if the paper names it)

```java
package com.example.lab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;

public class NoteListAdapter extends ListAdapter<Note, NoteListAdapter.Holder> {

    public NoteListAdapter() {
        super(DIFF);
    }

    private static final DiffUtil.ItemCallback<Note> DIFF =
            new DiffUtil.ItemCallback<Note>() {
                @Override
                public boolean areItemsTheSame(@NonNull Note a, @NonNull Note b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Note a, @NonNull Note b) {
                    return a.body.equals(b.body);
                }
            };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new Holder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.text.setText(getItem(position).body);
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView text;

        Holder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.row_text);
        }
    }
}
```

Then `adapter.submitList(notes);` instead of `submit(...)`. The list must be a **new** list each time, or DiffUtil compares an object with itself.

## 10. Multiple row types (only if the paper asks)

```java
@Override
public int getItemViewType(int position) {
    return items.get(position).body.length() > 20 ? 1 : 0;
}

@NonNull
@Override
public NoteHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    int layout = viewType == 1 ? R.layout.item_row_large : R.layout.item_row;
    View row = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
    return new NoteHolder(row);
}
```

## 11. `ListView` fallback

If RecyclerView will not resolve and you are out of time:

```java
ListView list = findViewById(R.id.list);
ArrayAdapter<String> adapter = new ArrayAdapter<>(
        this, android.R.layout.simple_list_item_1, items);
list.setAdapter(adapter);
list.setOnItemClickListener((parent, view, position, id) ->
        Toast.makeText(this, items.get(position), Toast.LENGTH_SHORT).show());
```

It is a partial solution if the paper names RecyclerView, but a visible list beats a blank one.

## Traps

- Blank list: no `LayoutManager`, or `getItemCount()` returns 0.
- `inflate(..., true)` throws `IllegalStateException` — the child already has a parent.
- `R.id.row_text` missing from the row layout → `NullPointerException` in `onBind`.
- Recycled rows keep old values if you skip a field in `onBind`.
- Calling `notifyDataSetChanged()` after mutating the same `List` object works; after replacing the object, pass the new one to the adapter.
- Adapter and Activity must agree on the item type; `List<Object>` and casts is how that goes wrong.

---

Next: [05 — Storage](05-storage-sqlite-preferences-files.md) · [01 — Setup](01-setup-gradle-manifest.md) · [FIND](FIND.md)


---

<!-- 05-storage-sqlite-preferences-files.md -->

# 05 — Storage: prefs, files, SQLite, Room

**Pick by the wording of the paper:**

| Paper says | Use |
|---|---|
| "remember", "last value", "settings", "small" | SharedPreferences |
| "save a note", "export", "read a text file" | Internal file |
| "records", "list survives restart", "history", "query", "delete" | SQLite |
| "use Room" (named explicitly) | Room |

When in doubt, use **SQLite**: it also handles the list case, and the paper usually wants rows.

---

## 1. SharedPreferences — complete helper

`data/Prefs.java`

```java
package com.example.lab.data;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String FILE = "app_prefs";
    private static final String KEY_NAME = "name";
    private static final String KEY_COUNT = "count";
    private static final String KEY_LAST = "last_result";

    private final SharedPreferences prefs;

    public Prefs(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public void saveName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public String loadName() {
        return prefs.getString(KEY_NAME, "");
    }

    public void saveCount(int count) {
        prefs.edit().putInt(KEY_COUNT, count).apply();
    }

    public int loadCount() {
        return prefs.getInt(KEY_COUNT, 0);
    }

    public void saveLast(double value) {
        prefs.edit().putFloat(KEY_LAST, (float) value).apply();
    }

    public double loadLast() {
        return prefs.getFloat(KEY_LAST, 0f);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
```

**In the Activity**

```java
Prefs prefs = new Prefs(this);

// on create: restore
nameInput.setText(prefs.loadName());
countView.setText(String.valueOf(prefs.loadCount()));

// when a valid value exists: save
prefs.saveName(nameInput.getText().toString().trim());
```

<details><summary>Why</summary>
`apply()` writes asynchronously and is the normal choice; `commit()` blocks and returns a boolean. The second argument of every getter is the value returned when the key is absent — it is not a default that gets written. Preferences store primitives only (plus `StringSet`); a list must be serialised or put in SQLite.
</details>

---

## 2. Internal file — complete helper

`data/FileStore.java`

```java
package com.example.lab.data;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class FileStore {
    private static final String FILE = "note.txt";

    private final Context context;

    public FileStore(Context context) {
        this.context = context;
    }

    public void save(String text) throws IOException {
        try (FileOutputStream out = context.openFileOutput(FILE, Context.MODE_PRIVATE)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    /** @return "" when the file does not exist yet. */
    public String load() throws IOException {
        try (FileInputStream in = context.openFileInput(FILE)) {
            byte[] buffer = new byte[in.available()];
            int read = in.read(buffer);
            return new String(buffer, 0, Math.max(read, 0), StandardCharsets.UTF_8);
        } catch (FileNotFoundException e) {
            return "";
        }
    }

    public void append(String line) throws IOException {
        try (FileOutputStream out =
                     context.openFileOutput(FILE, Context.MODE_PRIVATE | Context.MODE_APPEND)) {
            out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
        }
    }

    public boolean delete() {
        return context.deleteFile(FILE);
    }

    public String[] list() {
        return context.fileList();
    }
}
```

**In the Activity**

```java
FileStore store = new FileStore(this);

try {
    store.save(noteInput.getText().toString());
    status.setText("Saved");
} catch (IOException e) {
    status.setText("Save failed: " + e.getClass().getSimpleName());
}
```

The file lands in `/data/data/<package>/files/note.txt`. No permission is needed. `FileNotFoundException` on the first read is normal.

---

## 3. SQLite — the full helper

This is the version to type when the paper wants a list that survives closing the app. It is the one from the `solved/` project.

`data/Note.java`

```java
package com.example.lab.data;

public class Note {
    public final long id;
    public final String body;

    public Note(long id, String body) {
        this.id = id;
        this.body = body;
    }
}
```

`data/NoteDb.java`

```java
package com.example.lab.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class NoteDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "notes.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "notes";

    public NoteDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "body TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No migration for this lab.
    }

    public long insert(String body) {
        ContentValues values = new ContentValues();
        values.put("body", body);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public List<Note> queryAll() {
        List<Note> notes = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(
                TABLE,
                new String[]{"_id", "body"},
                null, null, null, null,
                "_id DESC");
        try {
            int idColumn = cursor.getColumnIndexOrThrow("_id");
            int bodyColumn = cursor.getColumnIndexOrThrow("body");
            while (cursor.moveToNext()) {
                notes.add(new Note(cursor.getLong(idColumn), cursor.getString(bodyColumn)));
            }
        } finally {
            cursor.close();
        }
        return notes;
    }

    public int update(long id, String body) {
        ContentValues values = new ContentValues();
        values.put("body", body);
        return getWritableDatabase().update(
                TABLE, values, "_id = ?", new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete(
                TABLE, "_id = ?", new String[]{String.valueOf(id)});
    }

    public int count() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE, null);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }
}
```

**Call it off the UI thread** (see [06](06-threading-handler-executor.md)):

```java
ExecutorService io = Executors.newSingleThreadExecutor();
Handler main = new Handler(Looper.getMainLooper());

io.execute(() -> {
    db.insert(body);
    List<Note> fresh = db.queryAll();
    main.post(() -> adapter.submit(fresh));
});
```

### 3a. Query with a condition

```java
Cursor cursor = getReadableDatabase().query(
        TABLE,
        new String[]{"_id", "body"},
        "body LIKE ?",                 // WHERE
        new String[]{"%" + term + "%"}, // args, one per ?
        null, null,
        "_id DESC",                    // ORDER BY
        "50");                         // LIMIT
```

### 3b. Upsert — "the same day replaces the old row" (A05 pattern)

```java
public void saveOrReplace(String day, double bmi) {
    ContentValues values = new ContentValues();
    values.put("day", day);
    values.put("bmi", bmi);
    getWritableDatabase().insertWithOnConflict(
            "history", null, values, SQLiteDatabase.CONFLICT_REPLACE);
}
```

With a unique index on `day`:

```java
db.execSQL("CREATE TABLE history ("
        + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
        + "day TEXT NOT NULL UNIQUE, "
        + "bmi REAL NOT NULL)");
```

`CONFLICT_REPLACE` deletes the conflicting row and inserts the new one, so the `_id` changes. If the app must keep the id, use `CONFLICT_IGNORE` then `update`.

### 3c. Date-range query — "last 30 days"

```java
String since = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .format(new Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000));

Cursor cursor = db.query("history",
        new String[]{"_id", "day", "bmi"},
        "day >= ?", new String[]{since},
        null, null, "day ASC");
```

## 4. Room (only when the paper names it)

Add to `app/build.gradle`:

```groovy
    implementation 'androidx.room:room-runtime:2.4.3'
    annotationProcessor 'androidx.room:room-compiler:2.4.3'
```

`data/Note.java` — the entity

```java
package com.example.lab.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String body;

    public Note(String body) {
        this.body = body;
    }
}
```

`data/NoteDao.java`

```java
package com.example.lab.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NoteDao {
    @Insert
    long insert(Note note);

    @Query("SELECT * FROM notes ORDER BY id DESC")
    List<Note> queryAll();

    @Delete
    void delete(Note note);
}
```

`data/AppDatabase.java`

```java
package com.example.lab.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Note.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;

    public abstract NoteDao noteDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "app.db").build();
                }
            }
        }
        return instance;
    }
}
```

Usage: `AppDatabase.get(this).noteDao().insert(new Note(body));` — still off the UI thread.

<details><summary>Why Room is usually the wrong choice in a timed test</summary>
It adds an annotation processor, a sync, and three files. Room's advantage is compile-checked queries. If the paper does not say "Room", plain `SQLiteOpenHelper` is fewer moving parts and no build risk.
</details>

## 5. External files and media

App-private external (no permission, disappears on uninstall):

```java
File dir = getExternalFilesDir(null);
File file = new File(dir, "note.txt");
```

Public media on Android 10+ requires `MediaStore`, and on API 33+ the `READ_MEDIA_*` permissions. Do not start here unless the paper explicitly says "gallery" or "public storage".

## 6. Which to save: a checklist

- Save on **valid** input only, after validation passes.
- Restore in `onCreate`, before the user can interact.
- Restore UI text from the store in `onCreate`, not in `onResume`, unless the screen must refresh when returning from another Activity.
- If the value is also shown in a list, saving means "insert row + reload list", not "update a TextView".
- Rotation is not a reason to use storage — use `onSaveInstanceState` for that ([11](11-lifecycle-state.md)).

## Traps

- Table or column name mismatch → `SQLiteException: no such column`.
- Forgetting `cursor.close()` leaks a cursor per load.
- `getColumnIndexOrThrow` with a name not in the projection.
- Preferences returning the default because the key string differs by a character.
- Writing to storage on the main thread: fine for one small write, not for a list of rows.
- `MODE_APPEND` alone overwrites; it must be OR-ed with `MODE_PRIVATE`.

---

Next: [04 — RecyclerView](04-recyclerview-list.md) · [06 — Threads](06-threading-handler-executor.md) · [FIND](FIND.md)


---

<!-- 06-threading-handler-executor.md -->

# 06 — Threads, Handler, Executor

**Use this page when the paper says:** "in the background", "do not freeze the screen", "the UI must stay responsive", "show progress while it loads", "read a file or the database", "update the screen when it finishes".

**Package:** every listing uses `com.example.lab`. Replace it with the package Android Studio generated for your project, and keep the folder under `app/src/main/java/` in step with it.

**Project:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById`. This page adds no Gradle dependency.

## The 30-second version

| Question | Answer |
|---|---|
| Which thread may touch a view? | The main (UI) thread only. |
| How does work get off it? | `ExecutorService`, `Thread`, or legacy `AsyncTask`. |
| How does the result get back? | `Handler(Looper.getMainLooper()).post(...)` or `runOnUiThread(...)`. |
| Where is the executor created? | Once, as an Activity field. |
| Where is it stopped? | `onDestroy()`, with `shutdownNow()`. |
| What guards a late callback? | `isFinishing()` / `isDestroyed()` check |

**Pattern picker**

| The paper wants | Use | Section |
|---|---|---|
| One background job, then update a view | `ExecutorService` + `Handler` | 5 |
| A single throw-away background job | `Thread` + `runOnUiThread` | 6 |
| A file or SQLite read/write off the UI thread | Executor, same shape | 7 |
| The course's `AsyncTask` form | `AsyncTask` (deprecated) | 9 |
| A Kotlin/coroutines question | note only | 10 |

**Files on this page**

| File | Role |
|---|---|
| `AndroidManifest.xml` | registers both Activities |
| `res/layout/activity_threads.xml` | executor / thread / file screen |
| `ThreadsActivity.java` | the full working example |
| `res/layout/activity_async_task.xml` | AsyncTask screen |
| `AsyncTaskActivity.java` | legacy AsyncTask form |

## 1. The rule

Android's view toolkit is **not thread-safe**. A view hierarchy belongs to the thread that created it — the main thread — and only that thread may call its methods. A worker that calls `setText` throws:

```text
android.view.ViewRootImpl$CalledFromWrongThreadException:
Only the original thread that created a view hierarchy can touch its views.
```

The main thread also runs input dispatch, lifecycle callbacks, `Handler` messages and drawing. Block it and the app stops responding; Android shows an ANR after roughly five seconds without input handling.

```text
main thread ── click ──► io.execute(task)
                             │  worker: file / DB / network / decode
                             ▼
main thread ◄── main.post(result) ── Handler(Looper.getMainLooper())
```

Three handoffs, all valid from an Activity:

| Call | Notes |
|---|---|
| `runOnUiThread(runnable)` | Activity method; runs immediately if already on main. |
| `view.post(runnable)` | Queues on the view's thread; useful when you only hold the view. |
| `new Handler(Looper.getMainLooper()).post(runnable)` | Reusable field; cancellable with `removeCallbacksAndMessages(null)`. |

<details><summary>Why</summary>

A `View` is a plain object with mutable fields, and the toolkit does not synchronize them. If a worker writes `text` while the main thread is measuring or drawing, the view can render a half-updated state, or a listener can observe a field mid-change. Instead of locking every view, Android checks the thread at the point of the call and throws. That is why the rule is absolute rather than advisory: the exception is the framework refusing an unsafe write, not a style warning.

The check is about the **view hierarchy's** thread, which for a normal app is the main thread of the process. A `Handler` does not create a thread; it only enqueues a message onto the `Looper` of the thread it was built on. `Handler(Looper.getMainLooper())` therefore runs its `Runnable` on main whenever that `Runnable` was posted from.

</details>

**Traps**

- Blocking the main thread does not throw; it freezes the app and ends in an ANR.
- `Toast.makeText(...).show()` from a worker is not reliable: without a `Looper` on that thread it can throw `RuntimeException: Can't toast on a thread that has not called Looper.prepare()`. Post it.
- `runOnUiThread` after `finish()` still runs — the view is merely detached. Guard it.
- A `Handler` built on a worker thread that has no `Looper` throws at construction.

## 2. Register both screens

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="Threads"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.DarkActionBar">

        <activity
            android:name=".AsyncTaskActivity"
            android:exported="false" />

        <activity
            android:name=".ThreadsActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**What to change**

- Keep your generated `android:theme` line if it names a theme in `res/values/themes.xml`; `Theme.AppCompat.Light.DarkActionBar` is used here because it always resolves with AppCompat.
- If `ThreadsActivity` is not the launcher, move the `<intent-filter>` to your real first screen.
- Add `android:icon="@mipmap/ic_launcher"` if you want the template icon back.

**Check it works**

- The app installs and opens on the executor screen; the title bar reads "Threads".
- Only one launcher icon exists; `AsyncTaskActivity` has no intent filter, so it can only be opened with an Intent.

**Traps**

- A missing `<activity>` entry throws `ActivityNotFoundException` only when you navigate to it.
- `android:exported` is required on any component with an intent filter once `targetSdk` is 31+.
- A package mismatch between `namespace` and `package com.example.lab;` shows up as `R` not found.

## 3. The screen

**`app/src/main/res/layout/activity_threads.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/threads_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Ready"
        android:textSize="18sp" />

    <ProgressBar
        android:id="@+id/threads_progress"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center_horizontal"
        android:layout_marginTop="12dp"
        android:visibility="gone" />

    <Button
        android:id="@+id/threads_executor"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Load with Executor" />

    <Button
        android:id="@+id/threads_thread"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Load with Thread" />

    <Button
        android:id="@+id/threads_file"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Read a file off the UI thread" />

    <Button
        android:id="@+id/threads_clear"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Clear" />
</LinearLayout>
```

**What to change**

- Rename ids only if you also rename them in `ThreadsActivity`.
- Add an `EditText` above the buttons when the work needs an input; read it **before** starting the worker, because views are main-thread only.

**Check it works**

- The screen shows the status line, four buttons and no spinner.
- Rotating the empty screen keeps every button visible and does not crash.

**Traps**

- `android:layout_gravity` on the `ProgressBar` only centres it inside a `LinearLayout`.
- A `ScrollView` root would need exactly one child; this layout does not need scrolling.
- A view with a duplicate id in the same layout fails at inflation.

## 4. The full Activity

**`app/src/main/java/com/example/lab/ThreadsActivity.java`**

```java
package com.example.lab;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadsActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private TextView status;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_threads);

        status = findViewById(R.id.threads_status);
        progress = findViewById(R.id.threads_progress);

        findViewById(R.id.threads_executor).setOnClickListener(v -> loadWithExecutor());
        findViewById(R.id.threads_thread).setOnClickListener(v -> loadWithThread());
        findViewById(R.id.threads_file).setOnClickListener(v -> loadFile());
        findViewById(R.id.threads_clear).setOnClickListener(v -> status.setText("Ready"));
    }

    /** Executor + Handler: the default choice for one background job. */
    private void loadWithExecutor() {
        status.setText("Working on an executor...");
        progress.setVisibility(View.VISIBLE);
        io.execute(() -> {
            String result = slowWork("executor");
            main.post(() -> showResult(result));
        });
    }

    /** Plain Thread + runOnUiThread: shorter, but no queue and no reuse. */
    private void loadWithThread() {
        status.setText("Working on a thread...");
        progress.setVisibility(View.VISIBLE);
        new Thread(() -> {
            String result = slowWork("thread");
            runOnUiThread(() -> showResult(result));
        }, "worker").start();
    }

    /** File IO on the same executor; SQLite would go in exactly the same place. */
    private void loadFile() {
        status.setText("Reading a file...");
        progress.setVisibility(View.VISIBLE);
        io.execute(() -> {
            String result;
            try {
                result = fileRoundTrip();
            } catch (IOException e) {
                result = "File error: " + e.getMessage();
            }
            final String text = result;
            main.post(() -> showResult(text));
        });
    }

    /** Stands in for a database query, a network call or a bitmap decode. */
    private String slowWork(String tag) {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return tag + " interrupted";
        }
        return tag + " finished at " + System.currentTimeMillis();
    }

    /** Writes on the first run, reads on later runs, so persistence is visible. */
    private String fileRoundTrip() throws IOException {
        try {
            return "File read: " + readText("result.txt");
        } catch (FileNotFoundException e) {
            writeText("result.txt", "created " + System.currentTimeMillis());
            return "File created: " + readText("result.txt");
        }
    }

    private void writeText(String name, String text) throws IOException {
        try (FileOutputStream out = openFileOutput(name, MODE_PRIVATE)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String readText(String name) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (FileInputStream in = openFileInput(name);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    /** Runs on the main thread; the guard drops results for a dead Activity. */
    private void showResult(String text) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        progress.setVisibility(View.GONE);
        status.setText(text);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
        main.removeCallbacksAndMessages(null);
    }
}
```

**Method map**

| Method | Pattern | Section |
|---|---|---|
| `loadWithExecutor()` | `ExecutorService` + `Handler` | 5 |
| `loadWithThread()` | `Thread` + `runOnUiThread` | 6 |
| `loadFile()` | file IO off the UI thread | 7 |
| `showResult()` | main-thread handoff + destroy guard | 5 |
| `onDestroy()` | `shutdownNow()` + handler cleanup | 8 |

## 5. Pattern: ExecutorService + Handler

The whole shape is three lines: create the executor once, `execute` a lambda, do the work, `post` the result.

```text
field:   io   = Executors.newSingleThreadExecutor()
field:   main = new Handler(Looper.getMainLooper())

click -> io.execute(() -> { result = slow(); main.post(() -> view.setText(result)); })
```

<details><summary>Why</summary>

Creating an OS thread costs stack allocation and a system call; `newSingleThreadExecutor()` creates one worker and reuses it for every task. A single-thread executor also **serialises** the tasks, which is what you want for SQLite writes and for "load, then reload" flows: two taps cannot interleave their database work.

`execute` returns immediately, so the click handler finishes and the main thread goes back to draining input. `Handler.post` puts the `Runnable` at the tail of the main queue; it runs after the current lifecycle callback and after any pending input, never in the middle of one.

</details>

**What to change**

- Replace the body of `slowWork(...)` with the real work and keep the return value a `String` (or another immutable object) so it can cross threads safely.
- If you update two views, do both inside the single `main.post` lambda.
- To pass a number, `final int value = ...;` before posting, or use a field; a lambda can only capture effectively final locals.

**Check it works**

- Tap **Load with Executor**: status shows "Working on an executor...", the spinner appears, and after about 1.5 s the status shows `executor finished at ...`.
- While it runs, tap **Clear**: the status changes immediately, proving the UI thread is free; the worker's result replaces it when it arrives.
- Tap twice quickly: two tasks queue on the one worker and complete in order.

**Traps**

- `status.setText(...)` directly inside `io.execute` throws `CalledFromWrongThreadException`.
- Creating the executor inside the click listener leaks a thread per tap and never shuts them down.
- `main.post` after `shutdownNow()` can still run if it was already queued; `removeCallbacksAndMessages(null)` removes queued posts but not the running task.
- An uncaught exception on a worker thread reaches the default handler and kills the process; catch `Exception` and post the error text.

## 6. Pattern: Thread + runOnUiThread

```text
new Thread(() -> { result = slow(); runOnUiThread(() -> view.setText(result)); }).start();
```

<details><summary>Why</summary>

A `Thread` is the smallest unit the OS schedules; `start()` hands it to the scheduler and returns, while `run()` would execute the body on the calling thread. `runOnUiThread` is an `Activity` convenience that posts to the main queue when called from a worker, and executes inline when called from main. That inline behaviour is why the destroy guard still matters: a queued `runOnUiThread` body runs even if the Activity has since been destroyed.

Use a bare `Thread` for a single one-shot job you will never repeat. As soon as you need a queue, ordering, or reuse, the executor is shorter to reason about.

</details>

**What to change**

- Swap the body inside `loadWithThread` for your work; keep `start()`, never `run()`.
- Give the thread a name (second argument) so Logcat is readable.

**Check it works**

- Tap **Load with Thread**: same spinner and timing as the executor path.
- Tap **Clear** while it runs; the status changes at once, then the result arrives.

**Traps**

- `thread.run()` on the main thread runs `slowWork` on main and freezes the UI; no exception, just an ANR.
- A new thread per tap has no queue and no bound; ten taps means ten concurrent workers.
- `runOnUiThread` from a worker still runs after `onDestroy`; guard inside it.
- An uncaught exception in the thread kills the app; wrap the body.

## 7. Pattern: file and SQLite IO off the UI thread

`loadFile()` uses the same executor as any other slow call. `openFileOutput` / `openFileInput` are `Context` methods and are safe to call from a worker; they touch the app's private directory, so no permission is needed.

For SQLite, the calls go in exactly the same place:

| Call | Thread |
|---|---|
| `new NoteDb(this)` | main is acceptable; it does not open the file yet |
| `getWritableDatabase()`, `insert`, `update`, `delete` | worker |
| `query(...)` and the `Cursor` loop | worker |
| `cursor.close()` | worker, in `try`-with-resources |
| `adapter.notifyDataSetChanged()` or `textView.setText(...)` | main, inside `main.post` |

<details><summary>Why</summary>

File and database calls block on disk. A small write on a fast emulator may take a millisecond, which hides the bug; the same code on a cold device or a large table takes hundreds of milliseconds and drops frames, and a big query can pass the 5 s ANR limit.

SQLite is safe across threads but not free: one `SQLiteDatabase` connection serialises writes internally. Using a single-thread executor keeps the order of your operations the same as the order of the taps, which avoids "insert then query returns the old list" races.

</details>

**What to change**

- Change the filename and the text to your data.
- For SQLite: open the helper in the worker, build a `List<Note>` there, and pass the finished list to `main.post`, where the adapter is updated.
- Keep the progress indicator on while the worker runs and hide it in the same `main.post`.

**Check it works**

- First tap: `File created: created 1732...`.
- Second tap: `File read: created 1732...` with the **same** number, proving it came from disk.
- Close the app from Recents, reopen, tap again: same number again — the file survived process death.
- Rotate during the read: no crash.

**Traps**

- `FileNotFoundException` on the first run is normal, not an error; branch on it.
- `getWritableDatabase()` in `onCreate` can ANR on a large database; open it in the worker.
- A `Cursor` left open leaks; close it in `try`-with-resources.
- Do not keep an Activity in a static field for a long-lived DB helper; use `getApplicationContext()` if it must outlive the screen.

## 8. Pattern: shutdown in onDestroy

The end of the complete file above is the cleanup: `super.onDestroy()`, then `io.shutdownNow()`, then `main.removeCallbacksAndMessages(null)`. Those three calls are the whole pattern.

<details><summary>Why</summary>

The lambda passed to `execute` holds a reference to the Activity (through `status`, `showResult`, `this`). Until the task finishes, that reference keeps the destroyed Activity alive — a leak, and on rotation one leaked instance per rotation.

`shutdownNow()` drains the queue, interrupts the running task and returns the tasks that never ran. `shutdown()` would let queued tasks finish, which is wrong when the screen is gone. Neither method can force a task to stop: a thread blocked in a socket read only notices the interrupt when the read returns or the read timeout fires, which is another reason for `setReadTimeout`.

</details>

**What to change**

- Keep the cleanup calls in every Activity that owns an executor or a handler.
- If the executor is shared app-wide (a singleton), do **not** shut it down per Activity; only remove the handler callbacks.

**Check it works**

- Start a load, press Back immediately: no crash, no `ViewRootImpl` exception in Logcat.
- Rotate during a load: the new screen shows "Ready" (the old result is dropped), and Logcat shows no leak warning from the old instance.

**Traps**

- `shutdownNow()` does not guarantee the task stopped; the destroy guard is still required.
- `removeCallbacksAndMessages(null)` removes every post on that handler, including ones you wanted; that is fine only because this handler is owned by the Activity.
- After `shutdownNow()`, `execute` throws `RejectedExecutionException`; do not reuse the executor.

## 9. Pattern: AsyncTask (legacy form)

`AsyncTask` still compiles on `compileSdk 32`, but it is deprecated. Use it only when the paper or the lecture explicitly names it; otherwise the executor form is less code and no more fragile across rotation.

**`app/src/main/res/layout/activity_async_task.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/async_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Ready"
        android:textSize="18sp" />

    <ProgressBar
        android:id="@+id/async_progress"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:max="100"
        android:progress="0"
        android:visibility="gone" />

    <Button
        android:id="@+id/async_start"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Start AsyncTask" />
</LinearLayout>
```

**`app/src/main/java/com/example/lab/AsyncTaskActivity.java`**

```java
package com.example.lab;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

@SuppressWarnings("deprecation")
public class AsyncTaskActivity extends AppCompatActivity {
    private TextView status;
    private ProgressBar progress;
    private LoadTask task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_async_task);

        status = findViewById(R.id.async_status);
        progress = findViewById(R.id.async_progress);

        findViewById(R.id.async_start).setOnClickListener(v -> startTask());
    }

    private void startTask() {
        if (task != null && task.getStatus() == AsyncTask.Status.RUNNING) {
            return;
        }
        task = new LoadTask();
        task.execute();
    }

    /** Params = Void, Progress = Integer, Result = String. */
    private class LoadTask extends AsyncTask<Void, Integer, String> {
        @Override
        protected void onPreExecute() {
            status.setText("Working...");
            progress.setProgress(0);
            progress.setVisibility(View.VISIBLE);
        }

        @Override
        protected String doInBackground(Void... params) {
            for (int step = 1; step <= 4; step++) {
                if (isCancelled()) {
                    return null;
                }
                sleep(400);
                publishProgress(step * 20);
            }
            return "AsyncTask done after 4 steps";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            progress.setProgress(values[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            progress.setVisibility(View.GONE);
            if (result != null) {
                status.setText(result);
            }
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    protected void onDestroy() {
        if (task != null) {
            task.cancel(true);
        }
        super.onDestroy();
    }
}
```

<details><summary>Why</summary>

The four callbacks are the whole contract: `onPreExecute` (main) → `doInBackground` (worker, `publishProgress` allowed) → `onProgressUpdate` (main) → `onPostExecute` (main). Only `doInBackground` is off the UI thread, so only it may block, and it may not touch views.

`AsyncTask` was deprecated in API 30 because the task is tied to one Activity instance: rotation destroys that instance while the task keeps running, and `onPostExecute` then writes to a dead view. `cancel(true)` plus the `isCancelled()` check is the minimum defence. Since API 11, tasks also run **serially** on one background thread unless you pass an explicit executor, so it is not a parallelism tool.

</details>

**What to change**

- Replace the loop in `doInBackground` with the real work; call `publishProgress(20)`, `publishProgress(40)` and so on only if you need a bar.
- Return the type your screen needs, and update the `onPostExecute` parameter to match.
- Change `AsyncTask<Void, Integer, String>` consistently: the `extends` clause and each callback's parameter type.

**Check it works**

- Tap **Start AsyncTask**: status "Working...", bar advances 20 → 40 → 60 → 80, then "AsyncTask done after 4 steps" and the bar hides.
- Press Back mid-run: no crash and no `onPostExecute` on the destroyed instance (the task was cancelled).
- Rotate mid-run: same, because `onDestroy` cancels the old task.

**Traps**

- Touching `status` inside `doInBackground` throws `CalledFromWrongThreadException`.
- A non-static inner `LoadTask` holds the Activity; without `cancel` a rotation leaks it.
- `execute()` must be called on the main thread; call it from `onCreate` or a click listener.
- Deprecated means "compiles with a warning", not "removed"; do not mix it with the executor pattern for the same job.

## 10. Coroutines note (Kotlin only)

This project is Java, so there is nothing to paste here. Keep the vocabulary for a theory question, or for the case where the paper lets you choose Kotlin.

| Idea | Meaning |
|---|---|
| `Dispatchers.Main` | UI thread |
| `Dispatchers.IO` | network, file, database |
| `Dispatchers.Default` | CPU-bound work |
| `launch` | starts a coroutine, returns a `Job` |
| `async` | returns a `Deferred`, read with `await()` |
| `runBlocking` | blocks the calling thread; tests and `main()` only |

```kotlin
// Reference only: Kotlin, not part of the Java project.
lifecycleScope.launch {
    val body = withContext(Dispatchers.IO) { fetch(url) }
    status.text = body
}
```

A coroutine suspends rather than blocking: the function gives up its thread at `withContext` and resumes on the dispatcher it asked for, so the `status.text` line is already back on main. `lifecycleScope` cancels the coroutine when the Activity is destroyed, which is the leak protection the Java version implements by hand.

**Traps**

- Coroutines need the Kotlin plugin; a Java-only project cannot compile this file.
- `GlobalScope` is not tied to the Activity and leaks like an un-cancelled thread.
- `runBlocking` on the main thread freezes the UI, exactly like `Thread.sleep`.

## 11. Rotation, leaks and the final check

A background task does not survive rotation with its Activity. The old instance is destroyed, the task finishes, `showResult` sees `isDestroyed()` and drops the result, and the new instance shows "Ready". That is safe, but the user loses the answer.

If the paper rotates or backgrounds the app mid-load, persist the result where the new instance can read it: write it to a file, a preference or SQLite inside the worker **before** posting, and read it in `onCreate`. A `ViewModel` also survives rotation, but not process death, so it does not replace storage.

**Symptom → cause**

| Symptom | Cause |
|---|---|
| `CalledFromWrongThreadException` | a view was touched on a worker |
| UI freezes, then ANR | `Thread.sleep`, network or a big query on main |
| Nothing updates | missing `main.post`, or the wrong view id |
| Result disappears after rotation | destroy guard dropped it; persist and reload |
| Crash after leaving the screen | post to a destroyed Activity, or no `shutdownNow()` |

**Final 60-second check**

- `ExecutorService io` and `Handler main` are fields, created once.
- Every view write is inside `main.post` / `runOnUiThread` / the click listener.
- `showResult` starts with `isFinishing() || isDestroyed()`.
- `onDestroy` calls `io.shutdownNow()`.
- Slow work is never in `onCreate`, a click listener body, or `onPostExecute`.


---

<!-- 07-network-http-json.md -->

# 07 — Network, HTTP, JSON

**Use this page when the paper says:** "download", "fetch from the server", "API", "JSON", "parse the response", "POST", "10.0.2.2", or gives you an `http://` or `https://` URL.

**Package:** every listing uses `com.example.lab`. Replace it with the package Android Studio generated for your project, and keep the folder under `app/src/main/java/` in step with it.

**Project:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById`. The only new dependency on this page is the optional Gson line in section 8; `org.json` is built into Android.

## The 30-second version

| Question | Answer |
|---|---|
| Permission? | `<uses-permission android:name="android.permission.INTERNET" />`, once in the manifest. |
| Which thread? | A worker: `ExecutorService`, then post the result to main. |
| Which client? | `HttpURLConnection` from `java.net`. |
| Timeouts? | `setConnectTimeout(8000)` and `setReadTimeout(8000)`. |
| Charset? | `StandardCharsets.UTF_8` on the `InputStreamReader`. |
| Status check? | `getResponseCode()`; 2xx reads `getInputStream()`, else `getErrorStream()`. |
| Parse? | `new JSONObject(body)` or `new JSONArray(body)`. |
| Emulator host? | `http://10.0.2.2:8080/...` reaches the development machine. |
| Lab network down? | Show the last cached body and label it as cached. |

**Files on this page**

| File | Role |
|---|---|
| `AndroidManifest.xml` | `INTERNET`, cleartext flag, one Activity |
| `res/layout/activity_network.xml` | URL field, GET, POST, status |
| `NetworkActivity.java` | the complete GET + POST + parse + cache screen |
| `GsonRates.java` | optional Gson alternative |

## 1. Manifest

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:allowBackup="true"
        android:label="Network"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.DarkActionBar"
        android:usesCleartextTraffic="true">

        <activity
            android:name=".NetworkActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

<details><summary>Why</summary>

`INTERNET` is a **normal** permission: declaring it is enough, there is no runtime dialog and no `requestPermissions` call. Without it the socket fails with a `SecurityException` or `EPERM`, which is easy to misread as a server problem.

Cleartext (`http://`) is blocked by default when `targetSdkVersion` is 28 or higher. `android:usesCleartextTraffic="true"` re-enables it for the whole app; keep it only while the paper gives you an `http://` URL, and delete it for an `https://` URL. The stricter alternative is a network security config referenced with `android:networkSecurityConfig="@xml/network_security_config"`, which can allow one domain instead of all of them.

</details>

**What to change**

- Delete `android:usesCleartextTraffic="true"` if every URL in the paper is `https://`.
- Keep your generated `android:theme` if it names a theme from `res/values/themes.xml`.
- If you add a second screen, register it here; the launcher filter stays on the first one.

**Check it works**

- The app installs and opens; Logcat shows no `SecurityException` when you tap GET.
- With an `https://` URL and the cleartext flag removed, GET still works.

**Traps**

- `INTERNET` goes under `<manifest>`, not inside `<application>`; a misplaced tag does not grant the permission.
- On API 28+ an `http://` URL fails with `IOException: Cleartext HTTP traffic to ... not permitted`, not with a timeout.
- A missing `android:exported` on the launcher Activity fails the build on `targetSdk` 31+.
- `usesCleartextTraffic` is ignored below API 23; those devices allow cleartext anyway.

## 2. The screen

**`app/src/main/res/layout/activity_network.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <EditText
            android:id="@+id/network_url"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="https://example.com/rates.json"
            android:inputType="textUri"
            android:maxLines="1" />

        <Button
            android:id="@+id/network_get"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="GET and parse" />

        <Button
            android:id="@+id/network_post"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="POST JSON" />

        <ProgressBar
            android:id="@+id/network_progress"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="center_horizontal"
            android:layout_marginTop="12dp"
            android:visibility="gone" />

        <TextView
            android:id="@+id/network_status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="Ready"
            android:textIsSelectable="true"
            android:textSize="14sp"
            android:typeface="monospace" />
    </LinearLayout>
</ScrollView>
```

**What to change**

- Rename ids only if you rename them in the Activity too.
- Add an `EditText` for a search term or an ID when the URL needs one; build the URL string before starting the worker.
- For a list of many records, replace the `TextView` with a `RecyclerView` and update the adapter in the main-thread callback.

**Check it works**

- The field is pre-filled with the default URL after `onCreate`.
- Rotating the screen keeps the typed URL (an `EditText` with an id restores its own text).

**Traps**

- `textUri` gives the URL keyboard but does not validate the URL; `new URL(...)` still throws.
- A `ScrollView` accepts exactly one direct child; the `LinearLayout` is that child.
- `textIsSelectable="true"` on the status view lets you copy the body during the exam.

## 3. The full Activity

**`app/src/main/java/com/example/lab/NetworkActivity.java`**

```java
package com.example.lab;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkActivity extends AppCompatActivity {
    private static final String DEFAULT_URL = "https://www.floatrates.com/daily/hkd.json";
    private static final String POST_URL = "https://httpbin.org/post";
    // Emulator only: 10.0.2.2 is the host machine, not the emulated device.
    // private static final String DEFAULT_URL = "http://10.0.2.2:8080/rates.json";
    private static final int TIMEOUT_MS = 8000;
    private static final String PREFS = "net";
    private static final String KEY_LAST_BODY = "last_body";

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private EditText urlInput;
    private TextView status;
    private ProgressBar progress;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network);

        urlInput = findViewById(R.id.network_url);
        status = findViewById(R.id.network_status);
        progress = findViewById(R.id.network_progress);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        urlInput.setText(DEFAULT_URL);

        findViewById(R.id.network_get).setOnClickListener(v -> loadGet());
        findViewById(R.id.network_post).setOnClickListener(v -> loadPost());
    }

    // ---------------------------------------------------------------- GET

    private void loadGet() {
        String address = urlInput.getText().toString().trim();
        if (TextUtils.isEmpty(address)) {
            urlInput.setError("Enter a URL");
            return;
        }
        setBusy("GET " + address);
        io.execute(() -> {
            String text;
            try {
                String body = httpGet(address);
                prefs.edit().putString(KEY_LAST_BODY, body).apply();
                text = "HTTP 2xx - " + body.length() + " chars\n\n" + format(body);
            } catch (Exception e) {
                text = offlineText(e);
            }
            final String result = text;
            main.post(() -> show(result));
        });
    }

    private String offlineText(Exception error) {
        String cached = prefs.getString(KEY_LAST_BODY, null);
        if (cached == null) {
            return "Network failed: " + describe(error) + "\nNo cached response.";
        }
        return "Offline - showing cached response.\n"
                + describe(error) + "\n\n" + format(cached);
    }

    // --------------------------------------------------------------- POST

    private void loadPost() {
        setBusy("POST " + POST_URL);
        io.execute(() -> {
            String text;
            try {
                JSONObject payload = new JSONObject();
                payload.put("student", "com.example.lab");
                payload.put("answer", 42);
                String body = httpPost(POST_URL, payload.toString());
                text = "POST ok - " + body.length() + " chars\n\n" + trim(body);
            } catch (Exception e) {
                text = "POST failed: " + describe(e);
            }
            final String result = text;
            main.post(() -> show(result));
        });
    }

    // --------------------------------------------------------------- HTTP

    private String httpGet(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            return readResponse(connection);
        } finally {
            connection.disconnect();
        }
    }

    private String httpPost(String address, String jsonBody) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(bytes.length);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            try (OutputStream out = connection.getOutputStream()) {
                out.write(bytes);
            }
            return readResponse(connection);
        } finally {
            connection.disconnect();
        }
    }

    /** Reads 2xx from getInputStream, everything else from getErrorStream. */
    private String readResponse(HttpURLConnection connection) throws IOException {
        int code = connection.getResponseCode();
        boolean ok = code >= 200 && code < 300;
        InputStream stream = ok ? connection.getInputStream() : connection.getErrorStream();
        String body = stream == null ? "" : readAll(stream);
        if (!ok) {
            throw new IOException("HTTP " + code
                    + (body.isEmpty() ? "" : " - " + trim(body)));
        }
        return body;
    }

    private static String readAll(InputStream in) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }

    // --------------------------------------------------------------- JSON

    /** Handles three shapes: object with "rates" array, flat map of objects, or array. */
    private static String format(String body) {
        String text = body.trim();
        try {
            StringBuilder out = new StringBuilder();
            if (text.startsWith("[")) {
                appendArray(new JSONArray(text), out);
            } else {
                JSONObject root = new JSONObject(text);
                JSONArray array = root.optJSONArray("rates");
                if (array != null) {
                    appendArray(array, out);
                } else {
                    appendMap(root, out);
                }
            }
            return out.length() == 0 ? "(no rows)" : out.toString().trim();
        } catch (JSONException e) {
            return "Not JSON: " + trim(body);
        }
    }

    private static void appendArray(JSONArray array, StringBuilder out) throws JSONException {
        int limit = Math.min(array.length(), 10);
        for (int i = 0; i < limit; i++) {
            JSONObject row = array.getJSONObject(i);
            String code = row.optString("code",
                    row.optString("alphaCode", row.optString("name", "?")));
            double rate = row.optDouble("rate", Double.NaN);
            out.append(code).append(" = ").append(fmt(rate)).append('\n');
        }
        if (array.length() > limit) {
            out.append("... ").append(array.length()).append(" rows");
        }
    }

    private static void appendMap(JSONObject root, StringBuilder out) {
        Iterator<String> keys = root.keys();
        int seen = 0;
        int shown = 0;
        while (keys.hasNext() && shown < 10 && seen < 300) {
            String key = keys.next();
            seen++;
            JSONObject value = root.optJSONObject(key);
            if (value == null) {
                continue;
            }
            double rate = value.optDouble("rate", Double.NaN);
            if (Double.isNaN(rate)) {
                rate = value.optDouble("inverseRate", Double.NaN);
            }
            out.append(key).append(" = ").append(fmt(rate)).append('\n');
            shown++;
        }
        if (seen < root.length()) {
            out.append("... ").append(root.length()).append(" keys total");
        }
    }

    private static String fmt(double value) {
        return Double.isNaN(value) ? "n/a" : String.format(Locale.US, "%.4f", value);
    }

    private static String trim(String text) {
        String oneLine = text.replace('\n', ' ').trim();
        return oneLine.length() <= 120 ? oneLine : oneLine.substring(0, 120) + "...";
    }

    private static String describe(Throwable error) {
        String message = error.getMessage();
        return error.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    // ------------------------------------------------------------- UI state

    private void setBusy(String message) {
        progress.setVisibility(View.VISIBLE);
        findViewById(R.id.network_get).setEnabled(false);
        findViewById(R.id.network_post).setEnabled(false);
        status.setText(message);
    }

    private void show(String text) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        progress.setVisibility(View.GONE);
        findViewById(R.id.network_get).setEnabled(true);
        findViewById(R.id.network_post).setEnabled(true);
        status.setText(text);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
        main.removeCallbacksAndMessages(null);
    }
}
```

**Method map**

| Method | Pattern | Section |
|---|---|---|
| `loadGet()` → `httpGet()` | GET with timeouts and code check | 4 |
| `loadPost()` → `httpPost()` | POST with a JSON body and headers | 5 |
| `readResponse()` | 2xx vs error stream | 4 |
| `format()` and helpers | `JSONObject` / `JSONArray` parsing | 6 |
| `offlineText()` | cached fallback | 7 |
| `show()` | executor → main handoff + destroy guard | 4 |

## 4. Pattern: GET

`httpGet` is four steps: open, configure, read the code, read the body.

| Setting | Value used here | Why |
|---|---|---|
| `setRequestMethod("GET")` | GET | default is GET, but explicit reads better |
| `setConnectTimeout` | 8000 ms | bounds a dead host |
| `setReadTimeout` | 8000 ms | bounds a server that accepts but never answers |
| `setRequestProperty("Accept", ...)` | `application/json` | servers may content-negotiate |
| charset | UTF-8 | matches JSON's defined encoding |

<details><summary>Why</summary>

`HttpURLConnection` is a thin wrapper over the platform's HTTP stack; `openConnection()` does not connect yet. The connection is established on `getResponseCode()` (or on the first stream access), which is why the timeouts must be set **before** that call. `disconnect()` in `finally` releases the socket even when parsing or reading throws.

The response code is the only reliable signal of success. `getInputStream()` on a 404 throws `FileNotFoundException` on many stacks, hiding the server's error message; reading `getErrorStream()` instead gives you the body the server sent, which is what you want to show when debugging a wrong URL or a missing API key.

</details>

**What to change**

- Replace `DEFAULT_URL` with the URL from the paper, or keep the field editable and let the user type it.
- If the JSON has a different shape, change `format` (section 6) rather than the HTTP code.
- If the endpoint needs a key, add `connection.setRequestProperty("Authorization", "Bearer " + key);` before `getResponseCode()`.

**Check it works**

- Tap **GET and parse** with the default URL: "HTTP 2xx - N chars", then rows such as `usd = 0.1270`.
- Put the emulator in airplane mode and tap again: "Offline - showing cached response." with the same rows and the exception text.
- On a fresh install with airplane mode on: "Network failed: ... No cached response." and no crash.
- Type `https://example.com` (HTML): "Not JSON: ..." and no crash.

**Traps**

- Network on the main thread throws `NetworkOnMainThreadException`; this Activity never does it because the call is inside `io.execute`.
- `getInputStream()` before checking the code is the classic 404 bug; always branch on the code first.
- `http://` on `targetSdk` 28+ fails as cleartext; use `https://` or the manifest flag.
- `10.0.2.2` only works on the emulator. On a real phone it is an unrelated address; use the machine's LAN IP.

## 5. Pattern: POST with a JSON body

The order matters: method, timeouts, `setDoOutput(true)`, headers, write the bytes, then read the response.

```text
setRequestMethod("POST") -> setDoOutput(true) -> Content-Type header
   -> getOutputStream().write(bytes) -> getResponseCode() -> read body
```

<details><summary>Why</summary>

`setDoOutput(true)` is what turns the request into one that carries a body; without it, `getOutputStream()` throws `ProtocolException`. The body must be written **before** `getResponseCode()`, because asking for the code commits the request headers and starts the exchange.

`setFixedLengthStreamingMode(bytes.length)` sends `Content-Length` up front and avoids buffering the whole body in memory. The length is the **byte** count: a String with non-ASCII characters is longer in UTF-8 than its `length()`, so encode first and measure the array.

</details>

**What to change**

- Build the `JSONObject` from the form fields, read on the main thread before `io.execute`.
- Change `POST_URL` to the paper's endpoint; `https://httpbin.org/post` is a public echo service used only for the check.
- Add or remove headers to match the API (`Authorization`, `X-Api-Key`, `Accept-Language`).
- For form-encoded posts instead of JSON, change `Content-Type` to `application/x-www-form-urlencoded` and write `a=1&b=2`.

**Check it works**

- Tap **POST JSON**: "POST ok - N chars" followed by the echoed JSON containing `"student": "com.example.lab"`.
- If the lab blocks httpbin: "POST failed: ..." and no crash; the GET path is unaffected.
- The GET button is disabled while the POST runs and re-enabled when it finishes.

**Traps**

- Writing the body after `getResponseCode()` sends an empty request; some servers answer 400.
- `setRequestProperty` after `getOutputStream()` is ignored; set headers first.
- A 301/302 on POST can drop the body; use the final URL the server gives you.
- `getOutputStream()` must be closed (the `try`-with-resources does it) or the request may hang.

## 6. Pattern: JSON with `org.json`

`org.json` is part of the Android framework: no Gradle line, no download. It parses an object into `JSONObject` and an array into `JSONArray`.

| The body | The call |
|---|---|
| `{"name":"Ada"}` | `new JSONObject(body).getString("name")` |
| `{"usd":{"rate":0.127}}` | `new JSONObject(body).getJSONObject("usd").getDouble("rate")` |
| `{"rates":[{"code":"USD"}]}` | `new JSONObject(body).getJSONArray("rates").getJSONObject(0).getString("code")` |
| `[{"code":"USD"}]` | `new JSONArray(body).getJSONObject(0).getString("code")` |
| optional key | `optString("x", "")`, `optDouble("x", 0)`, `optJSONArray("x")` |

The `format` method in the Activity accepts all three common roots, so an unknown endpoint still displays something:

- root array → `appendArray`
- root object with a `rates` array → `appendArray`
- root object whose values are objects (floatrates style) → `appendMap`

<details><summary>Why</summary>

`getString` and `getDouble` throw `JSONException` when the key is absent or the type is wrong; `optString` and `optDouble` return a fallback instead. In an exam, a missing key is the most likely server difference, so `opt*` on anything optional keeps the screen alive.

`JSONException` is a **checked** exception. Inside the worker lambda there is no `throws` clause, so it must be caught there — the Activity catches `Exception` around the whole GET, which covers both `IOException` and `JSONException`. If you parse in `onCreate` or a click listener, wrap it in `try`/`catch (JSONException e)` explicitly.

</details>

**What to change**

- Point `format` at the paper's keys: replace `optDouble("rate", 0)` with the key you actually need.
- If a number arrives as a string (`"7.85"`), `getDouble`/`optDouble` still parse it; if it arrives with a currency symbol, strip it first.
- To show a single value instead of a list, return `root.getString("key")` from `format` and skip the helpers.

**Check it works**

- GET on the default URL lists ten currency rows plus "... N keys total".
- GET on an endpoint with a `rates` array lists `code = rate` rows.
- Malformed JSON shows "Not JSON: ..." and the app stays responsive.
- A missing optional key shows the fallback instead of throwing.

**Traps**

- `new JSONObject("[...]")` throws; arrays need `new JSONArray(...)`.
- `getString("rate")` on a numeric value returns its string form, but `getInt` on `0.127` truncates to 0; match the type.
- Iterating `keys()` gives no order; sort the output yourself if the paper wants alphabetical order.
- A UTF-8 BOM or leading whitespace breaks the `startsWith("[")` check; call `trim()` first.

## 7. Pattern: offline and error fallback

The Activity writes every successful body to `SharedPreferences` and reads it back when the request fails.

```text
success -> prefs.edit().putString("last_body", body).apply()
failure -> prefs.getString("last_body", null)
             null      -> "No cached response."
             present   -> parse it and label it "Offline - showing cached response."
```

<details><summary>Why</summary>

Lab networks fail: the proxy blocks the host, the emulator loses DNS, the endpoint is down. An app that shows only "error" loses marks for robustness; an app that shows the last good data with a clear label demonstrates error handling without pretending the data is live.

`apply()` writes to memory immediately and to disk asynchronously, which is enough for a cache. Use `commit()` only when you must know the write succeeded before continuing. One key is enough; do not build a cache eviction scheme under exam time pressure.

</details>

**What to change**

- Cache per URL if the paper fetches more than one endpoint (key = the URL).
- For a hardcoded offline list, return it when `prefs.getString("last_body", null)` is null instead of the "No cached response" message.
- Show the error text in a smaller line under the data so the marker can see both.

**Check it works**

- Load once with the network on.
- Turn on airplane mode, tap GET: cached rows plus the exception text.
- Clear the app's data (or reinstall) with airplane mode still on: "No cached response." — no crash.
- Turn the network back on: the next GET replaces the cache.

**Traps**

- `apply()` is asynchronous; do not read the value back on another thread in the same millisecond and expect it.
- Caching an error body poisons the cache; only store 2xx responses.
- Showing stale data without the "cached" label is misleading; keep the label.
- `SharedPreferences` is fine for one body; a large JSON list belongs in a file.

## 8. Gson alternative

Add this line to the `dependencies { }` block of `app/build.gradle`, then **Sync Now**:

```text
implementation 'com.google.code.gson:gson:2.10.1'
```

**`app/src/main/java/com/example/lab/GsonRates.java`**

```java
package com.example.lab;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class GsonRates {
    public static class Rate {
        public String code;
        public String name;
        public double rate;
    }

    public static class Response {
        public String base;
        public List<Rate> rates;
    }

    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Rate>>() { }.getType();

    private GsonRates() {
    }

    /** Returns an empty list instead of throwing when the shape does not match. */
    public static List<Rate> parse(String json) {
        try {
            Response response = GSON.fromJson(json, Response.class);
            if (response != null && response.rates != null && !response.rates.isEmpty()) {
                return response.rates;
            }
        } catch (JsonSyntaxException ignored) {
            // Not an object with a "rates" array; try the flat map below.
        }
        try {
            Map<String, Rate> map = GSON.fromJson(json, MAP_TYPE);
            if (map == null) {
                return Collections.emptyList();
            }
            List<Rate> out = new ArrayList<>();
            for (Map.Entry<String, Rate> entry : map.entrySet()) {
                Rate rate = entry.getValue();
                if (rate == null) {
                    continue;
                }
                if (rate.code == null) {
                    rate.code = entry.getKey();
                }
                out.add(rate);
            }
            return out;
        } catch (JsonSyntaxException e) {
            return Collections.emptyList();
        }
    }

    public static String format(List<Rate> rates) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < rates.size() && i < 10; i++) {
            Rate rate = rates.get(i);
            out.append(rate.code == null ? "?" : rate.code)
                    .append(" = ")
                    .append(String.format(Locale.US, "%.4f", rate.rate))
                    .append('\n');
        }
        return out.toString().trim();
    }
}
```

<details><summary>Why</summary>

Gson maps JSON keys to Java fields by name, so a response class is just fields — no `getString` calls and no `JSONException` handling at each access. That is faster to write once the shape is known and fixed.

The catch is exactly that: the shape must be known. `fromJson` happily returns an object whose fields are all null when the keys differ, so a silent empty screen is the usual Gson failure. Field names that differ from the JSON need `@SerializedName("alphaCode")`; a field renamed by obfuscation needs a keep rule in a release build (the exam's debug build does not minify).

The `MAP_TYPE` branch is what makes this file work with floatrates, whose root is `{"usd": {...}, "eur": {...}}` rather than an object with a `rates` array. `TypeToken` captures the generic `Map<String, Rate>` type that Java erases at runtime.

</details>

**What to change**

- After adding the dependency, change one line in `loadGet`: replace `format(body)` with `GsonRates.format(GsonRates.parse(body))`, and the same in `offlineText`.
- Add fields to `Rate` to match the JSON keys you need (`date`, `inverseRate`); names must match exactly.
- For a different key name, annotate the field: `@SerializedName("alphaCode") public String code;` and import `com.google.gson.annotations.SerializedName`.
- Delete the class if the sync fails; the `org.json` path still works.

**Check it works**

- Sync completes with no "package com.google.gson does not exist".
- GET shows the same ten rows as the `org.json` path.
- A body with the `rates` array shape also displays rows.
- Removing the Gradle line and rebuilding fails only in `GsonRates.java`, proving nothing else depends on it.

**Traps**

- Gson returns null fields on a shape mismatch; an empty screen with no exception is the symptom.
- `List<Rate>` needs the `TypeToken` form only when it is the root; a field inside `Response` is fine.
- The dependency is not in a fresh project; without the Gradle line the import fails.
- Gson cannot parse a top-level array into `Response`; the second branch then fails too and you get an empty list, not a crash.

## 9. Final checklist

- `<uses-permission android:name="android.permission.INTERNET" />` is in the manifest.
- The URL is `https://`, or the cleartext flag is set and the URL is `http://`.
- `httpGet`/`httpPost` run inside `io.execute`, never in `onCreate`.
- `setConnectTimeout` and `setReadTimeout` are both set, before `getResponseCode()`.
- The code is checked before reading; non-2xx reads `getErrorStream()`.
- The reader uses `StandardCharsets.UTF_8`.
- The result reaches the views only through `main.post`.
- The last good body is cached and labelled when the network fails.
- On the emulator, the host is `10.0.2.2`, not `localhost`.
- `onDestroy` calls `io.shutdownNow()`.


---

<!-- 08-dialogs-menus-notification.md -->

# 08 — Dialogs, Menus, Notification, Toolbar, Drawer

**Use this page when the paper says:** "confirm before deleting", "let the user choose", "pick a date/time", "menu", "overflow", "long-press", "notify the user", "toolbar", "navigation drawer".

**Package:** every listing uses `com.example.lab`. Replace it with the package Android Studio generated for your project, and keep the folder under `app/src/main/java/` in step with it.

**Project:** Java, AndroidX, `compileSdk 32`, `minSdk 21`, `findViewById`. The drawer is the only part that needs two Gradle lines; they are in section 8.

## The 30-second version

| The paper wants | Widget | Section |
|---|---|---|
| "Are you sure?" | `AlertDialog` positive/negative | 2 |
| Pick exactly one | `setSingleChoiceItems` | 2 |
| Pick any number | `setMultiChoiceItems` | 2 |
| A form inside a dialog | `setView(inflated layout)` | 2 |
| Pick a date / a time | `DatePickerDialog` / `TimePickerDialog` | 3 |
| A 3-dot overflow menu | options menu + `Toolbar` | 4 |
| Long-press actions | context menu | 5 |
| A menu under a button | `PopupMenu` | 6 |
| A status-bar message | channel + `NotificationCompat` + `notify` | 7 |
| A side drawer | `DrawerLayout` + `NavigationView` | 8 |

**Files on this page**

| File | Role |
|---|---|
| `AndroidManifest.xml` | theme, permission, four Activities |
| `res/layout/activity_dialogs.xml` | six dialog buttons |
| `res/layout/dialog_input.xml` | the custom dialog's view |
| `DialogsActivity.java` | confirm, single, multi, custom, date, time |
| `res/layout/activity_menus.xml` | Toolbar, popup anchor, long-press target |
| `res/menu/options_menu.xml` | overflow items |
| `MenusActivity.java` | options, context and popup menus |
| `res/menu/context_menu.xml` | long-press items |
| `res/menu/popup_menu.xml` | popup items |
| `res/layout/activity_notify.xml` | two notification buttons |
| `NotifyActivity.java` | channel, permission, post, cancel |
| `res/layout/activity_drawer.xml` | drawer + navigation view |
| `res/menu/drawer_menu.xml` | drawer items |
| `DrawerActivity.java` | open/close, item clicks, back |

## 1. Manifest and theme

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:label="Dialogs and menus"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.NoActionBar">

        <activity
            android:name=".DialogsActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".MenusActivity"
            android:exported="false" />
        <activity
            android:name=".NotifyActivity"
            android:exported="false" />
        <activity
            android:name=".DrawerActivity"
            android:exported="false" />
    </application>
</manifest>
```

<details><summary>Why</summary>

The theme is `NoActionBar` because two screens on this page install their own `Toolbar` with `setSupportActionBar`. If the theme also draws an action bar you get two bars, one above the other, and the menu appears in the wrong one. Keeping one theme for all four screens is simpler than per-Activity themes.

`POST_NOTIFICATIONS` is declared here even though it is only needed on API 33+; an unused permission on an older device is harmless, and the runtime request is guarded by `Build.VERSION.SDK_INT >= 33` in the Activity.

</details>

**What to change**

- If the paper's first screen is not `DialogsActivity`, move the `<intent-filter>` there.
- To preview another screen, change the launcher filter, or start it with `startActivity(new Intent(this, MenusActivity.class));` from an existing button.
- If your generated project already uses a `NoActionBar` theme from `themes.xml`, keep that name instead.

**Check it works**

- The app opens on the dialog screen with no title bar (the screen draws its own heading).
- Every Activity in the manifest resolves; no `ActivityNotFoundException` when you start one.

**Traps**

- With a `DarkActionBar` theme, the `Toolbar` example shows two bars and the menu looks broken.
- `POST_NOTIFICATIONS` must be outside `<application>`.
- A missing Activity entry only fails when you navigate to it.
- A `NoActionBar` theme means no automatic title; add a `TextView` heading or a Toolbar.

## 2. Pattern: AlertDialog

Four variants share one screen. Confirm is a question with two or three buttons; single-choice and multi-choice add a list; the custom variant puts a layout inside the dialog.

**`app/src/main/res/layout/activity_dialogs.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Dialogs and pickers"
            android:textSize="20sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/dialogs_status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="No choice yet"
            android:textSize="18sp" />

        <Button
            android:id="@+id/btn_confirm"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Confirm" />

        <Button
            android:id="@+id/btn_single"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Single choice" />

        <Button
            android:id="@+id/btn_multi"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Multi choice" />

        <Button
            android:id="@+id/btn_custom"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Custom view" />

        <Button
            android:id="@+id/btn_date"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Pick a date" />

        <Button
            android:id="@+id/btn_time"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Pick a time" />
    </LinearLayout>
</ScrollView>
```

**`app/src/main/res/layout/dialog_input.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp">

    <EditText
        android:id="@+id/dialog_name"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Name"
        android:inputType="textPersonName"
        android:maxLines="1" />
</LinearLayout>
```

**`app/src/main/java/com/example/lab/DialogsActivity.java`**

```java
package com.example.lab;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class DialogsActivity extends AppCompatActivity {
    private static final String[] LEVELS = {"Low", "Normal", "High"};
    private static final String[] TOPICS = {"Threads", "Network", "Storage"};

    private final boolean[] pickedTopics = {true, false, false};
    private TextView status;
    private int level = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dialogs);

        status = findViewById(R.id.dialogs_status);

        findViewById(R.id.btn_confirm).setOnClickListener(v -> showConfirm());
        findViewById(R.id.btn_single).setOnClickListener(v -> showSingleChoice());
        findViewById(R.id.btn_multi).setOnClickListener(v -> showMultiChoice());
        findViewById(R.id.btn_custom).setOnClickListener(v -> showCustom());
        findViewById(R.id.btn_date).setOnClickListener(v -> showDate());
        findViewById(R.id.btn_time).setOnClickListener(v -> showTime());
    }

    private void showConfirm() {
        new AlertDialog.Builder(this)
                .setTitle("Delete item")
                .setMessage("This cannot be undone. Continue?")
                .setPositiveButton("Delete", (dialog, which) -> status.setText("Deleted"))
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Later", (dialog, which) -> status.setText("Kept"))
                .show();
    }

    private void showSingleChoice() {
        new AlertDialog.Builder(this)
                .setTitle("Priority")
                .setSingleChoiceItems(LEVELS, level, (dialog, which) -> {
                    level = which;
                    status.setText("Priority: " + LEVELS[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showMultiChoice() {
        // Work on a copy so Cancel leaves the saved selection untouched.
        final boolean[] working = pickedTopics.clone();
        new AlertDialog.Builder(this)
                .setTitle("Topics")
                .setMultiChoiceItems(TOPICS, working,
                        (dialog, which, isChecked) -> working[which] = isChecked)
                .setPositiveButton("OK", (dialog, which) -> {
                    System.arraycopy(working, 0, pickedTopics, 0, working.length);
                    status.setText("Picked: " + joinPicked());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String joinPicked() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < TOPICS.length; i++) {
            if (!pickedTopics[i]) {
                continue;
            }
            if (out.length() > 0) {
                out.append(", ");
            }
            out.append(TOPICS[i]);
        }
        return out.length() == 0 ? "none" : out.toString();
    }

    private void showCustom() {
        View content = getLayoutInflater().inflate(R.layout.dialog_input, null, false);
        EditText name = content.findViewById(R.id.dialog_name);
        new AlertDialog.Builder(this)
                .setTitle("Your name")
                .setView(content)
                .setPositiveButton("Save", (dialog, which) -> {
                    String text = name.getText().toString().trim();
                    if (text.isEmpty()) {
                        Toast.makeText(this, "Empty name", Toast.LENGTH_SHORT).show();
                    } else {
                        status.setText("Hello " + text);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDate() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> status.setText(
                        String.format(Locale.US, "Date: %04d-%02d-%02d",
                                year, month + 1, dayOfMonth)),
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTime() {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this,
                (view, hourOfDay, minute) -> status.setText(
                        String.format(Locale.US, "Time: %02d:%02d", hourOfDay, minute)),
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true).show();
    }
}
```

<details><summary>Why</summary>

`AlertDialog.Builder` collects settings; nothing is shown until `show()`. The dialog is a separate window, so the Activity stays resumed underneath and does not get `onPause` — a dialog is not a screen change.

`setSingleChoiceItems` does **not** dismiss on tap: it only reports the index, so the listener calls `dialog.dismiss()` to close it. `setMultiChoiceItems` writes into the `boolean[]` you pass; that is why the code edits a clone and copies it back only on OK. Pressing Cancel otherwise leaves the array changed even though the user cancelled.

`setView` measures the layout with the dialog's width, so `match_parent` inside `dialog_input.xml` means "the dialog's content width", not the screen's.

</details>

**What to change**

- Replace `LEVELS`, `TOPICS` and the button texts with the paper's options.
- For a two-button yes/no, drop the neutral button and use `setPositiveButton` / `setNegativeButton`.
- To keep the dialog open after an invalid custom input, call `dialog.getButton(DialogInterface.BUTTON_POSITIVE)` after `show()` and override its click listener; for exam speed, dismiss and show a Toast instead.
- Persist the chosen value (`SharedPreferences` or the DB) inside the positive listener.

**Check it works**

- **Confirm** shows three buttons; Delete sets "Deleted", Cancel does nothing, Later sets "Kept".
- **Single choice** opens with Normal preselected; tapping High sets "Priority: High" and closes the dialog.
- **Multi choice** opens with Threads checked; tick Storage, press OK → "Picked: Threads, Storage". Reopen, tick Network, press Cancel, reopen: the old selection is unchanged.
- **Custom view** opens with a Name field; Save with text sets "Hello Ada"; Save empty shows the Toast.
- Every dialog closes without leaving the Activity.

**Traps**

- Import `androidx.appcompat.app.AlertDialog`, not `android.app.AlertDialog`; the framework one ignores the AppCompat theme.
- `setSingleChoiceItems` needs an explicit `dialog.dismiss()`; without it the list stays open.
- The multi-choice `boolean[]` is mutated immediately; clone it if Cancel must discard changes.
- Inside an anonymous listener `this` is the listener, not the Activity; with a lambda it is still the Activity. When in doubt, use `DialogsActivity.this`.

## 3. Pattern: DatePickerDialog and TimePickerDialog

`showDate()` and `showTime()` in the complete file are the whole pattern: read the current fields from a `Calendar`, pass them to the dialog constructor, and call `show()`.

| Dialog | Constructor arguments |
|---|---|
| `DatePickerDialog` | `this, listener, year, month, dayOfMonth` — month is 0-based |
| `TimePickerDialog` | `this, listener, hourOfDay, minute, is24HourView` |

The listener receives the same fields back: `(view, year, month, dayOfMonth)` and `(view, hourOfDay, minute)`.

<details><summary>Why</summary>

`Calendar.MONTH` is **0-based**: January is 0 and December is 11. The picker takes and returns the same 0-based month, so the only bug is when you print or store it — add 1 there, as `showDate` does with `month + 1`.

The last `TimePickerDialog` argument is `is24HourView`, not "is AM". Passing `true` shows 00:00–23:59; `false` shows a 12-hour clock with an AM/PM toggle. `Calendar.HOUR_OF_DAY` is always 0–23 regardless of the display mode.

Both dialogs are framework classes (`android.app`), not AndroidX; they still pick up the AppCompat theme on API 21+.

</details>

**What to change**

- Format the result the way the paper wants: `%04d-%02d-%02d` for SQLite-style dates, `%02d:%02d` for times.
- To pre-select a stored date, parse it into a `Calendar` and pass its fields instead of `now`.
- For a date range, call `dialog.getDatePicker().setMaxDate(System.currentTimeMillis())` on the shown `DatePickerDialog`.

**Check it works**

- **Pick a date** opens on today; choosing 5 Dec 2026 sets "Date: 2026-12-05".
- **Pick a time** opens in 24-hour mode on the current time; choosing 14:05 sets "Time: 14:05".
- Rotating with a picker open dismisses the dialog when the Activity is recreated; no crash.

**Traps**

- Printing `month` without `+ 1` prints one month too low: January prints as 0, December as 11.
- `Calendar.HOUR` is 12-hour and returns 0–11; use `HOUR_OF_DAY` for storage.
- Storing the display string instead of the fields breaks sorting; store `year * 10000 + (month + 1) * 100 + day` or an ISO string.
- The listener runs after the dialog closes; do not call `dismiss()` on it again.

## 4. Pattern: Toolbar + options menu

The options menu lives in the action bar. With a `NoActionBar` theme there is no action bar until you install a `Toolbar`.

**`app/src/main/res/layout/activity_menus.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/menus_toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar"
        app:popupTheme="@style/ThemeOverlay.AppCompat.Light" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/menus_status"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="No menu action yet"
            android:textSize="18sp" />

        <Button
            android:id="@+id/btn_popup"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Show popup menu" />

        <TextView
            android:id="@+id/context_target"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:background="?android:attr/selectableItemBackground"
            android:padding="16dp"
            android:text="Long-press this row for the context menu"
            android:textSize="18sp" />
    </LinearLayout>
</LinearLayout>
```

**`app/src/main/res/menu/options_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <item
        android:id="@+id/action_refresh"
        android:title="Refresh"
        app:showAsAction="ifRoom" />

    <item
        android:id="@+id/action_about"
        android:title="About"
        app:showAsAction="never" />
</menu>
```

**`app/src/main/java/com/example/lab/MenusActivity.java`**

```java
package com.example.lab;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MenusActivity extends AppCompatActivity {
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Menus");
        setContentView(R.layout.activity_menus);

        Toolbar toolbar = findViewById(R.id.menus_toolbar);
        setSupportActionBar(toolbar);

        status = findViewById(R.id.menus_status);

        registerForContextMenu(findViewById(R.id.context_target));

        findViewById(R.id.btn_popup).setOnClickListener(this::showPopup);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            status.setText("Options: refresh");
            return true;
        }
        if (id == R.id.action_about) {
            status.setText("Options: about");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.context_target) {
            menu.setHeaderTitle("Row actions");
            getMenuInflater().inflate(R.menu.context_menu, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            status.setText("Context: edit");
            return true;
        }
        if (id == R.id.action_delete) {
            status.setText("Context: delete");
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showPopup(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            status.setText("Popup: " + item.getTitle());
            return true;
        });
        popup.show();
    }
}
```

<details><summary>Why</summary>

`setSupportActionBar(toolbar)` tells the Activity to use that `Toolbar` as its action bar; from then on `onCreateOptionsMenu` and `onOptionsItemSelected` are delivered as usual, and the overflow button is drawn by the toolbar. Without the call the menu is inflated but has nowhere to render, so the app looks like it ignored the code.

`onCreateOptionsMenu` must return `true`; returning `false` means "no menu". `onOptionsItemSelected` must return `true` for an item you handled, otherwise the event falls through to the Activity's default handling.

`app:showAsAction` comes from the app namespace because it is an AppCompat attribute. `ifRoom` puts the item on the bar when it fits; `never` always puts it in the overflow.

</details>

**What to change**

- Replace the two items with the paper's actions, keeping `android:id` unique.
- Add icons with `android:icon="@android:drawable/ic_menu_refresh"` if the paper wants an action icon instead of text.
- If there is no `Toolbar` in your layout, add one at the top of the root and keep the root id `@+id/main`.

**Check it works**

- The toolbar shows "Menus" and a 3-dot overflow containing **About**; **Refresh** may appear as text on the bar.
- Tapping Refresh sets "Options: refresh"; tapping About sets "Options: about".
- The menu does not appear twice and there is no second action bar.

**Traps**

- `setSupportActionBar` after `setContentView`; the `findViewById` returns null before it.
- A `DarkActionBar` theme plus a `Toolbar` gives two bars; use `NoActionBar`.
- Using `switch` on `R.id` values fails with AGP 8 because they are no longer compile-time constants; use `if`.
- Returning `super.onOptionsItemSelected(item)` for an item you already handled makes the click appear to do nothing.

## 5. Pattern: context menu

Register the view, inflate on long-press, handle the item.

**`app/src/main/res/menu/context_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">

    <item
        android:id="@+id/action_edit"
        android:title="Edit" />

    <item
        android:id="@+id/action_delete"
        android:title="Delete" />
</menu>
```

The registration and both overrides are already in `MenusActivity`:

```text
onCreate:                 registerForContextMenu(findViewById(R.id.context_target));
long-press:               onCreateContextMenu(...) -> inflate(R.menu.context_menu, menu)
item tap:                 onContextItemSelected(item) -> compare item.getItemId()
```

<details><summary>Why</summary>

`registerForContextMenu(view)` installs a long-click listener on that view. On long-press the framework calls `onCreateContextMenu`; inflating there (rather than in `onCreate`) keeps the menu scoped to the view that was pressed. The same Activity can register several views and branch on `v.getId()` to inflate different menus.

`onContextItemSelected` receives items from **any** registered view. In a `ListView` the position comes from `menuInfo`, not from the item id, so read `AdapterView.AdapterContextMenuInfo.position` when the action is per-row.

</details>

**What to change**

- Register every row or the whole list you want long-pressable.
- For a `ListView`, cast `menuInfo` to `AdapterView.AdapterContextMenuInfo` to get the row position.
- Replace the two actions with the paper's (copy, delete, rename); confirm destructive ones with the AlertDialog from section 2.

**Check it works**

- Long-press the text row: a menu titled **Row actions** appears with Edit and Delete.
- Tapping Edit sets "Context: edit"; Delete sets "Context: delete".
- Long-press the button: no context menu (it was never registered).

**Traps**

- Forgetting `registerForContextMenu` means no long-press menu at all.
- `registerForContextMenu` sets the long-click listener for you; a `TextView` does not need `longClickable` in XML.
- `onContextItemSelected` fires for items from other menus too; check the id before acting.
- Returning `false` lets the event fall through to the superclass, which usually means nothing happens.

## 6. Pattern: popup menu

A `PopupMenu` is anchored to a view and is not part of the action bar.

**`app/src/main/res/menu/popup_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">

    <item
        android:id="@+id/action_copy"
        android:title="Copy" />

    <item
        android:id="@+id/action_share"
        android:title="Share" />
</menu>
```

The handler is `showPopup(View anchor)` in `MenusActivity`:

```text
PopupMenu popup = new PopupMenu(this, anchor);
popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());
popup.setOnMenuItemClickListener(item -> { handle; return true; });
popup.show();
```

<details><summary>Why</summary>

`PopupMenu` shows a `Menu` in a floating window next to the anchor view. The anchor must be attached to the window, which is why it is the clicked button: it exists and has coordinates by the time the listener runs.

The menu is inflated into `popup.getMenu()`, not into the Activity's options menu. The item-click listener returns a boolean like `onOptionsItemSelected`; returning `true` marks the event consumed.

</details>

**What to change**

- Pass whichever view the paper wants the menu attached to (a row's overflow button, an image).
- Read the item's id inside the listener to branch between actions.
- To show icons in the popup, use `popup.getMenuInflater()` plus `MenuItem.setIcon`; the default popup may hide icons.

**Check it works**

- Tapping **Show popup menu** opens a small menu under the button with Copy and Share.
- Choosing Copy sets "Popup: Copy"; the menu closes.
- Tapping outside closes it without changing the status.

**Traps**

- Passing a view that is not attached (or is null) throws or shows nothing.
- Inflating with `getMenuInflater().inflate(id, null)` loses the menu; pass `popup.getMenu()`.
- Forgetting `popup.show()` builds the menu and displays nothing.
- The listener must return `true`, otherwise the click is treated as unhandled.

## 7. Pattern: notification

**`app/src/main/res/layout/activity_notify.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Notification"
        android:textSize="20sp"
        android:textStyle="bold" />

    <TextView
        android:id="@+id/notify_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:text="Ready"
        android:textSize="18sp" />

    <Button
        android:id="@+id/btn_notify"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Post notification" />

    <Button
        android:id="@+id/btn_cancel"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Cancel notification" />
</LinearLayout>
```

**`app/src/main/java/com/example/lab/NotifyActivity.java`**

```java
package com.example.lab;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

public class NotifyActivity extends AppCompatActivity {
    private static final String CHANNEL_ID = "lab";
    private static final int NOTIFICATION_ID = 1;
    private static final int REQUEST_POST_NOTIFICATIONS = 100;
    private static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";

    private TextView status;
    private NotificationManager manager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notify);

        status = findViewById(R.id.notify_status);
        manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        createChannel();

        findViewById(R.id.btn_notify).setOnClickListener(v -> postOrRequest());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> {
            manager.cancel(NOTIFICATION_ID);
            status.setText("Notification cancelled");
        });
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Lab alerts", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Messages from the lab app");
            manager.createNotificationChannel(channel);
        }
    }

    private void postOrRequest() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{POST_NOTIFICATIONS}, REQUEST_POST_NOTIFICATIONS);
            return;
        }
        post();
    }

    private void post() {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("EE5415")
                .setContentText("The background task finished")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build();
        manager.notify(NOTIFICATION_ID, notification);
        status.setText("Notification posted");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_POST_NOTIFICATIONS) {
            return;
        }
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            post();
        } else {
            status.setText("Notifications denied - enable them in Settings");
        }
    }
}
```

<details><summary>Why</summary>

A notification belongs to a **channel** on API 26+. The channel carries the importance, sound and vibration settings; the builder only fills one message. Creating the channel is idempotent, so calling it in `onCreate` on every launch is fine — and changing the importance later has no effect until the user changes it in Settings, or the app is reinstalled.

On API 33+ posting also needs the runtime `POST_NOTIFICATIONS` permission. The code does not use `Manifest.permission.POST_NOTIFICATIONS` because that constant is compiled from SDK 33, and this project compiles against 32; the string literal has the same value and resolves on every SDK. `requestPermissions` is asynchronous: `post()` runs from `onRequestPermissionsResult`, not immediately after the request.

Below API 26 no channel is created, and the builder's channel id is ignored, which is why the same code works on API 21.

</details>

**What to change**

- Change the title, text, channel name and icon.
- Use a different `NOTIFICATION_ID` per notification if they should stack; the same id replaces the previous one.
- If the paper wants a tap action, add a `PendingIntent` with `setContentIntent(...)`; without one, tapping the notification does nothing.
- To cancel all, `manager.cancelAll()`.

**Check it works**

- On API 33+: first tap shows the permission dialog; granting it posts immediately; the shade shows "EE5415 / The background task finished".
- Denying it sets "Notifications denied" and the app does not crash.
- **Cancel** removes the notification from the shade.
- On API 21–25: the notification posts on the first tap with no permission dialog and no channel.

**Traps**

- Without `setSmallIcon` the notification is rejected or shown blank.
- A missing channel on API 26+ means `notify` silently does nothing.
- Posting right after `requestPermissions` does nothing, because the grant has not arrived yet.
- Using `Manifest.permission.POST_NOTIFICATIONS` on `compileSdk 32` does not compile; use the string.

## 8. Pattern: DrawerLayout + NavigationView

Add these two lines to `dependencies { }` in `app/build.gradle`, then Sync:

```text
implementation 'androidx.drawerlayout:drawerlayout:1.1.1'
implementation 'com.google.android.material:material:1.6.1'
```

`material:1.6.1` is the last line that works with `compileSdk 32`; 1.7+ requires 33.

**`app/src/main/res/layout/activity_drawer.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.drawerlayout.widget.DrawerLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/drawer_layout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fitsSystemWindows="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/drawer_toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="?attr/colorPrimary"
            android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar"
            app:popupTheme="@style/ThemeOverlay.AppCompat.Light" />

        <TextView
            android:id="@+id/drawer_content"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:padding="16dp"
            android:text="Open the drawer and pick a screen."
            android:textSize="18sp" />
    </LinearLayout>

    <com.google.android.material.navigation.NavigationView
        android:id="@+id/nav_view"
        android:layout_width="wrap_content"
        android:layout_height="match_parent"
        android:layout_gravity="start"
        android:fitsSystemWindows="true"
        app:menu="@menu/drawer_menu" />
</androidx.drawerlayout.widget.DrawerLayout>
```

**`app/src/main/res/menu/drawer_menu.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">

    <group android:checkableBehavior="single">
        <item
            android:id="@+id/nav_dialogs"
            android:title="Dialogs" />
        <item
            android:id="@+id/nav_menus"
            android:title="Menus" />
        <item
            android:id="@+id/nav_notify"
            android:title="Notifications" />
    </group>
</menu>
```

**`app/src/main/java/com/example/lab/DrawerActivity.java`**

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class DrawerActivity extends AppCompatActivity {
    private DrawerLayout drawer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Drawer");
        setContentView(R.layout.activity_drawer);

        Toolbar toolbar = findViewById(R.id.drawer_toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
        }

        drawer = findViewById(R.id.drawer_layout);
        NavigationView navigation = findViewById(R.id.nav_view);
        navigation.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dialogs) {
                startActivity(new Intent(this, DialogsActivity.class));
            } else if (id == R.id.nav_menus) {
                startActivity(new Intent(this, MenusActivity.class));
            } else if (id == R.id.nav_notify) {
                startActivity(new Intent(this, NotifyActivity.class));
            }
            drawer.closeDrawers();
            return true;
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            drawer.openDrawer(GravityCompat.START);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawers();
        } else {
            super.onBackPressed();
        }
    }
}
```

<details><summary>Why</summary>

`DrawerLayout` is a two-child container: the first child is the content, the second is the drawer. `android:layout_gravity="start"` is what makes the second child a drawer and what edge it slides from; without it the `NavigationView` is laid out as normal content and the drawer never opens.

`setDisplayHomeAsUpEnabled(true)` turns the toolbar's title into an up arrow. That arrow sends `android.R.id.home` to `onOptionsItemSelected`, which is where the drawer is opened — this is the standard hamburger wiring and needs no custom drawable.

`onBackPressed` checks the drawer first: Back should close an open drawer rather than leave the screen. `GravityCompat.START` resolves to the left edge in LTR and the right edge in RTL, so the drawer follows the locale.

`NavigationView` comes from the Material library even though the theme stays AppCompat; the dependency is what matters, not the theme family.

</details>

**What to change**

- To make this the app shell, move the launcher `<intent-filter>` to `DrawerActivity`.
- Replace the three items with the paper's screens; keep one `startActivity` per item.
- Add an `app:headerLayout="@layout/nav_header"` to the `NavigationView` if the paper wants a profile header.
- For a permanent drawer on tablets, call `drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_OPEN)`; skip it for the exam.

**Check it works**

- Start `DrawerActivity` (change the launcher, or launch it with an Intent): the toolbar shows "Drawer" with an up arrow.
- Tapping the arrow slides the drawer in from the left with Dialogs, Menus, Notifications.
- Tapping a row opens that Activity and closes the drawer.
- Pressing Back with the drawer open closes it; Back again leaves the screen.
- Rotating with the drawer open resets it closed; no crash.

**Traps**

- Without `layout_gravity="start"` the `NavigationView` is not a drawer.
- `NavigationView` needs the Material dependency; without it the Java import and the XML tag do not resolve.
- A theme with an action bar plus a `Toolbar` gives two bars; keep `NoActionBar`.
- Calling `openDrawer` before `setContentView` (or before the layout is attached) does nothing.

## 9. Final checklist

- `POST_NOTIFICATIONS` is declared in the manifest.
- The theme is `NoActionBar` wherever a `Toolbar` is used.
- `setSupportActionBar(toolbar)` runs after `setContentView`.
- `onCreateOptionsMenu` returns `true`; handled items return `true` from `onOptionsItemSelected`.
- Context menus are registered with `registerForContextMenu`.
- The notification channel is created before `notify`, guarded by `Build.VERSION.SDK_INT >= 26`.
- The runtime permission is requested with the string `"android.permission.POST_NOTIFICATIONS"`, and posting happens in `onRequestPermissionsResult`.
- The drawer has exactly two children, and the second has `android:layout_gravity="start"`.
- Back closes the drawer before it leaves the Activity.


---

<!-- 09-fragments.md -->

# 09 — Fragments

**Use this page when** the paper says *fragment*, *two panes*, *tabs*, or *reusable screen section*. **Skip it** when two Activities will do — a second Activity is less code and fewer crashes in a timed build.

Every listing uses the package `com.example.lab`. Replace it with the package Android Studio generated, **including the `android:name="com.example.lab.HelloFragment"` strings in XML**. A stale package in `android:name` is the classic `InflateException` (class not found) at launch.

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


---

<!-- 10-services-broadcast.md -->

# 10 — Services and broadcast receivers

**Use this page when** the paper says *background*, *keep running*, *service*, *broadcast*, *battery*, or *system event*. These are **low-probability** exam features — the course tutorials barely use them. Build the core screen first, then add a service or a receiver if the paper names one.

Every listing uses `com.example.lab`; replace it with your project package.

## 1. Three service shapes

| Shape | Started with | Stops when | Use |
|---|---|---|---|
| Started | `startService(intent)` | `stopSelf()` / `stopService()` | fire-and-forget work, no result back to the UI |
| Bound | `bindService(...)` | all clients unbind | the Activity calls methods on the service |
| Foreground | `startForegroundService(...)` + `startForeground(...)` | stopped, or the user stops it | must keep running while the app is not visible |

The exam almost certainly wants the **started** form. A Service is a component, **not a thread**: `onCreate`, `onStartCommand`, and `onDestroy` run on the main thread, so long work needs an executor.

## 2. Pattern — a started service, complete

**Files:** `DemoService.java`, one `<service>` entry, one `<activity>` entry, `res/layout/activity_service.xml`, `ServiceActivity.java`.

### `DemoService.java`

```java
package com.example.lab;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DemoService extends Service {

    public static final String EXTRA_MESSAGE = "message";
    private static final String TAG = "DemoService";

    private ExecutorService worker;

    @Override
    public void onCreate() {
        super.onCreate();
        worker = Executors.newSingleThreadExecutor();
        Log.d(TAG, "onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String message = intent == null
                ? "(null intent)"
                : intent.getStringExtra(EXTRA_MESSAGE);
        Log.d(TAG, "onStartCommand startId=" + startId + " message=" + message);

        final int id = startId;
        worker.execute(() -> {
            // Stand-in for real work. Never sleep on the main thread of a Service.
            SystemClock.sleep(2000);
            Log.d(TAG, "work finished for startId=" + id);
            stopSelf(id);
        });

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        worker.shutdownNow();
        Log.d(TAG, "onDestroy");
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
```

### `AndroidManifest.xml` — inside `<application>`

```xml
<service
    android:name=".DemoService"
    android:exported="false" />
```

### `res/layout/activity_service.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <Button
        android:id="@+id/start_service"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Start service" />

    <Button
        android:id="@+id/stop_service"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Stop service" />

    <TextView
        android:id="@+id/service_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="16dp"
        android:text="Idle"
        android:textSize="18sp" />

</LinearLayout>
```

### `ServiceActivity.java`

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ServiceActivity extends AppCompatActivity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);

        status = findViewById(R.id.service_status);

        findViewById(R.id.start_service).setOnClickListener(v -> {
            Intent intent = new Intent(this, DemoService.class);
            intent.putExtra(DemoService.EXTRA_MESSAGE, "hello from the activity");
            startService(intent);
            status.setText("Service started");
        });

        findViewById(R.id.stop_service).setOnClickListener(v -> {
            stopService(new Intent(this, DemoService.class));
            status.setText("Service stopped");
        });
    }
}
```

### `AndroidManifest.xml` — the Activity entry

```xml
<activity
    android:name=".ServiceActivity"
    android:exported="false" />
```

Make it the launcher (move the `MAIN`/`LAUNCHER` filter from `MainActivity`) or open it from `MainActivity` with `startActivity(new Intent(this, ServiceActivity.class));`.

<details><summary>Why</summary>

`startService` creates the service if it does not exist, calls `onCreate`, then `onStartCommand` for every start request. `stopService` stops it from outside; `stopSelf(startId)` stops it from inside, but only if `startId` is the most recent start request. That guard matters when the user taps Start twice: the first task finishing must not kill the second start. The no-arg `stopSelf()` ignores that check and stops everything.

`START_NOT_STICKY` tells the system: do not recreate this service after a kill; there is no unfinished work worth resuming. It is the safe choice for finite work. `START_STICKY` recreates the service with a **null** intent, which is why `onStartCommand` checks `intent == null`. `START_REDELIVER_INTENT` replays the last intent.

The executor is created in `onCreate` and shut down in `onDestroy`; a `Service` object can receive several `onStartCommand` calls, so create the thread pool once, not per start.

</details>

**What to change**

- `DemoService` class name and `android:name=".DemoService"`; both must match.
- `EXTRA_MESSAGE` and the value; a null extra is fine.
- The 2000 ms sleep; replace it with the real work or delete it and call `stopSelf(id)` at the end.
- The status text; it is not wired to the service, it only reports the button tap.

**Check it works**

1. Run `adb logcat -s DemoService` in a terminal.
2. Tap **Start service**: logcat shows `onCreate`, then `onStartCommand startId=1`.
3. About two seconds later: `work finished for startId=1`, then `onDestroy`.
4. Tap **Start**, then immediately **Stop service**: `onDestroy` appears; no crash.
5. Tap **Start** twice quickly: two `startId` values; the first finish does not stop the second.

**Traps**

- Missing `<service>` gives `Unable to start service Intent ... not found` and usually a crash.
- Long work in `onStartCommand` blocks the UI and can ANR. Use the executor.
- `onBind` is abstract; a started-only service returns `null`.
- `startService` from the background throws `IllegalStateException: Not allowed to start service Intent` on Android 8+. Start it from a visible Activity.
- Do not call `stopSelf()` before the work finishes, or the process may be killed mid-task.
- `stopService` returns `false` if the service was not running; that is not an error.

## 3. Pattern — a runtime receiver in `onStart` / `onStop`

**Files:** `BatteryReceiver.java`, `res/layout/activity_receiver.xml`, `ReceiverActivity.java`, one `<activity>` entry.

### `BatteryReceiver.java`

```java
package com.example.lab;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;

public class BatteryReceiver extends BroadcastReceiver {

    public interface Listener {
        void onBattery(boolean charging, int percent);
    }

    private final Listener listener;

    public BatteryReceiver(Listener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;

        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int percent = (level < 0 || scale <= 0) ? -1 : level * 100 / scale;

        listener.onBattery(charging, percent);
    }
}
```

### `res/layout/activity_receiver.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/battery_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Battery: unknown"
        android:textSize="20sp" />

</LinearLayout>
```

### `ReceiverActivity.java`

```java
package com.example.lab;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ReceiverActivity extends AppCompatActivity
        implements BatteryReceiver.Listener {

    private BatteryReceiver batteryReceiver;
    private TextView batteryStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver);

        batteryStatus = findViewById(R.id.battery_status);
        batteryReceiver = new BatteryReceiver(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerReceiver(batteryReceiver,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    @Override
    protected void onStop() {
        unregisterReceiver(batteryReceiver);
        super.onStop();
    }

    @Override
    public void onBattery(boolean charging, int percent) {
        String state = charging ? "Charging" : "Not charging";
        batteryStatus.setText(percent >= 0 ? state + ", " + percent + "%" : state);
    }
}
```

<details><summary>Why</summary>

`onStart`/`onStop` is the visibility pair: register when the screen becomes visible, unregister when it is no longer visible. A receiver registered in `onCreate` and never unregistered keeps the Activity alive and logs `IntentReceiverLeaked`; registered in `onStart` but unregistered in `onDestroy` is the same leak with a longer life.

`ACTION_BATTERY_CHANGED` is a **sticky** broadcast: the system remembers the last one, so `registerReceiver` delivers it immediately and the TextView updates without waiting for a battery change.

The receiver is a thin adapter: it decodes the intent and calls the Activity through an interface. `onReceive` runs on the main thread and must return quickly (about 10 seconds before an ANR). Anything slow goes to an executor, and the receiver must not hold a `View`.

</details>

Declare the Activity in the manifest:

```xml
<activity
    android:name=".ReceiverActivity"
    android:exported="false" />
```

**What to change**

- The broadcast action. Battery is the easiest demo; a custom action needs the flags note in Section 5.
- The extras; `EXTRA_LEVEL`/`EXTRA_SCALE` are not present on every broadcast.
- The status text; localize it if the paper asks.

**Check it works**

1. Launch the screen: the TextView immediately shows “Not charging” or “Charging”, plus a percentage.
2. `adb shell dumpsys battery set status 2` (charging), then `adb shell dumpsys battery set status 3` (discharging); the text changes. Reset with `adb shell dumpsys battery reset`.
3. Rotate or press Home and return: no `IntentReceiverLeaked` in logcat.
4. Close the Activity: no crash.

**Traps**

- Registering twice without unregistering throws `IllegalArgumentException: Receiver not registered` on the second unregister, or delivers twice.
- Unregistering in `onStop` a receiver that was never registered (e.g. an early crash) throws; register and unregister in the same lifecycle pair.
- `onReceive` is main-thread; a database write or network call there can ANR.
- The broadcast's extras are not guaranteed; always use a default.
- The receiver instance must be a field, not a local variable, or `onStop` cannot unregister it.

## 4. Pattern — a manifest receiver with an intent filter

**Files:** `PingReceiver.java`, one `<receiver>` entry, and the updated layout/Activity from Section 3 with a **Send ping** button.

### `PingReceiver.java`

```java
package com.example.lab;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

public class PingReceiver extends BroadcastReceiver {

    public static final String ACTION_PING = "com.example.lab.action.PING";
    public static final String EXTRA_MESSAGE = "message";
    private static final String TAG = "PingReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String message = intent.getStringExtra(EXTRA_MESSAGE);
        Log.d(TAG, "received: " + message);
        Toast.makeText(context, "Ping: " + message, Toast.LENGTH_SHORT).show();
    }
}
```

### `AndroidManifest.xml` — inside `<application>`

```xml
<receiver
    android:name=".PingReceiver"
    android:exported="false">
    <intent-filter>
        <action android:name="com.example.lab.action.PING" />
    </intent-filter>
</receiver>
```

### `res/layout/activity_receiver.xml` — the same file with one button added

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/battery_status"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Battery: unknown"
        android:textSize="20sp" />

    <Button
        android:id="@+id/send_ping"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Send ping" />

</LinearLayout>
```

### `ReceiverActivity.java` — the same file with the send block added

```java
package com.example.lab;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ReceiverActivity extends AppCompatActivity
        implements BatteryReceiver.Listener {

    private BatteryReceiver batteryReceiver;
    private TextView batteryStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver);

        batteryStatus = findViewById(R.id.battery_status);
        batteryReceiver = new BatteryReceiver(this);

        findViewById(R.id.send_ping).setOnClickListener(v -> {
            Intent intent = new Intent(PingReceiver.ACTION_PING);
            intent.setPackage(getPackageName());
            intent.putExtra(PingReceiver.EXTRA_MESSAGE, "Ping from the activity");
            sendBroadcast(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerReceiver(batteryReceiver,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    @Override
    protected void onStop() {
        unregisterReceiver(batteryReceiver);
        super.onStop();
    }

    @Override
    public void onBattery(boolean charging, int percent) {
        String state = charging ? "Charging" : "Not charging";
        batteryStatus.setText(percent >= 0 ? state + ", " + percent + "%" : state);
    }
}
```

<details><summary>Why</summary>

A manifest receiver exists as a declared component, so the system can deliver to it even when no Activity is running, and it can start the app process if needed. The `<intent-filter>` decides which broadcasts it accepts; the `android:name` must match the class and the action string must match the sender exactly.

`android:exported="false"` means only your own app (same UID) can trigger it. That is correct for an internal action and avoids other apps poking your receiver.

The send uses `setPackage(getPackageName())` to target this app. Without a package or component, the broadcast is implicit, and Android 8+ restricts implicit broadcasts to manifest receivers when the app is in the background (Section 5). The tap happens in a visible Activity, so delivery is immediate here.

A manifest receiver is a fresh object created by the system for the broadcast. It has no reference to your Activity and must not touch its views; it logs, posts a notification, or writes to storage.

</details>

**What to change**

- The action string in `PingReceiver.ACTION_PING` **and** in the `<action>` element. Keep them identical; changing the package in one place only is the classic silent failure.
- The extra key and the message.
- `exported`: keep `false` unless another app must send it (then add a permission).

**Check it works**

1. Launch the receiver screen.
2. Tap **Send ping**: logcat shows `PingReceiver: received: Ping from the activity`, and a Toast appears.
3. Tap **Send ping** twice: two Toasts, no crash, two logcat lines.
4. No `SecurityException`, no “Unable to start receiver”.

**Traps**

- Action typo: no error, no delivery. Copy the constant into the XML.
- `android:exported` is required on targetSdk 31+ when the receiver has an intent filter; missing it fails the install with a manifest merger error.
- `onReceive` runs on the main thread and the receiver may live for only that call; no long work, no Activity fields.
- A manifest receiver does not fire for an implicit broadcast while your app is in the background on Android 8+.
- If the receiver touches `findViewById`, it will not compile or will crash; there is no Activity.

## 5. Android 8+ and implicit manifest broadcasts

Since Android 8.0 (API 26), an app cannot rely on its **manifest** receiver for most **implicit** broadcasts while the app is in the background. The system drops them silently.

| Still works | Does not work in the background |
|---|---|
| Runtime-registered receivers (`registerReceiver` in `onStart`) | A custom implicit action to a manifest receiver |
| Explicit broadcasts (`intent.setClass(...)` or a component) | Most system actions not on the exemption list |
| A short exemption list, e.g. `BOOT_COMPLETED`, `LOCALE_CHANGED`, `MY_PACKAGE_REPLACED` | Everything else |

Rules of thumb:

- The Activity must react while visible → **runtime receiver** in `onStart`/`onStop`.
- Must work while the app is not running → manifest receiver, but use an **explicit** intent or an exempt action.
- Sending to your own app → `intent.setPackage(getPackageName())` and send from a visible screen, as above.
- On targetSdk 33+, registering a runtime receiver for a **non-protected** action needs flags: `ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);`. `ACTION_BATTERY_CHANGED` is protected, so the plain call above is fine.

## 6. Foreground service, in one paragraph

Only if the paper says the work must continue while the user leaves the app. Declare `<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />`, call `ContextCompat.startForegroundService(this, intent)` (API 26+; `startService` below that), and inside the service call `startForeground(NOTIFICATION_ID, notification)` within about **5 seconds**, or the system throws `RemoteServiceException: Context.startForegroundService() did not then call Service.startForeground()`. Build the notification with `NotificationCompat.Builder` and a channel on API 26+ (page 08). Android 12+ restricts starting a foreground service from the background, so start it from a visible Activity. Stop with `stopForeground(true)` + `stopSelf()`. This is a lot of setup for an exam; a normal started service plus an executor covers “does work in the background while the app is open”.

## 7. ContentProvider, one line

You almost never write one; a client reads someone else's provider like this:

```java
Cursor cursor = getContentResolver().query(uri, projection, selection, selectionArgs, sortOrder);
```

Close the cursor, check for `null`, and remember that reading contacts/calendar also needs the matching runtime permission. The exam's own data belongs in SQLite or preferences (page 05), not in a custom provider.

## 8. Exam checklist

- [ ] Service declared in the manifest with `android:exported="false"`.
- [ ] `onStartCommand` returns `START_NOT_STICKY`; `onBind` returns `null`.
- [ ] Service work on an executor; `stopSelf(startId)` when done.
- [ ] Runtime receiver registered in `onStart`, unregistered in `onStop`, receiver kept in a field.
- [ ] Manifest receiver: action string identical in Java and XML; `exported="false"`.
- [ ] No view access and no long work in `onReceive`.
- [ ] If the paper does not mention services or broadcasts, skip both and secure the core flow.


---

<!-- 11-lifecycle-state.md -->

# 11 — Lifecycle and state

**Use this page when** the paper says *rotate*, *survive*, *remember*, *Back*, *timer*, or *reopen*. Rotation is the single most common source of lost marks: the app works in the demo, the marker rotates the emulator, the result disappears.

Every listing uses `com.example.lab`; replace it with your project package.

## 1. Callback order

| Situation | Callbacks, in order | Ends in |
|---|---|---|
| First launch | `onCreate` → `onStart` → `onResume` | Resumed |
| Home / app to background | `onPause` → `onStop` → (`onSaveInstanceState`) | Stopped |
| Return from Home, same process | `onRestart` → `onStart` → `onResume` | Resumed |
| Another Activity covers it, then Back | `onPause` → `onStop` → *other Activity* → `onRestart` → `onStart` → `onResume` | Resumed |
| Dialog-themed Activity on top (translucent) | `onPause` → `onResume` | Resumed |
| **Rotate** | `onPause` → `onStop` → `onSaveInstanceState` → `onDestroy` → `onCreate` → `onStart` → `onRestoreInstanceState` → `onResume` | Resumed |
| Back / `finish()` | `onPause` → `onStop` → `onDestroy` | Destroyed |
| Process killed in the background, then return | `onCreate` → `onStart` → `onRestoreInstanceState` → `onResume` | Resumed |

Notes:

- `onRestart` runs **only** when coming back from Stopped, never from Paused. Use it for a refresh (re-read the database), not for one-time setup.
- `onSaveInstanceState` runs after `onStop` when your app targets API 28+ (this project targets 32). Do not depend on the exact slot; the point is that it runs before `onDestroy` on a rotation.
- `onRestoreInstanceState` is optional to override; most apps restore in `onCreate` from the same `Bundle`.
- A dialog-hosted Activity pauses the one below but does not stop it, so `onStart` does not run again when the dialog closes.
- A plain `AlertDialog` is a window owned by the Activity, not an Activity of its own: showing it does not pause or stop anything. The row above is for a translucent, dialog-themed **Activity**.

<details><summary>Why</summary>

The Activity object is **destroyed and rebuilt** on rotation. It is not the same object with a new size: `onCreate` runs again, fields are re-initialised, and any value you computed is gone unless you saved it.

`onPause` means “not focused”, not “invisible” — a dialog still shows the Activity behind it. `onStop` means invisible. `onDestroy` is the end of the instance, but it is **not** a reliable save point: the process can be killed while stopped, without `onDestroy`.

The saved `Bundle` is the system's mechanism for “rebuild this screen as it was”. It is delivered to `onCreate` and `onRestoreInstanceState` of the new instance.

</details>

## 2. What survives what

“Kept” means restored, not the same object.

| Thing | Rotation | Process death (system kill) | Back / finish | Reopen app later |
|---|---|---|---|---|
| Activity fields | lost | lost | lost | lost |
| `EditText` text (view has an id) | kept automatically | kept via the Bundle | lost | lost |
| `onSaveInstanceState` Bundle | kept | kept | not called | no |
| ViewModel | kept | **lost** | cleared | lost |
| `static` field | kept (same process) | **lost** | kept until the process dies | maybe |
| SharedPreferences, file, SQLite | kept | kept | kept | kept |
| Intent extras | kept (intent redelivered) | kept | n/a | only if launched with them |

<details><summary>Why</summary>

A `static` field looks like it survives rotation, and it does — as long as the process lives. It is shared by every instance, leaks the old Activity if it holds one, and disappears on process death. It is not persistence.

A `ViewModel` survives rotation because it is stored outside the Activity instance, and it is cleared when the Activity is finished for real. It does **not** survive process death; for that use `onSaveInstanceState` (small) or a file/database (durable).

The `onSaveInstanceState` Bundle survives rotation and system-initiated process death. It is not durable storage: Back does not save it, and the app being swiped away usually discards it.

`EditText` restores its own text because the view hierarchy state is saved into the same Bundle when the view has an id. That is convenience, not a design: a computed result in a `TextView`, a selected spinner item, or a counter still needs explicit saving.

</details>

## 3. Pattern — save a counter and an `EditText` value

**Files:** `res/layout/activity_state.xml`, `StateActivity.java`, one `<activity>` entry.

### `res/layout/activity_state.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/name_input"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Name"
        android:inputType="textPersonName" />

    <Button
        android:id="@+id/greet"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Greet" />

    <TextView
        android:id="@+id/count_view"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="24dp"
        android:text="Count: 0"
        android:textSize="24sp" />

    <Button
        android:id="@+id/increment"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="+1" />

</LinearLayout>
```

### `StateActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StateActivity extends AppCompatActivity {

    private static final String KEY_COUNT = "count";
    private static final String KEY_NAME = "name";

    private int count;
    private EditText nameInput;
    private TextView countView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_state);

        nameInput = findViewById(R.id.name_input);
        countView = findViewById(R.id.count_view);

        if (savedInstanceState != null) {
            count = savedInstanceState.getInt(KEY_COUNT, 0);
            nameInput.setText(savedInstanceState.getString(KEY_NAME, ""));
        }
        showCount();

        findViewById(R.id.increment).setOnClickListener(v -> {
            count++;
            showCount();
        });

        findViewById(R.id.greet).setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Type a name first", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Hello, " + name, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCount() {
        countView.setText("Count: " + count);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_COUNT, count);
        outState.putString(KEY_NAME, nameInput.getText().toString());
    }
}
```

```xml
<!-- AndroidManifest.xml, inside <application> -->
<activity
    android:name=".StateActivity"
    android:exported="false" />
```

Make it the launcher (move the `MAIN`/`LAUNCHER` filter from `MainActivity`) or open it from `MainActivity` with `startActivity(new Intent(this, StateActivity.class));`.

<details><summary>Why</summary>

The `int` is not a view, so nothing restores it automatically. `onSaveInstanceState` copies it into the Bundle, and `onCreate` reads it when `savedInstanceState != null`.

The `EditText` would usually restore itself, but saving it explicitly makes the rule visible and survives the case where the view's automatic state is unavailable. It also shows the type contract: `putInt`/`getInt`, `putString`/`getString`.

`savedInstanceState != null` means **this is a recreation**, not “the user has used the app before”. On a cold first launch it is `null`. It can also be non-null after process death, which is exactly when you want the values back.

`setContentView` must run before `findViewById`. The restore block sits after both, so the views exist.

</details>

**What to change**

- The key names and value types. Every `putX` needs the matching `getX` with a default.
- The widgets; for a `Spinner`, save the selected position (`putInt`) and call `setSelection` on restore. For a `RadioGroup`, save `getCheckedRadioButtonId()`.
- If you replace the generated `MainActivity`, keep its inset/edge-to-edge block or accept the layout drawing under the status bar.

**Check it works**

1. Type a name, tap **+1** three times: “Count: 3”.
2. Rotate: the name and “Count: 3” are still there.
3. Tap **+1**: “Count: 4”.
4. Enable **Developer options → Don't keep activities**, press Home, then return: the count and name are restored from the Bundle (this simulates process death).
5. Swipe the app from Recents and reopen: count 0, name empty. That is correct — a deliberate exit is not a restore.

**Traps**

- Saving in `onDestroy` is too late: the process can die without it.
- Putting a `View`, a `Context`, or a callback in the Bundle throws `NotSerializableException` or `BadParcelableException`. Save primitives, strings, and small `Parcelable`s.
- The Bundle has a practical limit around 1 MB; a large bitmap or list gives `TransactionTooLargeException`.
- `onSaveInstanceState` is not called on Back, so “restore after Back” is impossible; write durable data when the user confirms, or in `onStop`.
- A `TextView` result is not an `EditText`: it does not save itself. Save the value that produced it.
- `android:configChanges="orientation|screenSize"` is not a fix; it hides the problem and breaks other configuration changes. Do not use it to avoid state handling.

## 4. Pattern — intercept Back with `onBackPressedDispatcher`

Paste this method into the Activity and call `setupBackHandler();` at the end of `onCreate`.

```java
private void setupBackHandler() {
    getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            new AlertDialog.Builder(StateActivity.this)
                    .setTitle("Leave this screen?")
                    .setMessage("The counter will be lost.")
                    .setPositiveButton("Leave", (dialog, which) -> finish())
                    .setNegativeButton("Stay", null)
                    .show();
        }
    });
}
```

Imports:

```java
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
```

<details><summary>Why</summary>

`getOnBackPressedDispatcher()` is the modern Back API. A callback is registered with the Activity as the `LifecycleOwner`, so it is active only while the Activity is alive, and the dispatcher runs callbacks in reverse order of registration (last added wins).

Overriding `onBackPressed()` still compiles but is deprecated on API 33+, and it does not compose with fragments that register their own callbacks. Use the dispatcher.

To run the **default** Back behaviour after your code, disable the callback and re-dispatch:

```java
OnBackPressedCallback callback = new OnBackPressedCallback(true) {
    @Override
    public void handleOnBackPressed() {
        setEnabled(false);
        getOnBackPressedDispatcher().onBackPressed();
    }
};
getOnBackPressedDispatcher().addCallback(this, callback);
```

Without `setEnabled(false)`, `onBackPressed()` calls the same callback again and you loop.

</details>

**What to change**

- The dialog text and buttons; use `finish()` for “leave”, `null` for “stay”.
- `StateActivity.this` in the dialog builder; use your own Activity's name.
- The double-press-to-exit variant: keep a `boolean backPressedOnce` field, show a Toast on the first press, and `finish()` on the second.
- If the paper does not ask, do not intercept Back at all; the default is correct.

**Check it works**

1. Press Back: the dialog appears; the Activity stays behind it.
2. Tap **Stay**: the dialog closes, the Activity remains.
3. Press Back, tap **Leave**: the Activity finishes.
4. Rotate with the dialog open: the dialog disappears and the screen rebuilds; pressing Back again shows a fresh dialog.

**Traps**

- Registering a callback in `onCreate` and never disabling it means the user can never leave with Back; that is the point here, so give a working Leave button.
- A `Toast` on the first Back needs a Handler delay to reset the flag; a stale flag lets the second Back exit much later.
- Do not hold an `AlertDialog` in a field without dismissing it in `onDestroy`; a leaked window crashes on rotation.

## 5. Keeping a timer across rotation

A `Thread`, `Handler`, or `CountDownTimer` tied to the Activity dies with it, and a callback posted to the old Activity crashes or leaks. The smallest fix: save the **start time**, rebuild the ticker, and compute elapsed time.

Add these members to the Activity:

```java
private static final String KEY_START = "start_elapsed";

private long startElapsed;
private TextView timerView;
private final Handler ticker = new Handler(Looper.getMainLooper());

private final Runnable tick = new Runnable() {
    @Override
    public void run() {
        long seconds = (SystemClock.elapsedRealtime() - startElapsed) / 1000;
        timerView.setText(seconds + " s");
        ticker.postDelayed(this, 1000);
    }
};
```

Lifecycle lines:

```java
// end of onCreate, after timerView is assigned from your layout
if (savedInstanceState != null) {
    startElapsed = savedInstanceState.getLong(KEY_START, SystemClock.elapsedRealtime());
} else {
    startElapsed = SystemClock.elapsedRealtime();
}

@Override
protected void onStart() {
    super.onStart();
    ticker.post(tick);
}

@Override
protected void onStop() {
    ticker.removeCallbacks(tick);
    super.onStop();
}

@Override
protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putLong(KEY_START, startElapsed);
}
```

<details><summary>Why</summary>

`SystemClock.elapsedRealtime()` is milliseconds since boot and keeps counting while the app is stopped, so the displayed time stays correct across a rotation and even a short trip to the background. Only the start time needs saving; the current value is derived.

Updating the view in `onStart` and removing the callbacks in `onStop` means the ticker does not run while the screen is invisible. Because the elapsed time is computed from `startElapsed`, skipping ticks costs nothing.

If the timer must keep running while the user is in another app, a Handler is not enough: the process can be killed. That needs a foreground service (page 10). For an exam, “survives rotation” is almost always the requirement, not “runs forever”.

A `ViewModel` is the alternative: hold `startElapsed` and a `MutableLiveData<Long>` there, and let the Activity observe. The timer survives rotation without the Bundle, but not process death, so you still save the start time if that matters.

</details>

**What to change**

- The `Runnable` body; keep the `postDelayed(this, 1000)` or the timer runs once.
- The interval and the display format.
- If the timer must pause when the user leaves, save **elapsed** instead of the start time and reset the base in `onStart`.

**Check it works**

1. Start the screen; the text counts up once per second.
2. Rotate after 5 seconds: the count continues from about 5, not 0.
3. Press Home for 3 seconds, return: the count jumps forward by the time spent away.
4. Leave the screen: no crash and no “Handler on a dead Activity” in logcat.

**Traps**

- `ticker.postDelayed` from a background thread is fine (the Handler is main), but touching the view from a background thread is not.
- Forgetting `removeCallbacks` in `onStop` keeps updating a stopped view and leaks the Activity.
- `Thread.sleep` on the main thread freezes the UI; the Handler is not a worker thread.
- A `Timer`/`TimerTask` also needs cancelling, and it runs on its own thread; post to the main thread before touching a view.

## 6. `isFinishing()` and `isDestroyed()`

Inside a main-thread callback that arrived late (`main` is the main-thread Handler, `resultView` is an Activity field):

```java
main.post(() -> {
    if (isFinishing() || isDestroyed()) {
        return;
    }
    resultView.setText(result);
});
```

<details><summary>Why</summary>

`isFinishing()` is `true` after `finish()` or the user pressed Back: the Activity is on its way out. `isDestroyed()` is `true` after `onDestroy` has run (API 17+). Either means “do not touch these views”.

The important trap: **`isFinishing()` is `false` during a rotation.** The old Activity is being destroyed, but it is not finishing; the app is being recreated. The guard prevents a crash if the callback lands after `onDestroy`, but it does not stop the leak (the executor still holds the old Activity until the task ends), and it does not deliver the result to the new Activity. For rotation, use a `ViewModel`, or detach the callback and let the new screen re-request.

`isChangingConfigurations()` is `true` during a rotation or another configuration change; it is useful for logging, not for saving.

</details>

**What to change**

- The guard belongs **inside** the main-thread callback, after the background work, not before it.
- Shut down the executor in `onDestroy`; a guard alone does not cancel the work.

**Check it works**

- Tap a button that starts slow work, then immediately press Back: no crash.
- Rotate during the work: no crash, and the result may be dropped; the new screen must be able to re-request it.

**Traps**

- Checking `isFinishing()` on a background thread is a data race; post to main first.
- `isDestroyed()` on API < 17 does not exist, but minSdk 21 is fine.
- A `static` reference to the Activity or a view survives the guard and leaks; do not add one to “fix” state.

## 7. Exam checklist

- [ ] Every value the marker can see after a rotation is either a view with an id (auto) or saved in `onSaveInstanceState`.
- [ ] Restore happens after `setContentView` and `findViewById`.
- [ ] `savedInstanceState != null` guards the restore, not the first-run setup.
- [ ] A timer saves its start time and rebuilds its Handler; callbacks are removed in `onStop`/`onDestroy`.
- [ ] Back is either untouched or handled with `OnBackPressedDispatcher` and a way out.
- [ ] Durable data (records, high scores) is in preferences/SQLite, not in a static field.
- [ ] Rotate the emulator once before submitting, on every screen that holds state.


---

<!-- 12-architecture.md -->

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


---

<!-- 13-errors-debugging.md -->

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


---

<!-- 14-requirement-router.md -->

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


---

<!-- 15-walkthroughs.md -->

# 15 — Two complete walkthroughs

Two apps that cover the shapes a paper is likely to use. The first is the smallest complete app worth building (form → result). The second is the full one (form → validation → storage → list).

Both are assembled from the `solved/` project in this repo, which compiles.

Package: `com.example.lab`. Replace it.

---

## Walkthrough A — Split Bill (60–90 minutes, must-tier)

**Requirements it satisfies:** two screens, numeric input, validation, calculation, result passed to a second screen, Back returns.

### A1. `MainActivity` — the form

`res/layout/activity_form.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/bill"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Bill amount"
        android:inputType="numberDecimal" />

    <EditText
        android:id="@+id/people"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="People"
        android:inputType="number" />

    <EditText
        android:id="@+id/tip"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Tip %"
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
        android:layout_marginTop="16dp"
        android:textSize="20sp" />
</LinearLayout>
```

`MainActivity.java`

```java
package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText bill;
    private EditText people;
    private EditText tip;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        bill = findViewById(R.id.bill);
        people = findViewById(R.id.people);
        tip = findViewById(R.id.tip);
        output = findViewById(R.id.output);

        findViewById(R.id.calculate).setOnClickListener(v -> calculateAndShow());
    }

    private void calculateAndShow() {
        String billText = bill.getText().toString().trim();
        String peopleText = people.getText().toString().trim();
        String tipText = tip.getText().toString().trim();

        if (billText.isEmpty() || peopleText.isEmpty() || tipText.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double billValue;
        int peopleCount;
        double tipPercent;
        try {
            billValue = Double.parseDouble(billText);
            peopleCount = Integer.parseInt(peopleText);
            tipPercent = Double.parseDouble(tipText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Numbers only", Toast.LENGTH_SHORT).show();
            return;
        }

        if (peopleCount <= 0 || billValue < 0 || tipPercent < 0
                || Double.isNaN(billValue) || Double.isInfinite(billValue)
                || Double.isNaN(tipPercent) || Double.isInfinite(tipPercent)) {
            Toast.makeText(this, "Use positive values", Toast.LENGTH_SHORT).show();
            return;
        }

        double tipAmount = billValue * tipPercent / 100.0;
        double total = billValue + tipAmount;
        double perPerson = total / peopleCount;
        String summary = String.format(Locale.US,
                "Tip: %.2f\nTotal: %.2f\nPer person: %.2f",
                tipAmount, total, perPerson);

        output.setText(summary);

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("result", summary);
        startActivity(intent);
    }
}
```

### A2. `ResultActivity` — the second screen

`res/layout/activity_result.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/result"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="24sp" />
</LinearLayout>
```

`ResultActivity.java`

```java
package com.example.lab;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        String result = getIntent().getStringExtra("result");
        TextView view = findViewById(R.id.result);
        view.setText(result == null ? "No result" : result);
    }
}
```

### A3. Manifest entries

```xml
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
```

### A4. Check it

1. Run → enter 100 / 4 / 10 → Calculate → "Per person: 27.50".
2. Press Back → the form still has its values (the Activity was not destroyed).
3. Empty field → Toast, no crash.
4. Letters in the bill field → "Numbers only", no crash.
5. People = 0 → "Use positive values".

---

## Walkthrough B — Notes with storage (the full shape, ~2.5–3 hours)

**Requirements it satisfies:** form → validation → save → list → delete → data survives restart. This is the A05 pattern and the most likely full paper.

All files are already complete in this repo:

| File | Where |
|---|---|
| `data/Note.java` | [05 §3](05-storage-sqlite-preferences-files.md) |
| `data/NoteDb.java` | [05 §3](05-storage-sqlite-preferences-files.md) |
| `NoteAdapter.java` | [04 §5](04-recyclerview-list.md) |
| `ListActivity.java` | [04 §6](04-recyclerview-list.md) |
| `item_row.xml` | [04 §3](04-recyclerview-list.md) |
| `activity_list.xml` | [04 §7](04-recyclerview-list.md) |

### B1. The data path

```text
EditText -> validate -> db.insert(body)
                            |
                            v
                     db.queryAll()  (executor)
                            |
                            v
                 adapter.submit(list)  (main thread)
                            |
                            v
                    RecyclerView row
```

### B2. The add screen

Reuse the form layout from Walkthrough A. Replace the calculation with:

```java
private void save() {
    String body = input.getText().toString().trim();
    if (body.isEmpty()) {
        Toast.makeText(this, "Enter a note", Toast.LENGTH_SHORT).show();
        return;
    }
    io.execute(() -> {
        db.insert(body);
        main.post(() -> {
            input.setText("");
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        });
    });
}
```

### B3. Two screens, one store

The list screen owns the query; the add screen only inserts. That means returning from add must refresh the list:

```java
@Override
protected void onResume() {
    super.onResume();
    reload();
}
```

`onResume` is the cheap fix. `registerForActivityResult` is the clean one; `onResume` is the one that fits in a timed build.

### B4. What the marker checks without reading every line

- Empty input does not crash.
- A saved note appears immediately.
- Killing and reopening the app still shows the notes.
- Deleting asks first, then removes the row.
- Rotating does not lose the typed text.

### B5. Rotate check

```java
@Override
protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putString("draft", input.getText().toString());
}

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_form);
    input = findViewById(R.id.input);
    if (savedInstanceState != null) {
        input.setText(savedInstanceState.getString("draft", ""));
    }
}
```

---

## Timed mock prompt (use only if you have spare time tonight)

Build, from an empty project, in 90 minutes:

> A plant watering log. Add a plant with a name, the date it was last watered, and a watering interval in days. Validate that the interval is a positive whole number. Show all plants in a list with the name, the last-watered date and whether it is due today. Save the plants so they survive closing the app. Add a **Water now** button that updates that plant's date and saves it.

Self-check:

- [ ] Runs from a cold start
- [ ] Empty/invalid input handled
- [ ] List shows all rows
- [ ] Data survives app restart
- [ ] Update works and the list reflects it
- [ ] Rotation does not lose the draft
- [ ] Build is clean at the end

---

Next: [13 — Errors](13-errors-debugging.md) · [14 — Router](14-requirement-router.md) · [FIND](FIND.md)


---

<!-- 16-imports-api-shortcuts.md -->

# 16 — Imports, API levels, shortcuts, build errors

**Use this page when** a symbol is red, a method is "deprecated", or the build fails and you need the one-line fix. Every import below is the exact line to paste; do not trust an IDE auto-import for the ambiguous names in section 3.

**Fastest workflow:** click the red symbol → `Alt+Enter` / `Opt+Enter` → **Import class**. Use this page when the IDE offers two classes with the same name and you are not sure which one the repo uses.

## 1. Imports used in this repo — exact lines

| Class | Import line | Note |
|---|---|---|
| `Activity` | `import android.app.Activity;` | Base class. Screens here extend `AppCompatActivity`, not this. |
| `AppCompatActivity` | `import androidx.appcompat.app.AppCompatActivity;` | Every screen. Gives `setContentView`, `getSupportFragmentManager`, AppCompat theming. |
| `Bundle` | `import android.os.Bundle;` | `onCreate(Bundle savedInstanceState)`, `getIntent().getExtras()`. |
| `Intent` | `import android.content.Intent;` | Explicit navigation and extras. |
| `View` | `import android.view.View;` | The `v` in a click listener; superclass of every widget. |
| `ViewGroup` | `import android.view.ViewGroup;` | The `parent` in `onCreateViewHolder(ViewGroup parent, int viewType)`. |
| `LayoutInflater` | `import android.view.LayoutInflater;` | `inflate(R.layout.item_row, parent, false)`. |
| `TextView` | `import android.widget.TextView;` | Labels and output fields. `setText(String)`, not `setText(int)`. |
| `EditText` | `import android.widget.EditText;` | `getText().toString().trim()`; always validate the string. |
| `Button` | `import android.widget.Button;` | A `TextView` with a click listener. |
| `ImageView` | `import android.widget.ImageView;` | `setImageResource(R.drawable.x)`; scale types go in XML. |
| `CheckBox` | `import android.widget.CheckBox;` | `isChecked()`, `setOnCheckedChangeListener`. |
| `RadioGroup` | `import android.widget.RadioGroup;` | `getCheckedRadioButtonId()` returns `-1` when nothing is selected. |
| `RadioButton` | `import android.widget.RadioButton;` | Usually found by id, not held as a field. |
| `Spinner` | `import android.widget.Spinner;` | `setAdapter`, `setOnItemSelectedListener`, `getSelectedItem()`. |
| `ArrayAdapter` | `import android.widget.ArrayAdapter;` | `new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items)`. |
| `SeekBar` | `import android.widget.SeekBar;` | `getProgress()` is an `int`; `setOnSeekBarChangeListener`. |
| `Switch` | `import android.widget.Switch;` | Or `androidx.appcompat.widget.SwitchCompat`; pick one and match the XML tag. |
| `ProgressBar` | `import android.widget.ProgressBar;` | `setProgress(int)`; horizontal bars need `style="?android:attr/progressBarStyleHorizontal"`. |
| `CalendarView` | `import android.widget.CalendarView;` | `setOnDateChangeListener((view, year, month, day) -> ...)`; month is 0-based. |
| `Toast` | `import android.widget.Toast;` | `Toast.makeText(this, "x", Toast.LENGTH_SHORT).show();` |
| `Snackbar` | `import com.google.android.material.snackbar.Snackbar;` | Needs `com.google.android.material`. `Snackbar.make(root, "x", LENGTH_SHORT).show()`. |
| `AlertDialog` | `import androidx.appcompat.app.AlertDialog;` | **Not** `android.app.AlertDialog`. Use `new AlertDialog.Builder(this)`. |
| `DatePickerDialog` | `import android.app.DatePickerDialog;` | `new DatePickerDialog(this, listener, year, month, day)`; month is 0-based. |
| `TimePickerDialog` | `import android.app.TimePickerDialog;` | `new TimePickerDialog(this, listener, hour, minute, true)`; last flag = 24-hour. |
| `RecyclerView` | `import androidx.recyclerview.widget.RecyclerView;` | Needs the `recyclerview` dependency. |
| `LinearLayoutManager` | `import androidx.recyclerview.widget.LinearLayoutManager;` | `setLayoutManager(new LinearLayoutManager(this))` — a list without one is blank. |
| `GridLayoutManager` | `import androidx.recyclerview.widget.GridLayoutManager;` | `new GridLayoutManager(this, 2)` for two columns. |
| `RecyclerView.Adapter` / `ViewHolder` | `import androidx.recyclerview.widget.RecyclerView;` | Nested types come with the outer import: `extends RecyclerView.Adapter<MyAdapter.VH>`. |
| `SharedPreferences` | `import android.content.SharedPreferences;` | `getSharedPreferences("prefs", MODE_PRIVATE)`. |
| `FileInputStream` | `import java.io.FileInputStream;` | Usually `openFileInput("name")` returns one. |
| `FileOutputStream` | `import java.io.FileOutputStream;` | Usually `openFileOutput("name", MODE_PRIVATE)` returns one. |
| `SQLiteDatabase` | `import android.database.sqlite.SQLiteDatabase;` | `getWritableDatabase()`, `rawQuery`, `insert`, `update`, `delete`. |
| `ContentValues` | `import android.content.ContentValues;` | `put("column", value)` then `insert(table, null, values)`. |
| `Cursor` | `import android.database.Cursor;` | `moveToFirst()`, `getString(getColumnIndexOrThrow("col"))`; always close it. |
| `SQLiteOpenHelper` | `import android.database.sqlite.SQLiteOpenHelper;` | Extend it; implement `onCreate(SQLiteDatabase)` and `onUpgrade(...)`. |
| `Handler` | `import android.os.Handler;` | `new Handler(Looper.getMainLooper())` to post back to the UI thread. |
| `Looper` | `import android.os.Looper;` | `Looper.getMainLooper()`, `Looper.myLooper()`. |
| `ExecutorService` | `import java.util.concurrent.ExecutorService;` | `Executors.newSingleThreadExecutor()`; `shutdown()` in `onDestroy`. |
| `Executors` | `import java.util.concurrent.Executors;` | Factory for the executor; `newFixedThreadPool(n)` also works. |
| `HttpURLConnection` | `import java.net.HttpURLConnection;` | Cast `new URL(url).openConnection()`; set connect/read timeouts. |
| `URL` | `import java.net.URL;` | `new URL("https://...")`; throws `MalformedURLException`. |
| `BufferedReader` | `import java.io.BufferedReader;` | Wrap the input stream reader and read line by line. |
| `InputStreamReader` | `import java.io.InputStreamReader;` | `new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)`. |
| `StandardCharsets` | `import java.nio.charset.StandardCharsets;` | Avoids the checked `UnsupportedEncodingException` of a string encoding name. |
| `JSONObject` | `import org.json.JSONObject;` | `new JSONObject(body)`, `optString("key", "")`, `getJSONArray("items")`. |
| `JSONArray` | `import org.json.JSONArray;` | `length()`, `getJSONObject(i)`; guard against a missing key. |
| `NotificationCompat` | `import androidx.core.app.NotificationCompat;` | `new NotificationCompat.Builder(this, CHANNEL_ID)`; channel id is ignored below API 26. |
| `NotificationChannel` | `import android.app.NotificationChannel;` | API 26+. Create it before notifying, inside an SDK guard. |
| `NotificationManager` | `import android.app.NotificationManager;` | `getSystemService(NotificationManager.class)`; `notify(id, notification)`. |
| `BroadcastReceiver` | `import android.content.BroadcastReceiver;` | Extend it or use an anonymous subclass; `onReceive(Context, Intent)`. |
| `IntentFilter` | `import android.content.IntentFilter;` | `new IntentFilter(ACTION_X)`; register in `onStart`, unregister in `onStop`. |
| `Service` | `import android.app.Service;` | Extend it; implement `onBind` (return `null` for a started-only service). |
| `IBinder` | `import android.os.IBinder;` | The return type of `onBind`; `null` when binding is not supported. |
| `Fragment` | `import androidx.fragment.app.Fragment;` | **Not** `android.app.Fragment` (deprecated, different manager). |
| `FragmentManager` | `import androidx.fragment.app.FragmentManager;` | `getSupportFragmentManager()`; `beginTransaction().replace(...).commit()`. |
| `ViewModel` | `import androidx.lifecycle.ViewModel;` | Survives rotation. Comes via appcompat/fragment; if red, add `androidx.lifecycle:lifecycle-viewmodel:2.6.2`. |
| `LiveData` | `import androidx.lifecycle.LiveData;` | Observable, lifecycle-aware holder. If red, add `androidx.lifecycle:lifecycle-livedata:2.6.2`. |
| `MutableLiveData` | `import androidx.lifecycle.MutableLiveData;` | `setValue` on the main thread, `postValue` from a worker. Same dependency as `LiveData`. |
| `ViewModelProvider` | `import androidx.lifecycle.ViewModelProvider;` | `new ViewModelProvider(this).get(MyViewModel.class)`. |
| `Log` | `import android.util.Log;` | `Log.d(TAG, "msg")`; `TAG` is a `private static final String`. |
| `Build` | `import android.os.Build;` | `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU`. |
| `PackageManager` | `import android.content.pm.PackageManager;` | `PackageManager.PERMISSION_GRANTED` for permission checks. |

## 2. Imports you will also need (same repo, not in the list above)

| Class | Import line | Note |
|---|---|---|
| `Context` | `import android.content.Context;` | Adapter constructors, `Toast.makeText(context, ...)`. |
| `Manifest` | `import android.Manifest;` | For `Manifest.permission.POST_NOTIFICATIONS` and `INTERNET`. |
| `Uri` | `import android.net.Uri;` | Intent data, FileProvider, MediaStore. |
| `ContextCompat` | `import androidx.core.content.ContextCompat;` | `checkSelfPermission`, `getColor`, `registerReceiver` with flags. |
| `ActivityCompat` | `import androidx.core.app.ActivityCompat;` | `requestPermissions(...)` on any API level. |
| `Environment` | `import android.os.Environment;` | `getExternalStorageState()`; avoid public directories on API 29+. |
| `IOException` | `import java.io.IOException;` | Every file and network call. |
| `InputStream` | `import java.io.InputStream;` | `openFileInput`, `getInputStream`. |
| `OutputStreamWriter` | `import java.io.OutputStreamWriter;` | Text files without a `PrintWriter`. |
| `List` | `import java.util.List;` | Declare `List<Note>`, not `ArrayList<Note>`, in fields. |
| `ArrayList` | `import java.util.ArrayList;` | The concrete list behind an adapter. |
| `Collections` | `import java.util.Collections;` | `Collections.sort(list)`, `emptyList()`. |
| `Locale` | `import java.util.Locale;` | `String.format(Locale.US, "%.2f", x)` — avoids comma decimals. |
| `SimpleDateFormat` | `import java.text.SimpleDateFormat;` | minSdk 21-safe date formatting (`java.time` needs API 26). |
| `Date` | `import java.util.Date;` | `new Date()`, `getTime()`. |
| `Calendar` | `import java.util.Calendar;` | Date arithmetic without `java.time`. |
| `TextUtils` | `import android.text.TextUtils;` | `TextUtils.isEmpty(s)` — null-safe. |
| `ActivityResultLauncher` | `import androidx.activity.result.ActivityResultLauncher;` | The modern replacement for `startActivityForResult`. |
| `ActivityResultContracts` | `import androidx.activity.result.contract.ActivityResultContracts;` | `StartActivityForResult`, `RequestPermission`. |
| `OnBackPressedCallback` | `import androidx.activity.OnBackPressedCallback;` | The API 33 replacement for `onBackPressed()`. |
| `NotificationManagerCompat` | `import androidx.core.app.NotificationManagerCompat;` | `areNotificationsEnabled()`, `notify` with the compat check. |
| `DateFormat` | `import android.text.format.DateFormat;` | Only if formatting for a View; otherwise `java.text.SimpleDateFormat`. |

## 3. Same name, wrong package

| Symbol | Wrong (compiles, misbehaves) | Right |
|---|---|---|
| `Fragment` | `android.app.Fragment` | `androidx.fragment.app.Fragment` |
| `FragmentManager` | `android.app.FragmentManager` | `androidx.fragment.app.FragmentManager` |
| `AlertDialog` | `android.app.AlertDialog` | `androidx.appcompat.app.AlertDialog` |
| `Notification.Builder` | `android.app.Notification.Builder` | `androidx.core.app.NotificationCompat.Builder` |
| `Switch` | mixing `android.widget.Switch` with a `SwitchCompat` XML tag | one or the other, matching the XML tag |
| `R` | `android.R` | `com.example.lab.R` — the only legal `android.R` use is `android.R.layout.simple_list_item_1` |
| `simple_list_item_1` | `R.layout.simple_list_item_1` | `android.R.layout.simple_list_item_1` (framework resource) |
| `DateFormat` | `java.text.DateFormat` when a View needs `android.text.format.DateFormat` | pick by what the API expects; both compile |

<details>
<summary>Why the wrong package compiles</summary>

`android.app.AlertDialog` and `androidx.appcompat.app.AlertDialog` are different classes with the same simple name; both exist in the SDK. The framework one builds, but it does not pick up AppCompat styling and, if you later use AppCompat widgets inside it, the theme check fails. `android.app.Fragment` is deprecated and its manager is not the one `getSupportFragmentManager()` returns — mixing them gives "Fragment cannot be cast" or a transaction that does nothing.

</details>

## 4. API levels that change your code

`minSdk 21` means the code must run on API 21 and up. Guard anything newer with `Build.VERSION.SDK_INT`.

| Change | Since | What to write |
|---|---|---|
| **Notification channel is mandatory** | API 26 (Android 8.0) | Create a `NotificationChannel` once and pass its id to `NotificationCompat.Builder`. Below 26 the id is ignored, so the same code works if the creation is guarded. |
| **`POST_NOTIFICATIONS` runtime permission** | API 33 (Android 13) | Declare it in the manifest **and** request it at runtime. Below 33 it is granted at install, so the request call is harmless. |
| **`registerReceiver` flags** | API 33 (targetSdk 33+) | Registering for a non-system broadcast without `RECEIVER_EXPORTED` / `RECEIVER_NOT_EXPORTED` throws `SecurityException`. Use `ContextCompat.registerReceiver(...)`, which handles old levels. |
| **`getExternalFilesDir` / scoped storage** | API 19+, enforced 29–30 | `getExternalFilesDir(null)` needs no permission and is deleted on uninstall. `getExternalStoragePublicDirectory` and `WRITE_EXTERNAL_STORAGE` do not work for shared storage on API 30+. For the exam use `getFilesDir()`. |
| **Cleartext HTTP blocked** | targetSdk 28+ | `http://` fails with `Cleartext HTTP traffic not permitted`. Fix: `android:usesCleartextTraffic="true"` on `<application>`, or use `https://`. The emulator host is `10.0.2.2`. |
| **`startActivityForResult` deprecated** | API 30 / activity 1.2 | Still compiles. Replacement: `registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> ...)`, then `launcher.launch(intent)`. |
| **`onBackPressed` deprecated** | API 33 | Still works. Replacement: `getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) { ... })`. Do not spend exam time on this unless the paper asks. |

**Exact notification-channel block (API 26 guard, works on 21+):**

```java
private static final String CHANNEL_ID = "lab_channel";

private void createChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Lab", NotificationManager.IMPORTANCE_DEFAULT);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }
}
```

**Exact runtime permission block (API 33 guard):**

```java
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED) {
    ActivityCompat.requestPermissions(this,
            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
}
```

**Exact receiver registration that works on every level:**

```java
ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
```

### Also trips people up

| Change | Since | What to write |
|---|---|---|
| `java.time` (`LocalDate`, `DateTimeFormatter`) | API 26 | On minSdk 21 use `Calendar` + `SimpleDateFormat`, or enable core-library desugaring in Gradle |
| `Context.getColor(int)` | API 23 | `ContextCompat.getColor(this, R.color.x)` |
| `getParcelableExtra(String)` deprecated | API 33 | `getParcelableExtra("key", MyClass.class)` on 33+, or keep the old call and ignore the warning |
| Edge-to-edge template | activity 1.8+ | Keep `EdgeToEdge.enable(this)` and `R.id.main`, or delete the block — see page 01 |

## 5. Android Studio shortcuts

Lab PCs are usually Windows. The macOS column is for a personal machine.

| Action | Windows / Linux | macOS | Note |
|---|---|---|---|
| **Generate** (constructor, override, getters) | `Alt+Insert` | `Cmd+N` | In a class body: Override Methods, Constructor, Getter and Setter |
| **Reformat code** | `Ctrl+Alt+L` | `Cmd+Opt+L` | Fixes indentation; does not fix unbalanced braces |
| **Run** | `Shift+F10` | `Ctrl+R` | Runs the selected configuration on the selected device |
| **Debug** | `Shift+F9` | `Ctrl+D` | Click the gutter to set a breakpoint |
| **Build / Make Project** | `Ctrl+F9` | `Cmd+F9` | Fastest way to regenerate `R` and binding classes |
| Rebuild project | Build menu → Rebuild Project | same | Use when resources look stale |
| **Find in files** | `Ctrl+Shift+F` | `Cmd+Shift+F` | Searches Java and XML across the project |
| Find class | `Ctrl+N` | `Cmd+O` | Type `MainActivity` |
| Find file | `Ctrl+Shift+N` | `Cmd+Shift+O` | Type `activity_main` |
| Search everywhere | `Shift` `Shift` | `Shift` `Shift` | Classes, files, actions, settings |
| **Logcat** | `Alt+6` (or View → Tool Windows → Logcat) | `Cmd+6` | Filter box: `package:mine`, `tag:MyTag`, `level:error` |
| **Emulator** | Run ▶ → device dropdown | same | Start it before the build, not after |
| Toggle comment | `Ctrl+/` | `Cmd+/` | Works on a selected block |
| Duplicate line | `Ctrl+D` | `Cmd+D` | Fast way to copy a listener |
| Delete line | `Ctrl+Y` | `Cmd+Backspace` | |
| Quick fix / import | `Alt+Enter` | `Opt+Enter` | The fix for a red symbol |
| Optimize imports | `Ctrl+Alt+O` | `Ctrl+Opt+O` | Removes unused imports, sorts the rest |
| Rename | `Shift+F6` | `Shift+F6` | Renames every usage; use it for ids too |
| Extract variable | `Ctrl+Alt+V` | `Cmd+Opt+V` | Pulls a long expression into a local |
| Go to declaration | `Ctrl+B` or `Ctrl+Click` | `Cmd+B` or `Cmd+Click` | Read the real signature instead of guessing |

**Logcat filters that work in the current Logcat window:**

- `package:mine` — only your app (do this first; the emulator is noisy).
- `tag:MainActivity` — one tag.
- `level:error` — errors and above.
- Combine with spaces: `package:mine level:error`.
- Clear with the broom icon before each run, so the crash you are reading is the current one.

## 6. The 10 compile errors most likely in a timed build

Read the **first** error only. `javac` reports one real error and ten consequences.

| # | Error (as shown) | Usual cause | One-line fix |
|---|---|---|---|
| 1 | `cannot find symbol: class R` | The build failed earlier, or the `package` line does not match the folder | **Build → Make Project**; if it persists, fix the `package` declaration |
| 2 | `cannot find symbol: variable main` | The root layout lost `android:id="@+id/main"` | Add `android:id="@+id/main"` to the root, or delete the generated inset block |
| 3 | `package androidx.recyclerview.widget does not exist` | The dependency is missing or not synced | Add `implementation 'androidx.recyclerview:recyclerview:1.3.2'` → **Sync Now** |
| 4 | `incompatible types: possible lossy conversion from double to int` | Assigning a `double` result to an `int` | Cast `(int)` at the assignment, or declare the variable `double` |
| 5 | `Android resource linking failed` + `resource string/foo not found` | XML references a typo or a resource you never created | Create it in `strings.xml` / `colors.xml`, or fix the `@string/...` name |
| 6 | `Manifest merger failed: android:exported needs to be explicitly specified` | An intent-filter component has no `android:exported` | Add `android:exported="false"`; `true` only for the launcher activity |
| 7 | `method does not override or implement a method from a supertype` | Wrong signature, e.g. `void onCreate()` or `onClick()` | Use `protected void onCreate(Bundle savedInstanceState)` / `public void onClick(View v)` |
| 8 | `cannot find symbol: class AlertDialog` or `no suitable constructor` | Wrong package imported | `import androidx.appcompat.app.AlertDialog;` |
| 9 | `duplicate class: com.example.lab.X` | The same class exists in two files, or a dependency is listed twice | Delete the duplicate file or dependency line |
| 10 | `illegal start of expression` / `';' expected` | Unbalanced brace or a half-pasted block | `Ctrl+Alt+L`, find the unmatched brace, paste the complete method |

**If the error is not in the table:**

- `cannot find symbol: method getSupportFragmentManager()` → the class extends `Activity`; change it to `AppCompatActivity`.
- `non-static variable ... cannot be referenced from a static context` → remove `static` from the field, or call it on an instance.
- `variable x might not have been assigned` → initialise the field to `0` / `""`, or assign it in both branches.
- `class X is public, should be declared in a file named X.java` → rename the file or drop `public`.

**Top three runtime crashes (not compile errors):**

| Crash | Cause | Fix |
|---|---|---|
| `NullPointerException` at `findViewById(...).setText(...)` | Wrong id, or `findViewById` before `setContentView` | Call `setContentView` first; check the id exists in **that** layout |
| `Only the original thread that created a view hierarchy can touch its views` | UI update from a worker thread | Wrap it in `runOnUiThread(() -> ...)` or post with `new Handler(Looper.getMainLooper())` |
| `Resources$NotFoundException: String resource ID #0x...` | `setText(someInt)` treats the int as a resource id | `setText(String.valueOf(someInt))` |

## 7. Build hygiene for the last hour

1. One change → one run. Batched changes make the failing change ambiguous.
2. After adding a layout id or a new layout, **Build → Make Project** before trusting a red `R` or binding class.
3. Never edit `local.properties`, the Gradle wrapper, or the root plugin version to "fix" something at 11:30.
4. If the IDE disagrees with reality (red symbols but the app builds), run Gradle from the terminal once, or **File → Invalidate Caches** as a last resort — it costs several minutes.
5. Before submission: **Build → Rebuild Project**, then run the app once from a cold start, then check the APK path in `app/build/outputs/apk/debug/`.


---

<!-- 17-lookup-queries.md -->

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


---

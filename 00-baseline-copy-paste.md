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

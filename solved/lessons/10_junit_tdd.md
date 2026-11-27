# Lesson 10 — JUnit / TDD

**Goal:** run a red unit test, implement the smallest change that makes it green, and
see the same value on the D11 screen.
**Time:** 15–20 minutes.
**You need:** a working app; `SplitCalculator` and `SplitCalculatorTest` are already there.

Files:

- `app/src/main/java/com/example/lab/core/SplitCalculator.java`
- `app/src/test/java/com/example/lab/core/SplitCalculatorTest.java`

## 1. See the red test

From the lab folder:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jre/Contents/Home" \
  ./gradlew :app:testDebugUnitTest
```

Expected: `SplitCalculatorTest.splitIsCorrect FAILED`, because `perPerson` returns `0`.

In Android Studio, you can also right-click `SplitCalculatorTest` → **Run**.

## 2. Read the test

```java
package com.example.lab.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SplitCalculatorTest {
    @Test
    public void splitIsCorrect() {
        assertEquals(27.5, SplitCalculator.perPerson(100, 4, 10), 0.001);
    }
}
```

`assertEquals(expected, actual, delta)` compares doubles with a tolerance. The test
says: bill 100, 4 people, 10% tip → 27.50 per person.

## 3. Make it green

Replace the method body in `SplitCalculator.java`:

```java
public static double perPerson(double bill, int people, double tipPercent) {
    double total = bill * (1 + tipPercent / 100.0);
    return total / people;
}
```

Run the test again. Expected: **BUILD SUCCESSFUL**.

Then open the D11 screen in the app. It should show:

```text
perPerson(100, 4, 10) = 27.5
```

## 4. What just happened

- **Red:** a failing test describes the behavior before the code exists.
- **Green:** the smallest implementation makes it pass.
- **Refactor:** clean up without changing behavior; rerun the test.
- JUnit runs on the JVM, not on the device; it is for deterministic logic.
- Espresso/instrumented tests run on a device/emulator and are for UI behavior; that is
  a different test source set.

## 5. Common errors

| Symptom | Cause |
|---|---|
| `testDebugUnitTest` not found | Wrong task name; use `./gradlew :app:testDebugUnitTest` |
| `assertEquals` fails by a tiny amount | Use a delta (e.g. `0.001`) |
| Test still red | The method still returns `0`, or the app was not rebuilt |
| Screen shows `0.0` | `SplitCalculator` not implemented, or the old APK is installed |
| Gradle fails on Java version | Set Gradle JDK to 11 |

## 6. Your turn

- Add a test for 0 people; decide whether the method should throw or return `0`.
- Add a test for a 0% tip.
- Write the test first for a new `total()` method, then implement it.

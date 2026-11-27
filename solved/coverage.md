# EE5415 Coverage Matrix

This maps every keyword in the official syllabus to a **drill** or a **concept card**.
Drills are runnable code in this lab; cards are written-exam vocabulary you should be
able to explain, not build from scratch in three hours.

The programming test is a **new app topic at tutorial complexity**. Coverage means
every listed pattern has a practice home, not that the paper is known.

## Matrix

| Syllabus keyword | Where it is covered |
|---|---|
| Android history | Card 1 |
| Mobile app markets | Card 2 |
| Design principles | Card 3 |
| Software architecture | Card 4 + D1/D2 structure |
| Software development cycles | Card 5 |
| Software development tools | Card 6 + D0 |
| Programming languages | Card 7 |
| Operating systems for mobile devices | Card 8 |
| Usability | Card 9 |
| Deployment | Card 10 |
| UI overview | D1, D2, D10 |
| Activities | D1, D3 |
| Application lifecycle | D1, D3 + guide §6 |
| Intents | D1 |
| Intent filters | D1 (explicit); Card 17 (implicit/resolution) |
| Broadcasts | D9 |
| Broadcast receivers | D9 |
| Shared Preferences | D3 |
| Files | D10 |
| SQLite DB | D4 |
| Content Provider | Card 12 (client one-liner) |
| Automated testing | D11 |
| Test-Driven Development | D11 + Card 15 |
| Google Maps | Card 13 |
| MapView | Card 13 |
| MapActivity | Card 13 |
| Threads | D6 |
| Services | D9 |
| Status Bar Notifications | D8 |
| Deployment to market | Card 10 |
| Monetization | Card 11 |
| Smartphone/tablet project examples | D10 + Card 16 |
| RecyclerView (course topic) | D2 |
| Fragments (course topic) | D7 |
| Menus (course topic) | D8 |
| Room / ViewModel (course topics) | Card 14 |

## Cards

### Card 1 — Android history

- iPhone 2007; Android 1.0 on the HTC Dream, October 2008.
- Android 2.3 was the last phone-only release; 3.0 added tablets and Fragments.
- 4.4 Dalvik; 5.0 Material Design, ART, API 21 (the lab minimum).
- 7 split-screen; 10 gesture navigation and foldables; API 36 is the current line in
  the course deck.
- Remember: Android is an OS + middleware + key apps, not just the Linux kernel.

### Card 2 — Mobile app markets

- Google Play is the main market; Amazon, apk.hiapk and GitHub are alternatives.
- An APK is signed DEX + resources + native libraries.
- Store rules, privacy declarations and device compatibility are part of release, not
  an afterthought.
- Monetization choices must respect store policy and user consent.

### Card 3 — Design principles

- Make the primary action discoverable; give visible feedback.
- Use touch-sized controls, readable text, and accessible labels.
- Handle rotation, interruption, offline/failure states, and large screens.
- A tablet is not a stretched phone: use the extra width for list-detail or multi-pane.
- Prefer adaptive layouts and resource qualifiers over hard-coded sizes.

### Card 4 — Software architecture

- Separate UI, state/domain logic, and data access: UI → ViewModel → repository → data.
- The **God Activity** absorbs everything, creates merge conflicts, and is hard to test.
- MVP: Presenter pushes updates to the View; View and Model never meet.
- MVVM: the View observes the ViewModel, usually through `LiveData`.
- MVI: unidirectional Intent → Model → State → View; one immutable state object.
- There is no universally best pattern; choose the smallest one the app can carry.

### Card 5 — Software development cycles

- Requirements/user stories → UI/data design → components → tests → release → maintenance.
- Iterate in small increments; test early on the emulator and a real device.
- A “story” is users, problem, solution, impact — not a feature list.
- The process is the bridge from CILO 2 (requirements) and CILO 3 (best practices).

### Card 6 — Software development tools

- Android Studio: editor, SDK/AVD manager, debugger, profiler, Gradle integration.
- Gradle resolves dependencies and builds; the wrapper pins the build version.
- `adb` installs, launches and inspects; the emulator is an AVD.
- R8 shrinks/obfuscates; `dex` produces DEX; signing produces the installable APK.
- The exam uses the installed lab toolchain; do not change SDK/AGP mid-exam.

### Card 7 — Programming languages

- Java and Kotlin are both supported; both compile to JVM bytecode, then DEX, then ART.
- Kotlin adds null safety, lambdas, extension functions and coroutines; Java is the
  course's tutorial baseline.
- XML separates layout from logic; Compose keeps UI and logic in one file.
- Use one language consistently in the exam; the Java snippets in this lab are AndroidX.

### Card 8 — Operating systems for mobile devices

- Stack: Linux kernel → native libraries + ART → Java API framework → system apps.
- The kernel supplies drivers, binder IPC, memory management and power management.
- ART replaced Dalvik: AOT + JIT, DEX execution, install-time optimization.
- Apps run in a sandbox with permissions; components have managed lifecycles.
- Android is AOSP + vendor drivers/HAL/services, not AOSP alone.

### Card 9 — Usability

- Mobile use is interruptible and context-dependent: 60-second lookups vs 60-minute sessions.
- Inputs include touch, gestures, voice, location, motion and network.
- Design for one hand, small screens, glare, motion and intermittent connectivity.
- Feedback must be immediate; destructive actions need confirmation or undo.
- Accessibility is part of usability, not a separate feature.

### Card 10 — Deployment

- Choose a release configuration, sign the artifact, and test the release build.
- Declare permissions and supported devices; prepare store metadata and privacy details.
- APK/App Bundle formats and Play requirements change; use current documentation.
- Release is a software-engineering stage, not “it ran on the emulator”.

### Card 11 — Monetization

- Ads, paid apps and in-app purchases are product and engineering decisions.
- Evaluate user value, privacy/consent, offline/failure behavior and store policy.
- Validate purchases server-side where applicable; protect entitlements.
- Do not let a monetization prompt interrupt the core task.

### Card 12 — ContentProvider

- A controlled URI/CRUD boundary for sharing data across apps/processes.
- Operations: `query`, `insert`, `update`, `delete`; permissions gate access.
- Built-ins include Contacts, CallLog, Media, Settings and Calendar.
- Client side is `ContentResolver.query(uri, ...)`; a provider is an interface, not
  “another name for SQLite”.
- The syllabus names it; a timed build rarely needs a full provider. Know the shape.

### Card 13 — Google Maps

- Syllabus terms: `MapView`, `MapActivity`. Current SDK uses `SupportMapFragment` or
  `MapView` with a `GoogleMap` object.
- Integration needs an API key, enabled services, billing/usage controls and key
  protection.
- The map is lifecycle-aware; wait for readiness before adding markers.
- Keep camera/marker state across recreation; do not assume the map is ready in
  `onCreate`.
- Do not attempt a live Maps integration in the exam unless the key/config is provided.

### Card 14 — Room and ViewModel (course topics)

- Room: `@Entity` table, `@Dao` queries, `@Database` holder; queries are compile-checked.
- Java needs `room-runtime` + `annotationProcessor` with matching versions.
- `ViewModel` survives configuration change, not process death; `LiveData` is
  lifecycle-aware.
- The repository hides remote/Room/mock sources and coordinates caching.
- Use these only if you have practised them; raw SQLite + an Activity is faster under
  exam time pressure.

### Card 15 — Automated testing and TDD

- Red → green → refactor: write a failing behavior test, make the smallest change
  pass, then clean up without changing behavior.
- JUnit for deterministic logic; instrumented/Espresso for device/UI behavior.
- Test requirements (“valid input shows the result”), not implementation details.
- D11 is a red JUnit test; make it green by implementing `SplitCalculator`.

### Card 16 — Smartphone and tablet examples

- Same task model, different layout: phone single-pane, tablet list-detail.
- Use `layout-land`, `layout-sw600dp` or a width-based resource qualifier.
- Keep IDs consistent so the same Java code works across layouts.
- Test rotation and a large-screen emulator; do not hard-code pixel sizes.
- The syllabus expects both phone and tablet project examples.

### Card 17 — Intents and intent filters

- An **explicit** Intent names a component; an **implicit** Intent names an action,
  data and category, and lets Android choose a handler.
- Android resolves implicit intents against the `<intent-filter>`s declared by
  installed components.
- Common actions: `ACTION_VIEW` (open a URL), `ACTION_SEND` (share text),
  `ACTION_DIAL` (open the dialer).
- Extras carry small data; validate missing, malformed or untrusted values.
- Exported components and broad filters are an attack surface; expose only what the
  app needs. D1 drills explicit intents; this card covers the implicit half.

## What is still only a card

Maps, deployment to a market, monetization and the history/design theory are **not**
full build drills. They are written-exam/design vocabulary; a three-hour build test
rarely asks you to implement them from scratch. If the paper names one, use the card
and the guide’s §7, not a fresh integration.

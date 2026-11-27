> **Copied from the private course checkout.** Original path:
> `courses/EE5415_Mobile_Apps/assignments/tutorials/a04_ai_api.md`.
> Paths such as `projects/BMI/...` refer to that checkout and do not exist in this
> repo. The same patterns are reproduced in [`solved/`](../../solved) and in pages
> 07 — Network/JSON and 12 — Architecture.
> **AI note:** this tour describes an AI API call. AI tools are banned in the
> exam; use only the neutral HTTP POST + JSON + MVP pattern in pages 07 and 12.

# Assignment 04 — BMI with AI suggestions (code tour)

**Source status:** reliable. The full project is in
`assignments/assignment_04/60198185_HouManIP_Assignment04/source/BMI/`, and the
requirements are in its `README.md`. The same code also lives in `projects/BMI/`.

**Assignment in one line:** keep the local BMI result, send BMI/age/gender to an
OpenAI-compatible chat API on a background thread, and show the suggestions in the
report screen without blocking or crashing.

Line numbers below refer to the current checkout; method names are the stable reference.

**TL;DR**

- A04 adds AI suggestions through MVP.
- Key code: `ReportPresenter` (executor/detach), `LlmHealthAdvisor` (HTTP/JSON), `ReportActivity` (states/cache).
- The local BMI result must render even if the AI call fails; the key is build config, not source.

**15-minute route:** §3.1 → §3.2 → §3.3 → §3.5. The key section is a checklist.

**How to read:** one idea → one code block → one source line → checkpoint.

## 1. What A04 required

From `assignments/assignment_04/.../README.md`:

- BMI, age and gender go to the LLM; suggestions appear in the report UI.
- The reply language follows the app’s current language.
- One architecture: **MVP** (`ReportContract`, `ReportActivity`, `ReportPresenter`,
  model classes).
- The local BMI category renders immediately; the AI section has its own loading, error
  and retry states.
- The AI answer is cached in `onSaveInstanceState`, so rotation does not send a second
  request.
- Adult results use the Asian cutoffs (23/25); children use BMI-for-age.
- All UI text lives in `values/strings.xml` and `values-zh/strings.xml`.
- The API key is build-time configuration, not source.

## 2. Reference map

**Path key:** all paths start at `courses/EE5415_Mobile_Apps/`; `...` means
`projects/BMI/app/src/main/java/com/example/bmi` or `projects/BMI/app`.

**`ReportContract.java`** — `projects/BMI/.../mvp/ReportContract.java`

- `View`, `Presenter` — lines 10–31 — MVP contract

**`ReportPresenter.java`** — `projects/BMI/.../mvp/ReportPresenter.java`

- `attach`, `detach` — lines 35–58 — lifecycle/orchestration
- `loadAdvice` — lines 67–106 — executor/main handoff

**`ReportActivity.java`** — `projects/BMI/.../ReportActivity.java`

- `onCreate`, `onSaveInstanceState`, `onDestroy` — lines 55–118 — View lifecycle/cache
- `showResult`, `showAi*` — lines 121–256 — rendering/AI states

**`LlmHealthAdvisor.java`** — `projects/BMI/.../data/LlmHealthAdvisor.java`

- `fetchAdvice` — lines 25–76 — HTTPS/status/error
- `buildRequestBody`, `parseContent` — lines 78–109 — JSON request/response

**`PromptBuilder.java`** — `projects/BMI/.../data/PromptBuilder.java`

- `systemPrompt`, `userPrompt` — lines 14–53 — prompts/language

**Supporting data**

- `HealthQuery.java` — lines 1–25 — request data
- `AdvisorException.java` — lines 1–34 — typed failures
- `LlmConfig.java` — lines 1–20 — endpoint/model/timeouts

**Build and tests**

- `projects/BMI/app/build.gradle` — lines 5–30 — key/endpoint/model
- `projects/BMI/app/src/test/java/...` — prompt/presenter/BMI tests
- `projects/BMI/app/src/androidTest/java/.../data/BmiHistoryRepositoryTest.java` — DB behavior

## 3. Guided tour

### 3.1 The MVP contract

`ReportContract` keeps the View dumb and the Presenter Android-free:

```java
interface View {
    void showResult(BmiResult result);
    void showAiLoading();
    void showAiAdvice(String advice);
    void showAiError(AdvisorException.Kind kind);
    void setRetryVisible(boolean visible);
}

interface Presenter {
    void attach(View view, double heightCm, double weightKg, int age, String gender,
                boolean chinese, String cachedAdvice);
    void detach();
    void retry();
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/mvp/ReportContract.java`, lines 10–31.

Why: the Activity renders; the Presenter calculates, builds the request and coordinates
the thread handoff. The model layer does not reference `R.string` or a `Context`.

### 3.2 The Presenter

`attach` calculates immediately, then either shows cached advice or loads it:

```java
BmiResult result = BmiCalculator.calculate(heightCm, weightKg, age, gender);
view.showResult(result);

this.query = new HealthQuery(result.bmi, age, gender,
        result.promptCategoryEn(), result.promptCategoryZh(), chinese);

if (cachedAdvice != null && !cachedAdvice.trim().isEmpty()) {
    view.showAiAdvice(cachedAdvice);
    view.setRetryVisible(false);
} else {
    loadAdvice();
}
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/mvp/ReportPresenter.java`, lines 35–52 (`attach`).

`loadAdvice` is the threading pattern:

```java
background.execute(() -> {
    try {
        String advice = advisor.fetchAdvice(request);
        main.execute(() -> {
            loading = false;
            if (!detached && view != null) {
                view.showAiAdvice(advice);
                view.setRetryVisible(false);
            }
        });
    } catch (AdvisorException error) {
        main.execute(() -> {
            loading = false;
            if (!detached && view != null) {
                view.showAiError(error.getKind());
                view.setRetryVisible(true);
            }
        });
    }
});
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/mvp/ReportPresenter.java`, lines 67–106 (`loadAdvice`).

`detach()` sets `view = null`; the Activity calls it in `onDestroy`. That is how a
rotation cannot deliver the result to a dead Activity.

### 3.3 The HTTP advisor

`LlmHealthAdvisor.fetchAdvice`:

```java
String apiKey = BuildConfig.LLM_API_KEY;
if (apiKey == null || apiKey.trim().isEmpty()) {
    throw new AdvisorException(Kind.MISSING_KEY, "...");
}
...
connection.setRequestMethod("POST");
connection.setRequestProperty("Authorization", "Bearer " + apiKey.trim());
byte[] payload = buildRequestBody(query).toString().getBytes(UTF_8);
...
int code = connection.getResponseCode();
if (code == 401 || code == 403) throw new AdvisorException(Kind.AUTH, ...);
if (code == 429) throw new AdvisorException(Kind.RATE_LIMIT, ...);
if (code < 200 || code >= 300) throw new AdvisorException(Kind.SERVER, ...);
return parseContent(readText(connection.getInputStream()));
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/LlmHealthAdvisor.java`, lines 25–76 (`fetchAdvice`).

The request body is OpenAI-compatible:

```java
body.put("model", LlmConfig.MODEL);
body.put("stream", false);
body.put("temperature", LlmConfig.TEMPERATURE);
body.put("max_tokens", LlmConfig.MAX_TOKENS);
messages.put(new JSONObject().put("role", "system")
        .put("content", PromptBuilder.systemPrompt(query.chinese)));
messages.put(new JSONObject().put("role", "user")
        .put("content", PromptBuilder.userPrompt(query)));
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/LlmHealthAdvisor.java`, lines 78–94 (`buildRequestBody`); response parsing 96–109.

Status codes are mapped to typed failures, so the View can show a localized message
without parsing error strings.

### 3.4 The prompt

`PromptBuilder.systemPrompt` pins the language and the safety rules:

```java
if (chinese) {
    return "你是一个 BMI 计算器应用中的健康助手。"
            + "请根据用户的 BMI、年龄和性别，给出一般性的生活方式、饮食和运动建议。"
            + "规则：1. 用简体中文回答。2. 给出 3 到 5 条简短建议..."
            + "5. 不要诊断疾病，也不要推荐药物。";
}
return "You are a friendly health assistant inside a BMI calculator app. "
        + "Give general lifestyle, diet and activity suggestions..."
        + "5. Never diagnose a condition or recommend medicine.";
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/data/PromptBuilder.java`, lines 14–36 (`systemPrompt`) and 38–53 (`userPrompt`).

`userPrompt` includes BMI, age, gender and the category. The category matters: the model
should not apply adult cutoffs to a child. The final `BmiResult` supplies both English
and Chinese category labels.

### 3.5 The Activity

`ReportActivity` renders the local result before the AI call:

```java
presenter.attach(this, heightCm, weightKg, age,
        extras.getString("gender"), isChinese(), cachedAdvice);
```

**Reference:** `projects/BMI/app/src/main/java/com/example/bmi/ReportActivity.java`, lines 96–97 (`attach`), 100–107 (`onSaveInstanceState`), 109–118 (`onDestroy`), 193–256 (AI rendering/retry).

The AI section has four states: loading (`showAiLoading`), advice (`showAiAdvice`),
error (`showAiError`) and retry (`setRetryVisible`). `onSaveInstanceState` stores
`adviceText`; `onCreate` passes it back as `cachedAdvice`, so rotation does not re-send
the request. The local BMI result is never hidden by a network failure.

### 3.6 The key

`app/build.gradle` reads `LLM_API_KEY` from `local.properties` and writes it into
`BuildConfig`; the key is not committed. The README says an APK built with a key exposes
it to anyone with the file. Without a key, the app still shows the local BMI result and a
localized “no API key” message in the AI section.

Never copy the key into a tutorial, a screenshot, or an exam project.

**Reference:** `projects/BMI/app/build.gradle`, lines 5–30 (key, endpoint, model);
`local.properties` is local and gitignored.

**Tests:** `projects/BMI/app/src/test/java/com/example/bmi/data/PromptBuilderTest.java`,
`.../mvp/ReportPresenterTest.java`, `.../data/BmiCalculatorTest.java`, and
`app/src/androidTest/java/com/example/bmi/data/BmiHistoryRepositoryTest.java`.

## 4. Checkpoint

- With no key: local BMI result appears; AI section shows a missing-key message.
- With a valid key: AI suggestions appear after loading; retry works after a forced
  failure (airplane mode or a bad endpoint).
- Rotate **after** the advice arrives: no second request; the cached advice is passed back.
  Rotate while the request is still loading: a new request can start, because the loading
  state itself is not cached.
- Leave the screen while loading: no crash after `detach`.
- Switch the app language: UI and reply language follow it.
- Run the unit tests: prompt language, presenter success/error/retry/cached paths.

## 5. Common errors

| Symptom | Cause |
|---|---|
| `MISSING_KEY` | No `LLM_API_KEY` in `local.properties`, or no rebuild after adding it |
| 401/403 | Wrong/expired key |
| 429 | Rate limit; back off and retry |
| Network error | No emulator network, wrong endpoint, cleartext HTTP |
| Parse error | Endpoint is not OpenAI-compatible or returns an unexpected shape |
| Duplicate request on rotation | Cache not passed back through `onSaveInstanceState` |
| Crash after leaving | Presenter not detached, or a callback touches a dead View |
| AI section hides BMI | Rendering the AI state before `showResult` |

## 6. Exam transfer

Reuse:

- the executor + main-thread handoff
- HTTP status → typed error mapping
- a Presenter/View seam for testability
- cache the result in `onSaveInstanceState` when a request is expensive
- immediate local render, then asynchronous enrichment

Do not copy:

- the API key, `LlmHealthAdvisor` or the AI feature into the exam; the exam bans AI code
  generation and the paper is not the BMI app
- `android.support.*` imports
- the full MVP scaffold if a smaller Activity is enough under time pressure

## 7. Source gaps

- `projects/BMI` is the final A05 app; the A04 folder is the reliable A04 snapshot.
- The exact Canvas brief is not in the repo; the requirements above come from the A04
  README, which is the student’s own summary.
- The API provider/key is environment-specific; do not assume the endpoint works in the
  lab.

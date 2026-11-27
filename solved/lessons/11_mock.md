# Lesson 11 — Timed mock

**Goal:** build a new app from scratch under exam-like time, without AI and without
copying the lab.
**Time:** 60–90 minutes for the mini-mock; 2.5–3 hours for a full mock.
**You need:** a new empty project; do **not** reuse the lab.

## 1. Rules

- New project, Empty Views Activity, Java.
- No AI, no USB, no lab starter code.
- Allowed: the guide, your own previous submissions, Google/API docs.
- Keep a running build; submit something that launches.

## 2. Prompt: Plant Watering Log

Build:

1. A form to add a plant: **name**, **last watered date** (text is fine), **water every N days**.
2. Validate empty/non-numeric fields; the interval must be positive.
3. A list of plants showing name, last watered, and whether it is due today.
4. Persist the plants so they survive closing the app.
5. A **Water now** action that updates the last-watered date and saves it.
6. Back/navigation must not lose the current screen’s data.

Choose one extra requirement the lab did not drill:

- return the edited plant from a second screen with a result, or
- store the plants in a file instead of SQLite.

## 3. Clock

| Minutes | Do |
|---|---|
| 0–10 | Create the project, run the generated app |
| 10–20 | Read the requirements; write the screen/data checklist |
| 20–40 | Build the form and validation; run |
| 40–65 | Build the list; run |
| 65–80 | Add persistence and Water now; run |
| 80–90 | Test empty/invalid input, rotation, restart; submit |

A full 2.5–3 hour mock adds a second screen, a detail view, and a polished empty state.

## 4. Self-check

- [ ] App launches from a cold start.
- [ ] Empty/invalid input shows a message, no crash.
- [ ] Adding a plant updates the list.
- [ ] Water now updates the date and survives restart.
- [ ] Rotation does not lose the form.
- [ ] Back does not crash or duplicate screens.
- [ ] Source is your own; you can explain every class.
- [ ] Submission artifact is in the required format.

## 5. After the mock

- Compare against the lab’s D1–D4 patterns; note which step cost the most time.
- Fix only the top three failures; do not add features.
- Re-run the mock checklist the next day if time allows.

This is a rehearsal, not a prediction of the paper. The guide’s §9 has longer mock
prompts; §10 has the exam-day script.

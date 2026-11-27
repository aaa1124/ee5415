# assignments/ — code tours of A02–A05

## Start with the exam cards

Four condensed cards, one per assignment, written for use during the exam. Each is one
page: the flow in 60 seconds, a "find it fast" anchor list, the code, the checklist.
They link to the full tours below for line-level detail.

| Card | Use it when the paper says |
|---|---|
| [A02 — two screens](tutorials/exam/a02_bmi_exam.md) | form, calculation, second screen |
| [A03 — branch and table](tutorials/exam/a03_enhanced_bmi_exam.md) | dropdown, age bracket, lookup table, state across rotation |
| [A04 — API](tutorials/exam/a04_ai_api_exam.md) | "call an API", "fetch JSON", "do not freeze the screen" |
| [A05 — storage](tutorials/exam/a05_storage_exam.md) | "remember", "history", "a list that survives restart" |

## Full code tours

These are the coursework code tours, copied from the private course checkout where the
original Android projects live. They explain **how each assignment was built** — file by
file, with line references and checkpoints.

**Read them for the shape of a feature; copy code from the numbered pages or from
[`solved/`](../solved), not from here.** The tours reference paths such as
`projects/BMI/app/src/...` that do not exist in this repository.

| Tour | Assignment | Patterns it shows | Copy-paste page |
|---|---|---|---|
| [a02_bmi.md](tutorials/a02_bmi.md) | Two-screen BMI | form, validation, Intent extras, guard, category | [03](../03-activity-intent-navigation.md), [15](../15-walkthroughs.md) |
| [a03_enhanced_bmi.md](tutorials/a03_enhanced_bmi.md) | Enhanced BMI | age/gender branch, adult vs child table, preferences, warning dialog | [02](../02-ui-layouts-widgets.md), [05](../05-storage-sqlite-preferences-files.md), [08](../08-dialogs-menus-notification.md) |
| [a04_ai_api.md](tutorials/a04_ai_api.md) | BMI + AI suggestions | MVP contract/presenter, HTTP POST with JSON body, response parsing, retry | [07](../07-network-http-json.md), [12](../12-architecture.md) |
| [a05_storage.md](tutorials/a05_storage.md) | BMI + storage | preferences, SQLite schema/upsert/date query, DB off the UI thread, history list | [04](../04-recyclerview-list.md), [05](../05-storage-sqlite-preferences-files.md), [06](../06-threading-handler-executor.md) |

## Two warnings

1. **A02–A05 are not the exam.** The paper is a *new topic* at the same complexity. Use
   these tours to recognise the pattern the paper is asking for, not to find the answer.
2. **A04 calls an AI API.** AI tools are banned in the exam. The usable part is the
   neutral pattern: build a JSON body, POST it on a background thread, parse the
   response, render a failure state. Pages 07 and 12 contain it without the AI framing.

## Why they are included

The exam permits your own previous Canvas submissions as a code reference. These tours
are the map to that code: if the paper asks for "a stored history with a list", the A05
tour and page 05 describe the same structure you already built.

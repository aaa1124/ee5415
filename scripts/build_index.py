#!/usr/bin/env python3
"""Generate FIND.md and ALL.md from the numbered pages.

Run from the repo root:  python3 scripts/build_index.py
"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PAGES = sorted(
    p for p in ROOT.glob("*.md")
    if p.name not in {"README.md", "FIND.md", "ALL.md"} and re.match(r"^\d\d-", p.name)
)

# Synonyms a reader may type but that do not appear as headings.
ALIASES = {
    "list": "04-recyclerview-list.md",
    "adapter": "04-recyclerview-list.md",
    "row": "04-recyclerview-list.md",
    "recycler": "04-recyclerview-list.md",
    "blank list": "04-recyclerview-list.md",
    "dropdown": "02-ui-layouts-widgets.md",
    "spinner": "02-ui-layouts-widgets.md",
    "save": "05-storage-sqlite-preferences-files.md",
    "persist": "05-storage-sqlite-preferences-files.md",
    "prefs": "05-storage-sqlite-preferences-files.md",
    "sqlite": "05-storage-sqlite-preferences-files.md",
    "room": "05-storage-sqlite-preferences-files.md",
    "file": "05-storage-sqlite-preferences-files.md",
    "thread": "06-threading-handler-executor.md",
    "background": "06-threading-handler-executor.md",
    "executor": "06-threading-handler-executor.md",
    "json": "07-network-http-json.md",
    "http": "07-network-http-json.md",
    "network": "07-network-http-json.md",
    "api": "07-network-http-json.md",
    "dialog": "08-dialogs-menus-notification.md",
    "menu": "08-dialogs-menus-notification.md",
    "notification": "08-dialogs-menus-notification.md",
    "drawer": "08-dialogs-menus-notification.md",
    "fragment": "09-fragments.md",
    "service": "10-services-broadcast.md",
    "receiver": "10-services-broadcast.md",
    "rotation": "11-lifecycle-state.md",
    "rotate": "11-lifecycle-state.md",
    "lifecycle": "11-lifecycle-state.md",
    "state": "11-lifecycle-state.md",
    "mvp": "12-architecture.md",
    "mvvm": "12-architecture.md",
    "viewmodel": "12-architecture.md",
    "livedata": "12-architecture.md",
    "error": "13-errors-debugging.md",
    "crash": "13-errors-debugging.md",
    "exception": "13-errors-debugging.md",
    "logcat": "13-errors-debugging.md",
    "intent": "03-activity-intent-navigation.md",
    "extra": "03-activity-intent-navigation.md",
    "second screen": "03-activity-intent-navigation.md",
    "navigation": "03-activity-intent-navigation.md",
    "validation": "02-ui-layouts-widgets.md",
    "toast": "02-ui-layouts-widgets.md",
    "input": "02-ui-layouts-widgets.md",
    "layout": "02-ui-layouts-widgets.md",
    "widget": "02-ui-layouts-widgets.md",
    "imports": "16-imports-api-shortcuts.md",
    "shortcut": "16-imports-api-shortcuts.md",
    "gradle": "01-setup-gradle-manifest.md",
    "manifest": "01-setup-gradle-manifest.md",
    "setup": "01-setup-gradle-manifest.md",
    "project": "01-setup-gradle-manifest.md",
    "binding": "01-setup-gradle-manifest.md",
    "lookup": "17-lookup-queries.md",
    "google": "17-lookup-queries.md",
    "maps": "17-lookup-queries.md",
    "assignment": "assignments/README.md",
    "a02": "assignments/tutorials/a02_bmi.md",
    "a03": "assignments/tutorials/a03_enhanced_bmi.md",
    "a04": "assignments/tutorials/a04_ai_api.md",
    "a05": "assignments/tutorials/a05_storage.md",
    "bmi": "assignments/tutorials/a02_bmi.md",
    "exam card": "assignments/README.md",
}

def slug(text: str) -> str:
    text = text.strip().lower()
    text = re.sub(r"[^\w\- ]", "", text)
    return text.replace(" ", "-")

def headings(path: Path):
    out = []
    for line in path.read_text(encoding="utf-8").splitlines():
        m = re.match(r"^(#{1,3})\s+(.*)$", line)
        if m:
            out.append((len(m.group(1)), m.group(2).strip()))
    return out

def title(path: Path) -> str:
    for level, text in headings(path):
        if level == 1:
            return text
    return path.stem

def main():
    lines = [
        "# FIND — keyword index",
        "",
        "Press `Ctrl+F` on this page, type the word, click the link. Each entry points at a",
        "heading inside a page; the page then has the full listing.",
        "",
        "## Symptoms",
        "",
        "| You see | Go to |",
        "|---|---|",
        "| Blank list / no rows | [04 — RecyclerView](04-recyclerview-list.md) |",
        "| Text gone after rotation | [11 — Lifecycle](11-lifecycle-state.md) |",
        "| Crash on launch | [13 — Errors](13-errors-debugging.md) |",
        "| `Cannot resolve symbol R` | [13 — Errors](13-errors-debugging.md) |",
        "| Data gone after closing the app | [05 — Storage](05-storage-sqlite-preferences-files.md) |",
        "| `NetworkOnMainThreadException` | [06 — Threads](06-threading-handler-executor.md) |",
        "| Nothing appears after notify() | [08 — Notification](08-dialogs-menus-notification.md) |",
        "| App freezes while loading | [06 — Threads](06-threading-handler-executor.md) |",
        "",
        "## Quick aliases",
        "",
        "| Type | Page |",
        "|---|---|",
    ]
    for alias, page in sorted(ALIASES.items()):
        lines.append(f"| {alias} | [{page[:-3]}]({page}) |")

    lines += [
        "",
        "## Coursework tours",
        "",
        "| Card (start here) | Full tour | Covers |",
        "|---|---|---|",
        "| [A02 exam card](assignments/tutorials/exam/a02_bmi_exam.md) | [A02](assignments/tutorials/a02_bmi.md) | Two screens, extras, validation |",
        "| [A03 exam card](assignments/tutorials/exam/a03_enhanced_bmi_exam.md) | [A03](assignments/tutorials/a03_enhanced_bmi.md) | Dropdown, age branch, table, prefs |",
        "| [A04 exam card](assignments/tutorials/exam/a04_ai_api_exam.md) | [A04](assignments/tutorials/a04_ai_api.md) | MVP, HTTP POST, JSON, retry (**AI part banned in the exam**) |",
        "| [A05 exam card](assignments/tutorials/exam/a05_storage_exam.md) | [A05](assignments/tutorials/a05_storage.md) | SQLite upsert, date query, history list |",
        "",
    ]

    lines += ["", "## Every heading", ""]
    for page in PAGES:
        lines.append(f"### [{title(page)}]({page.name})")
        lines.append("")
        for level, text in headings(page):
            if level == 1:
                continue
            anchor = slug(text)
            lines.append(f"- [{text}]({page.name}#{anchor})")
        lines.append("")

    (ROOT / "FIND.md").write_text("\n".join(lines), encoding="utf-8")

    all_lines = ["# ALL — every page in one file", ""]
    for page in PAGES:
        all_lines.append(f"<!-- {page.name} -->")
        all_lines.append("")
        all_lines.append(page.read_text(encoding="utf-8"))
        all_lines.append("")
        all_lines.append("---")
        all_lines.append("")
    (ROOT / "ALL.md").write_text("\n".join(all_lines), encoding="utf-8")

    print(f"pages: {len(PAGES)}")
    print(f"FIND.md: {len(lines)} lines")
    print(f"ALL.md written")

if __name__ == "__main__":
    main()

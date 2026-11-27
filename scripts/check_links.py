#!/usr/bin/env python3
"""Check that every relative Markdown link points at a file that exists."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LINK = re.compile(r"\[[^\]]*\]\(([^)#]+)(?:#[^)]*)?\)")

missing = []
for page in sorted(ROOT.rglob("*.md")):
    text = page.read_text(encoding="utf-8")
    for target in LINK.findall(text):
        if target.startswith(("http://", "https://", "mailto:")):
            continue
        path = (page.parent / target).resolve()
        if not path.exists():
            missing.append((page.name, target))

if missing:
    for page, target in missing:
        print(f"MISSING {page} -> {target}")
    sys.exit(1)
print(f"all links resolve in {len(list(ROOT.rglob('*.md')))} pages")

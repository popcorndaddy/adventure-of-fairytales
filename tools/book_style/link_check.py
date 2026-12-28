"""Checks one book in the shared style before it ships: every $(l:...) link, recipe id and item or block id resolves,
every entry's category exists, no category is empty, and the book has no more tabs than the screen can show.

    python3 tools/book_style/link_check.py <book en_us dir> <mod res dir> <namespace>
    python3 tools/book_style/link_check.py mysticalbees-mod/res/assets/mysticalbees/patchouli_books/field_guide/en_us mysticalbees-mod/res mysticalbees

Ids of other mods aren't checked (their jars aren't in the repo). Exit code 1 when anything is wrong.
"""
import glob
import json
import os
import re
import sys

MAX_TABS = 18   # BookScreen.tabCount(): nine slips down the right edge, nine down the left

book, res, ns = sys.argv[1:4]
entries = {os.path.relpath(p, f"{book}/entries")[:-5]: json.load(open(p))
           for p in glob.glob(f"{book}/entries/**/*.json", recursive=True)}
cats = {os.path.basename(p)[:-5] for p in glob.glob(f"{book}/categories/*.json")}
names = set()
for lang in glob.glob(f"{res}/assets/{ns}/lang/en_us.json"):
    names |= {k.split(".", 2)[2].split(".")[0] for k in json.load(open(lang)) if k.startswith((f"item.{ns}.", f"block.{ns}."))}
names |= {os.path.basename(p)[:-5] for p in glob.glob(f"{res}/assets/{ns}/models/item/*.json")}
recipes = {f"{ns}:" + os.path.relpath(p, f"{res}/data/{ns}/recipes")[:-5]
           for p in glob.glob(f"{res}/data/{ns}/recipes/**/*.json", recursive=True)}
paths = {r.split(":", 1)[1] for r in recipes}
bad = []
for name, e in entries.items():
    if e.get("category", "").split(":")[-1] not in cats:
        bad.append((name, "no such category", e.get("category")))
    body = json.dumps({k: v for k, v in e.items() if k != "category"})
    for link in re.findall(rf"\$\(l:{ns}:([a-z0-9_/]+)", body):
        if link not in entries:
            bad.append((name, "link to a missing entry", link))
    for p in e.get("pages", []):
        for k in ("recipe", "recipe2"):
            if isinstance(p.get(k), str) and p[k].startswith(ns + ":") and p[k] not in recipes:
                bad.append((name, "missing recipe", p[k]))
    for i in re.findall(rf'"{ns}:([a-z0-9_/]+)', body):
        if "/" in i:   # a recipe, advancement or texture path, not an item
            continue
        if i not in names and not any(i in r for r in paths) and i not in cats:
            bad.append((name, "unknown id", i))
for c in sorted(cats):
    if not any(e.get("category", "").endswith(":" + c) for e in entries.values()):
        bad.append((c, "empty category", ""))
if len(cats) > MAX_TABS:
    bad.append(("book", f"{len(cats)} categories, but the screen shows {MAX_TABS} tabs", ""))
for b in bad:
    print(*b)
print(f"{len(entries)} entries, {len(cats)} categories, {len(bad)} problems")
sys.exit(1 if bad else 0)

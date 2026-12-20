"""Copies the shared book engine (books-lib/src/com/aof/books) into each mod that ships a book, under that mod's own
package, so each mod builds and runs on its own (Mystical Bees doesn't need AOF: Buddies and Bosses, and two copies
in two packages never clash). Edit the files in books-lib, then run this:

    python3 tools/book_style/sync_lib.py          # write the copies
    python3 tools/book_style/sync_lib.py --check  # fail if a copy is out of date
"""
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
LIB = REPO / "books-lib/src/com/aof/books"
TARGETS = {
    "com.aof.buddies.books": REPO / "buddies-mod/src/com/aof/buddies/books",
    "com.aof.mysticalbees.books": REPO / "mysticalbees-mod/src/com/aof/mysticalbees/books",
    "com.aof.industry.books": REPO / "industry-mod/src/com/aof/industry/books",
}
NOTE = "// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.\n"


def copies():
    for pkg, out in TARGETS.items():
        for f in sorted(LIB.glob("*.java")):
            text = f.read_text().replace("package com.aof.books;", "package %s;" % pkg, 1)
            text = text.replace("com.aof.books.", pkg + ".")
            yield out / f.name, NOTE + text


def main():
    check = "--check" in sys.argv
    stale = []
    for path, text in copies():
        if check:
            if not path.exists() or path.read_text() != text:
                stale.append(path)
            continue
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text)
    for pkg, out in TARGETS.items():                      # a file removed from the lib goes from the copies too
        wanted = {f.name for f in LIB.glob("*.java")}
        for old in out.glob("*.java"):
            if old.name not in wanted:
                stale.append(old) if check else old.unlink()
    if check:
        if stale:
            sys.exit("out of date: " + ", ".join(str(p.relative_to(REPO)) for p in stale))
        print("book engine copies are up to date")
    else:
        print("copied", len(list(LIB.glob("*.java"))), "files into", ", ".join(TARGETS))


if __name__ == "__main__":
    main()

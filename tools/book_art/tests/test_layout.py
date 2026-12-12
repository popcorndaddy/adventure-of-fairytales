from pathlib import Path
import re
from tools.book_art import layout, fontkit

ROOT = Path(__file__).resolve().parents[3] / "overrides/patchouli_books/adventure_book"

def texts(runs):
    return "".join(r.text for r in runs)

def test_parse_tokens():
    runs = layout.parse("a$(br2)$(l)b$()$(l:world/x)c$(/l)$(o)d$()")
    assert texts(runs) == "a\n\nbcd"
    b = [r for r in runs if r.text == "b"][0]
    assert "bold" in b.style
    c = [r for r in runs if r.text == "c"][0]
    assert c.link == "world/x"
    d = [r for r in runs if r.text == "d"][0]
    assert "italic" in d.style and d.link is None

def test_list_item_starts_new_line_with_bullet():
    runs = layout.parse("x$(li)one$(li)two")
    assert texts(runs) == "x\n• one\n• two"

def test_unknown_markup_falls_back():
    p = layout.Parser()
    assert texts(p.parse("x$(foo)y")) == "x$(foo)y"
    assert texts(p.parse("x$(y")) == "x$(y"
    assert len(p.warnings) == 2

def test_wrap_splits_overlong_word():
    lines = layout.wrap(layout.parse("Supercalifragilisticexpialidocious" * 3), 118, "body")
    assert len(lines) > 1
    for line in lines:
        assert sum(fontkit.measure(r.text, "body") for r in line) <= 118

def _words(s):
    s = re.sub(r"\$\([^)]*\)", " ", s)
    return s.split()

def test_paginate_all_real_entries_loses_no_words():
    book = layout.load_book(ROOT)
    assert len(book.entries) == 102
    for eid, entry in book.entries.items():
        want = [w for p in entry["pages"] for w in _words(p.get("text", ""))]
        pages = layout.paginate(entry, role=layout.role_for(eid))
        got = [w for pg in pages for line in pg.lines for w in "".join(r.text for r in line).replace("•", " ").replace("-​", "").split()]
        assert "".join(got) == "".join(want), eid

def test_pages_never_overflow():
    book = layout.load_book(ROOT)
    for eid, entry in book.entries.items():
        for pg in layout.paginate(entry, role=layout.role_for(eid)):
            assert len(pg.lines) <= pg.capacity, eid

def test_page_kinds_cover_book():
    book = layout.load_book(ROOT)
    kinds = {pg.kind for e in book.entries.values() for pg in layout.paginate(e)}
    assert kinds <= {"text", "spotlight", "crafting", "mixer"}

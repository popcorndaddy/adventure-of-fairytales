"""Reads the Adventure Book's Patchouli files and lays them out: markup -> runs -> lines -> pages.

These rules are the reference for the in-game Java screen (Phase 2), so they are kept small and exact.
"""
from __future__ import annotations

import json
import re
from dataclasses import dataclass, field
from pathlib import Path

from . import fontkit

TEXT_W = 118          # GUI px per page text box
LINES = 15            # lines per full text page (10 px each)
ART_LINES = 7         # lines an item/recipe box takes at the top of its page
TITLE_LINES = 2       # an entry's first page opens with its title
HYPHEN = "-​"    # marks a word we split ourselves


@dataclass
class Run:
    text: str
    style: frozenset = frozenset()
    link: str | None = None


@dataclass
class Page:
    kind: str
    lines: list
    data: dict = field(default_factory=dict)
    capacity: int = LINES


class Parser:
    TOKEN = re.compile(r"\$\(([^()$]*)\)")

    def __init__(self):
        self.warnings: list[str] = []

    def parse(self, text: str) -> list[Run]:
        runs: list[Run] = []
        style: set[str] = set()
        link = None
        pos = 0

        def emit(s):
            if s:
                runs.append(Run(s, frozenset(style), link))

        for m in self.TOKEN.finditer(text):
            emit(text[pos:m.start()])
            tok = m.group(1)
            pos = m.end()
            if tok == "br":
                emit("\n")
            elif tok == "br2":
                emit("\n\n")
            elif tok == "li":
                if runs and not runs[-1].text.endswith("\n"):
                    emit("\n")
                emit("• ")
            elif tok == "l":
                style.add("bold")
            elif tok == "o":
                style.add("italic")
            elif tok.startswith("l:"):
                link = tok[2:]
            elif tok == "/l":
                link = None
            elif tok == "":
                style.clear()
                link = None
            elif re.fullmatch(r"#[0-9a-fA-F]{6}", tok):
                style = {s for s in style if not s.startswith("#")} | {tok}
            else:
                self.warnings.append(f"unknown markup $({tok})")
                emit(m.group(0))
        tail = text[pos:]
        if "$(" in tail:
            self.warnings.append("unclosed markup")
        emit(tail)
        return runs


def parse(text: str) -> list[Run]:
    return Parser().parse(text)


def _pieces(runs):
    """Split runs into (word-or-space-or-newline, run) pieces."""
    for r in runs:
        for part in re.split(r"(\n| +)", r.text):
            if part:
                yield Run(part, r.style, r.link)


def _split_word(w: Run, width: int, role: str) -> list[Run]:
    out, cur = [], ""
    for ch in w.text:
        if fontkit.measure(cur + ch + HYPHEN, role) > width and cur:
            out.append(Run(cur + HYPHEN, w.style, w.link))
            cur = ""
        cur += ch
    out.append(Run(cur, w.style, w.link))
    return out


def wrap(runs: list[Run], width: int = TEXT_W, role: str = "body") -> list[list[Run]]:
    lines: list[list[Run]] = [[]]
    used = 0
    for p in _pieces(runs):
        if p.text == "\n":
            lines.append([])
            used = 0
            continue
        if p.text.isspace():
            if lines[-1]:
                lines[-1].append(p)
                used += fontkit.measure(p.text, role)
            continue
        w = fontkit.measure(p.text, role)
        parts = [p] if w <= width else _split_word(p, width, role)
        for part in parts:
            pw = fontkit.measure(part.text, role)
            if used + pw > width and lines[-1]:
                while lines[-1] and lines[-1][-1].text.isspace():
                    lines[-1].pop()
                lines.append([])
                used = 0
            lines[-1].append(part)
            used += pw
    for ln in lines:
        while ln and ln[-1].text.isspace():
            ln.pop()
    return lines


_KIND = {"patchouli:text": "text", "patchouli:spotlight": "spotlight",
         "patchouli:crafting": "crafting", "patchouli:fairytale_mixer": "mixer"}


def role_for(entry_id: str) -> str:
    return "hand" if entry_id.split("/")[0] in ("notes", "chronicle") else "body"


def paginate(entry: dict, width: int = TEXT_W, lines_per_page: int = LINES, role: str = "body") -> list[Page]:
    pages: list[Page] = []
    for i, raw in enumerate(entry["pages"]):
        kind = _KIND.get(raw.get("type"), "text")
        cap = lines_per_page - (TITLE_LINES if i == 0 else 0) - (ART_LINES if kind != "text" else 0)
        lines = wrap(parse(raw.get("text", "")), width, role)
        data = {k: v for k, v in raw.items() if k not in ("type", "text")}
        first = True
        while first or lines:
            chunk, lines = lines[:cap], lines[cap:]
            pages.append(Page(kind if first else "text", chunk, data if first else {}, cap))
            first = False
            cap = lines_per_page
            while lines and not lines[0]:      # don't open a continuation page on a blank line
                lines = lines[1:]
    return pages


@dataclass
class Book:
    meta: dict
    categories: list[dict]
    entries: dict[str, dict]


def load_book(root: Path) -> Book:
    root = Path(root)
    meta = json.loads((root / "book.json").read_text(encoding="utf-8"))
    lang = root / "en_us"
    cats = []
    for f in sorted((lang / "categories").glob("*.json")):
        c = json.loads(f.read_text(encoding="utf-8"))
        c["id"] = f.stem
        cats.append(c)
    cats.sort(key=lambda c: c.get("sortnum", 0))
    entries = {}
    for f in sorted((lang / "entries").glob("*/*.json")):
        entries[f"{f.parent.name}/{f.stem}"] = json.loads(f.read_text(encoding="utf-8"))
    return Book(meta, cats, entries)

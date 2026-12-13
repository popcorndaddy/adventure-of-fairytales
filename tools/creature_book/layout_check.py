"""Book of Creatures layout check, with Minecraft's own glyph widths (vanilla ascii.png and the book's hand lettering).
Mirrors BookOfCreaturesScreen.layout(): one spread per entry, the left page's facts under the picture, the right page's
description and facts in order, whole items only while they fit. Reports, per page, what shows and what is left out,
and any heading or name too wide for its space.
    sh tools/creature_check.sh --pages > /tmp/pages.json
    python3 tools/creature_book/layout_check.py /tmp/pages.json [VANILLA_ASSETS_DIR]"""
import json, sys
from pathlib import Path
from PIL import Image

REPO = Path(__file__).resolve().parents[2]
VAN = Path(sys.argv[2] if len(sys.argv) > 2 else "/tmp/mcassets/assets/minecraft")
OURS = REPO / "buddies-mod/res/assets/aof_buddies"

# BookArt / BookOfCreaturesScreen constants
TEXT_LEFT = (18, 14, 120, 150)
W = TEXT_LEFT[2] - TEXT_LEFT[0]
LINE, GAP = 9, 4
TOP = TEXT_LEFT[1]
BOTTOM = TEXT_LEFT[3] - 6
LEFT_FACTS = ["Danger", "Active", "Found in", "Loves", "Lives"]


def bitmap_widths(png, rows, height=8):
    im = Image.open(png).convert("RGBA")
    cw, ch = im.width // len(rows[0]), im.height // len(rows)
    scale = height / ch
    out = {}
    for r, row in enumerate(rows):
        for c, chr_ in enumerate(row):
            if chr_ == "\0": continue
            w = 0
            for x in range(cw - 1, -1, -1):
                if any(im.getpixel((c * cw + x, r * ch + y))[3] > 0 for y in range(ch)): w = x + 1; break
            out[chr_] = int(0.5 + w * scale) + 1
    out[" "] = 4
    return out


def vanilla():
    d = json.load(open(VAN / "font/include/default.json"))
    for p in d["providers"]:
        if p.get("type") == "bitmap" and p["file"].endswith("ascii.png"):
            return bitmap_widths(VAN / "textures/font/ascii.png", p["chars"], p.get("height", 8))
    raise SystemExit("no ascii provider")


def hand():
    d = json.load(open(OURS / "font/book_hand.json"))
    p = next(p for p in d["providers"] if p.get("type") == "bitmap")
    return bitmap_widths(OURS / "textures/font/book_hand.png", p["chars"], p.get("height", 8))


BODY, HAND = vanilla(), hand()
def width(s, f=BODY): return sum(f.get(ch, f.get("?", 6)) for ch in s)


def split(s, w=W):
    """Minecraft's line splitting: at spaces, a word wider than the line is cut."""
    lines, cur = [], ""
    for word in s.split(" "):
        cand = word if not cur else cur + " " + word
        if width(cand) <= w: cur = cand; continue
        if cur: lines.append(cur)
        while width(word) > w:
            k = len(word)
            while k > 1 and width(word[:k]) > w: k -= 1
            lines.append(word[:k]); word = word[k:]
        cur = word
    if cur: lines.append(cur)
    return lines


def box_start(level, box):
    if level == "COMPANION": return TOP + 18 + 11 + 59 if box == 0 else TOP + 18 + 16 * 3 + 2
    if level == "GLIMPSED": return TOP + 18 + 70 if box == 0 else TOP
    return TOP + 18 + 62 if box == 0 else TOP


def fill(items, y0, gap):
    shown, dropped, y = [], [], y0
    for name, lines in items:
        h = (gap if shown else 0) + LINE * len(lines)
        if y + h > BOTTOM: dropped.append(name); continue
        shown.append((name, lines)); y += h
    return shown, dropped, y


def check(entry):
    pg, lv = entry["page"], entry["level"]
    facts = dict((k, v) for k, v in pg["facts"])
    left, right = [], []
    if lv == "COMPANION":
        left = [(k, split(f"{k}: {v}")) for k, v in pg["facts"]]
        right = [(f"para{i}", split(p)) for i, p in enumerate(pg["paragraphs"])]
    else:
        for k in LEFT_FACTS:
            if k in facts: left.append((k, split(f"{k}: {facts.pop(k)}")))
        right = [("description" if i == 0 else f"para{i}", split(p)) for i, p in enumerate(pg["paragraphs"])]
        right += [(k, split(f"{k}: {v}")) for k, v in facts.items()]
    l = fill(left, box_start(lv, 0), 0)
    r = fill(right, box_start(lv, 1), GAP)
    title_ok = width(pg["title"], HAND) <= W or width(pg["title"]) <= W
    return l, r, title_ok


def main():
    pages = json.load(open(sys.argv[1]))
    worst = 0
    for e in pages:
        (ls, ld, ly), (rs, rd, ry), tok = check(e)
        flag = []
        if ld: flag.append("LEFT leaves out " + ", ".join(ld))
        if rd: flag.append("RIGHT leaves out " + ", ".join(rd))
        if not tok: flag.append("TITLE cut")
        if any(k == "description" for k in rd): flag.append("NO DESCRIPTION"); worst = 2
        print(f"{e['id'].split(':')[1]:15s} {e['level']:10s} left {ly - box_start(e['level'], 0):3d}/{BOTTOM - box_start(e['level'], 0)}px"
              f"  right {ry - box_start(e['level'], 1):3d}/{BOTTOM - box_start(e['level'], 1)}px  {'; '.join(flag) or 'all fits'}")
    print("widths: 'Leafy Traveler' hand", width("Leafy Traveler", HAND), "body", width("Leafy Traveler"), "| column", W)
    sys.exit(worst)


if __name__ == "__main__":
    main()

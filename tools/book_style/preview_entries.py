"""Previews of new Adventure Book entries as the shared book screen lays them out: header, the creature on a card
(the entry's lead entity page), then the text flowing down the left page and on to the right.

    BOOK_ART=<repo> python3 tools/book_style/preview_entries.py <generated overrides dir> <outdir> cat/entry ...

The creature is rendered from its GeckoLib model; a mob without one (the knights) gets an empty card in the preview.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import mockup as AM  # noqa: E402

REPO = HERE.parents[1]
MODELS = {   # entity id -> (geo, texture, animation or None)
    "aof_buddies:gatekeeper": "buddies-mod/res/assets/aof_buddies/{}/gatekeeper",
    "aof_buddies:gate_knight": "buddies-mod/res/assets/aof_buddies/{}/gate_knight",
    "aof_buddies:leafy_traveler": "buddies-mod/res/assets/aof_buddies/{}/leafy_traveler",
    "aof_buddies:cave_dweller": "buddies-mod/res/assets/aof_buddies/{}/cave_dweller",
    "kubejs:withered_sentinel": "overrides/kubejs/assets/kubejs/{}/withered_sentinel",
}


def model(entity):
    base = MODELS.get(entity)
    if not base:
        return None
    geo = REPO / (base.format("geo") + ".geo.json")
    if not geo.exists():
        geo = REPO / (base.format("geo/entity") + ".geo.json")
    tex = REPO / (base.format("textures/entity") + ".png")
    an = REPO / (base.format("animations/entity") + ".animation.json")
    if not an.exists():
        an = REPO / (base.format("animations") + ".animation.json")
    an_name = None
    if an.exists():
        names = list(json.load(open(an))["animations"])
        an_name = next((n for n in names if "idle" in n), None)
    hide = ([m + s for m in ("sad", "nervous", "curious", "sleepy") for s in ("_face", "_eyes", "_pupils")]
            + ["charm_cord_l", "charm_cord_r", "charm", "charm_swing"]) if "leafy" in entity else []
    return AM.CB.geo_render.render(geo, tex, size=(480, 480), yaw=28, pitch=-10, anim=an if an_name else None,
                                   anim_name=an_name, hide=hide)


def item_texture(item):
    """Our own items' textures are in the repo; other mods' are not, so those get their name instead."""
    ns, path = item.split(":")
    for mod in ("buddies-mod", "mysticalbees-mod"):
        t = REPO / mod / "res/assets" / ns / "textures/item" / (path + ".png")
        if t.exists():
            return t
    return None


def screen(s, book_dir, cat, eid):
    data = json.load(open(book_dir / f"en_us/entries/{cat}/{eid}.json"))
    bx, by = AM.open_book(s, "adventure_book", active=cat)
    L, R = AM.M._boxes(bx, by)
    y = AM.M._header(s.gui, L, data["name"])
    paras, spots = [], []
    for pg in data["pages"]:
        if pg["type"] == "patchouli:entity":
            AM.M._panel(s.gui, L[0], y - 2, L[2] - 2, y + 58)
            img = model(pg["entity"])
            if img is not None:
                s.model(img, L[0] + 3, y - 2, L[2] - L[0] - 8, 60)
            y += 64
        elif pg["type"] == "patchouli:text":
            paras += AM.plain(pg["text"])
        elif pg["type"] == "patchouli:spotlight":
            spots.append(pg)
        else:
            paras.append(f"[{pg['type'].split(':')[1]} page: {pg.get('recipe') or pg.get('item', '')}]")
    box, y = AM.flow(s, [L, R], y, paras, "body")
    for pg in spots:                                          # framed item, as Spotlight draws it, then its line
        if y + 44 > box[3] - 10:
            if box is R:
                break
            box, y = R, R[1]
        AM.M._panel(s.gui, box[0] + 26, y - 2, box[2] - 28, y + 40)
        tex = item_texture(pg["item"])
        if tex is not None:
            s.model(AM.flat_icon(tex).resize((128, 128), AM.Image.NEAREST), box[0] + (box[2] - box[0]) // 2 - 17, y + 2, 32, 32)
        else:
            AM.CB.text(s, box[0] + 30, y + 14, pg["item"].split(":")[1], "i1")
        y += 44
        if pg.get("text"):
            box, y = AM.flow(s, [box] if box is R else [box, R], y, AM.plain(pg["text"]), "body")
    AM.M._folio(s, L, 1); AM.M._folio(s, R, 2)
    AM.arrows(s, bx, by)


if __name__ == "__main__":
    book_dir = Path(sys.argv[1]) / "patchouli_books/adventure_book"
    out = Path(sys.argv[2]); out.mkdir(parents=True, exist_ok=True)
    cb = AM._cb()
    AM.CB = cb
    for ce in sys.argv[3:]:
        cat, eid = ce.split("/")
        with AM.theme("adventure_book"):
            s = cb.Screen((1920, 1080), 4, readable=True)
            screen(s, book_dir, cat, eid)
            s.overlay()
            s.finish().save(out / f"{cat}_{eid}.png")
        print(out / f"{cat}_{eid}.png")

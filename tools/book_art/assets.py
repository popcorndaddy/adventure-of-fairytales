"""Item icons and recipes read from the mod jars, for the mock-ups."""
from __future__ import annotations

import glob
import io
import json
import re
import zipfile
from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageDraw

from .pixel import PALETTE

REPO = Path(__file__).resolve().parents[2]
BOOK = REPO / "overrides/patchouli_books/adventure_book"
JARS = ["/home/claude/gk_tc/moj/mc-moj.jar"] + sorted(glob.glob("/mnt/user-data/uploads/Adventures of Fairytale (1)/mods/*.jar"))
INK, RED = PALETTE["i0"], PALETTE["i1"]


@lru_cache(maxsize=1)
def _jar_index():
    idx = {}
    for j in JARS:
        try:
            z = zipfile.ZipFile(j)
        except Exception:
            continue
        for n in z.namelist():
            m = re.match(r"assets/([^/]+)/textures/(item|block)/(.+)\.png$", n)
            if m:
                idx.setdefault((m.group(1), m.group(3).split("/")[-1], m.group(2)), (j, n))
    return idx


@lru_cache(maxsize=None)
def icon(item_id: str) -> Image.Image:
    """16x16 item icon from the mod jars (flat item texture, else the block's texture)."""
    ns, name = item_id.split(":", 1)
    idx = _jar_index()
    for kind in ("item", "block"):
        for cand in (name, name + "_front", name + "_side", name + "_top", name.replace("_block", "")):
            hit = idx.get((ns, cand, kind))
            if hit:
                im = Image.open(io.BytesIO(zipfile.ZipFile(hit[0]).read(hit[1]))).convert("RGBA")
                return im.crop((0, 0, im.width, im.width)).resize((16, 16), Image.NEAREST)
    return _placeholder()


def _placeholder():
    """Vanilla textures aren't available offline: a small inked lozenge marks where the game draws the real icon."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.polygon([(8, 2), (14, 8), (8, 14), (2, 8)], outline=INK + (170,), fill=(160, 120, 80, 70))
    d.point((8, 8), fill=RED + (220,))
    return im


def _recipe(jar_glob, rid):
    ns, path = rid.split(":", 1)
    for j in JARS:
        try:
            z = zipfile.ZipFile(j)
            return json.loads(z.read(f"data/{ns}/recipes/{path}.json"))
        except Exception:
            continue
    return None


def _ingredient(ing):
    if isinstance(ing, list):
        ing = ing[0]
    if "item" in ing:
        return ing["item"]
    tag = ing.get("tag", "")
    return {"minecraft:planks": "minecraft:oak_planks", "forge:rods/wooden": "minecraft:stick", "minecraft:logs": "minecraft:oak_log"}.get(tag, "minecraft:oak_planks")

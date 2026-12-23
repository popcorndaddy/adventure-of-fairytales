"""Phase 6 art (owner, 23 Dec: "Yes, build that"): the Ancient Bee and its items.

The Ancient Bee is revived from Ancient Amber found by brushing ruins, so its looks come from archaeology: A is the
amber it was sealed in, B the terracotta of decorated pots, C the Sniffer's rust and moss. All three use the same
drawing and model as every bee (species_bee_art.py) with a small mark on the back. Researched against vanilla's
honey bottle (bottle shape for Ancient Nectar), amethyst shard (gem facets and highlight for the amber), the
decorated pot sherds and the Sniffer, and kept apart from the Meadow (butter and lavender), Ember (bright orange and
dark red) and Cinder (ash and ember) bees. Edges are the darkest shade of each material, never black.

    python3 tools/quality/batch6_ancient_art.py                 # preview sheets
    python3 tools/quality/batch6_ancient_art.py --write=B       # after approval: the chosen bee look (owner, 23 Dec: terracotta)
    python3 tools/quality/batch6_ancient_art.py --items         # after approval: the amber and the nectar
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import meadow_bee_art as m  # noqa: E402
import species_bee_art as s  # noqa: E402
from pix import draw  # noqa: E402

LOOKS = {
    # A: amber resin, deep umber stripes, a dark ammonite spiral on the back
    "ancient_a": {"H": "#ffe3a1", "L": "#f2bf62", "M": "#d99a3a", "S": "#b0732a", "D": "#7c4a1c",
                  "b": "#5e3a1e", "n": "#4c2e17", "k": "#3b2211", "X": "#2a170b",
                  "w": "#fff4d6", "f": "#f8e2b0", "s": "#e4c487", "d": "#bf9a5e",
                  "e": "#2a170b", "i": "#ffcf5a", "c": "#4c2e17"},
    # B: decorated-pot terracotta, cream stripes, a sherd zigzag on the back
    "ancient_b": {"H": "#e7a07f", "L": "#c9775a", "M": "#a95b43", "S": "#874432", "D": "#5f2e22",
                  "b": "#f2e2c4", "n": "#dcc6a0", "k": "#bea57d", "X": "#8f7a58",
                  "w": "#fbf1dc", "f": "#efdcb7", "s": "#d7bd8e", "d": "#b29669",
                  "e": "#2b1812", "i": "#f0c47a", "c": "#5f2e22"},
    # C: the Sniffer's rust-red body and moss-green stripes, a torchflower-orange spot on the back
    "ancient_c": {"H": "#d2785a", "L": "#b2563c", "M": "#94422d", "S": "#743222", "D": "#522216",
                  "b": "#8dbf5a", "n": "#6e9f45", "k": "#557f35", "X": "#3c5c25",
                  "w": "#e4efc2", "f": "#cfe0a2", "s": "#b0c77f", "d": "#8aa45f",
                  "e": "#1f120c", "i": "#ffb43a", "c": "#ff9a2e"},
}
NAMES = {"ancient_a": "A: amber", "ancient_b": "B: terracotta", "ancient_c": "C: sniffer"}

SPIRAL_TOP = m.g("L H H H H H L",
                 "L H H H H H L",
                 "f w w f w w f",
                 "w f w w f w w",
                 "L H c c c H L",
                 "n b c b c b n",
                 "L H c H H H L",
                 "n b b b b b n",
                 "k n n n n n k",
                 "k k k k k k k")
ZIGZAG_TOP = m.g("L H H H H H L",
                 "L H H H H H L",
                 "f w w f w w f",
                 "w f w w f w w",
                 "L c H H H c L",
                 "n b c b c b n",
                 "L H H c H H L",
                 "n b b b b b n",
                 "k n n n n n k",
                 "k k k k k k k")
SPOT_TOP = m.g("L H H H H H L",
               "L H H H H H L",
               "f w w f w w f",
               "w f w w f w w",
               "L H H c H H L",
               "n b c i c b n",
               "L H H c H H L",
               "n b b b b b n",
               "k n n n n n k",
               "k k k k k k k")
TOPS = {"ancient_a": SPIRAL_TOP, "ancient_b": ZIGZAG_TOP, "ancient_c": SPOT_TOP}

# Ancient Amber: an uneven chunk of clear resin tilted like the amethyst shard; edges the darkest amber, a glowing
# core (light passes through resin), a small specular glint at the top left, and a bee sealed inside (o body, w wings)
AMBER_PAL = {"0": "#6e3c0e", "1": "#99561a", "2": "#c27a22", "3": "#e09a2e", "4": "#f5bf4f", "5": "#ffe39a",
             "6": "#fff6d8", "o": "#3e230c", "w": "#f2e4c4"}
AMBER = [
    "................",
    "................",
    "..........000...",
    "........0044310.",
    ".......03455420.",
    "......0345wow20.",
    ".....034555o320.",
    "....0345555o210.",
    "...034655554210.",
    "..0346555543210.",
    "..034444443210..",
    "..02333332110...",
    "...022222110....",
    "....0000000.....",
    "................",
    "................",
]
# Ancient Nectar: vanilla's bottle (so it reads as a drink of the same family), but pale old-gold nectar with a
# glint, sealed with dark red wax that runs down the neck, so it can't be mistaken for a honey bottle
NECTAR_PAL = {"a": "#a83a2a", "b": "#7e2a1f", "f": "#561a14", "c": "#e4eef8", "e": "#c2d6ea", "g": "#7a9cc0",
              "l": "#9fbad6", "h": "#e9c35a", "i": "#fbe9a8", "j": "#cf9f3c", "k": "#a9792a", "s": "#ffffff"}
NECTAR = [
    "................",
    "................",
    "......aaab......",
    "......abbbf.....",
    "......cbfbe.....",
    ".......b.g......",
    ".......ehg......",
    "......ciihg.....",
    ".....ciejjjg....",
    "....cieiihhjg...",
    "....cishhjjjg...",
    "....ehhhjjkkg...",
    "....ghjjjkklg...",
    ".....ghkkklg....",
    "......ggggg.....",
    "................",
]


# Field Notes: vanilla's paper sheet (so it reads as a page) aged to old parchment, two slanted lines of brown ink
# along the page, a tiny bee sketched above them and a torn notch at the bottom
NOTES_PAL = {"a": "#a8885a", "b": "#efdcb2", "c": "#dcc495", "d": "#f6e8c4", "e": "#7d6240", "f": "#c4a978",
             "i": "#7a5634", "k": "#4e331d", "y": "#d9a23a"}
NOTES = [
    "................",
    "................",
    ".........aa.....",
    "........abca....",
    "......aacddba...",
    ".....abkyiddce..",
    "...aacdiiddddae.",
    "..acbiidddiidcae",
    ".acbddddiidddbe.",
    "..ecbdiidddbce..",
    "...ecbddddbee...",
    "....ecbdfee.....",
    ".....ecfee......",
    "......ee........",
    "................",
    "................",
]


def items(out: Path):
    out.mkdir(parents=True, exist_ok=True)
    draw(AMBER, AMBER_PAL).save(out / "ancient_amber.png")
    draw(NECTAR, NECTAR_PAL).save(out / "ancient_nectar.png")
    draw(NOTES, NOTES_PAL).save(out / "field_notes.png")
    return out


for key, pal in LOOKS.items():
    s.SPECIES[key] = pal
    s.NAMES[key] = NAMES[key]
    s.GRIDS[key] = {"TOP": TOPS[key]}

if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    for key in LOOKS:
        s.write_species(key, s.SCRATCH)
    for key in ("ember", "meadow_ref"):
        pass
    print(s.preview(s.SCRATCH, f"ancient_{tag}", list(LOOKS) + ["ember"] if "ember" in s.SPECIES else list(LOOKS)))
    print(items(Path("/tmp/ancient_items")))
    pick = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--write=")), None)
    if pick:
        key = "ancient_" + pick.lower()
        s.write_species(key, s.SCRATCH)
        import shutil
        dst = s.MOD_TEX / "ancient"
        if dst.exists(): shutil.rmtree(dst)
        shutil.copytree(s.SCRATCH / key, dst)
        print("written", key)
    if "--items" in sys.argv:   # the amber and the nectar, once approved
        items(m.ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item")
        print("written items")

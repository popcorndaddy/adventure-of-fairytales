"""Batch 3 bee colours (owner said "Start batch 3", 22 Dec): the Moon Bee and the new Frost Bee.

The owner swapped the names (22 Dec): batch 1's wild snowy bee becomes the Rime Bee and keeps its approved look; the
bee it turns into in the Twilight Forest or the Ice Maze is the new Frost Bee, in "new, deeper icy colours". The Moon
Bee must stay clearly apart from the Meadow Bee (butter yellow, lavender stripes), the Moonsilver Bee (indigo, silver
stripes), the Echo Bee (dark sculk teal) and the Gale Bee (silver, white stripes); of three looks and a mix, the owner
chose the moonbeam one.

Same drawing and model as every bee (species_bee_art.py); the Moon Bee carries a crescent on its back and the Frost
Bee a frost crystal, as small marks of their own.

    python3 tools/quality/batch3_bee_art.py           # preview sheet (textures go to a scratch folder)
"""
from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import meadow_bee_art as m  # noqa: E402
import species_bee_art as s  # noqa: E402

LOOKS = {
    # the Moon Bee (owner, 22 Dec: "i still think im going to stick with C", over a night body, a twilight body and a
    # night body with this face): moonbeam body (pale silver-lilac), deep amethyst stripes, a gold crescent
    "moon": {"H": "#f3effb", "L": "#e1d9f1", "M": "#c9bde3", "S": "#a697c8", "D": "#7a6aa3",
               "b": "#7b4cbf", "n": "#653aa6", "k": "#4f2a87", "X": "#381c63",
               "w": "#ffffff", "f": "#f6f2fd", "s": "#ddd4ef", "d": "#b5a8d4",
               "e": "#1b1030", "i": "#9b6ad9", "c": "#f2c94c"},
    # the new Frost Bee: vivid glacier blue body, brilliant white rime stripes, a frost crystal on its back
    "frost": {"H": "#a7e6ff", "L": "#74ccf4", "M": "#45aade", "S": "#2d82bb", "D": "#1c5889",
                  "b": "#ffffff", "n": "#eaf9ff", "k": "#c5edfc", "X": "#8fd2ef",
                  "w": "#ffffff", "f": "#eef9ff", "s": "#cdeaf7", "d": "#9cc9e2",
                  "e": "#0b2238", "i": "#e9fbff", "c": "#ffffff"},
}
NAMES = {"moon": "Moon Bee", "frost": "Frost Bee"}

# the crescent, opening to the bee's right, between the stripes on its back (front row first)
MOON_TOP = m.g("L H H H H H L",
               "L H H H H H L",
               "f w w f w w f",
               "w f w w f w w",
               "L H H c c H L",
               "n b c b b b n",
               "L H H c c H L",
               "n b b b b b n",
               "k n n n n n k",
               "k k k k k k k")
# a small six-armed frost crystal over the middle stripe
FROST_TOP = m.g("L H H H H H L",
                "L H H H H H L",
                "f w w f w w f",
                "w f w w f w w",
                "L H c H c H L",
                "n b b c b b n",
                "L H c H c H L",
                "n b b b b b n",
                "k n n n n n k",
                "k k k k k k k")

for key, pal in LOOKS.items():
    s.SPECIES[key] = pal
    s.NAMES[key] = NAMES[key]
    s.GRIDS[key] = {"TOP": FROST_TOP if key == "frost" else MOON_TOP}

if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    for key in list(LOOKS) + ["rime", "gale", "echo", "moonsilver"]:
        s.write_species(key, s.SCRATCH)
    order = ["moon", "moonsilver", "frost", "rime", "gale", "echo"]
    print(s.preview(s.SCRATCH, f"batch3_{tag}", order))
    if "--write" in sys.argv:   # after approval (owner, 22 Dec): the Moon Bee (look C) and the Frost Bee
        for key in LOOKS:
            s.write_species(key, s.MOD_TEX)

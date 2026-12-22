"""Batch 3 bee colours (owner said "Start batch 3", 22 Dec): the Moon Bee and the new Frost Bee.

The owner swapped the names (22 Dec): batch 1's wild snowy bee becomes the Rime Bee and keeps its approved look; the
bee it turns into in the Twilight Forest or the Ice Maze is the new Frost Bee, in "new, deeper icy colours". The Moon
Bee must stay clearly apart from the Meadow Bee (butter yellow, lavender stripes), the Moonsilver Bee (indigo, silver
stripes), the Echo Bee (dark sculk teal) and the Gale Bee (silver, white stripes), so three Moon looks are shown.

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
    # A: twilight violet body, pale moon-gold stripes, a silver-white crescent
    "moon_a": {"H": "#9a7cc6", "L": "#8163b0", "M": "#684b96", "S": "#4f3678", "D": "#352254",
               "b": "#fff2c2", "n": "#f5dc8f", "k": "#dcbc62", "X": "#a98a3f",
               "w": "#f6f1fd", "f": "#e6dcf5", "s": "#cbbbe3", "d": "#a690c8",
               "e": "#170c26", "i": "#fff2c2", "c": "#ffffff"},
    # B: night body (near black, violet cast), amethyst stripes like a geode's inside, a white crescent
    "moon_b": {"H": "#4a3f66", "L": "#3a3054", "M": "#2c2442", "S": "#1f1930", "D": "#140f20",
               "b": "#e7c8ff", "n": "#c99cf2", "k": "#a874dc", "X": "#7d51b0",
               "w": "#d9cdef", "f": "#bfb0dd", "s": "#9d8cc0", "d": "#776799",
               "e": "#07040d", "i": "#e7c8ff", "c": "#fdfbff"},
    # C: moonbeam body (pale silver-lilac), deep amethyst stripes, a gold crescent
    "moon_c": {"H": "#f3effb", "L": "#e1d9f1", "M": "#c9bde3", "S": "#a697c8", "D": "#7a6aa3",
               "b": "#7b4cbf", "n": "#653aa6", "k": "#4f2a87", "X": "#381c63",
               "w": "#ffffff", "f": "#f6f2fd", "s": "#ddd4ef", "d": "#b5a8d4",
               "e": "#1b1030", "i": "#9b6ad9", "c": "#f2c94c"},
    # the new Frost Bee: vivid glacier blue body, brilliant white rime stripes, a frost crystal on its back
    "frost_new": {"H": "#a7e6ff", "L": "#74ccf4", "M": "#45aade", "S": "#2d82bb", "D": "#1c5889",
                  "b": "#ffffff", "n": "#eaf9ff", "k": "#c5edfc", "X": "#8fd2ef",
                  "w": "#ffffff", "f": "#eef9ff", "s": "#cdeaf7", "d": "#9cc9e2",
                  "e": "#0b2238", "i": "#e9fbff", "c": "#ffffff"},
}
# owner, 22 Dec: "i like the face of C but the body of B, can we make a combination": B's night body and stripes, with
# C's pale moonbeam face (1-5 its body ramp, 6 its fuzz, 7 its eye light, 8 its eye dark)
LOOKS["moon_bc"] = dict(LOOKS["moon_b"], **{"1": "#f3effb", "2": "#e1d9f1", "3": "#c9bde3", "4": "#a697c8",
                                             "5": "#7a6aa3", "6": "#f6f2fd", "7": "#9b6ad9", "8": "#1b1030"})
MOON_FACE = m.g("1 1 1 1 1 1 1",
                "2 2 2 2 2 2 2",
                "8 g 2 2 2 g 8",
                "8 7 3 2 3 7 8",
                "8 8 3 6 3 8 8",
                "4 3 3 6 3 3 4",
                "5 4 4 4 4 4 5")
MOON_FACE_ANGRY = m.g("1 1 1 1 1 1 1",
                      "r r 2 2 2 r r",
                      "8 r 2 2 2 r 8",
                      "8 7 3 2 3 7 8",
                      "8 8 3 6 3 8 8",
                      "4 3 3 6 3 3 4",
                      "5 4 4 4 4 4 5")
NAMES = {"moon_bc": "Moon: B's body, C's face", "moon_a": "Moon A: twilight and gold", "moon_b": "Moon B: night and amethyst",
         "moon_c": "Moon C: moonbeam and amethyst", "frost_new": "new Frost Bee (glacier)",
         "frost": "Rime Bee (batch 1's look)"}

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
    s.GRIDS[key] = {"TOP": FROST_TOP if key == "frost_new" else MOON_TOP}
s.GRIDS["moon_bc"].update({"FACE": MOON_FACE, "FACE_ANGRY": MOON_FACE_ANGRY})
s.NAMES["frost"] = NAMES["frost"]

if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    for key in list(LOOKS) + ["frost", "gale", "echo", "moonsilver"]:
        s.write_species(key, s.SCRATCH)
    order = ["moon_bc", "moon_b", "moon_c", "moonsilver", "frost_new", "frost", "gale", "echo"]
    if "--first" in sys.argv:
        order = ["moon_a", "moon_b", "moon_c", "moonsilver", "frost_new", "frost", "gale", "echo"]
    print(s.preview(s.SCRATCH, f"batch3_{tag}", order))

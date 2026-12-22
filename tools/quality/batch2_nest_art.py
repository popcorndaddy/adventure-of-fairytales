"""Wild nests for the batch 2 bees, on the same approved layered-straw drawing as every other nest
(meadow_nest_art.py, batch1_nest_art.py), each in its own place's materials with its own woven band. The Ember Bee has
no nest: it only comes from Cinder Bees near lava (owner, 22 Dec: "Lava only").

- Cinder Nest (on netherrack and basalt in nether wastes and basalt deltas): ash and basalt layers, an ember band
  and glowing embers.
- Grave Nest (on soul soil in soul sand valleys): soul-soil layers bound with bone, soul-fire glints.
- Echo Nest (on sculk in the deep dark): sculk layers with a sculk-cyan band and glints like a catalyst's.

    python3 tools/quality/batch2_nest_art.py           # preview sheet
    python3 tools/quality/batch2_nest_art.py --write   # also writes the block textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_nest_art as n1  # noqa: E402
import meadow_nest_art as mn  # noqa: E402

NESTS = {
    "cinder": {"a": "#c9bdb5", "b": "#a89a91", "c": "#8e7f77", "d": "#74655e", "e": "#5a4c46", "f": "#3e322d",
               "G": "#ff9a3a", "g": "#e8601a",
               "p": "#ffd36b", "o": "#e8601a", "P": "#ff9a3a", "Q": "#b8360f", "y": "#fff2b0",
               "h": "#2a1510", "H": "#160a08", "w": "#6e2a1a", "v": "#4a1c14", "k": "#2c1209"},
    "grave": {"a": "#b3a08f", "b": "#9a8472", "c": "#806a59", "d": "#6a5546", "e": "#523f33", "f": "#3a2b22",
              "G": "#ece4d2", "g": "#c9bfa8",
              "p": "#f2ecdc", "o": "#bdb39c", "P": "#6fe9f2", "Q": "#2fb8c4", "y": "#c9fbff",
              "h": "#1a1310", "H": "#0c0806", "w": "#574235", "v": "#413128", "k": "#2c201a"},
    "echo": {"a": "#2b5d6a", "b": "#1f4a56", "c": "#163a45", "d": "#102d36", "e": "#0b2129", "f": "#06161c",
             "G": "#4fe3d6", "g": "#1fbdb4",
             "p": "#a9fff5", "o": "#27c2b8", "P": "#e8fffc", "Q": "#127a78", "y": "#c9fff8",
             "h": "#030a0d", "H": "#010406", "w": "#0f2a30", "v": "#0a1e23", "k": "#061418"},
}
NAMES = {"cinder": "Cinder Nest", "grave": "Grave Nest", "echo": "Echo Nest"}
SETTING = {"cinder": ("netherrack", "below"), "grave": ("soul_soil", "below"), "echo": ("sculk", "below")}

if __name__ == "__main__":
    n1.NESTS, n1.NAMES, n1.SETTING = NESTS, NAMES, SETTING
    n1.VAN = Path("/tmp/mca/assets/minecraft/textures/block")   # vanilla 1.20.1 references, never copied into the repo
    base = dict(mn.PAL)
    sets = {}
    for kind in NESTS:
        mn.PAL.clear(); mn.PAL.update(base)
        sets[kind] = n1.faces(kind)
        if "--write" in sys.argv:
            n1.write(kind, sets[kind])
    mn.PAL.clear(); mn.PAL.update(base)
    out = n1.preview(sets, "batch2_tmp")   # its own name, so batch 1's preview is never overwritten
    target = out.with_name("batch2_nests_v1.png")
    out.replace(target)
    print(target)

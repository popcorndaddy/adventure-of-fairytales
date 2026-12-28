"""The Dragon ritual's textures and data (rework batch 6), for the seven Dragon Bees' shared shrine scene (ShrineDragon).

- <kind>_dragon_scales: the dragon's body in the scene, the same overlapping scales as its Dragon Bee Nest (no hoard gold).
- <kind>_dragon_wing: its wing membrane, the scale colours a step darker, with finger bones fanning from the leading edge.
- shrine_crystal_<kind>_dragon and shrine_circle_<kind>_dragon: the shrine's crystals and floor circle in the dragon's
  glow, made exactly as the five set rituals' are (shrine2.py: vanilla's amethyst block and the honeycomb circle, recoloured).
- the crystal models, blockstate variants, pillar block tags (Ice and Fire's dragon bone block), rune tags and lang.

Usage: python3 dragon_ritual_art.py VANILLA_TEXTURES [--write]
"""
import json, os, sys
from pathlib import Path
import numpy as np
from PIL import Image

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent.parent
RES = ROOT / "mysticalbees-mod/res"
A, D = RES / "assets/mysticalbees", RES / "data/mysticalbees"
V = sys.argv[1]
sys.argv = [sys.argv[0], V, "/tmp/dr/shrine2"] + [a for a in sys.argv[2:]]
sys.path.insert(0, str(HERE.parent / "rework_b3")); sys.path.insert(0, str(HERE))
import shrine2 as S2   # noqa: E402  (writes its own textures into /tmp/dr/shrine2 only)
import dragon_nest_art as NA   # noqa: E402
from pix import draw   # noqa: E402

KINDS = ["fire", "ice", "lightning", "dune", "astral", "thorn", "umbral"]
GLOW = {"fire": 0xFF6A2A, "ice": 0x9EDCFF, "lightning": 0xB088EE, "dune": 0xE8C070, "astral": 0xC8B8FF, "thorn": 0xA9C84C, "umbral": 0x8C7CC8}
NAMES = {"fire": "Fire Dragon", "ice": "Ice Dragon", "lightning": "Lightning Dragon", "dune": "Dune Dragon", "astral": "Astral Dragon",
         "thorn": "Thorn Dragon", "umbral": "Umbral Dragon"}
# Iron's Spells runes: the dragon's own element where Iron's has one; Dune and Umbral are picks for the owner to confirm
RUNES = {"fire": "fire_rune", "ice": "ice_rune", "lightning": "lightning_rune", "dune": "protection_rune", "astral": "ender_rune",
         "thorn": "nature_rune", "umbral": "evocation_rune"}

SCALES = NA.SIDE[:8] * 2
WING = [   # membrane (m/n/o shades, darker toward the trailing edge) between two finger bones (B, lit b) that run back from
           # the bone along the leading edge at the top, with soft folds in the skin beside each
    "bbbbbbbbbbbbbbbb",
    "BBBBBBBBBBBBBBBB",
    "mmmbBmmmmmmbBmmm",
    "mmmmbBmmmmmmbBmm",
    "mmmmmBnmmmmmmBnm",
    "nmmmmbBnmmmmmbBn",
    "nnmmmmBnnmmmmmBn",
    "nnnmmmbBnnmmmmbB",
    "Bnnnmmmmnnnmmmmb",
    "bBnnnmmmBnnnmmmm",
    "obBnnnmmbBnnnmmm",
    "oobBnnnmmbBnnnmm",
    "ooonBnnnnmbBnnnm",
    "ooonbBnnnnnBnnnn",
    "oooonnoonnnnoonn",
    "oooooooooooooooo",
]

# the caged bee's spirit rising from the jar: a Productive Bees body in pale honey, its stripes running round it, two big
# eyes in front (y gold, Y lit, n honey brown, N dark band, e eye, w eye's glint)
SPIRIT_SIDE = ["YYyyNNyyyyNNyyYY", "YyyyNNyyyyNNyyyY"] + ["yyyyNNyyyyNNyyyy"] * 12 + ["nyyyNNyyyyNNyyyn", "nnyyNNyyyyNNyynn"]
SPIRIT_FRONT = ["YYYYYYYYYYYYYYYY", "YyyyyyyyyyyyyyyY"] + ["yyyyyyyyyyyyyyyy"] * 2 + ["yyeeeyyyyyyeeeyy", "yyewwyyyyyyewwyy",
               "yyeeeyyyyyyeeeyy", "yyeeeyyyyyyeeeyy"] + ["yyyyyyyyyyyyyyyy"] * 6 + ["nyyyyyyyyyyyyyyn", "nnyyyyyyyyyyyynn"]
SPIRIT_PAL = {"y": "#f4cf62", "Y": "#ffe9a2", "n": "#c99a3a", "N": "#7a5426", "e": "#3a2614", "w": "#fff4d2"}

def ramp(c):
    r, g, b = (c >> 16) & 255, (c >> 8) & 255, c & 255
    out = []
    for f in (0.28, 0.48, 0.7, 0.9):
        out.append((int(r * f), int(g * f), int(b * f)))
    for f in (0.45, 0.8):
        out.append((int(r + (255 - r) * f), int(g + (255 - g) * f), int(b + (255 - b) * f)))
    return out

def textures(k):
    pal = NA.palette(k + "_dragon")
    p, *_ = NA.dba.DRAGONS[k + "_dragon"]
    wp = {"m": NA.darker(p["M"], 0.85), "n": NA.darker(p["S"], 0.9), "o": NA.darker(p["D"], 1.0), "B": p["d"], "b": p["s"]}
    return {"scales": draw(SCALES, pal), "wing": draw(WING, wp)}

def write():
    tb = A / "textures/block"; mb = A / "models/block"
    ember = json.load(open(mb / "shrine_crystal_ember.json"))
    bs_path = A / "blockstates/shrine_crystal.json"; bs = json.load(open(bs_path))
    lang_path = A / "lang/en_us.json"; lang_s = open(lang_path).read(); lang = json.loads(lang_s); add = {}
    # the Astral dragon's starfire and the Umbral dragon's shadow fire: vanilla's fire, every frame, recoloured to the
    # colours of Main's breaths (DragonBreath: starfire violet with end-rod sparks; shadow in ink and smoke)
    import shutil
    for name, src, rmp in (("starfire", "fire", [(70, 40, 150), (110, 80, 210), (158, 132, 255), (196, 178, 255), (230, 222, 255), (252, 250, 255)]),
                           ("shadowfire", "soul_fire", [(14, 10, 22), (30, 22, 46), (52, 40, 80), (82, 66, 122), (120, 100, 170), (170, 150, 220)])):
        for n in (0, 1):
            arr = np.asarray(Image.open(os.path.join(V, "block", f"{src}_{n}.png")).convert("RGBA"), np.float32)
            Image.fromarray(np.clip(S2.remap(arr, rmp), 0, 255).astype(np.uint8)).save(tb / f"{name}_{n}.png")
            shutil.copy(os.path.join(V, "block", f"{src}_{n}.png.mcmeta"), tb / f"{name}_{n}.png.mcmeta")
    draw(SPIRIT_SIDE, SPIRIT_PAL).save(tb / "shrine_bee_spirit_side.png")
    draw(SPIRIT_FRONT, SPIRIT_PAL).save(tb / "shrine_bee_spirit_front.png")
    for k in KINDS:
        t = textures(k)
        t["scales"].save(tb / f"{k}_dragon_scales.png"); t["wing"].save(tb / f"{k}_dragon_wing.png")
        key = f"{k}_dragon"
        Image.fromarray(np.clip(S2.remap(S2.vt("amethyst_block"), ramp(GLOW[k])), 0, 255).astype(np.uint8)).save(tb / f"shrine_crystal_{key}.png")
        circ = S2.circle_tex(ramp(GLOW[k]), True)
        (circ if isinstance(circ, Image.Image) else Image.fromarray(np.clip(circ, 0, 255).astype(np.uint8))).save(tb / f"shrine_circle_{key}.png")
        m = json.loads(json.dumps(ember)); tx = m["textures"]; tx.pop("cember")
        tx["c" + key] = f"mysticalbees:block/shrine_crystal_{key}"
        for el in m["elements"]:
            for f in el.get("faces", {}).values():
                if f.get("texture") == "#cember": f["texture"] = "#c" + key
        json.dump(m, open(mb / f"shrine_crystal_{key}.json", "w"), indent=1)
        bs["variants"][f"glow={key}"] = {"model": f"mysticalbees:block/shrine_crystal_{key}"}
        for sub, vals in (("blocks/shrine_blocks", [{"id": "iceandfire:dragon_bone_block", "required": False}]),
                          ("items/shrine_runes", [{"id": f"irons_spellbooks:{RUNES[k]}", "required": False}])):
            path = D / "tags" / sub / f"{key}.json"; path.parent.mkdir(parents=True, exist_ok=True)
            json.dump({"replace": False, "values": vals}, open(path, "w"), indent=2); open(path, "a").write("\n")
        add[f"ritual.mysticalbees.{key}"] = NAMES[k]
    add["message.mysticalbees.shrine.need.blood"] = "4 of the %s's blood"
    json.dump(bs, open(bs_path, "w"), indent=2)
    new = {a: v for a, v in add.items() if a not in lang}
    if new:
        i = lang_s.rstrip().rindex("}")
        lang_s = lang_s[:i].rstrip() + "".join(f",\n  {json.dumps(a)}: {json.dumps(v)}" for a, v in new.items()) + "\n}\n"
        json.loads(lang_s); open(lang_path, "w").write(lang_s)

if __name__ == "__main__":
    if "--write" in sys.argv: write(); print("written")
    sheet = Image.new("RGBA", (7 * 80, 170), (40, 40, 48, 255))
    for i, k in enumerate(KINDS):
        t = textures(k)
        sheet.alpha_composite(t["scales"].resize((64, 64), Image.NEAREST), (i * 80 + 8, 8))
        sheet.alpha_composite(t["wing"].resize((64, 64), Image.NEAREST), (i * 80 + 8, 90))
    sheet.save("/tmp/dr/dragon_ritual_textures.png"); print("/tmp/dr/dragon_ritual_textures.png")

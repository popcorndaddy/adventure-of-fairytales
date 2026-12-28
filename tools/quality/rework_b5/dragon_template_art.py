"""Dragon Upgrade Templates: vanilla's Netherite Upgrade template recoloured, one per Ice and Fire dragon type.

Same tablet, same carved inlay; only the stone and the inlay change colour, so it reads as a sibling of the vanilla
template. Fire: soot-dark stone with an ember inlay. Ice: frosted steel-blue stone with an ice inlay. Lightning:
storm-indigo stone with a violet spark inlay. Thorn: mossy bark-green stone with a leaf inlay. Umbral: void-black stone
with a pale gloam inlay. Dune: sandstone with a saffron inlay. Astral: midnight stone with a starlight inlay.

  python3 tools/quality/rework_b5/dragon_template_art.py VANILLA_ITEM_DIR [--write] [--preview out.png]
"""
import sys, os
from PIL import Image

STONE = [(52, 14, 14), (81, 21, 21), (101, 40, 40), (114, 50, 50), (133, 66, 66)]   # vanilla, dark to light
INLAY = [(32, 154, 184), (75, 201, 201), (96, 232, 232)]

KINDS = {
    "fire": ([(30, 19, 16), (48, 29, 22), (64, 39, 28), (77, 48, 34), (96, 62, 43)],
             [(196, 78, 22), (238, 138, 40), (255, 208, 92)]),
    "ice": ([(38, 56, 76), (56, 78, 102), (74, 100, 126), (88, 116, 144), (110, 140, 168)],
            [(140, 204, 232), (196, 234, 250), (238, 251, 255)]),
    "lightning": ([(30, 22, 48), (44, 32, 70), (58, 44, 90), (70, 54, 106), (88, 70, 128)],
                  [(142, 86, 226), (186, 136, 255), (232, 212, 255)]),
    # the pack's own dragons (Buddies): Thorn's bark and moss, Umbral's void black and gloam lavender
    "thorn": ([(30, 34, 18), (44, 52, 26), (58, 68, 34), (70, 82, 40), (88, 102, 50)],
              [(78, 142, 46), (124, 192, 74), (196, 236, 128)]),
    "umbral": ([(16, 16, 20), (26, 25, 32), (36, 34, 44), (46, 43, 56), (60, 56, 74)],
               [(90, 78, 120), (140, 132, 168), (214, 208, 236)]),
    # the two wild templates, for any set: Dune's sandstone with a saffron inlay, Astral's midnight with starlight
    "dune": ([(98, 70, 40), (130, 98, 58), (158, 124, 78), (180, 146, 96), (206, 176, 124)],
             [(176, 104, 30), (222, 158, 52), (252, 222, 130)]),
    "astral": ([(12, 18, 52), (20, 30, 76), (30, 42, 98), (40, 54, 116), (56, 72, 140)],
               [(110, 124, 230), (168, 180, 255), (240, 232, 196)]),
}

def recolour(src, kind):
    stone, inlay = KINDS[kind]
    table = {a + (255,): b + (255,) for a, b in zip(STONE + INLAY, stone + inlay)}
    out = src.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3] == 0: continue
            if p not in table: raise SystemExit(f"unexpected colour {p} at {x},{y}")
            px[x, y] = table[p]
    return out

def main():
    van = sys.argv[1]
    src = Image.open(os.path.join(van, "netherite_upgrade_smithing_template.png")).convert("RGBA")
    made = {k: recolour(src, k) for k in KINDS}
    root = os.path.join(os.path.dirname(__file__), "../../../mysticalbees-mod/res/assets/mysticalbees")
    if "--write" in sys.argv:
        for k, im in made.items():
            im.save(os.path.join(root, "textures/item", f"{k}_dragon_upgrade_smithing_template.png"))
            with open(os.path.join(root, "models/item", f"{k}_dragon_upgrade_smithing_template.json"), "w") as f:
                f.write('{\n  "parent": "minecraft:item/generated",\n  "textures": {\n    "layer0": "mysticalbees:item/%s_dragon_upgrade_smithing_template"\n  }\n}\n' % k)
    if "--preview" in sys.argv:
        out = sys.argv[sys.argv.index("--preview") + 1]
        s = 16
        sheet = Image.new("RGBA", (8 * (16 * s + 32) + 32, 16 * s + 64), (198, 198, 198, 255))
        for i, im in enumerate([src] + list(made.values())):
            sheet.alpha_composite(im.resize((16 * s, 16 * s), Image.NEAREST), (32 + i * (16 * s + 32), 32))
        sheet.save(out)

main()

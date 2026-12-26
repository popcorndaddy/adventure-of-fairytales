"""Writes the phase 5 set data: the set ingots on the Infusion Altar, the gear recipes, ingot item models and lang.
Owner approved (22-23 Dec): one ingot per set on Mystical Agriculture's Infusion Altar, armour and weapons crafted in
normal shapes that look like the item, never filling the 3x3 by default.

A gear recipe is written only once its item is registered in the mod's source, so later tasks pick theirs up by rerunning.

    python3 tools/mb_sets.py
"""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "mysticalbees-mod"
DATA = ROOT / "res/data/mysticalbees"
ASSETS = ROOT / "res/assets/mysticalbees"
SRC = "\n".join(p.read_text() for p in (ROOT / "src").rglob("*.java"))


def W(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def registered(i):
    return re.search(r'(register|simple|tip)\("%s"' % re.escape(i), SRC) is not None


ADDITIONS = [{"type": "forge:mod_loaded", "modid": "mysticalagradditions"}]

# set: (family essence, hybrid essence, rare item, handle item)
SETS = {
    "stormforged": ("mysticalbees:storm_essence", "mysticalagriculture:stormbloom_essence", "mysticalbees:charged_pollen", "minecraft:blaze_rod"),
    "soulforged": ("mysticalagriculture:duskshade_essence", "mysticalbees:ectoplasm", "mysticalbees:soul_wax", "minecraft:bone"),
    # phase 7b (owner, 24 Dec "Build it"): the netherite comes in as the altar's middle Netherite Ingot, as for the other sets
    "emberforged": ("mysticalbees:ember_essence", "mysticalagriculture:cinderbloom_essence", "mysticalbees:ember_honey", "minecraft:blaze_rod"),
    # phase 7c (owner, 26 Dec "Yes build it")
    "frostforged": ("mysticalbees:frost_essence", "mysticalagriculture:rimebloom_essence", "mysticalbees:hoarfrost_pollen", "minecraft:blaze_rod"),
    # phase 7d (owner, 26 Dec): Mist Pollen is the bible's rare pollen "for the Verdant set"
    "verdantforged": ("mysticalbees:verdant_pollen", "mysticalagriculture:mossbloom_essence", "mysticalbees:mist_pollen", "minecraft:blaze_rod"),
}

ARMOUR = {"helmet": ["III", "I I"], "chestplate": ["I I", "III", "III"], "leggings": ["III", "I I", "I I"], "boots": ["I I", "I I"]}

# gear id: (set, pattern) ; R is the set's handle (blaze rod or bone), S is string, W is Wardweave (owner, 23 Dec: "Use them both")
WEAPONS = {
    "thunderstrike_hammer": ("stormforged", ["III", " R ", " R "]),
    "tempest_spear": ("stormforged", ["  I", " R ", "R  "]),
    "stormcaller_staff": ("stormforged", [" I ", " R ", " R "]),
    "stormforged_shield": ("stormforged", ["IWI", "III", " I "]),
    "soul_scythe": ("soulforged", ["II ", "  R", " R "]),
    "gravecaller_staff": ("soulforged", [" I ", " R ", " R "]),
    "wailing_bow": ("soulforged", [" IS", "R S", " IS"]),
    "bone_ward": ("soulforged", ["IWI", "III", " I "]),
    "ember_axe": ("emberforged", ["III", "IRI", " R "]),   # a double-sided head on a haft (owner, 26 Dec: a greataxe)
    "brazier_staff": ("emberforged", [" I ", " R ", " R "]),
    "hearth_shield": ("emberforged", ["IWI", "III", " I "]),
    "frost_chakram": ("frostforged", [" I ", "I I", " I "]),   # a ring
    "glacier_staff": ("frostforged", [" I ", " R ", " R "]),
    "rimeshot_longbow": ("frostforged", [" IS", "R S", " IS"]),   # a bow's shape, like the Wailing Bow
    "glacier_ward": ("frostforged", ["IWI", "III", " I "]),
    "thornfang_daggers": ("verdantforged", ["I I", "R R"]),   # two short blades on two grips
    "rootwood_staff": ("verdantforged", [" I ", " R ", " R "]),
    "verdant_sickle": ("verdantforged", ["II ", "  I", " R "]),   # a curved blade over a grip
    "bramble_ward": ("verdantforged", ["IWI", "III", " I "]),
}

written = []
for s, (family, hybrid, rare, handle) in SETS.items():
    ingot = f"mysticalbees:{s}_ingot"
    W(DATA / f"recipes/infusion/{s}_ingot.json", {
        "type": "mysticalagriculture:infusion", "input": {"item": "minecraft:netherite_ingot"},
        "ingredients": [{"item": i} for i in ("mysticalagradditions:insanium_ingot", family, hybrid, rare) * 2],
        "result": {"item": ingot}, "conditions": ADDITIONS})
    W(ASSETS / f"models/item/{s}_ingot.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"mysticalbees:item/{s}_ingot"}})
    written.append(f"{s}_ingot")
    gear = {f"{s}_{p}": (s, pat) for p, pat in ARMOUR.items()}
    gear.update({k: v for k, v in WEAPONS.items() if v[0] == s})
    for gid, (_, pat) in gear.items():
        out = DATA / f"recipes/sets/{gid}.json"
        if not registered(gid):
            out.unlink(missing_ok=True)
            continue
        key = {"I": {"item": ingot}}
        if "R" in "".join(pat): key["R"] = {"item": handle}
        if "S" in "".join(pat): key["S"] = {"item": "minecraft:string"}
        if "W" in "".join(pat): key["W"] = {"item": "mysticalbees:wardweave"}
        W(out, {"type": "minecraft:crafting_shaped", "pattern": pat, "key": key, "result": {"item": f"mysticalbees:{gid}"}})
        written.append(gid)

# The Hive Altar Core (owner, 23 Dec: "8 at once, every recipe"; the Crown Sigil in the middle: "Use them both").
# Around it the seven other hybrid essences and a Nether Star.
MA_ = "mysticalagriculture:"
W(DATA / "recipes/infusion/hive_altar_core.json", {
    "type": "mysticalagriculture:infusion", "input": {"item": "mysticalbees:crown_sigil"},
    "ingredients": [{"item": MA_ + e + "_essence"} for e in ("honeybloom", "stormbloom", "wardlace", "cinderbloom", "rimebloom", "mossbloom", "duskshade")]
                   + [{"item": "minecraft:nether_star"}],
    "result": {"item": "mysticalbees:hive_altar_core"}, "conditions": ADDITIONS})
tag = ROOT / "res/data/minecraft/tags/blocks/mineable/pickaxe.json"
t = json.loads(tag.read_text())
for b in ("mysticalbees:hive_altar", "mysticalbees:hive_pedestal"):
    if b not in t["values"]: t["values"].append(b)
tag.write_text(json.dumps(t, indent=2) + "\n")

# lang
lp = ASSETS / "lang/en_us.json"
lang = json.loads(lp.read_text())
lang.update({
    "item.mysticalbees.stormforged_ingot": "Stormforged Ingot",
    "tooltip.mysticalbees.stormforged_ingot": "Made on the Infusion Altar. Crafts Stormforged armour and weapons.",
    "item.mysticalbees.soulforged_ingot": "Soulforged Ingot",
    "tooltip.mysticalbees.wardweave": "Used in the Stormforged Bulwark and the Soulforged Bone Ward.",
    "tooltip.mysticalbees.crown_sigil": "The middle item of the Hive Altar core.",
    "item.mysticalbees.hive_altar_core": "Hive Altar Core",
    "tooltip.mysticalbees.hive_altar_core": "Right-click a finished Infusion Altar (all 8 pedestals in place) to make it a Hive Altar: up to 8 infusions at once.",
    "block.mysticalbees.hive_altar": "Hive Altar",
    "block.mysticalbees.hive_pedestal": "Hive Pedestal",
    "message.mysticalbees.altar_needs_pedestals": "All 8 Infusion Pedestals must be in place",
    "tooltip.mysticalbees.soulforged_ingot": "Made on the Infusion Altar. Crafts Soulforged armour and weapons.",
    "item.mysticalbees.emberforged_ingot": "Emberforged Ingot",
    "tooltip.mysticalbees.emberforged_ingot": "Made on the Infusion Altar. Crafts Emberforged armour and weapons.",
    "item.mysticalbees.frostforged_ingot": "Frostforged Ingot",
    "tooltip.mysticalbees.frostforged_ingot": "Made on the Infusion Altar. Crafts Frostforged armour and weapons.",
    "item.mysticalbees.verdantforged_ingot": "Verdantforged Ingot",
    "tooltip.mysticalbees.verdantforged_ingot": "Made on the Infusion Altar. Crafts Verdantforged armour and weapons.",
})

# Firebombs (phase 7b): 4 from Ember Honey and Gunpowder, shaped like a bottle with a fuse on top
W(DATA / "recipes/sets/firebomb.json", {"type": "minecraft:crafting_shaped", "pattern": [" G ", "GHG", " G "],
   "key": {"G": {"item": "minecraft:gunpowder"}, "H": {"item": "mysticalbees:ember_honey"}},
   "result": {"item": "mysticalbees:firebomb", "count": 4}})
lp.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")
print("wrote:", ", ".join(written))

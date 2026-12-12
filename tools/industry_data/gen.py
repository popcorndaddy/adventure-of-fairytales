"""Generates every asset/data JSON for aof_industry (models, lang, loot, tags, worldgen, recipes). Re-run after edits."""
import json, os, shutil
ROOT = os.path.join(os.path.dirname(__file__), "..", "..", "industry-mod", "res")
A = os.path.join(ROOT, "assets", "aof_industry"); D = os.path.join(ROOT, "data")
M = "aof_industry"
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(json.dumps(obj, indent=2) + "\n")
w(os.path.join(ROOT, "pack.mcmeta"), {"pack": {"description": "AOF: Storage and Industry", "pack_format": 15}})   # without it the game skips all our data
for sub in ("blockstates", "models", "lang"): shutil.rmtree(os.path.join(A, sub), ignore_errors=True)
shutil.rmtree(D, ignore_errors=True)

ITEMS = {"raw_emberstone": "Raw Emberstone", "raw_moonsilver": "Raw Moonsilver", "ember_dust": "Ember Dust", "ember_charge": "Ember Charge",
         "emberbrass_ingot": "Emberbrass Ingot", "moonsilver_ingot": "Moonsilver Ingot", "iron_plate": "Iron Plate", "emberbrass_plate": "Emberbrass Plate",
         "moonsilver_plate": "Moonsilver Plate", "emberbrass_gear": "Emberbrass Gear", "moonsilver_spring": "Moonsilver Spring", "moonsilver_wire": "Moonsilver Wire",
         "crushing_die": "Crushing Die", "plate_die": "Plate Die", "gear_die": "Gear Die", "wire_die": "Wire Die",
         "upgrade_frame": "Upgrade Frame", "speed_upgrade": "Speed Upgrade",
         "efficiency_upgrade": "Efficiency Upgrade", "output_upgrade": "Auto-output Upgrade", "reach_upgrade": "Reach Upgrade"}
ORES = {"emberstone_ore": ("Emberstone Ore", "stone", "emberstone_ore_overlay", "raw_emberstone", True),
        "deepslate_emberstone_ore": ("Deepslate Emberstone Ore", "deepslate", "emberstone_ore_overlay", "raw_emberstone", True),
        "moonsilver_ore": ("Moonsilver Ore", "stone", "moonsilver_ore_overlay", "raw_moonsilver", False)}

# ---------- assets ----------
lang = {"itemGroup.aof_industry": "AOF: Storage and Industry"}
for k, v in ITEMS.items():
    lang[f"item.{M}.{k}"] = v
    w(f"{A}/models/item/{k}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{k}"}})
DIRS = ["down", "up", "north", "south", "west", "east"]
for k, (name, base, ov, raw, glow) in ORES.items():
    lang[f"block.{M}.{k}"] = name
    w(f"{A}/blockstates/{k}.json", {"variants": {"": {"model": f"{M}:block/{k}"}}})
    over = {"texture": "#overlay"}
    if glow: over["forge_data"] = {"block_light": 15, "sky_light": 15}      # the ember clusters glow in the dark
    w(f"{A}/models/block/{k}.json", {
        "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"particle": f"minecraft:block/{base}", "base": f"minecraft:block/{base}", "overlay": f"{M}:block/{ov}"},
        "elements": [
            {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {d: {"texture": "#base", "cullface": d} for d in DIRS}},
            {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {d: dict(over, cullface=d) for d in DIRS}}]})
    w(f"{A}/models/item/{k}.json", {"parent": f"{M}:block/{k}"})
lang.update({
    f"item.{M}.ember_charge.desc": "Burns fifteen times longer than coal.",
})
w(f"{A}/lang/en_us.json", lang)

# ---------- machines ----------
import machines_models
machines_models.write(w, A)
lang.update({"block.aof_industry.hearth_smelter": "Hearth Smelter", "block.aof_industry.mechanical_press": "Mechanical Press",
             "gui.aof_industry.upgrades": "Upgrades", "gui.aof_industry.speed": "%sx speed", "gui.aof_industry.lanes": "%s lanes",
             "gui.aof_industry.fuel": "%sx fuel", "gui.aof_industry.output_on": "auto-out", "gui.aof_industry.output_off": "auto-out",
             "gui.aof_industry.lanes_short": "%s lanes", "gui.aof_industry.die": "Die",
             "gui.aof_industry.crate_speed": "Speed", "gui.aof_industry.crate_reach": "Reach", "gui.aof_industry.empty": "empty"})
w(f"{A}/lang/en_us.json", lang)
MACHINES = ["hearth_smelter", "mechanical_press"] + [f"{t}_{b}" for t in ("iron", "emberbrass", "moonsilver") for b in ("hearth_smelter", "mechanical_press")]
for _t, _n in (("iron", "Iron-bound"), ("emberbrass", "Emberbrass"), ("moonsilver", "Moonsilver")):
    lang[f"block.{M}.{_t}_hearth_smelter"] = f"{_n} Hearth Smelter"; lang[f"block.{M}.{_t}_mechanical_press"] = f"{_n} Mechanical Press"
lang.update({
 "jei.aof_industry.pressing": "Mechanical Press", "jei.aof_industry.seconds": "%ss", "jei.aof_industry.no_die": "no die",
 "jei.aof_industry.info.crate": "A Sorting Crate is Leafy's inbox. Drop things in the top or sides; he sorts them into your chests and leaves anything he isn't sure about in the green bottom row.\n\nCraft it into an Iron-bound crate (iron plates, iron ingots, a barrel and an iron block around it) for more room and more upgrade slots.",
 "jei.aof_industry.info.iron_crate": "Iron-bound Sorting Crate: 81 slots and 2 upgrade slots.\n\nIron-bound and better crates that touch become one depot: when one fills up, the rest goes into the next, up to 16 crates.\n\nCraft the Emberbrass tier around it with Emberbrass plates and gears, a hopper and an Emberbrass ingot.",
 "jei.aof_industry.info.emberbrass_crate": "Emberbrass Sorting Crate: 108 slots and 3 upgrade slots.\n\nIt picks up dropped items within 4 blocks. Each Reach upgrade adds 4 blocks, and Speed makes it pick up faster.\n\nCraft the Moonsilver tier around it with Moonsilver plates, springs and ender pearls.",
 "jei.aof_industry.info.moonsilver_crate": "Moonsilver Sorting Crate: 135 slots and 4 upgrade slots, and it still gathers and joins depots.\n\nTune it with a dyed Moonsilver Tuning Fork: every one of your Moonsilver crates on the same two colours, in the same dimension, shares one inventory. The colours show as gems on the lid. Empty a crate before changing its channel.",
 "jei.aof_industry.info.fork": "Dye each prong in a crafting grid: the first dye colours the left prong, the second the right. A water bucket washes both.\n\nRight-click a Moonsilver Sorting Crate to put it on that channel; sneak-right-click takes it off. Red/blue and blue/red are different channels.",
 "jei.aof_industry.info.reach": "Goes in a Sorting Crate's upgrade panel. Each one widens an Emberbrass or Moonsilver crate's pickup by 4 blocks (up to 4).",
 "jei.aof_industry.info.speed": "Machines: each one makes the work 1.5x faster (up to 4) but burns fuel faster too.\n\nSorting Crates: makes an Emberbrass or Moonsilver crate pick up items faster.",
 "jei.aof_industry.info.smelter": "A furnace that grows. The Hearth Smelter smelts one item at a time at furnace speed; the Iron-bound, Emberbrass and Moonsilver tiers smelt 3, 5 and 7 side by side.\n\nCraft each tier around the one before. Hoppers: top for items, sides for fuel, bottom for the results.",
 "jei.aof_industry.info.press": "Crushes ore, stamps plates, gears and wire, and alloys metals. What it makes depends on the die you give it (or no die).\n\nThe Iron-bound, Emberbrass and Moonsilver tiers press 3, 5 and 7 items per stroke; each item still wears the die and burns its own fuel.",
})
w(f"{A}/lang/en_us.json", lang)
for k in MACHINES:
    w(f"{D}/{M}/loot_tables/blocks/{k}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
        "entries": [{"type": "minecraft:item", "name": f"{M}:{k}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

# ---------- the Sorting Crate ----------
w(f"{A}/models/block/sorting_crate.json", {"parent": "minecraft:block/orientable", "textures": {
    "top": f"{M}:block/sorting_crate_top", "front": f"{M}:block/sorting_crate_front", "side": f"{M}:block/sorting_crate_side"}})
w(f"{A}/models/item/sorting_crate.json", {"parent": f"{M}:block/sorting_crate"})
w(f"{A}/blockstates/sorting_crate.json", {"variants": {f"facing={f}": ({"model": f"{M}:block/sorting_crate_body", "y": y} if y else {"model": f"{M}:block/sorting_crate_body"})
    for f, y in {"north": 0, "east": 90, "south": 180, "west": 270}.items()}})
w(f"{D}/{M}/loot_tables/blocks/sorting_crate.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
    "entries": [{"type": "minecraft:item", "name": f"{M}:sorting_crate", "functions": [{"function": "minecraft:copy_nbt", "source": "block_entity",
        "ops": [{"source": "Upgrades", "target": "BlockEntityTag.Upgrades", "op": "replace"}]}]}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
for _t, _n in (("iron", "Iron-bound"), ("emberbrass", "Emberbrass"), ("moonsilver", "Moonsilver")):
    _b = f"{_t}_sorting_crate"
    w(f"{A}/models/block/{_b}.json", {"parent": "minecraft:block/orientable", "textures": {
        "top": f"{M}:block/{_b}_top", "front": f"{M}:block/{_b}_front", "side": f"{M}:block/{_b}_side"}})
    w(f"{A}/models/item/{_b}.json", {"parent": f"{M}:block/{_b}"})
    w(f"{A}/blockstates/{_b}.json", {"variants": {f"facing={f}": ({"model": f"{M}:block/{_b}_body", "y": y} if y else {"model": f"{M}:block/{_b}_body"})
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    w(f"{D}/{M}/loot_tables/blocks/{_b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
        "entries": [{"type": "minecraft:item", "name": f"{M}:{_b}", "functions": [{"function": "minecraft:copy_nbt", "source": "block_entity",
            "ops": [{"source": "Upgrades", "target": "BlockEntityTag.Upgrades", "op": "replace"}, {"source": "Channel", "target": "BlockEntityTag.Channel", "op": "replace"}]}]}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    lang[f"block.{M}.{_b}"] = f"{_n} Sorting Crate"
# Each crate is a body (the block model, 13 px tall) and a lid (3 px) the renderer lifts when items arrive (Phase 1
# Task 3). The full-cube model stays for the item. Lid faces take the top 3 rows of the side and front textures,
# the body the rest, so a closed crate looks exactly as before.
LID_Y = 13
def crate_parts(b):
    tx = {"top": f"{M}:block/{b}_top", "front": f"{M}:block/{b}_front", "side": f"{M}:block/{b}_side", "particle": f"{M}:block/{b}_side"}
    def box(y0, y1, v0, v1, up, down):
        return {"from": [0, y0, 0], "to": [16, y1, 16], "faces": {
            "north": {"uv": [0, v0, 16, v1], "texture": "#front", **({"cullface": "north"} if True else {})},
            "south": {"uv": [0, v0, 16, v1], "texture": "#side", "cullface": "south"},
            "east": {"uv": [0, v0, 16, v1], "texture": "#side", "cullface": "east"},
            "west": {"uv": [0, v0, 16, v1], "texture": "#side", "cullface": "west"},
            **({"up": up} if up else {}), **({"down": down} if down else {})}}
    w(f"{A}/models/block/{b}_body.json", {"parent": "minecraft:block/block", "textures": tx,
        "elements": [box(0, LID_Y, 16 - LID_Y, 16, {"uv": [0, 0, 16, 16], "texture": "#top"}, {"uv": [0, 0, 16, 16], "texture": "#top", "cullface": "down"})]})
    w(f"{A}/models/block/{b}_lid.json", {"parent": "minecraft:block/block", "textures": tx,
        "elements": [box(LID_Y, 16, 0, 16 - LID_Y, {"uv": [0, 0, 16, 16], "texture": "#top"}, {"uv": [0, 0, 16, 16], "texture": "#top"})]})
for _b in ("sorting_crate", "iron_sorting_crate", "emberbrass_sorting_crate", "moonsilver_sorting_crate"):
    crate_parts(_b)
lang[f"item.{M}.moonsilver_tuning_fork"] = "Moonsilver Tuning Fork"
w(f"{A}/models/item/moonsilver_tuning_fork.json", {"parent": "minecraft:item/handheld", "textures": {
    "layer0": f"{M}:item/moonsilver_tuning_fork", "layer1": f"{M}:item/moonsilver_tuning_fork_prong_a", "layer2": f"{M}:item/moonsilver_tuning_fork_prong_b"}})
lang.update({"tooltip.aof_industry.fork.channel": "Channel: %s / %s", "tooltip.aof_industry.fork.undyed": "undyed",
             "tooltip.aof_industry.fork.use": "Dye each prong in a crafting grid, then use it on a Moonsilver crate. Water clears it.",
             "message.aof_industry.fork.tuned": "Tuned to %s / %s", "message.aof_industry.fork.untuned": "Taken off its channel",
             "message.aof_industry.fork.not_empty": "Empty the crate first", "message.aof_industry.fork.undyed": "Dye both prongs first",
             "message.aof_industry.fork.not_moonsilver": "Only a Moonsilver crate can be tuned", "message.aof_industry.fork.not_tuned": "This crate isn't on a channel",
             "tooltip.aof_industry.crate.channel": "Channel: %s / %s", "config.jade.plugin_aof_industry.crate_channel": "Crate channel"})
lang.update({"block.aof_industry.sorting_crate": "Sorting Crate", "container.aof_industry.sorting_crate": "Sorting Crate",
             "message.aof_industry.crate.poured": "Poured %s stacks into the crate", "message.aof_industry.crate.nothing": "Nothing to pour, or the crate is full",
             "tooltip.aof_industry.crate.unsure_1": "Leafy wasn't sure where this goes.",
             "tooltip.aof_industry.crate.unsure_2": "Put it in the right chest yourself and he'll remember."})
w(f"{A}/lang/en_us.json", lang)

# ---------- loot: silk touch gives the ore, otherwise raw with Fortune like vanilla ores ----------
for k, (name, base, ov, raw, glow) in ORES.items():
    w(f"{D}/{M}/loot_tables/blocks/{k}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{
        "type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": f"{M}:{k}", "conditions": [{"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
            {"type": "minecraft:item", "name": f"{M}:{raw}", "functions": [
                {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                {"function": "minecraft:explosion_decay"}]}]}]}]})

# ---------- tags ----------
def tag(ns, kind, name, values): w(f"{D}/{ns}/tags/{kind}/{name}.json", {"replace": False, "values": values})
ore_ids = [f"{M}:{k}" for k in ORES]
tag("minecraft", "blocks", "mineable/pickaxe", ore_ids + [f"{M}:{k}" for k in MACHINES])
tag("minecraft", "blocks", "needs_iron_tool", ore_ids)
for kind in ("blocks", "items"):
    tag("forge", kind, "ores", ["#forge:ores/emberstone", "#forge:ores/moonsilver"])
    tag("forge", kind, "ores/emberstone", [f"{M}:emberstone_ore", f"{M}:deepslate_emberstone_ore"])
    tag("forge", kind, "ores/moonsilver", [f"{M}:moonsilver_ore"])
    tag("forge", kind, "ores_in_ground/stone", [f"{M}:emberstone_ore", f"{M}:moonsilver_ore"])
    tag("forge", kind, "ores_in_ground/deepslate", [f"{M}:deepslate_emberstone_ore"])
tag("forge", "items", "raw_materials", ["#forge:raw_materials/emberstone", "#forge:raw_materials/moonsilver"])
tag("forge", "items", "raw_materials/emberstone", [f"{M}:raw_emberstone"])
tag("forge", "items", "raw_materials/moonsilver", [f"{M}:raw_moonsilver"])
tag("forge", "items", "ingots", ["#forge:ingots/emberbrass", "#forge:ingots/moonsilver"])
tag("forge", "items", "ingots/emberbrass", [f"{M}:emberbrass_ingot"])
tag("forge", "items", "ingots/moonsilver", [f"{M}:moonsilver_ingot"])
tag("forge", "items", "plates", ["#forge:plates/iron", "#forge:plates/emberbrass", "#forge:plates/moonsilver"])
for m in ("iron", "emberbrass", "moonsilver"): tag("forge", "items", f"plates/{m}", [f"{M}:{m}_plate"])
tag("forge", "items", "gears", ["#forge:gears/emberbrass"]); tag("forge", "items", "gears/emberbrass", [f"{M}:emberbrass_gear"])
tag("forge", "items", "dusts", ["#forge:dusts/ember"]); tag("forge", "items", "dusts/ember", [f"{M}:ember_dust"])
tag("forge", "items", "wires", ["#forge:wires/moonsilver"]); tag("forge", "items", "wires/moonsilver", [f"{M}:moonsilver_wire"])
CRATES = [f"{M}:sorting_crate", f"{M}:iron_sorting_crate", f"{M}:emberbrass_sorting_crate", f"{M}:moonsilver_sorting_crate"]
tag("minecraft", "blocks", "mineable/axe", CRATES)
tag("aof_buddies", "blocks", "leafy_inbox", CRATES)     # how Leafy (Buddies & Bosses) finds it, with no code link
tag(M, "items", "dies", [f"{M}:crushing_die", f"{M}:plate_die", f"{M}:gear_die", f"{M}:wire_die"])
tag(M, "items", "upgrades", [f"{M}:speed_upgrade", f"{M}:efficiency_upgrade", f"{M}:output_upgrade", f"{M}:reach_upgrade"])

# ---------- worldgen ----------
def target(tag_, block): return {"target": {"predicate_type": "minecraft:tag_match", "tag": tag_}, "state": {"Name": block}}
w(f"{D}/{M}/worldgen/configured_feature/emberstone_ore.json", {"type": "minecraft:ore", "config": {"size": 8, "discard_chance_on_air_exposure": 0.0, "targets": [
    target("minecraft:stone_ore_replaceables", f"{M}:emberstone_ore"), target("minecraft:deepslate_ore_replaceables", f"{M}:deepslate_emberstone_ore")]}})
w(f"{D}/{M}/worldgen/configured_feature/moonsilver_ore.json", {"type": "minecraft:ore", "config": {"size": 7, "discard_chance_on_air_exposure": 0.0, "targets": [
    target("minecraft:stone_ore_replaceables", f"{M}:moonsilver_ore")]}})
w(f"{D}/{M}/worldgen/placed_feature/emberstone_ore.json", {"feature": f"{M}:emberstone_ore", "placement": [
    {"type": "minecraft:count", "count": 4}, {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid", "min_inclusive": {"absolute": -48}, "max_inclusive": {"absolute": 16}}},
    {"type": "minecraft:biome"}]})
w(f"{D}/{M}/worldgen/placed_feature/moonsilver_ore.json", {"feature": f"{M}:moonsilver_ore", "placement": [
    {"type": "minecraft:count", "count": 12}, {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": 80}, "max_inclusive": {"absolute": 256}}},
    {"type": "minecraft:biome"}]})
w(f"{D}/{M}/forge/biome_modifier/add_ores.json", {"type": "forge:add_features", "biomes": "#minecraft:is_overworld",
    "features": [f"{M}:emberstone_ore", f"{M}:moonsilver_ore"], "step": "underground_ores"})

# ---------- recipes ----------
R = f"{D}/{M}/recipes"
def item(i, n=1): return {"item": i if ":" in i else f"{M}:{i}", **({"count": n} if n > 1 else {})}
def ing(x): return {"tag": x[1:]} if x.startswith("#") else {"item": x if ":" in x else f"{M}:{x}"}
def press(name, die, inputs, result, n=1, time=100):
    r = {"type": f"{M}:pressing", "inputs": [{"ingredient": ing(i), "count": c} for i, c in inputs], "result": item(result, n), "time": time}
    if die: r["die"] = ing(die)
    w(f"{R}/pressing/{name}.json", r)
press("crushing_emberstone", "crushing_die", [("raw_emberstone", 1)], "ember_dust")
press("ember_charge", None, [("ember_dust", 1), ("#minecraft:coals", 1)], "ember_charge", 2, 160)
press("emberbrass", None, [("#forge:ingots/copper", 2), ("#forge:ingots/gold", 1), ("ember_dust", 1)], "emberbrass_ingot", 2, 200)
press("iron_plate", "plate_die", [("#forge:ingots/iron", 1)], "iron_plate")
press("emberbrass_plate", "plate_die", [("emberbrass_ingot", 1)], "emberbrass_plate")
press("moonsilver_plate", "plate_die", [("moonsilver_ingot", 1)], "moonsilver_plate")
press("emberbrass_gear", "gear_die", [("emberbrass_ingot", 2)], "emberbrass_gear")
press("moonsilver_wire", "wire_die", [("moonsilver_ingot", 1)], "moonsilver_wire", 2)
press("moonsilver_spring", "wire_die", [("moonsilver_wire", 2)], "moonsilver_spring")
for kind, t in (("smelting", 200), ("blasting", 100)):
    w(f"{R}/moonsilver_ingot_from_{kind}.json", {"type": f"minecraft:{kind}", "ingredient": {"item": f"{M}:raw_moonsilver"},
        "result": f"{M}:moonsilver_ingot", "experience": 0.7, "cookingtime": t})
def shaped(name, pattern, key, result, n=1):
    w(f"{R}/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
        "key": {k: ing(v) for k, v in key.items()}, "result": item(result, n)})
def tier(name, pattern, key, result):
    """Mekanism-style tier recipe: the previous tier sits in the middle (C) and keeps its upgrades/channel/die."""
    assert pattern[1][1] == "C"
    w(f"{R}/{name}.json", {"type": f"{M}:crate_upgrade", "category": "misc", "pattern": pattern,
        "key": {k: ing(v) for k, v in key.items()}, "result": item(result)})
tier("iron_sorting_crate", ["PIP", "BCK", "PIP"], {"P": "#forge:plates/iron", "I": "#forge:ingots/iron", "B": "minecraft:barrel",
     "K": "minecraft:iron_block", "C": "sorting_crate"}, "iron_sorting_crate")
tier("emberbrass_sorting_crate", ["PGP", "HCE", "PGP"], {"P": "emberbrass_plate", "G": "emberbrass_gear", "H": "minecraft:hopper",
     "E": "emberbrass_ingot", "C": "iron_sorting_crate"}, "emberbrass_sorting_crate")
tier("moonsilver_sorting_crate", ["PSP", "ECE", "PSP"], {"P": "moonsilver_plate", "S": "moonsilver_spring", "E": "minecraft:ender_pearl",
     "C": "emberbrass_sorting_crate"}, "moonsilver_sorting_crate")
shaped("moonsilver_tuning_fork", [" M ", " M ", " A "], {"M": "moonsilver_ingot", "A": "minecraft:amethyst_shard"}, "moonsilver_tuning_fork")
w(f"{R}/fork_dye.json", {"type": f"{M}:fork_dye", "category": "misc"})
# machine tiers (Mekanism-style: the previous tier in the middle)
tier("iron_hearth_smelter", ["PIP", "BCK", "PIP"], {"P": "#forge:plates/iron", "I": "#forge:ingots/iron", "B": "minecraft:blast_furnace",
     "K": "minecraft:iron_block", "C": "hearth_smelter"}, "iron_hearth_smelter")
tier("emberbrass_hearth_smelter", ["PGP", "DCD", "PGP"], {"P": "emberbrass_plate", "G": "emberbrass_gear", "D": "ember_dust", "C": "iron_hearth_smelter"}, "emberbrass_hearth_smelter")
tier("moonsilver_hearth_smelter", ["PSP", "ECE", "PSP"], {"P": "moonsilver_plate", "S": "moonsilver_spring", "E": "minecraft:ender_pearl",
     "C": "emberbrass_hearth_smelter"}, "moonsilver_hearth_smelter")
tier("iron_mechanical_press", ["PIP", "BCK", "PIP"], {"P": "#forge:plates/iron", "I": "#forge:ingots/iron", "B": "minecraft:piston",
     "K": "minecraft:iron_block", "C": "mechanical_press"}, "iron_mechanical_press")
tier("emberbrass_mechanical_press", ["PGP", "DCD", "PGP"], {"P": "emberbrass_plate", "G": "emberbrass_gear", "D": "ember_dust", "C": "iron_mechanical_press"}, "emberbrass_mechanical_press")
tier("moonsilver_mechanical_press", ["PSP", "ECE", "PSP"], {"P": "moonsilver_plate", "S": "moonsilver_spring", "E": "minecraft:ender_pearl",
     "C": "emberbrass_mechanical_press"}, "moonsilver_mechanical_press")
shaped("crushing_die", ["FIF", "III"], {"F": "minecraft:flint", "I": "#forge:ingots/iron"}, "crushing_die")
shaped("plate_die", ["SSS", "III"], {"S": "minecraft:smooth_stone", "I": "#forge:ingots/iron"}, "plate_die")
shaped("gear_die", [" I ", "ICI", " I "], {"C": "#forge:ingots/copper", "I": "#forge:ingots/iron"}, "gear_die")
shaped("wire_die", ["ISI", "III"], {"S": "minecraft:string", "I": "#forge:ingots/iron"}, "wire_die")
shaped("upgrade_frame", ["NPN", "PMP", "NPN"], {"N": "minecraft:iron_nugget", "P": "#forge:plates/iron", "M": "#forge:plates/moonsilver"}, "upgrade_frame")
shaped("speed_upgrade", ["RSR", "WFW", "RSR"], {"R": "minecraft:sugar", "S": "moonsilver_spring", "W": "moonsilver_wire", "F": "upgrade_frame"}, "speed_upgrade")
shaped("efficiency_upgrade", ["DBD", "PFP", "DBD"], {"D": "ember_dust", "B": "minecraft:blaze_powder", "P": "emberbrass_plate", "F": "upgrade_frame"}, "efficiency_upgrade")
shaped("reach_upgrade", [" Y ", "AFA", " W "], {"Y": "minecraft:spyglass", "A": "minecraft:amethyst_shard", "W": "moonsilver_wire", "F": "upgrade_frame"}, "reach_upgrade")
shaped("output_upgrade", [" H ", "PFP", " R "], {"H": "minecraft:hopper", "P": "#forge:plates/iron", "F": "upgrade_frame", "R": "minecraft:redstone"}, "output_upgrade")
shaped("mechanical_press", ["III", "PCP", "SSS"], {"I": "#forge:ingots/iron", "P": "minecraft:piston", "C": "minecraft:crafting_table", "S": "minecraft:smooth_stone"}, "mechanical_press")
shaped("hearth_smelter", ["PEP", "PFP", "BBB"], {"P": "#forge:plates/iron", "E": "#forge:plates/emberbrass", "F": "minecraft:furnace", "B": "minecraft:bricks"}, "hearth_smelter")
w(f"{R}/sorting_crate.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["LPL", "PCP", "LPL"],
    "key": {"L": {"tag": "minecraft:leaves"}, "P": {"tag": "minecraft:planks"}, "C": {"item": "minecraft:chest"}}, "result": {"item": f"{M}:sorting_crate"}})
w(f"{R}/sorting_crate_from_buddies.json", {"conditions": [{"type": "forge:mod_loaded", "modid": "aof_buddies"}],
    "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [{"item": "aof_buddies:sorting_crate"}], "result": {"item": f"{M}:sorting_crate"}})
print("generated", sum(len(f) for _, _, f in os.walk(ROOT)), "files under res/")

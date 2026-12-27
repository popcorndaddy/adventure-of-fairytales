"""Writes the data for Mystical Bees' batch 1 wild nests (Bloom, Glow, Frost, Gale) and the Frost Bloom's place in the
world, following the Meadow Nest's hand-made files. Java registers the blocks (nests/WildNest.java); this writes models,
blockstates, loot, tags, worldgen and the nests' Productive Bees spawning recipes.

    python3 tools/mb_nests.py
"""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "mysticalbees-mod/res"
ASSETS = RES / "assets/mysticalbees"
DATA = RES / "data"

# the Moon Bee's and the Moonpetal's mountains (both only from y 120 up, checked in code)
MOON_BIOMES = ["minecraft:jagged_peaks", "minecraft:frozen_peaks", "minecraft:stony_peaks", "minecraft:snowy_slopes",
               "minecraft:grove", "minecraft:meadow"]
# nest -> (bee, biomes, cave nest?, name, tooltip)
NESTS = {
    "bloom_nest": ("bloom_bee", ["minecraft:flower_forest"], False, "Bloom Nest",
                   "A wild nest of Bloom Bees, found on the grass in flower forests. Catch its bees with a bee cage; once "
                   "they're all gone, a new bee moves in after a while."),
    "glow_nest": ("glow_bee", ["minecraft:lush_caves"], True, "Glow Nest",
                  "A wild nest of Glow Bees, found hanging from the ceilings of lush caves. It gives off a soft light. "
                  "Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."),
    "rime_nest": ("rime_bee", ["minecraft:snowy_slopes", "minecraft:ice_spikes", "minecraft:frozen_peaks"], False,
                   "Rime Nest", "A wild nest of Rime Bees, found on snow and ice in snowy slopes, ice spikes and "
                   "frozen peaks. Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."),
    "gale_nest": ("gale_bee", ["minecraft:windswept_hills", "minecraft:stony_peaks"], False, "Gale Nest",
                  "A wild nest of Gale Bees, found on bare stone in windswept hills and stony peaks. Catch its bees with "
                  "a bee cage; once they're all gone, a new bee moves in after a while."),
    # batch 2 (owner, 22 Dec); the Ember Bee has no nest. "Cave" here means the nest finds its own floor (Nether, deep dark)
    "cinder_nest": ("cinder_bee", ["minecraft:nether_wastes", "minecraft:basalt_deltas"], True, "Cinder Nest",
                    "A wild nest of Cinder Bees, found on netherrack and basalt in nether wastes and basalt deltas. Its "
                    "holes glow like embers. Catch its bees with a bee cage; once they're all gone, a new bee moves in "
                    "after a while."),
    "grave_nest": ("grave_bee", ["minecraft:soul_sand_valley"], True, "Grave Nest",
                   "A wild nest of Grave Bees, found on soul soil in soul sand valleys. Catch its bees with a bee cage; "
                   "once they're all gone, a new bee moves in after a while."),
    "echo_nest": ("echo_bee", ["minecraft:deep_dark", {"id": "deeperdarker:deeplands", "required": False},
                               {"id": "deeperdarker:echoing_forest", "required": False},
                               {"id": "deeperdarker:overcast_columns", "required": False},
                               {"id": "deeperdarker:blooming_caverns", "required": False}], True, "Echo Nest",
                  "A wild nest of Echo Bees, found on sculk in the deep dark (and in Deeper and Darker's Otherside). "
                  "Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."),
    # batch 3 (owner, 22 Dec): a geode nest, only high on mountains (y 120 and up, WildNestFeature HIGH_GROUND)
    "moon_nest": ("moon_bee", MOON_BIOMES, False, "Moon Nest",
                  "A wild nest of Moon Bees, a little geode found high on mountain peaks and slopes, above y 120. Its "
                  "bees only come out at night. Catch its bees with a bee cage; once they're all gone, a new bee moves "
                  "in after a while."),
    # phase 6 (approved 13 Dec): on top of the Aether's aerclouds, only with the Aether (ids from its 1.20.1 source)
    "thunder_nest": ("thunder_bee", [{"id": f"aether:{b}", "required": False} for b in
                                     ("skyroot_meadow", "skyroot_grove", "skyroot_woodland", "skyroot_forest")], False,
                     "Thunder Nest", "A wild nest of Thunder Bees, built from packed storm cloud and found on top of the "
                     "Aether's clouds. Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."),
}
# rework batch 3 (owner, 27 Dec: "the nests look good"): each set bee's rare nest; written by hand into NESTS_B3 so the
# Frost Nest's optional biomes stay optional
NESTS.update({n: v for n, v in __import__("json").loads(r'''{"ember_nest": ["ember_bee", ["minecraft:basalt_deltas"], true, "Ember Nest", "A rare wild nest of Ember Bees, found on basalt in the basalt deltas. Glowing cracks run through its basalt. Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."], "frost_nest": ["frost_bee", [{"id": "twilightforest:snowy_forest", "required": false}, {"id": "twilightforest:glacier", "required": false}, {"id": "aquamirae:ice_maze", "required": false}], false, "Frost Nest", "A rare wild nest of Frost Bees, found on snow and ice in the Twilight Forest's snowy forest and glacier, and in Aquamirae's Ice Maze. Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."], "grove_nest": ["grove_bee", ["minecraft:lush_caves"], true, "Grove Nest", "A rare wild nest of Grove Bees, found hanging among the roots on lush cave ceilings. Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."], "wraith_nest": ["wraith_bee", ["minecraft:soul_sand_valley"], true, "Wraith Nest", "A rare wild nest of Wraith Bees, found on soul soil in soul sand valleys. Its cells glow with soul light. Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."]}''').items()})
FROST_BLOOM_BIOMES = ["minecraft:snowy_plains", "minecraft:snowy_slopes", "minecraft:ice_spikes", "minecraft:frozen_peaks",
                      "minecraft:snowy_taiga", "minecraft:grove"]


def W(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def merge_values(path: Path, values):
    obj = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    for v in values:
        if v not in obj["values"]:
            obj["values"].append(v)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def nest(name, bee, biomes, cave):
    tex = lambda face: f"mysticalbees:block/{name}_{face}"
    W(ASSETS / f"blockstates/{name}.json", {"variants": {
        "facing=north": {"model": f"mysticalbees:block/{name}"},
        "facing=south": {"model": f"mysticalbees:block/{name}", "y": 180},
        "facing=west": {"model": f"mysticalbees:block/{name}", "y": 270},
        "facing=east": {"model": f"mysticalbees:block/{name}", "y": 90},
        "facing=up": {"model": f"mysticalbees:block/{name}_upright"},
        "facing=down": {"model": f"mysticalbees:block/{name}_hanging"}}})
    W(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {
        "front": tex("front"), "side": tex("side"), "top": tex("top"), "bottom": tex("bottom")}})
    for model, down, up in ((f"{name}_hanging", tex("front"), tex("top")), (f"{name}_upright", tex("bottom"), tex("front"))):
        W(ASSETS / f"models/block/{model}.json", {"parent": "minecraft:block/cube", "textures": {
            "particle": tex("side"), "down": down, "up": up,
            "north": tex("side"), "south": tex("side"), "west": tex("side"), "east": tex("side")}})
    W(ASSETS / f"models/item/{name}.json", {"parent": f"mysticalbees:block/{name}"})
    W(DATA / f"mysticalbees/loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": f"mysticalbees:{name}", "functions": [{"function": "minecraft:copy_nbt",
        "source": "block_entity", "ops": [{"source": "BeeList", "target": "BlockEntityTag.BeeList", "op": "replace"}]}]}]}]})
    W(DATA / f"mysticalbees/recipes/bee_spawning/{name}.json", {"type": "productivebees:bee_spawning",
        "ingredient": {"item": f"mysticalbees:{name}"}, "biomes": f"#mysticalbees:has_{name}",
        "results": [{"bee": f"mysticalbees:{bee}"}]})
    W(DATA / f"mysticalbees/tags/worldgen/biome/has_{name}.json", {"replace": False, "values": biomes})
    W(DATA / f"mysticalbees/forge/biome_modifier/{name}.json", {"type": "forge:add_features",
        "biomes": f"#mysticalbees:has_{name}", "features": f"mysticalbees:{name}",
        "step": "underground_decoration" if cave else "vegetal_decoration"})
    W(DATA / f"mysticalbees/worldgen/configured_feature/{name}.json", {"type": f"mysticalbees:{name}", "config": {}})
    # a cave nest finds its own spot underground (WildNestFeature.caveCeilingTries), so no heightmap or biome filter
    placement = [{"type": "minecraft:count", "count": 1}, {"type": "minecraft:in_square"}]
    if not cave:
        placement += [{"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}]
    W(DATA / f"mysticalbees/worldgen/placed_feature/{name}.json", {"feature": f"mysticalbees:{name}", "placement": placement})


def frost_bloom():
    W(DATA / "mysticalbees/loot_tables/blocks/frost_bloom.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": "mysticalbees:frost_bloom"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    W(DATA / "mysticalbees/loot_tables/blocks/potted_frost_bloom.json", {"type": "minecraft:block", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:flower_pot"}],
         "conditions": [{"condition": "minecraft:survives_explosion"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "mysticalbees:frost_bloom"}],
         "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    W(ASSETS / "blockstates/potted_frost_bloom.json", {"variants": {"": {"model": "mysticalbees:block/potted_frost_bloom"}}})
    W(ASSETS / "models/block/potted_frost_bloom.json", {"parent": "minecraft:block/flower_pot_cross",
        "render_type": "minecraft:cutout", "textures": {"plant": "mysticalbees:block/frost_bloom"}})
    # a small patch, like vanilla's flowers, in frozen biomes only (owner, 20 Dec)
    W(DATA / "mysticalbees/worldgen/configured_feature/frost_bloom_patch.json", {"type": "minecraft:flower", "config": {
        "tries": 24, "xz_spread": 4, "y_spread": 2, "feature": {"feature": {"type": "minecraft:simple_block", "config": {
            "to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": "mysticalbees:frost_bloom"}}}},
            "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of",
                "predicates": [{"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
                               {"type": "minecraft:would_survive", "state": {"Name": "mysticalbees:frost_bloom"}}]}}]}}})
    W(DATA / "mysticalbees/worldgen/placed_feature/frost_bloom_patch.json", {"feature": "mysticalbees:frost_bloom_patch",
        "placement": [{"type": "minecraft:rarity_filter", "chance": 12}, {"type": "minecraft:in_square"},
                      {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}]})
    W(DATA / "mysticalbees/tags/worldgen/biome/has_frost_bloom.json", {"replace": False, "values": FROST_BLOOM_BIOMES})
    W(DATA / "mysticalbees/forge/biome_modifier/frost_bloom_patch.json", {"type": "forge:add_features",
        "biomes": "#mysticalbees:has_frost_bloom", "features": "mysticalbees:frost_bloom_patch", "step": "vegetal_decoration"})
    # like every vanilla flower, it crafts into dye (no dead ends, briefing rule 27)
    W(DATA / "mysticalbees/recipes/light_blue_dye_from_frost_bloom.json", {"type": "minecraft:crafting_shapeless",
        "group": "light_blue_dye", "ingredients": [{"item": "mysticalbees:frost_bloom"}],
        "result": {"item": "minecraft:light_blue_dye"}})
    merge_values(DATA / "minecraft/tags/blocks/flower_pots.json", ["mysticalbees:potted_frost_bloom"])
    merge_values(DATA / "minecraft/tags/blocks/small_flowers.json", ["mysticalbees:frost_bloom"])
    merge_values(DATA / "minecraft/tags/items/small_flowers.json", ["mysticalbees:frost_bloom"])


# the batch 2 flowers (owner, 20 Dec: each grows wild only in its own place; 22 Dec: with a faint glow)
GLOW_FLOWERS = {
    "emberbell": ("Emberbell", ["minecraft:nether_wastes", "minecraft:basalt_deltas"], "nether", "orange_dye",
                  "The Cinder and Ember Bees' flower. Grows wild only in nether wastes and basalt deltas, and glows faintly. "
                  "In the Overworld it takes root beside fire or lava."),
    "echo_bloom": ("Echo Bloom", ["minecraft:deep_dark"], "deep", "cyan_dye",
                   "The Echo Bee's flower. Grows wild only in the deep dark, on sculk and deepslate, and glows faintly. "
                   "It sways when a sculk sensor near it goes off."),
}


def lean_model(name):
    """A cross flower leaning toward the south (two upright planes tilted 22.5 degrees): the Echo Bloom's sway."""
    plane = lambda frm, to, faces: {"from": frm, "to": to, "shade": False,
        "rotation": {"origin": [8, 0, 8], "axis": "x", "angle": 22.5, "rescale": False},
        "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#cross"} for f in faces}}
    return {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
            "textures": {"particle": f"mysticalbees:block/{name}", "cross": f"mysticalbees:block/{name}"},
            "elements": [plane([0.8, 0, 8], [15.2, 16, 8], ["north", "south"]), plane([8, 0, 0.8], [8, 16, 15.2], ["west", "east"])]}


def glow_flower(name, title, biomes, where, dye):
    if name == "echo_bloom":   # phase 4: sways (left, right, left, right) when a sculk sensor near it fires
        lean = {"model": f"mysticalbees:block/{name}_lean"}
        W(ASSETS / f"blockstates/{name}.json", {"variants": {"sway=0": {"model": f"mysticalbees:block/{name}"},
            "sway=1": lean, "sway=2": dict(lean, y=180), "sway=3": lean, "sway=4": dict(lean, y=180)}})
        W(ASSETS / f"models/block/{name}_lean.json", lean_model(name))
    else:
        W(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"mysticalbees:block/{name}"}}})
    W(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
        "textures": {"cross": f"mysticalbees:block/{name}"}})
    W(ASSETS / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"mysticalbees:block/{name}"}})
    W(ASSETS / f"blockstates/potted_{name}.json", {"variants": {"": {"model": f"mysticalbees:block/potted_{name}"}}})
    W(ASSETS / f"models/block/potted_{name}.json", {"parent": "minecraft:block/flower_pot_cross",
        "render_type": "minecraft:cutout", "textures": {"plant": f"mysticalbees:block/{name}"}})
    W(DATA / f"mysticalbees/loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": f"mysticalbees:{name}"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    W(DATA / f"mysticalbees/loot_tables/blocks/potted_{name}.json", {"type": "minecraft:block", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:flower_pot"}],
         "conditions": [{"condition": "minecraft:survives_explosion"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"mysticalbees:{name}"}],
         "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    W(DATA / f"mysticalbees/worldgen/configured_feature/{name}_patch.json", {"type": "minecraft:flower", "config": {
        "tries": 24, "xz_spread": 4, "y_spread": 2, "feature": {"feature": {"type": "minecraft:simple_block", "config": {
            "to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": f"mysticalbees:{name}"}}}},
            "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of",
                "predicates": [{"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
                               {"type": "minecraft:would_survive", "state": {"Name": f"mysticalbees:{name}"}}]}}]}}})
    if where == "nether":   # the Nether has a roof: try every floor layer, as vanilla's nether plants do
        placement = [{"type": "minecraft:rarity_filter", "chance": 4}, {"type": "minecraft:count_on_every_layer", "count": 1},
                     {"type": "minecraft:biome"}]
    else:                   # underground: a point in the deep dark's height, then down to the floor
        placement = [{"type": "minecraft:rarity_filter", "chance": 2}, {"type": "minecraft:in_square"},
                     {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
                      "min_inclusive": {"absolute": -56}, "max_inclusive": {"absolute": 0}}},
                     {"type": "minecraft:environment_scan", "direction_of_search": "down", "max_steps": 12,
                      "target_condition": {"type": "minecraft:solid"},
                      "allowed_search_condition": {"type": "minecraft:matching_blocks", "blocks": ["minecraft:air", "minecraft:cave_air"]}},
                     {"type": "minecraft:random_offset", "xz_spread": 0, "y_spread": 1},
                     {"type": "minecraft:biome"}]
    W(DATA / f"mysticalbees/worldgen/placed_feature/{name}_patch.json", {"feature": f"mysticalbees:{name}_patch",
        "placement": placement})
    W(DATA / f"mysticalbees/tags/worldgen/biome/has_{name}.json", {"replace": False, "values": biomes})
    W(DATA / f"mysticalbees/forge/biome_modifier/{name}_patch.json", {"type": "forge:add_features",
        "biomes": f"#mysticalbees:has_{name}", "features": f"mysticalbees:{name}_patch", "step": "vegetal_decoration"})
    W(DATA / f"mysticalbees/recipes/{dye}_from_{name}.json", {"type": "minecraft:crafting_shapeless", "group": dye,
        "ingredients": [{"item": f"mysticalbees:{name}"}], "result": {"item": f"minecraft:{dye}"}})
    merge_values(DATA / "minecraft/tags/blocks/flower_pots.json", [f"mysticalbees:potted_{name}"])
    merge_values(DATA / "minecraft/tags/blocks/small_flowers.json", [f"mysticalbees:{name}"])
    merge_values(DATA / "minecraft/tags/items/small_flowers.json", [f"mysticalbees:{name}"])


def moonpetal():
    """The Moon Bee's flower (batch 3): three looks by the time of day, wild only high on mountains, potted, dye."""
    W(ASSETS / "blockstates/moonpetal.json", {"variants": {
        "bloom=closed": {"model": "mysticalbees:block/moonpetal_closed"},
        "bloom=half": {"model": "mysticalbees:block/moonpetal_half"},
        "bloom=open": {"model": "mysticalbees:block/moonpetal"}}})
    for model in ("moonpetal", "moonpetal_closed", "moonpetal_half"):
        W(ASSETS / f"models/block/{model}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
            "textures": {"cross": f"mysticalbees:block/{model}"}})
    W(ASSETS / "models/item/moonpetal.json", {"parent": "minecraft:item/generated",
        "textures": {"layer0": "mysticalbees:block/moonpetal"}})
    W(DATA / "mysticalbees/loot_tables/blocks/moonpetal.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": "mysticalbees:moonpetal"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    W(DATA / "mysticalbees/loot_tables/blocks/potted_moonpetal.json", {"type": "minecraft:block", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:flower_pot"}],
         "conditions": [{"condition": "minecraft:survives_explosion"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "mysticalbees:moonpetal"}],
         "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    W(ASSETS / "blockstates/potted_moonpetal.json", {"variants": {"": {"model": "mysticalbees:block/potted_moonpetal"}}})
    W(ASSETS / "models/block/potted_moonpetal.json", {"parent": "minecraft:block/flower_pot_cross",
        "render_type": "minecraft:cutout", "textures": {"plant": "mysticalbees:block/moonpetal_half"}})
    W(DATA / "mysticalbees/worldgen/configured_feature/moonpetal_patch.json", {"type": "mysticalbees:moonpetal_patch", "config": {}})
    W(DATA / "mysticalbees/worldgen/placed_feature/moonpetal_patch.json", {"feature": "mysticalbees:moonpetal_patch",
        "placement": [{"type": "minecraft:rarity_filter", "chance": 6}, {"type": "minecraft:in_square"},
                      {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}]})
    W(DATA / "mysticalbees/tags/worldgen/biome/has_moonpetal.json", {"replace": False, "values": MOON_BIOMES})
    W(DATA / "mysticalbees/forge/biome_modifier/moonpetal_patch.json", {"type": "forge:add_features",
        "biomes": "#mysticalbees:has_moonpetal", "features": "mysticalbees:moonpetal_patch", "step": "vegetal_decoration"})
    W(DATA / "mysticalbees/recipes/purple_dye_from_moonpetal.json", {"type": "minecraft:crafting_shapeless",
        "group": "purple_dye", "ingredients": [{"item": "mysticalbees:moonpetal"}], "result": {"item": "minecraft:purple_dye"}})
    merge_values(DATA / "minecraft/tags/blocks/flower_pots.json", ["mysticalbees:potted_moonpetal"])
    merge_values(DATA / "minecraft/tags/blocks/small_flowers.json", ["mysticalbees:moonpetal"])
    merge_values(DATA / "minecraft/tags/items/small_flowers.json", ["mysticalbees:moonpetal"])


def main():
    lang_p = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_p.read_text())
    for name, (bee, biomes, cave, title, tip) in NESTS.items():
        nest(name, bee, biomes, cave)
        lang[f"block.mysticalbees.{name}"] = title
        lang[f"tooltip.mysticalbees.{name}"] = tip
    lang["block.mysticalbees.potted_frost_bloom"] = "Potted Frost Bloom"
    lang["block.mysticalbees.moonpetal"] = "Moonpetal"
    lang["block.mysticalbees.potted_moonpetal"] = "Potted Moonpetal"
    lang["tooltip.mysticalbees.moonpetal"] = ("Grows wild only high on mountains. Opens at night and glows faintly. Moon Bees "
                                              "use it as their flower. Within 3 blocks of a hive it calms the bees one step, from Unhappy to "
                                              "uneasy or from uneasy to content, and keeps Grave Bees' neighbours from minding them.")
    for name, (title, biomes, where, dye, tip) in GLOW_FLOWERS.items():
        glow_flower(name, title, biomes, where, dye)
        lang[f"block.mysticalbees.{name}"] = title
        lang[f"block.mysticalbees.potted_{name}"] = f"Potted {title}"
        lang[f"tooltip.mysticalbees.{name}"] = tip
    lang_p.write_text(json.dumps(lang, indent=1, ensure_ascii=False) + "\n")
    merge_values(DATA / "mysticalbees/tags/blocks/bee_homes.json", [f"mysticalbees:{n}" for n in NESTS])
    merge_values(DATA / "minecraft/tags/blocks/mineable/axe.json", [f"mysticalbees:{n}" for n in NESTS])
    bz = DATA / "the_bumblezone/tags/blocks/dimension_teleportation/forced_allowed_teleportable_blocks.json"
    obj = json.loads(bz.read_text())
    for n in NESTS:
        entry = {"id": f"mysticalbees:{n}", "required": False}
        if entry not in obj["values"]:
            obj["values"].append(entry)
    bz.write_text(json.dumps(obj, indent=2) + "\n")
    frost_bloom()
    moonpetal()
    print("ok:", ", ".join(NESTS), "and the Frost Bloom, Moonpetal,", ", ".join(GLOW_FLOWERS))


if __name__ == "__main__":
    main()

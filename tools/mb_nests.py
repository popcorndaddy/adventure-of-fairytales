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

# nest -> (bee, biomes, cave nest?, name, tooltip)
NESTS = {
    "bloom_nest": ("bloom_bee", ["minecraft:flower_forest"], False, "Bloom Nest",
                   "A wild nest of Bloom Bees, found on the grass in flower forests. Catch its bees with a bee cage; once "
                   "they're all gone, a new bee moves in after a while."),
    "glow_nest": ("glow_bee", ["minecraft:lush_caves"], True, "Glow Nest",
                  "A wild nest of Glow Bees, found hanging from the ceilings of lush caves. It gives off a soft light. "
                  "Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."),
    "frost_nest": ("frost_bee", ["minecraft:snowy_slopes", "minecraft:ice_spikes", "minecraft:frozen_peaks"], False,
                   "Frost Nest", "A wild nest of Frost Bees, found on snow and ice in snowy slopes, ice spikes and "
                   "frozen peaks. Catch its bees with a bee cage; once they're all gone, a new bee moves in after a while."),
    "gale_nest": ("gale_bee", ["minecraft:windswept_hills", "minecraft:stony_peaks"], False, "Gale Nest",
                  "A wild nest of Gale Bees, found on bare stone in windswept hills and stony peaks. Catch its bees with "
                  "a bee cage; once they're all gone, a new bee moves in after a while."),
}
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


def main():
    lang_p = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_p.read_text())
    for name, (bee, biomes, cave, title, tip) in NESTS.items():
        nest(name, bee, biomes, cave)
        lang[f"block.mysticalbees.{name}"] = title
        lang[f"tooltip.mysticalbees.{name}"] = tip
    lang["block.mysticalbees.potted_frost_bloom"] = "Potted Frost Bloom"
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
    print("ok:", ", ".join(NESTS), "and the Frost Bloom")


if __name__ == "__main__":
    main()

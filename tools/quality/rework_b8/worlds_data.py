"""Rework batch 9's world data, each checked against the mod's own 1.20.1 files:
- Bumblezone (TelepathicGrunt/Bumblezone 1.20-Arch, 7.20.3): the Bee Queen trades for our combs (bz_bee_queen_trades, whose
  rewards take an item id and count only, so no caged bee), and veins of our configurable bees' combs in the hive walls,
  made the way Bumblezone makes Productive Bees' own (the_bumblezone:blockentity_combs, listed in its
  productive_bees_combs placed-feature tag, which its own biome modifier adds to the dimension).
- Productive Bees' coarse dirt nest (its only overworld nest listed by vanilla biome names) in the matching Biomes O' Plenty
  and Oh The Biomes We've Gone biomes. Every other Productive Bees nest is placed by biome tag, which both mods fill in, so
  they already turn up there; nether nests use is_nether, which takes in Biomes O' Plenty's nether biomes too.
    python3 worlds_data.py"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
D = ROOT / "mysticalbees-mod/res/data"
MB = "mysticalbees"

def dump(p, o):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

WILD_COMBS = ["meadow", "bloom", "glow", "rime", "frost", "gale", "thunder", "cinder", "ember", "grave", "echo", "moon", "grove", "wraith"]
dump(D / MB / "bz_bee_queen_trades/mystical_combs.json", {
    "wants": [{"id": f"{MB}:{c}_comb", "required": True} for c in WILD_COMBS],
    "possible_rewards": [
        {"id": f"{MB}:ancient_amber", "count": 1, "xp_reward": 4, "weight": 3, "required": True},
        {"id": f"{MB}:field_notes", "count": 1, "xp_reward": 2, "weight": 5, "required": True},
        {"id": f"{MB}:bloom_pollen", "count": 4, "xp_reward": 1, "weight": 8, "required": True},
        {"id": "minecraft:honeycomb", "count": 3, "xp_reward": 1, "weight": 8, "required": True}]})

VEINS = {"honey": 18, "honeybloom": 30, "mystical_flower": 40}   # our configurable combs, and how rare (1 chunk in n)
for bee, chance in VEINS.items():
    dump(D / MB / f"worldgen/configured_feature/bumblezone/{bee}_comb_vein.json", {
        "type": "the_bumblezone:blockentity_combs",
        "config": {"size": 11, "discard_chance_on_air_exposure": 0, "targets": [{
            "target": {"predicate_type": "minecraft:tag_match", "tag": "the_bumblezone:worldgen_checks/honeycombs_that_features_can_carve"},
            "state": {"Name": "productivebees:configurable_comb"}, "state_nbt": {"type": f"{MB}:{bee}"}}]}})
    dump(D / MB / f"worldgen/placed_feature/bumblezone/{bee}_comb_vein.json", {
        "feature": f"{MB}:bumblezone/{bee}_comb_vein",
        "placement": [{"type": "minecraft:rarity_filter", "chance": chance}, {"type": "minecraft:in_square"},
                      {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
                       "min_inclusive": {"below_top": 126}, "max_inclusive": {"below_top": 10}}}]})
p = D / "the_bumblezone/tags/worldgen/placed_feature/productive_bees_combs.json"
dump(p, {"replace": False, "values": [{"id": f"{MB}:bumblezone/{b}_comb_vein", "required": False} for b in VEINS]})

# coarse dirt nests: windswept savanna, wooded badlands and old growth taiga are their vanilla homes
for mod, biomes in (("biomesoplenty", ["redwood_forest", "old_growth_woodland", "scrubland", "rocky_shrubland"]),
                    ("biomeswevegone", ["redwood_thicket", "sierra_badlands", "rugged_badlands", "araucaria_savanna"])):
    dump(D / MB / f"forge/biome_modifier/coarse_dirt_nest_{mod}.json", {
        "forge:conditions": [{"type": "forge:mod_loaded", "modid": mod}, {"type": "forge:mod_loaded", "modid": "productivebees"}],
        "type": "productivebees:nest", "biomes": [f"{mod}:{b}" for b in biomes],
        "generation_stage": "TOP_LAYER_MODIFICATION", "features": "productivebees:coarse_dirt_nest", "maxTemperature": 100})
print("worlds data written")

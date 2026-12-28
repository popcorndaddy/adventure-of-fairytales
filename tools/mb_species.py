"""Mystical Bees species data, written from one table so every species follows the same pattern (board #206).

    python3 tools/mb_species.py      # writes species files, hive produce, centrifuge recipes, item models, tags

Owner rules (20 Dec): every comb gives useful items straight from the centrifuge, like Productive Bees' own combs;
combs use Productive Bees' comb textures tinted in code (ClientSetup.itemColors); our items have uses in other mods.
Counts and chances are listed here so the Field Guide and the self-test can read the same numbers.
"""
import json
import os

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../mysticalbees-mod/res")
DATA, ASSETS = f"{ROOT}/data", f"{ROOT}/assets/mysticalbees"
IRONS_BOTTLE = "irons_spellbooks:lightning_bottle"

# id: climate, flower tag, extra flower blocks, colours, genes, job, job reach, comb tint (base, flecks), outputs
# An output is (item or #tag, chance in percent or None, min, max).
SPECIES = {
    "bloom_bee": dict(climate="mild", flower="minecraft:flowers", blocks=[], colors=("#f59ac6", "#4f8a3a"),
                      genes={"productivity": 1, "temper": 0}, job="spread_bloom", reach=5,
                      comb="bloom_comb", tint=("#f7b3d4", "#8fcf6a"),
                      outputs=[("minecraft:bone_meal", None, 1, 3), ("#minecraft:small_flowers", 30, 1, 1),
                               ("mysticalbees:verdant_pollen", 25, 1, 1)]),
    "glow_bee": dict(climate="mild", flower="mysticalbees:flowers/glow", blocks=[], colors=("#ffd34d", "#2f5d4a"),
                     genes={"behavior": 2, "weather_tolerance": 2, "temper": 0}, job="ripen_vines", reach=6,
                     comb="glow_comb", tint=("#ffe27a", "#9ee37d"), wax="mysticalbees:glow_wax",
                     outputs=[("minecraft:glowstone_dust", None, 1, 2), ("minecraft:glow_berries", 40, 1, 2),
                              ("minecraft:glow_ink_sac", 10, 1, 1)]),
    # batch 1's wild snowy bee, renamed the Rime Bee in batch 3 (owner, 22 Dec: "swap the Rime bee with the frost bee")
    "rime_bee": dict(climate="cold", flower="mysticalbees:flowers/frost",
                      blocks=["minecraft:ice", "minecraft:packed_ice", "minecraft:snow_block"], colors=("#d6f1ff", "#3f6fa3"),
                      genes={"weather_tolerance": 1, "endurance": 1, "temper": 1}, job="powder_snow", reach=4,
                      comb="rime_comb", tint=("#dff4ff", "#7fb6e8"),
                      outputs=[("minecraft:snowball", None, 2, 4), ("minecraft:packed_ice", 30, 1, 1),
                               ("mysticalbees:rime_pollen", 25, 1, 1)]),
    # batch 3 (owner, 22 Dec): made only, from Rime Bees kept in the Twilight Forest's snowy forest or glacier or
    # Aquamirae's Ice Maze; gives the Frost set's Frost Essence; its job slows hostile mobs near its hive
    "frost_bee": dict(climate="cold", flower="mysticalbees:flowers/frost",
                      blocks=["minecraft:packed_ice", "minecraft:blue_ice"], colors=("#a7e6ff", "#1c5889"),
                      genes={"weather_tolerance": 2, "endurance": 2, "temper": 1, "productivity": 1}, job="frost_guard", reach=6,
                      comb="frost_comb", tint=("#74ccf4", "#ffffff"),
                      outputs=[("minecraft:blue_ice", None, 1, 1), ("mysticalbees:frost_essence", 20, 1, 1)],
                      irons=("irons_spellbooks:permafrost_shard", 10)),
    "gale_bee": dict(climate="cold", flower="mysticalbees:flowers/storm", blocks=[], colors=("#c9d8e2", "#4e5d70"),
                     genes={"weather_tolerance": 2, "temper": 1}, job="storm_hive", reach=0,
                     comb="gale_comb", tint=("#d7e3ea", "#9fb3c4"),
                     outputs=[("minecraft:feather", 60, 1, 2), ("minecraft:phantom_membrane", 5, 1, 1),
                              ("mysticalbees:storm_pollen", 25, 1, 1)]),
    "thunder_bee": dict(climate="cold", flower="mysticalbees:flowers/storm", blocks=[], colors=("#ffe066", "#33335e"),
                        genes={"weather_tolerance": 2, "temper": 2, "endurance": 2, "productivity": 1},
                        job="storm_guard", reach=8, comb="thunder_comb", tint=("#ffe680", "#7a7ad8"),
                        outputs=[("minecraft:redstone", None, 1, 3), ("mysticalbees:storm_essence", 20, 1, 1)],
                        irons=(IRONS_BOTTLE, 5)),
    # batch 2 (owner, 22 Dec: products, uses and jobs "Looks right"; Ember from lava only; Grave never uneasy)
    "cinder_bee": dict(climate="hot", flower="mysticalbees:flowers/ember", blocks=[], colors=("#8e7f77", "#f47c2c"),
                       genes={"temper": 1, "weather_tolerance": 1}, job="melt_snow", reach=5,
                       comb="cinder_comb", tint=("#a89a91", "#f47c2c"),
                       outputs=[("minecraft:charcoal", None, 1, 3), ("minecraft:magma_cream", 20, 1, 1),
                                ("mysticalbees:ember_pollen", 25, 1, 1)]),
    "ember_bee": dict(climate="hot", flower="mysticalbees:flowers/ember", blocks=[], colors=("#ffb53d", "#9e1a16"),
                      genes={"temper": 2, "endurance": 1, "productivity": 1}, job="ember_guard", reach=4,
                      comb="ember_comb", tint=("#ffb53d", "#9e1a16"),
                      outputs=[("minecraft:blaze_powder", None, 1, 2), ("mysticalbees:ember_essence", 20, 1, 1),
                               ("mysticalbees:ember_honey", 15, 1, 1)]),
    "grave_bee": dict(climate="any", flower="mysticalbees:flowers/grave", blocks=[], colors=("#6e5646", "#f2ecdc"),
                      genes={"temper": 2, "endurance": 2, "behavior": 2}, job="ripen_wart", reach=6,
                      comb="grave_comb", tint=("#8a6f5c", "#6fe9f2"), wax="mysticalbees:soul_wax",
                      outputs=[("minecraft:bone", None, 1, 3), ("minecraft:soul_sand", 20, 1, 1)]),
    "echo_bee": dict(climate="mild", flower="mysticalbees:flowers/echo", blocks=[], colors=("#1f3b48", "#4fe3d6"),
                     genes={"behavior": 2, "temper": 0}, job="quiet_sculk", reach=8,
                     comb="echo_comb", tint=("#1f3b48", "#4fe3d6"),
                     outputs=[("minecraft:sculk", None, 1, 2), ("minecraft:experience_bottle", 10, 1, 1),
                              ("minecraft:echo_shard", 2, 1, 1), ("mysticalbees:echo_pollen", 25, 1, 1)]),
    # batch 3 (owner, 22 Dec): wild high on mountains, out only at night (nocturnal behavior gene, as Productive Bees'
    # own night bees); calms uneasy hives near it at night and speeds budding amethyst
    "moon_bee": dict(climate="cold", flower="mysticalbees:flowers/moon", blocks=["minecraft:amethyst_cluster"],
                     colors=("#e1d9f1", "#7b4cbf"), genes={"behavior": 1, "temper": 0, "weather_tolerance": 1},
                     job="moon_calm", reach=6, comb="moon_comb", tint=("#e1d9f1", "#7b4cbf"),
                     outputs=[("minecraft:amethyst_shard", None, 1, 2), ("mysticalbees:moon_pollen", 25, 1, 1)],
                     irons=("irons_spellbooks:arcane_essence", 10)),
    # Main's request, owner approved 21 Dec ("Build it"): only with Storage and Industry (aof_industry), whose Moonsilver
    # ore is its flower and whose nuggets its comb gives; bred from a Gale Bee and Productive Bees' Iron Bee
    "moonsilver_bee": dict(climate="cold", flower="mysticalbees:flowers/moonsilver", blocks=[], colors=("#464d8c", "#d8e0f5"),
                           genes={"endurance": 1, "weather_tolerance": 1, "temper": 1}, job="none", reach=0,
                           comb="moonsilver_comb", tint=("#c8d2f0", "#5a62a8"),
                           outputs=[("#forge:nuggets/moonsilver", None, 1, 3)],
                           requires="aof_industry", parents=("mysticalbees:gale_bee", "productivebees:iron")),
    # rework batch 3 (owner, 27 Dec: "they look good"): the Verdant and Soulforged sets' bees, made only in the shrine;
    # thorn guard (roots and a little thorn damage on hostile mobs near the hive) and soul guard (glowing, weakened)
    "grove_bee": dict(climate="mild", flower="mysticalbees:flowers/grove", blocks=["minecraft:moss_block"],
                      colors=("#839a46", "#5c3f25"), genes={"temper": 1, "endurance": 2, "productivity": 1},
                      job="thorn_guard", reach=6, comb="grove_comb", tint=("#839a46", "#5c3f25"),
                      outputs=[("minecraft:moss_block", None, 1, 2), ("minecraft:azalea", 15, 1, 1),
                               ("mysticalbees:verdant_essence", 20, 1, 1)]),
    "wraith_bee": dict(climate="any", flower="mysticalbees:flowers/grave", blocks=[], colors=("#b2a8ca", "#6b42a6"),
                       genes={"temper": 2, "endurance": 2, "behavior": 2, "productivity": 1}, job="soul_guard", reach=8,
                       comb="wraith_comb", tint=("#b2a8ca", "#6b42a6"), wax="mysticalbees:soul_wax",
                       outputs=[("minecraft:phantom_membrane", None, 1, 1), ("mysticalbees:ectoplasm", 25, 1, 1),
                                ("mysticalbees:soul_essence", 20, 1, 1)]),
    # phase 6 (owner, 23 Dec): revived from Ancient Amber on the Infusion Altar, never wild or bred from other bees;
    # slow unless a Moon hive is near (its pair); its comb holds relics: sherds, lost plants, rare trims, a Sniffer Egg
    "ancient_bee": dict(climate="mild", flower="mysticalbees:flowers/ancient", blocks=[], colors=("#d9a441", "#6b3f1d"),
                        genes={"temper": 0, "endurance": 1}, job="relics", reach=0,
                        comb="ancient_comb", tint=("#e0a83a", "#7a4a1c"),
                        outputs=[("minecraft:clay_ball", None, 1, 3), ("mysticalbees:ancient_wax", None, 1, 1),
                                 ("#minecraft:decorated_pot_sherds", 15, 1, 1), ("minecraft:torchflower_seeds", 10, 1, 1),
                                 ("minecraft:pitcher_pod", 8, 1, 1)],
                        optional=("betterarcheology", [("betterarcheology:artifact_shards", 10, 1, 1),
                                                       ("betterarcheology:unidentified_artifact", 2, 1, 1)])),
}
# flower tags our species use (block tags); Stormbloom Flower is crafted from Stormbloom essence (owner: Stormbloom only)
FLOWER_TAGS = {
    "glow": ["minecraft:cave_vines", "minecraft:cave_vines_plant", "minecraft:azalea", "minecraft:flowering_azalea"],
    "frost": ["mysticalbees:frost_bloom", "mysticalbees:rimebloom_flower"],
    "storm": ["mysticalbees:stormbloom_flower"],
    "moonsilver": [{"id": "aof_industry:moonsilver_ore", "required": False}],
    # batch 2: each bee takes its new flower or a fitting existing block (owner, 20 Dec)
    "ember": ["mysticalbees:emberbell", "minecraft:magma_block", "minecraft:nether_wart", "mysticalbees:cinderbloom_flower"],
    "grave": ["minecraft:wither_rose", "minecraft:soul_fire", "minecraft:soul_campfire", "mysticalbees:duskshade_flower",
              "mysticalbees:soul_wax_candle"],   # phase 4: the set hybrids' flowers are home to their bees
    "echo": ["mysticalbees:echo_bloom", "minecraft:sculk", "minecraft:sculk_catalyst"],
    "moon": ["mysticalbees:moonpetal"],
    "ancient": ["minecraft:torchflower", "minecraft:pitcher_plant"],
    "grove": ["mysticalbees:mossbloom_flower", "minecraft:moss_block", "minecraft:azalea", "minecraft:flowering_azalea"],
}
# our own items that are plain generated sprites (the combs use Productive Bees' comb model instead)
SPRITES = ["ancient_amber", "verdant_essence", "soul_essence", "verdant_pollen", "glow_wax", "rime_pollen", "frost_essence", "moon_pollen", "calm_hive_upgrade", "storm_pollen", "storm_essence",
           "ember_pollen", "ember_essence", "ember_honey", "soul_wax", "echo_pollen",
           "mist_pollen", "hush_pollen", "ectoplasm", "muffling_charm"]   # batch 3's rare combinations

# combs no bee makes alone: a bee brings them home only from a rare combination (combos/ComboRules, batch 3)
COMBO_COMBS = {
    # moonlit graveyard (Grave and Moon hives, full moon): start of the necromancy path
    "ghost_comb": dict(outputs=[("minecraft:soul_sand", None, 1, 2), ("mysticalagriculture:soulium_dust", 40, 1, 1),
                                ("mysticalbees:ectoplasm", 35, 1, 1)], wax="mysticalbees:soul_wax"),
    # silent grove (an Echo hive and a Moon hive alone together)
    "hush_comb": dict(outputs=[("minecraft:sculk", None, 1, 2), ("mysticalbees:hush_pollen", 35, 1, 1),
                               ("minecraft:echo_shard", 15, 1, 1)]),
}


COMB_OVERLAYS = {"thunder_comb": "thunder_comb_spark", "glow_comb": "glow_comb_shimmer", "ember_comb": "ember_comb_glow"}


def W(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def output(item, chance, lo, hi):
    o = {"item": {"tag": item[1:]} if item.startswith("#") else {"item": item}}
    if chance is not None: o["chance"] = chance
    if hi > 1 or lo > 1: o["min"], o["max"] = lo, hi
    return o


def centrifuge(comb, s, extra=None, more=()):
    outs = [output(*o) for o in s["outputs"]] + [output(*o) for o in more]
    if extra: outs.append(output(extra[0], extra[1], 1, 1))
    outs.append({"item": {"item": s["wax"]}} if "wax" in s else {"item": {"tag": "forge:wax"}})
    outs.append({"fluid": {"fluid": "productivebees:honey"}, "amount": 100})
    return {"type": "productivebees:centrifuge", "ingredient": {"item": f"mysticalbees:{comb}"}, "outputs": outs}


def main():
    inhabitants = ["mysticalbees:meadow_bee"]
    for bee, s in SPECIES.items():
        sp = {"climate": s["climate"], "flower": s["flower"], "primary_color": s["colors"][0],
              "secondary_color": s["colors"][1], "genes": s["genes"], "job": s["job"], "tend_radius": s["reach"],
              "comb": f"mysticalbees:{s['comb']}"}
        if s["blocks"]: sp["flower_blocks"] = s["blocks"]
        W(f"{DATA}/mysticalbees/mb_species/{bee}.json", sp)
        needs = [{"type": "forge:mod_loaded", "modid": s["requires"]}] if "requires" in s else []
        produce = {"type": "productivebees:advanced_beehive",
                   "ingredient": f"mysticalbees:{bee}", "results": [{"item": {"item": f"mysticalbees:{s['comb']}"}}]}
        if needs: produce["conditions"] = needs
        W(f"{DATA}/mysticalbees/recipes/bee_produce/{bee}.json", produce)
        comb = s["comb"]
        if "parents" in s:   # bred like Productive Bees' own bees, only when every bee involved exists
            p1, p2 = s["parents"]
            W(f"{DATA}/mysticalbees/recipes/bee_breeding/{bee}.json", {"type": "productivebees:bee_breeding",
              "parent1": p1, "parent2": p2, "offspring": [f"mysticalbees:{bee}"],
              "conditions": needs + [{"type": "productivebees:bee_exists", "bee": b} for b in (p1, p2) if not b.startswith("mysticalbees:")]})
        if needs:
            only = centrifuge(comb, s)
            only["conditions"] = needs
            W(f"{DATA}/mysticalbees/recipes/centrifuge/{comb}.json", only)
        elif "optional" in s:   # extra outputs only when that mod is in the pack
            mod, more = s["optional"]
            withmod = centrifuge(comb, s, more=more)
            withmod["conditions"] = [{"type": "forge:mod_loaded", "modid": mod}]
            W(f"{DATA}/mysticalbees/recipes/centrifuge/{comb}.json", withmod)
            without = centrifuge(comb, s)
            without["conditions"] = [{"type": "forge:not", "value": {"type": "forge:mod_loaded", "modid": mod}}]
            W(f"{DATA}/mysticalbees/recipes/centrifuge/{comb}_without_{mod}.json", without)
        elif "irons" in s:   # Iron's Spells is in the pack; without it the comb gives everything else
            with_irons = centrifuge(comb, s, s["irons"])
            with_irons["conditions"] = [{"type": "forge:mod_loaded", "modid": "irons_spellbooks"}]
            W(f"{DATA}/mysticalbees/recipes/centrifuge/{comb}.json", with_irons)
            without = centrifuge(comb, s)
            without["conditions"] = [{"type": "forge:not", "value": {"type": "forge:mod_loaded", "modid": "irons_spellbooks"}}]
            W(f"{DATA}/mysticalbees/recipes/centrifuge/{comb}_without_irons.json", without)
        else:
            W(f"{DATA}/mysticalbees/recipes/centrifuge/{comb}.json", centrifuge(comb, s))
        tex = {"layer0": "productivebees:item/honeycombs/base", "layer1": "productivebees:item/honeycombs/crystals"}
        if comb in COMB_OVERLAYS:   # an animated effect drawn over the tinted comb (owner, 20 Dec), left untinted
            tex["layer2"] = f"mysticalbees:item/{COMB_OVERLAYS[comb]}"
        W(f"{ASSETS}/models/item/{comb}.json", {"parent": "minecraft:item/generated", "textures": tex})
        W(f"{ASSETS}/models/item/{bee}_spawn_egg.json", {"parent": "productivebees:item/template_spawn_egg"})   # Productive Bees' own egg (owner, 21 Dec)
        inhabitants.append(f"mysticalbees:{bee}")
    for comb, s in COMBO_COMBS.items():
        W(f"{DATA}/mysticalbees/recipes/centrifuge/{comb}.json", centrifuge(comb, s))
        W(f"{ASSETS}/models/item/{comb}.json", {"parent": "minecraft:item/generated", "textures": {
          "layer0": "productivebees:item/honeycombs/base", "layer1": "productivebees:item/honeycombs/crystals"}})
    for name in SPRITES:
        W(f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/generated",
          "textures": {"layer0": f"mysticalbees:item/{name}"}})
    for tag, values in FLOWER_TAGS.items():
        W(f"{DATA}/mysticalbees/tags/blocks/flowers/{tag}.json", {"replace": False, "values": values})
    W(f"{DATA}/minecraft/tags/entity_types/beehive_inhabitors.json", {"replace": False, "values": inhabitants})
    W(f"{DATA}/forge/tags/items/wax.json", {"replace": False, "values": ["mysticalbees:glow_wax", "mysticalbees:soul_wax"]})
    print("ok:", ", ".join(SPECIES))


if __name__ == "__main__":
    main()

"""Batch 7's working decor data: loot, recipes (cheap, mostly vanilla, shaped like the thing they make), tags
(tools, and Alex's Mobs' crow_fears for the Scarecrow) and English text. Names match decor/work/Work.java.
    python3 work_data.py"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
A, D = ROOT / "mysticalbees-mod/res/assets/mysticalbees", ROOT / "mysticalbees-mod/res/data"
MB = "mysticalbees"

def dump(p, o):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

def loot(name, cond=None):
    pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MB}:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}] + (cond or [])}
    dump(D / f"{MB}/loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [pool]})

def shaped(name, pattern, key, count=1, cat="misc"):
    k = {c: ({"tag": v[1:]} if v.startswith("#") else {"item": v}) for c, v in key.items()}
    dump(D / f"{MB}/recipes/decor/{name}.json", {"type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern, "key": k,
                                                "result": {"item": f"{MB}:{name}", "count": count}})

def tag(path, names):
    p = D / path
    old = json.loads(p.read_text())["values"] if p.exists() else []
    dump(p, {"replace": False, "values": old + [f"{MB}:{n}" for n in names if f"{MB}:{n}" not in old]})

BLOCKS = ["honey_tap", "honey_pot", "observation_hive", "candle_rack", "mead_keg", "hand_honey_spinner", "comb_wind_chime",
          "bee_weathervane", "hanging_hive_lamp"]
for b in BLOCKS: loot(b)
loot("scarecrow", [{"condition": "minecraft:block_state_property", "block": f"{MB}:scarecrow", "properties": {"half": "lower"}}])

# a spigot: the iron key on top, the wooden body, the spout down at its end
shaped("honey_tap", [" N ", "PPP", "  P"], {"N": "minecraft:iron_nugget", "P": "#minecraft:planks"})
# a pot, like vanilla's flower pot but taller
shaped("honey_pot", ["B B", "B B", " B "], {"B": "minecraft:brick"})
# a frame of sticks, glass on both faces of a honeycomb
shaped("observation_hive", ["SGS", "SHS", "SGS"], {"S": "minecraft:stick", "G": "minecraft:glass_pane", "H": "minecraft:honeycomb"})
# a frame of sticks over a tray
shaped("candle_rack", ["SSS", "S S", "WWW"], {"S": "minecraft:stick", "W": "#minecraft:wooden_slabs"})
# a barrel with a tap, lying on a cradle
shaped("mead_keg", ["BN", "SS"], {"B": "minecraft:barrel", "N": "minecraft:iron_nugget", "S": "minecraft:stick"})
# a crank (stick and knob) on a tub
shaped("hand_honey_spinner", ["SN", "B "], {"S": "minecraft:stick", "N": "minecraft:iron_nugget", "B": "minecraft:barrel"})
# a wooden ring, strings, pieces of comb
shaped("comb_wind_chime", [" W ", "S S", "H H"], {"W": "#minecraft:wooden_slabs", "S": "minecraft:string", "H": "minecraft:honeycomb"})
# the vane on its post, all copper
shaped("bee_weathervane", [" CC", " C ", " C "], {"C": "minecraft:copper_ingot"})
# a pumpkin head, straw body with stick arms, on a post
shaped("scarecrow", [" P ", "SHS", " S "], {"P": "minecraft:carved_pumpkin", "H": "minecraft:hay_block", "S": "minecraft:stick"})
# a woven skep round a torch, with a loop to hang it by
shaped("hanging_hive_lamp", [" N ", "WTW", "WWW"], {"N": "minecraft:iron_nugget", "W": "minecraft:wheat", "T": "minecraft:torch"})
# a copper can with a spout, the leather bellows on a board beside it
shaped("bee_smoker", ["  N", "LC ", "PC "], {"N": "minecraft:iron_nugget", "L": "minecraft:leather", "C": "minecraft:copper_ingot", "P": "#minecraft:planks"}, cat="equipment")

tag("minecraft/tags/blocks/mineable/axe.json", ["honey_tap", "observation_hive", "candle_rack", "mead_keg", "hand_honey_spinner", "comb_wind_chime", "scarecrow"])
tag("minecraft/tags/blocks/mineable/pickaxe.json", ["honey_pot", "bee_weathervane", "hanging_hive_lamp"])
tag("alexsmobs/tags/blocks/crow_fears.json", ["scarecrow"])

LANG = {
    "block.mysticalbees.honey_tap": "Honey Tap",
    "tooltip.mysticalbees.honey_tap": "Fix it to a hive, nest or honey block. Use a glass bottle on it to draw honey from a full hive without upsetting the bees. Open it with an empty hand and it fills a Honey Pot below each time the hive fills.",
    "block.mysticalbees.honey_pot": "Honey Pot",
    "tooltip.mysticalbees.honey_pot": "Holds 8 bottles of honey. Pour honey bottles in and fill glass bottles out, or take a spoonful with an empty hand. Honey pipes can fill and empty it, and comparators read it.",
    "block.mysticalbees.observation_hive": "Observation Hive",
    "tooltip.mysticalbees.observation_hive": "Watch little bees crawl over the comb. Next to a hive or nest, it shows how many of that hive's bees are home, and a comparator reads the count.",
    "block.mysticalbees.candle_rack": "Candle Rack",
    "tooltip.mysticalbees.candle_rack": "Hang strings on it as wicks, then dip them twice in honeycomb, wax, Glow Wax or Soul Wax. A dye colours plain candles before they set. Take them off with an empty hand once set.",
    "block.mysticalbees.mead_keg": "Mead Keg",
    "tooltip.mysticalbees.mead_keg": "Add up to 4 honey bottles and as much water. After 5 minutes each honey bottle has become a bottle of mead, drawn off with glass bottles. Crouch and use it to check on it.",
    "message.mysticalbees.mead_keg.waiting": "Honey: %s, water: %s. Add as much water as honey to start brewing.",
    "message.mysticalbees.mead_keg.brewing": "Brewing %s mead, about %s minutes left.",
    "message.mysticalbees.mead_keg.ready": "%s bottles of mead are ready.",
    "block.mysticalbees.hand_honey_spinner": "Hand Honey Spinner",
    "tooltip.mysticalbees.hand_honey_spinner": "Put in one comb and hold use to turn the crank. After 12 turns it gives what a centrifuge would, and its honey fills a Honey Pot under or in front of it, or glass bottles.",
    "block.mysticalbees.comb_wind_chime": "Comb Wind Chime",
    "tooltip.mysticalbees.comb_wind_chime": "Hang it under a block. Outdoors it chimes in the wind, more in rain and storms, and gives a redstone signal as strong as the wind.",
    "block.mysticalbees.bee_weathervane": "Bee Weathervane",
    "tooltip.mysticalbees.bee_weathervane": "Points into the wind and spins in a thunderstorm, when a comparator reads a full signal from it. Weathers like copper; wax it with honeycomb, scrape it with an axe.",
    "block.mysticalbees.scarecrow": "Scarecrow",
    "tooltip.mysticalbees.scarecrow": "Keeps crows away from crops around it, and rabbits away from carrot fields.",
    "block.mysticalbees.hanging_hive_lamp": "Hanging Hive Lamp",
    "tooltip.mysticalbees.hanging_hive_lamp": "A little woven skep with honey light in its door. Hang it from a chain or stand it on a block.",
    "item.mysticalbees.bee_smoker": "Bee Smoker",
    "tooltip.mysticalbees.bee_smoker": "Puff it at bees to calm them, and at hives so the bees that come out stay calm for a minute while you take honey or combs. Repair it with leather.",
    "tooltip.mysticalbees.mead": "Comfort for 4 minutes and a little healing. Can be drunk when you're full.",
}
p = A / "lang/en_us.json"; s = p.read_text(); old = json.loads(s)
for k, v in LANG.items():
    if k in old and old[k] != v:   # replace an existing line in place
        s = s.replace(f"{json.dumps(k)}: {json.dumps(old[k])}", f"{json.dumps(k)}: {json.dumps(v)}")
new = {k: v for k, v in LANG.items() if k not in old}
i = s.rstrip().rindex("}"); s = s[:i].rstrip() + "".join(f",\n  {json.dumps(k)}: {json.dumps(v)}" for k, v in new.items()) + "\n}\n"
assert json.loads(s)["tooltip.mysticalbees.mead"] == LANG["tooltip.mysticalbees.mead"]
p.write_text(s); print("data written, new lang", len(new))

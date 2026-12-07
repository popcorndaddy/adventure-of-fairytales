"""Bench scenario: a tamed Leafy Traveler with the Sorting Charm, in Organize mode, among a set of chests.

Builds the room high above spawn (clear of terrain), lets the game run, then dumps every chest so we can compare
where things ended up against where they should. Usage: python3 leafy_scenario.py [seconds]
"""
import json
import sys
import time

from rcon import run

X, Y, Z = 0, 200, 0          # room centre (floor at Y-1)
WAIT = int(sys.argv[1]) if len(sys.argv) > 1 else 150


def as_long(x, y, z):
    v = ((x & 0x3FFFFFF) << 38) | ((z & 0x3FFFFFF) << 12) | (y & 0xFFF)
    return v - (1 << 64) if v >= (1 << 63) else v


def items(*specs):
    return "[" + ",".join(f'{{Slot:{i}b,id:"{iid}",Count:{n}b}}' for i, (iid, n) in enumerate(specs)) + "]"


# chests along z = Z-3, facing south (front at z = Z-2); x positions spaced so each has its own front
CHESTS = {
    "A_weapons_frame": (X - 6, ("minecraft:stick", 1),),     # labelled weapons by an item frame showing a sword
    "B_food_theme":    (X - 3, ("minecraft:bread", 8), ("minecraft:apple", 4), ("minecraft:baked_potato", 6)),
    "C_mixed":         (X,     ("minecraft:iron_pickaxe", 1), ("minecraft:torch", 16), ("minecraft:iron_helmet", 1), ("minecraft:iron_sword", 1), ("minecraft:bread", 5), ("minecraft:string", 7),
                                ("minecraft:iron_ingot", 9), ("minecraft:oak_planks", 20), ("create:mechanical_bearing", 2),
                                ("create:belt_connector", 3), ("minecraft:cooked_cod", 4)),
    "D_empty":         (X + 3,),
    "E_mobdrops_theme": (X + 6, ("minecraft:bone", 6), ("minecraft:rotten_flesh", 5), ("minecraft:feather", 3)),
    "F_armor_frame":   (X + 9, ("minecraft:leather_boots", 1)),
}
EXPECT = {
    "iron_sword": "A_weapons_frame", "iron_helmet": "F_armor_frame", "iron_pickaxe": "A or F (gear family)",
    "torch": "stays in C_mixed (no lighting chest)", "bread": "B_food_theme", "cooked_cod": "B_food_theme",
    "string": "E_mobdrops_theme (misc)", "iron_ingot": "C_mixed or D (no metals chest yet)",
    "mechanical_bearing": "stays (no machine chest)", "belt_connector": "stays (no machine chest)",
}


def setup():
    cmds = [
        f"forceload add {X - 24} {Z - 24} {X + 24} {Z + 24}",
        "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "time set noon",
        f"fill {X - 12} {Y - 1} {Z - 8} {X + 12} {Y - 1} {Z + 8} minecraft:smooth_stone",
        f"fill {X - 12} {Y} {Z - 8} {X + 12} {Y + 4} {Z + 8} minecraft:air",
        f"kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=minecraft:item_frame]", "kill @e[type=minecraft:item]",
    ]
    for name, (cx, *contents) in CHESTS.items():
        cmds.append(f"setblock {cx} {Y} {Z - 3} minecraft:chest[facing=south]{{Items:{items(*contents)}}} replace")
    ax = CHESTS["A_weapons_frame"][0]
    cmds.append(f'summon minecraft:item_frame {ax} {Y} {Z - 2} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:iron_sword",Count:1b}}}}')
    fx = CHESTS["F_armor_frame"][0]
    cmds.append(f'summon minecraft:item_frame {fx} {Y} {Z - 2} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:iron_helmet",Count:1b}}}}')
    home = as_long(X, Y, Z)
    cmds.append(
        f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,'
        f'SortingCharm:1b,Home:{home}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}')
    for c, out in zip(cmds, run(cmds)):
        if out.strip() and "Successfully" not in out and "Changed" not in out and "Set the" not in out:
            print(f"  {c[:70]} -> {out.strip()[:160]}")


def dump():
    res = {}
    for name, (cx, *_) in CHESTS.items():
        out = run([f"data get block {cx} {Y} {Z - 3} Items"])[0]
        res[name] = out.split(": ", 1)[-1] if ": " in out else out
    res["leafy"] = run([f"data get entity @e[type=aof_buddies:leafy_traveler,limit=1] Pos"])[0][-60:]
    return res


if __name__ == "__main__":
    setup()
    print("before:", json.dumps(dump(), indent=1)[:1500])
    time.sleep(WAIT)
    print(f"after {WAIT}s:")
    for k, v in dump().items():
        print(f"- {k}: {v[:400]}")
    print("expected:", json.dumps(EXPECT, indent=1))

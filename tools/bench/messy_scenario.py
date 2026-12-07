"""Bench: a messy storeroom. Four labelled chests (weapons, food, misc, minerals) and three jumbled chests; Leafy with
the Sorting Charm in Organize mode. Reports how long until nothing changes, and anything left in the wrong place."""
import sys, time
from rcon import run
from leafy_scenario import as_long, items, X, Y, Z

WAIT = int(sys.argv[1]) if len(sys.argv) > 1 else 900
LABELS = {X - 9: "iron_sword", X - 6: "bread", X - 3: "string", X: "iron_ingot"}
MIXED = {
    X + 3: [("minecraft:iron_sword", 1), ("minecraft:bread", 9), ("minecraft:string", 5), ("minecraft:coal", 20), ("minecraft:bow", 1),
            ("minecraft:apple", 6), ("minecraft:bone", 12), ("minecraft:raw_iron", 14)],
    X + 6: [("minecraft:cooked_beef", 10), ("minecraft:rotten_flesh", 30), ("minecraft:iron_ingot", 18), ("minecraft:arrow", 40),
            ("minecraft:feather", 7), ("minecraft:gold_ingot", 6), ("minecraft:carrot", 15), ("minecraft:crossbow", 1)],
    X + 9: [("minecraft:copper_ingot", 33), ("minecraft:baked_potato", 8), ("minecraft:leather", 5), ("minecraft:stone_sword", 1),
            ("minecraft:gunpowder", 9), ("minecraft:spider_eye", 3), ("minecraft:cookie", 12), ("minecraft:redstone", 25)],
}
WANT = {X - 9: "weapons", X - 6: "food", X - 3: "misc", X: "minerals"}
CAT = {"iron_sword": "weapons", "bow": "weapons", "crossbow": "weapons", "arrow": "weapons", "stone_sword": "weapons",
       "bread": "food", "apple": "food", "cooked_beef": "food", "carrot": "food", "baked_potato": "food", "cookie": "food",
       "string": "misc", "bone": "misc", "rotten_flesh": "misc", "feather": "misc", "leather": "misc", "spider_eye": "misc",
       "coal": "minerals", "raw_iron": "minerals", "iron_ingot": "minerals", "gold_ingot": "minerals", "copper_ingot": "minerals",
       "gunpowder": "minerals", "redstone": "minerals"}

def main():
    cmds = [f"forceload add {X-24} {Z-24} {X+24} {Z+24}", "gamerule doMobSpawning false",
            f"fill {X-12} {Y-1} {Z-8} {X+12} {Y-1} {Z+8} minecraft:smooth_stone",
            f"fill {X-12} {Y} {Z-8} {X+12} {Y+4} {Z+8} minecraft:air",
            "kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=minecraft:item_frame]", "kill @e[type=minecraft:item]"]
    for cx, it in LABELS.items():
        cmds.append(f"setblock {cx} {Y} {Z-3} minecraft:chest[facing=south] replace")
        cmds.append(f'summon minecraft:item_frame {cx} {Y} {Z-2} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:{it}",Count:1b}}}}')
    for cx, st in MIXED.items():
        cmds.append(f"setblock {cx} {Y} {Z-3} minecraft:chest[facing=south]{{Items:{items(*st)}}} replace")
    cmds.append(f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
                f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}')
    run(cmds)
    t0 = time.time(); last = None; changed = t0
    xs = list(LABELS) + list(MIXED)
    while time.time() - t0 < WAIT:
        time.sleep(5)
        snap = run([f"data get block {cx} {Y} {Z-3} Items" for cx in xs])
        if snap != last: last, changed = snap, time.time()
        elif time.time() - changed > 45: break
    wrong = []
    for cx, out in zip(xs, last):
        for name in CAT:
            if f'"minecraft:{name}"' in out and WANT.get(cx) != CAT[name]: wrong.append(f"{name} in chest x={cx}")
    print(f"SETTLED after {changed - t0:.0f}s; misplaced: {wrong or 'none'}")

if __name__ == "__main__":
    main()

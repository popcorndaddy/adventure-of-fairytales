"""Bench: a Sorting Crate full of a trip's haul; Leafy (Organize mode, no charm) empties it into the right chests.
Anything with no home must end in the crate's bottom (unsure) row, never in a random chest."""
import sys, time
from rcon import run
from leafy_scenario import as_long, items, X, Y, Z

WAIT = int(sys.argv[1]) if len(sys.argv) > 1 else 180
CHESTS = {
    "weapons_frame": (X - 6, ("minecraft:stick", 1)),
    "armor_frame": (X - 3, ("minecraft:leather_boots", 1)),
    "food_theme": (X + 3, ("minecraft:bread", 8), ("minecraft:apple", 4)),
    "misc_theme": (X + 6, ("minecraft:bone", 6), ("minecraft:string", 4)),
    "empty": (X + 9,),
}
HAUL = [("minecraft:arrow", 64), ("minecraft:iron_ingot", 20), ("minecraft:oak_log", 64), ("minecraft:cobblestone", 64),
        ("minecraft:apple", 9), ("minecraft:leather", 6), ("minecraft:feather", 11), ("minecraft:iron_boots", 1),
        ("minecraft:golden_carrot", 5), ("minecraft:bone", 17), ("minecraft:crossbow", 1), ("minecraft:spider_eye", 4),
        ("minecraft:iron_sword", 1), ("minecraft:bow", 1), ("minecraft:iron_helmet", 1), ("minecraft:cooked_beef", 12),
        ("minecraft:rotten_flesh", 23), ("minecraft:string", 9), ("minecraft:torch", 40), ("minecraft:diamond", 3),
        ("minecraft:bread", 6), ("minecraft:gunpowder", 7), ("minecraft:enchanting_table", 1), ("minecraft:kelp", 15)]
EXPECT = {"iron_sword/bow": "weapons_frame", "iron_helmet": "armor_frame", "cooked_beef/bread": "food_theme",
          "rotten_flesh/string/kelp": "misc_theme", "torch/diamond/gunpowder/enchanting_table": "crate unsure row (slots 45-53)",
          "empty chest": "stays empty"}

def main():
    cmds = [f"forceload add {X-24} {Z-24} {X+24} {Z+24}", "gamerule doMobSpawning false",
            f"fill {X-12} {Y-1} {Z-8} {X+12} {Y-1} {Z+8} minecraft:smooth_stone",
            f"fill {X-12} {Y} {Z-8} {X+12} {Y+4} {Z+8} minecraft:air",
            "kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=minecraft:item_frame]", "kill @e[type=minecraft:item]"]
    for n, (cx, *c) in CHESTS.items():
        cmds.append(f"setblock {cx} {Y} {Z-3} minecraft:chest[facing=south]{{Items:{items(*c)}}} replace")
    for n, cx, it in (("weapons_frame", X-6, "iron_sword"), ("armor_frame", X-3, "iron_helmet")):
        cmds.append(f'summon minecraft:item_frame {cx} {Y} {Z-2} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:{it}",Count:1b}}}}')
    cmds.append(f"setblock {X} {Y} {Z+3} aof_buddies:sorting_crate[facing=north]{{Items:{items(*HAUL)}}} replace")
    cmds.append(f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,'
                f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}')
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "error", "Invalid", "Expected", "Could not")): print(" !", c[:60], "->", o.strip()[:150])
    import os
    if os.environ.get("TEACH"):                      # a lesson: torches live in the misc chest (they'd never go there alone)
        print(" teach:", run([f"leafy teach minecraft:torch {X+6} {Y} {Z-3}"])[0].strip())
    t0 = time.time(); last = None; changed = t0
    while time.time() - t0 < WAIT:
        time.sleep(5)
        snap = run([f"data get block {cx} {Y} {Z-3} Items" for cx, *_ in CHESTS.values()] + [f"data get block {X} {Y} {Z+3} Items"])
        if snap != last: last, changed = snap, time.time()
        elif time.time() - changed > 40: break
    print(f"SETTLED after {changed - t0:.0f}s (no change for 40s)")
    def show(label, cmd):
        o = run([cmd])[0]
        o = o.split(": ", 1)[-1].replace("minecraft:", "").replace("Slot: ", "").replace(", Count: ", "x").replace("id: ", "")
        print(f"- {label}: {o.strip()[:420]}")
    for n, (cx, *_) in CHESTS.items(): show(n, f"data get block {cx} {Y} {Z-3} Items")
    show("CRATE", f"data get block {X} {Y} {Z+3} Items")
    show("backpack", "data get entity @e[type=aof_buddies:leafy_traveler,limit=1] Backpack.tag.contentsUuid")
    print("expected:", EXPECT)

if __name__ == "__main__":
    main()

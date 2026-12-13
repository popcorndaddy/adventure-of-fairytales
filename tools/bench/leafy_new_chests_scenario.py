"""Bench: Leafy adopts new, empty storage of every kind and tier; never touches or learns from a stamped one; stays by
his chests in Organize mode and wanders only in Free mode.
Usage: python3 leafy_new_chests_scenario.py"""
import math, re, sys, time
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 300, 200, 40
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def ids(x, y, z):                                 # vanilla keeps Items; Sophisticated Storage keeps storageWrapper
    r = run([f"data get block {x} {y} {z}"])[0]
    return sorted(set(i for i in re.findall(r'id: "([a-z_]+:[a-z_]+)"', r)
                      if i != "minecraft:air" and not i.split(":")[0] in ("sophisticatedstorage", "storagedelight", "farmersdelight", "aof_industry")
                      and i not in ("minecraft:chest", "minecraft:barrel")))
LEAFY = f"@e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},sort=nearest,limit=1]"
def leafy_pos():
    r = run([f"data get entity {LEAFY} Pos"])[0]
    return [float(v) for v in re.findall(r'(-?[\d.]+)d', r)]

STAMPED = (X + 2, Y, Z + 1)                       # the nearest empty chest: he must never use it
STORES = {                                        # every other kind and tier, all empty
    "vanilla chest": ("minecraft:chest[facing=north]", (X - 3, Y, Z + 3)),
    "vanilla barrel": ("minecraft:barrel[facing=up]", (X - 1, Y, Z + 4)),
    "Sophisticated gold chest": ("sophisticatedstorage:gold_chest[facing=north]", (X + 1, Y, Z + 4)),
    "Sophisticated iron barrel": ("sophisticatedstorage:iron_barrel[facing=up]", (X + 3, Y, Z + 4)),
    "Storage Delight drawer": ("storagedelight:oak_drawer[facing=north]", (X - 3, Y, Z - 3)),
    "Farmer's Delight cabinet": ("farmersdelight:oak_cabinet[facing=north]", (X - 1, Y, Z - 4)),
}
CRATE = (X + 2, Y, Z - 3)
LOAD = [("minecraft:cooked_beef", 16), ("minecraft:iron_ingot", 16), ("minecraft:torch", 32),
        ("minecraft:cobblestone", 64), ("minecraft:arrow", 32), ("minecraft:book", 8)]

cmds = [f"forceload add {X-40} {Z-40} {X+40} {Z+40}", "gamerule doMobSpawning false", "time set noon",
        f"fill {X-36} {Y-1} {Z-36} {X+36} {Y-1} {Z+36} minecraft:grass_block",
        f"fill {X-36} {Y} {Z-36} {X+36} {Y} {Z+36} minecraft:air",
        f"fill {X-24} {Y} {Z-24} {X+24} {Y+6} {Z+24} minecraft:air",   # under the 32768-block fill limit
        f"kill @e[type=!minecraft:player,x={X-40},y={Y-10},z={Z-40},dx=80,dy=30,dz=80]",
        "kill @e[type=aof_buddies:leafy_traveler]",       # Leafies left by other scenarios anywhere
        f"setblock {STAMPED[0]} {STAMPED[1]} {STAMPED[2]} minecraft:chest[facing=north]"]
for block, (x, y, z) in STORES.values():
    cmds.append(f"setblock {x} {y} {z} {block}")
cmds.append(f"setblock {CRATE[0]} {CRATE[1]} {CRATE[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(*LOAD)}}}")
say(cmds)
say([f"leafy stamp {STAMPED[0]} {STAMPED[1]} {STAMPED[2]} up 8 8 red 64"])
say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
     f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
for _ in range(10):
    time.sleep(2)
    r = run([f"leafy remember {CRATE[0]} {CRATE[1]} {CRATE[2]}"])[0].strip()
    if not r.startswith("0 "): break

# 1. the crate's load goes into the new storage. An empty chest is a last resort (owner, 13 Dec): a kind with no chest
#    of its own goes in with a related kind first (the torch with the cobblestone: both building things); unrelated
#    kinds each start one of the empty storages
t0 = time.time()
while time.time() - t0 < 300:
    time.sleep(5)
    if not ids(*CRATE): break
print(f" crate emptied after {time.time()-t0:.0f}s: left {ids(*CRATE)}")
time.sleep(20)                                    # let him put the last armful away
used = {}
for name, (_, p) in STORES.items():
    got = ids(*p)
    used[name] = got
    print(f"  {name}: {got}")
placed = sorted(i for g in used.values() for i in g)
check(placed == sorted(i for i, _ in LOAD), "every item from the crate went into the new, empty storage")
FAMILY = {"minecraft:cobblestone": "building", "minecraft:torch": "building", "minecraft:book": "books", "minecraft:arrow": "gear",
          "minecraft:iron_ingot": "minerals", "minecraft:cooked_beef": "provisions"}
check(all(len({FAMILY.get(i, i) for i in g}) <= 1 for g in used.values()), "each storage holds one family of things, never unrelated ones together")
fams = {FAMILY.get(i, i) for i, _ in LOAD}
check(sum(1 for g in used.values() if g) == len(fams), f"he started one storage per family ({len(fams)}), keeping the others free, of every kind")
check(ids(*STAMPED) == [], "the stamped chest stays empty, though it was the nearest")

# 2. idle in Organize mode: he stays by his chests
far = 0.0
for _ in range(24):                               # 2 minutes
    time.sleep(5)
    p = leafy_pos()
    if p: far = max(far, math.hypot(p[0] - (X + .5), p[2] - (Z + .5)))
check(far <= 8, f"idle in Organize mode he stays by his chests (farthest {far:.1f} blocks)")

# 3. Free mode: he wanders and leaves the chests alone
before = {n: ids(*p) for n, (_, p) in STORES.items()}
say([f"data merge entity {LEAFY} {{LeafyMode:3}}",
     f"setblock {CRATE[0]} {CRATE[1]} {CRATE[2]} air",
     f"setblock {CRATE[0]} {CRATE[1]} {CRATE[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:cooked_beef', 8))}}}"])
far = 0.0
for _ in range(36):                               # 3 minutes
    time.sleep(5)
    p = leafy_pos()
    if p: far = max(far, math.hypot(p[0] - (X + .5), p[2] - (Z + .5)))
check(far > 8, f"in Free mode he wanders (farthest {far:.1f} blocks)")
check(ids(*CRATE) == ["minecraft:cooked_beef"] and before == {n: ids(*p) for n, (_, p) in STORES.items()},
      "in Free mode he leaves the crate and chests alone")
sys.exit(1 if fails else 0)

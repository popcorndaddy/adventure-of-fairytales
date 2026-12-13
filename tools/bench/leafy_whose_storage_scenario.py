"""Bench (Storage Index spec 7, owner's rules of 13 Dec): a Leafy only uses a player's storage, meaning placed by a
player or labelled with an item frame (storerooms marked with the staff come in phase 3). Shulker boxes count like
chests. A Leafy saved before this rule claims the storage around his spot once; a new one doesn't.
Commands place blocks without a player, so here 'placed by a player' can only be shown through the one-time claim.
Usage: python3 leafy_whose_storage_scenario.py"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def held(x, y, z):
    return set(re.findall(r'id: "minecraft:([a-z_]+)"', run([f"data get block {x} {y} {z} Items"])[0]))
def setup(X, Y, Z):
    say([f"forceload add {X-20} {Z-20} {X+20} {Z+20}", f"fill {X-16} {Y-1} {Z-16} {X+16} {Y-1} {Z+16} minecraft:grass_block",
         f"fill {X-16} {Y} {Z-16} {X+16} {Y+5} {Z+16} minecraft:air", f"kill @e[type=!minecraft:player,x={X-16},y={Y-2},z={Z-16},dx=32,dy=10,dz=32]"])
def leafy(X, Y, Z, new):
    marker = "AofStorageRule:1," if new else ""
    say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{{marker}Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
def settle(cells, limit=150):
    t0, prev, last = time.time(), None, time.time()
    while time.time() - t0 < limit:
        time.sleep(4)
        snap = [held(*c) for c in cells]
        if snap != prev: prev, last = snap, time.time()
        elif time.time() - last > 24: break

say(["forceload remove all", "gamerule doMobSpawning false", "time set noon", "kill @e[type=aof_buddies:leafy_traveler]"])
time.sleep(2)

# 1. a new Leafy: only labelled storage is his owner's; a plain chest the world placed is left alone
X, Y, Z = 760, 200, 60
setup(X, Y, Z)
time.sleep(5)
PLAIN, FOOD, SHULKER, CRATE = (X - 4, Y, Z - 3), (X, Y, Z - 3), (X + 4, Y, Z - 3), (X, Y, Z + 3)
say([f"setblock {PLAIN[0]} {Y} {PLAIN[2]} minecraft:chest[facing=south]",
     f"setblock {FOOD[0]} {Y} {FOOD[2]} minecraft:chest[facing=south]",
     f"setblock {SHULKER[0]} {Y} {SHULKER[2]} minecraft:shulker_box[facing=up]",
     f'summon minecraft:item_frame {FOOD[0]} {Y} {FOOD[2] + 1} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:bread",Count:1b}}}}',
     f'summon minecraft:item_frame {SHULKER[0]} {Y} {SHULKER[2] + 1} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:iron_ingot",Count:1b}}}}',
     f"setblock {CRATE[0]} {Y} {CRATE[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:bread', 16), ('minecraft:iron_ingot', 12), ('minecraft:cobblestone', 32))}}}"])
leafy(X, Y, Z, new=True)
say([f"leafy remember {CRATE[0]} {Y} {CRATE[2]}"])
settle([PLAIN, FOOD, SHULKER, CRATE])
check(held(*PLAIN) == set(), f"a new Leafy leaves a chest the world placed alone ({held(*PLAIN)})")
check("bread" in held(*FOOD), f"and uses one labelled with an item frame ({held(*FOOD)})")
check("iron_ingot" in held(*SHULKER), f"a labelled shulker box is used like a chest ({held(*SHULKER)})")
check("cobblestone" in held(*CRATE), f"what has no place of his owner's stays in the crate ({held(*CRATE)})")

# 2. a Leafy saved before the rule: the storage around his spot becomes his owner's, once
X, Y, Z = 760, 200, 140
setup(X, Y, Z)
time.sleep(5)
A, B, CR = (X - 2, Y, Z - 3), (X + 2, Y, Z - 3), (X, Y, Z + 3)
say([f"setblock {A[0]} {Y} {A[2]} minecraft:chest[facing=south]", f"setblock {B[0]} {Y} {B[2]} minecraft:chest[facing=south]",
     f"setblock {CR[0]} {Y} {CR[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:bread', 16), ('minecraft:cobblestone', 32))}}}"])
leafy(X, Y, Z, new=False)
say([f"leafy remember {CR[0]} {Y} {CR[2]}"])
settle([A, B, CR])
check(held(*A) | held(*B) >= {"bread", "cobblestone"}, f"a Leafy from before the rule claims the storage around him ({held(*A)}, {held(*B)})")
saved = run([f"data get entity @e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},distance=..20,limit=1] AofStorageRule"])[0]
check(re.search(r"\b1\b", saved) is not None, f"and only once: he's marked as done ({saved.strip()[:80]})")
say(["kill @e[type=aof_buddies:leafy_traveler]", "forceload remove all"])
sys.exit(1 if fails else 0)

"""Bench (Storage Index spec 14-15): two Leafies share one storeroom and one crate. Everything gets put away, no item is
duplicated or lost (totals match exactly), every transfer adds up, two Leafies never hold the same chest at once,
and every delivery is closed.
Usage: python3 leafy_competing_scenario.py"""
import re, sys, time
from collections import Counter
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 660, 200, -120
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def contents(x, y, z):
    r = run([f"data get block {x} {y} {z} Items"])[0]
    c = Counter()
    for iid, n in re.findall(r'id: "([a-z_]+:[a-z_]+)"[^}]*?Count: (\d+)b', r): c[iid] += int(n)
    for n, iid in re.findall(r'Count: (\d+)b, id: "([a-z_]+:[a-z_]+)"', r): c[iid] += int(n)
    return c

HAUL = [("minecraft:cooked_beef", 32), ("minecraft:iron_ingot", 48), ("minecraft:torch", 64), ("minecraft:cobblestone", 64),
        ("minecraft:arrow", 64), ("minecraft:book", 16), ("minecraft:oak_log", 64), ("minecraft:bread", 24), ("minecraft:gold_ingot", 20),
        ("minecraft:string", 30), ("minecraft:bone", 40), ("minecraft:stone", 64)]
CRATE = (X, Y, Z + 3)
CHESTS = [(X - 12 + 2 * i, Y, Z - 3) for i in range(13)]      # one for each kind, and one spare
say(["forceload remove all"]); time.sleep(2)
say([f"forceload add {X-24} {Z-24} {X+24} {Z+24}", "gamerule doMobSpawning false", "time set noon", "creature mind on",
     f"fill {X-20} {Y-1} {Z-20} {X+20} {Y-1} {Z+20} minecraft:grass_block", f"fill {X-16} {Y} {Z-16} {X+16} {Y+5} {Z+16} minecraft:air",
     "kill @e[type=aof_buddies:leafy_traveler]"])
time.sleep(6)
cmds = [f"setblock {x} {y} {z} minecraft:chest[facing=south]" for x, y, z in CHESTS]
cmds.append(f"setblock {CRATE[0]} {CRATE[1]} {CRATE[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(*HAUL)}}}")
say(cmds)
for i in range(2):
    say([f'summon aof_buddies:leafy_traveler {X + 2 * i - 1} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
    say([f"leafy remember {CRATE[0]} {CRATE[1]} {CRATE[2]}"])
total_in = Counter(dict(HAUL))
clash, last_change, prev = False, time.time(), None
t0 = time.time()
while time.time() - t0 < 240:
    time.sleep(4)
    r = run(["storage reservations"])[0]
    holders = re.findall(r"task sort:(-?\d+) by (\w+)", r)
    per_chest = Counter(p for p, _ in holders)
    if any(v > 1 for v in per_chest.values()): clash = True
    snap = [contents(*c) for c in CHESTS] + [contents(*CRATE)]
    if snap != prev: prev, last_change = snap, time.time()
    elif time.time() - last_change > 30: break
crate_left = contents(*CRATE)
stored = Counter()
for c in CHESTS: stored += contents(*c)
check(sum(crate_left.values()) == 0, f"the crate was emptied ({dict(crate_left)})")
everywhere = stored + crate_left
check(everywhere == total_in, f"nothing duplicated or lost: every count matches ({'ok' if everywhere == total_in else dict((everywhere - total_in) + (total_in - everywhere))})")
tx = run(["storage tx"])[0]
m = re.search(r"(\d+) recent transfers, (\d+) failed", tx)
check(m and int(m.group(2)) == 0, f"every transfer added up ({tx.splitlines()[0]})")
check(not clash, "two Leafies never held the same chest at once")
r = run(["storage reservations"])[0]
check("0 deliveries under way" in r, f"every delivery was closed ({r.splitlines()[0]})")
say(["kill @e[type=aof_buddies:leafy_traveler]"])
sys.exit(1 if fails else 0)

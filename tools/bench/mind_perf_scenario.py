"""Bench: what the Creature Mind costs. 30 Leafies (organizing, with chests and a crate) plus 5 Cave Dwellers in one
area; server tick time is read with Forge's /forge tps with minds on and off.
Usage: python3 mind_perf_scenario.py"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 480, 200, 40
N, D = 30, 5
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def tick_ms(samples=6):
    vals = []
    for _ in range(samples):
        time.sleep(5)
        r = run(["forge tps minecraft:overworld"])[0]
        m = re.search(r"Mean tick time: ([\d.]+) ms", r)
        if m: vals.append(float(m.group(1)))
    return sum(vals) / len(vals) if vals else -1

say([f"forceload add {X-40} {Z-40} {X+40} {Z+40}", "gamerule doMobSpawning false", "time set noon",
     f"fill {X-30} {Y-1} {Z-30} {X+30} {Y-1} {Z+30} minecraft:grass_block",
     f"fill {X-24} {Y} {Z-24} {X+24} {Y+5} {Z+24} minecraft:air",
     "kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=aof_buddies:cave_dweller]",
     f"kill @e[type=!minecraft:player,x={X-40},y={Y-10},z={Z-40},dx=80,dy=30,dz=80]"])
base = tick_ms(4)
print(f"  empty area: {base:.2f} ms/tick")
cmds = []
for i in range(12):                                         # a storage room: 12 chests and a crate
    cmds.append(f"setblock {X-6+i} {Y} {Z-8} minecraft:chest[facing=south]")
cmds.append(f"setblock {X} {Y} {Z-4} aof_industry:sorting_crate[facing=south]{{Items:{items(('minecraft:cobblestone', 64), ('minecraft:bread', 16), ('minecraft:iron_ingot', 32))}}}")
for i in range(N):
    x, z = X - 10 + (i % 10) * 2, Z + (i // 10) * 3
    cmds.append(f'summon aof_buddies:leafy_traveler {x} {Y} {z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:{2 if i % 2 == 0 else 3},SortingCharm:1b,'
                f'Home:{as_long(x, Y, z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}')
for i in range(D):
    cmds.append(f'summon aof_buddies:cave_dweller {X - 20 + i * 8} {Y} {Z - 35} {{PersistenceRequired:1b}}')   # out of the Leafies' sight
say(cmds)
time.sleep(10)
say(["creature mind on", "creature perf"])
on = tick_ms()
perf = run(["creature perf"])[0].strip()
print(f"  {N} Leafies + {D} Cave Dwellers: {perf}")
print(f"  whole server, minds on: {on:.2f} ms/tick (noisy on this shared machine; the line above is the minds alone)")
m = re.search(r"([\d.]+) ms of thinking per server tick", perf)
cost = float(m.group(1)) if m else 99
ok = cost < 2.0
print(("PASS " if ok else "FAIL ") + f"minds for {N + D} creatures think for under 2 ms per tick ({cost:.3f} ms; a tick has 50)")
say(["kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=aof_buddies:cave_dweller]"])
sys.exit(0 if ok else 1)

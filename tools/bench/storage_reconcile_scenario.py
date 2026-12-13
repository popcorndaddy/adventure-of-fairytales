"""Bench (Storage Index spec 8): the index keeps itself accurate in the background, a few stale records at a time,
without a Leafy looking. Contents changed by a command (no event, like a machine would) are picked up; a container
that was removed is recorded as gone.
Usage: python3 storage_reconcile_scenario.py"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long

fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])

X, Y, Z = 840, 200, 60
CH = (X, Y, Z - 3)
say(["forceload remove all", "gamerule doMobSpawning false", "kill @e[type=aof_buddies:leafy_traveler]",
     f"forceload add {X-20} {Z-20} {X+20} {Z+20}", f"fill {X-10} {Y-1} {Z-10} {X+10} {Y-1} {Z+10} minecraft:grass_block",
     f"fill {X-10} {Y} {Z-10} {X+10} {Y+4} {Z+10} minecraft:air", f"kill @e[type=!minecraft:player,x={X-10},y={Y-2},z={Z-10},dx=20,dy=8,dz=20]"])
time.sleep(4)
say([f'setblock {CH[0]} {Y} {CH[2]} minecraft:chest[facing=south]{{Items:[{{Slot:0b,id:"minecraft:iron_ingot",Count:10b}}]}}',
     f'summon minecraft:item_frame {CH[0]} {Y} {CH[2] + 1} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:iron_ingot",Count:1b}}}}',
     f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{AofStorageRule:1,Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
     f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
at = lambda: run([f"storage at {CH[0]} {Y} {CH[2]}"])[0]
for _ in range(15):
    time.sleep(3)
    if "iron_ingot=10" in at(): break
check("iron_ingot=10" in at(), f"the chest is in the index ({at().strip()[:90]})")
say(["kill @e[type=aof_buddies:leafy_traveler]"])               # no Leafy from here on
before = int(re.search(r"(\d+) re-checked", run(["storage stats"])[0]).group(1))
say([f'item replace block {CH[0]} {Y} {CH[2]} container.1 with minecraft:gold_ingot 7'])
for _ in range(10):
    time.sleep(3)
    if "gold_ingot=7" in at(): break
check("gold_ingot=7" in at(), f"contents changed by a command are picked up with no Leafy near ({at().strip()[:100]})")
after = int(re.search(r"(\d+) re-checked", run(["storage stats"])[0]).group(1))
check(after > before, f"by the background pass ({before} -> {after} re-checked)")
say([f"setblock {CH[0]} {Y} {CH[2]} minecraft:air"])                # no break event: a command, like a machine
for _ in range(10):
    time.sleep(3)
    if "MISSING" in at() or "not in the index" in at(): break
check("MISSING" in at() or "not in the index" in at(), f"a removed container is recorded as gone ({at().strip()[:90]})")
say(["forceload remove all"])
sys.exit(1 if fails else 0)

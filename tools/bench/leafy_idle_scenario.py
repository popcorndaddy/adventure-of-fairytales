"""Bench (owner report, 13 Dec): once there's nothing left he can do, a Leafy stops opening chests and the crate.
Like the owner's base: sorted chests, and a crate holding more kinds with no home than its unsure row can take.
Usage: python3 leafy_idle_scenario.py"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
visits = lambda: int(re.search(r"(\d+) containers opened", run(["storage stats"])[0]).group(1))

X, Y, Z = 1000, 200, 60
say(["forceload remove all", "gamerule doMobSpawning false", "kill @e[type=aof_buddies:leafy_traveler]",
     f"forceload add {X-20} {Z-20} {X+20} {Z+20}", f"fill {X-12} {Y-1} {Z-12} {X+12} {Y-1} {Z+12} minecraft:grass_block",
     f"fill {X-12} {Y} {Z-12} {X+12} {Y+5} {Z+12} minecraft:air", f"kill @e[type=!minecraft:player,x={X-12},y={Y-2},z={Z-12},dx=24,dy=10,dz=24]"])
time.sleep(4)
chests = [(X - 4, Z - 4, (("minecraft:bread", 20), ("minecraft:apple", 10))), (X, Z - 4, (("minecraft:iron_ingot", 30), ("minecraft:gold_ingot", 12))),
          (X + 4, Z - 4, (("minecraft:oak_log", 64), ("minecraft:birch_log", 32)))]
cmds = [f"setblock {x} {Y} {z} minecraft:chest[facing=south]{{Items:{items(*it)}}}" for x, z, it in chests]
homeless = [("minecraft:" + n, 3) for n in ("diamond", "emerald", "ender_pearl", "blaze_rod", "slime_ball", "ghast_tear", "nether_star", "prismarine_shard",
                                             "phantom_membrane", "nautilus_shell", "heart_of_the_sea", "rabbit_foot")]
cmds.append(f"setblock {X} {Y} {Z + 4} aof_industry:sorting_crate[facing=north]{{Items:{items(*homeless)}}}")
say(cmds)
for _ in range(5):
    say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}', f"leafy remember {X} {Y} {Z + 4}"])
    time.sleep(3)
    if "passed" in run([f"execute if entity @e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},distance=..8]"])[0]: break
time.sleep(90)                                            # let him do everything he can
v0 = visits(); time.sleep(150); v1 = visits()
print(f"  containers opened in 2.5 minutes after settling: {v1 - v0}")
check(v1 - v0 <= 2, f"with nothing left to do, he stops opening containers ({v1 - v0} in 2.5 minutes)")
say(["kill @e[type=aof_buddies:leafy_traveler]"])

# 2. something his backpack can't hold (a shulker box) that belongs in another chest: he must not keep coming back for it
say([f"fill {X-12} {Y} {Z-12} {X+12} {Y+5} {Z+12} minecraft:air", f"kill @e[type=!minecraft:player,x={X-12},y={Y-2},z={Z-12},dx=24,dy=10,dz=24]"])
time.sleep(3)
say([f'setblock {X - 3} {Y} {Z - 4} minecraft:chest[facing=south]{{Items:[{{Slot:0b,id:"minecraft:bread",Count:20b}},{{Slot:1b,id:"minecraft:apple",Count:10b}},'
     f'{{Slot:2b,id:"minecraft:cooked_beef",Count:10b}},{{Slot:3b,id:"minecraft:shulker_box",Count:1b}}]}}',
     f"setblock {X + 3} {Y} {Z - 4} minecraft:chest[facing=south]",
     f'summon minecraft:item_frame {X + 3} {Y} {Z - 3} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:shulker_box",Count:1b}}}}',
     f'summon minecraft:item_frame {X - 3} {Y} {Z - 3} {{Facing:3b,Fixed:1b,Item:{{id:"minecraft:bread",Count:1b}}}}'])
for _ in range(5):
    say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
    time.sleep(3)
    if "passed" in run([f"execute if entity @e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},distance=..8]"])[0]: break
time.sleep(40)
v0 = visits(); time.sleep(120); v1 = visits()
print(f"  containers opened in 2 minutes with an item he can't carry: {v1 - v0}")
check(v1 - v0 <= 2, f"an item his backpack can't hold doesn't keep him coming back ({v1 - v0} in 2 minutes)")
say(["kill @e[type=aof_buddies:leafy_traveler]", "forceload remove all"])
sys.exit(1 if fails else 0)

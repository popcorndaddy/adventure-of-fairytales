"""Bench (Storage Index, owner's decisions of 13 Dec): marking a chest makes it storage every Leafy may use; rooms are
drawn as boxes and kept apart; a lesson belongs to the room its chest is in, and moves with it when rooms change.
The staff's clicks need a player, so this drives the same code through /storage mark and /storage room.
Usage: python3 storerooms_scenario.py"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    out = run(cmds)
    for c, o in zip(cmds, out):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
    return out
def held(x, y, z):
    return set(re.findall(r'id: "minecraft:([a-z_]+)"', run([f"data get block {x} {y} {z} Items"])[0]))

X, Y, Z = 920, 200, 60
say(["forceload remove all", "storage rooms clear", "gamerule doMobSpawning false", "kill @e[type=aof_buddies:leafy_traveler]",
     f"forceload add {X-30} {Z-30} {X+30} {Z+30}", f"fill {X-24} {Y-1} {Z-16} {X+24} {Y-1} {Z+16} minecraft:grass_block",
     f"fill {X-24} {Y} {Z-16} {X+24} {Y+5} {Z+16} minecraft:air", f"kill @e[type=!minecraft:player,x={X-24},y={Y-2},z={Z-16},dx=48,dy=10,dz=32]"])
time.sleep(4)

# 1. marking: a chest the world placed is ignored until someone marks it
CH, CR = (X - 3, Y, Z - 3), (X, Y, Z + 3)
say([f"setblock {CH[0]} {Y} {CH[2]} minecraft:chest[facing=south]",
     f"setblock {CR[0]} {Y} {CR[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:bread', 16))}}}",
     f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{AofStorageRule:1,Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
     f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}',
     f"leafy remember {CR[0]} {Y} {CR[2]}"])
for _ in range(5):                                       # after a restart the first summon can be lost: check, retry
    time.sleep(3)
    if "1" in run([f"execute if entity @e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},distance=..8]"])[0]: break
    say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{AofStorageRule:1,Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}', f"leafy remember {CR[0]} {Y} {CR[2]}"])
time.sleep(30)
check(held(*CH) == set(), f"an unmarked chest the world placed is left alone ({held(*CH)})")
# (what couldn't go anywhere went to the crate's "unsure" row, which waits for a player; so refill the crate)
say([f"storage mark {CH[0]} {Y} {CH[2]}", f"setblock {CR[0]} {Y} {CR[2]} minecraft:air",
     f"setblock {CR[0]} {Y} {CR[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:bread', 16))}}}"])
for _ in range(20):
    time.sleep(3)
    if "bread" in held(*CH): break
check("bread" in held(*CH), f"once marked, Leafy uses it for what comes in next ({held(*CH)}; crate {held(*CR)}; "
      + run([f"execute positioned {X} {Y} {Z} run storage why minecraft:bread", f"storage at {CH[0]} {Y} {CH[2]}"])[0].strip()[:120] + ")")
out = say([f"storage mark {CH[0]} {Y} {CH[2]}"])[0]
check("unmarked" in out, f"marking it again unmarks it ({out.strip()})")
say(["kill @e[type=aof_buddies:leafy_traveler]"])

# 2. rooms and lessons: a lesson is filed with its chest's room, and moves when a room is drawn around it
T = (X + 10, Y, Z)                                        # the torch chest
say([f"setblock {T[0]} {Y} {T[2]} minecraft:chest[facing=south]", f"leafy teach minecraft:torch {T[0]} {Y} {T[2]}"])
les = lambda x, z: run([f"storage lessons {x} {Y} {z}"])[0]
check("here: loose" in les(*T[::2]) and "minecraft:torch" in les(*T[::2]), f"with no rooms, the lesson is a loose one ({les(*T[::2]).strip()[:80]})")
r1 = say([f"storage room {T[0]-2} {Y} {T[2]-2} {T[0]+2} {Y+3} {T[2]+2}"])[0]
check("Storeroom" in r1, f"a box makes a room ({r1.strip()})")
inside = les(*T[::2])
check("here: room:" in inside and "minecraft:torch" in inside, f"the lesson moved into the room drawn around its chest ({inside.strip()[:80]})")
check("minecraft:torch" not in les(X - 3, Z - 3), f"outside the room it no longer applies ({les(X - 3, Z - 3).strip()[:80]})")
r2 = say([f"storage room {T[0]+4} {Y} {T[2]-2} {T[0]+8} {Y+3} {T[2]+2}"])[0]                  # a wall's width away
other = les(T[0] + 6, T[2])
check(r2.strip() != r1.strip() and "minecraft:torch" not in other, f"a room one block away is separate, and the lesson doesn't reach it ({r2.strip()}; {other.strip()[:60]})")
r3 = say([f"storage room {T[0]+3} {Y} {T[2]-2} {T[0]+3} {Y+3} {T[2]+2}"])[0]                  # touching both: refused
check("refused" in r3, f"a box touching two rooms is refused, so rooms never run together ({r3.strip()})")
say(["forceload remove all"])
sys.exit(1 if fails else 0)

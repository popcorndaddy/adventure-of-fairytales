"""Bench: a creature's mind survives its chunk unloading and loading again: same personality, same bonds, same
memories, same learned preferences.
Usage: python3 mind_persistence_scenario.py"""
import re, sys, time
from rcon import run

X, Y, Z = 2000, 200, 2000          # far from everything else, so nothing keeps the chunk loaded
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
S = "@e[tag=pm,limit=1]"
def snapshot():
    r = run([f"creature inspect {S}", f"creature memory {S}", f"creature prefs {S}", f"creature bonds {S}"])
    traits = re.search(r"traits: (.*)", r[0])
    return (traits.group(1) if traits else None, r[1], r[2], r[3])

say([f"forceload add {X-8} {Z-8} {X+8} {Z+8}"])
# a chunk's entities load a few seconds after its blocks; anything summoned before that goes straight to disk
for _ in range(20):
    time.sleep(1)
    if "passed" in run([f'summon minecraft:armor_stand {X} {Y+3} {Z} {{Tags:["probe"],NoGravity:1b,Invisible:1b}}', "execute if entity @e[tag=probe]"])[1]: break
say(["kill @e[tag=probe]"])
say([f"fill {X-8} {Y-1} {Z-8} {X+8} {Y-1} {Z+8} minecraft:grass_block",
     f"fill {X-8} {Y} {Z-8} {X+8} {Y+4} {Z+8} minecraft:air", "creature mind on", "kill @e[tag=pm]",
     f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Tags:["pm"],PersistenceRequired:1b,NoAI:1b}}'])
time.sleep(3)
print("  leafy present:", run([f"execute if entity {S}"])[0].strip())
# give him some history: a friend who fed him three times (bond + favourite food), a hurt (memory + danger place)
FRIEND = "00000009-0000-0009-0000-000000000009"
say([f"creature event {S} fed minecraft:glow_berries {FRIEND}" for _ in range(3)] + [f"creature event {S} hurt - {FRIEND}"])
time.sleep(2)
before = snapshot()
print("  before:", (before[0] or "")[:80])
check(before[0] is not None and "food:minecraft:glow_berries" in before[2], "he has a personality and a learned favourite food")
check("00000009" in before[3], "and a bond with the friend who fed him")

# unload: drop the forceload; nothing else keeps it loaded
say([f"forceload remove {X-8} {Z-8} {X+8} {Z+8}"])
time.sleep(15)
gone = "count" not in run([f"execute if entity {S}"])[0]
check(gone, "his chunk unloaded (he's gone from the world)")
say([f"forceload add {X-8} {Z-8} {X+8} {Z+8}"])
time.sleep(6)
after = snapshot()
check(after[0] == before[0], "same personality after reloading")
check(after[2] == before[2], "same learned preferences")
mem_b = sorted(re.findall(r"  (\S+) x\d+", before[1])); mem_a = sorted(re.findall(r"  (\S+) x\d+", after[1]))
check(mem_a == mem_b and len(mem_b) > 0, f"same memories ({mem_b})")
check(("place danger" in after[1]) == ("place danger" in before[1]), "same remembered places")
bond = lambda r: re.search(r"00000009\S* \(\w+\): regard ([-+\d.]+)", r)
check(bond(after[3]) is not None and bond(after[3]).group(1) == bond(before[3]).group(1), "same bond with his friend")
say([f"kill {S}", f"forceload remove {X-8} {Z-8} {X+8} {Z+8}"])
sys.exit(1 if fails else 0)

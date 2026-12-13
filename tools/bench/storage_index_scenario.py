"""Bench: the Storage Index (phase 1). A Leafy discovers the storage around him into the index; a double chest is one
container; "where is iron" works; a replaced container is new storage that inherits nothing; a container in an
unloaded chunk is kept but marked unverified; the index is saved with the world.
Usage: python3 storage_index_scenario.py"""
import os, re, sys, time
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 540, 200, 200
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def at(x, y, z): return run([f"storage at {x} {y} {z}"])[0].strip()

FAR = (X + 36, Y, Z)                       # chunk 36: two chunks past the kept-loaded area (chunks 32-34), so it fully unloads
say(["forceload remove all"])
time.sleep(3)
say([f"forceload add {X-20} {Z-20} {X+4} {Z+20}", f"forceload add {FAR[0]} {FAR[2]}", "gamerule doMobSpawning false", "time set noon",
     f"fill {X-20} {Y-1} {Z-20} {X+40} {Y-1} {Z+20} minecraft:grass_block", f"fill {X-16} {Y} {Z-16} {X+40} {Y+4} {Z+16} minecraft:air",
     "kill @e[type=aof_buddies:leafy_traveler]",
     f"setblock {X-3} {Y} {Z+3} minecraft:chest[facing=north,type=left]{{Items:{items(('minecraft:iron_ingot', 20))}}}",
     f"setblock {X-2} {Y} {Z+3} minecraft:chest[facing=north,type=right]{{Items:{items(('minecraft:iron_ingot', 30))}}}",
     f"setblock {X+2} {Y} {Z+3} minecraft:chest[facing=north]{{Items:{items(('minecraft:bread', 5))}}}",
     f"setblock {X+4} {Y} {Z+3} minecraft:barrel[facing=up]",
     f"setblock {FAR[0]} {FAR[1]} {FAR[2]} minecraft:chest[facing=north]{{Items:{items(('minecraft:gold_ingot', 7))}}}"])
time.sleep(6)
say([f'summon aof_buddies:leafy_traveler {X+8} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
     f'Home:{as_long(X + 8, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
for _ in range(20):
    time.sleep(2)
    if "gen" in at(X + 2, Y, Z + 3) and "gen" in at(*FAR): break
s = run(["storage stats"])[0]
n = int(re.search(r"(\d+) containers", s).group(1)) if re.search(r"(\d+) containers", s) else 0
check(n >= 4, f"he discovered the storage around him ({s.strip()})")
l, r = at(X - 3, Y, Z + 3), at(X - 2, Y, Z + 3)
check("gen" in l and l == r, f"a double chest is one container ({l[:60]})")
f = run(["storage find minecraft:iron_ingot"])[0].strip()
check(f"{X-3}, {Y}, {Z+3} x50" in f, f"where is iron: the double chest, all 50, as one container ({f[:120]})")

before = at(X + 2, Y, Z + 3)
say([f"setblock {X+2} {Y} {Z+3} minecraft:barrel[facing=up]"])
for _ in range(15):
    time.sleep(2)
    after = at(X + 2, Y, Z + 3)
    if "barrel" in after: break
g0 = int(re.search(r"gen (\d+)", before).group(1)); g1 = int(re.search(r"gen (\d+)", after).group(1)) if "gen" in after else -1
check("barrel" in after and g1 > g0 and "bread" not in after, f"a replaced container is new storage that inherits nothing ({after[:70]})")

g = run(["storage find minecraft:gold_ingot"])[0].strip()
far = f"[{FAR[0]}, {FAR[1]}, {FAR[2]} x7"
def entry(text):                                  # this chest's own entry in a /storage find answer
    m = re.search(re.escape(far) + r"( unverified)?\]", text); return m.group(0) if m else ""
check(entry(g) == far + "]", f"the far chest was found while its chunk was loaded ({entry(g) or g[:90]})")
# a Leafy only surveys near himself, where chunks are loaded; "where is it" from elsewhere must check access itself.
# Unload everything (no players on the bench), then ask.
say(["kill @e[type=aof_buddies:leafy_traveler]", "forceload remove all"])
for _ in range(20):
    time.sleep(2)
    fg = run(["storage find minecraft:gold_ingot"])[0].strip()
    if "unverified" in entry(fg): break
check(entry(fg) == far + " unverified]", f"a chest in an unloaded chunk is kept but unverified ({entry(fg) or fg[:90]})")

say(["save-all flush"])
time.sleep(2)
path = "/home/claude/testbench/server/world/data/aof_storage_index.dat"
check(os.path.exists(path) and os.path.getsize(path) > 100, f"the index is saved with the world ({os.path.getsize(path) if os.path.exists(path) else 0} bytes)")
say(["kill @e[type=aof_buddies:leafy_traveler]"])
sys.exit(1 if fails else 0)

"""Bench: the Cave Dweller must not spawn on its own while it's switched off, but must still exist (/summon and the
spawn egg keep working for testing). Natural spawns, chunk generation and spawners all go through the game's spawn
rule, which /leafy spawncheck calls directly (the bench has no players, so nothing spawns naturally here).
PASS/FAIL; exit 1 on FAIL."""
import re, sys, time
from rcon import run
X, Y, Z = 0, 20, 300
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1

run(["difficulty hard", f"forceload add {X-16} {Z-16} {X+16} {Z+16}"]); time.sleep(20)   # entities in fresh chunks load a little after the chunk
run([f"fill {X-10} {Y-1} {Z-10} {X+10} {Y+6} {Z+10} minecraft:stone", f"fill {X-9} {Y} {Z-9} {X+9} {Y+5} {Z+9} minecraft:air",
     f"kill @e[type=!player,x={X-12},y={Y-2},z={Z-12},dx=24,dy=10,dz=24]"])
time.sleep(2)
for reason in ("natural", "chunk_generation", "spawner", "structure"):
    r = run([f"leafy spawncheck {X} {Y} {Z} {reason}"])[0].strip(); print(" ", r)
    check("allowed 0/40" in r, f"no Cave Dweller may spawn by {reason} in a dark cave room at y {Y}")
for _ in range(5):                  # right after a restart the room's entities may still be loading
    run([f"summon aof_buddies:cave_dweller {X+3} {Y} {Z+3}"]); time.sleep(2)
    r = run([f"execute if entity @e[type=aof_buddies:cave_dweller,x={X-12},y={Y-2},z={Z-12},dx=24,dy=10,dz=24]"])[0]
    if "count" in r: break
check("count:" in r, "/summon still makes one (he isn't erased)")
run([f"kill @e[type=aof_buddies:cave_dweller,x={X-12},y={Y-2},z={Z-12},dx=24,dy=10,dz=24]"])
sys.exit(1 if fails else 0)

"""Bench: bosses fight hired knights like players (closest / most damage), and Leafy hides from bosses.
Each boss gets its own walled pen far from the others. PASS/FAIL lines; exit 1 on FAIL."""
import re, sys, time
from rcon import run
def as_long(x, y, z): return ((x & 0x3FFFFFF) << 38) | ((z & 0x3FFFFFF) << 12) | (y & 0xFFF)

BOSSES = sys.argv[1:] or ["twilightforest:minoshroom", "aquamirae:captain_cornelia", "cataclysm:netherite_monstrosity", "irons_spellbooks:dead_king"]
Y = 200
OWNER = "[I;1,2,3,4]"
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def info(x, z): return run([f"leafy boss {x} {Y} {z}"])[0].strip()

run(["difficulty hard"])          # on peaceful, bosses vanish the moment they're summoned
for n, boss in enumerate(BOSSES):
    X, Z = 600 + n * 80, 0
    run([f"forceload add {X-24} {Z-24} {X+24} {Z+24}", f"fill {X-20} {Y-1} {Z-20} {X+20} {Y-1} {Z+20} minecraft:bedrock",
         f"fill {X-20} {Y} {Z-20} {X+20} {Y+12} {Z+20} minecraft:air",
         f"fill {X-20} {Y} {Z-20} {X+20} {Y+12} {Z-20} minecraft:barrier", f"fill {X-20} {Y} {Z+20} {X+20} {Y+12} {Z+20} minecraft:barrier",
         f"fill {X-20} {Y} {Z-20} {X-20} {Y+12} {Z+20} minecraft:barrier", f"fill {X+20} {Y} {Z-20} {X+20} {Y+12} {Z+20} minecraft:barrier",
         f"kill @e[x={X-20},y={Y},z={Z-20},dx=40,dy=12,dz=40,type=!player]",
         "gamerule doMobLoot false"])
    time.sleep(3)                  # let fresh chunks finish loading
    # Leafy, tame, 5 blocks from where the boss appears
    run([f'summon aof_buddies:leafy_traveler {X+5} {Y} {Z} {{Owner:{OWNER},PersistenceRequired:1b,LeafyMode:1,NoAI:0b}}'])
    run([f'summon {boss} {X} {Y} {Z} {{PersistenceRequired:1b,CustomName:\'"Boss"\'}}'])
    time.sleep(4)
    r = info(X, Z); print(" ", boss, "->", r[:200])
    check("hiding=true" in r, f"{boss}: Leafy hides when it's 5 blocks away")
    # two hired knights standing still (so only the test decides who hurts the boss): Near at 6 blocks, Far at 20
    run([f'summon aof_buddies:sworn_knight {X-6} {Y} {Z} {{Owner:{OWNER},PersistenceRequired:1b,Tags:["Near"],NoAI:1b,ActiveEffects:[{{Id:11,Amplifier:4b,Duration:99999}}]}}',
         f'summon aof_buddies:sworn_knight {X+14} {Y} {Z+14} {{Owner:{OWNER},PersistenceRequired:1b,Tags:["Far"],NoAI:1b,ActiveEffects:[{{Id:11,Amplifier:4b,Duration:99999}}]}}',
         f"kill @e[type=aof_buddies:leafy_traveler,x={X-20},y={Y},z={Z-20},dx=40,dy=12,dz=40]"])
    time.sleep(6)
    r = info(X, Z); print(" ", r[:200])
    check("target=Near" in r, f"{boss}: with no players around it goes for the closest hired knight")
    # the far knight hits it hard, repeatedly: it should turn on him
    for _ in range(6):
        run([f"damage @e[name=Boss,limit=1] 12 minecraft:mob_attack by @e[tag=Far,limit=1]"]); time.sleep(1)
    time.sleep(2)
    r = info(X, Z); print(" ", r[:200])
    check("target=Far" in r, f"{boss}: it turns on the knight doing the most damage")
    run([f"kill @e[x={X-20},y={Y},z={Z-20},dx=40,dy=12,dz=40,type=!player]"])
sys.exit(1 if fails else 0)

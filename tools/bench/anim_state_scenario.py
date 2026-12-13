"""Bench: the press reports the right animation state for each thing that can happen (Phase 1 Task 2).
Press slots: 0-2 inputs, 3 die, 4 fuel, 5 output. PASS/FAIL lines; exit 1 on any FAIL."""
import re, sys, time
from rcon import run
X, Y, Z = 60, 120, 40
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def state():
    r = run([f"aofi anim {X} {Y} {Z}"])[0]
    m = re.search(r"anim (\w+) for (-?\d+)", r)
    return (m.group(1), int(m.group(2))) if m else (r.strip(), -1)
def put(slot, item, n): run([f"item replace block {X} {Y} {Z} container.{slot} with {item} {n}"])
def clear(slot): run([f"item replace block {X} {Y} {Z} container.{slot} with air"])

run([f"forceload add {X-8} {Z-8} {X+8} {Z+8}", f"setblock {X} {Y} {Z} air", f"setblock {X} {Y} {Z} aof_industry:mechanical_press"])
time.sleep(1)
s = state(); check(s[0] == "IDLE", f"an empty press is IDLE ({s})")

put(3, "aof_industry:plate_die", 1); put(0, "minecraft:iron_ingot", 32); put(4, "minecraft:coal", 2)
time.sleep(0.3)
s = state(); check(s[0] == "ACTIVATE", f"lighting it plays ACTIVATE first ({s})")
time.sleep(1.5)
s = state(); check(s[0] == "OPERATE", f"then it settles into OPERATE ({s})")

clear(3); time.sleep(1)
s = state(); check(s[0] == "JAMMED", f"pulling the die while plates are wanted is JAMMED ({s})")

put(3, "aof_industry:plate_die", 1); put(5, "aof_industry:iron_plate", 64); time.sleep(1)
s = state(); check(s[0] == "PAUSE", f"a full output slot is PAUSE ({s})")

clear(5); clear(0); time.sleep(1)
s = state(); check(s[0] == "STARVED", f"burning with nothing to press is STARVED ({s})")

clear(4); run([f"data merge block {X} {Y} {Z} {{BurnLeft:10.0d}}"]); time.sleep(1.2)
s = state(); check(s[0] == "SHUTDOWN", f"when the fire goes out it plays SHUTDOWN ({s})")
time.sleep(2)
s = state(); check(s[0] == "IDLE", f"and comes to rest as IDLE ({s})")

put(0, "minecraft:iron_ingot", 4); time.sleep(1)
s = state(); check(s[0] == "STARVED", f"input but no fuel is STARVED ({s})")

t1 = state()[1]; time.sleep(1); t2 = state()[1]
check(t2 > t1, f"the state's start tick stays put while nothing changes ({t1} -> {t2})")
run([f"setblock {X} {Y} {Z} air"])
print("anim_state:", "ALL PASS" if fails == 0 else f"{fails} FAIL")
sys.exit(1 if fails else 0)

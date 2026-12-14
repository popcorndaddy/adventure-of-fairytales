"""Bench (owner approved 13 Dec): the Sorting Crate's amber lamp. The block state 'waiting' is true while items sit in
the inbox or the unsure row, false once the crate is empty (checked twice a second). Every tier.
Usage: python3 crate_lamp_scenario.py"""
import sys, time
from rcon import run
from leafy_scenario import items

fails = 0
def until(test, seconds=5):
    """The lamp updates every half second, but the server can lag after other scenarios: poll instead of guessing."""
    end = time.time() + seconds
    while time.time() < end:
        if test(): return True
        time.sleep(0.25)
    return False

def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
X, Y, Z = 1160, 200, 60
run(["forceload remove all", f"forceload add {X-4} {Z-4} {X+12} {Z+4}", f"fill {X-2} {Y} {Z-2} {X+12} {Y+2} {Z+2} minecraft:air"])
time.sleep(3)
for i, tier in enumerate(["", "iron_", "emberbrass_", "moonsilver_"]):
    x = X + i * 3
    b = f"aof_industry:{tier}sorting_crate"
    run([f"setblock {x} {Y} {Z} {b}[facing=north]{{Items:{items(('minecraft:bread', 4))}}}"])
    on = until(lambda: "passed" in run([f"execute if block {x} {Y} {Z} {b}[waiting=true]"])[0])
    run([f"data merge block {x} {Y} {Z} {{Items:[]}}"])
    off = until(lambda: "passed" in run([f"execute if block {x} {Y} {Z} {b}[waiting=false]"])[0])
    check(on and off, f"{tier or 'wooden '}crate: lamp on with items waiting, off when empty ({on}, {off})")
run(["forceload remove all"])
sys.exit(1 if fails else 0)

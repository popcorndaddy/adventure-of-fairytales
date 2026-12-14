"""Bench: machines wear in (redesign §9.3, mechanic 3, approved 13 Dec).
Each machine counts what it has made; at 500 / 5,000 / 25,000 it gains a seasoning step worth +5% speed (+15% at
most); the count goes with the machine when it's broken and into the next tier when upgraded; a server setting turns
it off. Uses /aofi machine <pos> (prints made, seasoning and work speed). Usage: python3 seasoning_scenario.py"""
import re, sys, time
from rcon import run

X, Y, Z = 460, 120, 400
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1

def info(x):
    r = run([f"aofi machine {x} {Y} {Z}"])[0]
    m = re.search(r"made (\d+), seasoning (\d), speed ([0-9.]+)", r)
    return (int(m.group(1)), int(m.group(2)), float(m.group(3))) if m else (None, None, None)

def put(x, slot, item, n): run([f"item replace block {x} {Y} {Z} container.{slot} with {item} {n}"])

run([f"forceload add {X-8} {Z-8} {X+24} {Z+8}", f"fill {X-2} {Y-1} {Z-2} {X+20} {Y-1} {Z+2} minecraft:smooth_stone",
     f"fill {X-2} {Y} {Z-2} {X+20} {Y+3} {Z+2} minecraft:air", "kill @e[type=item]", "aofi setting seasoning true"])

# 1. a press two plates short of its first step makes four plates
P = X
run([f"setblock {P} {Y} {Z} aof_industry:mechanical_press{{Made:498L}}"])
made, step, speed = info(P)
check((made, step) == (498, 0) and abs(speed - 1.0) < 1e-6, f"a press with 498 made has no seasoning, speed 1.00 ({made}, {step}, {speed})")
put(P, 3, "aof_industry:plate_die", 1); put(P, 0, "minecraft:iron_ingot", 4); put(P, 4, "minecraft:coal", 1)
time.sleep(25)
made, step, speed = info(P)
check(made >= 500 and step == 1, f"after pressing it passed 500 and earned its first step ({made}, step {step})")
check(abs(speed - 1.05) < 1e-6, f"step 1 works 5% faster ({speed})")

# 2. the steps and the cap
for n, want_step, want_speed in ((4999, 1, 1.05), (5000, 2, 1.10), (25000, 3, 1.15), (900000, 3, 1.15)):
    run([f"data merge block {P} {Y} {Z} {{Made:{n}L}}"])
    made, step, speed = info(P)
    check(step == want_step and abs(speed - want_speed) < 1e-6, f"{n} made: step {want_step}, speed {want_speed:.2f} ({step}, {speed})")

# 3. breaking it keeps the count on the item
run([f"data merge block {P} {Y} {Z} {{Made:6412L}}", f"setblock {P} {Y} {Z} air destroy"])
time.sleep(1)
r = run([f'data get entity @e[type=item,limit=1,sort=nearest,x={P},y={Y},z={Z},nbt={{Item:{{id:"aof_industry:mechanical_press"}}}}] Item'])[0]
check("Made: 6412L" in r, f"the dropped press keeps its count: {r.strip()[:160]}")

# 4. upgrading to the next tier keeps the count
r = run(["aofi craftgrid create:iron_sheet | minecraft:iron_ingot | create:iron_sheet | minecraft:piston | "
         "aof_industry:mechanical_press{BlockEntityTag:{Made:6412L}} | minecraft:iron_block | create:iron_sheet | minecraft:iron_ingot | create:iron_sheet"])[0]
check("iron_mechanical_press" in r and "6412" in r, f"an iron press crafted from a seasoned press keeps the count: {r.strip()[:200]}")

# 5. a brand-new press has no count on its item, so new presses still stack
run([f"setblock {P+4} {Y} {Z} aof_industry:mechanical_press", f"setblock {P+4} {Y} {Z} air destroy"])
time.sleep(1)
r = run([f"data get entity @e[type=item,limit=1,sort=nearest,x={P+4},y={Y},z={Z}] Item"])[0]
check("Made" not in r and "mechanical_press" in r, f"an unused press drops a plain item that stacks: {r.strip()[:120]}")

# 6. switched off: no speed bonus, whatever the count
run(["aofi setting seasoning false", f"setblock {P+8} {Y} {Z} aof_industry:mechanical_press{{Made:30000L}}"])
made, step, speed = info(P + 8)
check(abs(speed - 1.0) < 1e-6, f"with seasoning off, a 30,000-made press works at speed 1.00 ({speed})")
run(["aofi setting seasoning true", "kill @e[type=item]"])

print(f"{fails} failed")
sys.exit(1 if fails else 0)

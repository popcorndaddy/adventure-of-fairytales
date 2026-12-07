"""Bench: Moonsilver channels (Task 5). Uses /aofi tune, which calls the same code as using a dyed fork."""
import re, sys
from rcon import run
X, Y, Z = 420, 100, 300
import uuid
A, B = str(uuid.uuid4()), str(uuid.uuid4())     # fresh owners each run: channels persist in the world
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def count(x, y, z, item):
    r = run([f"aofi contents {x} {y} {z}"])[0]
    m = re.search(item + r"=(\d+)", r)
    return int(m.group(1)) if m else 0
def put(x, z): run([f"setblock {x} {Y} {z} air", f"setblock {x} {Y} {z} aof_industry:moonsilver_sorting_crate"])

run([f"forceload add {X-4} {Z-4} {X+4} {Z+4}", f"forceload add {X+200} {Z-4} {X+204} {Z+4}", "kill @e[type=item]",
     f"fill {X-3} {Y} {Z-3} {X+3} {Y+2} {Z+3} minecraft:air", f"fill {X+199} {Y} {Z-3} {X+205} {Y+2} {Z+3} minecraft:air"])
put(X, Z); put(X + 200, Z); put(X, Z + 2); put(X + 2, Z)
print(run([f"aofi tune {X} {Y} {Z} {A} red blue", f"aofi tune {X+200} {Y} {Z} {A} red blue", f"aofi tune {X} {Y} {Z+2} {A} blue red"]))
run([f"aofi insert {X} {Y} {Z} minecraft:diamond 10"])
check(count(X + 200, Y, Z, "minecraft:diamond") == 10, "a crate 200 blocks away on the same channel sees the diamonds")
check(count(X, Y, Z + 2, "minecraft:diamond") == 0, "blue/red is a different channel from red/blue")
# a crate holding items can't change channel
run([f"aofi insert {X+2} {Y} {Z} minecraft:dirt 5"])
r = run([f"aofi tune {X+2} {Y} {Z} {A} red blue"])[0]; print(r)
check("empty" in r.lower() and count(X + 2, Y, Z, "minecraft:dirt") == 5, "a crate with items in it refuses a new channel")
# another player's red/blue is separate
put(X - 2, Z); run([f"aofi tune {X-2} {Y} {Z} {B} red blue"])
check(count(X - 2, Y, Z, "minecraft:diamond") == 0, "another player's red/blue is a separate channel")
# breaking a tuned crate drops nothing and the other crate keeps the items (no duplication)
run(["kill @e[type=item]", f"setblock {X} {Y} {Z} air destroy"])
drops = run(["execute if entity @e[type=item,nbt={Item:{id:\"minecraft:diamond\"}}]"])[0]
check("count" not in drops and count(X + 200, Y, Z, "minecraft:diamond") == 10, f"breaking one end drops no diamonds and the other keeps all 10 ({drops.strip()})")
# re-placing and re-tuning reconnects
put(X, Z); run([f"aofi tune {X} {Y} {Z} {A} red blue"])
check(count(X, Y, Z, "minecraft:diamond") == 10, "a new crate tuned to red/blue reconnects")
# dyeing the fork: left prong first, then right; a fully dyed fork takes no more; water clears it
F = "aof_industry:moonsilver_tuning_fork"
r1 = run([f"aofi craftgrid {F} | minecraft:red_dye"])[0]; print(r1)
check('ProngA:"red"' in r1 and "ProngB" not in r1, "fork + red dye dyes the left prong")
r2 = run([f'aofi craftgrid {F}{{ProngA:"red"}} | minecraft:blue_dye'])[0]; print(r2)
check('ProngA:"red"' in r2 and 'ProngB:"blue"' in r2, "fork + blue dye then dyes the right prong")
r3 = run([f'aofi craftgrid {F}{{ProngA:"red",ProngB:"blue"}} | minecraft:green_dye'])[0]
check("no recipe" in r3, "a fully dyed fork takes no more dye")
r4 = run([f'aofi craftgrid {F}{{ProngA:"red",ProngB:"blue"}} | minecraft:water_bucket'])[0]; print(r4)
check("Prong" not in r4 and "moonsilver_tuning_fork" in r4, "water clears both prongs")
r5 = run([f"aofi craftgrid - | aof_industry:moonsilver_ingot | - | - | aof_industry:moonsilver_ingot | - | - | minecraft:amethyst_shard"])[0]; print(r5)
check("moonsilver_tuning_fork" in r5, "the fork's own recipe works")
sys.exit(1 if fails else 0)

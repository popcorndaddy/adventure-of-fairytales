"""Bench: the final-review findings (real right-clicks, double chests, channel dimension). PASS/FAIL; exit 1 on FAIL."""
import re, sys, time, uuid
from rcon import run
from leafy_scenario import as_long, items
FAKE_UUID = "41c82c87-7afb-4024-ba57-13d2c99cae77"            # FakePlayerFactory.getMinecraft's UUID
def int_array(u):
    n = uuid.UUID(u).int; parts = [(n >> s) & 0xFFFFFFFF for s in (96, 64, 32, 0)]
    return "[I;" + ",".join(str(p - (1 << 32) if p >= (1 << 31) else p) for p in parts) + "]"
FAKE = int_array(FAKE_UUID)
X, Y, Z = 0, 200, 120
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def count(x, y, z, item):
    r = run([f"data get block {x} {y} {z} Items"])[0]
    return sum(int(m.group(1)) for m in re.finditer(r'id: "' + item + r'", Count: (\d+)b', r))

run([f"forceload add {X-24} {Z-24} {X+24} {Z+24}", f"fill {X-14} {Y-1} {Z-8} {X+14} {Y-1} {Z+8} minecraft:smooth_stone",
     f"fill {X-14} {Y} {Z-8} {X+14} {Y+4} {Z+8} minecraft:air", "kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=item]"])
# 1. real right-clicks
run([f"setblock {X+8} {Y} {Z} aof_industry:moonsilver_sorting_crate[facing=north]"])
r = run([f'aofi useon {X+8} {Y} {Z} north false aof_industry:moonsilver_tuning_fork{{ProngA:"lime",ProngB:"purple"}}'])[0]; print(r.strip())
r2 = run([f"aofi contents {X+8} {Y} {Z}"])[0]
check("channel=lime/purple" in r2, "a plain right-click with a dyed fork tunes the crate (not just opens it)")
run([f"setblock {X+10} {Y} {Z} minecraft:barrel"])
r = run([f'aofi useon {X+10} {Y} {Z} north false aof_buddies:stamp{{Ink:{{Colour:"orange",Glow:0b,Left:64}}}}'])[0]; print(r.strip())
check(f"[{X+10},{Y},{Z} north" in run(["leafy stamps"])[0], "a plain right-click with an inked stamp stamps the barrel")
run([f'summon aof_buddies:leafy_traveler {X+6} {Y} {Z+2} {{Owner:{FAKE},PersistenceRequired:1b,LeafyMode:1}}'])
time.sleep(3)
r = run([f"aofi useon {X+8} {Y} {Z} north false aof_buddies:traveler_staff"])[0]; print(r.strip())
mem = run(["data get entity @e[type=aof_buddies:leafy_traveler,limit=1] HomeCrate"])[0]
check("has the following" in mem, "a plain right-click with the staff shows the crate to Leafy")
r = run([f"aofi useon {X+8} {Y} {Z} north false minecraft:stick"])[0]
check("opened=true" in r, "any other item still opens the crate")
# 3. one half of a double chest stamped: Leafy stays out of the whole chest
run(["kill @e[type=aof_buddies:leafy_traveler]",
     f"setblock {X-6} {Y} {Z-3} minecraft:chest[facing=south,type=right]{{Items:{items(('minecraft:bread', 8), ('minecraft:apple', 4), ('minecraft:baked_potato', 6))}}} replace",
     f"setblock {X-5} {Y} {Z-3} minecraft:chest[facing=south,type=left] replace",
     f"setblock {X+3} {Y} {Z-3} minecraft:chest[facing=south]{{Items:{items(('minecraft:cooked_beef', 12), ('minecraft:iron_ingot', 5), ('minecraft:oak_planks', 30), ('minecraft:cobblestone', 30))}}} replace",
     f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
     f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
print(run([f"leafy stamp {X-5} {Y} {Z-3} south 8 10 yellow 64"])[0].strip())
time.sleep(int(sys.argv[1]) if len(sys.argv) > 1 else 90)
beef = count(X - 6, Y, Z - 3, "minecraft:cooked_beef") + count(X - 5, Y, Z - 3, "minecraft:cooked_beef")
check(beef == 0 and count(X + 3, Y, Z - 3, "minecraft:cooked_beef") + beef >= 0 and count(X - 6, Y, Z - 3, "minecraft:bread") == 8,
      f"stamping one half of a double chest keeps Leafy out of both halves (beef in it: {beef})")
# 5. a tuned crate placed in another dimension does not see the overworld channel
owner = str(uuid.uuid4())
run([f"setblock {X+12} {Y} {Z} minecraft:air", f"setblock {X+12} {Y} {Z} aof_industry:moonsilver_sorting_crate"])
run([f"aofi tune {X+12} {Y} {Z} {owner} red red", f"aofi insert {X+12} {Y} {Z} minecraft:diamond 5"])
ints = uuid.UUID(owner).int; parts = [(ints >> s) & 0xFFFFFFFF for s in (96, 64, 32, 0)]
arr = "[I;" + ",".join(str(p - (1 << 32) if p >= (1 << 31) else p) for p in parts) + "]"
run(["execute in minecraft:the_nether run forceload add 0 0", "execute in minecraft:the_nether run setblock 2 100 2 minecraft:air",
     f'execute in minecraft:the_nether run setblock 2 100 2 aof_industry:moonsilver_sorting_crate{{Channel:{{Owner:{arr},Dim:"minecraft:overworld",A:"red",B:"red"}}}}'])
r = run(["execute in minecraft:the_nether run aofi contents 2 100 2"])[0]; print(r.strip())
check("diamond" not in r, "a crate placed in the Nether with an Overworld tuning does not share the Overworld channel")
sys.exit(1 if fails else 0)

"""Bench: tier crafting carries upgrades/channel/die, never contents (Task 3, and the machine tiers later)."""
import sys
from rcon import run
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1

CASES = [("aof_industry:iron_sorting_crate", "aof_industry:sorting_crate", "aof_industry:iron_sorting_crate",
          '{BlockEntityTag:{Upgrades:[{Slot:0b,id:"aof_industry:speed_upgrade",Count:1b}],Items:[{Slot:0b,id:"minecraft:diamond",Count:64b}]}}', "speed_upgrade"),
         ("aof_industry:emberbrass_sorting_crate", "aof_industry:iron_sorting_crate", "aof_industry:emberbrass_sorting_crate",
          '{BlockEntityTag:{Upgrades:[{Slot:1b,id:"aof_industry:reach_upgrade",Count:1b}],Items:[{Slot:3b,id:"minecraft:dirt",Count:1b}]}}', "reach_upgrade"),
         ("aof_industry:moonsilver_sorting_crate", "aof_industry:emberbrass_sorting_crate", "aof_industry:moonsilver_sorting_crate",
          '{BlockEntityTag:{Channel:{A:"red",B:"blue"},Items:[{Slot:0b,id:"minecraft:stone",Count:1b}]}}', 'A:"red"')]
for t, prev in (("iron", ""), ("emberbrass", "iron_"), ("moonsilver", "emberbrass_")):
    for m in ("hearth_smelter", "mechanical_press"):
        r = run([f"aofi craft aof_industry:{t}_{m} {{}}"])[0]
        check("matches=true" in r and f"centre=aof_industry:{prev}{m}" in r and f"result=aof_industry:{t}_{m}" in r, f"{t}_{m} is crafted around a {prev}{m}")
for recipe, centre, result, tag, keep in CASES:
    r = run([f"aofi craft {recipe} {tag}"])[0]
    print(r)
    check("matches=true" in r and f"centre={centre}" in r and f"result={result}" in r, f"{recipe}: {centre} in the middle crafts {result}")
    check(keep in r, f"{recipe}: keeps {keep}")
    check("Items" not in r.split("tag=")[-1], f"{recipe}: carries no contents")
sys.exit(1 if fails else 0)

"""Batch 8: every comb Create's press takes (recipes/create/pressing) also goes in the Storage and Industry Press, giving
that comb's main yield. The Industry Press makes one kind of item per recipe, so it gives the first sure result of the
Create recipe, plus one more where Create's extra copies of it add up to at least a whole one on average; wax and the
rare finds stay with the Centrifuge and Create. No shape plate goes on the bed. Same mod conditions as Create's recipe,
with aof_industry in place of create. Also: Create's honey (create:honey) goes in our forge:honey fluid tag so the Nectar
Still takes it by pipe, and each Mixing Vat tonic recipe made from a honey bottle gets a twin that takes 250 mB of
Create honey from the vat's tank instead.
    python3 press_data.py"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
R = ROOT / "mysticalbees-mod/res/data/mysticalbees/recipes"
D = ROOT / "mysticalbees-mod/res/data"

def dump(p, o):
    p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

def swap(conds):
    out = []
    for c in conds:
        c = dict(c)
        if c.get("type") == "forge:mod_loaded" and c.get("modid") == "create": c["modid"] = "aof_industry"
        out.append(c)
    return out

n = 0
for f in sorted((R / "create/pressing").glob("*.json")):
    j = json.loads(f.read_text())
    res = j["results"]
    waxy = lambda i: i.endswith(":wax") or i.endswith("_wax")
    main = next((r["item"] for r in res if "chance" not in r and not waxy(r["item"])), None)
    if main is None:   # only wax is sure: press out the likeliest find instead, or leave the comb to Create and the Centrifuge
        finds = sorted((r for r in res if not waxy(r["item"])), key=lambda r: -r.get("chance", 1))
        if not finds or finds[0].get("chance", 1) < 0.5: print("skip", f.name); continue
        main = finds[0]["item"]
    sure = sum(r.get("count", 1) for r in res if r["item"] == main and "chance" not in r)
    extra = sum(r.get("count", 1) * r["chance"] for r in res if r["item"] == main and "chance" in r)
    dump(R / "industry/pressing" / f.name, {
        "type": "aof_industry:pressing", "conditions": swap(j.get("conditions", [])),
        "inputs": [{"ingredient": j["ingredients"][0], "count": 1}],
        "result": {"item": main, "count": sure + (1 if extra >= 0.5 else 0)}, "time": 80})
    n += 1

# Create honey into forge:honey (optional entries, so a pack without Create loads fine)
p = D / "forge/tags/fluids/honey.json"
old = json.loads(p.read_text())["values"] if p.exists() else []
for v in ({"id": "create:honey", "required": False}, {"id": "create:flowing_honey", "required": False}):
    if v not in old: old.append(v)
dump(p, {"replace": False, "values": old})

v = 0
for f in sorted((R / "vat").glob("*.json")):
    if f.stem.endswith("_create_honey"): continue
    j = json.loads(f.read_text())
    ins = j["inputs"]
    hb = [i for i in ins if i["ingredient"].get("item") == "minecraft:honey_bottle"]
    if not hb or "fluid" in j: continue
    k = dict(j)
    k["conditions"] = j.get("conditions", []) + [{"type": "forge:mod_loaded", "modid": "create"}]
    rest = [i for i in ins if i["ingredient"].get("item") != "minecraft:honey_bottle"]
    bottles = hb[0]["count"]
    # the honey bottle's own bottle came back as a tonic bottle, so one more empty bottle per honey bottle replaced
    for i in rest:
        if i["ingredient"].get("item") == "minecraft:glass_bottle": i["count"] += bottles; break
    else:
        rest.append({"ingredient": {"item": "minecraft:glass_bottle"}, "count": bottles})
    k["inputs"] = rest
    k["fluid"] = {"fluid": "create:honey", "amount": 250 * bottles}
    dump(f.with_name(f.stem + "_create_honey.json"), k)
    v += 1
print(n, "press recipes,", v, "vat twins")

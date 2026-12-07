"""Every model's texture and every blockstate's model in our mods exists (the bench server can't load client assets)."""
import json, glob, os, sys
os.chdir(os.path.join(os.path.dirname(__file__), ".."))
missing = []
for mod, ns in (("industry-mod", "aof_industry"), ("buddies-mod", "aof_buddies")):
    base = f"{mod}/res/assets/{ns}"
    for m in glob.glob(f"{base}/models/**/*.json", recursive=True):
        for v in json.load(open(m)).get("textures", {}).values():
            if v.startswith("#") or ":" not in v or not v.startswith(ns + ":"): continue
            if not os.path.exists(f"{base}/textures/{v.split(':')[1]}.png"): missing.append((m, v))
    for b in glob.glob(f"{base}/blockstates/*.json"):
        for var in json.load(open(b)).get("variants", {}).values():
            for v in (var if isinstance(var, list) else [var]):
                if v["model"].startswith(ns + ":") and not os.path.exists(f"{base}/models/{v['model'].split(':')[1]}.json"): missing.append((b, v["model"]))
for code_ref in ("textures/misc/white.png",): pass
print("missing:", missing or "none")
sys.exit(1 if missing else 0)

"""Every model, blockstate, recipe, loot table and tag for one of our dragon types, cloned from Ice and Fire's own files
for the set its body uses (fire for Dune), so each item works, looks and crafts exactly like Ice and Fire's version.
Set files ("fire" in the name) become the type's; colour files ("red") become one per everyday colour.
python3 type_data.py <extracted iceandfire jar dir> dune [...]"""
import json, os, re, sys
sys.path.insert(0, os.path.dirname(__file__))

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'buddies-mod', 'res')
KINDS = {  # id: (Ice and Fire set it is cloned from, that set's scale colour, our colours)
    'dune': ('fire', 'red', ['sandstone', 'red_sand', 'saffron', 'ashen']),
}
SET_BASES = {'fire': ('fire', 'firedragon', 'fire_dragon', 'fire_stew'), 'ice': ('ice', 'icedragon', 'ice_dragon', 'frost_stew'),
             'lightning': ('lightning', 'lightningdragon', 'lightning_dragon', 'lightning_stew')}
SKIP = re.compile(r'banner_pattern|serpent|deathworm|tide|myrmex|chared|lily|banner|pixie|charge|horn|tempt|spawn_egg')

def swap_set(s, base, k):
    b, folder, ent, stew = SET_BASES[base]
    s = s.replace(stew, f'{k}_stew').replace(folder, f'{k}dragon').replace(ent, f'{k}_dragon')
    s = s.replace(f'dragonsteel_{b}', f'dragonsteel_{k}').replace(f'dragonforge_{b}', f'dragonforge_{k}')
    s = s.replace(f'dragonbone_sword_{b}', f'dragon_sword_{k}' if False else f'dragonbone_sword_{k}')
    s = s.replace(f'summoning_crystal_{b}', f'summoning_crystal_{k}').replace(f'summon_crystal_{b}', f'summon_crystal_{k}')
    s = s.replace(f'dragon_skull_{b}', f'dragon_skull_{k}').replace(f'spawn_egg_{b}_dragon', f'spawn_egg_{k}_dragon')
    s = s.replace(f'dragon_sword_{b}', f'dragon_sword_{k}').replace(f'"dragon_type": "{b}"', f'"dragon_type": "{k}"')
    s = s.replace(f'scales/dragon/{b}', f'scales/dragon/{k}')
    return s

def swap_colour(s, sc, c):
    # one pass, so a colour whose name holds the old one ("red_sand") is not replaced again
    return re.sub(rf'(dragonscales_|dragonscale_|dragonegg_|armor_|scales_|egg_){sc}(?=[_."/]|$)', lambda m: m.group(1) + c, s)

def write(rel, text):
    p = os.path.join(ROOT, rel); os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w').write(text)

def build(jar, k):
    base, sc, colours = KINDS[k]; b = SET_BASES[base][0]; n = 0
    files = []
    for sub in ('assets/iceandfire/models/item', 'assets/iceandfire/models/block', 'assets/iceandfire/blockstates',
                'data/iceandfire/recipes', 'data/iceandfire/recipes/dragonforge', 'data/iceandfire/loot_tables/blocks',
                'data/iceandfire/loot_tables/entities/dragon'):
        d = os.path.join(jar, sub)
        for f in sorted(os.listdir(d)):
            if f.endswith('.json'): files.append((sub, f))
    for sub, f in files:
        if SKIP.search(f): continue
        text = open(os.path.join(jar, sub, f)).read()
        is_set = re.search(rf'(^|_){b}(_|\.|dragon)|{b}_dragon|{SET_BASES[base][3]}', f)
        is_colour = re.search(rf'_{sc}(_|\.)', f) and not re.search(r'sea_serpent', f)
        if is_colour:
            for c in colours:
                write(f'{sub}/{swap_colour(swap_set(f, base, k), sc, c)}', swap_colour(swap_set(text, base, k), sc, c)); n += 1
        elif is_set:
            out = swap_set(text, base, k)
            if f.endswith('_stew.json') and sub.endswith('recipes'):   # our type's own breeding stew: desert plants, not a fire lily
                out = json.dumps({"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [
                    {"item": "minecraft:bowl"}, {"item": "minecraft:cactus"}, {"item": "minecraft:dead_bush"}, {"item": "minecraft:blaze_powder"}],
                    "result": {"item": f"iceandfire:{k}_stew"}}, indent=2)
            write(f'{sub}/{swap_set(f, base, k)}', out); n += 1
    # tags: Ice and Fire's own tag files list each item; ours add the new type's items to the same tags
    tags = {}
    for root, _, fs in os.walk(os.path.join(jar, 'data')):
        for f in fs:
            if not f.endswith('.json') or '/tags/' not in root.replace(os.sep, '/') or SKIP.search(root): continue
            vals = json.load(open(os.path.join(root, f))).get('values', [])
            rel = os.path.relpath(os.path.join(root, f), jar)
            for v in vals:
                v = v if isinstance(v, str) else v.get('id', '')
                if not v.startswith('iceandfire:') or SKIP.search(v): continue
                name = v.split(':', 1)[1]
                if re.search(rf'_{sc}(_|$)', name):
                    for c in colours: tags.setdefault(rel, []).append('iceandfire:' + swap_colour(swap_set(name, base, k), sc, c))
                elif re.search(rf'(^|_){b}(_|$)|{b}_dragon|{SET_BASES[base][3]}', name):
                    tags.setdefault(rel, []).append('iceandfire:' + swap_set(name, base, k))
    for rel, vals in tags.items():
        rel = swap_set(rel, base, k)
        p = os.path.join(ROOT, rel); old = json.load(open(p))['values'] if os.path.exists(p) else []
        write(rel, json.dumps({"replace": False, "values": sorted(set(old + vals))}, indent=2)); n += 1
    print(k, n, 'files')

if __name__ == '__main__':
    for k in sys.argv[2:]: build(sys.argv[1], k)

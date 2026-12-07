"""How rare each structure is and how it sits on the land. Run after regen (it rewrites worldgen/structure_set and the
structure JSONs). Spacing is in chunks: on average one of that kind per spacing x spacing chunks, never closer than
`separation`. BlendedStructure also keeps every one of ours well clear of the others and of other mods' big structures."""
import json, sys, os
D = sys.argv[1] if len(sys.argv) > 1 else '/home/claude/aof_buddies/res/data/aof_buddies'
SETS = {   # set: (spacing, separation)
    'butterfly_goddess': (400, 180),                       # once in a long while: worth the search
    'kingsreach': (360, 160), 'highspire': (300, 130), 'ironhold': (300, 130), 'grimfang': (300, 130),
    'hollowmere': (280, 120), 'thornwatch': (280, 120),
    'great_city': (260, 110), 'drowned_cathedral': (220, 90), 'tide_village': (140, 60),
    'feywood_village': (160, 70),
    'dragon_remains': (150, 60), 'titan_remains': (170, 70),
    'knight_camp': (90, 40), 'abandoned_camp': (110, 45), 'deserter_camp': (110, 45),
}
FLAGS = {  # structure: extra fields for aof_buddies:blended
    'knight_camp': dict(rigid=True, max_spread=4), 'abandoned_camp': dict(rigid=True, max_spread=4), 'deserter_camp': dict(rigid=True, max_spread=5),
    'butterfly_goddess': dict(rigid=True, max_spread=6),
    'dragon_meadow': dict(rigid=True, max_spread=6), 'dragon_desert': dict(rigid=True, max_spread=6), 'dragon_snowy': dict(rigid=True, max_spread=6),
    'titan_meadow': dict(rigid=True, max_spread=6), 'titan_desert': dict(rigid=True, max_spread=6), 'titan_snowy': dict(rigid=True, max_spread=6),
    'feywood_village': dict(max_spread=10),
    'great_city': dict(min_depth=24), 'drowned_cathedral': dict(min_depth=22), 'tide_village': dict(min_depth=14),
}
for name, (sp, sep) in SETS.items():
    p = f'{D}/worldgen/structure_set/{name}.json'; j = json.load(open(p))
    j['placement']['spacing'], j['placement']['separation'] = sp, sep
    json.dump(j, open(p, 'w'), indent=2)
for name, f in FLAGS.items():
    for p in (f'{D}/worldgen/structure/{name}.json', f'/tmp/blended_jsons/{name}.json'):
        if not os.path.exists(p): continue
        j = json.load(open(p)); j.update(f); json.dump(j, open(p, 'w'), indent=2)
print('spacing set for', len(SETS), 'sets; flags for', len(FLAGS), 'structures')

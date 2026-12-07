"""How rare each structure is and how it sits on the land. Run after regen (it rewrites worldgen/structure_set and the
structure JSONs). Spacing is in chunks: on average one of that kind per spacing x spacing chunks, never closer than
`separation`. BlendedStructure also keeps every one of ours well clear of the others and of other mods' big structures."""
import json, sys, os
D = sys.argv[1] if len(sys.argv) > 1 else '/home/claude/aof_buddies/res/data/aof_buddies'
SETS = {   # set: (spacing, separation). Typical distance to the nearest one is roughly spacing x 16 blocks x 0.6-1.0,
           # more where biomes are picky. Castles ~2,000-3,500 blocks, the goddess ~3,000-4,000.
    'butterfly_goddess': (240, 100),
    'kingsreach': (200, 90), 'highspire': (180, 80), 'ironhold': (180, 80), 'grimfang': (180, 80),
    'hollowmere': (170, 75), 'thornwatch': (170, 75),
    'great_city': (170, 70), 'drowned_cathedral': (150, 60), 'tide_village': (100, 40),
    'feywood_village': (120, 50),
    'dragon_remains': (110, 45), 'titan_remains': (120, 50),
    'knight_camp': (64, 28), 'abandoned_camp': (80, 32), 'deserter_camp': (80, 32),
}
FLAGS = {  # structure: extra fields for aof_buddies:blended. rigid: the whole build stands on one shared ground level,
           # so walkways, stairs, bridges and stalls stay joined (per-piece levels pulled them apart on slopes)
    'knight_camp': dict(rigid=True, max_spread=4), 'abandoned_camp': dict(rigid=True, max_spread=4), 'deserter_camp': dict(rigid=True, max_spread=5),
    'butterfly_goddess': dict(rigid=True, max_spread=6),
    'dragon_meadow': dict(rigid=True, max_spread=6), 'dragon_desert': dict(rigid=True, max_spread=6), 'dragon_snowy': dict(rigid=True, max_spread=6),
    'titan_meadow': dict(rigid=True, max_spread=6), 'titan_desert': dict(rigid=True, max_spread=6), 'titan_snowy': dict(rigid=True, max_spread=6),
    'feywood_village': dict(rigid=True, max_spread=8),
    'kingsreach': dict(rigid=True, max_spread=18), 'highspire': dict(rigid=True, max_spread=18), 'ironhold': dict(rigid=True, max_spread=18),
    'grimfang': dict(rigid=True, max_spread=18), 'hollowmere': dict(rigid=True, max_spread=18), 'thornwatch': dict(rigid=True, max_spread=18),
    'great_city': dict(rigid=True, min_depth=24), 'drowned_cathedral': dict(rigid=True, min_depth=22), 'tide_village': dict(rigid=True, min_depth=14),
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

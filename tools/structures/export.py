"""Turn a generated grid into a Minecraft 1.20.1 structure template with proper block states."""
import numpy as np, json, math
from blocks import INV, BYID, ID
from nbt import write, Byte, Float, IntArr
DIRS = {'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}
MC = {k: v[1] for k, v in ((v[0], (v[0], v[1])) for v in BYID.values())}
NAME = {i: v[0] for i, v in BYID.items()}
FULL_NON = {'skel_slain', 'skel_pierced', 'skel_explorer', 'skel_dusty', 'skel_headless', 'skel_shot', 'skel_mossy', 'skel_vines', 'skel_webbed', 'skel_swimmer', 'skel_winter', 'skel_quicksand', 'skel_dburnt', 'skel_burnt', 'skel_duelist', 'chair', 'mtable', 'drawer', 'pot_deco', 'sack', 'globe', 'hourglass', 'cannon', 'chandelier', 'cauldron', 'cog', 'cog_l', 'shaft', 'crank', 'wbearing', 'sail', 'sail_frame', 'wwheel', 'portc', 'portc_top', 'slit', 'sconce', 'flag_red', 'flag_blue', 'flag_yellow', 'flag_green', 'flag_black', 'stairs_sb', 'step', 'plaque', 'pcandle', 'amethyst_cl', 'lilac', 'lilac_top', 'flower_w', 'lotv', 'bench', 'carpet_r', 'fire', 'pew', 'bell', 'door_w', 'twist', 'twist_top', 'petals', 'azalea', 'seagrass', 'kelp', 'kelp_top', 'f_tube', 'f_brain', 'f_horn', 'pickle', 'conduit', 'snow', 'dead_bush', 'soul_lantern', 'deck', 'fence', 'chain', 'lantern', 'window', 'door', 'vine', 'lichen', 'carpet', 'roof_moss', 'lily', 'flower_p',
            'flower_y', 'flower_r', 'fern', 'candle', 'pot', 'ladder', 'cobweb', 'water', 'crop', 'campfire', 'bed', 'lectern',
            'anvil', 'brewing', 'cauldron', 'chest', 'banner', 'shroom_cap', 'glass_p'}
STAIRS = {'roof', 'roof2', 'roof_mg', 'roof_ch'}
LEAF = {'leaf_oak', 'leaf_jg', 'leaf_az', 'leaf_fl', 'cherry_leaf'}
OVERRIDE = {'copper': 'minecraft:waxed_cut_copper'}

def lore_book(title, pages):
    return {'id': 'minecraft:written_book', 'Count': Byte(1),
            'tag': {'title': title, 'author': 'Apollo Thorne', 'resolved': Byte(1), 'generation': 0,
                    'pages': [json.dumps({'text': p}) for p in pages]}}

BOOKS = {
    'hollow': lore_book('The Feywood', [
        "The Leafy folk say this tree was a seed when the King was a boy. They planted it on the night the Crown was first worn, and it has never stopped growing.",
        "When the Crown broke, the forest went quiet. The Leafy folk climbed higher every year, building their homes further from the ground and the things that walk on it.",
        "If you would see what they see, climb. The old lookout at the very top was built to watch for the King's return. Someone still lights its lanterns."]),
    'lookout': lore_book('From the Lookout', [
        "From here you can see three days in every direction. On clear nights the old watchers wrote down every light they saw moving in the dark.",
        "The last entry is short. 'Fires in the east. Many. They are not torches.' The page after it is torn out."]),
    'library': lore_book('A Leafy Herbal', [
        "Glowcap: grows where the old magic pooled. Do not eat. Do not let the children eat. Lights the path home.",
        "Bark of the great tree: chew for courage. Tastes of rain."]),
}

def _item(i): return {'id': i, 'Count': Byte(1)}
def _stand(helm, chest, legs, boots, hand=None):
    return {'id': 'minecraft:armor_stand', 'ShowArms': Byte(1), 'NoBasePlate': Byte(0),
            'ArmorItems': [_item(boots) if boots else {}, _item(legs) if legs else {}, _item(chest) if chest else {}, _item(helm) if helm else {}],
            'HandItems': [_item(hand) if hand else {}, {}]}
ENTITY = {
    'knight_stand': _stand('minecraft:iron_helmet', 'minecraft:chainmail_chestplate', None, None, 'minecraft:iron_sword'),
    'remains_stand': _stand('minecraft:chainmail_helmet', None, None, None, 'minecraft:stone_sword'),
    'horse_white': {'id': 'minecraft:horse', 'Variant': 0}, 'horse_brown': {'id': 'minecraft:horse', 'Variant': 3},
    'horse_black': {'id': 'minecraft:horse', 'Variant': 4, 'SaddleItem': _item('minecraft:saddle')},
    'horse_chestnut': {'id': 'minecraft:horse', 'Variant': 2},
    'cow': {'id': 'minecraft:cow'},
    **{f'villager_{k}': {'id': 'minecraft:villager', 'VillagerData': {'profession': f'minecraft:{p}', 'level': 2, 'type': 'minecraft:plains'}}
       for k, p in (('farmer', 'farmer'), ('armorer', 'armorer'), ('smith', 'weaponsmith'), ('baker', 'butcher'), ('priest', 'cleric'), ('mason', 'mason'), ('shepherd', 'shepherd'))},
    'skel_stand': _stand('minecraft:iron_helmet', None, None, None, 'minecraft:bow'),
    'glow_squid': {'id': 'minecraft:glow_squid'}, 'tropical_fish': {'id': 'minecraft:tropical_fish', 'Variant': 65536 * 3 + 1},
    'dolphin': {'id': 'minecraft:dolphin'}, 'axolotl': {'id': 'minecraft:axolotl', 'Variant': 3},
    **{f'villager_{k}': {'id': 'minecraft:villager', 'VillagerData': {'profession': f'minecraft:{p}', 'level': 2, 'type': 'minecraft:swamp'}}
       for k, p in (('fisher', 'fisherman'), ('library', 'librarian'), ('map', 'cartographer'), ('temple', 'cleric'))}, 'sheep': {'id': 'minecraft:sheep', 'Color': Byte(0)},
}
def _named(eid, name, hand=None, armor=(None, None, None, None), hp=None, color='white', extra=None):
    e = {'id': eid, 'CustomName': json.dumps({'text': name, 'color': color}), 'CustomNameVisible': Byte(0),
         'HandItems': [_item(hand) if hand else {}, {}], 'HandDropChances': [Float(.12), Float(0)],
         'ArmorItems': [_item(a) if a else {} for a in armor], 'ArmorDropChances': [Float(.05)] * 4}
    if hp: e['Attributes'] = [{'Name': 'minecraft:generic.max_health', 'Base': float(hp)}]; e['Health'] = Float(hp)
    if extra: e.update(extra)
    return e
ENTITY.update({
    # the drowned of the cathedral and the capital: named, armed, a little tougher than the ones that wander in
    'drowned_priest': _named('minecraft:drowned', 'Father Aldous', 'minecraft:trident', (None, None, 'minecraft:leather_chestplate', 'minecraft:golden_helmet'), 40, 'dark_aqua'),
    'drowned_guard': _named('minecraft:drowned', "Vel'Maran Guard", 'minecraft:trident', ('minecraft:chainmail_boots', None, 'minecraft:chainmail_chestplate', 'minecraft:turtle_helmet'), 30, 'dark_aqua'),
    'drowned_king': _named('minecraft:drowned', 'The Drowned King', 'minecraft:trident', ('minecraft:golden_boots', 'minecraft:golden_leggings', 'minecraft:golden_chestplate', 'minecraft:golden_helmet'), 120, 'gold',
                           {'Attributes': [{'Name': 'minecraft:generic.max_health', 'Base': 120.0}, {'Name': 'minecraft:generic.attack_damage', 'Base': 7.0},
                                           {'Name': 'minecraft:generic.armor', 'Base': 8.0}, {'Name': 'minecraft:generic.knockback_resistance', 'Base': 0.6}]}),
    'wolf': {'id': 'minecraft:wolf'}, 'turtle': {'id': 'minecraft:turtle'}, 'cod': {'id': 'minecraft:cod'},
})
META = {}
def export(g, meta, path, origin_y_crop=0, prefix='feywood', ground=8, books=None, fill='minecraft:air', light=None, corpse='land', clean=True):
    import finishing, random as _r
    NAME.update({i: v[0] for i, v in BYID.items()}); MC.update({v[0]: v[1] for v in BYID.values()})   # mod blocks registered since import
    g = g.copy(); meta = {'chests': list(meta['chests']), 'spawns': [list(s) for s in meta['spawns']]}
    finishing.corpses(g, meta, corpse, _r.Random(7))
    if clean: finishing.cleanup(g)
    if light: finishing.light(g, light)
    books = books or ['hollow', 'lookout', 'library']
    g = g[:, origin_y_crop:, :]
    X, Y, Z = g.shape
    name = np.vectorize(lambda i: NAME.get(int(i), None))
    def at(x, y, z):
        if 0 <= x < X and 0 <= y < Y and 0 <= z < Z:
            v = int(g[x, y, z]); n_ = NAME.get(v) if v else None
            return None if n_ == 'airx' else n_
        return '__out'
    def solid(n): return n is not None and n != '__out' and n not in FULL_NON and n not in STAIRS
    palette = []; pindex = {}
    def state(mc, props=None):
        key = (mc, tuple(sorted((props or {}).items())))
        if key not in pindex:
            pindex[key] = len(palette)
            palette.append({'Name': mc, **({'Properties': {k: str(v).lower() for k, v in props.items()}} if props else {})})
        return pindex[key]
    blocks = []
    chests = {(c[0], c[1] - origin_y_crop, c[2]): c[3] for c in meta['chests']}
    spawners = {(s[0], s[1] - origin_y_crop, s[2]): s[3] for s in meta['spawns'] if 'leafy' not in s[3]}
    lect_i = 0
    xs, ys, zs = np.nonzero(g)
    for k in range(len(xs)):
        x, y, z = int(xs[k]), int(ys[k]), int(zs[k]); n = NAME[int(g[x, y, z])]
        mc = OVERRIDE.get(n, BYID[int(g[x, y, z])][1]); p = {}; nbt = None
        if n in LEAF: p = {'persistent': True, 'distance': 1, 'waterlogged': False}
        elif n in ('log_do', 'log_sp', 'frame', 'frame_do', 'frame_mg', 'hay', 'qz_p'): p = {'axis': 'y'}
        elif n.startswith('skel_') or n in ('chair', 'drawer', 'bshelf2'): p = {'facing': META.get((x, y, z), ['north', 'south', 'east', 'west'][(x * 7 + z * 3 + y) % 4])}
        elif n == 'mtable': p = {d: at(x + dx, y, z + dz) == 'mtable' for d, dx, dz in (('east', 1, 0), ('west', -1, 0), ('south', 0, 1), ('north', 0, -1))}
        elif n == 'step' or (n == 'stairs_sb' and (x, y, z) in META):
            p = {'facing': META.get((x, y, z), 'north'), 'half': 'bottom', 'shape': 'straight', 'waterlogged': False}
        elif n in ('cog', 'cog_l', 'shaft', 'pulley'): p = {'axis': META.get((x, y, z), 'z')}
        elif n == 'crank': p = {'facing': META.get((x, y, z), 'up'), 'waterlogged': False}
        elif n in ('wbearing', 'sail', 'sail_frame', 'wwheel', 'sconce', 'flag_red', 'flag_blue', 'flag_yellow', 'flag_green', 'flag_black'):
            p = {'facing': META.get((x, y, z), 'south')}
            if n == 'sconce': p['lit'] = True
        elif n in ('portc', 'portc_top'): p = {'facing': META.get((x, y, z), 'south'), 'part': 'top' if n == 'portc_top' else 'middle', 'open': False}
        elif n == 'slit':
            k = 0
            while at(x, y - k - 1, z) == 'slit': k += 1
            p = {'facing': META.get((x, y, z), 'south'), 'part': ['base', 'bottom', 'middle', 'top'][min(k, 3)]}
        elif n in ('deck', 'bench'): p = {'type': 'bottom', 'waterlogged': False}
        elif n in ('lilac', 'lilac_top'): p = {'half': 'upper' if n == 'lilac_top' else 'lower'}
        elif n == 'pcandle': p = {'candles': 4, 'lit': True, 'waterlogged': False}
        elif n == 'amethyst_cl': p = {'facing': 'up', 'waterlogged': False}
        elif n == 'plaque':
            p = {'facing': 'south', 'waterlogged': False}
            msg = lambda t: json.dumps({'text': t})
            nbt = {'id': 'minecraft:sign', 'is_waxed': Byte(1),
                   'front_text': {'messages': [msg(''), msg('For the love'), msg('of my life'), msg('')], 'color': 'purple', 'has_glowing_text': Byte(1)},
                   'back_text': {'messages': [msg('')] * 4, 'color': 'black', 'has_glowing_text': Byte(0)}}
        elif n in STAIRS:
            face = 'north'
            for d, (dx, dy, dz) in DIRS.items():        # face the side that has roof above it (toward the ridge)
                if at(x + dx, y + 1, z + dz) in STAIRS or solid(at(x + dx, y + 1, z + dz)): face = d; break
            else:
                for d, (dx, dy, dz) in DIRS.items():
                    if at(x + dx, y, z + dz) is None and at(x - dx, y, z - dz) is not None: face = OPP[d]; break
            p = {'facing': face, 'half': 'bottom', 'shape': 'straight', 'waterlogged': False}
        elif n in ('fence', 'window'):
            for d, (dx, dy, dz) in DIRS.items():
                nb = at(x + dx, y, z + dz); p[d] = nb == n or solid(nb) or (n == 'fence' and nb == 'fence')
            p['waterlogged'] = False
        elif n == 'chain': p = {'axis': 'y', 'waterlogged': False}
        elif n in ('bone', 'bone_x', 'bone_z'): p = {'axis': {'bone': 'y', 'bone_x': 'x', 'bone_z': 'z'}[n]}
        elif n == 'soul_lantern': p = {'hanging': solid(at(x, y + 1, z)) and not solid(at(x, y - 1, z)), 'waterlogged': False}
        elif n == 'lantern': p = {'hanging': at(x, y + 1, z) in ('chain',) or (solid(at(x, y + 1, z)) and not solid(at(x, y - 1, z)) and at(x, y - 1, z) not in ('deck', 'fence')), 'waterlogged': False}
        elif n in ('door', 'door_w'):
            lower = at(x, y - 1, z) != n
            ly = y if lower else y - 1                       # both halves take their facing from the lower half
            face = META.get((x, ly, z)) if isinstance(META.get((x, ly, z)), str) else None
            if face is None:
                face = 'north'
                for d, (dx, dy, dz) in DIRS.items():
                    if at(x + dx, ly, z + dz) is None and at(x - dx, ly, z - dz) is None and at(x + dx, ly + 1, z + dz) is None: face = d; break
            p = {'half': 'lower' if lower else 'upper', 'facing': face, 'hinge': 'left', 'open': False, 'powered': False}
        elif n == 'ladder':
            face = 'north'
            for d, (dx, dy, dz) in DIRS.items():
                if solid(at(x - dx, y, z - dz)): face = d; break
            p = {'facing': face, 'waterlogged': False}
        elif n == 'vine': p = {'up': True, 'north': False, 'south': False, 'east': False, 'west': False}
        elif n == 'lichen':
            p = {d: solid(at(x + dx, y, z + dz)) for d, (dx, dy, dz) in DIRS.items()}
            p.update({'up': False, 'down': False, 'waterlogged': False})
            if not any(p.values()): continue
        elif (n == 'bed' or n.endswith('_bed')) and isinstance(META.get((x, y, z)), tuple):
            part, face = META[(x, y, z)]; p = {'part': part, 'facing': face, 'occupied': False}
        elif n == 'bed':
            head = at(x, y, z - 1) == 'bed'
            p = {'part': 'head' if head else 'foot', 'facing': 'south', 'occupied': False}
        elif n == 'chest':
            cf = META.get((x, y, z)) if isinstance(META.get((x, y, z)), str) and META.get((x, y, z)) in DIRS else None
            if cf is None:                                     # face the lid toward open floor
                cf = 'south'
                for d, (dx, dy, dz) in DIRS.items():
                    if at(x + dx, y, z + dz) is None and at(x + dx, y + 1, z + dz) is None: cf = d; break
            p = {'facing': cf, 'type': 'single', 'waterlogged': False}
            t = chests.get((x, y, z), 'house'); nbt = {'LootTable': f'aof_buddies:chests/{prefix}/{t}', 'id': 'minecraft:chest'}
        elif n == 'barrel': p = {'facing': 'up', 'open': False}
        elif n == 'lectern':
            book = books[min(lect_i, len(books) - 1)]; lect_i += 1
            p = {'facing': 'south', 'has_book': True, 'powered': False}
            nbt = {'id': 'minecraft:lectern', 'Book': BOOKS[book], 'Page': 0}
        elif n == 'campfire': p = {'lit': True, 'facing': 'north', 'signal_fire': False, 'waterlogged': False}
        elif n == 'candle': p = {'candles': 3, 'lit': True, 'waterlogged': False}
        elif n == 'crop': p = {'age': 7}
        elif n == 'farmland': p = {'moisture': 7}
        elif n == 'anvil': p = {'facing': 'north'}
        elif n == 'brewing': p = {'has_bottle_0': False, 'has_bottle_1': False, 'has_bottle_2': False}
        elif n == 'spawner':
            nbt = {'id': 'minecraft:mob_spawner', 'SpawnData': {'entity': {'id': spawners.get((x, y, z), 'minecraft:cave_spider')}},
                   'Delay': 20, 'MinSpawnDelay': 200, 'MaxSpawnDelay': 600, 'SpawnCount': 3, 'MaxNearbyEntities': 5, 'RequiredPlayerRange': 14, 'SpawnRange': 3}
        elif n in ('shroom_brown',): p = {'up': True, 'down': False, 'north': True, 'south': True, 'east': True, 'west': True}
        elif n == 'water': p = {'level': 0}
        elif n == 'wood_moss': p = {'waterlogged': False}
        elif n == 'snow': p = {'layers': 1}
        elif n == 'lbarrel':
            p = {'facing': 'up', 'open': False}
            t = chests.get((x, y, z), 'house'); nbt = {'LootTable': f'aof_buddies:chests/{prefix}/{t}', 'id': 'minecraft:barrel'}
        elif n in ('furnace', 'blast', 'smoker'): p = {'facing': 'south', 'lit': False}
        elif n == 'loom': p = {'facing': 'south'}
        elif n == 'pew': p = {'type': 'bottom', 'waterlogged': True}
        elif n == 'bell': p = {'attachment': 'ceiling', 'facing': 'north', 'powered': False}
        elif n in ('f_tube', 'f_brain', 'f_horn', 'pickle'): p = {'waterlogged': True}
        elif n == 'petals': p = {'facing': 'north', 'flower_amount': 3}
        elif n == 'roof_moss' or n == 'carpet' or n in ('flower_p', 'flower_y', 'flower_r', 'fern', 'lily', 'pot', 'cobweb', 'shroom_cap', 'glass_p'): p = {}
        if ':' in n and n == mc and n in INV and not p: p = dict(INV[n])          # a mod block registered by id: its own default state
        if ':' in n and n == mc and isinstance(META.get((x, y, z)), dict): p = {**p, **META[(x, y, z)]}
        mv = META.get((x, y, z))
        if isinstance(mv, str) and mv in ('north', 'south', 'east', 'west') and 'facing' in p and n not in ('door', 'door_w', 'ladder'): p['facing'] = mv
        e = {'pos': [x, y, z], 'state': state(mc, p)}
        if nbt: e['nbt'] = nbt
        blocks.append(e)
    # explicit air where the cellar and hollow are dug below ground, so terrain doesn't fill them
    ground = ground - origin_y_crop
    for x in range(X):
        for z in range(Z):
            if not g[x, :ground, z].any(): continue          # a column the structure doesn't touch below ground: leave the world alone
            for y in range(0, ground):
                if g[x, y, z] == 0:
                    blocks.append({'pos': [x, y, z], 'state': state(fill)})
    ents = []
    for (sx, sy, sz, eid) in meta['spawns']:
        sy -= origin_y_crop
        if eid.startswith('vill:') or eid.startswith('kid:'):                       # a villager with a trade (children have none yet)
            prof = eid.split(':', 1)[1]
            e = {'id': 'minecraft:villager', 'VillagerData': {'profession': f'minecraft:{prof}', 'level': 2, 'type': 'minecraft:plains'}, 'Xp': 10}
            if eid.startswith('kid:'): e = {'id': 'minecraft:villager', 'Age': -24000, 'VillagerData': {'profession': 'minecraft:none', 'level': 1, 'type': 'minecraft:plains'}}
        elif eid == 'guard': e = {'id': 'aof_buddies:errant_knight', 'GuardPost': Byte(1)}
        elif eid == 'golem': e = {'id': 'minecraft:iron_golem', 'PlayerCreated': Byte(0)}
        elif eid == 'cat': e = {'id': 'minecraft:cat', 'variant': 'minecraft:tabby'}
        else:
            e = ENTITY.get(eid, {'id': eid}) if ':' not in eid else {'id': eid}
            if eid not in ENTITY and ':' not in eid: continue
        if 0 <= sy < Y and NAME.get(int(g[int(sx), int(sy), int(sz)])) == 'spawner': continue   # a spawner's mob, not a placed entity          # markers for mobs that don't exist yet (knights)
        if e is None: continue
        e = dict(e); e['PersistenceRequired'] = Byte(1)
        e['Pos'] = [float(sx) + .5, float(sy), float(sz) + .5]
        ents.append({'pos': [float(sx) + .5, float(sy), float(sz) + .5], 'blockPos': IntArr([int(sx), int(sy), int(sz)]), 'nbt': e})
    root = {'DataVersion': 3465, 'size': [X, Y, Z], 'palette': palette, 'blocks': blocks, 'entities': ents}
    write(path, root)
    return len(blocks), len(palette), len(ents)

if __name__ == '__main__':
    g = np.load('/home/claude/structures/feywood2.npy'); meta = json.load(open('/home/claude/structures/feywood2_meta.json'))
    # trim empty layers at the top
    top = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
    g = g[:, :top, :]
    print(export(g, meta, '/home/claude/structures/feywood_village.nbt', light='land'), g.shape)

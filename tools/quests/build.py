"""Builds the Adventures of Fairytale questbook (FTB Quests 2001) from the chapters in tools/quests/chapters/*.py.

Each chapter file defines CHAPTER = chapter(...) with quests placed by hand on a grid (quest units), grouped into
coloured sections. This script turns them into SNBT chapter files with stable ids, checks every item id against the
pack (the item list read from every mod jar, and the vanilla language file), and writes the chapter images (banner,
section labels, the warm glow behind the tree).

Usage: python3 build.py <ftbquests/quests dir> --items <item_ids.txt> --vanilla-lang <en_us.json> --font <characters.json>
           [--images <kubejs assets dir>] [--only <chapter>]"""
import re, sys, os, json, hashlib, importlib.util, argparse

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from questlib import Chapter  # noqa: E402

ap = argparse.ArgumentParser()
ap.add_argument('qdir'); ap.add_argument('--items', required=True); ap.add_argument('--vanilla-lang', required=True)
ap.add_argument('--font', required=True); ap.add_argument('--entities'); ap.add_argument('--vanilla-adv'); ap.add_argument('--images'); ap.add_argument('--only')
ap.add_argument('--item-check', help='write the KubeJS script that checks every quest item exists, here')
ap.add_argument('--keep', action='append', default=[], help='an old chapter file to keep, as <filename>[=<group title>]')
A = ap.parse_args()

ITEMS = {l.strip().lstrip('\ufeff') for l in open(A.items, encoding='utf-8-sig') if l.strip()}
lang = json.load(open(A.vanilla_lang, encoding='utf-8'))
for k in lang:
    p = k.split('.')
    if len(p) == 3 and p[0] in ('item', 'block') and p[1] == 'minecraft': ITEMS.add('minecraft:' + p[2])
# our own items, registered in code
for c in ('human', 'knight', 'ranger', 'mage', 'farmer', 'miner', 'rogue'): ITEMS.add(f'aof_buddies:emblem_{c}')
for t in ('common', 'rare', 'epic', 'legendary'): ITEMS.add(f'aof_buddies:{t}_reward_crate')
ITEMS |= {'aof_buddies:effigy_of_fate', 'aof_buddies:courier_horn',
          'minecraft:netherite_upgrade_smithing_template'}   # templates share one language key
# entities and advancements (the list from list_entities.ps1: entity ids, and 'ADV ns:path' lines), plus vanilla's and ours
ENTS, ADVS = None, None
if A.entities:
    ENTS, ADVS = set(), set()
    for l in open(A.entities, encoding='utf-8-sig'):
        l = l.strip()
        if l.startswith('ADV '): ADVS.add(l[4:])
        elif l: ENTS.add(l)
    for k in lang:
        p = k.split('.')
        if len(p) == 3 and p[0] == 'entity' and p[1] == 'minecraft': ENTS.add('minecraft:' + p[2])
    if A.vanilla_adv:
        for root, _, fs in os.walk(A.vanilla_adv):
            for f in fs:
                if f.endswith('.json'): ADVS.add('minecraft:' + os.path.relpath(os.path.join(root, f), A.vanilla_adv)[:-5].replace(os.sep, '/'))
    ours = os.path.join(HERE, '..', '..', 'buddies-mod', 'res', 'data', 'aof_buddies', 'advancements')
    for root, _, fs in os.walk(ours):
        for f in fs:
            if f.endswith('.json'): ADVS.add('aof_buddies:' + os.path.relpath(os.path.join(root, f), ours)[:-5].replace(os.sep, '/'))

def qid(*parts):
    h = hashlib.sha1('/'.join(parts).encode()).hexdigest().upper()
    return '1234567'[int(h[0], 16) % 7] + h[1:16]       # FTB ids are signed longs: keep the top digit low

def s(v): return '"' + str(v).replace('\\', '\\\\').replace('"', '\\"') + '"'
def d(v): return f'{float(v)}d'

def snbt(obj, ind=0):
    t = '\t' * ind
    if isinstance(obj, dict):
        if not obj: return '{ }'
        return '{\n' + ''.join(f'{t}\t{k}: {snbt(v, ind + 1)}\n' for k, v in obj.items()) + t + '}'
    if isinstance(obj, list):
        if not obj: return '[ ]'
        if all(isinstance(x, str) and x.startswith('"') for x in obj): return '[' + ', '.join(obj) + ']'
        return '[\n' + ''.join(f'{t}\t{snbt(v, ind + 1)}\n' for v in obj) + t + ']'
    return str(obj)

problems = []

def task_snbt(ch, q, i, t):
    kind, *a = t
    base = {'id': s(qid(ch.key, q.key, 'task', str(i)))}
    if kind == 'item':
        item, count = a[0], (a[1] if len(a) > 1 else 1)
        if item not in ITEMS: problems.append(f'{ch.key}/{q.key}: unknown item {item}')
        out = {'consume_items': 'false'}
        if count > 1: out['count'] = f'{count}L'
        out.update(base); out['item'] = s(item); out['type'] = s('item'); return out
    if kind == 'adv':
        if ADVS is not None and a[0] not in ADVS: problems.append(f'{ch.key}/{q.key}: unknown advancement {a[0]}')
        return {'advancement': s(a[0]), 'criterion': s(''), **base, 'type': s('advancement')}
    if kind == 'kill':
        if ENTS is not None and a[0] not in ENTS: problems.append(f'{ch.key}/{q.key}: unknown entity {a[0]}')
        out = {'entity': s(a[0]), **base, 'type': s('kill'), 'value': f'{a[1] if len(a) > 1 else 1}L'}; return out
    if kind == 'dim':
        return {'dimension': s(a[0]), **base, 'type': s('dimension')}
    if kind == 'check':
        return {**base, 'type': s('checkmark')}
    raise ValueError(kind)

def reward_snbt(ch, q, i, r):
    kind, *a = r
    base = {'id': s(qid(ch.key, q.key, 'reward', str(i)))}
    if kind == 'crate':
        tier, n = a[0], (a[1] if len(a) > 1 else 1)
        out = {**base, 'item': s(f'aof_buddies:{tier}_reward_crate'), 'type': s('item')}
        if n > 1: out = {'count': n, **out}
        return out
    if kind == 'item':
        item, n = a[0], (a[1] if len(a) > 1 else 1)
        if item not in ITEMS: problems.append(f'{ch.key}/{q.key}: unknown reward item {item}')
        out = {**base, 'item': s(item), 'type': s('item')}
        if n > 1: out = {'count': n, **out}
        return out
    if kind == 'xp':
        return {**base, 'type': s('xp'), 'xp': a[0]}
    if kind == 'progress':     # path rank progress, run as the server
        return {'command': s(f'/class progress {{p}} {a[0]}'), 'elevate_perms': 'true', **base, 'silent': 'true', 'type': s('command')}
    raise ValueError(kind)

def chapter_snbt(ch, group_id, order):
    quests = []
    keys = {q.key for q in ch.quests}
    if len(keys) != len(ch.quests): problems.append(f'{ch.key}: duplicate quest keys')
    for q in ch.quests:
        for dep in q.deps:
            if '/' not in dep and dep not in keys: problems.append(f'{ch.key}/{q.key}: unknown dependency {dep}')
        icon = q.icon
        if icon and icon not in ITEMS: problems.append(f'{ch.key}/{q.key}: unknown icon {icon}')
        Q = {}
        if q.deps: Q['dependencies'] = [s(qid(ch.key if '/' not in dep else dep.split('/')[0], dep.split('/')[-1])) for dep in q.deps]
        if q.dep_any: Q['dependency_requirement'] = s('one_completed')
        Q['description'] = [s(x) for x in q.desc] if q.desc else []
        if icon: Q['icon'] = s(icon)
        Q['id'] = s(qid(ch.key, q.key))
        if q.optional: Q['optional'] = 'true'
        Q['rewards'] = [reward_snbt(ch, q, i, r) for i, r in enumerate(q.rewards)]
        Q['shape'] = s(f'aof_{ch.colour_of(q)}_{q.shape}')
        if q.size != 1: Q['size'] = d(q.size)
        if q.subtitle: Q['subtitle'] = s(q.subtitle)
        Q['tasks'] = [task_snbt(ch, q, i, t) for i, t in enumerate(q.tasks)]
        Q['title'] = s(q.title)
        Q['x'] = d(q.x); Q['y'] = d(q.y)
        quests.append(Q)
    images = [{'alpha': im.get('alpha', 255), 'click': s(''), 'color': 16777215, 'corner': 'false', 'dependency': s(''), 'dev': 'false',
               'height': d(im['h']), 'hover': [], 'image': s(im['image']), 'order': im.get('order', 0), 'rotation': d(0),
               'width': d(im['w']), 'x': d(im['x']), 'y': d(im['y'])} for im in ch.images]
    top = {'default_hide_dependency_lines': 'false', 'default_quest_shape': s(''), 'filename': s(ch.filename),
           'group': s(group_id), 'icon': s(ch.icon), 'id': s(qid('chapter', ch.key)), 'images': images,
           'order_index': order, 'quest_links': [], 'quests': quests, 'title': s(ch.title)}
    if ch.subtitle: top['subtitle'] = [s(ch.subtitle)]
    return snbt(top) + '\n'

def load_chapters():
    out = []
    cdir = os.path.join(HERE, 'chapters')
    for f in sorted(os.listdir(cdir)):
        if not f.endswith('.py') or f.startswith('_'): continue
        spec = importlib.util.spec_from_file_location(f[:-3], os.path.join(cdir, f))
        m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
        out.append(m.CHAPTER)
    return out

if __name__ == '__main__':
    chs = load_chapters()
    if A.only: chs = [c for c in chs if c.key == A.only]
    groups = {}
    os.makedirs(os.path.join(A.qdir, 'chapters'), exist_ok=True)
    for order, ch in enumerate(chs):
        gid = qid('group', ch.group)
        groups.setdefault(ch.group, gid)
        ch.finish(A.font, A.images)
        with open(os.path.join(A.qdir, 'chapters', ch.filename + '.snbt'), 'w', encoding='utf-8') as f:
            f.write(chapter_snbt(ch, gid, order))
        print(f'{ch.filename}: {len(ch.quests)} quests')
    total = sum(len(c.quests) for c in chs)
    if not A.only:
        # old chapters still waiting for their rebuild (bees, the story) stay as they are, in a group of their own;
        # every other old chapter file is removed
        cdir = os.path.join(A.qdir, 'chapters'); ours = {c.filename + '.snbt' for c in chs}; kept = {}
        for k in A.keep:
            fn, _, title = k.partition('=')
            t = open(os.path.join(cdir, fn + '.snbt'), encoding='utf-8').read()
            total += len(re.findall(r'\n\t\t\{\n', t.split('\tquests: [', 1)[1])) if '\tquests: [' in t else 0
            m = re.search(r'\n\tgroup: "([0-9A-F]{16})"', t)
            if m and title: kept[m.group(1)] = title
            ours.add(fn + '.snbt')
        for f in os.listdir(cdir):
            if f.endswith('.snbt') and f not in ours: os.remove(os.path.join(cdir, f))
        glist = [{'id': s(gid), 'title': s(g)} for g, gid in groups.items()] + [{'id': s(g), 'title': s(t)} for g, t in kept.items()]
        with open(os.path.join(A.qdir, 'chapter_groups.snbt'), 'w', encoding='utf-8') as f:
            f.write(snbt({'chapter_groups': glist}) + '\n')
    if A.item_check:
        # every item the book shows or asks for, our chapters and the kept ones, checked each time the world loads
        used = set()
        for c in chs:
            for q in c.quests:
                if q.icon: used.add(q.icon)
                for t in q.tasks + q.rewards:
                    if t[0] == 'item': used.add(t[1])
                    if t[0] == 'crate': used.add(f'aof_buddies:{t[1]}_reward_crate')
        for k in A.keep:
            used |= set(re.findall(r'\bitem: (?:\{[^}]*id: )?"([a-z0-9_.]+:[a-z0-9_/.]+)"', open(os.path.join(A.qdir, 'chapters', k.partition('=')[0] + '.snbt'), encoding='utf-8').read()))
        js = ('// Checks every item the quest book shows or asks for, each time the world loads.\n'
              '// If a mod update renames or removes an item, it is listed in logs/kubejs/server.log.\n'
              '// Written by tools/quests/build.py: do not edit by hand.\n'
              f'const FAIRYTALE_QUEST_ITEMS = {json.dumps(sorted(used), separators=(", ", ": "))}\n\n'
              'ServerEvents.loaded(event => {\n  let missing = []\n  FAIRYTALE_QUEST_ITEMS.forEach(id => {\n    let ok = false\n'
              '    try { ok = !Item.of(id).isEmpty() } catch (e) { ok = false }\n    if (!ok) missing.push(id)\n  })\n'
              "  if (missing.length) console.warn(`[Fairytale] quest items missing from the game: ${missing.join(', ')}`)\n"
              "  else console.info(`[Fairytale] all ${FAIRYTALE_QUEST_ITEMS.length} quest items found`)\n})\n")
        open(A.item_check, 'w', encoding='utf-8').write(js)
    print(f'total: {total} quests')
    if total > 400: problems.append(f'{total} quests: over the owner\'s limit of 400')
    if problems:
        print('\n'.join('PROBLEM ' + p for p in problems)); sys.exit(1)

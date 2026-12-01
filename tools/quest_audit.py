"""Audit every FTB Quests chapter: dependency chain left-to-right, dangling deps, item ids."""
import glob, os, sys, json, snbt
Q = sys.argv[1]
TRUSTED = set(open('/tmp/orig_ids.txt').read().split())   # picked in-game by the pack author
extra = set(sys.argv[2].split(',')) if len(sys.argv) > 2 else set()
chapters = {}
allq = {}
for f in sorted(glob.glob(os.path.join(Q, 'chapters', '*.snbt'))):
    d = snbt.parse(open(f).read())
    name = os.path.basename(f)
    chapters[name] = d
    for q in d.get('quests', []):
        allq[q['id']] = (name, q)
def item_of(t):
    it = t.get('item')
    if isinstance(it, dict): return it.get('id'), it.get('tag')
    return it, None
issues = []
ids_used = {}
for name, d in chapters.items():
    qs = sorted(d.get('quests', []), key=lambda q: (float(str(q.get('x', 0)).rstrip('d')), float(str(q.get('y', 0)).rstrip('d'))))
    ys = {str(q.get('y', 0)) for q in qs}
    for i, q in enumerate(qs):
        deps = q.get('dependencies', [])
        for dep in deps:
            if dep not in allq: issues.append(f'{name}: quest {q.get("title", q["id"])} depends on missing quest {dep}')
        if i > 0 and qs[i-1]['id'] not in deps:
            issues.append(f'{name}: quest #{i+1} "{q.get("title","?")}" does not depend on the quest before it ("{qs[i-1].get("title","?")}")')
        for t in q.get('tasks', []):
            if t.get('type') == 'item':
                iid, tag = item_of(t)
                if iid == 'itemfilters:tag' or iid == 'ftbfiltersystem:smart_filter':
                    ids_used.setdefault(f'(filter){json.dumps(tag)}', []).append(name); continue
                ids_used.setdefault(iid, []).append(f'{name} "{q.get("title","?")}"')
    if len(ys) > 1: issues.append(f'{name}: quests are on {len(ys)} rows (not one straight line)')
print('\n'.join(issues) or 'no dependency issues')
print('---- ids not picked in-game by the author:')
for iid, where in sorted(ids_used.items()):
    if iid not in TRUSTED: print(iid, '<-', where[0])

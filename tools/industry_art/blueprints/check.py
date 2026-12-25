"""Checks a ready-made building the way a player building it by hand would find it, before anyone sees a preview.

  - placeable: every block can be placed in survival the vanilla way (lanterns hang from or stand on a face that holds them,
    torches and ladders sit on a solid face, doors stand on a solid floor with room for both halves, sand and gravel rest on
    something, water stays put instead of spilling);
  - attached: open trapdoors (shutters, window boxes) lie against a solid block, nothing floats: every block joins the
    ground through other blocks;
  - usable: every door has standing room on both sides, so it leads somewhere, and every outside door has a stair or
    slab step up to it, so nobody has to jump;
  - lighting: lanterns only (no torches), so the light is the same everywhere.
Water with a level above 0 is flowing water the game makes by itself from a source; it is drawn in previews only.

python3 check.py [name ...]   prints each problem with its position; no output after the name means it passes.
"""
import sys
from world import parse, full

AIR = (None, 'minecraft:air', 'minecraft:cave_air')
DIRS = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east', 'up': 'down', 'down': 'up'}
POSTS = ('_fence', '_wall', 'chain', '_pane', 'iron_bars', 'lightning_rod')


def empty(s): return s in AIR


def face_full(s, face):
    """Whether the block's face toward 'face' is a whole square (what a torch, ladder or door needs)."""
    if empty(s): return False
    if full(s): return True
    n, p = parse(s)
    if 'glass' in n and 'pane' not in n: return True
    if n.endswith('_log') or n.endswith('_wood') or n.endswith('_planks') or n in ('minecraft:hay_block',): return True
    if n.endswith('_slab'):
        t = p.get('type', 'bottom')
        return t == 'double' or (t == 'top' and face == 'up') or (t == 'bottom' and face == 'down')
    if n.endswith('_stairs'):
        h = p.get('half', 'bottom')
        if face in ('up', 'down'): return (h == 'top') == (face == 'up') or (h == 'bottom') == (face == 'down')
        return p.get('facing') == face and p.get('shape', 'straight') == 'straight'
    return False


def holds_centre(s, face):
    """Whether a lantern or torch can sit on (face 'up') or hang from (face 'down') this block."""
    if face_full(s, face): return True
    n, p = parse(s) if not empty(s) else ('', {})
    if any(k in n for k in POSTS): return face in ('up', 'down') and (n.endswith('chain') is False or p.get('axis') == 'y')
    if n.endswith('_stairs') and face == 'up' and p.get('half', 'bottom') == 'bottom': return False
    if n.endswith('_trapdoor') and p.get('open') == 'false':
        return (p.get('half') == 'top') == (face == 'down') or (p.get('half') == 'bottom') == (face == 'up')
    return False


def check(b):
    out = []
    g = lambda x, y, z: b.get(x, y, z)
    cells = {k: v for k, v in b.b.items() if not empty(v)}
    for (x, y, z), s in cells.items():
        n, p = parse(s); short = n.split(':')[1]
        here = f'{short} at {x},{y},{z}'
        if short in ('torch', 'wall_torch', 'soul_torch', 'soul_wall_torch'):
            out.append(f'lighting: {here} is a torch; use a lantern')
        if short == 'wall_torch' or short == 'ladder':
            back = OPP[p['facing']]; dx, dy, dz = DIRS[back]
            if not face_full(g(x + dx, y + dy, z + dz), p['facing']): out.append(f'placeable: {here} has nothing solid behind it')
        if short == 'lantern':
            if p.get('hanging') == 'true':
                if not holds_centre(g(x, y + 1, z), 'down'): out.append(f'placeable: {here} hangs from nothing that holds it')
            elif not holds_centre(g(x, y - 1, z), 'up'): out.append(f'placeable: {here} stands on nothing that holds it')
        if short.endswith('_door') and p.get('half') == 'lower':
            if not face_full(g(x, y - 1, z), 'up'): out.append(f'placeable: {here} has no solid floor under it')
            up = g(x, y + 1, z)
            if not up or not parse(up)[0].endswith('_door'): out.append(f'placeable: {here} has no upper half')
            dx, _, dz = DIRS[p['facing']]
            for side in (1, -1):
                fx, fz = x + dx * side, z + dz * side
                if not (empty(g(fx, y, fz)) and empty(g(fx, y + 1, fz))):
                    out.append(f'usable: {here} is blocked on its {"front" if side == 1 else "back"}')
                elif empty(g(fx, y - 1, fz)) and empty(g(fx, y - 2, fz)):
                    out.append(f'usable: {here} opens onto a drop on its {"front" if side == 1 else "back"}')
        if short in ('sand', 'red_sand', 'gravel') or short.endswith('concrete_powder'):
            if empty(g(x, y - 1, z)): out.append(f'placeable: {here} would fall')
        if short == 'water' and p.get('level', '0') == '0':
            for d in ('north', 'south', 'east', 'west', 'down'):
                dx, dy, dz = DIRS[d]
                if empty(g(x + dx, y + dy, z + dz)): out.append(f'placeable: {here} spills {d}')
        if short.endswith('_trapdoor') and p.get('open') == 'true':
            back = OPP[p['facing']]; dx, dy, dz = DIRS[back]
            nb = g(x + dx, y, z + dz)
            if empty(nb) or not (face_full(nb, p['facing']) or 'rooted_dirt' in nb or 'trapdoor' in nb):
                out.append(f'attached: {here} (open, facing {p["facing"]}) is not against a solid block')
    # entrances: from every outside door, walk out over the raised floor; the first block that isn't a full block must be
    # a stair or a bottom slab, so you step up instead of jumping (the ground is one below the building's floor)
    for (x, y, z), s in cells.items():
        n, p = parse(s)
        if not (n.endswith('_door') and p.get('half') == 'lower'): continue
        dx, _, dz = DIRS[p['facing']]
        for side in (1, -1):
            cx, cz, ok = x, z, None
            for step in range(1, 9):
                cx, cz = x + dx * side * step, z + dz * side * step
                if not empty(g(cx, y, cz)): ok = 'inside'; break        # met a wall: an inside door
                under = g(cx, y - 1, cz)
                if face_full(under, 'up'): continue
                un, up_ = parse(under) if not empty(under) else ('', {})
                if un.endswith('_stairs') or (un.endswith('_slab') and up_.get('type', 'bottom') == 'bottom'): ok = 'step'
                else: ok = 'jump'
                break
            if ok == 'jump':
                out.append(f'entrance: {parse(s)[0][10:]} at {x},{y},{z} needs a stair step at {cx},{y - 1},{cz}')
    # floating: everything must reach the ground (lowest layer) through touching blocks
    y0 = min(y for _, y, _ in cells)
    seen = {k for k in cells if k[1] == y0}; todo = list(seen)
    while todo:
        x, y, z = todo.pop()
        for dx, dy, dz in DIRS.values():
            k = (x + dx, y + dy, z + dz)
            if k in cells and k not in seen: seen.add(k); todo.append(k)
    lost = sorted(set(cells) - seen)
    if lost:
        out.append(f'attached: {len(lost)} blocks float, e.g. ' + ', '.join(f'{parse(cells[k])[0][10:]} {k}' for k in lost[:6]))
    return out


if __name__ == '__main__':
    import buildings
    bad = 0
    for name in (sys.argv[1:] or buildings.BUILDINGS):
        probs = check(buildings.BUILDINGS[name]())
        print(f'{name}: {"passes" if not probs else str(len(probs)) + " problems"}')
        for q in probs: print('   ', q)
        bad += len(probs)
    sys.exit(1 if bad else 0)

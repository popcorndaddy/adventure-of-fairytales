"""The small language the chapter files are written in (tools/quests/chapters/*.py), and the chapter images.

    ch = Chapter('first_days', 'First Days', numeral='I', group='The Journey', icon='minecraft:iron_ingot')
    ch.section('tools', 'TOOLS AND IRON', 'steel', label_at=(-4, -6.4))
    ch.q('table', 'A Crafting Table', 'minecraft:crafting_table', at=(-2.6, -1.6), section='tools', deps=['hub'],
         tasks=[item('minecraft:crafting_table')], rewards=[xp(25)], desc=['...'])

Positions are quest units (FTB's grid). Shapes: circle (most quests), hexagon (milestones), gear (the chapter's hub).
"""
import os, json
from PIL import Image

def item(i, n=1): return ('item', i, n)
def adv(a): return ('adv', a)
def kill(e, n=1): return ('kill', e, n)
def dim(d): return ('dim', d)
def check(): return ('check',)
def crate(tier, n=1): return ('crate', tier, n)
def give(i, n=1): return ('item', i, n)
def xp(n): return ('xp', n)
def progress(n): return ('progress', n)

class Quest:
    def __init__(s, key, title, icon, at, section, deps, tasks, rewards, desc, shape, size, subtitle, optional, dep_any):
        s.key, s.title, s.icon = key, title, icon
        s.x, s.y = at
        s.section, s.deps, s.tasks, s.rewards, s.desc = section, deps or [], tasks, rewards or [], desc or []
        s.shape, s.size, s.subtitle, s.optional, s.dep_any = shape, size, subtitle, optional, dep_any

class Chapter:
    def __init__(s, key, title, numeral=None, group='The Journey', icon='minecraft:book', subtitle=None, filename=None):
        s.key, s.title, s.numeral, s.group, s.icon, s.subtitle = key, title, numeral, group, icon, subtitle
        s.filename = filename or key
        s.sections, s.quests, s.images = {}, [], []
        s.banner_y = None

    def section(s, key, label, colour, label_at=None):
        s.sections[key] = (label, colour, label_at)

    def q(s, key, title, icon, at, section, deps=None, tasks=(), rewards=(), desc=(), shape='circle', size=1.0,
          subtitle=None, optional=False, dep_any=False):
        s.quests.append(Quest(key, title, icon, at, section, list(deps or []), list(tasks), list(rewards), list(desc),
                              shape, size, subtitle, optional, dep_any))

    def row(s, section, after, start, entries, step=(1.8, 0), label=True, free=False):
        """A straight chain: each entry needs the one before it (the first needs `after`). An entry is
        (key, title, icon, tasks, rewards, desc) plus an optional dict of q() options; 'deps' there replaces the chain.
        The section label goes above the middle of the row. free=True: every entry needs only `after` (things that
        can be done in any order, like bosses); the lines still run straight along the row."""
        prev, xs = after, []
        for i, e in enumerate(entries):
            key, title, icon, tasks, rewards, desc = e[:6]
            kw = dict(e[6]) if len(e) > 6 else {}
            deps = kw.pop('deps', [after] if free and after else ([prev] if prev else []))
            x, y = start[0] + step[0] * i, start[1] + step[1] * i
            s.q(key, title, icon, at=(x, y), section=section, deps=deps, tasks=tasks, rewards=rewards, desc=desc, **kw)
            prev = key; xs.append(x)
        if label and step[1] == 0:
            lab, col, _ = s.sections[section]
            s.sections[section] = (lab, col, ((min(xs) + max(xs)) / 2, start[1] - 1.05))
        return prev

    def colour_of(s, q): return s.sections[q.section][1]

    # ------------------------------------------------------------------ images
    def finish(s, font_json, assets):
        """Writes the banner, the section labels and the glow, and records them as chapter images."""
        ys = [q.y for q in s.quests]; xs = [q.x for q in s.quests]
        cx = (min(xs) + max(xs)) / 2
        top = min(ys) - 2.6
        # the warm glow behind the whole tree, drawn first
        w = (max(xs) - min(xs)) + 10; h = (max(ys) - min(ys)) + 8
        s.images.append({'image': 'aof:textures/quests/glow.png', 'x': cx, 'y': (min(ys) + max(ys)) / 2, 'w': w, 'h': h, 'order': -2, 'alpha': 255})
        if not assets: return
        import banners_lib as B
        B.load_font(font_json)
        d = os.path.join(assets, 'aof/textures/quests', s.key); os.makedirs(d, exist_ok=True)
        ban = B.ribbon_banner(f'CHAPTER {s.numeral}' if s.numeral else s.group.upper(), s.title.upper())
        ban.save(os.path.join(d, 'banner.png'))
        bw = 9.0; bh = bw * ban.height / ban.width
        topq = min(s.quests, key=lambda q: q.y)     # the banner sits over the main column, not the middle of the tree
        s.images.append({'image': f'aof:textures/quests/{s.key}/banner.png', 'x': topq.x, 'y': top - bh / 2 + 0.6, 'w': bw, 'h': bh, 'order': 1})
        for key, (label, colour, at) in s.sections.items():
            if not label or not at: continue
            im = B.label(label, colour)
            im.save(os.path.join(d, f'label_{key}.png'))
            lh = 0.55; lw = lh * im.width / im.height
            s.images.append({'image': f'aof:textures/quests/{s.key}/label_{key}.png', 'x': at[0], 'y': at[1], 'w': lw, 'h': lh, 'order': 1})

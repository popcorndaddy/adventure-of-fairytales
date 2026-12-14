"""Before/after preview of the machines: old models from the mod, new ones from a scratch dir (machines.py output)."""
import sys; sys.path.insert(0, '../v6')
from modelview import parts_of
import blockview as bv
from PIL import Image, ImageDraw
OLD = '/home/claude/adventure-of-fairytales/industry-mod/res/assets/aof_industry'
def machine(root, name, s):
    p = parts_of(f'{root}/models/block/{name}.json', root)
    if 'press' in name: p += parts_of(f'{root}/models/block/mechanical_press_head.json', root) + parts_of(f'{root}/models/block/mechanical_press_gear.json', root)
    else: p += parts_of(f'{root}/models/block/hearth_smelter_gear.json', root)
    return bv.render(p, s=s, size=int(36 * s))
def sheet(new, out, s=8):
    names = ['mechanical_press', 'hearth_smelter', 'hearth_smelter_on']
    tiers = ['', 'iron_', 'emberbrass_', 'moonsilver_']; W = int(36 * s)
    c = Image.new('RGBA', (W * 6, W * 4 + 30), (139, 139, 139, 255)); d = ImageDraw.Draw(c)
    for r, t in enumerate(tiers):
        for i, n in enumerate(names):
            c.alpha_composite(machine(OLD, t + n, s), (i * W, 30 + r * W))
            c.alpha_composite(machine(new, t + n, s), ((i + 3) * W, 30 + r * W))
    d.text((10, 8), 'BEFORE (current)', fill=(20, 20, 20)); d.text((3 * W + 10, 8), 'AFTER (new) - rows: Brass, Iron-bound, Emberbrass, Moonsilver', fill=(20, 20, 20))
    c.convert('RGB').save(out)
if __name__ == '__main__': sheet(sys.argv[1], sys.argv[2])

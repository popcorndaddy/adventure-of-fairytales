"""Writes the approved phase 5 art into the mod: Soulforged icons (with their glow pulse), bow frames, Bone Ward,
armour layers, glow layers and accents; the 3D Gravecaller, Stormcaller, hammer and spear models; and their item JSON.
Display transforms for the upright 3D pieces follow Iron's Spellbooks' staffs (same height range, held upright).

    python3 tools/quality/batch5_soulforged/install.py
"""
import json, sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
import sf, h2, c2, lb2, w2, s3, st3, extras, layers, accents, staff3d, storm3d, ingots  # noqa: F401 (piece files fill sf.PIECES)

RES = Path('/home/user/aof/mysticalbees-mod/res/assets/mysticalbees')
TEX, MOD, ARM = RES / 'textures/item', RES / 'models/item', RES / 'textures/models/armor'

def strip(frames, name, frametime):
    ims = [sf.img(f) for f in frames]
    w, h = ims[0].size
    out = Image.new('RGBA', (w, h * len(ims)))
    for i, im in enumerate(ims): out.paste(im, (0, h * i))
    out.save(TEX / f'{name}.png')
    (TEX / f'{name}.png.mcmeta').write_text(json.dumps({"animation": {"frametime": frametime}}))

def model(name, obj):
    (MOD / f'{name}.json').write_text(json.dumps(obj, indent=1) + '\n')

def flat(name, parent='minecraft:item/generated', tex=None):
    model(name, {"parent": parent, "textures": {"layer0": f"mysticalbees:item/{tex or name}"}})

# Iron's Spellbooks staff transforms (lightning_rod, blood_staff): upright, no rotation in hand
IRONS = {"thirdperson_righthand": {"translation": [0, 3, 1.25]}, "thirdperson_lefthand": {"translation": [0, 3, 1.25]},
         "firstperson_righthand": {"translation": [1.5, 0, -2.75]}, "firstperson_lefthand": {"translation": [1.5, 0, -2.75]},
         "ground": {"translation": [0, 9.5, 0], "scale": [0.5, 0.5, 0.5]},
         "gui": {"rotation": [-13, 128, 65], "translation": [0.75, 0.5, 0], "scale": [0.75, 0.75, 0.75]},
         "fixed": {"translation": [0, 1.75, -0.75], "scale": [0.55, 0.55, 0.55]}}

def with_display(m, **changes):
    d = json.loads(json.dumps(IRONS))
    for k, v in changes.items(): d[k] = v
    m = dict(m); m['display'] = d; m['gui_light'] = 'side'
    return m

# ---- Soulforged icons: 6-frame glow pulse, like Stormforged's
for piece in ('helmet', 'chestplate', 'leggings', 'boots'):
    strip(extras.pulse(sf.PIECES[piece]), f'soulforged_{piece}', 3); flat(f'soulforged_{piece}')
strip(extras.pulse(sf.PIECES['scythe3']), 'soul_scythe', 3)
# Held about as big as the Tempest Spear (owner, 24 Dec): handheld angles scaled up, the grip kept in the hand;
# in first person held big and nearly upright on the right, blade across the top pointing left, leaning very
# slightly forward, matching the owner's reference picture (24 Dec)
# (tools/quality/hud/held_view.py checks the first-person view)
model('soul_scythe', {"parent": "minecraft:item/handheld", "textures": {"layer0": "mysticalbees:item/soul_scythe"}, "display": {
    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 2.32, -11.8], "scale": [2.2, 2.2, 2.2]},
    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 2.32, -11.8], "scale": [2.2, 2.2, 2.2]},
    "firstperson_righthand": {"rotation": [5, -15, -28], "translation": [2, 8, -2], "scale": [1.6, 1.6, 1.6]},
    "firstperson_lefthand": {"rotation": [5, 15, 28], "translation": [2, 8, -2], "scale": [1.6, 1.6, 1.6]}}})
# Wailing Bow: resting frame and three pulling frames, the vanilla bow's model setup
sf.img(extras.bow_frame('bow')).save(TEX / 'wailing_bow.png')
for i in range(3): sf.img(extras.bow_pull(i)).save(TEX / f'wailing_bow_pulling_{i}.png')
BOW_DISPLAY = {"thirdperson_righthand": {"rotation": [-80, 260, -40], "translation": [-1, -2, 2.5], "scale": [0.9, 0.9, 0.9]},
               "thirdperson_lefthand": {"rotation": [-80, -280, 40], "translation": [-1, -2, 2.5], "scale": [0.9, 0.9, 0.9]},
               "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
               "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]}}
model('wailing_bow', {"parent": "minecraft:item/generated", "textures": {"layer0": "mysticalbees:item/wailing_bow"}, "display": BOW_DISPLAY,
                      "overrides": [{"predicate": {"pulling": 1}, "model": "mysticalbees:item/wailing_bow_pulling_0"},
                                    {"predicate": {"pulling": 1, "pull": 0.65}, "model": "mysticalbees:item/wailing_bow_pulling_1"},
                                    {"predicate": {"pulling": 1, "pull": 0.9}, "model": "mysticalbees:item/wailing_bow_pulling_2"}]})
for i in range(3): flat(f'wailing_bow_pulling_{i}', 'mysticalbees:item/wailing_bow')
# Bone Ward: the Bulwark's shield model with the Bone Ward texture
extras.shield_texture().save(TEX / 'bone_ward_model.png')
for src, dst in (('stormforged_shield', 'bone_ward'), ('stormforged_shield_blocking', 'bone_ward_blocking')):
    m = json.loads((MOD / f'{src}.json').read_text())
    if 'textures' in m: m['textures'] = {k: 'mysticalbees:item/bone_ward_model' for k in m['textures']}
    if m.get('parent') == 'mysticalbees:item/stormforged_shield': m['parent'] = 'mysticalbees:item/bone_ward'
    for o in m.get('overrides', []): o['model'] = 'mysticalbees:item/bone_ward_blocking'
    model(dst, m)

# ---- worn armour: layers, glow layers and the raised accents
l1, l2 = layers.build()
l1.save(ARM / 'soulforged_layer_1.png'); l2.save(ARM / 'soulforged_layer_2.png')
layers.glow_of(l1).save(ARM / 'soulforged_glow_1.png'); layers.glow_of(l2).save(ARM / 'soulforged_glow_2.png')
accents.TEX.save(ARM / 'soulforged_accents.png'); accents.GLOW.save(ARM / 'soulforged_accents_glow.png')

# ---- Gravecaller Staff: 3D body and skull for the hands, the animated flat icon for the inventory
staff3d.TEX.save(TEX / 'gravecaller_staff_model.png')
model('gravecaller_staff_body', staff3d.mc(staff3d.E, 'mysticalbees:item/gravecaller_staff_model'))
model('gravecaller_staff_skull', staff3d.mc(staff3d.SK, 'mysticalbees:item/gravecaller_staff_model'))
strip(st3.FRAMES, 'gravecaller_staff_icon', 4); flat('gravecaller_staff_icon')
gc = with_display({"parent": "minecraft:builtin/entity", "textures": {"particle": "mysticalbees:item/gravecaller_staff_model"}}, gui={})
gc['gui_light'] = 'front'   # the inventory shows the flat icon
model('gravecaller_staff', gc)

# ---- Stormforged weapons: one shared 128 px texture
storm3d.TEX.save(TEX / 'stormforged_weapons.png')
W = 'mysticalbees:item/stormforged_weapons'
model('thunderstrike_hammer', with_display(staff3d.mc(storm3d.H, W, 128),
      thirdperson_righthand={"translation": [0, 6, 1.25]}, thirdperson_lefthand={"translation": [0, 6, 1.25]},
      gui={"rotation": [-13, 128, 65], "translation": [0.5, 0.5, 0], "scale": [0.62, 0.62, 0.62]}))
model('tempest_spear', with_display(staff3d.mc(storm3d.SPEAR, W, 128),
      gui={"rotation": [-13, 128, 65], "translation": [0.5, -1.5, 0], "scale": [0.48, 0.48, 0.48]},
      fixed={"translation": [0, 1.75, -0.75], "scale": [0.42, 0.42, 0.42]},
      # first person tilted and half size like a trident, so it no longer blocks the view (owner, 24 Dec)
      firstperson_righthand={"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.5, 0.5, 0.5]},
      firstperson_lefthand={"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.5, 0.5, 0.5]}))
model('stormcaller_staff_body', staff3d.mc(storm3d.T, W, 128))
model('stormcaller_staff_orb', staff3d.mc(storm3d.ORB, W, 128))
model('stormcaller_staff', with_display({"parent": "minecraft:builtin/entity", "textures": {"particle": W}}))

# ---- the Java model for the Soulforged accents (client/SoulAccents.java takes this block)
Path('/tmp/soul_accents_java.txt').write_text(accents.java())
print('installed')

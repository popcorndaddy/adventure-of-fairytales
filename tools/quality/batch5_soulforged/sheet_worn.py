"""Preview sheet for the worn Soulforged set, the bow frames, the Bone Ward and the icons' glow pulse."""
import sys, math
from PIL import Image, ImageDraw, ImageFont
import sf, h2, c2, lb2, w2, s3, layers, accents, extras
from armor3d import Scene, skin_body, wear, box_faces
out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/b5'
font = ImageFont.load_default()
l1, l2 = layers.build(); g1, g2 = layers.glow_of(l1), layers.glow_of(l2)
W = Image.new('RGBA', (1350, 1000), (139, 139, 139, 255)); d = ImageDraw.Draw(W)
d.text((10, 6), 'Worn: front, side, back', fill='white', font=font)
for i, yaw in enumerate((0.0, 0.7, math.pi * 0.85)):
    sc = Scene(450, 13, yaw, 0.12, (0, 16, 0)); skin_body(sc); wear(sc, l1, l2, g1, g2); accents.draw(sc)
    W.paste(sc.img, (i * 450, 20))
d.text((10, 480), 'Wailing Bow: resting and three pulling frames', fill='white', font=font)
for i, r in enumerate([extras.bow_frame('bow')] + [extras.bow_pull(k) for k in range(3)]):
    s = sf.img(r).resize((192, 192), Image.NEAREST); W.paste(s, (10 + i * 200, 500), s)
d.text((830, 480), 'Bone Ward (3D shield)', fill='white', font=font)
tex = extras.shield_texture()
for j, yaw in enumerate((0.0, 0.6)):
    sc = Scene(240, 9, yaw, 0.15, (0, 0, 0))
    sc.box((-6, -11, 0), (6, 11, 1), box_faces(0, 0, 12, 22, 1, 1), tex)
    sc.box((-1, -3, -6), (1, 3, 0), box_faces(26, 0, 2, 6, 6, 1), tex)
    W.paste(sc.img, (830 + j * 250, 495))
d.text((10, 720), 'Item icons (the glow pulses slowly in game)', fill='white', font=font)
icons = ['helmet', 'chestplate', 'leggings', 'boots', 'scythe3', 'bow', 'ingot16']
for i, k in enumerate(icons):
    im = sf.img(sf.PIECES[k]); s = im.resize((128, 128) if im.size[0] == 32 else (128, 128), Image.NEAREST)
    W.paste(s, (10 + i * 150, 740), s); W.paste(im, (10 + i * 150, 880), im)
W.save(out + '/soulforged_worn_v1.png')
# glow pulse gif of the armour icons
frames = []
for f in range(6):
    fr = Image.new('RGBA', (4 * 140, 140), (139, 139, 139, 255))
    for i, k in enumerate(['helmet', 'chestplate', 'leggings', 'boots']):
        im = sf.img(extras.pulse(sf.PIECES[k])[f]).resize((128, 128), Image.NEAREST); fr.paste(im, (6 + i * 140, 6), im)
    frames.append(fr.convert('P', palette=Image.ADAPTIVE))
frames[0].save(out + '/soulforged_icon_pulse.gif', save_all=True, append_images=frames[1:], duration=150, loop=0)

# The Withered Sentinel as a hand-built cube model (Blockbench style), traced over the user's Meshy model.
# Every cube is placed from the model's measured outline (sk_glb.py GLB_PROFILE / the preview/trace_* views) and
# centred on its bone so it moves cleanly; sk_export.py then paints it by projecting the model's own texture.
# Cubes are (x0, x1, y0, y1, z0, z1) in skeleton px. Arms and legs are authored for his LEFT side and mirrored.
# paint = (dx, dy, dz): where the model's surface sits relative to the cube (for limbs posed off their bone).
# Executed inside sk_glb.py (block() available).

PAINT = {}


def cube(bone, b, mat="glb", rot=(0, 0, 0), paint=(0, 0, 0), name=None):
    x0, x1, y0, y1, z0, z1 = b
    o = block(bone, ((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2), (x1 - x0, y1 - y0, z1 - z0), mat, rot,
              coll="Sentinel_Weapon" if bone == "sword" else "Sentinel_Armor", name=name)
    o["sk_paint_d"] = list(paint)
    return o


def both(bone_fmt, b, paint_L=(0, 0, 0), paint_R=(0, 0, 0), rot=(0, 0, 0), name=None):
    x0, x1, y0, y1, z0, z1 = b
    cube(bone_fmt.format(S="L"), b, rot=rot, paint=paint_L, name=name)
    cube(bone_fmt.format(S="R"), (-x1, -x0, y0, y1, z0, z1), rot=(rot[0], -rot[1], -rot[2]), paint=paint_R, name=name)


# ---------------------------------------------------------------- legs: banded thighs, layered knees, greaves, sabatons
both("thigh_{S}", (5.0, 15.5, -4.0, 5.0, 23.0, 38.0))                       # thigh
both("thigh_{S}", (5.5, 15.0, -5.6, -4.0, 26.0, 35.0))                      # front rune plate
both("thigh_{S}", (4.5, 16.0, -5.2, 5.6, 35.0, 36.6))                       # bronze bands
both("thigh_{S}", (4.5, 16.0, -5.2, 5.6, 23.4, 25.0))
both("shin_{S}", (5.0, 16.0, -7.2, -4.0, 18.4, 24.0))                       # knee plate
both("shin_{S}", (5.0, 15.0, -5.0, 4.6, 7.0, 22.0))                         # greave
both("shin_{S}", (6.0, 14.5, -6.2, -5.0, 10.0, 16.4))                       # front rune plate
both("shin_{S}", (4.5, 15.5, -5.6, 5.2, 16.4, 18.0))                        # bands
both("shin_{S}", (4.5, 16.0, -6.0, 5.2, 8.0, 9.6))
both("foot_{S}", (3.0, 18.5, -6.0, 5.6, 1.5, 7.0))                          # sabaton
both("foot_{S}", (2.5, 19.0, -6.5, 6.0, 6.0, 7.5))                          # its top band
both("foot_{S}", (4.0, 17.5, 5.6, 9.0, 0.0, 4.0))                           # heel
both("toe_{S}", (3.5, 18.5, -13.0, -6.0, 0.0, 4.5))                         # toe cap
both("toe_{S}", (4.0, 18.0, -14.2, -13.0, 0.0, 3.0))                        # bronze toe edge

# ---------------------------------------------------------------- pelvis, skull belt, tabard, hips
cube("pelvis", (-12.0, 12.0, -8.0, 7.0, 38.0, 43.5))
cube("pelvis", (-12.5, 12.5, -8.6, 7.6, 43.0, 46.6), name="Belt")
cube("pelvis", (-2.6, 2.6, -10.6, -8.6, 42.6, 47.6), name="Skull_Buckle")
both("pelvis", (12.0, 14.2, -6.0, 6.0, 37.0, 43.0))                         # hip plates
cube("tasset_F", (-3.5, 3.5, -7.0, -5.6, 25.0, 42.0), name="Tabard")
cube("tasset_F", (-2.0, 2.0, -7.0, -5.6, 22.0, 25.0), name="Tabard_Point")

# ---------------------------------------------------------------- torso: abdomen plates, breastplate with the ribcage, gorget
cube("spine", (-9.0, 9.0, -8.0, 7.0, 46.6, 52.6))
cube("spine", (-8.0, 8.0, -9.6, -8.0, 47.0, 52.0))                         # abdominal plates
cube("chest", (-10.0, 10.0, -9.0, 8.0, 52.0, 63.0))
cube("chest", (-9.6, 9.6, -10.8, -9.0, 53.4, 62.6), name="Breastplate")     # the glowing ribcage
cube("chest", (-7.0, 7.0, -8.0, 6.0, 62.0, 66.0), name="Gorget")
cube("neck", (-4.0, 4.0, -4.0, 4.0, 64.0, 68.0))

# ---------------------------------------------------------------- helm: box helm, top tier, crest, brow, crown of spikes
cube("head", (-7.6, 5.6, -8.8, 4.6, 64.4, 76.0), name="Helm")
cube("head", (-6.6, 4.6, -8.2, 3.6, 76.0, 78.0), name="Helm_Top")
cube("head", (-2.0, 0.0, -8.2, 6.0, 78.0, 81.6), name="Helm_Crest")
cube("head", (-7.6, 5.6, -9.6, -8.6, 72.0, 74.0), name="Helm_Brow")
for (sx, sy, tilt) in ((-6.6, -7.4, (-12, -12, 0)), (4.6, -7.4, (-12, 12, 0)), (-6.6, 2.6, (12, -12, 0)),
                       (4.6, 2.6, (12, 12, 0)), (-3.2, -7.8, (-14, 0, 0)), (1.2, -7.8, (-14, 0, 0))):
    cube("head", (sx - 0.6, sx + 0.6, sy - 0.6, sy + 0.6, 76.4, 79.8), rot=tilt, name="Helm_Spike")

# ---------------------------------------------------------------- shoulders and arms (left authored)
both("upperarm_{S}", (12.5, 20.0, -5.5, 5.0, 47.0, 55.0), paint_L=(0, -3.0, 0), paint_R=(0, 1.5, 0))   # rerebrace
both("upperarm_{S}", (7.6, 20.6, -7.6, 7.6, 56.6, 65.6), paint_L=(0, -3.5, 0), paint_R=(0, 1.5, 0))    # pauldron
both("upperarm_{S}", (8.6, 21.6, -8.4, 8.4, 55.0, 57.0), paint_L=(0, -3.5, 0), paint_R=(0, 1.5, 0))    # its rim
both("upperarm_{S}", (8.6, 18.6, -6.6, 6.6, 65.6, 68.6), paint_L=(0, -3.5, 0), paint_R=(0, 1.5, 0))    # step
both("upperarm_{S}", (9.6, 15.6, -4.6, 4.6, 68.6, 70.6), paint_L=(0, -3.5, 0), paint_R=(0, 1.5, 0))    # top
for (sx, sy) in ((12.0, -4.0), (16.0, 0.0), (11.0, 3.6)):
    both("upperarm_{S}", (sx - 0.7, sx + 0.7, sy - 0.7, sy + 0.7, 70.4, 74.0), paint_L=(0, -3.5, 0), paint_R=(0, 1.5, 0),
         rot=(0, 10, 0), name="Pauldron_Spike")
cube("upperarm_L", (13.0, 17.0, -10.6, -7.6, 60.6, 64.6), paint=(0, -3.5, 0), name="Skull_Pauldron")   # two skulls, left
cube("upperarm_L", (17.4, 20.4, -10.2, -7.6, 60.0, 63.6), paint=(0, -3.5, 0), name="Skull_Pauldron")
both("forearm_{S}", (13.0, 21.0, -5.6, 5.0, 36.0, 47.0), paint_L=(0, -5.5, 0), paint_R=(0, 1.5, 0))    # vambrace
both("forearm_{S}", (12.6, 21.4, -6.0, 5.4, 44.6, 46.2), paint_L=(0, -5.5, 0), paint_R=(0, 1.5, 0))
both("forearm_{S}", (12.6, 21.4, -6.0, 5.4, 36.6, 38.2), paint_L=(0, -5.5, 0), paint_R=(0, 1.5, 0))
both("hand_{S}", (13.6, 20.0, -4.8, 4.0, 29.0, 36.0), paint_L=(0, -2.0, 0), paint_R=(0, 0.0, 0))       # gauntlet
both("hand_{S}", (13.2, 20.4, -5.2, 4.4, 29.0, 30.6), paint_L=(0, -2.0, 0), paint_R=(0, 0.0, 0))       # knuckle band

# ---------------------------------------------------------------- cape: three panels widening to the hem
cube("cape_root", (-11.0, 11.0, 8.0, 10.0, 61.0, 64.0))
for s_, k_, b_ in (("M", 1, (-6.0, 6.0, 8.6, 10.0, 44.0, 61.0)), ("M", 2, (-6.0, 6.0, 9.0, 11.0, 24.6, 44.0)),
                   ("M", 3, (-6.0, 6.0, 10.0, 12.0, 4.0, 24.6)), ("L", 1, (5.0, 14.0, 8.6, 10.0, 44.0, 60.0)),
                   ("L", 2, (5.0, 18.0, 9.0, 11.0, 24.6, 44.0)), ("L", 3, (5.0, 22.0, 10.0, 12.0, 6.0, 24.6))):
    if s_ == "M":
        cube(f"cape_M{k_}", b_, paint=(0, 3.0 * k_, 0))
    else:
        both("cape_{S}" + str(k_), b_, paint_L=(0, 3.0 * k_, 0), paint_R=(0, 3.0 * k_, 0))

# ragged hem: strips of different lengths hanging from the bottom of each lower panel
for k_, (x0_, x1_, ln) in enumerate(((-6.0, -3.6, 4.0), (-3.6, -1.0, 2.2), (-1.0, 1.6, 4.6), (1.6, 4.0, 1.6), (4.0, 6.0, 3.4))):
    cube("cape_M3", (x0_, x1_, 10.2, 11.8, 4.0 - ln, 4.0), paint=(0, 9.0, 0), name="Cape_Rag")
for k_, (x0_, x1_, ln) in enumerate(((5.0, 8.4, 3.0), (8.4, 11.6, 5.0), (11.6, 15.0, 2.0), (15.0, 18.4, 4.4), (18.4, 22.0, 2.6))):
    both("cape_{S}3", (x0_, x1_, 10.2, 11.8, 6.0 - ln, 6.0), paint_L=(0, 9.0, 0), paint_R=(0, 9.0, 0), name="Cape_Rag")

# ---------------------------------------------------------------- the greatsword: grip at the bone head, blade along -Y
# (the model's blade sits 3.2 px further +X than its centred copy here: paint offset)
GX, GZ = GRIP[0], GRIP[2]
SW_P = (3.2, 0, 0)


def sw_(y0, y1, half_w, z0, z1, name):
    cube("sword", (GX - half_w, GX + half_w, y0, y1, z0, z1), paint=SW_P, name=name)


sw_(-1.0, 8.0, 1.5, GZ - 1.5, GZ + 1.5, "Sword_Grip")
sw_(8.0, 10.6, 2.6, GZ - 2.2, GZ + 2.2, "Sword_Pommel")
sw_(-4.0, -1.0, 10.0, GZ - 3.0, GZ + 3.0, "Sword_Guard")
sw_(-4.4, -0.6, 2.4, GZ - 3.6, GZ + 3.6, "Sword_Gem")
sw_(-38.0, -4.0, 9.0, GZ - 1.6, GZ + 1.6, "Sword_Blade")
sw_(-42.0, -38.0, 6.0, GZ - 1.5, GZ + 1.5, "Sword_Blade")
sw_(-46.0, -42.0, 4.0, GZ - 1.4, GZ + 1.4, "Sword_Blade")
sw_(-50.0, -46.0, 2.0, GZ - 1.2, GZ + 1.2, "Sword_Tip")
for k_ in range(6):                                                            # jagged crystal teeth along both edges
    yk = -8.0 - 5.6 * k_
    for sgn in (-1, 1):
        cube("sword", (GX + sgn * 9.0 - 1.0, GX + sgn * 9.0 + 1.0, yk - 1.6, yk + 1.6, GZ - 1.2, GZ + 1.2), rot=(0, 0, 45),
             paint=SW_P, name="Sword_Tooth")
SWORD_LEN = 50.0 - 1.0
GRIP_L_S = -5.0

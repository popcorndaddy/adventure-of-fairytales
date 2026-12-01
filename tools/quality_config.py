"""Writes Quality Equipment's QualityList: stronger qualities, plus a hidden durability marker
(a tiny Luck modifier: value = durability percent x 1e-6, e.g. -50% -> -0.00005) that kubejs/server_scripts/balance/quality_durability.js reads.
Usage: python3 quality_config.py <overrides/config/quality_equipment.toml>"""
import json, re, sys
P = sys.argv[1]
U = {  # the mod's own modifier ids, kept so existing items keep working
 'dig': '5e86f314-00dd-4b50-97dd-7cc5d2fdd360', 'aspd': '3d9461b2-3aed-4732-8760-4ebc2ea56a05',
 'dmg': 'c1127ef0-9c11-48e0-98da-faa1fcc010b3', 'reach': 'bdb8f2c3-dd0a-44cb-b82e-cbcbbea0171d',
 'proj': '5e86f314-00dd-4b50-97dd-7cc5d2fdd360'}
DUR = [-50, -40, -30, -20, -15, -10, 10, 15, 20, 30, 50, -25]   # new values go at the end so old markers keep their ids
def dur_uuid(p): return 'fa17d000-0000-4000-8000-%012d' % (DUR.index(p) + 1)
A = {'dig': 'quality_equipment:dig_speed', 'aspd': 'minecraft:generic.attack_speed', 'dmg': 'minecraft:generic.attack_damage',
     'reach': 'forge:entity_reach', 'proj': 'quality_equipment:projectile_damage', 'armor': 'minecraft:generic.armor',
     'tough': 'minecraft:generic.armor_toughness', 'speed': 'minecraft:generic.movement_speed', 'kb': 'minecraft:generic.knockback_resistance',
     'luck': 'minecraft:generic.luck', 'step': 'forge:step_height_addition', 'jump': 'quality_equipment:jump_height'}
OP = {'dig': 'multiply_base', 'proj': 'multiply_base', 'aspd': 'multiply_total', 'dmg': 'multiply_total', 'speed': 'multiply_total'}
n = [0]
def uid():  # fresh, stable ids for armor/shield modifiers
    n[0] += 1; return 'fa17e000-0000-4000-8000-%012d' % n[0]
def q(name, typ, durability=0, **mods):
    ms = []
    for k, v in mods.items():
        ms.append({'uuid': U[k] if typ in ('tool', 'bow') and k in U else uid(), 'attribute': A[k],
                   'operation': OP.get(k, 'addition'), 'value': v})
    if durability: ms.append({'uuid': dur_uuid(durability), 'attribute': A['luck'], 'operation': 'addition', 'value': durability * 1e-6})
    return f'quality_equipment.quality.{name}=' + json.dumps({'type': typ, 'modifiers': ms}, separators=(',', ':'))
L = [
 # ---- tools and melee weapons: worst to best
 q('worthless', 'tool', -25, dig=-0.15, aspd=-0.1, dmg=-0.15, reach=-0.5),
 q('broken', 'tool', -20, dmg=-0.15),
 q('rusted', 'tool', -15, dig=-0.1, dmg=-0.1),
 q('chipped', 'tool', -10, aspd=-0.05, dmg=-0.05),
 q('clumsy', 'tool', 0, dig=-0.1, aspd=-0.1),
 q('bulky', 'tool', 20, dig=-0.25, aspd=-0.2),          # slow, but built to last
 q('short', 'tool', 0, reach=-0.5),
 q('pokey', 'tool', 0, dig=-0.15, dmg=0.1),
 q('thin', 'tool', 0, aspd=0.2, dmg=-0.05),
 q('broad', 'tool', 10, dig=-0.1, aspd=-0.1, dmg=0.2),
 q('long', 'tool', 0, reach=1),
 q('vicious', 'tool', 0, dmg=0.25, reach=-0.5),
 q('sharp', 'tool', 10, dmg=0.15),
 q('keen', 'tool', 15, aspd=0.15, dmg=0.15),
 q('graceful', 'tool', 20, dig=0.3, aspd=0.2),
 q('sweeping', 'tool', 15, aspd=0.25, reach=1),
 q('legendary', 'tool', 50, dig=0.25, aspd=0.15, dmg=0.3, reach=1),
 # ---- bows and crossbows
 q('cracked', 'bow', -20, proj=-0.15),
 q('clumsy', 'bow', 0, proj=-0.1),
 q('light', 'bow', 10, proj=0.1),
 q('powerful', 'bow', 20, proj=0.2),
 q('legendary', 'bow', 50, proj=0.35),
 # ---- armor (every piece)
 q('crumbling', 'armor', -25, tough=-0.5, armor=-1),
 q('dented', 'armor', -15, armor=-1),
 q('cumbersome', 'armor', 0, dig=-0.1, aspd=-0.1),
 q('heavy', 'armor', 30, speed=-0.1, armor=0.5),
 q('thick', 'armor', 20, speed=-0.05, armor=1),
 q('protective', 'armor', 10, armor=1),
 q('tough', 'armor', 20, tough=1.5),
 # ---- piece-specific armor
 q('lucky', 'helmet', 10, luck=1),
 q('solid', 'chestplate', 20, kb=0.1, armor=0.5),
 q('springy', 'leggings', 10, jump=0.5),
 q('tall', 'boots', 10, step=0.5),
 q('speedy', 'boots', 0, speed=0.12),
 q('masterful', 'helmet', 50, tough=1.5, armor=1, luck=1),
 q('masterful', 'chestplate', 50, tough=1.5, armor=1, kb=0.1),
 q('masterful', 'leggings', 50, tough=1.5, armor=1, jump=0.5),
 q('masterful', 'boots', 50, tough=1.5, armor=1, step=0.5, speed=0.1),
 # ---- shields
 q('heavy', 'shield', 30, speed=-0.1),
 q('thick', 'shield', 20, speed=-0.05, armor=1),
 q('solid', 'shield', 20, kb=0.1),
]
s = open(P).read()
over = ['minecraft:bow,minecraft:string', 'minecraft:crossbow,minecraft:iron_ingot']   # the mod's defaults: gear rerolls with its repair material
s, k2 = re.subn(r'^\tOverrides = .*$', lambda m: '\tOverrides = ' + json.dumps(over), s, flags=re.M)
assert k2 == 1
line = '\tQualityList = ' + json.dumps(L) 
s2, k = re.subn(r'^\tQualityList = .*$', lambda m: line, s, flags=re.M)
assert k == 1
open(P, 'w').write(s2)
print(len(L), 'qualities;', 'durability markers:', {p: dur_uuid(p) for p in DUR})

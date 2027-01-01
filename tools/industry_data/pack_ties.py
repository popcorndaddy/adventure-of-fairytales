"""The pack's own ties (cross-mod map, approved 29 Dec): a few of Storage and Industry's recipes ask for another mod's item where it fits.
Starts from the mod's recipes and writes the changed ones to overrides/kubejs/data/aof_industry/recipes, which the game reads in their
place; the mod itself is untouched, so it still works alone. Run again after changing any of these recipes. python3 pack_ties.py"""
import json, sys
from pathlib import Path
R=Path(__file__).resolve().parents[2]; SRC=R/'industry-mod/res/data/aof_industry/recipes'; OUT=R/'overrides/kubejs/data/aof_industry/recipes'
I=lambda x:{'tag':x[1:]} if x.startswith('#') else {'item':x}
def key(name,**k):
    """Shaped recipes: another item under one of the grid's letters, or 'grid' for a new one."""
    d=json.loads((SRC/(name+'.json')).read_text(encoding='utf8')); g=k.pop('grid',None)
    if g: d['pattern']=g
    d['key'].update({a:I(v) for a,v in k.items()}); used=set(''.join(d['pattern'])); d['key']={a:v for a,v in d['key'].items() if a in used}; assert used-{' '}==set(d['key']),name; write(name,d)
def ritual(name,put,at=None):
    """Rituals: one more thing on a pedestal, or in place of the one at a number."""
    d=json.loads((SRC/f'rune_ritual/{name}.json').read_text(encoding='utf8')); p=d['pedestals']
    if at is None: p.append(I(put))
    else: p[at]=I(put)
    write('rune_ritual/'+name,d)
def write(name,d): f=OUT/(name+'.json'); f.parent.mkdir(parents=True,exist_ok=True); f.write_text(json.dumps(d,indent=2)+'\n',encoding='utf8')
key('mechanical_press',I='create:andesite_alloy'); key('crusher',B='create:andesite_alloy')
key('alloy_crucible',B='tconstruct:seared_bricks')
for m in ('hearth_smelter','mechanical_press'):
    key('moonsilver_'+m,S='#forge:ingots/ironwood'); key('cinderite_'+m,G='#forge:ingots/brass',D='#forge:ingots/cobalt')
    key('void_'+m,grid=['PSP','GCG','PSP'],G='aether:enchanted_gravitite')
key('rune_table',grid=['BRB','DSD','D D'],S='ars_nouveau:source_gem')
key('core_pylon',grid=['BAB','DRD','DDD'],A='irons_spellbooks:arcane_essence')
ritual('blank_sigil','irons_spellbooks:arcane_essence'); ritual('runesteel_ingot','mysticalagriculture:prosperity_shard',3); ritual('gathering_sigil','alexscaves:scarlet_neodymium_ingot',0)
ritual('mending_sigil','forbidden_arcanus:arcane_crystal_dust',3); ritual('radiant_gem','deeperdarker:heart_of_the_deep',0)
print(len(list(OUT.rglob('*.json'))),'recipes')

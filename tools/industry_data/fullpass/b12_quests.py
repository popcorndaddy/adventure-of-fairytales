"""Batch 12: the hidden advancements the questbook watches, for quests any one of several things completes."""
from lib import *
def have(n,*items): dump(D/f'advancements/quests/{n}.json',{'criteria':{'have':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[ID+i for i in items]}]}}}})
have('bin',*[f'{w}_bin_{n}' for w in ('oak','spruce','dark_oak') for n in (1,2,4)]); have('turning','hand_crank','water_wheel'); have('shaft','wooden_shaft','iron_shaft')
have('iron_tier','iron_hearth_smelter','iron_mechanical_press'); have('farm_machine','harvester','tree_feller','rancher')
dump(D/'advancements/quests/core_awake.json',{'criteria':{'awake':{'trigger':'minecraft:impossible'}}})

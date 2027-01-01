"""Batch 9, part 2: Telescope, Wall Clock, Tool Rack, Rain Barrel, Sky Lanterns and Snow Globes."""
from lib import *
import importlib; d9=importlib.import_module('b09a_decor')
MC={f'mc_{m}_{k}':n%m for m in d9.METALS for k,n,_ in d9.PAT}                    # metal textures batch 9a already put in
def used(d):
    """Only the textures a model uses (the drawing scripts hand every model the whole list)."""
    u={f['texture'][1:] for e in d['elements'] for f in e['faces'].values()}; d['textures']={k:v for k,v in d['textures'].items() if k in u}
    d['textures'].setdefault('particle',next(iter(d['textures'].values()))); return d
def piece(src,dst,keep=None,names={},edit=None,cutout='cutout'):
    """A drawn model, or some of its boxes (by number)."""
    d=used(load(ART/f'v2/models/block/{src}.json'))
    if keep is not None: d['elements']=[e for i,e in enumerate(d['elements']) if i in keep]; d=used(d)
    if edit: edit(d)
    for k,v in d['textures'].items():
        if v.startswith('v2:'): d['textures'][k]=tex(v,{**MC,**names}.get(v[3:],v[3:]))
    dump(A/f'models/block/{dst}.json',{'parent':'minecraft:block/block',**({'render_type':'minecraft:'+cutout} if cutout else {}),**d})
GUI={'gui':{'rotation':[30,225,0],'translation':[0,0,0],'scale':[.625,.625,.625]}}
def main():
    # ---- Telescope
    model('telescope2','telescope',{'telescope2':'telescope'}); facing('telescope'); drops('telescope'); pick('telescope'); name('telescope','Telescope'); shaped('telescope',['GYG','.S.','S.S'],{'G':'#forge:ingots/gold','Y':'minecraft:spyglass','S':'#forge:rods/wooden'})
    cons={'hammer':'The Hammer','crown':'The Crown','bee':'The Bee','lantern':'The Lantern','key':'The Key','hare':'The Hare','dragon':'The Dragon','sword':'The Sword'}
    langs({**{f'constellation.aof_industry.{k}':v for k,v in cons.items()},'block.aof_industry.telescope.no_sky':'There are no stars to see here','block.aof_industry.telescope.covered':"The Telescope can't see the sky from here",'block.aof_industry.telescope.clouds':'The sky is clouded over','block.aof_industry.telescope.day':'Wait for nightfall to see the stars','block.aof_industry.telescope.help':'Drag to look around, scroll to look closer',
      'jei.aof_industry.info.telescope':'Look through it at night, under open sky, to see constellations and shooting stars.'})
    # ---- Wall Clock: the body, and its hands, disc and pendulum apart
    piece('wall_clock','wall_clock',[0,1,2,3,4,5,6,9]); piece('wall_clock_game','wall_clock_game',[0,1,2,3,4,5])
    piece('wall_clock','wall_clock_hour',[7]); piece('wall_clock','wall_clock_pendulum',[10,11]); piece('wall_clock_game','wall_clock_disc',[6])
    def up(d): d['elements'][0].pop('rotation')
    piece('wall_clock','wall_clock_minute',[8],edit=up)
    piece('wall_clock','wall_clock_item')
    state('wall_clock',{'variants':{f'facing={s},game={g}':rot(ID+'block/wall_clock'+('_game' if g=='true' else ''),y) for s,y in YR.items() for g in ('true','false')}})
    dump(A/'models/item/wall_clock.json',{'parent':ID+'block/wall_clock_item','display':{'gui':{'rotation':[0,180,0],'translation':[0,0,0],'scale':[1,1,1]},'fixed':{'rotation':[0,180,0],'translation':[0,0,-6]},'ground':{'translation':[0,2,0],'scale':[.5,.5,.5]},'firstperson_righthand':{'rotation':[0,200,0],'translation':[0,3,0],'scale':[.45,.45,.45]},'thirdperson_righthand':{'rotation':[75,200,0],'translation':[0,2.5,0],'scale':[.4,.4,.4]}}})
    drops('wall_clock'); axe('wall_clock'); name('wall_clock','Wall Clock'); shaped('wall_clock',['.P.','PCP','.P.'],{'P':'minecraft:dark_oak_planks','C':'minecraft:clock'})
    langs({'block.aof_industry.wall_clock.real':'Showing the time where you are','block.aof_industry.wall_clock.game':'Showing the time in the game','jei.aof_industry.info.wall_clock':'Shows the real time or the time in the game. Right-click to switch.'})
    # ---- Tool Rack: cut in two down the middle, the tools left to whoever hangs them
    full=used(load(ART/'v2/models/block/tool_rack.json')); tools={'sword','pick','axe','shovel'}
    E=[e for e in full['elements'] if not any(f['texture'][1:] in tools for f in e['faces'].values())]
    def half(lo,hi):
        out=[]
        for e in E:
            a,b=max(e['from'][0],lo),min(e['to'][0],hi)
            if b-a<.05: continue
            if (a,b)!=(e['from'][0],e['to'][0]) and 'rotation' in e: continue
            e=json.loads(json.dumps(e)); cut=(a>e['from'][0],b<e['to'][0]); e['from'][0]=a; e['to'][0]=b
            for side,c in (('west',cut[0]),('east',cut[1])):
                if c: e['faces'].pop(side,None)
            for f in e['faces'].values(): f.pop('uv',None)
            for k in ('from','to'): e[k][0]-=max(0,lo)
            if 'rotation' in e: e['rotation']['origin'][0]-=max(0,lo)
            out.append(wrap(e))
        return out
    def wrap(e):
        """Without a uv a face takes its place in the block; past the block's edge it has to be told."""
        for s,f in e['faces'].items():
            x0,y0,z0=e['from']; x1,y1,z1=e['to']; u={'north':(16-x1,16-y1,16-x0,16-y0),'south':(x0,16-y1,x1,16-y0),'east':(16-z1,16-y1,16-z0,16-y0),'west':(z0,16-y1,z1,16-y0),'up':(x0,z0,x1,z1),'down':(x0,16-z1,x1,16-z0)}[s]
            o=[0,0]
            for i in (0,1):
                while u[i]+o[i]<-1e-6: o[i]+=16
                while u[i+2]+o[i]>16+1e-6 and u[i]+o[i]>=1: o[i]-=1
            f['uv']=[max(0,min(16,round(u[0]+o[0],3))),max(0,min(16,round(u[1]+o[1],3))),max(0,min(16,round(u[2]+o[0],3))),max(0,min(16,round(u[3]+o[1],3)))]
        return e
    for n,lo,hi in (('left',-16,16),('right',16,48)):
        d=used({'textures':dict(full['textures']),'elements':half(lo,hi)})
        for k,v in d['textures'].items():
            if v.startswith('v2:'): d['textures'][k]=tex(v,MC.get(v[3:],v[3:]))
        dump(A/f'models/block/tool_rack_{n}.json',{'parent':'minecraft:block/block','render_type':'minecraft:cutout',**d})
    state('tool_rack',{'variants':{f'facing={s},other={o}':rot(ID+'block/tool_rack_'+h,y) for s,y in YR.items() for o,h in (('false','left'),('true','right'))}})
    d9.wide('tool_rack',[('tool_rack_left',0),('tool_rack_right',16)],{'gui':{'rotation':[0,180,0],'scale':[.5,.5,.5]},'fixed':{'rotation':[0,180,0],'translation':[0,0,-3],'scale':[.5,.5,.5]},'ground':{'translation':[0,2,0],'scale':[.25,.25,.25]},'thirdperson_righthand':{'rotation':[75,200,0],'translation':[0,2.5,0],'scale':[.25,.25,.25]},'firstperson_righthand':{'rotation':[0,200,0],'translation':[0,3,0],'scale':[.28,.28,.28]}})
    d9.half_drop('tool_rack'); axe('tool_rack'); name('tool_rack','Tool Rack'); shaped('tool_rack',['PPP','N.N'],{'P':'minecraft:spruce_planks','N':'#forge:nuggets/iron'})
    langs({'jei.aof_industry.info.tool_rack':'Hangs four tools on a wall, from any mod. Right-click with a tool to hang it, and with an empty hand to take it back.'})
    # ---- Rain Barrel: the water's height is the only thing that changes
    piece('rain_barrel','rain_barrel',[i for i in range(18) if i!=5])
    water=load(ART/'v2/models/block/rain_barrel.json')['elements'][5]; tex('v2:rain_water','rain_water')
    for n,y in ((1,4.5),(2,7.5),(3,10.5),(4,13)):
        e=json.loads(json.dumps(water)); e['from'][1]=e['to'][1]=y; e['faces']={'up':{**e['faces']['up'],'texture':'#w'}}
        dump(A/f'models/block/rain_barrel_water{n}.json',{'render_type':'minecraft:translucent','textures':{'w':ID+'block/rain_water','particle':ID+'block/rain_water'},'elements':[e]})
    state('rain_barrel',{'multipart':[{'when':{'facing':s},'apply':rot(ID+'block/rain_barrel',y)} for s,y in YR.items()]+[{'when':{'full':str(n)},'apply':{'model':ID+f'block/rain_barrel_water{n}'}} for n in (1,2,3,4)]}); blockitem('rain_barrel')
    drops('rain_barrel'); axe('rain_barrel'); name('rain_barrel','Rain Barrel'); shaped('rain_barrel',['B','C'],{'B':'#forge:barrels/wooden','C':'#forge:ingots/copper'})
    langs({'jei.aof_industry.info.rain_barrel':'Fills with rain while it\'s open to the sky. Fill buckets and bottles from its tap, or drain it with a Fluid Pipe. Holds 4 buckets.'})
    # ---- Sky Lanterns
    DYE=['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']
    for c in DYE: tex('v2:sky_lantern_'+c,'sky_lantern_'+c)
    for b,k,N in (('small_sky_lantern','s','Small Sky Lantern'),('sky_lantern','m','Sky Lantern'),('large_sky_lantern','l','Large Sky Lantern')):
        d=used(load(ART/f'v2/models/block/sky_lantern_white_{k}.json')); d['textures']['p']='#paper' if False else ID+'block/sky_lantern_white'
        for t,v in d['textures'].items():
            if v.startswith('v2:sky'): d['textures'][t]=ID+'block/sky_lantern_white'
            elif v.startswith('v2:'): d['textures'][t]=tex(v,v[3:])
        d['textures']['particle']=ID+'block/sky_lantern_white'
        dump(A/f'models/block/{b}.json',{'parent':'minecraft:block/block','render_type':'minecraft:cutout',**d})
        for c in DYE[1:]: dump(A/f'models/block/{b}_{c}.json',{'parent':ID+'block/'+b,'textures':{'p':ID+'block/sky_lantern_'+c,'particle':ID+'block/sky_lantern_'+c}})
        mm=lambda c:ID+'block/'+b+('' if c=='white' else '_'+c)
        state(b,{'variants':{f'color={c}':{'model':mm(c)} for c in DYE}})
        sc={'s':.95,'m':.8,'l':.7}[k]
        dump(A/f'models/item/{b}.json',{'parent':ID+'block/'+b,'display':{'gui':{'rotation':[30,225,0],'translation':[0,-.5,0],'scale':[sc]*3}},'overrides':[{'predicate':{'aof_industry:color':i/16},'model':mm(c)+'_item' if False else ID+f'item/{b}_{c}'} for i,c in enumerate(DYE) if i]})
        for c in DYE[1:]: dump(A/f'models/item/{b}_{c}.json',{'parent':mm(c),'display':{'gui':{'rotation':[30,225,0],'translation':[0,-.5,0],'scale':[sc]*3}}})
        white=[{'condition':'minecraft:block_state_property','block':ID+b,'properties':{'color':'white'}}]
        dump(D/f'loot_tables/blocks/{b}.json',{'type':'minecraft:block','pools':[{'rolls':1,'conditions':[{'condition':'minecraft:survives_explosion'}],'entries':[{'type':'minecraft:alternatives','children':[{'type':'minecraft:item','name':ID+b,'conditions':white},{'type':'minecraft:item','name':ID+b,'functions':[{'function':'minecraft:copy_state','block':ID+b,'properties':['color']}]}]}]}]})
        name(b,N); tag('aof_industry/items/sky_lanterns',b)
    for b,p in (('small_sky_lantern',['.P.','PLP']),('sky_lantern',['PPP','PLP']),('large_sky_lantern',['PPP','P.P','PLP'])): shaped(b,p,{'P':'minecraft:paper','L':'minecraft:lantern'})
    dump(D/'recipes/sky_lantern_dye.json',{'type':ID+'sky_lantern_dye','category':'misc'})
    langs({'jei.aof_industry.info.sky_lantern':'Three sizes, any dye colour. Dye one in a crafting grid, or right-click a placed one with a dye. It hangs in the air and needs nothing to hold it up.'})
    # ---- Snow Globes
    GL={'plains':('Plains','minecraft:wheat'),'taiga':('Snowy Taiga','minecraft:snow_block'),'desert':('Desert','#minecraft:sand'),'jungle':('Jungle','minecraft:cocoa_beans'),'cherry_grove':('Cherry Grove','minecraft:cherry_sapling'),'badlands':('Badlands','minecraft:red_sand'),'swamp':('Swamp','minecraft:lily_pad'),
        'mushroom_fields':('Mushroom Fields','minecraft:red_mushroom'),'ocean':('Ocean','minecraft:prismarine_shard'),'deep_dark':('Deep Dark','minecraft:sculk'),'nether':('Nether','minecraft:netherrack'),'end':('End','minecraft:end_stone'),
        'twilight':('Twilight Forest','twilightforest:firefly','twilightforest'),'aether':('Aether','aether:holystone','aether'),'alexs_caves':('Magnetic Caves','alexscaves:galena','alexscaves'),'bumblezone':('Bumblezone','the_bumblezone:porous_honeycomb_block','the_bumblezone'),'otherside':('Otherside','deeperdarker:gloomslate','deeperdarker')}
    GL['desert']=('Desert','minecraft:sand')
    for k,(N,it,*mod) in GL.items():
        b='snow_globe_'+k; piece(b,b,cutout='translucent'); facing(b); dump(A/f'models/item/{b}.json',{'parent':ID+'block/'+b,'display':{'gui':{'rotation':[20,205,0],'translation':[0,-.25,0],'scale':[.85,.85,.85]},'fixed':{'rotation':[0,180,0],'scale':[.6,.6,.6]},'ground':{'translation':[0,2,0],'scale':[.35,.35,.35]},'firstperson_righthand':{'rotation':[0,200,0],'translation':[0,2.5,0],'scale':[.4,.4,.4]},'thirdperson_righthand':{'rotation':[60,200,0],'translation':[0,2.5,1],'scale':[.35,.35,.35]}}})
        drops(b); name(b,N+' Snow Globe'); tag('aof_industry/items/snow_globes',b)
        shaped(b,['.G.','GXG','WWW'],{'G':'#forge:glass/colorless','X':it,'W':'minecraft:dark_oak_planks'},cond=[{'type':'forge:mod_loaded','modid':mod[0]}] if mod else None)
    langs({'jei.aof_industry.info.snow_globe':'A set to collect, one for each place, made with something from it. Right-click to shake it.'})
if __name__=='__main__': main()

"""Batch 9, part 1: the Metal Cutter and everything it cuts, framed glass, lamps, and Resonant Slate."""
from lib import *
METALS={'iron':'Iron','copper':'Copper','gold':'Gold','emberbrass':'Emberbrass','moonsilver':'Moonsilver','steel':'Steel','runesteel':'Runesteel'}
PAT=(('plating','%s_plating','%s Plating'),('riveted','riveted_%s','Riveted %s'),('cut','cut_%s','Cut %s'),('check','%s_checker_plate','%s Checker Plate'),('tiles','%s_tiles','%s Tiles'),('pillar','%s_pillar','%s Pillar'))
def cube(b,t,**k): dump(A/f'models/block/{b}.json',{'parent':'minecraft:block/cube_all','textures':{'all':ID+'block/'+t},**k})
def done(b,n,tool='pickaxe'): drops(b); name(b,n); tag('minecraft/blocks/mineable/'+tool,b)
def column(b,side,end):
    dump(A/f'models/block/{b}.json',{'parent':'minecraft:block/cube_column','textures':{'side':ID+'block/'+side,'end':ID+'block/'+end}}); m=ID+'block/'+b
    state(b,{'variants':{'axis=y':rot(m),'axis=z':rot(m,x=90),'axis=x':rot(m,90,90)}}); blockitem(b)
def cuts(res,src,n,sub): dump(D/f'recipes/metal_cutting/{sub}.json',{'type':ID+'metal_cutting','ingredient':ing(src),'result':full(res),'count':n})
def patterns(m,N,art,block,ingot,cond=None,skip=()):
    """The six patterns of one metal: 8 from its block, one from an ingot, and any into any other."""
    made=[]
    for k,i,t in PAT:
        b=i%m
        if k in skip: made.append(skip[k]); continue
        made.append(ID+b); tex(f'v2:{art}_{k}',b)
        if k=='pillar': tex(f'v2:{art}_pillar_top' if texsrc(f'v2:{art}_pillar_top').exists() else f'v2:{art}_ptop',b+'_top'); column(b,b,b+'_top')
        else: cube(b,b); simple(b)
        done(b,t%N)
    tag(f'aof_industry/items/metal_decor/{m}',*(made if not cond else [{'id':x,'required':False} for x in made]))
    for b in made:
        s=b.split(':')[1]
        for src,n,w in ((block,8,'block'),(ingot,1,'ingot'),(f'#{ID}metal_decor/{m}',1,'decor')):
            o={'type':ID+'metal_cutting','ingredient':ing(src),'result':b,'count':n}
            dump(D/f'recipes/metal_cutting/{s}_from_{w}.json',{'type':o.pop('type'),**({'conditions':cond} if cond else {}),**o})
def main():
    for m,N in METALS.items():
        patterns(m,N,'mc_'+m,f'#forge:storage_blocks/{m}',f'#forge:ingots/{m}',skip={'cut':'minecraft:cut_copper'} if m=='copper' else {})
    src=lambda m:((f'#forge:storage_blocks/{m}',16,'block'),(f'#forge:ingots/{m}',2,'ingot'),(f'#{ID}metal_decor/{m}',2,'decor'))
    def made(b,m,half=1):
        for s,n,w in src(m): dump(D/f'recipes/metal_cutting/{b}_from_{w}.json',{'type':ID+'metal_cutting','ingredient':ing(s),'result':ID+b,'count':max(1,n//half)})
    for m,N in METALS.items():
        if m=='runesteel': continue
        b=m+'_grate'; tex(f'v2:mc_{m}_grate',b); cube(b,b,render_type='minecraft:cutout'); state(b,{'variants':{'':{'model':ID+'block/'+b}}}); blockitem(b); done(b,N+' Grate'); made(b,m)
        # framed glass: each face is its pane, four edges and four corners, and an edge goes where the glass goes on
        b=m+'_framed_glass'; tex(f'v2:mc_{m}_framed_glass',b); glass(b); drops_silk(b); name(b,f'{N} Framed Glass'); tag('forge/blocks/glass',b); tag('forge/items/glass',b); tag('minecraft/blocks/impermeable',b); pick(b)
        shaped(b,['GGG','GMG','GGG'],{'G':'#forge:glass/colorless','M':f'#forge:ingots/{m}'},n=8)
    for m in ('iron','copper','emberbrass','moonsilver'):
        b=m+'_lamp'; tex(f'v2:mc_{m}_lamp',b); tex(f'v2:mc_{m}_lamp_on',b+'_on'); cube(b,b); cube(b+'_on',b+'_on'); state(b,{'variants':{'lit=false':rot(ID+'block/'+b),'lit=true':rot(ID+'block/'+b+'_on')}}); blockitem(b); done(b,METALS[m]+' Lamp')
        shaped(b,['.N.','RGR','.N.'],{'N':f'#forge:nuggets/{m}' if m!='copper' else '#forge:ingots/copper','R':'#forge:dusts/redstone','G':'#forge:dusts/glowstone'},n=2)
    for m in ('iron','copper'):
        N=METALS[m]; names={f'mc_{m}_grate':m+'_grate',f'mc_{m}_beam':m+'_beam',f'mc_{m}_post':m+'_beam'}
        beam={'v2:mc_copper_beam':'v2:mc_copper_plating'} if not (ART/'v2/tex/mc_copper_beam.png').exists() and m=='copper' else {}
        for k in ('catwalk','railing','catwalk_stairs'): model(f'{k}_{m}',f'{m}_{k}',names if not beam else {**names,'mc_copper_plating':'copper_plating'},swap=beam,cutout=True)
        # a railing standing on a catwalk, two up; and the same model turned for each edge
        d=load(A/f'models/block/{m}_railing.json')
        for e in d['elements']: e['from'][1]+=2; e['to'][1]+=2
        dump(A/f'models/block/{m}_catwalk_railing.json',d)
        for b,own,r in ((m+'_catwalk',m+'_catwalk',m+'_catwalk_railing'),(m+'_railing',None,m+'_railing')):
            state(b,{'multipart':([{'apply':{'model':ID+'block/'+own}}] if own else [])+[{'when':{s:'true'},'apply':rot(ID+'block/'+r,y)} for s,y in YR.items()]}); blockitem(b)
        m3=ID+f'block/{m}_catwalk_stairs'; state(m+'_catwalk_stairs',{'variants':{f'facing={s}':rot(m3,y) for s,y in YR.items()}}); blockitem(m+'_catwalk_stairs')
        for k,n,h in (('catwalk','Catwalk',1),('railing','Railing',1),('catwalk_stairs','Catwalk Stairs',2)): b=f'{m}_{k}'; done(b,f'{N} {n}'); made(b,m,h)
        # what stands on a catwalk comes off with it
        dump(D/f'loot_tables/blocks/{m}_catwalk.json',{'type':'minecraft:block','pools':[pool1(m+'_catwalk')]+[pool1(m+'_railing',{s:'true'},m+'_catwalk') for s in YR]})
        dump(D/f'loot_tables/blocks/{m}_railing.json',{'type':'minecraft:block','pools':[pool1(m+'_railing',{s:'true'},m+'_railing') for s in YR]})
    # ---- the Metal Cutter
    for h in ('left','right'): model('metal_cutter_'+h,'metal_cutter_'+h,{'mc_steel_plating':'steel_plating','mcb_slot':'metal_cutter_slot','mc_emberbrass_plating':'emberbrass_plating','mc_steel_pillar':'steel_pillar','mc_iron_plating':'iron_plating','mc_copper_plating':'copper_plating','mcb_blade':'metal_cutter_blade','mc_steel_riveted':'riveted_steel','mc_steel_check':'steel_checker_plate'},cutout=True)
    state('metal_cutter',{'variants':{f'facing={s},other={o}':rot(ID+'block/metal_cutter_'+h,y) for s,y in YR.items() for o,h in (('false','left'),('true','right'))}})
    wide('metal_cutter',[('metal_cutter_left',0),('metal_cutter_right',16)],{'gui':{'rotation':[28,205,0],'translation':[0,-.5,0],'scale':[.4,.4,.4]},'ground':{'translation':[0,2,0],'scale':[.2,.2,.2]},'fixed':{'scale':[.35,.35,.35]},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2,0],'scale':[.25,.25,.25]},'firstperson_righthand':{'rotation':[0,205,0],'scale':[.27,.27,.27]}})
    half_drop('metal_cutter'); pick('metal_cutter'); name('metal_cutter','Metal Cutter'); shaped('metal_cutter',['.I.','SSS','I.I'],{'I':'#forge:ingots/iron','S':'minecraft:smooth_stone'})
    langs({'jei.aof_industry.metal_cutting':'Metal Cutting','jei.aof_industry.info.metal_cutter':'A stonecutter for metal: plating, riveted, cut, checker plate, tiles and pillar, plus grates, catwalks, railings and catwalk stairs. Takes the blocks and ingots of vanilla\'s metals, ours and other mods\'.',
      'jei.aof_industry.info.railing':'Stands on the edge of the block you aim at. Use it on a catwalk to rail that edge; sneak and right-click the railing with an empty hand to take it off.'})
    # ---- Resonant Slate
    S=('cobbled_resonant_slate','polished_resonant_slate','resonant_slate_bricks','resonant_slate_tiles','chiseled_resonant_slate')
    tex('v2:rslate','resonant_slate'); tex('v2:rslate_top','resonant_slate_top'); column('resonant_slate','resonant_slate','resonant_slate_top'); done('resonant_slate','Resonant Slate')
    for s,a,N in zip(S,('cobbled','polished','bricks','tiles','chiseled'),('Cobbled Resonant Slate','Polished Resonant Slate','Resonant Slate Bricks','Resonant Slate Tiles','Chiseled Resonant Slate')):
        tex('v2:rslate_'+a,s); cube(s,s); simple(s); done(s,N); tag('aof_industry/items/resonant_slate',s)
        if a=='chiseled': continue
        one=s[:-1] if s.endswith('s') else s; O=N[:-1] if N.endswith('s') else N; shapes(s,one,O)
    tag('aof_industry/items/resonant_slate','resonant_slate')
    shaped('resonant_slate',['DDD','DSD','DDD'],{'D':'minecraft:cobbled_deepslate','S':'resonance_shard'},n=8)
    for s in S:
        cut(s,f'#{ID}resonant_slate',sub='stonecutting/')
        if s.startswith('chiseled'): continue
        one=s[:-1] if s.endswith('s') else s
        for k,n in (('stairs',1),('slab',2),('wall',1)): cut(f'{one}_{k}',f'#{ID}resonant_slate',n,sub='stonecutting/')
def pool1(i,props=None,block=None):
    c=[{'condition':'minecraft:survives_explosion'}]
    if props: c.append({'condition':'minecraft:block_state_property','block':ID+block,'properties':props})
    return {'rolls':1,'entries':[{'type':'minecraft:item','name':ID+i}],'conditions':c}
def drops_silk(b): dump(D/f'loot_tables/blocks/{b}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':ID+b}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})      # framed: it comes up whole
def half_drop(b): dump(D/f'loot_tables/blocks/{b}.json',{'type':'minecraft:block','pools':[pool1(b,{'other':'false'},b)]})
def wide(b,halves,display,kind='block'):
    """An item model of both halves side by side, centred."""
    E=[]; T={}
    for h,dx in halves:
        d=load(A/f'models/block/{h}.json'); T.update(d['textures'])
        for e in d['elements']:
            e=json.loads(json.dumps(e))
            for k in ('from','to'): e[k][0]+=dx-8
            if 'rotation' in e: e['rotation']['origin'][0]+=dx-8
            E.append(e)
    for v in display.values(): v.setdefault('rotation',[0,0,0]); v.setdefault('translation',[0,0,0])
    dump(A/f'models/item/{b}.json',{'parent':'minecraft:block/block','render_type':'minecraft:cutout','textures':T,'elements':E,'display':display})
def shapes(s,one,N):
    t=ID+'block/'+s; B=ID+'block/'
    for k,p in (('stairs','stairs'),('stairs_inner','inner_stairs'),('stairs_outer','outer_stairs'),('slab','slab'),('slab_top','slab_top')): dump(A/f'models/block/{one}_{k}.json',{'parent':'minecraft:block/'+p,'textures':{'bottom':t,'top':t,'side':t}})
    for k,p in (('wall_post','template_wall_post'),('wall_side','template_wall_side'),('wall_side_tall','template_wall_side_tall'),('wall_inventory','wall_inventory')): dump(A/f'models/block/{one}_{k}.json',{'parent':'minecraft:block/'+p,'textures':{'wall':t}})
    v=json.loads((Path('/home/claude/testbench/mcassets/assets/minecraft')/'blockstates/stone_brick_stairs.json').read_text().replace('minecraft:block/stone_brick_stairs',B+one+'_stairs')); state(one+'_stairs',v); blockitem(one+'_stairs')
    v=json.loads((Path('/home/claude/testbench/mcassets/assets/minecraft')/'blockstates/stone_brick_wall.json').read_text().replace('minecraft:block/stone_brick_wall',B+one+'_wall')); state(one+'_wall',v); blockitem(one+'_wall',B+one+'_wall_inventory')
    state(one+'_slab',{'variants':{'type=bottom':rot(B+one+'_slab'),'type=top':rot(B+one+'_slab_top'),'type=double':rot(B+s)}}); blockitem(one+'_slab')
    for k,K in (('stairs','Stairs'),('slab','Slab'),('wall','Wall')): done(f'{one}_{k}',f'{N} {K}'); tag(f'minecraft/blocks/{k if k=="stairs" else k+"s"}',f'{one}_{k}'); tag(f'minecraft/items/{k if k=="stairs" else k+"s"}',f'{one}_{k}')
    dump(D/f'loot_tables/blocks/{one}_slab.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'{ID}{one}_slab','functions':[{'function':'minecraft:set_count','count':2,'add':False,'conditions':[{'condition':'minecraft:block_state_property','block':f'{ID}{one}_slab','properties':{'type':'double'}}]},{'function':'minecraft:explosion_decay'}]}]}]})
# a north face split into pane, edges (up, down, and its two sides) and corners; turned for the other five faces
def glass(b):
    t=ID+'block/'+b
    def part(n,x0,y0,x1,y1):
        """Region of the north face; its u runs against x."""
        dump(A/f'models/block/{b}_{n}.json',{'render_type':'minecraft:cutout','textures':{'a':t,'particle':t},'elements':[{'from':[x0,y0,0],'to':[x1,y1,16],'faces':{'north':{'uv':[16-x1,16-y1,16-x0,16-y0],'texture':'#a','cullface':'north'}}}]}); return ID+f'block/{b}_{n}'
    def strip(n,x0,y0,x1,y1): return part(n,x0,y0,x1,y1)
    # where the frame is left out the glass goes on: the pane's own clear part is see-through anyway
    P={'pane':strip('pane',2,2,14,14),'u':strip('up',2,14,14,16),'d':strip('down',2,0,14,2),'e':strip('east',14,2,16,14),'w':strip('west',0,2,2,14),'ue':strip('up_east',14,14,16,16),'uw':strip('up_west',0,14,2,16),'de':strip('down_east',14,0,16,2),'dw':strip('down_west',0,0,2,2)}
    V={'north':(0,0,-1),'south':(0,0,1),'east':(1,0,0),'west':(-1,0,0),'up':(0,1,0),'down':(0,-1,0)}; back={v:k for k,v in V.items()}
    def turn(v,x,y):
        a,bb,c=v
        for _ in range(x//90): a,bb,c=a,c,-bb                    # as a blockstate's x turn takes north to down
        for _ in range(y//90): a,bb,c=-c,bb,a                    # and its y turn north to east
        return a,bb,c
    seen=set(); parts=[]
    for x,y in ((0,0),(0,90),(0,180),(0,270),(90,0),(270,0)):
        at=lambda k:back[turn(V[k],x,y)]; seen.add(at('north')); sides={'u':at('up'),'d':at('down'),'e':at('east'),'w':at('west')}
        for k,m in P.items():
            o={'apply':rot(m,y,x)}
            if k!='pane': o={'when':{sides[k]:'false'} if len(k)==1 else {'OR':[{sides[c]:'false'} for c in k]},**o}
            parts.append(o)
    assert len(seen)==6,seen
    state(b,{'multipart':parts}); dump(A/f'models/block/{b}.json',{'parent':'minecraft:block/cube_all','render_type':'minecraft:cutout','textures':{'all':t}}); blockitem(b)
if __name__=='__main__': main()

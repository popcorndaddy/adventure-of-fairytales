"""Rings v2 (owner: more glow, smoother): 32 tiles a ring instead of 16, as two 16-tile models; the renderer draws the second
turned 11.25 degrees (block models only turn in 22.5 degree steps). Every tile is a Runesteel band with one unbroken glowing
violet groove, so each ring reads as a smooth lit circle; a brighter glyph notch every fourth tile."""
import json, math, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/core4.py').read().replace("print('core4 ok')",""))
for nm,G in (('ringband',DIM),('ringband_lit',LIT)):
    S=Sheet(nm)
    S.put(0,0,["6666 6666 6666 6666"],RSt); S.put(0,1,["6777 7777 7777 7776"],G)
    S.put(0,2,["5666 6666 6666 6665"],G); S.put(0,3,["2222 2222 2222 2222"],RSt)
    S.put(0,4,["2222 2222 2222 2222"],RSt); S.put(0,5,["1111 1111 1111 1111"],RSt)
    S.put(0,6,["5555 5555 5555 5555"],RSt); S.put(0,7,["6777 7777 7777 7776"],G); S.put(0,8,["2222 2222 2222 2222"],RSt)
    S.put(0,9,["5555 5555 5555 5555"],RSt); S.put(0,10,["5677 7777 7777 7765"],G); S.put(0,11,["2222 2222 2222 2222"],RSt)
    S.put(6,9,["6666"],G); S.put(6,11,["5555"],G)
    S.save()
def ring2(n,R,Wd,lit,half):
    E=[]; L=2*R*math.sin(math.radians(5.625))+0.5; Ht=1.5; tx='#rbl' if lit else '#rb'
    for k in range(16):
        th=k*22.5; cx,cz=8+R*math.cos(math.radians(th)),8+R*math.sin(math.radians(th)); dd=((th+180)%180)-90
        if abs(dd)<=45: a,b,ang=L/2,Wd/2,-dd
        else: a,b,ang=Wd/2,L/2,-(dd-90 if dd>0 else dd+90)
        notch=(k%2==0 and half==0)
        top=F(tx,(0,0,min(16,2*max(a,b)),4)); side=F(tx,(0,9,16,11.5) if notch else (0,6,16,8.5))
        lng='x' if a>b else 'z'
        if lng=='z': top=F(tx,(0,0,min(16,2*max(a,b)),4),90)
        fc={'up':top,'down':top}
        for f in ('north','south'): fc[f]=side if lng=='x' else F(tx,(0,6,Wd,8.5))
        for f in ('east','west'): fc[f]=side if lng=='z' else F(tx,(0,6,Wd,8.5))
        e={'from':[cx-a,8-Ht/2,cz-b],'to':[cx+a,8+Ht/2,cz+b],'faces':fc}
        if ang: e['rotation']={"origin":[round(cx,3),8,round(cz,3)],"axis":"y","angle":ang}
        E.append(e)
    json.dump({"textures":dict(T,rb='v2:ringband',rbl='v2:ringband_lit'),"elements":E},open(f'{O}/models/block/ring2_{n}_{half}{"_lit" if lit else ""}.json','w'))
for n,(R,Wd) in enumerate(((12,2.0),(18,2.4),(24,3.0))):
    for lit in (False,True):
        for half in (0,1): ring2(n,R,Wd,lit,half)
print('ring5 ok')

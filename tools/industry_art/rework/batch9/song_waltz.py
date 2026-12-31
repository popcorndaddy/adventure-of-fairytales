"""Calm sample: a starlit waltz in A minor, 84 bpm, 3/4, with a lift into C major in the middle."""
import sys; sys.path.insert(0,'/home/user/b1/music')
from band import *
S=Song(84,3)
def conv(bars):
    out=[]
    for bar in bars:
        toks=[]; 
        for n in bar:
            if n=='-':
                if toks: toks[-1][1]+=1
                else: toks.append(['r',1])
            else: toks.append([n,1])
        out.append(' '.join(f'{n}:{d}' for n,d in toks))
    return out
A=conv([['E5','-','A5'],['C6','B5','A5'],['G#5','-','B5'],['E5','-','-'],['D5','-','F5'],['A5','G5','F5'],['E5','-','C5'],['B4','-','-'],
        ['E5','-','A5'],['C6','B5','A5'],['B5','-','D6'],['C6','-','A5'],['F5','E5','D5'],['C5','-','B4'],['A4','-','-'],['r','-','-']])
Bm=conv([['G5','-','C6'],['E6','D6','C6'],['B5','-','G5'],['A5','-','-'],['F5','-','A5'],['D6','C6','B5'],['C6','-','G5'],['E5','-','-'],
         ['G5','-','C6'],['E6','D6','C6'],['B5','-','D6'],['C6','B5','A5'],['G#5','-','B5'],['E6','D6','B5'],['A5','-','-'],['E5','-','-']])
Cm=["A5:2 C6:1","B5:1.5 A5:.5 G5:1","G5:2 E5:1","A5:3","F5:1 A5:1 D6:1","D6:1.5 C6:.5 B5:1","C6:2 G5:1","G#5:3",
    "A5:2 C6:1","D6:1.5 C6:.5 B5:1","B5:2 G5:1","C6:3","F6:1 E6:1 D6:1","C6:1 B5:1 A5:1","B5:1 C6:1 D6:1","E6:3"]
CH={'A':['Am','Am','E','E','Dm','Dm','Am','E','Am','Am','E','Am','Dm','E','Am','Am'],
    'B':['C','C','G','Am','F','G','C','C','C','C','G','Am','E','E','Am','E'],
    'C':['F','G','Em','Am','Dm','G','C','E','F','G','Em','Am','F','Dm','E','E'],
    'I':['Am','F','Dm','E'],'O':['Am','F','E','Am']}
MEL={'A':A,'B':Bm,'C':Cm,'I':["r:3"]*4,'O':["E5:2 A5:1","C6:3","B5:1 G#5:1 E5:1","A5:3"]}
PLAN=[('I',''),('A',''),('B',''),('C','flute'),('A','counter'),('B','high'),('O','')]
def voice(ch,lo=57):
    r,q=chord(ch); return sorted(((r+i)%12)+lo-(lo%12)+(12 if ((r+i)%12)<(lo%12) else 0) for i in q)
bar=0
for sec,var in PLAN:
    for i,ch in enumerate(CH[sec]):
        b=bar*3; r,_=chord(ch); R=r+36 if r<5 else r+24; F=R+7; V=voice(ch)
        last=i==len(CH[sec])-1
        lead=flute if var=='flute' else box
        S.line('lead',lead,bar,MEL[sec][i],0.6 if var=='flute' else 0.95)
        if var=='flute': S.line('bell',bell,bar,MEL[sec][i],0.22,octave=1)
        if var=='high': S.line('bell',bell,bar,MEL[sec][i],0.4,octave=1)
        if var=='counter':
            S.note('cm',flute,b,V[1]+12,2,0.3); S.note('cm',flute,b+2,V[2]+12,1,0.25)
        # oom-pah-pah: bass on 1, harp chord on 2 and 3
        if sec!='I' or i>=2:
            S.note('bass',pizz,b,R,1,0.9)
            S.note('bass',pizz,b+2,F if i%2 else R+12,1,0.5)
        for o in (1,2):
            for n in V: S.note('harp',harp,b+o,n+12,1,0.2 if o==1 else 0.15)
        if sec in ('C','O') or var=='counter':
            for n in V: S.note('pad',pad,b,n,3,0.13)
        if sec=='I':
            for k,ix in enumerate([0,1,2,1,2,1]): S.note('bell',bell,b+k*.5,V[ix]+24,.5,0.25)
        # brushes: soft kick on 1, shaker eighths, rim on 2 and 3 in the busier parts
        if sec not in ('I',):
            S.add('kick',b,kick(0.55))
            for k in range(6): S.add('shk',b+k*.5,shaker(0.7 if k%2 else 0.4))
            if sec in ('B','C') or var: 
                for o in (1,2): S.add('rim',b+o,rim(0.35))
            if i==0: S.add('crash',b,crash(0.35))
            if last and sec!='O':
                for k,(m,o) in enumerate([(57,2),(52,2.5)]): S.add('tom',b+o,tom(m,0.5))
        bar+=1
y=S.mix({'lead':1.0,'bell':0.8,'cm':0.85,'harp':0.8,'pad':0.8,'bass':0.9,'kick':0.7,'shk':0.4,'rim':0.5,'crash':0.3,'tom':0.5},bar*3)
save('calm_sample',y); print(bar,'bars',round(bar*3*S.spb,1),'s')

"""Upbeat sample: a bouncy dance tune in D major, 124 bpm, 4/4."""
import sys; sys.path.insert(0,'/home/user/b1/music')
from band import *
S=Song(124,4)
SEC={'I':['D','G','Bm','A'],'V':['D','A','Bm','G','D','A','G','A'],'C':['G','A','F#m','Bm','G','A','D','D'],
     'B':['Em','C','G','D','Em','C','A','A'],'K':['D','A','Bm','G'],'O':['D','G','A','D']}
MEL={'V':["F#5:1 A5:.5 F#5:.5 E5:1 D5:1","E5:1.5 C#5:.5 A4:2","D5:1 F#5:.5 D5:.5 B4:1 D5:1","B4:1 G4:1 B4:.5 D5:.5 E5:1",
          "F#5:1 A5:.5 B5:.5 A5:1 F#5:1","E5:.5 F#5:.5 E5:.5 C#5:.5 A4:2","B4:.5 D5:.5 G5:1 F#5:.5 E5:.5 D5:1","E5:3 r:1"],
     'C':["D6:.75 B5:.75 D6:.5 E6:1 D6:1","C#6:.75 A5:.75 C#6:.5 E6:2","C#6:.75 A5:.75 F#5:.5 A5:1 C#6:1","D6:1.5 C#6:.5 B5:2",
          "B5:.5 C#6:.5 D6:1 G6:1 F#6:.5 E6:.5","E6:1 C#6:1 A5:1 B5:.5 C#6:.5","D6:1.5 A5:.5 F#5:1 A5:1","D6:3 r:1"],
     'B':["E5:2 G5:1 B5:1","C6:2 B5:1 G5:1","B5:1.5 A5:.5 G5:2","F#5:2 A5:2","E5:2 G5:1 B5:1","E6:2 D6:1 C6:1","C#6:2 B5:1 A5:1","A5:2 r:2"],
     'K':["F#5:1 A5:.5 F#5:.5 E5:1 D5:1","E5:1.5 C#5:.5 A4:2","D5:1 F#5:.5 D5:.5 B4:1 D5:1","B4:1 G4:1 A4:1 C#5:1"],
     'I':["r:4","r:4","r:4","r:2 A4:.5 C#5:.5 E5:1"],'O':["F#5:1 A5:1 D6:2","D6:1 B5:1 G5:2","E5:1 F#5:.5 G5:.5 A5:1 C#6:1","D6:4"]}
PLAN=[('I',''),('V',''),('V','counter'),('C',''),('C','high'),('B',''),('K',''),('V','counter'),('C',''),('C','bell'),('O','')]
def voice(ch,lo=62):
    r,q=chord(ch); return sorted(((r+i)%12)+lo-(lo%12)+(12 if ((r+i)%12)<(lo%12) else 0) for i in q)
def root(ch,oct_=2): r,_=chord(ch); return r+12*(oct_+1)
bar=0; prev=None; allc=[c for s,_ in PLAN for c in SEC[s]]; gi=0
for sec,var in PLAN:
    chs=SEC[sec]
    for i,ch in enumerate(chs):
        nxt=allc[gi+1] if gi+1<len(allc) else 'D'; gi+=1
        b=bar*4; R=root(ch); N=root(nxt); F=R+7; O=R+12; ap=N-1 if N!=R else R+2
        last=(i==len(chs)-1)
        # lead
        lead=box if sec!='B' else flute
        S.line('lead',lead,bar,MEL[sec][i],0.95 if sec!='B' else 0.55)
        if var=='bell': S.line('bell',bell,bar,MEL[sec][i],0.45,octave=1)
        if var=='high': S.line('bell',bell,bar,MEL[sec][i],0.3,octave=0)
        if var=='counter':
            v=voice(ch,67); S.note('cm',flute,b,v[1]+12 if v[1]<72 else v[1],2,0.28); S.note('cm',flute,b+2,v[2]+12 if v[2]<72 else v[2],2,0.25)
        # chords
        V=voice(ch)
        if sec in ('V','K'):
            for k,ix in enumerate([0,1,2,1,2,1,2,1]):
                n=V[ix]+(12 if k in (3,) else 0); S.note('harp',harp,b+k*0.5,n,0.5,0.42 if k%2==0 else 0.3)
        elif sec in ('C','O'):
            for n in V: S.note('pad',pad,b,n,4,0.16)
            for k in range(4):
                for n in V: S.note('harp',harp,b+k+0.5,n+12,0.4,0.22)
        elif sec=='B':
            for n in V: S.note('pad',pad,b,n,4,0.2)
            for k,ix in enumerate([0,2,1,2]): S.note('harp',harp,b+k,V[ix]+12,1,0.25)
        elif sec=='I':
            for k,ix in enumerate([0,1,2,1,2,1,2,1]): S.note('harp',harp,b+k*0.5,V[ix]+12,0.5,0.32)
        # bass
        if sec=='V' or sec=='O':
            pat=[(0,R,.5),(.75,R,.25),(1.5,O,.5),(2,F,.5),(2.75,R,.25),(3,R,.5),(3.5,ap,.5)]
        elif sec=='C':
            pat=[(k*.5,n,.45) for k,n in enumerate([R,R,O,R,F,R,O,ap])]
        elif sec=='B':
            pat=[(0,R,2),(2,F,1.5),(3.5,ap,.5)]
        elif sec=='K': pat=[(0,R,4)]
        else: pat=[(0,R,4)] if i>=2 else []
        for o,n,d in pat: S.note('bass',bass,b+o,n,d,0.8)
        # drums
        if sec=='V':
            for o in (0,2)+((2.5,) if i%2 else ()): S.add('kick',b+o,kick(0.95))
            for o in (1,3): S.add('snare',b+o,snare(0.7))
            for k in range(8): S.add('hat',b+k*.5,hat(0.55 if k%2 else 0.35))
        elif sec=='C' or sec=='O':
            for o in range(4): S.add('kick',b+o,kick(1.0))
            for o in (1,3): S.add('snare',b+o,snare(0.8))
            for k in range(4): S.add('hat',b+k+.5,hat(0.7,True)); S.add('hat',b+k,hat(0.3))
            if i==0: S.add('crash',b,crash(0.9))
        elif sec=='B':
            S.add('kick',b,kick(0.85)); S.add('snare',b+2,snare(0.65))
            for k in range(4): S.add('hat',b+k,hat(0.4))
            if last:
                for k in range(16): S.add('snare',b+k*.25,snare(0.15+0.045*k))
        elif sec=='K':
            for k in range(4): S.add('hat',b+k,hat(0.35))
            for o in (1,3): S.add('snare',b+o,rim(0.6))
        elif sec=='I' and i>=2:
            S.add('kick',b,kick(0.7)); S.add('kick',b+2,kick(0.7))
        if last and sec in ('V','C') and var!='bell':   # fill into the next part
            S.tr['hat'][int((b+3)*S.spb*SR):int((b+4)*S.spb*SR)]*=0.2
            for k,(m,o) in enumerate([(57,3),(57,3.25),(52,3.5),(45,3.75)]): S.add('tom',b+o,tom(m,0.9))
        bar+=1
y=S.mix({'lead':1.0,'bell':0.8,'cm':0.9,'harp':0.75,'pad':0.8,'bass':0.85,'kick':0.9,'snare':0.6,'hat':0.35,'crash':0.4,'tom':0.6},bar*4)
save('upbeat_sample',y); print(bar,'bars',round(bar*4*S.spb,1),'s')

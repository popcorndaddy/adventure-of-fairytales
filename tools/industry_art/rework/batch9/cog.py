"""cog: an upbeat dance tune in D major, 124 bpm. Fiddle and banjo verses, a big chorus, a recorder bridge,
a music-box breakdown and a final chorus with glockenspiel on top."""
import sys; sys.path.insert(0,'/home/user/b1/music')
from mband import *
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
PLAN=[('I',''),('V',''),('V','counter'),('C',''),('C','high'),('B',''),('K',''),('V','counter'),('C',''),('C','glock'),('O','')]
allc=[c for s,_ in PLAN for c in SEC[s]]; gi=0; bar=0
LEADS={'V':'violin','C':'violin','O':'violin','B':'recorder','K':'music_box','I':'music_box'}
BARS=[(si,sec,i) for si,(sec,_) in enumerate(PLAN) for i in range(len(SEC[sec]))]
for sec,var in PLAN:
    chs=SEC[sec]
    for i,ch in enumerate(chs):
        nxt=allc[gi+1] if gi+1<len(allc) else 'D'; gi+=1
        b=bar*4; r,_=chord(ch); R=r+36 if r>=4 else r+48; nr,_=chord(nxt); N=nr+36 if nr>=4 else nr+48
        F=R+7; O=R+12; ap=N-1 if N!=R else R+2; last=i==len(chs)-1; V=voice(ch,62)
        lead=LEADS[sec]; si=BARS[bar][0]; n_sec=len(chs)
        S.line(lead,bar,MEL[sec][i],0.82 if lead=='violin' else 0.9)
        # hand-off: the next lead joins softly over the last two bars, the old one fades over the first two
        if si+1<len(PLAN) and LEADS[PLAN[si+1][0]]!=lead and i>=n_sec-2 and sec!='I':
            S.line(LEADS[PLAN[si+1][0]],bar,MEL[sec][i],0.28+0.2*(i-(n_sec-2)))
        if si>0 and LEADS[PLAN[si-1][0]]!=lead and i<2 and PLAN[si-1][0]!='I':
            S.line(LEADS[PLAN[si-1][0]],bar,MEL[sec][i],0.42-0.2*i)
        if sec in ('C','O'): S.line('glock',bar,MEL[sec][i],0.55 if var in ('high','glock') else 0.35)
        if var=='counter':
            S.note('flute',b,V[1]+12,2,0.55); S.note('flute',b+2,V[2]+12,2,0.5)
        if sec in ('V','I'):
            for k,ix in enumerate([0,1,2,1,2,1,2,1]): S.note('banjo',b+k*.5,V[ix]+(12 if k==3 else 0),.5,0.6 if k%2==0 else 0.45)
        if sec=='V':
            for k in range(4):
                for n in V: S.note('accordion',b+k+.5,n,.35,0.42)
        if sec in ('C','O'):
            for n in V: S.note('strings',b,n,4,0.5)
            for k in range(4):
                for n in V: S.note('accordion',b+k+.5,n,.35,0.5)
            if i%2==0:
                for n in V: S.note('brass',b,n,1,0.55); S.note('brass',b+2.5,n,.5,0.5)
        if sec=='B':
            for n in V: S.note('strings',b,n,4,0.5)
            for k,ix in enumerate([0,2,1,2]): S.note('harp',b+k,V[ix]+12,1,0.55)
        if sec=='K':
            for k,ix in enumerate([0,2,1,2]): S.note('harp',b+k,V[ix],1,0.4)
        # bass
        if sec in ('V','O'): pat=[(0,R,.5),(.75,R,.25),(1.5,O,.5),(2,F,.5),(2.75,R,.25),(3,R,.5),(3.5,ap,.5)]
        elif sec=='C': pat=[(k*.5,n,.45) for k,n in enumerate([R,R,O,R,F,R,O,ap])]
        elif sec=='B': pat=[(0,R,2),(2,F,1.5),(3.5,ap,.5)]
        elif sec=='K': pat=[(0,R,1),(1.5,F,.5),(2,O,1),(3,F,1)]
        else: pat=[(0,R,4)] if i>=2 else []
        for o,n,d in pat: S.note('pizz' if sec=='K' else 'bass',b+o,n,d,0.85)
        # drums
        if sec=='V':
            for o in (0,2)+((2.5,) if i%2 else ()): S.drum('kick',b+o,0.9)
            for o in (1,3): S.drum('snare',b+o,0.7)
            for k in range(8 if not last else 6): S.drum('hat',b+k*.5,0.55 if k%2 else 0.4)
        elif sec in ('C','O'):
            for o in range(4): S.drum('kick',b+o,0.95)
            for o in (1,3): S.drum('snare',b+o,0.8); S.drum('clap',b+o,0.45)
            for k in range(4 if not last else 3): S.drum('ohat',b+k+.5,0.5); S.drum('hat',b+k,0.35)
            S.drum('tamb',b+1,0.35); S.drum('tamb',b+3,0.35)
            if i==0: S.drum('crash',b,0.8)
        elif sec=='B':
            S.drum('kick',b,0.8); S.drum('snare',b+2,0.65)
            for k in range(4): S.drum('ride',b+k,0.45)
            if last: S.ramp('strings',b,b+4+4,1.0,0.35)
        elif sec=='K':
            for k in range(8): S.drum('shaker',b+k*.5,0.5 if k%2 else 0.35)
            for o in (1,3): S.drum('rim',b+o,0.55)
            if i==0:
                for n in V: S.note('strings',b,n,4,0.4)
            if i==1: S.ramp('strings',b,b+1,0.35,1.0)
            if last:
                for k in range(16): S.drum('snare',b+k*.25,0.15+0.04*k)
                for n in V: S.note('strings',b,n,4,0.35+0.0)
                S.ramp('strings',b,b+4,0.4,1.0)
        elif sec=='I' and i>=2:
            S.drum('kick',b,0.7); S.drum('kick',b+2,0.7)
        if last and sec in ('V','C') and var!='glock':
            for nm,o in (('tom_hi',3),('tom_hi',3.25),('tom_mid',3.5),('tom_lo',3.75)): S.drum(nm,b+o,0.8)
        bar+=1
S.drum('crash',bar*4-4,0.8)
print('cog',round(S.render('cog',bar*4),1),'s')

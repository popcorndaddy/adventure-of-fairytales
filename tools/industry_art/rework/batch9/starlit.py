"""starlit: a gentle waltz in A minor, 84 bpm, 3/4, lifting into C major in the middle."""
import sys; sys.path.insert(0,'/home/user/b1/music')
from mband import *
S=Song(84,3,drumkit=40)   # brush kit
def conv(bars):
    out=[]
    for bar in bars:
        toks=[]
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
PLAN=[('I',''),('A',''),('B',''),('C',''),('A','counter'),('B','high'),('O','')]
LEAD={('A',''):'music_box',('B',''):'clarinet',('C',''):'flute',('A','counter'):'music_box',('B','high'):'violin',('O',''):'music_box'}
bar=0
SI=0
for sec,var in PLAN:
    for i,ch in enumerate(CH[sec]):
        b=bar*3; r,_=chord(ch); R=r+36 if r>=4 else r+48; F=R+7; V=voice(ch,57); last=i==len(CH[sec])-1
        lead=LEAD.get((sec,var)); n_sec=len(CH[sec])
        if sec!='I': S.line(lead,bar,MEL[sec][i],(0.85 if lead=='music_box' else 0.7)*(0.75+0.0625*i if (sec,var)==('B','') and i<4 else 1))
        nxt=LEAD.get(PLAN[SI+1]) if SI+1<len(PLAN) else None; prv=LEAD.get(PLAN[SI-1]) if SI>0 else None
        if sec!='I' and nxt and nxt!=lead and i>=n_sec-2: S.line(nxt,bar,MEL[sec][i],0.25+0.18*(i-(n_sec-2)))
        if prv and prv!=lead and i<2: S.line(prv,bar,MEL[sec][i],0.4-0.18*i)
        if sec=='A' and var=='' and i>=n_sec-4:
            for n in V: S.note('slow_strings',b,n,3,0.42)
            if i==n_sec-4: S.ramp('slow_strings',b,b+12,0.15,1.0)
        if sec=='C': S.line('glock',bar,MEL[sec][i],0.3,octave=1)
        if var=='high': S.line('celesta',bar,MEL[sec][i],0.5,octave=1)
        if var=='counter': S.note('oboe',b,V[1]+12,2,0.5); S.note('oboe',b+2,V[2]+12,1,0.45)
        if sec=='I':
            for k,ix in enumerate([0,1,2,1,2,1]): S.note('celesta',b+k*.5,V[ix]+12,.5,0.55)
        if sec!='I' or i>=2:
            S.note('upright',b,R,1.5,0.85); S.note('pizz',b,R+12,1,0.5)
            S.note('upright',b+2,F if i%2 else R+12,1,0.5)
        for o in (1,2):
            for n in V: S.note('harp',b+o,n+12,1,0.5 if o==1 else 0.42)
        if sec in ('B','C','O') or var:
            for n in V: S.note('slow_strings',b,n,3,0.42)
        if sec!='I':
            S.drum('kick',b,0.5)
            for k in range(6): S.drum('snare',b+k*.5,0.24 if k%2 else 0.15)
            if sec in ('B','C') or var or (sec=='A' and i>=n_sec-2):
                rv=0.3*min(1,(i+1)/4) if (sec=='B' and var=='') else (0.12 if sec=='A' and not var else 0.3)
                for o in (1,2): S.drum('rim',b+o,rv)
            if i==0: S.drum('ride',b,0.3)
            if last and sec!='O': S.drum('tom_mid',b+2,0.45); S.drum('tom_lo',b+2.5,0.45)
        bar+=1
    SI+=1
print('starlit',round(S.render('starlit',bar*3),1),'s')

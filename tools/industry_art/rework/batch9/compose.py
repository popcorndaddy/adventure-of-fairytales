"""Music Cylinder samples: two original songs, composed note by note for the mod, rendered with a music-box sound
(a plucked steel comb: bright attack, inharmonic overtones, a long ring), plus a small room echo. Mono .ogg like
Minecraft's own records. Sample only."""
import numpy as np, subprocess, os, wave
SR=44100
NOTES={'C':0,'C#':1,'D':2,'D#':3,'E':4,'F':5,'F#':6,'G':7,'G#':8,'A':9,'A#':10,'B':11}
def freq(n):
    name,oc=n[:-1],int(n[-1]); return 440*2**((NOTES[name]+12*(oc+1)-69)/12)
def tine(f,dur,vel):
    t=np.arange(int(SR*dur))/SR
    ring=1.2+2.6*(440/f)**0.5                                   # low teeth ring longer
    env=np.exp(-t/ring*3.2)*np.minimum(1,t/0.002)
    s=(np.sin(2*np.pi*f*t)+0.32*np.sin(2*np.pi*f*2.0*t)*np.exp(-t*4)+0.14*np.sin(2*np.pi*f*5.4*t)*np.exp(-t*9)
       +0.05*np.sin(2*np.pi*f*8.9*t)*np.exp(-t*16))
    return s*env*vel
def render(events,length):
    out=np.zeros(int(SR*(length+4)))
    for (start,n,vel) in events:
        f=freq(n); w=tine(f,3.6 if f<300 else 2.8,vel); i=int(start*SR); out[i:i+len(w)]+=w[:len(out)-i]
    for d,g in ((0.061,0.22),(0.113,0.16),(0.173,0.11),(0.241,0.07)):   # small room
        k=int(d*SR); out[k:]+=out[:-k]*g
    out/=np.max(np.abs(out))*1.12
    return out
def save(name,y):
    os.makedirs('/home/user/b1/music/out',exist_ok=True)
    wav=f'/home/user/b1/music/out/{name}.wav'
    with wave.open(wav,'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((y*32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg','-y','-loglevel','error','-i',wav,'-c:a','libvorbis','-q:a','5',f'/home/user/b1/music/out/{name}.ogg'],check=True)

CHORD={'D':['D3','A3','F#4'],'G':['G2','D3','B3'],'A':['A2','E3','C#4'],'Em':['E3','B3','G4'],'Bm':['B2','F#3','D4'],
       'Am':['A2','E3','C4'],'E':['E2','B2','G#3'],'Dm':['D3','A3','F4'],'C':['C3','G3','E4'],'F':['F2','C3','A3'],'C/G':['G2','E3','C4']}
def up(n,k):                                                     # transpose a note by octaves
    return n if n=='-' else n[:-1]+str(int(n[-1])+k)

# ---------- Song 1: "The Merry Workshop", a cheerful jig in D (6/8) ----------
def song1():
    beat=60/96/2*1.5/1.5                                         # eighth note at a dotted-quarter of 96 bpm
    e=60/96/3                                                    # one eighth in 6/8 (three to a beat)
    A1=[['A4','D5','F#5','A5','F#5','D5'],['E5','G5','B5','A5','F#5','D5'],['D5','E5','F#5','G5','A5','B5'],['A5','-','F#5','E5','-','-']]
    A2=[['A4','D5','F#5','A5','F#5','D5'],['E5','G5','B5','A5','F#5','D5'],['B4','C#5','D5','E5','C#5','A4'],['D5','-','-','D5','-','-']]
    B1=[['F#5','G5','A5','B5','A5','G5'],['F#5','E5','D5','E5','F#5','G5'],['A5','B5','C#6','D6','C#6','B5'],['A5','-','G5','F#5','E5','-']]
    B2=[['F#5','G5','A5','B5','A5','G5'],['F#5','E5','D5','C#5','D5','E5'],['F#5','E5','D5','A4','B4','C#5'],['D5','-','-','-','-','-']]
    C1=[['G5','B5','D6','B5','G5','D5'],['E5','G5','C6','B5','A5','G5'],['F#5','A5','D6','C6','B5','A5'],['G5','-','-','D5','-','-']]
    C2=[['G5','B5','D6','B5','G5','D5'],['E5','G5','C6','B5','A5','G5'],['A5','F#5','D5','E5','F#5','G5'],['A5','-','-','-','-','-']]
    chA=['D','Em','D','A','D','Em','A','D']; chB=['D','Bm','A','A','D','A','A','D']; chC=['G','C','D','G','G','C','D','A']
    secs={'A':(A1+A2,chA),'B':(B1+B2,chB),'C':(C1+C2,chC)}
    CHORD['C']=['C3','G3','E4']
    plan=[('I',0),('A',0),('A',1),('B',0),('A',0),('C',0),('C',1),('B',0),('A',1),('B',1),('A',0),('C',0),('B',0),('A',0),('O',0)]
    ev=[]; t=0.0
    for name,var in plan:
        if name in ('I','O'):
            for b in range(2 if name=='I' else 3):
                for i,n in enumerate(['D4','F#4','A4','D5','A4','F#4'] if name=='I' else ['D5','A4','F#4','D4','-','-']):
                    if n!='-': ev.append((t+i*e,n,0.5))
                ev.append((t,'D3',0.6)); t+=6*e
            continue
        mel,ch=secs[name]
        for bar,c in zip(mel,ch):
            for i,n in enumerate(bar):
                if n=='-': continue
                n2=up(n,1) if var==1 and i%3==0 and int(n[-1])<6 else n          # second time round: a brighter octave on the beats
                ev.append((t+i*e,n2,0.9 if i in (0,3) else 0.7))
            ch3=CHORD[c]; ev.append((t,ch3[0],0.75)); ev.append((t+3*e,ch3[0],0.6))
            ev.append((t+1*e,ch3[1],0.38)); ev.append((t+2*e,ch3[2],0.32)); ev.append((t+4*e,ch3[1],0.38)); ev.append((t+5*e,ch3[2],0.32))
            t+=6*e
    return ev,t

# ---------- Song 2: "Starlight Lullaby", a slow waltz in A minor (3/4) ----------
def song2():
    q=60/80
    A1=[['E5','-','A5'],['C6','B5','A5'],['G#5','-','B5'],['E5','-','-'],['D5','-','F5'],['A5','G5','F5'],['E5','-','C5'],['B4','-','-']]
    A2=[['E5','-','A5'],['C6','B5','A5'],['B5','-','D6'],['C6','-','A5'],['F5','E5','D5'],['C5','-','B4'],['A4','-','-'],['-','-','-']]
    B1=[['G5','-','C6'],['E6','D6','C6'],['B5','-','G5'],['A5','-','-'],['F5','-','A5'],['D6','C6','B5'],['C6','-','G5'],['E5','-','-']]
    B2=[['G5','-','C6'],['E6','D6','C6'],['B5','-','D6'],['C6','B5','A5'],['G#5','-','B5'],['E6','D6','B5'],['A5','-','-'],['E5','-','-']]
    chA1=['Am','Am','E','E','Dm','Dm','Am','E']; chA2=['Am','Am','E','Am','Dm','E','Am','Am']
    chB1=['C','C','G','Am','F','G','C','C']; chB2=['C','C','G','Am','E','E','Am','E']
    CHORD['G']=['G2','D3','B3']
    secs={'A1':(A1,chA1),'A2':(A2,chA2),'B1':(B1,chB1),'B2':(B2,chB2)}
    plan=['I','A1','A2','B1','B2','A1','A2','B1','B2','A1*','A2*','A1','A2','O']
    ev=[]; t=0.0
    for name in plan:
        if name in ('I','O'):
            for b in range(2 if name=='I' else 2):
                for i,n in enumerate(['A2','E3','A3','C4','E4','A4'] if name=='I' else ['A3','E4','A4','C5','E5','A5']):
                    ev.append((t+i*q/2,n,0.45))
                t+=3*q
            continue
        hi=name.endswith('*'); mel,ch=secs[name.rstrip('*')]
        for bar,c in zip(mel,ch):
            for i,n in enumerate(bar):
                if n=='-': continue
                ev.append((t+i*q,up(n,1) if hi and int(n[-1])<6 else n,0.85 if i==0 else 0.7))
                if hi: ev.append((t+i*q+q/2*0.98,up(n,1) if int(n[-1])<6 else n,0.18))   # a soft echo on the high verse
            c3=CHORD[c]
            for i,n in enumerate([c3[0],c3[1],c3[2],c3[1],c3[2],c3[1]]): ev.append((t+i*q/2,n,0.5 if i==0 else 0.3))
            t+=3*q
    return ev,t

for nm,fn in (('the_merry_workshop',song1),('starlight_lullaby',song2)):
    ev,length=fn(); y=render(ev,length); save(nm,y); print(nm,round(length,1),'s')

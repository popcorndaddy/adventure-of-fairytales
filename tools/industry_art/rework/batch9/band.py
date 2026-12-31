"""Music Cylinder samples v2: full arrangements (lead, countermelody, chords, bass, drums, fills, changing sections),
every note written by hand. Instruments are synthesised here in the spirit of note-block sounds (music box lead,
bell, harp, bass, flute, pad, kick, snare, hats, toms, shaker). Mono .ogg like vanilla records."""
import numpy as np, subprocess, os, wave
SR=44100; rng=np.random.default_rng(7)
SEMI={'C':0,'C#':1,'Db':1,'D':2,'D#':3,'Eb':3,'E':4,'F':5,'F#':6,'Gb':6,'G':7,'G#':8,'Ab':8,'A':9,'A#':10,'Bb':10,'B':11}
def midi(n): return SEMI[n[:-1]]+12*(int(n[-1])+1)
def hz(m): return 440*2**((m-69)/12)
def T(d): return np.arange(int(SR*d))/SR
def att(t,a): return np.minimum(1,t/a)
# ---------- instruments ----------
def box(m,d,v):
    f=hz(m); t=T(2.6 if f>300 else 3.4); ring=1.1+2.4*(440/f)**0.5
    s=np.sin(2*np.pi*f*t)+0.3*np.sin(2*np.pi*2*f*t)*np.exp(-t*4)+0.13*np.sin(2*np.pi*5.4*f*t)*np.exp(-t*9)+0.05*np.sin(2*np.pi*8.9*f*t)*np.exp(-t*16)
    return s*np.exp(-t/ring*3.2)*att(t,0.002)*v
def bell(m,d,v):
    f=hz(m); t=T(2.2); return (np.sin(2*np.pi*f*t)+0.45*np.sin(2*np.pi*2.76*f*t)*np.exp(-t*3)+0.2*np.sin(2*np.pi*5.4*f*t)*np.exp(-t*6))*np.exp(-t*1.9)*att(t,0.001)*v
def harp(m,d,v):
    f=hz(m); t=T(1.6); s=sum(np.sin(2*np.pi*k*f*t)/k**1.4*np.exp(-t*(2+k*1.6)) for k in range(1,7))
    return s*att(t,0.003)*v
def bass(m,d,v):
    f=hz(m); t=T(d+0.12); env=np.exp(-t*1.6)*att(t,0.004)*np.clip((d+0.12-t)/0.12,0,1)
    s=sum(np.sin(2*np.pi*k*f*t)/k**1.2*np.exp(-t*k*1.8) for k in range(1,8))
    return s*env*v
def pizz(m,d,v):
    f=hz(m); t=T(0.9); return sum(np.sin(2*np.pi*k*f*t)/k**1.5 for k in range(1,6))*np.exp(-t*5)*att(t,0.003)*v
def flute(m,d,v):
    f=hz(m); t=T(d+0.15); vib=1+0.004*np.sin(2*np.pi*5*t)*np.clip((t-0.18)/0.3,0,1)
    ph=2*np.pi*f*np.cumsum(vib)/SR; env=att(t,0.07)*np.clip((d+0.15-t)/0.15,0,1)
    s=np.sin(ph)+0.22*np.sin(2*ph)+0.06*np.sin(3*ph)+0.03*rng.standard_normal(len(t))*np.exp(-t*8)
    return s*env*v
def pad(m,d,v):
    f=hz(m); t=T(d+0.4); env=att(t,0.35)*np.clip((d+0.4-t)/0.4,0,1)
    s=sum(np.sin(2*np.pi*f*dt*t)+0.3*np.sin(2*np.pi*2*f*dt*t) for dt in (0.997,1.0,1.003))/3
    return s*env*v
def noise(n): return rng.standard_normal(n)
def hp(x,k=1):
    for _ in range(k): x=np.diff(x,prepend=0)
    return x
def kick(v):
    t=T(0.35); f=45+90*np.exp(-t*28); ph=2*np.pi*np.cumsum(f)/SR
    return (np.sin(ph)*np.exp(-t*9)+0.3*noise(len(t))*np.exp(-t*200))*v
def snare(v):
    t=T(0.22); return (0.55*np.sin(2*np.pi*190*t)*np.exp(-t*30)+0.7*hp(noise(len(t)))*np.exp(-t*18))*v
def rim(v):
    t=T(0.06); return (np.sin(2*np.pi*1700*t)*0.6+hp(noise(len(t)))*0.4)*np.exp(-t*90)*v
def hat(v,open_=False):
    t=T(0.3 if open_ else 0.06); return hp(noise(len(t)),2)*np.exp(-t*(9 if open_ else 70))*0.5*v
def crash(v):
    t=T(1.6); return hp(noise(len(t)),2)*np.exp(-t*2.6)*0.35*v
def shaker(v):
    t=T(0.08); x=hp(noise(len(t)),2); return x*np.exp(-((t-0.02)/0.018)**2)*0.4*v
def tom(m,v):
    t=T(0.4); f=hz(m)*(1+0.5*np.exp(-t*30)); ph=2*np.pi*np.cumsum(f)/SR; return np.sin(ph)*np.exp(-t*8)*v
# ---------- sequencing ----------
class Song:
    def __init__(s,bpm,beats_per_bar): s.spb=60/bpm; s.bpb=beats_per_bar; s.tr={}
    def add(s,track,beat,wave):
        a=s.tr.setdefault(track,np.zeros(SR*400)); i=int(beat*s.spb*SR); a[i:i+len(wave)]+=wave[:len(a)-i]
    def note(s,track,inst,beat,n,dur,v):
        m=midi(n) if isinstance(n,str) else n; s.add(track,beat,inst(m,dur*s.spb,v))
    def line(s,track,inst,bar,text,v=0.8,octave=0):
        b=bar*s.bpb
        for tok in text.split():
            n,d=tok.split(':'); d=float(d)
            if n!='r': s.note(track,inst,b,midi(n)+12*octave,d,v*(1.0 if abs(b-round(b))<1e-6 else 0.86))
            b+=d
    def mix(s,gains,length_beats):
        n=int((length_beats*s.spb+3)*SR); out=np.zeros(n)
        for k,a in s.tr.items(): out+=a[:n]*gains.get(k,1)
        for dl,g in ((0.057,0.16),(0.109,0.11),(0.171,0.07)):   # small room
            j=int(dl*SR); out[j:]+=out[:-j]*g
        out=np.tanh(out*1.25/np.max(np.abs(out)))  # gentle glue
        fade=np.ones(n); f=int(2.5*SR); fade[-f:]=np.linspace(1,0,f)**2
        return out*fade/np.max(np.abs(out))*0.9
QUAL={'':[0,4,7],'m':[0,3,7],'7':[0,4,7,10],'sus':[0,5,7]}
def chord(name):
    r=name[:2] if len(name)>1 and name[1] in '#b' else name[:1]; return SEMI[r],QUAL[name[len(r):]]

def save(name,y):
    os.makedirs('/home/user/b1/music/out2',exist_ok=True); wav=f'/home/user/b1/music/out2/{name}.wav'
    with wave.open(wav,'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((y*32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg','-y','-loglevel','error','-i',wav,'-c:a','libvorbis','-q:a','5',wav[:-4]+'.ogg'],check=True)

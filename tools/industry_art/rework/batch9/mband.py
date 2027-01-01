"""Music Cylinder songs v3: the notes are written by hand here and rendered with real recorded instruments from the
FluidR3 General MIDI sound bank (MIT licence) through FluidSynth. Output: mono .ogg like vanilla records."""
import struct, subprocess, os, wave, numpy as np
SEMI={'C':0,'C#':1,'Db':1,'D':2,'D#':3,'Eb':3,'E':4,'F':5,'F#':6,'Gb':6,'G':7,'G#':8,'Ab':8,'A':9,'A#':10,'Bb':10,'B':11}
def midi(n): return SEMI[n[:-1]]+12*(int(n[-1])+1)
QUAL={'':[0,4,7],'m':[0,3,7],'7':[0,4,7,10],'sus':[0,5,7]}
def chord(name):
    r=name[:2] if len(name)>1 and name[1] in '#b' else name[:1]; return SEMI[r],QUAL[name[len(r):]]
def voice(ch,lo):
    r,q=chord(ch); return sorted(((r+i)%12)+lo-(lo%12)+(12 if ((r+i)%12)<(lo%12) else 0) for i in q)
GM={'music_box':10,'celesta':8,'glock':9,'harp':46,'banjo':105,'violin':40,'flute':73,'recorder':74,'oboe':68,
    'clarinet':71,'accordion':21,'strings':48,'slow_strings':49,'pizz':45,'bass':33,'upright':32,'brass':61,'guitar':24}
DRUM={'kick':36,'snare':38,'rim':37,'hat':42,'ohat':46,'crash':49,'ride':51,'shaker':70,'tom_hi':50,'tom_mid':47,'tom_lo':45,'tamb':54,'clap':39}
PPQ=480
class Song:
    def __init__(s,bpm,bpb,drumkit=0): s.bpm=bpm; s.bpb=bpb; s.ev=[]; s.ch={}; s.kit=drumkit
    def chan(s,inst):
        if inst not in s.ch: s.ch[inst]=[c for c in range(16) if c!=9][len(s.ch)]
        return s.ch[inst]
    def note(s,inst,beat,n,dur,v):
        m=midi(n) if isinstance(n,str) else n; c=s.chan(inst); vel=max(1,min(127,int(v*127)))
        s.ev.append((int(beat*PPQ),1,0x90|c,m,vel)); s.ev.append((int((beat+dur*0.97)*PPQ),0,0x80|c,m,0))
    def line(s,inst,bar,text,v=0.8,octave=0):
        b=bar*s.bpb
        for tok in text.split():
            n,d=tok.split(':'); d=float(d)
            if n!='r': s.note(inst,b,midi(n)+12*octave,d,v*(1.0 if abs(b-round(b))<1e-6 else 0.88))
            b+=d
    def cc(s,inst,beat,num,val):
        s.ev.append((int(beat*PPQ),1,0xB0|s.chan(inst),num,max(0,min(127,int(val)))))
    def ramp(s,inst,b0,b1,v0,v1,steps=24):
        for k in range(steps+1): s.cc(inst,b0+(b1-b0)*k/steps,11,(v0+(v1-v0)*k/steps)*127)
    def drum(s,name,beat,v):
        vel=max(1,min(127,int(v*127))); s.ev.append((int(beat*PPQ),1,0x99,DRUM[name],vel)); s.ev.append((int((beat+0.1)*PPQ),0,0x89,DRUM[name],0))
    def render(s,name,beats):
        trk=b''; vl=lambda x: (lambda out: bytes(out))( [((x>>(7*i))&0x7f)|(0x80 if i else 0) for i in range(max(1,(x.bit_length()+6)//7)-1,-1,-1)] )
        head=[(0,b'\xff\x51\x03'+int(60e6/s.bpm).to_bytes(3,'big'))]
        for inst,c in s.ch.items(): head.append((0,bytes([0xC0|c,GM[inst]])))
        head.append((0,bytes([0xC9,s.kit])))
        for c in range(16): head.append((0,bytes([0xB0|c,91,40]))); head.append((0,bytes([0xB0|c,93,12])))
        evs=[(t,b) for t,b in head]+[(t,bytes([st,a,v])) for t,_,st,a,v in sorted(s.ev,key=lambda e:(e[0],e[1]))]
        evs.append((int((beats+8)*PPQ),b'\xff\x2f\x00')); last=0
        for t,b in evs: trk+=vl(t-last)+b; last=t
        os.makedirs('/home/user/b1/music/out3',exist_ok=True); base=f'/home/user/b1/music/out3/{name}'
        with open(base+'.mid','wb') as f: f.write(b'MThd'+struct.pack('>IHHH',6,0,1,PPQ)+b'MTrk'+struct.pack('>I',len(trk))+trk)
        subprocess.run(['fluidsynth','-ni','-q','-g','0.6','-r','44100','-F',base+'_st.wav','/usr/share/sounds/sf2/FluidR3_GM.sf2',base+'.mid'],check=True,capture_output=True)
        w=wave.open(base+'_st.wav'); a=np.frombuffer(w.readframes(w.getnframes()),np.int16).astype(float).reshape(-1,2).mean(1)
        nz=np.nonzero(np.abs(a)>30)[0]; a=a[:nz[-1]+4410]; a=a/np.abs(a).max(); a=np.tanh(a*1.7)/np.tanh(1.7)*0.9
        f=int(1.5*44100); a[-f:]*=np.linspace(1,0,f)**2
        with wave.open(base+'.wav','wb') as o:
            o.setnchannels(1); o.setsampwidth(2); o.setframerate(44100); o.writeframes((a*32767).astype(np.int16).tobytes())
        subprocess.run(['ffmpeg','-y','-loglevel','error','-i',base+'.wav','-c:a','libvorbis','-q:a','5',base+'.ogg'],check=True)
        os.remove(base+'_st.wav'); return len(a)/44100

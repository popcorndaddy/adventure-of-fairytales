import sys; sys.path.insert(0,'/home/user/adventure-of-fairytales/tools/industry_art/zview')
from zview import *
IND='/home/user/audit/industry-mod/res/assets/aof_industry'
ROOT={'aof_industry':IND+'/textures','minecraft':'/home/user/refs/mca/assets/minecraft/textures','b1':'/home/user/b1/tex'}
MR=IND+'/models'
def scene(**k): return Scene(ROOT,**k)

def ao_image(s, bg=(139,139,139), radius=3, strength=0.35):
    """Soft corner shading like the game's smooth lighting: a pixel darkens when nearby surfaces sit in front of it."""
    import numpy as np
    from PIL import Image
    z=s.z.copy(); m=s.img[...,3]>0
    occ=np.zeros(z.shape,np.float32); n=0
    for dy in range(-radius,radius+1):
        for dx in range(-radius,radius+1):
            if dx==0 and dy==0: continue
            sh=np.roll(np.roll(z,dy,0),dx,1)
            occ+=np.clip((sh-z-0.15)/1.5,0,1)*(sh>-1e8); n+=1
    occ=np.clip(occ/n*2.2,0,1)
    out=np.zeros(z.shape+(3,),np.float32); out[:]=bg
    out[m]=s.img[...,:3][m]*(1-strength*occ[m])[:,None]
    return Image.fromarray(np.clip(out,0,255).astype(np.uint8))

import numpy as np, sys
from persp import render
from PIL import Image
def see(g, out, sea=False, views=None, W=960, H=560):
    X,Y,Z=g.shape
    kw=dict(sky=((8,30,60),(30,100,130)),fog=(25,85,115),fogd=260) if sea else {}
    views = views or [((-X*.25,Y*1.6,-Z*.25),(X/2,Y*.2,Z/2)), ((X*1.2,Y*1.1,Z*.5),(X/2,Y*.25,Z/2))]
    ims=[render(g,cam=c,look=l,W=W,H=H,**kw) for c,l in views]
    S=Image.new('RGB',(W,(H+10)*len(ims)))
    for i,im in enumerate(ims): S.paste(im,(0,i*(H+10)))
    S.save(out,quality=80)

"""Hand-placed pixel grids -> PNG. Each sprite: list of 16 strings; '.' transparent; other chars looked up in a palette."""
from PIL import Image
def hexc(h): h=h.lstrip('#'); return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
def draw(rows, pal):
    h=len(rows); w=len(rows[0])
    assert all(len(r)==w for r in rows), [len(r) for r in rows]
    im=Image.new('RGBA',(w,h),(0,0,0,0)); px=im.load()
    for y,r in enumerate(rows):
        for x,c in enumerate(r):
            if c!='.': px[x,y]=hexc(pal[c])
    return im
def strip(frames):
    w,h=frames[0].size; im=Image.new('RGBA',(w,h*len(frames)))
    for i,f in enumerate(frames): im.paste(f,(0,i*h))
    return im

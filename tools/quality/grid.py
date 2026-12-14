import sys
from PIL import Image
# print a texture as tone digits (0 = darkest used colour), '.' = transparent
im=Image.open(sys.argv[1]).convert('RGBA')
if im.height>im.width: im=im.crop((0,0,im.width,im.width))
px=im.load(); w,h=im.size
cols=sorted({px[x,y][:3] for y in range(h) for x in range(w) if px[x,y][3]}, key=lambda c:0.2126*c[0]+0.7152*c[1]+0.0722*c[2])
for i,c in enumerate(cols): print(i, '#%02x%02x%02x'%c)
for y in range(h): print(''.join('.' if px[x,y][3]==0 else '0123456789abcdefghijklmnop'[cols.index(px[x,y][:3])] for x in range(w)))

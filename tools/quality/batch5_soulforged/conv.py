from PIL import Image
T='/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/item/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def ch(c):
    r,g,b=c; L=lum(c)
    if b>r+50 and g>r+30: return 'g' if L<110 else 'h' if L<170 else 'i' if L<215 else 'j'
    if L<12: return 'o'
    if L<160: return str(min(8,1+int((L-12)/18.5)))
    return 'b' if L<180 else 'c' if L<200 else 'd' if L<222 else 'e'
def grid(name):
    im=Image.open(T+f'stormforged_{name}.png').convert('RGBA').crop((0,0,32,32)); px=im.load()
    return [''.join(ch(px[x,y][:3]) if px[x,y][3] else '.' for x in range(32)) for y in range(32)]
if __name__=='__main__':
  import sys
  for n in sys.argv[1:]:
    print(n)
    for i,r in enumerate(grid(n)):
        if r.strip('.'): print('%2d "%s",'%(i,r))

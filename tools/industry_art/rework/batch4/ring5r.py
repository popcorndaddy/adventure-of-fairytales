import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ring5.py').read())
exec(open('/home/user/b1/core4r.py').read().split("for k,lit in enumerate")[0].split("exec(open")[0]+open('/home/user/b1/core4r.py').read().split("exec(open('/home/user/b1/core4.py').read())")[1].split("for k,lit in enumerate")[0])
def struct2(lit,s):
    M=lambda n:f'{V2}/block/{n}.json'
    for i in range(5):
        for j in range(5): s.model(M('core4_flag'),V2,move=shift(i*16,-16,j*16))
    s.model(M('core4_centre'+('_lit' if lit else '')),V2,move=shift(32,0,32))
    for (i,j),g in zip(((0,0),(4,0),(0,4),(4,4)),('ro','cu','po','rd')):
        s.model(M('core4_pylon'+('_lit' if lit else '')),V2,move=shift(i*16,0,j*16)); s.model(M('core4_gem_'+g),V2,move=shift(i*16,(13 if lit else 8.5),j*16))
    for n in range(3):
        for half in (0,1):
            m=M(f'ring2_{n}_{half}'+('_lit' if lit else ''))
            if lit:
                ax,ang=(('x',28),('z',-35),('x',-55))[n]
                s.model(m,V2,move=chain(rot_y(11.25*half),rot_x(ang) if ax=='x' else rot_z(ang),shift(32,22,32)))
            else: s.model(m,V2,move=chain(rot_y(11.25*half),shift(32,-7.25,32)))
    s.model(M('core4_crystal'),V2,move=shift(32,22 if lit else 12.5,32))
W=Image.new('RGB',(1600,700),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Rings v2: 32 tiles each (smoother circle) with one unbroken glowing groove. Asleep on the floor (left), awake (right).',fill=(0,0,0))
for k,lit in enumerate((False,True)):
    s=Scene(ROOT,scale=6.5,size=(790,640),centre=(40,6,40),yaw=-35,pitch=30); struct2(lit,s); W.paste(ao_image(s),(k*800,30))
W.save('/tmp/ring5.png'); print('ok')

import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ring5r.py').read().split("W=Image.new")[0])
W=Image.new('RGB',(1500,520),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'The three rings, awake, laid flat and nested at their real sizes: inner, middle and outer share the same band and groove.',fill=(0,0,0))
s=Scene(ROOT,scale=9,size=(760,500),centre=(8,8,8),yaw=-20,pitch=50)
for n in range(3):
    for half in (0,1): s.model(f'{V2}/block/ring2_{n}_{half}_lit.json',V2,move=rot_y(11.25*half))
W.paste(ao_image(s),(370,20))
W.save('/mnt/project-files/aof-previews/industry/rework/batch4a_rings_three.png'); print('ok')

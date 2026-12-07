from PIL import Image, ImageDraw, ImageFont
U='/mnt/user-data/uploads/'
G={
 'tree_houses':['1cc1c520-image.jpg','bda30600-image.jpg','e72da1e9-image.jpg','ce3d2131-image.jpg','2fb2ed1b-image.jpg'],
 'underwater':['176848f4-image.jpg','78304b86-image.jpg','4991404f-image.jpg','dd856067-image.jpg','241f51eb-image.jpg','915a095c-image.jpg'],
 'castles':['ede0dc61-image.jpg','94db938c-image.jpg','7e926f3d-image.jpg','75c076d2-image.png','b15f6c5c-image.jpg'],
 'interiors':['49a8456e-image.jpg','4d6e0b31-image.jpg','bc276db7-image.jpg','a750a083-image.png','2b4baf1f-image.jpg' if False else 'bc276db7-image.jpg'],
}
G['interiors']=['49a8456e-image.jpg','4d6e0b31-image.jpg','ede0dc61-image.jpg','94db938c-image.jpg','a750a083-image.png']
G['castles']=['7e926f3d-image.jpg','75c076d2-image.png','b15f6c5c-image.jpg','bc276db7-image.jpg']
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',30); f2=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',18)
TITLE={'tree_houses':'Feywood tree houses','underwater':'Vel\'Mara: the sunken city','castles':'Castles of the old kingdom','interiors':'Interiors and lighting'}
for k,files in G.items():
    ims=[Image.open(U+f).convert('RGB') for f in files]
    # crop phone screenshot chrome
    ims=[im.crop((0,int(im.height*0.08),im.width,int(im.height*0.9))) if im.height>2*im.width else im for im in ims]
    H=360; row=[im.resize((int(im.width*H/im.height),H)) for im in ims]
    W=sum(r.width for r in row)+12*(len(row)+1)
    allpx=Image.new('RGB',(sum(r.width for r in row),H)); x=0
    for r in row: allpx.paste(r,(x,0)); x+=r.width
    small=allpx.resize((400,110)); px=list(small.getdata())
    if k!='underwater': px=[p for p in px if not (p[2]>p[0]+25 and sum(p)>380) and not (sum(p)>690)]
    tmp=Image.new('RGB',(len(px),1)); tmp.putdata(px)
    pal=tmp.quantize(10,method=Image.Quantize.MEDIANCUT).getpalette()[:30]
    cols=[tuple(pal[i:i+3]) for i in range(0,30,3)]
    cols.sort(key=lambda c:0.3*c[0]+0.59*c[1]+0.11*c[2])
    board=Image.new('RGB',(max(W,900),H+150),(20,21,26)); d=ImageDraw.Draw(board)
    d.text((14,10),TITLE[k],font=F,fill=(240,226,190))
    x=12
    for r in row: board.paste(r,(x,56)); x+=r.width+12
    for i,c in enumerate(cols):
        d.rectangle([14+i*64,H+70,14+i*64+56,H+126],fill=c); d.text((14+i*64,H+128),'#%02X%02X%02X'%c,font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11),fill=(170,170,170))
    board.save(f'/tmp/mood/{k}.jpg',quality=86)
    print(k,board.size)

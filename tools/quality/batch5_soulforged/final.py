from PIL import Image, ImageDraw, ImageFont
import sf, h2, c2, lb2, w2, s3, st3
P=sf.PIECES
S='/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/item/'
font=ImageFont.load_default()
items=[('Helmet','helmet','stormforged_helmet'),('Chestplate','chestplate','stormforged_chestplate'),('Leggings','leggings','stormforged_leggings'),('Boots','boots','stormforged_boots'),
       ('Soul Scythe','scythe3','stormforged_sword'),('Gravecaller Staff (frame 1 of 12)','staff3','stormforged_axe'),('Wailing Bow','bow','stormforged_bow'),('Bone Ward (front)','shield_face',None),('Soulforged Ingot','ingot16',None)]
sc=8; cell=32*sc+24
W=cell*5; H=(32*sc+60+170)*2
out=Image.new('RGBA',(W,H),(139,139,139,255)); d=ImageDraw.Draw(out)
for n,(label,key,storm) in enumerate(items):
    i=n%5; oy=(n//5)*(32*sc+230)
    im=sf.img(P[key]); w,h=im.size
    big=im.resize((w*(256//w),h*(256//w)),Image.NEAREST)
    out.paste(big,(i*cell+12,30+oy),big)
    d.text((i*cell+12,8+oy),label,fill=(255,255,255,255),font=font)
    y0=32*sc+50+oy
    # inventory slot look at true size and 2x
    for k,(s2,off) in enumerate(((1,0),(2,60))):
        slot=36*s2//1
        x=i*cell+12+off; d.rectangle([x,y0,x+18*s2*2-1 if False else x+ (18 if w==16 else 34)*s2,y0+(18 if w==16 else 34)*s2],fill=(139,139,139,255),outline=(55,55,55,255))
        t=im.resize((w*s2,h*s2),Image.NEAREST); out.paste(t,(x+s2,y0+s2),t)
    if storm:
        st=Image.open(S+storm+'.png').convert('RGBA').crop((0,0,32,32))
        out.paste(st,(i*cell+12,y0+80),st); st2=st.resize((64,64),Image.NEAREST); out.paste(st2,(i*cell+60,y0+80),st2)
        d.text((i*cell+130,y0+100),'Stormforged',fill=(230,230,230,255),font=font)
out.save(__import__('sys').argv[1] if len(__import__('sys').argv)>1 else '/tmp/soulforged_v2.png'); print(out.size)

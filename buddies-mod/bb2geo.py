import json, base64, sys, os
src,out,name=sys.argv[1],sys.argv[2],sys.argv[3]
d=json.load(open(src))
W,H=d["resolution"]["width"],d["resolution"]["height"]
els={e["uuid"]:e for e in d["elements"]}
GROUPS={g["uuid"]:g for g in d.get("groups",[])}   # Blockbench 5 keeps group data apart from the outliner
bones=[]
def neg(v): return [-v[0],v[1],v[2]]
def r3(v): return [round(x,4) for x in v]
def cube(e):
    f,t=e["from"],e["to"]; inf=e.get("inflate",0)
    c={"origin":r3([-t[0],f[1],f[2]]),"size":r3([t[0]-f[0],t[1]-f[1],t[2]-f[2]])}
    if inf: c["inflate"]=inf
    rot=e.get("rotation",[0,0,0])
    if any(rot):
        c["pivot"]=r3(neg(e.get("origin",[0,0,0]))); c["rotation"]=r3([-rot[0],-rot[1],rot[2]])
    uv={}
    for k,fc in e.get("faces",{}).items():
        if fc.get("texture") is None: continue
        u=fc["uv"]
        if k in ("up","down"): uv[k]={"uv":r3([u[2],u[3]]),"uv_size":r3([u[0]-u[2],u[1]-u[3]])}
        else: uv[k]={"uv":r3([u[0],u[1]]),"uv_size":r3([u[2]-u[0],u[3]-u[1]])}
    c["uv"]=uv
    if e.get("mirror_uv"): c["mirror"]=True
    return c
def walk(node,parent):
    node={**GROUPS.get(node.get("uuid"),{}),**node}
    b={"name":node["name"],"pivot":r3(neg(node.get("origin",[0,0,0])))}
    if parent: b["parent"]=parent
    rot=node.get("rotation",[0,0,0])
    if any(rot): b["rotation"]=r3([-rot[0],-rot[1],rot[2]])
    cubes=[]
    for ch in node.get("children",[]):
        if isinstance(ch,str):
            if ch in els and els[ch].get("type","cube")=="cube" and els[ch].get("export",True): cubes.append(cube(els[ch]))
        else: walk(ch,node["name"])
    if cubes: b["cubes"]=cubes
    bones.append(b)
for n in d["outliner"]:
    if isinstance(n,dict): walk(n,None)
geo={"format_version":"1.12.0","minecraft:geometry":[{"description":{"identifier":"geometry."+name,"texture_width":W,"texture_height":H,
     "visible_bounds_width":4,"visible_bounds_height":3.5,"visible_bounds_offset":[0,1.25,0]},"bones":bones}]}
os.makedirs(out+"/geo",exist_ok=True); os.makedirs(out+"/animations",exist_ok=True); os.makedirs(out+"/textures/entity",exist_ok=True)
json.dump(geo,open(f"{out}/geo/{name}.geo.json","w"))
# animations
anims={}
for a in d.get("animations",[]):
    A={"loop":True if a.get("loop")=="loop" else ("hold_on_last_frame" if a.get("loop")=="hold" else False),"animation_length":a.get("length",1)}
    bo={}
    for uid,an in (a.get("animators") or {}).items():
        bn=an.get("name"); 
        if an.get("type","bone")!="bone": continue
        ch={}
        for kf in an.get("keyframes",[]):
            c=kf["channel"]; dp=kf["data_points"][0]
            def val(v):
                try: return float(v)
                except: return v
            vec=[val(dp.get("x",0)),val(dp.get("y",0)),val(dp.get("z",0))]
            t=str(round(kf["time"],4))
            interp=kf.get("interpolation","linear")
            entry=vec if interp=="linear" else ({"post":vec,"lerp_mode":"catmullrom"} if interp=="catmullrom" else {"pre":vec,"post":vec})
            ch.setdefault(c,{})[t]=entry
        if ch: bo[bn]=ch
    A["bones"]=bo
    anims[a["name"]]=A
json.dump({"format_version":"1.8.0","animations":anims},open(f"{out}/animations/{name}.animation.json","w"))
for t in d["textures"]:
    data=t["source"].split(",",1)[1]
    open(f"{out}/textures/entity/{name}.png","wb").write(base64.b64decode(data)); break
print(len(bones),"bones",sum(len(b.get("cubes",[])) for b in bones),"cubes",list(anims))

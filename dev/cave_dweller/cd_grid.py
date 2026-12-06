# Render ortho side/front/top views of the GLB in model px (feet at z=0) with a grid: every 4 px grey, every 8 px blue, 0 red.
import bpy, numpy as np, os, sys
from mathutils import Vector
out = sys.argv[sys.argv.index("--")+1]
o=[o for o in bpy.data.objects if o.type=="MESH"][0]
n=len(o.data.vertices); co=np.empty(n*3,np.float32); o.data.vertices.foreach_get("co",co); P=co.reshape(-1,3)
z0=P[:,2].min(); K=32/(P[:,2].max()-z0)
o.location=(0,0,-z0*K); o.scale=(K,K,K)          # now 1 Blender unit = 1 px
sc=bpy.context.scene; sc.render.engine="BLENDER_EEVEE"; R=6; 
w=bpy.data.worlds.new("W"); sc.world=w; w.use_nodes=True; w.node_tree.nodes["Background"].inputs[0].default_value=(0.75,0.75,0.78,1)
sun=bpy.data.objects.new("S",bpy.data.lights.new("S","SUN")); sun.data.energy=3; sc.collection.objects.link(sun); sun.rotation_euler=(0.8,0.2,0.5)
cam=bpy.data.objects.new("C",bpy.data.cameras.new("C")); sc.collection.objects.link(cam); sc.camera=cam; cam.data.type="ORTHO"
views={"side":((60,0,16),(1,0,0),(-28,28),(-2,34)),"front":((0,-60,16),(0,-1,0),(-22,22),(-2,34)),"top":((0,0,80),(0,0,1),(-22,22),(-28,28))}
for name,(loc,d,(a0,a1),(b0,b1)) in views.items():
    W_=(a1-a0)*R; H=(b1-b0)*R; sc.render.resolution_x,sc.render.resolution_y=W_,H
    cam.data.ortho_scale=max(a1-a0,b1-b0)
    cam.location=loc
    if name=="side": cam.location=(60,(a0+a1)/2,(b0+b1)/2)
    if name=="front": cam.location=((a0+a1)/2,-60,(b0+b1)/2)
    if name=="top": cam.location=((a0+a1)/2,(b0+b1)/2,80)
    tgt=Vector(cam.location)-Vector(d)*10
    up="Y" if name!="top" else "Y"
    cam.rotation_euler=(tgt-Vector(cam.location)).to_track_quat("-Z","Y").to_euler()
    if name=="top": cam.rotation_euler=(0,0,0)
    p=os.path.join(out,"grid_%s.png"%name); sc.render.filepath=p; bpy.ops.render.render(write_still=True)
    im=bpy.data.images.load(p); px=np.array(im.pixels[:]).reshape(H,W_,4)
    for v in range(a0,a1+1):
        if v%4: continue
        # horizontal axis value v -> column; side view: right = +Y
        c=int((v-a0)*R)
        if name=="side": c=int((v-a0)*R)
        if 0<=c<W_: px[:,c,:3]=(1,0,0) if v==0 else ((0,0,1) if v%8==0 else (0.4,0.4,0.4))
    for v in range(b0,b1+1):
        if v%4: continue
        r=int((v-b0)*R)
        if 0<=r<H: px[r,:,:3]=(1,0,0) if v==0 else ((0,0,1) if v%8==0 else (0.4,0.4,0.4))
    im.pixels[:]=px.ravel(); im.save(); print("GRID",name,W_,H)

# Dump the decimated Cave Dweller mesh (px units, feet at z=0, front=-Y) with UVs and material per triangle to data/mesh.npz
import bpy, numpy as np, os
o=[o for o in bpy.data.objects if o.type=="MESH"][0]; me=o.data
n=len(me.vertices); co=np.empty(n*3,np.float32); me.vertices.foreach_get("co",co); P=co.reshape(-1,3)
lo=P.min(0); K=32/(P[:,2].max()-lo[2]); Q=(P-[0,0,lo[2]])*K
me.calc_loop_triangles(); T=len(me.loop_triangles)
tri=np.empty(T*3,np.int32); me.loop_triangles.foreach_get("vertices",tri)
loops=np.empty(T*3,np.int32); me.loop_triangles.foreach_get("loops",loops)
mat=np.empty(T,np.int32); me.loop_triangles.foreach_get("material_index",mat)
uv=np.empty(len(me.loops)*2,np.float32); me.uv_layers.active.data.foreach_get("uv",uv); uv=uv.reshape(-1,2)
imgs=[]
for m in me.materials:
    im=""
    if m and m.use_nodes:
        for nd in m.node_tree.nodes:
            if nd.type=="TEX_IMAGE" and nd.image:
                for l in nd.outputs[0].links:
                    if l.to_socket.name in ("Base Color",): im=nd.image.name
    imgs.append(im)
print("MATS",[m.name for m in me.materials],imgs)
out=os.path.join(os.path.dirname(bpy.data.filepath),"..","data","mesh.npz")
np.savez_compressed(out,V=Q.astype(np.float32),T=tri.reshape(-1,3),UV=uv[loops].reshape(-1,3,2),M=mat,imgs=np.array(imgs))
print("DUMP",len(Q),T)

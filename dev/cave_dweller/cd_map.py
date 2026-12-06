import bpy, numpy as np, sys
o=[o for o in bpy.data.objects if o.type=="MESH"][0]; me=o.data
n=len(me.vertices); co=np.empty(n*3,np.float32); me.vertices.foreach_get("co",co); P=co.reshape(-1,3)
lo=P.min(0); print("lo",lo,"hi",P.max(0))
K=32/(P[:,2].max()-lo[2]); Q=(P-[0,0,lo[2]])*K   # px, feet at 0
print("px extents", Q.min(0), Q.max(0))
def amap(a,b,title,step=2):
    A=Q[:,a]; B=Q[:,b]; a0,a1=int(np.floor(A.min())),int(np.ceil(A.max())); b0,b1=int(np.floor(B.min())),int(np.ceil(B.max()))
    print(title, "cols",a0,"..",a1,"rows",b1,"..",b0)
    g=np.zeros(((b1-b0)//step+1,(a1-a0)//step+1),int)
    np.add.at(g,(((b1-B)//step).astype(int),((A-a0)//step).astype(int)),1)
    for r,row in enumerate(g): print("%4d "%(b1-r*step)+"".join("#" if v>20 else ("+" if v>3 else ".") for v in row))
amap(1,2,"SIDE (y across, z up)")
amap(0,2,"FRONT (x across, z up)")
amap(0,1,"TOP (x across, y down rows)")

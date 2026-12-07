"""Read the Meshy GLB directly (no Blender): positions, triangles, UVs and the base colour texture exactly as Meshy
made them. Writes data/mesh.npz (px units: feet at z=0, 32 px tall, front = -Y, Z up) and data/basecolor.<ext>.
py -3 cd_glb.py meshy/cave_dweller.glb"""
import sys, os, json, struct, numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
f = open(sys.argv[1], "rb"); magic, ver, total = struct.unpack("<III", f.read(12))
L, _ = struct.unpack("<II", f.read(8)); J = json.loads(f.read(L))
L2, _ = struct.unpack("<II", f.read(8)); BIN = f.read(L2)
CT = {5126: np.float32, 5125: np.uint32, 5123: np.uint16, 5121: np.uint8}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}
def acc(i):
    a = J["accessors"][i]; bv = J["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0); nc = NC[a["type"]]; dt = np.dtype(CT[a["componentType"]])
    stride = bv.get("byteStride", 0)
    if stride and stride != nc * dt.itemsize:           # interleaved (Meshy v2: position/normal/uv share one stream)
        raw = np.frombuffer(BIN, np.uint8, stride * (a["count"] - 1) + nc * dt.itemsize, off)
        rows = np.lib.stride_tricks.as_strided(raw, (a["count"], nc * dt.itemsize), (stride, 1))
        return np.ascontiguousarray(rows).view(dt).reshape(a["count"], nc)
    return np.frombuffer(BIN, dt, a["count"] * nc, off).reshape(a["count"], -1)
p = J["meshes"][0]["primitives"][0]
P = acc(p["attributes"]["POSITION"]).astype(np.float64); UV = acc(p["attributes"]["TEXCOORD_0"]).astype(np.float32)
T = acc(p["indices"]).reshape(-1, 3).astype(np.int64)
M = np.array(J["nodes"][0].get("matrix", np.eye(4).ravel().tolist())).reshape(4, 4).T
P = P @ M[:3, :3].T + M[:3, 3]
B = np.stack([P[:, 0], -P[:, 2], P[:, 1]], 1)                  # glTF Y-up -> Z-up, front = -Y
K = 32.0 / (B[:, 2].max() - B[:, 2].min()); B[:, 2] -= B[:, 2].min(); B *= K
mat = J["materials"][p.get("material", 0)]; ti = mat["pbrMetallicRoughness"]["baseColorTexture"]["index"]
img = J["images"][J["textures"][ti]["source"]]; bv = J["bufferViews"][img["bufferView"]]
ext = "jpg" if "jpeg" in img["mimeType"] else "png"
os.makedirs(os.path.join(HERE, "data"), exist_ok=True)
open(os.path.join(HERE, "data", "basecolor." + ext), "wb").write(BIN[bv.get("byteOffset", 0): bv.get("byteOffset", 0) + bv["byteLength"]])
np.savez(os.path.join(HERE, "data", "mesh.npz"), V=B.astype(np.float32), T=T, UV=UV[T], tex=np.array("basecolor." + ext))
print("GLB", len(B), "verts", len(T), "tris", "px extents", B.min(0).round(2), B.max(0).round(2), "texture", ext)

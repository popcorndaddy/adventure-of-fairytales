"""Blender stills for comparing the block model with the Meshy model, same cameras and lights.
  blender -b model.blend --python cd_views.py -- out.png [action frame]     (a geckolib_blender import, rest pose by default)
  blender -b --python cd_views.py -- out.png --mesh                          (the Meshy model itself, from data/mesh.npz)
Writes one strip: 3/4 front, front, side, back, head close-up."""
import bpy, sys, os
import numpy as np
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
args = sys.argv[sys.argv.index("--") + 1:]
out = os.path.abspath(args[0])
scene = bpy.context.scene
if "--mesh" in args:
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o)
    d = np.load(os.path.join(HERE, "data", "mesh.npz"))
    V = d["V"].astype(np.float64) / 16.0; T = d["T"]; UV = d["UV"].reshape(-1, 2)
    me = bpy.data.meshes.new("meshy")
    me.vertices.add(len(V)); me.vertices.foreach_set("co", V.ravel())
    me.loops.add(T.size); me.loops.foreach_set("vertex_index", T.ravel().astype(np.int32))
    me.polygons.add(len(T)); me.polygons.foreach_set("loop_start", np.arange(0, T.size, 3, dtype=np.int32))
    me.polygons.foreach_set("loop_total", np.full(len(T), 3, np.int32))
    uvl = me.uv_layers.new(); uv = UV.copy(); uv[:, 1] = 1 - uv[:, 1]; uvl.data.foreach_set("uv", uv.ravel())
    me.update(); me.validate()
    for p in me.polygons:
        p.use_smooth = True
    ob = bpy.data.objects.new("meshy", me); scene.collection.objects.link(ob)
    mat = bpy.data.materials.new("m"); mat.use_nodes = True
    nt = mat.node_tree; bsdf = nt.nodes["Principled BSDF"]; tx = nt.nodes.new("ShaderNodeTexImage")
    tx.image = bpy.data.images.load(os.path.join(HERE, "data", str(d["tex"])))
    nt.links.new(tx.outputs["Color"], bsdf.inputs["Base Color"]); bsdf.inputs["Roughness"].default_value = 0.8
    me.materials.append(mat)
else:
    rig = next((o for o in bpy.data.objects if o.type == "ARMATURE"), None)
    if rig is not None:
        if len(args) >= 3:
            rig.animation_data.action = bpy.data.actions[args[1]]; scene.frame_set(int(args[2]))
        else:
            if rig.animation_data:
                rig.animation_data.action = None
            for pb in rig.pose.bones:
                pb.location = (0, 0, 0); pb.rotation_euler = (0, 0, 0); pb.rotation_quaternion = (1, 0, 0, 0); pb.scale = (1, 1, 1)
            scene.frame_set(0)
    for m in bpy.data.materials:                    # same matte look as the Meshy render
        if m.use_nodes:
            b = next((n for n in m.node_tree.nodes if n.type == "BSDF_PRINCIPLED"), None)
            if b:
                b.inputs["Roughness"].default_value = 0.8
for o in [o for o in bpy.data.objects if o.type in ("LIGHT", "CAMERA")]:
    bpy.data.objects.remove(o)
scene.render.engine = "BLENDER_EEVEE"
scene.view_settings.view_transform = "Standard"
w = bpy.data.worlds.new("W"); scene.world = w; w.use_nodes = True
w.node_tree.nodes["Background"].inputs[0].default_value = (0.22, 0.22, 0.24, 1); w.node_tree.nodes["Background"].inputs[1].default_value = 0.6
for name, e, loc in (("Key", 3.0, (4, -6, 8)), ("Fill", 1.5, (-6, -3, 3)), ("Back", 1.5, (0, 8, 6))):
    L = bpy.data.lights.new(name, "SUN"); L.energy = e
    o = bpy.data.objects.new(name, L); scene.collection.objects.link(o); o.location = loc
    o.rotation_euler = (Vector((0, 0, 1)) - Vector(loc)).to_track_quat("-Z", "Y").to_euler()
cam = bpy.data.objects.new("Cam", bpy.data.cameras.new("Cam")); scene.collection.objects.link(cam); scene.camera = cam
TW, TH = 520, 600
scene.render.resolution_x, scene.render.resolution_y = TW, TH
VIEWS = [((0.7, -1, 0.35), 1.05, 5.2), ((0, -1, 0.08), 1.0, 5.0), ((1, 0, 0.1), 1.0, 5.4), ((-0.3, 1, 0.3), 1.0, 5.0),
         ((0.45, -1, 0.25), 1.55, 2.3)]
if os.environ.get("CD_FACE"):
    VIEWS = [((0.0, -1, 0.15), 1.5, 1.6), ((0.6, -1, 0.1), 1.5, 1.6)]
tiles = []
tmp = os.path.join(os.path.dirname(out), "_v.png")
for dirn, tz, dist in VIEWS:
    c = Vector((0, 0, tz))
    cam.location = c + Vector(dirn).normalized() * dist; cam.data.lens = 50
    cam.rotation_euler = (c - cam.location).to_track_quat("-Z", "Y").to_euler()
    scene.render.filepath = tmp; bpy.ops.render.render(write_still=True)
    im = bpy.data.images.load(tmp); a = np.empty(TW * TH * 4, dtype=np.float32); im.pixels.foreach_get(a)
    tiles.append(a.reshape(TH, TW, 4)); bpy.data.images.remove(im)
img = bpy.data.images.new("v", TW * len(tiles), TH, alpha=False)
img.pixels.foreach_set(np.concatenate(tiles, axis=1).ravel()); img.filepath_raw = out; img.file_format = "PNG"; img.save()
os.remove(tmp)
print("VIEWS_OK", out)

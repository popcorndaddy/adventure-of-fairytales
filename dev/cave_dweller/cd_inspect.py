# Import the Meshy GLB, decimate it into work.blend, report its size and render 4 reference views.
import bpy, sys, os, math
from mathutils import Vector
a = sys.argv[sys.argv.index("--")+1:]; glb, out = a[0], a[1]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=glb)
meshes = [o for o in bpy.data.objects if o.type == "MESH"]
for o in meshes:
    print("MESH", o.name, len(o.data.vertices), len(o.data.polygons), [m.name for m in o.data.materials], o.dimensions[:])
for img in bpy.data.images: print("IMG", img.name, img.size[:])
bpy.context.view_layer.update()
pts = [o.matrix_world @ Vector(c) for o in meshes for c in o.bound_box]
lo = Vector((min(p.x for p in pts), min(p.y for p in pts), min(p.z for p in pts))); hi = Vector((max(p.x for p in pts), max(p.y for p in pts), max(p.z for p in pts)))
print("BOUNDS", lo[:], hi[:])
o = meshes[0]
bpy.context.view_layer.objects.active = o; o.select_set(True)
for m in meshes[1:]: m.select_set(True)
if len(meshes) > 1: bpy.ops.object.join()
o = bpy.context.view_layer.objects.active
bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
d = o.modifiers.new("dec", "DECIMATE"); d.ratio = min(1.0, 300000 / max(1, len(o.data.polygons)))
bpy.ops.object.modifier_apply(modifier="dec")
print("DECIMATED", len(o.data.polygons))
for img in bpy.data.images:
    if img.size[0] > 0 and img.packed_file:
        img.filepath_raw = os.path.join(os.path.dirname(out), img.name.replace(" ", "_") + ".png"); img.file_format = "PNG"; img.save()
bpy.ops.wm.save_as_mainfile(filepath=out)
sc = bpy.context.scene; sc.render.engine = "BLENDER_EEVEE"; sc.render.resolution_x, sc.render.resolution_y = 700, 900
w = bpy.data.worlds.new("W"); sc.world = w; w.use_nodes = True; w.node_tree.nodes["Background"].inputs[0].default_value = (0.6, 0.6, 0.65, 1); w.node_tree.nodes["Background"].inputs[1].default_value = 1.5
sun = bpy.data.objects.new("S", bpy.data.lights.new("S", "SUN")); sun.data.energy = 3; sc.collection.objects.link(sun); sun.rotation_euler = (0.8, 0.2, 0.5)
cam = bpy.data.objects.new("C", bpy.data.cameras.new("C")); sc.collection.objects.link(cam); sc.camera = cam
cam.data.type = "ORTHO"; c = (lo + hi) / 2; size = max(hi - lo) * 1.1; cam.data.ortho_scale = size
for name, v in (("front", (0, -1, 0)), ("side", (1, 0, 0)), ("back", (0, 1, 0)), ("threeq", (0.7, -0.7, 0.25))):
    cam.location = c + Vector(v).normalized() * size * 3
    cam.rotation_euler = (c - cam.location).to_track_quat("-Z", "Y").to_euler()
    sc.render.filepath = os.path.join(os.path.dirname(out), "..", "preview", "ref_%s.png" % name); bpy.ops.render.render(write_still=True)

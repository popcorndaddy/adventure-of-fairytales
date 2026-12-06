"""Render the imported Cave Dweller (.blend from geckolib_blender import): stills or an animation reel (mp4, 20 fps).
blender -b cd.blend --python cd_render.py -- stills <outdir>
blender -b cd.blend --python cd_render.py -- reel <out.mp4> name[:repeats[:label]],..."""
import bpy, sys, os, math
from mathutils import Vector
a = sys.argv[sys.argv.index("--") + 1:]
mode = a[0]; out = os.path.abspath(a[1])
sc = bpy.context.scene
sc.render.engine = "BLENDER_EEVEE"
sc.render.resolution_x, sc.render.resolution_y = 960, 640
w = bpy.data.worlds.new("W"); sc.world = w; w.use_nodes = True
bg = w.node_tree.nodes["Background"]; bg.inputs[0].default_value = (0.03, 0.03, 0.045, 1); bg.inputs[1].default_value = 1.0
# cave floor
bpy.ops.mesh.primitive_plane_add(size=30); fl = bpy.context.object
m = bpy.data.materials.new("floor"); m.use_nodes = True; m.node_tree.nodes["Principled BSDF"].inputs[0].default_value = (0.09, 0.09, 0.1, 1); fl.data.materials.append(m)
def light(name, typ, loc, energy, col=(1, 1, 1), size=1):
    L = bpy.data.lights.new(name, typ); L.energy = energy; L.color = col
    if typ == "AREA": L.size = size
    o = bpy.data.objects.new(name, L); sc.collection.objects.link(o); o.location = loc
    o.rotation_euler = (Vector((0, 0, 1)) - Vector(loc)).to_track_quat("-Z", "Y").to_euler(); return o
light("key", "AREA", (-3, -4, 4), 900, (1.0, 0.85, 0.75), 3)
light("rim", "AREA", (3, 4, 3), 700, (0.55, 0.45, 1.0), 3)
light("fill", "AREA", (4, -3, 1.5), 150, (0.8, 0.8, 1), 4)
cam = bpy.data.objects.new("C", bpy.data.cameras.new("C")); sc.collection.objects.link(cam); sc.camera = cam
cam.data.lens = 50
def aim(pos, tgt=(0, 0, 1.0)):
    cam.location = pos; cam.rotation_euler = (Vector(tgt) - Vector(pos)).to_track_quat("-Z", "Y").to_euler()
rig = next(o for o in bpy.data.objects if o.type == "ARMATURE")
if mode == "stills":
    os.makedirs(out, exist_ok=True)
    act = bpy.data.actions[a[2]] if len(a) > 2 else None
    if act: rig.animation_data.action = act
    sc.frame_set(int(a[3]) if len(a) > 3 else 0)
    for n, p in (("front", (0, -7, 1.6)), ("side", (7, 0, 1.4)), ("threeq", (4.5, -5.5, 2.4)), ("back", (-4, 5.5, 2.2))):
        aim(p); sc.render.filepath = os.path.join(out, "cd_%s.png" % n); bpy.ops.render.render(write_still=True)
else:
    seq = [s.split(":") for s in a[2].split(",")]
    rig.animation_data.action = None
    tr = rig.animation_data.nla_tracks.new(); f = 0; marks = []
    for s in seq:
        act = bpy.data.actions[s[0]]; rep = int(s[1]) if len(s) > 1 else 1
        L = act.frame_range[1] - act.frame_range[0]
        st = tr.strips.new(s[0] + str(f), int(f), act); st.repeat = rep
        marks.append((f, s[2] if len(s) > 2 else s[0].upper())); f += L * rep + 8
    sc.frame_start, sc.frame_end = 0, int(f)
    sc.render.fps = 20
    if hasattr(sc.render.image_settings, "media_type"):
        sc.render.image_settings.media_type = "VIDEO"
    sc.render.image_settings.file_format = "FFMPEG"; sc.render.ffmpeg.format = "MPEG4"; sc.render.ffmpeg.codec = "H264"
    sc.render.ffmpeg.constant_rate_factor = "HIGH"
    # slow orbit
    cam.animation_data_create()
    for fr in range(0, int(f) + 1, 10):
        ang = -1.0 + 1.3 * math.sin(fr / max(1, f) * math.pi * 2)
        aim((9 * math.sin(ang), -9 * math.cos(ang), 2.2), (0, 0, 1.2)); cam.keyframe_insert("location", frame=fr); cam.keyframe_insert("rotation_euler", frame=fr)
    # labels
    for i, (fr, txt) in enumerate(marks):
        bpy.ops.object.text_add(); t = bpy.context.object; t.data.body = txt; t.data.size = 0.25
        t.parent = cam; t.location = (-1.55, 0.95, -5); t.rotation_euler = (0, 0, 0)
        tm = bpy.data.materials.new("t"); tm.use_nodes = True; nd = tm.node_tree.nodes["Principled BSDF"]
        nd.inputs["Emission Color"].default_value = (1, 1, 1, 1); nd.inputs["Emission Strength"].default_value = 3; t.data.materials.append(tm)
        nxt = marks[i + 1][0] if i + 1 < len(marks) else f + 1
        for fr2, hide in ((0, True), (fr, False), (nxt, True)):
            t.hide_render = hide; t.keyframe_insert("hide_render", frame=fr2)
    if len(a) > 3:                                   # check frames: PNG stills of the sequence at these frames
        sc.render.image_settings.media_type = "IMAGE"
        sc.render.image_settings.file_format = "PNG"; os.makedirs(out, exist_ok=True)
        for fr in [int(q) for q in a[3].split(",")]:
            sc.frame_set(fr); sc.render.filepath = os.path.join(out, "f%04d.png" % fr); bpy.ops.render.render(write_still=True)
    else:
        sc.render.filepath = out
        bpy.ops.render.render(animation=True)
print("RENDER_OK")

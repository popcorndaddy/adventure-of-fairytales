"""3D looks at batch 7's working decor (zview, the real model json and textures), each beside vanilla's barrel or
lantern for size, plus the moving parts posed at a few moments of their motion. Preview only.
    python3 work_preview.py /tmp/vanilla/tex  ->  /tmp/dr/work_*.png"""
import math, sys
from pathlib import Path
from PIL import Image, ImageDraw
ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "tools/industry_art/zview"))
import zview as zv
VT = Path(sys.argv[1])
MODELS = ROOT / "mysticalbees-mod/res/assets/mysticalbees/models"
ROOTS = {"minecraft": str(VT), "mysticalbees": str(ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures")}
VMODELS = Path("/tmp/vanilla/models")

def M(n): return str(MODELS / f"block/{n}.json")

def scene(parts, size=(300, 340), scale=13, centre=(8, 8, 8), yaw=40, pitch=28):
    s = zv.Scene(ROOTS, scale=scale, size=size, centre=centre, yaw=yaw, pitch=pitch)
    for name, move in parts: s.model(M(name), str(MODELS), move=move)
    return s.image()

def tr(dx=0, dy=0, dz=0): return lambda p: (p[0] + dx, p[1] + dy, p[2] + dz)
def chain(*fs):
    def g(p):
        for f in fs: p = f(p)
        return p
    return g
def ry(deg, cx=8, cz=8): return zv.rot_y(deg, cx, cz)
def rx(deg, cy, cz):
    a = math.radians(deg)
    return lambda p: (p[0], cy + (p[1] - cy) * math.cos(a) - (p[2] - cz) * math.sin(a), cz + (p[1] - cy) * math.sin(a) + (p[2] - cz) * math.cos(a))
def rz(deg, cx, cy): return zv.rot_z(deg, cx, cy)

def label(im, t):
    d = ImageDraw.Draw(im); d.rectangle([0, 0, im.width, 16], fill=(40, 40, 40)); d.text((4, 2), t, fill="white"); return im

def row(ims, path):
    W = sum(i.width for i in ims) + 10 * (len(ims) + 1); H = max(i.height for i in ims) + 20
    out = Image.new("RGB", (W, H), (60, 60, 60)); x = 10
    for i in ims: out.paste(i, (x, 10)); x += i.width + 10
    out.save(path); print(path)

if __name__ == "__main__" and "--frames" not in sys.argv:
    shots = []
    shots.append(label(scene([("honey_tap", None), ("honey_tap_handle", None)]), "honey tap (shut)"))
    shots.append(label(scene([("honey_tap", None), ("honey_tap_handle", ry(90, 8, 12))]), "honey tap (open)"))
    shots.append(label(scene([("honey_pot", None)]), "honey pot"))
    shots.append(label(scene([("observation_hive", None)] + [("observation_bee", chain(rz(a, 8, 8), tr(dx, dy, 0))) for a, dx, dy in ((20, -3, 2), (130, 2, -3), (250, 3, 3))]), "observation hive"))
    shots.append(label(scene([("candle_rack", None)]), "candle rack"))
    row(shots, "/tmp/dr/work_a.png")
    shots = []
    shots.append(label(scene([("mead_keg", None), ("mead_keg_handle", None), ("mead_keg_bung", None)]), "mead keg"))
    shots.append(label(scene([("hand_honey_spinner", None), ("hand_honey_spinner_crank", None), ("hand_honey_spinner_basket", ry(20))], centre=(8, 9, 8)), "hand honey spinner"))
    chime = [("comb_wind_chime", None)]
    for i, L in enumerate((5, 7, 6, 8, 6)):
        a = math.radians(i * 72); x, z = 8 + 2.25 * math.cos(a), 8 + 2.25 * math.sin(a)
        sw = 14 * math.sin(i * 1.7)
        chime.append(("comb_wind_chime_piece", chain(tr(x - 8, -L - 2.5, z - 8), rx(sw, 13.5, z))))
        chime.append(("comb_wind_chime_string", chain(lambda p, L=L: (p[0], 16 - (16 - p[1]) * (L + 0.5), p[2]), tr(x - 8, -2.5, z - 8), rx(sw, 13.5, z))))
    shots.append(label(scene(chime, centre=(8, 7, 8)), "comb wind chime"))
    shots.append(label(scene([("bee_weathervane_0", None), ("bee_weathervane_top_0", ry(-50))], centre=(8, 9, 8)), "weathervane, new"))
    shots.append(label(scene([("bee_weathervane_3", None), ("bee_weathervane_top_3", ry(60))], centre=(8, 9, 8)), "weathervane, oxidised"))
    row(shots, "/tmp/dr/work_b.png")
    shots = []
    shots.append(label(scene([("scarecrow_lower", None), ("scarecrow_body", tr(0, 16, 0)), ("scarecrow_head", tr(0, 16, 0))], size=(320, 460), scale=12, centre=(8, 16, 8)), "scarecrow"))
    shots.append(label(scene([("scarecrow_lower", None), ("scarecrow_body", chain(rz(6, 8, 0), tr(0, 16, 0))), ("scarecrow_head", chain(ry(35), rz(6, 8, 0), tr(0, 16, 0)))], size=(320, 460), scale=12, centre=(8, 16, 8)), "scarecrow, leaning, looking"))
    shots.append(label(scene([("hanging_hive_lamp_hanging", None)]), "hanging hive lamp"))
    shots.append(label(scene([("hanging_hive_lamp", None)]), "hive lamp, standing"))
    row(shots, "/tmp/dr/work_c.png")

def frames():
    """Frame strips of the moving parts, posed by the same curves anim_check.py checks."""
    import anim_check as ac
    tap = ac.tap(); bung = ac.bung(); crank, _ = ac.spinner()
    strips = []
    for f in (8, 14, 20, 26, 34, 60):
        strips.append(label(scene([("honey_tap", None), ("honey_tap_handle", ry(-tap[f], 8, 12))], size=(200, 220), scale=11), f"tap {f * ac.DT:.1f} ticks"))
    row(strips, "/tmp/dr/frames_tap.png"); strips = []
    for f in (0, 4, 8, 12, 18, 30):
        lift = bung[f]; tilt = 0
        strips.append(label(scene([("mead_keg", None), ("mead_keg_bung", tr(0, lift, 0))], size=(200, 220), scale=11), f"bung {f * ac.DT:.1f}t +{lift:.2f}px"))
    row(strips, "/tmp/dr/frames_bung.png"); strips = []
    for f in (0, 6, 12, 18, 24, 36):
        strips.append(label(scene([("hand_honey_spinner", None), ("hand_honey_spinner_crank", ry(crank[f])), ("hand_honey_spinner_basket", ry(crank[f] * 3))], size=(200, 230), scale=11, centre=(8, 9, 8)), f"crank {crank[f]:.0f} deg"))
    row(strips, "/tmp/dr/frames_spinner.png")

if __name__ == "__main__" and "--frames" in sys.argv: frames()

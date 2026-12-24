"""Nectar Still tonics (phase 7a): vanilla's own potion and splash potion bottles, recoloured (owner, 24 Dec: "the bottles
dont look exactly as vanilla does, which they need too ... just taking theirs and re coloring it").

Layer 0 is vanilla's bottle with the cork recoloured to honey wax, so a tonic reads as the still's; layer 1 is vanilla's own
potion_overlay, tinted in game by the tonic's colour exactly as vanilla tints potions. Read from the vanilla 1.20.1 assets
(sparse clone of InventivetalentDev/minecraft-assets, branch 1.20.1, at /home/user/ref/mcassets).

    python3 tools/quality/batch7/tonic_art.py            # preview
    python3 tools/quality/batch7/tonic_art.py --write    # into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")

VANILLA = Path("/home/user/ref/mcassets")
# vanilla's cork shades -> honey wax (warm and saturated in shadow, paler and yellower in light)
CORK = {(0xd4, 0x6d, 0x49): (0xf7, 0xc9, 0x4a), (0xa9, 0x47, 0x25): (0xd9, 0x95, 0x2a),
        (0x97, 0x37, 0x16): (0xa6, 0x62, 0x1c), (0xcc, 0xaf, 0xa5): (0xff, 0xf1, 0xa8)}


def vanilla(name: str) -> Image.Image:
    import subprocess, io
    data = subprocess.run(["git", "-C", str(VANILLA), "show", f"HEAD:assets/minecraft/textures/item/{name}.png"],
                          capture_output=True, check=True).stdout
    return Image.open(io.BytesIO(data)).convert("RGBA")


def recork(im: Image.Image) -> Image.Image:
    out = im.copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3] and p[:3] in CORK: px[x, y] = CORK[p[:3]] + (p[3],)
    return out


def bottle(splash: bool) -> Image.Image: return recork(vanilla("splash_potion" if splash else "potion"))
def overlay() -> Image.Image: return vanilla("potion_overlay")


def tint(liq: Image.Image, colour: int) -> Image.Image:
    r, g, b = (colour >> 16) & 255, (colour >> 8) & 255, colour & 255
    out = liq.copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3]: px[x, y] = (p[0] * r // 255, p[1] * g // 255, p[2] * b // 255, p[3])
    return out


def compose(splash, colour):
    im = Image.new("RGBA", (16, 16)); im.alpha_composite(tint(overlay(), colour)); im.alpha_composite(bottle(splash))
    return im


if __name__ == "__main__":
    if "--write" in sys.argv:
        bottle(False).save(TEX / "tonic.png"); overlay().save(TEX / "tonic_overlay.png")
        bottle(True).save(TEX / "splash_tonic.png"); overlay().save(TEX / "splash_tonic_overlay.png")
        print("written")
    else:
        colours = [0x7CC243, 0xF5B02E, 0xC9D6FF, 0x5FCBFF, 0xE8642C, 0x9FE3F5, 0x5DA132, 0x2A6F78, 0xD9A441, 0x8F6BFF]
        tmp = Path("/tmp/tonic_tiles"); tmp.mkdir(exist_ok=True)
        files = []
        for i, c in enumerate(colours):
            compose(False, c).save(tmp / f"t{i}.png"); files.append(str(tmp / f"t{i}.png"))
        sfiles = []
        for i, c in enumerate(colours[3:7]):
            compose(True, c).save(tmp / f"s{i}.png"); sfiles.append(str(tmp / f"s{i}.png"))
        ref = [f"/tmp/ref7a/{n}.png" for n in ("potion", "splash_potion", "honey_bottle")]
        import subprocess
        for gs, name in ((2, "tonic_slots_x2.png"), (6, "tonic_slots_x6.png")):
            subprocess.run([sys.executable, str(ROOT / "tools/quality/slot_preview.py"), f"/tmp/{name}", str(gs),
                            "vanilla=" + ",".join(ref), "tonics=" + ",".join(files[:5]), "tonics 2=" + ",".join(files[5:]),
                            "splash=" + ",".join(sfiles)], check=True)

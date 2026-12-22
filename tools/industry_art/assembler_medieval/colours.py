"""Three full colour options for the Assembler on the approved shape (owner, 21 Dec 21:49: "this thing needs a full color re
design"). Each option recolours every material of the hand-drawn atlas (textures.py), so the pixel work stays and only the
colours change. Option A matches the Reclaimer and the Sorting Station, so the workshop reads as one set.
    python3 colours.py <assets/aof_industry> <vanilla textures> <out.png>"""
import sys, os, json, shutil, tempfile, importlib.util
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('md', H + '/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
DRESSED = {'A': '1E2024', 'B': '2B2E33', 'C': '3A3E44', 'D': '4B4F56', 'E': '5E636A', 'm': '2B2E33', 'n': '3A3E44'}   # no moss
DEEPSLATE = {'A': '24242A', 'B': '33333B', 'C': '43434D', 'D': '55555F', 'E': '6A6A74', 'm': '33333B', 'n': '43434D'}
OPTIONS = {
    'A': ("Workshop set: dressed dark stone, black-iron boiler with brass seams, dark oak, violet sight-glass (matches the "
          "Reclaimer and Sorting Station)",
          {**DRESSED, 'U': '857F8A', 'R': '6A6570', 'S': '4E4A52', 'T': '38353B', 'v': '9A7A2E', 'w': 'D4AE4E',
           'K': '1E140C', 'L': '2A1C12', 'M': '3A2818', 'N': '4E3622', 'g': '2A1646', 'h': '3E2468', 'i': '7A4AC0', 'j': 'C8A8F0'}),
    'B': ("Brass and oak: cool deepslate, a polished brass boiler with dark iron bands, warm oak, amber sight-glass",
          {**DEEPSLATE, 'U': 'F0D27A', 'R': 'D4AE4E', 'S': 'A88638', 'T': '6E5520', 'v': '7A6028', 'w': 'B89040',
           'K': '4A3018', 'L': '6A4526', 'M': '8A5E34', 'N': 'A87A48', 'g': '5A2E0C', 'h': '8A4E14', 'i': 'D08A28', 'j': 'FFD27A'}),
    'C': ("Weathered copper: cool deepslate, an oxidised teal copper boiler with bare copper showing in the seams, dark oak, "
          "violet sight-glass",
          {**DEEPSLATE, 'U': '8ED0B8', 'R': '6CB89E', 'S': '52A28A', 'T': '2E6A5A', 'v': 'A0583A', 'w': 'C4774A', 'H': '8A4A2C', 'I': 'C4774A', 'J': 'E09A6A',
           'K': '1E140C', 'L': '2A1C12', 'M': '3A2818', 'N': '4E3622', 'g': '2A1646', 'h': '3E2468', 'i': '7A4AC0', 'j': 'C8A8F0'}),
}
if __name__ == '__main__':
    A, V, OUT = sys.argv[1:4]
    tiles = []
    for key, (text, pal) in OPTIONS.items():
        T = tempfile.mkdtemp(); shutil.copytree(A, T + '/a')
        saved = dict(MD.PAL); MD.PAL.update(pal)
        MD.build().save(T + '/a/textures/block/assembler_medieval.png'); MD.glass().save(T + '/a/textures/block/assembler_glass.png')
        MD.PAL.clear(); MD.PAL.update(saved)
        for yaw in (22, 200):
            s = Scene({'aof_industry': T + '/a/textures', 'minecraft': V}, 10, (700, 520), (8, 16, 8), yaw, 16)
            s.model(T + '/a/models/block/assembler_bottom.json', T + '/a/models')
            s.model(T + '/a/models/block/assembler_top.json', T + '/a/models', move=lambda p: (p[0], p[1] + 16, p[2]))
            tiles.append((key, text, yaw, s.image()))
    sheet = Image.new('RGB', (1400, 3 * 560), (139, 139, 139)); d = ImageDraw.Draw(sheet)
    for i, (key, text, yaw, im) in enumerate(tiles):
        r, c = divmod(i, 2); sheet.paste(im, (c * 700, r * 560))
        if c == 0: d.rectangle((0, r * 560 + 520, 1400, r * 560 + 560), fill=(60, 60, 60)); d.text((10, r * 560 + 532), f"Option {key}. {text}", fill=(240, 240, 240))
    sheet.save(OUT)

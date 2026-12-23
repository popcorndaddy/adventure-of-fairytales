"""Chapter 14 items, hand-placed grids. The Surveyor's Rod: a brass surveying rod bound twice in Runesteel, with a violet shard set
in a brass collar at its tip (it marks the Quarry's square). Studied first: vanilla blaze rod, spyglass and amethyst shard, for
how a diagonal rod and a small crystal read at 16 px. Outlines are each material's own darkest shade.
    python3 items.py <assets/aof_industry>      (writes textures/item)"""
import os, sys
from PIL import Image
PAL = {'1': '3E2C66', 'b': '6A4AA8', 'c': '9A72E0', 'd': 'E2D0FF',            # violet shard: edge, body, lit, glint
       '2': '5A3A16', '3': '9A6A26', '4': 'D29A3E', '5': 'F4D27E',            # brass: edge, shade, body, light
       '6': '1E2524', '7': '3A4644', '8': '5E6E6B', '9': '9AB0AA'}            # Runesteel bands
ROD = [
"..............1.",
".............1d1",
"..........344c1.",
".........3bcd4..",
".........4cdb2..",
".........4bb12..",
"........5422.2..",
".......542......",
"......986.......",
".....542........",
"....542.........",
"...986..........",
"..542...........",
".542............",
"332.............",
"................"]

def icon(grid):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), tuple(int(PAL[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im

if __name__ == "__main__":
    out = sys.argv[1] + '/textures/item'; os.makedirs(out, exist_ok=True)
    icon(ROD).save(f'{out}/surveyors_rod.png')

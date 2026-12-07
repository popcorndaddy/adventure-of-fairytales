"""Builds the animated textures and a preview GIF of ingots and ores next to their nearest look-alikes in the pack (GIF local only)."""
import importlib, items, ores, anim
from PIL import Image, ImageDraw, ImageFont
importlib.reload(items)
V = "/home/claude/refstudy/vanilla/assets/minecraft/textures/"; A = "/home/claude/refstudy/allmods/assets/"
its = items.all_items()
ANIM = {
    "item/moonsilver_ingot": anim.sheen(its["moonsilver_ingot"], "moon"),
    "item/emberbrass_ingot": anim.pulse(its["emberbrass_ingot"], "ember", steps=(0, 1, 1, 0, -1, -1), time=4),
    "block/emberstone_ore_overlay": anim.pulse(ores.overlay(ores.EMBER, "ember"), "ember", steps=(0, 1, 0, -1, -2, -1), time=5),
    "block/moonsilver_ore_overlay": anim.twinkle(ores.overlay(ores.MOON, "moon"), [(4, 6), (11, 12), (11, 3)], "moon", cycle=50),
    "item/raw_emberstone": anim.pulse(its["raw_emberstone"], "ember", steps=(0, 1, 0, -1), time=6),
}
def frames_at(fr, meta, t):
    """Frame shown at game tick t, following the .mcmeta timing."""
    a = meta["animation"]
    if "frames" in a: seq = [(f["index"], f["time"]) for f in a["frames"]]
    else: seq = [(i, a.get("frametime", 1)) for i in range(len(fr))]
    total = sum(d for _, d in seq); t %= total
    for i, d in seq:
        if t < d: return fr[i]
        t -= d
    return fr[0]
if __name__ == "__main__":
    F = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 14)
    stone = lambda n: Image.open(V + "block/" + n).convert("RGBA")
    def ore_on(base, key):
        fr, meta = ANIM[key]
        return [Image.alpha_composite(stone(base), f) for f in fr], meta
    cells = [("Moonsilver Ingot", *ANIM["item/moonsilver_ingot"]), ("Emberbrass Ingot", *ANIM["item/emberbrass_ingot"]), ("Raw Emberstone", *ANIM["item/raw_emberstone"]),
             ("Emberstone Ore", *ore_on("stone.png", "block/emberstone_ore_overlay")), ("Deepslate Emberstone", *ore_on("deepslate.png", "block/emberstone_ore_overlay")),
             ("Moonsilver Ore", *ore_on("stone.png", "block/moonsilver_ore_overlay"))]
    neigh = [("I&F Silver", A + "iceandfire/textures/item/silver_ingot.png"), ("Iron's Mithril", A + "irons_spellbooks/textures/item/mithril_ingot.png"), ("Create Brass", A + "create/textures/item/brass_ingot.png"),
             ("TF Fiery Ingot", A + "twilightforest/textures/item/fiery_ingot.png"), ("Vanilla Iron", V + "item/iron_ingot.png"), ("Vanilla Gold", V + "item/gold_ingot.png"),
             ("Vanilla Copper Ore", V + "block/copper_ore.png"), ("SW Moonstone Ore", A + "soulsweapons/textures/block/moonstone_ore.png"), ("Vanilla Iron Ore", V + "block/iron_ore.png")]
    nimgs = [(n, Image.open(p).convert("RGBA").crop((0, 0, 16, 16))) for n, p in neigh]
    gif = []
    Z = 6; cw = 16 * Z + 30
    for t in range(0, 120, 2):
        out = Image.new("RGBA", (max(len(cells), len(nimgs)) * cw + 20, 2 * (16 * Z + 50) + 20), (139, 139, 139, 255)); d = ImageDraw.Draw(out)
        d.text((10, 4), "Ours (animated in game)", font=F, fill=(40, 40, 40))
        for i, (n, fr, meta) in enumerate(cells):
            out.alpha_composite(frames_at(fr, meta, t).resize((16 * Z, 16 * Z), Image.NEAREST), (10 + i * cw, 22)); d.text((10 + i * cw, 22 + 16 * Z + 4), n, font=F, fill=(30, 30, 30))
        y2 = 16 * Z + 70
        d.text((10, y2 - 18), "Nearest look-alikes already in the pack (not ours)", font=F, fill=(40, 40, 40))
        for i, (n, im) in enumerate(nimgs):
            out.alpha_composite(im.resize((16 * Z, 16 * Z), Image.NEAREST), (10 + i * cw, y2)); d.text((10 + i * cw, y2 + 16 * Z + 4), n, font=F, fill=(30, 30, 30))
        gif.append(out.convert("RGB"))
    gif[0].save("/tmp/signature.gif", save_all=True, append_images=gif[1:], duration=100, loop=0)
    gif[0].save("/tmp/signature_still.png")
    print("ok", len(gif))

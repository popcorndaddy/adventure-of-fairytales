"""Hand-placed ingot, written pixel by pixel (no shape maths). Tones 1-8 of a ramp; 1 = darkest outline.
Structure follows the standard Minecraft ingot: a bar lying diagonally, edges stepping 3 across per 1 down,
lit top face, a bright ridge along its front edge, darker front face below, small end face on the left."""
INGOT = [
    "................",
    "................",
    "..........33....",
    ".......333775...",
    "....3337777765..",
    ".33377777777765.",
    "3877777777778884",
    "6777777778885551",
    "6777778885554441",
    "5778885554444441",
    "388555444444111.",
    ".35444441111....",
    "..344441........",
    "...3311.........",
    "................",
    "................",
]
if __name__ == "__main__":
    for i, r in enumerate(INGOT): print(i, len(r), r)

# Signature mark, placed by hand: Emberbrass carries a glowing crack across its top face (white-hot core, orange
# edges, a dark scorch under it). Moonsilver needs no mark: its midnight shading and sheen set it apart.
SEAM = [(4, 6, "ember", 5), (5, 6, "ember", 7), (6, 5, "ember", 8), (7, 5, "ember", 8), (8, 5, "ember", 7), (9, 4, "ember", 6), (10, 4, "ember", 5),
        (4, 7, None, 3), (5, 7, None, 2), (6, 6, None, 2), (7, 6, None, 2), (8, 6, None, 3), (9, 5, None, 3)]

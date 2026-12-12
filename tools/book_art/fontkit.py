"""Book fonts. Everything is drawn at 2x texel density: a 10 GUI px line is 20 real px."""
from functools import lru_cache
from pathlib import Path

from PIL import ImageFont

DENSITY = 2
_DIR = Path(__file__).parent / "fonts"
# role -> (file, size multiplier relative to the line height)
_FACES = {
    "body": ("IMFellEnglish-Regular.ttf", 0.95),
    "italic": ("IMFellEnglish-Italic.ttf", 0.95),
    "hand": ("Caveat.ttf", 1.25),   # Caveat has a small x-height; scaled to read like the body face
    "title": ("CinzelDecorative-Bold.ttf", 1.0),
}


@lru_cache(maxsize=None)
def load(role: str, gui_px: int) -> ImageFont.FreeTypeFont:
    name, mult = _FACES[role]
    return ImageFont.truetype(str(_DIR / name), round(gui_px * DENSITY * mult))


def measure(text: str, role: str, gui_px: int = 10) -> int:
    """Width of `text` in GUI px."""
    return round(load(role, gui_px).getlength(text) / DENSITY)


def load_px(role: str, real_line_px: int) -> ImageFont.FreeTypeFont:
    """The same face sized for a line `real_line_px` screen pixels tall (used when drawing at screen resolution)."""
    return _load_px(role, int(real_line_px))


@lru_cache(maxsize=None)
def _load_px(role, px):
    name, mult = _FACES[role]
    return ImageFont.truetype(str(_DIR / name), round(px * mult))

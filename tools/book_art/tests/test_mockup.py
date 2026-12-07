from tools.book_art import mockup

def test_cover_fits_1366x768_scale2():
    x0, y0, x1, y1 = mockup.book_bounds((1366, 768), 2)
    assert x0 >= 0 and y0 >= 0 and x1 <= 1366 and y1 <= 768

def test_all_screens_render():
    for s in ("cover", "contents", "guide", "letter", "recipe"):
        im = mockup.render(s, (960, 540), 1)
        assert im.size == (960, 540), s


def test_book_fits_1366x768_auto_scale3():
    x0, y0, x1, y1 = mockup.book_bounds((1366, 768), 3)
    assert x0 >= 0 and y0 >= 0 and x1 <= 1366 and y1 <= 768

def test_text_survives_later_paste():
    from PIL import Image
    c = mockup.Canvas((960, 540), 2)
    c.text(10, 10, "Hello")
    c.paste(Image.new("RGBA", (4, 4)), 200, 200)
    assert len(c.ops) == 1

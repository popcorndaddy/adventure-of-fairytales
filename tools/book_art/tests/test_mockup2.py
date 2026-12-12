from tools.book_art import mockup2

def test_book_fits_small_screens():
    for size, scale in (((1366, 768), 3), ((1920, 1080), 4), ((1280, 720), 3)):
        x0, y0, x1, y1 = mockup2.book_bounds(size, scale)
        assert x0 >= 0 and y0 >= 0 and x1 <= size[0] and y1 <= size[1], size

def test_all_screens_render():
    for s in mockup2.SCREENS:
        im = mockup2.render(s, (960, 540), 2)
        assert im.size == (960, 540), s

def test_pixel_wrap_fits_text_box():
    lines = mockup2.wrap_px("You lived through the night. Good. I hoped you would. " * 4, "body", 102)
    assert all(mockup2.measure_px(l, "body") <= 102 for l in lines)

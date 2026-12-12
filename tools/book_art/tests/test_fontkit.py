from tools.book_art import fontkit

def test_roles_load():
    for r in ("body", "hand", "title"):
        assert fontkit.load(r, 10) is not None

def test_measure_monotonic():
    for r in ("body", "hand", "title"):
        assert fontkit.measure("ab", r) > fontkit.measure("a", r)

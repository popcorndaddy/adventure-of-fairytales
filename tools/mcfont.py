"""Line wrapping with Minecraft's default (blocky) font, the way Patchouli lays out book text."""
import re
W = {' ': 4, '!': 2, '"': 4, "'": 2, '(': 4, ')': 4, '*': 4, ',': 2, '.': 2, ':': 2, ';': 2, '<': 5, '>': 5,
     '@': 7, 'I': 4, '[': 4, ']': 4, '`': 3, 'f': 5, 'i': 2, 'k': 5, 'l': 3, 't': 4, '|': 2, '{': 4, '}': 4, '~': 7}
PAGE_W = 116
def cw(c, bold=False): return W.get(c, 6) + (1 if bold else 0)
def lines(text, width=PAGE_W):
    """Number of lines Patchouli needs for this text."""
    # turn macros into markers: newline, list item, bold on/off
    t = text.replace('\n', ' ')
    parts = re.split(r'(\$\([^)]*\))', t)
    paras = [[]]   # each paragraph: list of (word, bold, indent)
    bold = False; indent = 0
    for p in parts:
        if p.startswith('$('):
            m = p[2:-1]
            if m == 'br': paras.append([]); indent = 0
            elif m == 'br2': paras.append(None); paras.append([]); indent = 0
            elif m.startswith('li'): paras.append([]); indent = 10
            elif m == 'l': bold = True
            elif m in ('', '/l') : bold = False if m == '' else bold
            continue
        if paras[-1] is None: paras.append([])
        for w in re.findall(r'\S+|\s+', p):
            paras[-1].append((w, bold, indent))
    n = 0
    for para in paras:
        if para is None: n += 1; continue
        if not para: continue
        n += 1; x = para[0][2]
        for w, b, ind in para:
            ww = sum(cw(c, b) for c in w)
            if w.isspace():
                x += ww; continue
            if x + ww > width and x > ind:
                n += 1; x = ind
            x += ww
    return n

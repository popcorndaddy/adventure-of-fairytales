"""Patchouli 1.20.1 text layout, ported from TextLayouter/BookTextParser, with Minecraft's default font widths.

lines(text, page_y) -> (number_of_lines, y_of_last_line)
"""
import re

# advance widths of Minecraft's default font (glyph + 1px spacing); everything else is 6
W = {' ': 4, '!': 2, '"': 4, "'": 2, '(': 4, ')': 4, '*': 4, ',': 2, '.': 2, ':': 2, ';': 2, '<': 5, '>': 5,
     '@': 7, 'I': 4, '[': 4, ']': 4, '`': 3, 'f': 5, 'i': 2, 'k': 5, 'l': 3, 't': 4, '|': 2, '{': 4, '}': 4, '~': 7,
     '•': 4, '◦': 4}
PAGE_W = 116
LINE_H = 9
SPACE_W = 4


def cw(c, bold):
    return W.get(c, 6) + (1 if bold else 0)


def text_width(s, bold=False):
    return sum(cw(c, bold) for c in s)


def spans(text):
    """BookTextParser: split into spans of (text, bold, line_breaks, spacing_left, spacing_right)."""
    out = []
    bold = False
    breaks, sl, sr = 0, 0, 0
    for part in re.split(r'(\$\([^)]*\))', text):
        if part.startswith('$(') and part.endswith(')'):
            m = part[2:-1]
            if m == 'br': breaks = 1
            elif m in ('br2', '2br', 'p'): breaks = 2
            elif re.fullmatch(r'li\d?', m):
                d = int(m[2]) if len(m) > 2 else 1
                out.append(['◦' if d % 2 == 0 else '•', False, 1, d * 4, SPACE_W])
                breaks, sl, sr = 0, 0, 0
            elif m in ('l', 'bold'): bold = True
            elif m == '': bold = False
            # links, italics, colours: no width change
            continue
        if not part: continue
        out.append([part, bold, breaks, sl, sr])
        breaks, sl, sr = 0, 0, 0
    return out


def _break_points(s):
    """java.text.BreakIterator line instance, close enough: a line may start after spaces or after a hyphen."""
    pts = {0, len(s)}
    for i in range(1, len(s)):
        if s[i - 1] == ' ' and s[i] != ' ': pts.add(i)
        elif s[i - 1] == '-' and s[i] not in ' -': pts.add(i)
    return sorted(pts)


def lines(text, page_y=0, width=PAGE_W):
    y = page_y
    first = True
    para = []
    sp = spans(text)
    groups = []
    for s in sp:
        if s[2] > 0:
            groups.append(para); groups.append(('gap', s[2])); para = []
        para.append(s)
    groups.append(para)
    for g in groups:
        if isinstance(g, tuple):
            y += g[1] * LINE_H; continue
        if not g: continue
        y = _paragraph(g, y, width)
    return (y - page_y) // LINE_H + 1, y


def _paragraph(par, y, width):
    full = ''.join(s[0] for s in par)
    bps = _break_points(full)
    # pending tails: [span, start]
    pending = []
    line_start = 0
    starts = []  # absolute text offset where each span begins
    pos = 0
    for s in par:
        starts.append(pos); pos += len(s[0])

    def tail_w(t):
        s, st = t
        return text_width(s[0][st:], s[1]) + s[3] + s[4]

    def tail_len(t):
        return len(t[0][0]) - t[1]

    for idx, s in enumerate(par):
        pending.append([s, 0, starts[idx]])
        wsf = sum(tail_w(t[:2]) for t in pending)
        while wsf > width:
            # breakLine(iterator)
            wdt = sum(tail_w(t[:2]) for t in pending[:-1])
            off = sum(tail_len(t[:2]) for t in pending[:-1])
            last = pending[-1]
            ls, lst = last[0], last[1]
            broke = False
            for i in range(lst, len(ls[0])):
                ch = ls[0][i]
                wdt += cw(ch, ls[1]) + (1 if ls[1] else 0)
                if wdt > width:
                    overflow = line_start + off + i - lst
                    brk = overflow + 1
                    if not ch.isspace():
                        brk = max([b for b in bps if b < brk], default=0)
                    if brk <= line_start:
                        brk = overflow - 1
                    # breakLine(textOffset): consume pending up to brk
                    o = line_start
                    k = 0
                    while k < len(pending):
                        t = pending[k]
                        tl = tail_len(t[:2])
                        if o + tl < brk:
                            o += tl; k += 1
                        else:
                            t[1] = t[1] + (brk - o)
                            break
                    del pending[:k]
                    line_start = brk
                    y += LINE_H
                    broke = True
                    break
            if not broke:
                pending = []
                y += LINE_H
            wsf = sum(tail_w(t[:2]) for t in pending)
    return y

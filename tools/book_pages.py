"""Fills vanilla written-book pages (114 px wide, 14 lines) with text, for the journals found in our cities
(tools/city_journals_loot.py). Paragraphs split on blank lines; a line of just --- starts a new page."""
import re, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import mcfont
W, MAXL = 114, 13   # vanilla book page: 114 px wide, 14 lines (one kept spare)

def nlines(paras):
    n = 0
    for i, p in enumerate(paras):
        if i: n += 1                                                       # the blank line between paragraphs
        n += sum(mcfont.lines(seg, W) for seg in p.split('\n'))
    return n


def fits(paras): return nlines(paras) <= MAXL


def is_verse(lines):
    return len(lines) >= 3 and all(len(l.strip()) <= 48 for l in lines)

def paginate(text):
    out = []
    for section in re.split(r'\n\s*---\s*\n', text):
        out += paginate_section(section)
    return out

def paginate_section(text):
    paras = []
    for p in text.strip().split('\n\n'):
        if not p.strip(): continue
        ls = [l.strip() for l in p.strip().split('\n')]
        paras.append('\n'.join(ls) if is_verse(ls) else ' '.join(ls))      # keep the line breaks of verse
    # split any paragraph too long for a page between sentences
    units = []
    for p in paras:
        if fits([p]): units.append(p); continue
        cur = ''
        for s in re.split(r'(?<=[.!?:])\s+', p):
            nxt = s if not cur else cur + ' ' + s
            if cur and not fits([nxt]): units.append(cur); cur = s
            else: cur = nxt
        if cur: units.append(cur)
    pages, cur = [], []
    for u in units:
        if cur and not fits(cur + [u]): pages.append(cur); cur = [u]
        else: cur.append(u)
    if cur: pages.append(cur)
    return ['\n\n'.join(pg) for pg in pages]

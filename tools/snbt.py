"""Tiny reader for FTB Quests SNBT (newline or comma separated)."""
import re
TOK = re.compile(r'\s*(?:(\{|\}|\[|\]|:|,)|"((?:[^"\\]|\\.)*)"|([^\s{}\[\]:,"]+))')
def parse(text):
    toks = []
    pos = 0
    while pos < len(text):
        m = TOK.match(text, pos)
        if not m or m.end() == pos:
            if text[pos:].strip() == '': break
            raise ValueError(f'bad snbt at {pos}: {text[pos:pos+40]!r}')
        pos = m.end()
        if m.group(1): toks.append(('p', m.group(1)))
        elif m.group(2) is not None: toks.append(('s', bytes(m.group(2), 'utf-8').decode('unicode_escape')))
        elif m.group(3): toks.append(('w', m.group(3)))
    i = 0
    def val():
        nonlocal i
        t, v = toks[i]; i += 1
        if t == 'p' and v == '{':
            d = {}
            while True:
                if toks[i] == ('p', ','): i += 1; continue
                if toks[i] == ('p', '}'): i += 1; return d
                k = toks[i][1]; i += 1
                assert toks[i] == ('p', ':'), toks[i]; i += 1
                d[k] = val()
        if t == 'p' and v == '[':
            l = []
            if toks[i][0] == 'w' and toks[i+1] == ('p', ';'): i += 2
            while True:
                if toks[i] == ('p', ','): i += 1; continue
                if toks[i] == ('p', ']'): i += 1; return l
                l.append(val())
        return v
    return val()

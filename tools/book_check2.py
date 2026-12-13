"""Checks the Adventure Book against Patchouli 1.20.1's real layout and this book's parchment.

Text must end above the burnt edge of the page art (last line top <= LAST_Y in page coordinates),
entry names must fit beside the unread marker in the index, and page/entry titles must fit the page.
"""
import json, glob, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pclayout as P

R = sys.argv[1]
NAMES = json.load(open(sys.argv[2])) if len(sys.argv) > 2 else {}
LAST_Y = 138          # parchment ends ~y166 of the 180px book; page y = book y - 18; glyphs are 8px tall, 2px spare
LIST_NAME_W = 98      # index buttons draw the name at +12 and the unread marker at +111
bad = []


def start_y(pg, i, entry):
    t = pg['type'].split(':')[1]
    if t == 'text':
        return 22 if i == 0 else (12 if pg.get('title') else -4)
    if t == 'spotlight':
        return 40
    if t == 'crafting':
        return 137 if pg.get('recipe2') else 69
    if t == 'fairytale_mixer':
        return 104
    return 40


for f in sorted(glob.glob(R + '/en_us/entries/*/*.json')):
    e = json.load(open(f))
    rel = f.split('entries/')[1][:-5]
    if P.text_width(e['name']) > LIST_NAME_W:
        bad.append(f'{rel}: entry name "{e["name"]}" is {P.text_width(e["name"])}px, the index fits {LIST_NAME_W}')
    for i, pg in enumerate(e['pages']):
        title = pg.get('title') or (NAMES.get(pg.get('item', '').split(',')[0]) if pg['type'].endswith('spotlight') else None)
        if title and P.text_width(title) > P.PAGE_W:
            bad.append(f'{rel} page {i + 1}: title "{title}" is {P.text_width(title)}px wide')
        t = pg.get('text', '')
        if not t:
            continue
        y0 = start_y(pg, i, e)
        n, last = P.lines(t, y0)
        if last > LAST_Y:
            bad.append(f'{rel} page {i + 1} ({pg["type"].split(":")[1]}): {n} lines, last line at y{last}, limit y{LAST_Y} '
                       f'({(LAST_Y - y0) // 9 + 1} lines)')
for f in sorted(glob.glob(R + '/en_us/categories/*.json')):
    c = json.load(open(f))
    n, last = P.lines(c['description'], 22)
    if last > LAST_Y: bad.append(f'category {c["name"]}: description too long')
    # category names are drawn by the AOF books screen (books-lib), whose header falls back to the reading face
    # when the hand face is too wide, so Patchouli's own header width no longer applies to them
b = json.load(open(R + '/book.json'))
n, last = P.lines(b['landing_text'], 25)
if last > LAST_Y: bad.append(f'landing text: {n} lines, too long')
print('\n'.join(bad))
print(f'{len(bad)} problems')

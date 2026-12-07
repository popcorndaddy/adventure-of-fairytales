"""Writes data/aof_buddies/loot_tables/chests/castle/<city>_journal.json from city_journals.py: an ordinary house
chest plus one of that city's journals. hilltown.py marks a few chests in each city with these tables.
   python3 city_journals_loot.py <buddies res dir>"""
import json, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from city_journals import CITY_BOOKS
from lore_books_js import paginate

def snbt_str(s, q):
    return q + s.replace('\\', '\\\\').replace(q, '\\' + q) + q

out = sys.argv[1] + '/data/aof_buddies/loot_tables/chests/castle/'
for city, books in CITY_BOOKS.items():
    entries = []
    for bid, title, author, text in books:
        pages = [json.dumps({'text': p}, ensure_ascii=False) for p in paginate(text)]
        tag = '{title:%s,author:%s,generation:3,resolved:1b,pages:[%s]}' % (
            snbt_str(title, '"'), snbt_str(author, '"'), ','.join(snbt_str(p, '"') for p in pages))
        entries.append({'type': 'minecraft:item', 'name': 'minecraft:written_book', 'weight': 1,
                        'functions': [{'function': 'minecraft:set_nbt', 'tag': tag}]})
        print(city, bid, len(pages), 'pages')
    table = {'type': 'minecraft:chest', 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'name': 'aof_buddies:chests/castle/house'}]},
        {'rolls': 1, 'entries': entries}]}
    json.dump(table, open(out + f'{city}_journal.json', 'w'), indent=1, ensure_ascii=False)

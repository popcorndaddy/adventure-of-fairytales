"""Scan Minecraft/Forge/KubeJS logs and summarise real problems by mod.

Usage: python3 log_scan.py latest.log [server.log startup.log client.log ...]
"""
import re, sys, collections

# noise seen in almost every modded log; not problems with the pack
HARMLESS = [
    r'Forge Version Check', r'version check', r'HttpConnectTimeout|ConnectException|UnknownHost', r'Realms',
    r'POI data mismatch', r'Missing sound for event', r'Unknown custom packet identifier', r'Narrator library',
    r'Failed to load .*\.ogg.*(no such file|NoSuchFile)', r'Couldn\'t load (?:texture|model).*optifine',
    r'Ambiguity between arguments', r'Reference map .* could not be read', r'@Mixin target .* was not found',
    r'Not all expected registries', r'Registry entry listener', r'Configuration file .* is not correct\. Correcting',
    r'Incorrect key .* was corrected', r'Unable to play empty soundEvent', r'Shader .* could not find',
    r'Error parsing mods\.toml is unsupported', r'Could not find uniform', r'SoundEngine', r'Telemetry',
    r'The world .* uses a feature from ', r'Skipping BlockEntity with id', r'Received passengers for unknown entity',
    r'Unknown recipe category', r'is running and has taken', r'Falling back to vanilla: ItemStack .result. can.t be empty',
    r'Parsing error loading custom advancement .*Unknown item id', r'Parsing error loading custom advancement .*recipes/',
]
HARMLESS_RE = re.compile('|'.join(HARMLESS), re.I)

# what a problem line is about
CATEGORIES = [
    ('crash', r'Exception in server tick loop|Crash report|encountered an error during the .* event phase|broken mod state|ModLoadingException|Failed to create mod instance|has failed to load correctly'),
    ('recipe', r'[Rr]ecipe|Parsing error loading recipe|Couldn\'t parse data file .*recipes'),
    ('loot', r'loot[_ ]table|LootTable|Couldn\'t parse .*loot'),
    ('tag', r'Couldn\'t load tag|Missing (?:referenced|tag)|tags/'),
    ('texture/model', r'[Tt]exture|[Mm]odel|Unable to resolve texture|missing texture|Exception loading blockstate'),
    ('advancement', r'[Aa]dvancement'),
    ('worldgen', r'[Ww]orldgen|feature|structure|biome|placed_feature|configured_feature|noise'),
    ('script', r'\.js#\d+|KubeJS|kubejs|Error in \''),
    ('book/quests', r'[Pp]atchouli|FTB ?Quests|ftbquests'),
    ('mixin', r'[Mm]ixin'),
]

LINE_RE = re.compile(r'^\[(?P<time>[^\]]+)\] \[(?P<thread>[^\]]+)/(?P<level>[A-Z]+)\](?: \[(?P<logger>[^\]]+)\])?:? ?(?P<msg>.*)$')
KUBE_RE = re.compile(r'^\[(?P<time>[^\]]+)\] \[(?P<level>[A-Z]+)\] (?P<msg>.*)$')
MODID_RE = re.compile(r'\b([a-z][a-z0-9_]{2,})[:/](?:[a-z0-9_./-]+)')
JAR_RE = re.compile(r'([A-Za-z0-9_.+-]+?)-(?:forge-)?1\.20(?:\.1)?[^%\s/]*\.jar')


def guess_mod(msg, logger):
    m = JAR_RE.search(msg)
    if m: return m.group(1).lower()
    for mid in MODID_RE.findall(msg):
        if mid not in ('minecraft', 'forge', 'java', 'net', 'com', 'org', 'https', 'http', 'file', 'textures', 'models'):
            return mid
    if logger: return logger.split('.')[-1].split('/')[0].lower()
    return 'unknown'


def scan(paths):
    found = collections.OrderedDict()
    fairytale = []
    for path in paths:
        try:
            lines = open(path, encoding='utf-8', errors='replace').read().splitlines()
        except OSError as e:
            print(f'! could not read {path}: {e}'); continue
        i = 0
        while i < len(lines):
            line = lines[i]
            m = LINE_RE.match(line) or KUBE_RE.match(line)
            if not m:
                i += 1; continue
            level, msg = m.group('level'), m.group('msg')
            logger = m.groupdict().get('logger') or ''
            if '[Fairytale' in msg:
                fairytale.append(msg)
            if level not in ('ERROR', 'FATAL', 'WARN'):
                i += 1; continue
            # pull in the exception line(s) that follow
            j, extra = i + 1, []
            while j < len(lines) and not (LINE_RE.match(lines[j]) or KUBE_RE.match(lines[j])) and len(extra) < 40:
                extra.append(lines[j].strip()); j += 1
            text = msg + ' ' + ' '.join(e for e in extra if not e.startswith('at '))
            if HARMLESS_RE.search(text) or (level == 'WARN' and not re.search(r'[Ee]rror|[Ff]ail|[Ee]xception|[Mm]issing|[Uu]nknown|[Ii]nvalid|[Cc]ouldn', text)):
                i = j; continue
            cat = next((c for c, rx in CATEGORIES if re.search(rx, text)), 'other')
            mod = guess_mod(text, logger)
            key = (cat, mod, re.sub(r'\d+', '#', msg)[:160])
            if key not in found:
                cause = next((e for e in extra if e.startswith('Caused by') or 'Exception' in e), '')
                found[key] = {'level': level, 'msg': msg[:300], 'cause': cause[:300], 'file': path.split('/')[-1], 'count': 0}
            found[key]['count'] += 1
            i = j
    return found, fairytale


def report(found, fairytale):
    by_cat = collections.defaultdict(list)
    for (cat, mod, _), v in found.items():
        by_cat[cat].append((mod, v))
    order = ['crash', 'script', 'recipe', 'loot', 'tag', 'book/quests', 'advancement', 'worldgen', 'texture/model', 'mixin', 'other']
    total = sum(len(v) for v in by_cat.values())
    print(f'{total} distinct problems')
    for cat in order:
        if not by_cat.get(cat): continue
        print(f'\n== {cat} ({len(by_cat[cat])})')
        for mod, v in sorted(by_cat[cat], key=lambda x: (x[1]['level'] != 'ERROR', x[0])):
            print(f"  [{v['level']}] {mod}: {v['msg']}" + (f"  x{v['count']}" if v['count'] > 1 else '') + f"  ({v['file']})")
            if v['cause']: print(f"      {v['cause']}")
    tests = [l for l in fairytale if 'FairytaleTest' in l]
    if tests:
        print('\n== /fairytaletest results')
        for l in tests:
            if 'FAILED' in l or 'WARNING' in l or '=====' in l: print('  ' + l)
    other = [l for l in fairytale if 'FairytaleTest' not in l and ('fail' in l.lower() or 'missing' in l.lower())]
    if other:
        print('\n== Fairytale script warnings')
        for l in other[:30]: print('  ' + l)


if __name__ == '__main__':
    report(*scan(sys.argv[1:]))

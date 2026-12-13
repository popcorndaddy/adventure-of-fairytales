"""Every JEI information key the Industry plugin uses exists in en_us.json (no blank pages)."""
import json, re, sys
root = '/home/claude/adventure-of-fairytales/industry-mod/'
lang = json.load(open(root + 'res/assets/aof_industry/lang/en_us.json'))
src = open(root + 'src/com/aof/industry/compat/IndustryJei.java').read()
keys = sorted(set(re.findall(r'"(jei\.aof_industry\.info\.[a-z_]+)"', src)))
missing = [k for k in keys if not lang.get(k)]
print(f"{len(keys)} info keys used, {len(missing)} missing: {missing}")
sys.exit(1 if missing else 0)

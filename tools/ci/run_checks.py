"""Automatic checks for Adventures of Fairytale. GitHub runs this on every push (.github/workflows/checks.yml);
run it yourself before you push:  python3 tools/ci/run_checks.py

Blocking checks (any problem fails the run):
  unit-tests   every tools/bench/javatest/run*.sh passes (needs Java 17 or newer)
  json         every JSON file parses (species files may have // comments; JSON5 configs and shaderpacks are skipped)
  assets       every model's texture and every blockstate's model exists, in all three of our mods
  lang         every translation key our Java code names exists in that mod's en_us.json
               (items with no name at all are a warning)
  versions     each mods.toml version matches the jar in overrides/mods, and the Forge and Minecraft versions match
               manifest.json
  secrets      no tokens, private keys or passwords in committed text files
  board        the sync board has no task number twice

Warnings (shown, never fail the run; the owner decides on each):
  writing      fake old English words in lang files (docs/writing-standard.md)
  unused       textures that no model, blockstate or code mentions
  docs         specs and plans without a status line, a stray second mods.toml, personal folder paths,
               a ChatGPT snapshot older than the pack version

Use --only name[,name] to run some checks, --skip-tests to leave out the unit tests.
"""
import argparse, glob, json, os, re, subprocess, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
os.chdir(ROOT)
MODS = (("buddies-mod", "aof_buddies"), ("industry-mod", "aof_industry"), ("mysticalbees-mod", "mysticalbees"))
errors, warnings = [], []


def err(check, msg): errors.append(f"[{check}] {msg}")
def warn(check, msg): warnings.append(f"[{check}] {msg}")


def tracked(pattern=None):
    out = subprocess.run(["git", "ls-files", "-z"], capture_output=True, text=True).stdout.split("\0")
    files = [f for f in out if f and os.path.isfile(f)]
    return [f for f in files if re.search(pattern, f)] if pattern else files


def strip_comments(text):
    """Remove // and /* */ comments that are outside strings."""
    out, i, n, in_str = [], 0, len(text), False
    while i < n:
        c = text[i]
        if in_str:
            out.append(c)
            if c == "\\" and i + 1 < n: out.append(text[i + 1]); i += 1
            elif c == '"': in_str = False
        elif c == '"': in_str = True; out.append(c)
        elif text.startswith("//", i):
            while i < n and text[i] != "\n": i += 1
            continue
        elif text.startswith("/*", i):
            j = text.find("*/", i + 2); i = n if j < 0 else j + 2
            continue
        else: out.append(c)
        i += 1
    return "".join(out)


def load_json(path):
    with open(path, encoding="utf-8-sig") as f: text = f.read()
    try: return json.loads(text)
    except ValueError:
        if "/aof_species/" in path or path.endswith("TEMPLATE.json"): return json.loads(strip_comments(text))
        raise


# ---------------------------------------------------------------- blocking checks

def check_unit_tests():
    scripts = sorted(glob.glob("tools/bench/javatest/run*.sh"))
    if not scripts: err("unit-tests", "no test scripts found"); return
    for s in scripts:
        r = subprocess.run(["sh", s], capture_output=True, text=True, timeout=900)
        out = "\n".join(l for l in (r.stdout + r.stderr).splitlines() if not l.startswith("Picked up"))
        bad = [l for l in out.splitlines() if re.search(r"\bFAIL|Exception|error:", l)]
        summary = (out.strip().splitlines() or ["(no output)"])[-1]
        if r.returncode == 0 and summary.startswith("SKIPPED"):
            warn("unit-tests", f"{s}: {summary}")
        elif r.returncode != 0 or bad or not re.search(r"\bpass", out, re.I):
            err("unit-tests", f"{s}: {summary}" + "".join(f"\n      {l}" for l in bad[:8]))
        else:
            print(f"  {s}: {summary}")


SKIP_JSON = ("overrides/config/", "overrides/defaultconfigs/", "overrides/shaderpacks/")


def check_json():
    n = 0
    for f in tracked(r"\.json$"):
        if f.startswith(SKIP_JSON): continue
        n += 1
        try: load_json(f)
        except Exception as e: err("json", f"{f}: {e}")
    print(f"  {n} JSON files read")


def check_assets():
    for mod, ns in MODS:
        base = f"{mod}/res/assets/{ns}"
        for m in glob.glob(f"{base}/models/**/*.json", recursive=True):
            data = load_json(m)
            for v in data.get("textures", {}).values():
                if not isinstance(v, str) or not v.startswith(ns + ":"): continue
                if not os.path.exists(f"{base}/textures/{v.split(':', 1)[1]}.png"): err("assets", f"{m}: texture {v} is missing")
            parent = data.get("parent", "")
            if parent.startswith(ns + ":") and not os.path.exists(f"{base}/models/{parent.split(':', 1)[1]}.json"):
                err("assets", f"{m}: parent model {parent} is missing")
        for b in glob.glob(f"{base}/blockstates/*.json"):
            data = load_json(b)
            parts = list(data.get("variants", {}).values()) + [p.get("apply") for p in data.get("multipart", [])]
            for var in parts:
                for v in (var if isinstance(var, list) else [var]):
                    model = (v or {}).get("model", "")
                    if model.startswith(ns + ":") and not os.path.exists(f"{base}/models/{model.split(':', 1)[1]}.json"):
                        err("assets", f"{b}: model {model} is missing")
    print("  models and blockstates checked in " + ", ".join(m for m, _ in MODS))


def check_lang():
    for mod, ns in MODS:
        lang_file = f"{mod}/res/assets/{ns}/lang/en_us.json"
        if not os.path.exists(lang_file): err("lang", f"{lang_file} is missing"); continue
        keys = set(load_json(lang_file))
        missing = set()
        for src in glob.glob(f"{mod}/src/**/*.java", recursive=True):
            text = open(src, encoding="utf-8").read()
            for k in re.findall(r'Component\.translatable\(\s*"([^"]+)"', text):
                if re.match(r"[a-z_]+\." + re.escape(ns) + r"\.", k) and not k.endswith(".") and k not in keys:
                    missing.add((src, k))
        for src, k in sorted(missing): err("lang", f"{src}: key {k} is not in {lang_file}")
        for m in glob.glob(f"{mod}/res/assets/{ns}/models/item/*.json"):
            name = os.path.basename(m)[:-5]
            if re.search(r"_(pulling_\d|blocking|3d|inventory|hand)$", name): continue
            if f"item.{ns}.{name}" not in keys and f"block.{ns}.{name}" not in keys:
                warn("lang", f"{lang_file}: no name for item {ns}:{name} (may be named elsewhere, e.g. by Patchouli)")
    print("  translation keys checked")


def toml_value(text, key):
    m = re.search(rf'^\s*{key}\s*=\s*"([^"]*)"', text, re.M)
    return m.group(1) if m else None


def check_versions():
    manifest = load_json("manifest.json")
    mc = manifest.get("minecraft", {}).get("version", "")
    loaders = [l.get("id", "") for l in manifest.get("minecraft", {}).get("modLoaders", [])]
    if mc != "1.20.1": err("versions", f"manifest.json Minecraft version is {mc!r}, expected 1.20.1")
    if not any(l.startswith("forge-47.") for l in loaders): err("versions", f"manifest.json loader {loaders} is not Forge 47")
    jars = {os.path.basename(j) for j in glob.glob("overrides/mods/*.jar")}
    for mod, ns in MODS:
        text = open(f"{mod}/META-INF/mods.toml", encoding="utf-8").read()
        mod_id, version = toml_value(text, "modId"), toml_value(text, "version")
        if mod_id != ns: err("versions", f"{mod}/META-INF/mods.toml modId is {mod_id!r}, expected {ns!r}")
        ours = sorted(j for j in jars if j.startswith(ns + "-"))
        if ours != [f"{ns}-{version}.jar"]:
            err("versions", f"{mod} is version {version} in mods.toml, but overrides/mods holds {ours or 'no jar'} "
                            f"(expected exactly {ns}-{version}.jar)")
        for dep, rng in re.findall(r'modId\s*=\s*"(forge|minecraft)"\s*\n(?:.*\n)*?\s*versionRange\s*=\s*"([^"]*)"', text):
            if dep == "minecraft" and "1.20.1" not in rng and not rng.startswith("[1.20"):
                err("versions", f"{mod}: Minecraft range {rng} doesn't include 1.20.1")
            if dep == "forge" and not rng.startswith("[47"):
                err("versions", f"{mod}: Forge range {rng} doesn't start at 47")
        stray = f"{mod}/res/META-INF/mods.toml"
        if os.path.exists(stray):
            warn("docs", f"{stray} is a second mods.toml (version {toml_value(open(stray).read(), 'version')}); "
                         f"the build uses {mod}/META-INF/mods.toml, so this copy looks unused")
    print(f"  manifest {mc} {loaders}; jars {sorted(jars)}")


SECRET_PATTERNS = [
    (r"gh[pousr]_[A-Za-z0-9]{30,}", "GitHub token"),
    (r"github_pat_[A-Za-z0-9_]{40,}", "GitHub token"),
    (r"AKIA[0-9A-Z]{16}", "AWS key"),
    (r"-----BEGIN [A-Z ]*PRIVATE KEY-----", "private key"),
    (r"xox[abposr]-[A-Za-z0-9-]{10,}", "Slack token"),
    (r"sk-ant-[A-Za-z0-9_-]{20,}", "Anthropic key"),
    (r"\bsk-[A-Za-z0-9]{40,}", "API key"),
    (r"AIza[0-9A-Za-z_-]{35}", "Google API key"),
    (r"https://discord(?:app)?\.com/api/webhooks/\d+/[A-Za-z0-9_-]+", "Discord webhook"),
]
TEXT_EXT = (".java", ".py", ".sh", ".ps1", ".bat", ".js", ".json", ".toml", ".md", ".txt", ".cfg", ".yml", ".yaml",
            ".snbt", ".properties", ".html", ".mcmeta")


def check_secrets():
    n = 0
    for f in tracked():
        if not f.lower().endswith(TEXT_EXT) or os.path.getsize(f) > 3_000_000: continue
        n += 1
        text = open(f, encoding="utf-8", errors="ignore").read()
        for pat, what in SECRET_PATTERNS:
            for m in re.finditer(pat, text):
                line = text.count("\n", 0, m.start()) + 1
                err("secrets", f"{f}:{line}: looks like a {what} (not shown)")
        if re.search(r"[A-Za-z]:\\\\?Users\\\\?(?!Public\b)[A-Za-z0-9._-]+", text) and not f.startswith("tools/ci/"):
            warn("docs", f"{f}: holds a personal Windows folder path (the repo is public)")
    print(f"  {n} text files scanned")


def check_board():
    text = open("docs/SYNC-BOARD.md", encoding="utf-8").read()
    ids = re.findall(r"^\|\s*(\d+[a-z]?)\s*\|", text, re.M)
    dupes = sorted({i for i in ids if ids.count(i) > 1})
    if dupes: err("board", f"task number(s) {', '.join(dupes)} appear more than once on docs/SYNC-BOARD.md; edit the row instead of adding one")
    for path in re.findall(r"`((?:docs|tools|dev)/[^`*<>\s]+\.(?:md|py|json))`", text):
        if not os.path.exists(path): warn("docs", f"docs/SYNC-BOARD.md names {path}, which doesn't exist")
    print(f"  {len(ids)} task rows")


# ---------------------------------------------------------------- warnings

OLD_ENGLISH = re.compile(r"\b(thee|thou|thy|ye|'tis|hath|doth|ere|naught|whence|thine)\b", re.I)


def check_writing():
    for mod, ns in MODS:
        lang_file = f"{mod}/res/assets/{ns}/lang/en_us.json"
        if not os.path.exists(lang_file): continue
        for k, v in load_json(lang_file).items():
            if isinstance(v, str) and OLD_ENGLISH.search(v):
                warn("writing", f"{lang_file}: {k} uses '{OLD_ENGLISH.search(v).group(0)}' (fine only in story text)")


def check_unused():
    for mod, ns in MODS:
        base = f"{mod}/res/assets/{ns}"
        corpus = []
        for f in glob.glob(f"{mod}/res/**/*.json", recursive=True) + glob.glob(f"{mod}/src/**/*.java", recursive=True):
            corpus.append(open(f, encoding="utf-8", errors="ignore").read())
        corpus = "\n".join(corpus)
        for png in glob.glob(f"{base}/textures/**/*.png", recursive=True):
            rel = os.path.relpath(png, f"{base}/textures")[:-4].replace(os.sep, "/")
            if rel.startswith("dragon/"): continue          # rare dragon skins: DragonSkins builds every name (skin, stage, frame)
            name = os.path.basename(rel)
            if rel not in corpus and name not in corpus:
                warn("unused", f"{png}: nothing mentions it (check before deleting; code may build the name)")


def check_docs():
    for f in sorted(glob.glob("docs/superpowers/specs/*.md") + glob.glob("docs/superpowers/plans/*.md")):
        head = open(f, encoding="utf-8").read(3000)
        if not re.search(r"^> \*\*Status", head, re.M):
            warn("docs", f"{f} has no status line at the top (see docs/INDEX.md)")
    snap = "docs/chatgpt-sync/MASTER_CONTEXT.md"
    if os.path.exists(snap):
        m = re.search(r"Pack version:\s*([\d.]+)", open(snap, encoding="utf-8").read())
        pack = load_json("manifest.json").get("version")
        if m and pack and m.group(1) != pack:
            warn("docs", f"the ChatGPT snapshot is for pack {m.group(1)} but manifest.json says {pack}: run tools/chatgpt_snapshot.py")


CHECKS = {"unit-tests": check_unit_tests, "json": check_json, "assets": check_assets, "lang": check_lang,
          "versions": check_versions, "secrets": check_secrets, "board": check_board,
          "writing": check_writing, "unused": check_unused, "docs": check_docs}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--only", default="")
    ap.add_argument("--skip-tests", action="store_true")
    a = ap.parse_args()
    names = [n for n in a.only.split(",") if n] or list(CHECKS)
    if a.skip_tests and "unit-tests" in names: names.remove("unit-tests")
    for n in names:
        print(f"== {n}")
        try: CHECKS[n]()
        except Exception as e: err(n, f"the check itself crashed: {e!r}")
    print()
    for w in warnings: print("WARNING " + w)
    for e in errors: print("PROBLEM " + e)
    print(f"\n{len(errors)} problem(s), {len(warnings)} warning(s)")
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a") as s:
            s.write(f"### Checks: {len(errors)} problem(s), {len(warnings)} warning(s)\n\n")
            for e in errors: s.write(f"- PROBLEM {e}\n")
            for w in warnings[:200]: s.write(f"- warning {w}\n")
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()

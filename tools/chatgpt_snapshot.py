"""Writes the ChatGPT snapshot in docs/chatgpt-sync/ from the repo's own documents.

ChatGPT reads this public repo on GitHub and gives ideas and points out problems; it never commits. This snapshot is
a short, current summary so it doesn't have to read everything. It is a refresh at each release, not a live sync.

Who runs it: the Claude that releases (Main or popcorndaddy's Claude), after each release or a big board change.
Review the diff, then commit it.   python3 tools/chatgpt_snapshot.py

Everything here is copied from the sources named in each file's header; nothing is made up. The repo is public, so
nothing personal goes in.
"""
import datetime, glob, json, os, re, subprocess

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
os.chdir(ROOT)
OUT = "docs/chatgpt-sync"
MODS = (("buddies-mod", "aof_buddies", "AOF: Buddies and Bosses"), ("industry-mod", "aof_industry", "AOF: Storage and Industry"),
        ("mysticalbees-mod", "mysticalbees", "Mystical Bees"))


def read(p): return open(p, encoding="utf-8").read()


def git(*a): return subprocess.run(["git", *a], capture_output=True, text=True).stdout.strip()


def section(text, start, stop=None):
    """The text from the heading that starts with `start` up to the next heading of the same level (or `stop`)."""
    m = re.search(rf"^(#+) {re.escape(start)}.*$", text, re.M)
    if not m: return ""
    level = len(m.group(1))
    rest = text[m.end():]
    end = re.search(rf"^#{{1,{level}}} " + (re.escape(stop) if stop else ""), rest, re.M)
    return rest[: end.start()] if end else rest


def toml(text, key):
    m = re.search(rf'^\s*{key}\s*=\s*"([^"]*)"', text, re.M)
    return m.group(1) if m else "?"


manifest = json.load(open("manifest.json"))
PACK = manifest.get("version", "?")
FORGE = ", ".join(l.get("id", "") for l in manifest.get("minecraft", {}).get("modLoaders", []))
MC = manifest.get("minecraft", {}).get("version", "?")
COMMIT = git("rev-parse", "--short", "HEAD")
BRANCH = git("rev-parse", "--abbrev-ref", "HEAD")
TODAY = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%d")
versions = {ns: toml(read(f"{d}/META-INF/mods.toml"), "version") for d, ns, _ in MODS}
board = read("docs/SYNC-BOARD.md")
rows = [l for l in board.splitlines() if re.match(r"^\|\s*(\d+[a-z]?|-)\s*\|", l)]
unverified = []
for r in rows:
    cells = [c.strip() for c in r.strip("|").split("|")]
    if len(cells) >= 5 and "VERIFIED IN-GAME" not in cells[3]:
        unverified.append(f"{'#' + cells[0] if cells[0] != '-' else 'No number:'} {cells[1][:90]}: {cells[4] if cells[4] not in ('', '-') else 'see board'}")


def header(title, sources):
    return (f"# {title}\n\n"
            f"Generated: {TODAY} by `tools/chatgpt_snapshot.py`, from commit `{COMMIT}` on `{BRANCH}`. Do not edit by hand.\n"
            f"Pack version: {PACK} (Minecraft {MC}, {FORGE}). Our mods: "
            + ", ".join(f"{name} {versions[ns]}" for _, ns, name in MODS) + ".\n"
            f"Sources: " + ", ".join(f"`{s}`" for s in sources) + ".\n"
            "Not yet seen working in game (UNVERIFIED in game): see the list in `ROADMAP_AND_ACTIVE_TASKS.md`.\n\n---\n\n")


def write(name, text):
    os.makedirs(OUT, exist_ok=True)
    with open(f"{OUT}/{name}", "w", encoding="utf-8") as f: f.write(text.rstrip() + "\n")
    print(f"{OUT}/{name}: {len(text.encode())} bytes")


brief = read("docs/CLAUDE-DUET-BRIEFING.md")

# 1. MASTER_CONTEXT.md
write("MASTER_CONTEXT.md", header("Adventures of Fairytale: master context for ChatGPT",
      ["docs/CLAUDE-DUET-BRIEFING.md §1-2", "docs/SYNC-BOARD.md", "docs/writing-standard.md", "docs/animation-directive.md"]) +
      "## How to use this folder\n"
      "You (ChatGPT) give ideas and point out problems. You never commit or release; a person or a Claude applies your "
      "suggestions and says so in the commit. Read this file first, then the others in this folder. Where this snapshot "
      "and the live repo disagree, the live repo (`docs/SYNC-BOARD.md`, `docs/CLAUDE-DUET-BRIEFING.md`) wins.\n\n"
      "## Status words\n" + section(board, "Status words") +
      "\n## Who does what\n" + section(board, "People and sessions") +
      "\n## The project\n" + section(brief, "1. The project") +
      "\n## The owners' standing rules\n" + section(brief, "2. Standing rules") +
      "\n## Writing and animation standards\nAll player-facing and informational text is plain, clear Minecraft-mod "
      "English (`docs/writing-standard.md`). Every animation follows `docs/animation-directive.md`: planned beat by beat, "
      "sampled between keys, reviewed, previewed and approved.\n")

# 2. MOD_REGISTRY.md
reg = header("Our mods", ["*/META-INF/mods.toml", "manifest.json", "docs/CLAUDE-DUET-BRIEFING.md §3"])
reg += "| Mod | Mod id | Version | Folder | Needs |\n|---|---|---|---|---|\n"
for d, ns, name in MODS:
    t = read(f"{d}/META-INF/mods.toml")
    deps = sorted(set(re.findall(r'modId\s*=\s*"([^"]+)"', t)) - {ns, "forge", "minecraft"})
    reg += f"| {name} | `{ns}` | {versions[ns]} | `{d}/` | Forge, Minecraft{', ' + ', '.join(deps) if deps else ''} |\n"
reg += f"\nThe pack lists {len(manifest.get('files', []))} CurseForge mods in `manifest.json`; our own jars are in `overrides/mods/`.\n\n"
reg += "## What each mod holds\n" + section(brief, "3. Our mods")
write("MOD_REGISTRY.md", reg)

# 3. SYSTEMS_AND_DEPENDENCIES.md
systems = read("docs/SYSTEMS.md")
write("SYSTEMS_AND_DEPENDENCIES.md", header("Systems and how they connect", ["docs/SYSTEMS.md"]) +
      systems.split("\n", 1)[1])

# 4. ROADMAP_AND_ACTIVE_TASKS.md
write("ROADMAP_AND_ACTIVE_TASKS.md", header("Roadmap and active tasks", ["docs/SYNC-BOARD.md"]) +
      "## Tasks\n" + section(board, "Tasks") +
      "\n## Requests between sessions\n" + section(board, "Requests") +
      "\n## Not yet seen working in game\n" + "".join(f"- {u}\n" for u in unverified))

# 5. DECISIONS_AND_CHANGE_HISTORY.md
readme = read("README.md")
releases = re.findall(r"^## New in .*?(?=^## )", readme, re.M | re.S)[:5]
spec_status = []
for f in sorted(glob.glob("docs/superpowers/specs/*.md")):
    m = re.search(r"^> \*\*Status[^*]*\*\*\s*(.+)$", read(f), re.M)
    spec_status.append(f"- `{f}`: {m.group(1) if m else 'no status line'}")
write("DECISIONS_AND_CHANGE_HISTORY.md", header("Decisions and recent changes",
      ["docs/CLAUDE-DUET-BRIEFING.md §4", "spec status lines", "README.md"]) +
      "## Current direction and decisions\n" + section(brief, "4. Current direction") +
      "\n## Design documents and their status\n" + "\n".join(spec_status) +
      "\n\n## The last five releases\n" + "".join(r.replace("## ", "### ", 1) for r in releases))

total = sum(os.path.getsize(f) for f in glob.glob(f"{OUT}/*.md"))
print(f"total {total} bytes")

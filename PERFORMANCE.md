# Adventures of Fairytale — performance audit and low-end profile

Status of this document (5 Dec 2026): **audit and configuration changes done; nothing here has been benchmarked in-game yet.**
Everything below is either read from the pack's own files or from the mods' official pages. No FPS numbers are claimed.

## 1. What the pack is

- Minecraft 1.20.1, Forge 47.4.28, 338 CurseForge mods plus two custom mods (Buddies & Bosses, Gatekeeper).
- Shipped shaders: Complementary Reimagined and Complementary Unbound (with Euphoria Patches) through Oculus.
- Optimization mods already installed (no additions needed for the basics):
  Embeddium, Oculus, ModernFix, FerriteCore, ImmediatelyFast, Entity Culling, AI Improvements, Canary, Clumps,
  Dynamic FPS, BadOptimizations, Noisiumed (world-gen), Fast Async World Save, Fast Leaf Decay, Better FPS - Render
  Distance, spark (profiler), Chunky (pre-generation), Sodium/Embeddium Options API, Embeddium Dynamic Lights.

## 2. The biggest problems found (highest impact first)

| # | Problem | Why it hurts weak PCs | Fixed? |
|---|---|---|---|
| 1 | Default shaders were Complementary **Unbound** with shadow distance 12 | Unbound is the heaviest Complementary variant; on integrated graphics it alone can make the game unplayable | **Yes** — shaders stay on by default (the pack's look), but with Complementary **Reimagined** at medium settings and shadow distance 8; Potato and Low profiles turn them off |
| 2 | Default render distance **32 chunks** (`options.txt`) | ~4× the chunks of 16; crushes CPU meshing, RAM and integrated GPUs | **Yes** — default now 12 for new installs |
| 3 | Every *Update Pack* run overwrote `oculus.properties` (and `embeddium-options.json`) | Players who turned shaders off got them turned back on | **Yes** — the updater now never overwrites those two files |
| 4 | Recommended RAM **12 GB** in the manifest | CurseForge uses it as the default; on 8–16 GB machines that starves Windows and the GPU driver and causes stutter/paging | **Yes** — 8 GB |
| 5 | No easy way for a player to pick settings for their hardware | Players had to edit options by hand | **Yes** — `Performance Profile.bat` (below) |
| 6 | No level-of-detail (far terrain) mod | Seeing far means raising render distance, which is the most expensive setting there is | Not installed — see section 4 (Distant Horizons is the safe option; optional) |

Not measured yet (needs a spark profile from a real session): which mods cost the most per tick or per frame.
Run `/spark profiler start`, play 2–3 minutes (fly through new terrain, visit a city), `/spark profiler stop`, and the
link it prints shows exactly that.

## 3. Performance profiles — `Performance Profile.bat`

Double-click it in the instance folder with the game closed and pick one:

| Profile | For | Render / simulation | Graphics | Particles | Clouds | Mipmaps | Leaves / weather | Shaders |
|---|---|---|---|---|---|---|---|---|
| Potato | very weak PCs, old Intel iGPU | 6 / 5 | Fast | Minimal | Off | 0 | Fast / Fast | Off |
| Low | Intel UHD / Vega iGPU, GT 1030, GTX 750 Ti | 8 / 6 | Fast | Decreased | Fast | 2 | Fast / Fast | Off |
| Medium | GTX 1050 Ti / 1650, RX 570 | 12 / 8 | Fancy | Decreased | Fast | 4 | Default | Complementary Reimagined, shadow 8 |
| High | GTX 1660 / RTX 2060 / RX 6600 and up | 16 / 8 | Fancy | All | Fancy | 4 | Default | Complementary Reimagined, shadow 8 |

- It changes only those settings; every other line of `options.txt` is kept.
- Before every change it copies `options.txt`, `oculus.properties` and `embeddium-options.json` to
  `performance\backups\<date-time>\`. **Choose R to restore** the last backup.
- Files: `overrides/performance/apply-profile.ps1` and `potato.json`, `low.json`, `medium.json`, `high.json` (edit
  those to tune a profile).

The hardware column is a starting point based on typical results for 300-mod Forge packs, **not** measured on this pack.

## 4. SeedGen / Vulkanite / Vulkan investigation

**Distant Horizons SeedGen** (Modrinth, "distant-horizons-seedgen") generates far terrain for Distant Horizons
straight from the seed instead of running full world generation. Its 0.7.0 release added Vulkan compatibility, and
its builds target Minecraft **26.x** on **NeoForge and Fabric**. It is **All Rights Reserved with no public source**, so
it cannot be ported, forked or bundled. There is no Forge 1.20.1 build. **Not usable for this pack.**

**"SeedGen Vulkanite"** is presented in a YouTube video as a custom LOD renderer by the creator MobiusMeansBusiness.
No public download, source repository or supported-version list was found. **Treat it as unreleased.**

Not to be confused with:
- **Vulkanite (mod)** — mcrcortex's hardware ray-tracing mod using OpenGL–Vulkan interop; the maintained fork
  (sjrsjz/vulkanite-modified) targets MC 26.2, Fabric, Sodium 0.9 and Iris. Not Forge 1.20.1.
- **Vulkanite (modpack)** — a Fabric modpack built around VulkanMod. Fabric only.
- **VulkanMod** — a genuine Vulkan renderer (replaces OpenGL), Fabric only, and incompatible with Sodium/Embeddium
  and Iris/Oculus by design.

**Renderer feasibility for this pack:**

| Approach | Verdict |
|---|---|
| VulkanMod on Forge 1.20.1 | Incompatible — Fabric only, and it would replace Embeddium + Oculus that the pack's shaders and many mods rely on |
| Porting VulkanMod / a Vulkan backend to Forge 1.20.1 | Technically possible but months of work and it would break every mod that draws with raw OpenGL (Create, GeckoLib mobs, Oculus shaders). Not worth it |
| GL-to-Vulkan wrappers | Experimental; no stable Forge 1.20.1 option found |
| **Distant Horizons 3.x (Forge 1.20.1)** | **Compatible and maintained** — LGPL-3.0; recent 1.20.1 releases include Oculus fixes. This is the practical way to see far on weak PCs |

Recommendation: offer **Distant Horizons as an optional client mod** (add it in CurseForge → the pack → Add Content →
"Distant Horizons"), for Medium/High PCs first. Keep vanilla render distance low (8–12) and let DH draw beyond it.
It builds LODs on the CPU in the background, so very weak (Potato) PCs should leave it out. It was **not** added to
the pack's required mod list: it has not been tested with this pack's custom structures, and it changes how far
players see for everyone.

## 5. Memory (JVM) recommendations — estimates, not measured

| System RAM | Allocate to Minecraft | Notes |
|---|---|---|
| 4 GB | — | A 338-mod pack needs roughly 5–6 GB of heap; 4 GB machines will not run it reliably |
| 8 GB | 5–6 GB | Close browsers and Discord; Potato or Low profile |
| 16 GB | 8 GB | The pack default now; Medium or High |
| 32 GB | 8–10 GB | More than ~10 GB usually makes garbage-collection pauses longer, not shorter |

Leave the JVM arguments at CurseForge's defaults (Java 17, G1 GC). Aggressive flag sets have not been tested here.

## 6. How to revert

- Profiles: run `Performance Profile.bat` and choose **R**.
- Pack defaults: everything in this change is one git commit on `main`; reverting that commit restores the old
  `options.txt`, `oculus.properties`, update script and manifest RAM value.

## 7. Still to do (needs the game running on a real PC)

1. Baseline and per-profile benchmarks with spark (`/spark profiler`, `/spark tps`, F3 frame graph): average FPS,
   1% lows, chunk loading, while standing still, flying through new terrain, inside a castle city, in the Twilight Forest.
2. Find the most expensive mods from that spark report and tune or replace only those.
3. Test Distant Horizons with Oculus and the castle cities, then decide whether to recommend it in-pack.
4. Check `Performance Profile.bat` on Windows — it was written and reviewed but not run (no Windows machine was
   reachable when it was made).


## 6. Re-check with access to a real install (6 Dec 2026)

Checked on the owner's PC (Ryzen 7 9800X3D, RTX 5080, 31 GB, 12 GB allocated) from the instance files and a full `latest.log`.
That machine is high-end, so it says nothing about low-end frame rates; nothing below is an FPS measurement.

| Finding | Effect | Status |
|---|---|---|
| `/locate` for AOF structures froze the server thread; ModernFix's watchdog logged **three ticks over 40 s** | Locate and new-chunk generation stall; on a weak CPU the same work hits worldgen threads harder | **Fixed in Buddies 1.23.2:** cheapest checks first, survey capped at ~500 height samples, rejected spots cached |
| Structure templates kept ~28 bytes per block in memory once used (5.5M blocks across all templates) | ~150 MB of heap held for the whole session after visiting castles/sea ruins | **Fixed:** packed to ~6 bytes per block |
| The owner's own `options.txt`: render 15, Complementary **Unbound** shaders, shadow distance 32 | Fine for that PC; it is his choice and the updater keeps it | Not changed. New installs still default to render 12 and Reimagined at shadow 8 |
| Every mod jar in the instance opens cleanly | The two `zip END header not found` lines in the log are a mod probing a non-jar file | Harmless |
| T.O Magic 'n Extras prints a warning that it is not fully compatible with Canary | Possible odd behaviour in that mod's features | Not changed; watch for reports. Removing Canary is the fallback |
| Other log noise (CIT unknown enchantments, Twilight Forest salt 0, Aether Redux sounds.json, a geckolib animation with `-` in another mod) | Cosmetic | Not ours; ignored |

Still not done: a spark profile on a low-end machine. On any PC: `/spark profiler start`, play two or three minutes
(fly through new chunks, walk into a castle), `/spark profiler stop`, and send the link.

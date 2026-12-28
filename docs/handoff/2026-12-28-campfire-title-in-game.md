# Campfire title screen: built into the game (28 Dec 2026)

Board #208, branch `main-session/campfire-title-scene`. Follows `2026-12-27-campfire-title-preview.md`.
**Not installed in the pack yet.** The owner approved the look on 28 Dec ("yeah it looks pretty good"), wants to try it
in game, said his character looked "kind of out of place", and wants the buttons kept "how base minecraft is".

## What it is
- **AOF: Title Screen** (`aof_title` 1.0.0, source in `title-mod/`): a small client-only mod that draws the scene live
  in place of Minecraft's spinning panorama. No video, no mixins. Each player sees their own skin, wide or slim arms.
- It is a separate mod so the title screen can change without a Buddies and Bosses release. The dragon needs Ice and
  Fire and Buddies and Bosses; without them the scene runs with no dragon.
- Settings in `config/aof_title-client.toml`: scene, player, dragon, particles, wind, edge smoothing, fire sound.
- Character: smaller, lit in smaller blocks, warm edge from the fire, softer blacks and whites.
- `title_screen_layout.txt`: cabin video off; Minecraft's logo and splash widgets hidden (the mod draws the stone logo,
  and Minecraft's own splash text beside it); FancyMenu's old fireflies off, because the scene has its own.

**The jar and the layout must ship together.** The layout alone gives Minecraft's panorama with no logo.

## Tested in a workspace client (1.20.1, Forge 47.4.28, FancyMenu 3.10.0; no graphics card)
- 1920x1080 at GUI scale 2 (the pack's default): normal buttons, fire and character clear.
- Runs through its loop; Options and back; new world, then Save and Quit back to the title screen; no crash.
- Owner's skin with slim arms, a default skin with wide arms, a 1720x720 window, and no Ice and Fire.
- The dragon used Buddies and Bosses' textures from a test resource pack, not from the real jar.

Not tested: frame rate on a real graphics card, the fire sound (no audio here), capes, GUI scales 3 and 4, the full pack.
In a small window (1280x720 at scale 2) the buttons cover the character's head, because they stay where Minecraft puts them.

## Build and test
`tools/title_scene/test-client/` has the Gradle files and scripts (paths are the workspace's). The player's skin and
Ice and Fire's model files are never committed. `export.py` writes the scene's layers into `title-mod/res`.

## Next
1. Owner tries it in his test instance.
2. After he approves: Main releases the jar with the layout. Ask him before deleting `title_screen_video_overgrown_cabin.mp4`
   and `title_screen_layout_OLD_custom_buttons_disabled.txt`; FancyMenu still tries to preload the video.

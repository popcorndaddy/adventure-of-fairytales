# Mystical Bees: the Hive Altar upgrade (beat sheet, rework batch 4)

> **Status: PROPOSED** (27 Dec 2026), waiting for the owner's approval of the preview. Board row #225.

The owner approved the story on 27 Dec: "pedestal items dissolve into golden pollen streams into the Core; the Core lifts and
turns as bees gather; honeycomb hex lines etch out from the centre, reshaping each pedestal in turn; the Core sinks in, one
pulse, and the bees settle into circling", and the new Hive Altar look ("Looks right"). The pedestals hold 4 Imperium
Essence on the four sides, with 2 Ancient Wax and 2 honeycomb blocks between them, alternating.

The script is `mysticalbees-mod/src/com/aof/mysticalbees/altar/HiveAltarForming.java` (pure Java, written under
`docs/animation-directive.md`); the preview is `tools/quality/rework_b4/upgrade_preview.py`, through
`tools/bench/javatest/forming_dump.sh`. 160 ticks (8 seconds).

| Ticks | Beat |
|---|---|
| 0 to 20 | Anticipation: the Core glows on the altar; the pedestal items stir and lift a little, one after another. |
| 20 to 70 | Each item, in turn round the ring, lifts and shrinks away as a stream of golden pollen arcs from it to the Core. The Core rises to about 2 blocks up, bobbing, and turns faster. From tick 30 eight bees fly in on wide spirals and fall into orbit round it. |
| 70 to 100 | Glowing honeycomb cells etch out over the ground from the altar, brightest at the front, until they pass the pedestals. |
| 100 to 125 | The pedestals reshape one after another round the ring: each squashes down a little, then the Hive Pedestal rises past its height and settles back. |
| 122 to 132 | The Core slows, then sinks into the altar; the altar squashes and rises as the Hive Altar. |
| 132 | One pulse: a ring of light rushes out over the ground and the hex cells flare. |
| 132 to 160 | The bees settle lower and slower, then go into the new hive through its inlay one by one; the cells fade. |

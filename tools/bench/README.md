# Test bench

A dedicated Forge server with the pack's mods, run in the sandbox so changes are tested in a real game before they
ship. Server files come from the PC: `Claude outputs\aof-testserver` (Forge installer output, zipped by `pack.ps1`),
plus the instance's `mods`, `config`, `defaultconfigs`, `kubejs`, `datapacks`, `patchouli_books` and
`mod_data/gml` (GML's cached mappings; the sandbox can't reach Mojang). Java 17 from Adoptium on GitHub.

Client-only mods the server refuses: CIT Resewn, Legendary Tooltips, LootBeams, Oculus, World Host.
PowerShell's Copy-Item treats `[` as a wildcard: copy bracketed jar names with -LiteralPath.

- `start.sh [tens of seconds]`: start the server, wait for "Done" or a crash report.
- `rcon.py "cmd" ...`: run commands (RCON on 25575, password in server.properties).
- `leafy_scenario.py [seconds]`: Leafy Traveler with the Sorting Charm in Organize mode among labelled, themed,
  mixed and empty chests; dumps every chest before and after.

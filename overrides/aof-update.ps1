<#
  Adventures of Fairytale - pack updater.

  Pulls the latest pack files (scripts, configs, assets, books, menus) from the GitHub repo and copies them into
  this CurseForge instance, so everyone on the team runs the same pack. Your own settings are never touched
  (options.txt, servers, worlds, screenshots, logs) except for a few one-time changes a pack update needs (listed as
  "applied" when they run). Most mods come through the CurseForge app; the updater lists any the instance is missing,
  and fetches a few itself from CurseForge's file server (Xaero's maps, Book of Dragons).

  Usage (from the instance folder, or double-click "Update Pack.bat"):
    powershell -ExecutionPolicy Bypass -File aof-update.ps1                 # update now
    powershell -ExecutionPolicy Bypass -File aof-update.ps1 -Schedule       # also update automatically at every Windows sign-in
    powershell -ExecutionPolicy Bypass -File aof-update.ps1 -Unschedule     # stop the automatic updates
    -Instance <folder>   instance folder (default: the folder this script is in)
    -Branch <name>       branch to follow (default: main, or unpack-pack while main doesn't hold the unpacked pack yet)
    -DryRun              show what would change without copying anything
    -Force               download and compare even if GitHub has no new commit since the last update
#>
param([string]$Instance = $PSScriptRoot, [string]$Branch = "", [string]$Repo = "popcorndaddy/adventure-of-fairytales",
      [switch]$Schedule, [switch]$Unschedule, [switch]$DryRun, [switch]$Quiet, [switch]$Force, [string]$ZipPath = "")
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'                                              # the progress bar makes Invoke-WebRequest crawl in Windows PowerShell
$TaskName = 'Adventures of Fairytale pack updater'
$Keep = @('options.txt', 'optionsof.txt', 'optionsshaders.txt', 'servers.dat', 'config\oculus.properties', 'config\embeddium-options.json')        # never overwritten
# pack defaults a player is expected to tweak: put in place once, then left alone
$Seed = @('config\xaero\*', 'config\xaerohud.txt', 'config\xaeroworldmap.txt', 'config\xaeropatreon.txt', 'local\ftbchunks\client-config.snbt')
# CurseForge mods the updater fetches itself from CurseForge's own file server if this instance doesn't have them yet
$Fetch = [ordered]@{
  '263420' = @('9067172', 'xaerominimap-forge-1.20.1-26.6.0.jar', 'xaerominimap-*.jar')          # Xaero's Minimap
  '317780' = @('9067273', 'xaeroworldmap-forge-1.20.1-1.47.0.jar', 'xaeroworldmap-*.jar')        # Xaero's World Map
  '887484' = @('7786445', 'xaeros_waystones_compatibility-1.1 - 1.20.1.jar', 'xaeros_waystones_compatibility-*.jar')
  '1413424' = @('9692305', 'bookofdragons-1.4.2-1.20.1.jar', 'bookofdragons-*.jar')                 # Book of Dragons
  '1766276' = @('9692279', 'faunaengine-1.3+1.20.1-forge.jar', 'faunaengine-*.jar')                 # FAUNA Engine (Book of Dragons needs it)
}
# mods the pack has dropped: moved aside (to mods-replaced) so they don't load next to their replacement
$Retired = @{ 'journeymap-*.jar' = "the pack uses Xaero's maps now"; 'aof_gatekeeper-*.jar' = "the Gatekeeper is part of AOF: Buddies and Bosses now" }
$Stamp = Join-Path $Instance '.aof-update-files.txt'                                   # files this updater installed
$ShaFile = Join-Path $Instance '.aof-update-commit.txt'                                 # commit last installed
$Log = Join-Path $Instance 'logs\aof-update.log'
function Say($m) { if (-not $Quiet) { Write-Host $m }; try { New-Item -ItemType Directory -Force (Split-Path $Log) | Out-Null; Add-Content $Log "$(Get-Date -Format s)  $m" } catch {} }

if ($Unschedule) { Unregister-ScheduledTask -TaskName $TaskName -Confirm:$false -ErrorAction SilentlyContinue; Say "Automatic updates turned off."; exit 0 }
if (-not (Test-Path (Join-Path $Instance 'mods'))) { Write-Host "'$Instance' doesn't look like a Minecraft instance (no mods folder). Pass -Instance <folder>."; exit 1 }
if ($Schedule) {
  $arg = "-NoProfile -WindowStyle Hidden -ExecutionPolicy Bypass -File `"$PSCommandPath`" -Instance `"$Instance`" -Quiet"
  $act = New-ScheduledTaskAction -Execute 'powershell.exe' -Argument $arg
  $trg = New-ScheduledTaskTrigger -AtLogOn -User $env:USERNAME
  Register-ScheduledTask -TaskName $TaskName -Action $act -Trigger $trg -Description "Keeps '$Instance' in sync with github.com/$Repo" -Force | Out-Null
  Say "Automatic updates on: the pack updates every time you sign in to Windows (task '$TaskName')."
}

# git's id for a file's content ("blob <size>\0" + bytes, SHA-1): matches the ids in GitHub's file list
function BlobSha([string]$path) {
  $bytes = [IO.File]::ReadAllBytes($path)
  $hdr = [Text.Encoding]::ASCII.GetBytes("blob $($bytes.Length)`0")
  $h = [Security.Cryptography.SHA1]::Create()
  [void]$h.TransformBlock($hdr, 0, $hdr.Length, $null, 0); [void]$h.TransformFinalBlock($bytes, 0, $bytes.Length)
  -join ($h.Hash | % { $_.ToString('x2') })
}
function FileSha1([string]$path) { (Get-FileHash $path -Algorithm SHA1).Hash }

# ---- find the pack files: GitHub's file list for the branch (only changed files get downloaded), or a local zip
$tmp = Join-Path $env:TEMP ("aof-update-" + [guid]::NewGuid().ToString('N').Substring(0, 8)); New-Item -ItemType Directory $tmp | Out-Null
try {
  [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
  $hdrs = @{ 'User-Agent' = 'aof-update' }
  $entries = @(); $manifest = $null; $sha = ''; $apiErr = ''
  if ($ZipPath) {
    $dir = Join-Path $tmp 'zip'; Expand-Archive $ZipPath $dir -Force
    $r = Get-ChildItem $dir -Directory | ? { Test-Path (Join-Path $_.FullName 'overrides') } | Select-Object -First 1
    if (-not $r) { Say "That zip has no overrides folder. Nothing changed."; exit 1 }
    $ov = Join-Path $r.FullName 'overrides'; $manifest = Join-Path $r.FullName 'manifest.json'
    if (-not $Branch) { $Branch = 'zip' }
    Get-ChildItem $ov -Recurse -File | % { $entries += [pscustomobject]@{ Rel = $_.FullName.Substring($ov.Length + 1); Sha = (BlobSha $_.FullName); Src = $_.FullName; Url = $null } }
  } else {
    $branches = if ($Branch) { @($Branch) } else { @('main', 'unpack-pack') }
    foreach ($b in $branches) {
      try { $c = Invoke-RestMethod -UseBasicParsing "https://api.github.com/repos/$Repo/commits/$b" -Headers $hdrs }
      catch { if ("$_" -match 'rate limit') { $apiErr = "GitHub only answers 60 update checks an hour per network; try again in a while." }; continue }
      if (-not $Force -and -not $DryRun -and (Test-Path $ShaFile) -and ((Get-Content $ShaFile -Raw).Trim() -eq "$b $($c.sha)")) {
        Say "Adventures of Fairytale is up to date ($b @ $($c.sha.Substring(0, 7)))."; exit 0
      }
      try { $tree = Invoke-RestMethod -UseBasicParsing "https://api.github.com/repos/$Repo/git/trees/$($c.sha)?recursive=1" -Headers $hdrs }
      catch { if ("$_" -match 'rate limit') { $apiErr = "GitHub only answers 60 update checks an hour per network; try again in a while." }; continue }
      $files = @($tree.tree | ? { $_.type -eq 'blob' -and $_.path.StartsWith('overrides/') })
      if (-not $files.Count) { continue }                                    # this branch doesn't hold the unpacked pack
      if ($tree.truncated) { Say "GitHub's file list for '$b' was cut short; some files may be missed this time." }
      $sha = $c.sha; $Branch = $b
      foreach ($f in $files) {
        $url = "https://raw.githubusercontent.com/$Repo/$sha/" + (($f.path -split '/' | % { [Uri]::EscapeDataString($_) }) -join '/')
        $entries += [pscustomobject]@{ Rel = $f.path.Substring(10).Replace('/', '\'); Sha = $f.sha; Src = $null; Url = $url }
      }
      $manifest = Join-Path $tmp 'manifest.json'
      try { Invoke-WebRequest -UseBasicParsing "https://raw.githubusercontent.com/$Repo/$sha/manifest.json" -OutFile $manifest } catch { $manifest = $null }
      break
    }
    if (-not $entries.Count) {
      if ($apiErr) { Say "$apiErr Nothing changed."; exit 1 }
      Say "Couldn't find the pack files on GitHub ($Repo, branches: $($branches -join ', ')). Nothing changed."; exit 1
    }
  }

  # ---- copy changed files
  $old = @{}; if (Test-Path $Stamp) { Get-Content $Stamp | % { $p = $_.Split("`t"); if ($p.Count -eq 2) { $old[$p[0]] = $p[1] } } }
  $new = @{}; $added = 0; $changed = 0; $removed = 0; $failed = 0
  foreach ($e in $entries) {
    $rel = $e.Rel
    if ($Keep -contains $rel) { continue }
    $new[$rel] = $e.Sha
    $dst = Join-Path $Instance $rel
    if (Test-Path $dst) {
      if (($Seed | ? { $rel -like $_ }) -and $old.ContainsKey($rel)) { continue }     # already seeded once: the player's settings win
      if ((BlobSha $dst) -eq $e.Sha) { continue }
      $what = 'updated '
    } else { $what = 'added   ' }
    if ($DryRun) { if ($what -eq 'added   ') { $added++ } else { $changed++ }; Say "  $what $rel"; continue }
    $part = Join-Path $tmp ([guid]::NewGuid().ToString('N'))
    try {
      if ($e.Url) { Invoke-WebRequest -UseBasicParsing $e.Url -OutFile $part } else { Copy-Item $e.Src $part }
      if ((BlobSha $part) -ne $e.Sha) { throw "the download didn't match GitHub's copy" }
      New-Item -ItemType Directory -Force (Split-Path $dst) | Out-Null; Move-Item $part $dst -Force
      if ($what -eq 'added   ') { $added++ } else { $changed++ }; Say "  $what $rel"
    } catch { $failed++; $new.Remove($rel); Say "  FAILED   $rel ($($_.Exception.Message))" }
  }
  # our own mods (overrides/mods): an older version left in mods/ would load twice and crash the game, so move it aside
  $aside = Join-Path $Instance 'mods-replaced'
  foreach ($e in ($entries | ? { $_.Rel -match '^mods\\[^\\]+\.jar$' })) {
    $keep = Split-Path $e.Rel -Leaf
    if ($keep -match '^(.+?)-\d[^-]*\.jar$') {
      $id = $Matches[1]
      Get-ChildItem (Join-Path $Instance 'mods') -Filter "$id-*.jar" | ? { $_.Name -ne $keep -and $_.Name -match ('^' + [regex]::Escape($id) + '-\d[^-]*\.jar$') } | % {
        $removed++; Say "  replaced mods\$($_.Name) (moved to mods-replaced)"
        if (-not $DryRun) { New-Item -ItemType Directory -Force $aside | Out-Null; Move-Item $_.FullName (Join-Path $aside $_.Name) -Force }
      }
    }
  }
  # mods the pack has dropped
  foreach ($pat in $Retired.Keys) {
    foreach ($jar in @(Get-ChildItem (Join-Path $Instance 'mods') -Filter $pat -ErrorAction SilentlyContinue)) {
      $removed++; Say "  retired  mods\$($jar.Name) ($($Retired[$pat]); moved to mods-replaced)"
      if (-not $DryRun) {
        try { New-Item -ItemType Directory -Force $aside | Out-Null; Move-Item $jar.FullName (Join-Path $aside $jar.Name) -Force }
        catch { $failed++; Say "  couldn't move $($jar.Name) - close Minecraft and run the updater again" }
      }
    }
  }
  # CurseForge mods this instance is missing that the updater may fetch itself (from CurseForge's file server)
  foreach ($proj in $Fetch.Keys) {
    $fid, $fn, $pat = $Fetch[$proj]
    if (Get-ChildItem (Join-Path $Instance 'mods') -Filter $pat -ErrorAction SilentlyContinue) { continue }
    if ($DryRun) { $added++; Say "  would add mods\$fn"; continue }
    $u = "https://mediafilez.forgecdn.net/files/$($fid.Substring(0, 4))/$([int]$fid.Substring(4))/$([uri]::EscapeDataString($fn))"
    $part = Join-Path $tmp ([guid]::NewGuid().ToString('N'))
    try {
      Invoke-WebRequest -UseBasicParsing $u -OutFile $part -Headers $hdrs
      $b = [IO.File]::ReadAllBytes($part)
      if ($b.Length -lt 4096 -or $b[0] -ne 0x50 -or $b[1] -ne 0x4B) { throw 'not a mod file' }
      Move-Item $part (Join-Path $Instance "mods\$fn") -Force; $added++; Say "  added    mods\$fn (from CurseForge)"
    } catch { Say "  couldn't download $fn from CurseForge ($($_.Exception.Message)); install it in the CurseForge app" }
  }
  # one-time changes to files the updater otherwise never touches (your options and worlds): each runs once
  $OnceFile = Join-Path $Instance '.aof-update-once.txt'
  $once = @{}; if (Test-Path $OnceFile) { Get-Content $OnceFile | % { $once[$_] = $true } }
  function Once([string]$id, [scriptblock]$do) {
    if ($once[$id]) { return }
    if ($DryRun) { Say "  would apply once: $id"; return }
    try { & $do; Add-Content $OnceFile $id; $once[$id] = $true; Say "  applied  $id" } catch { Say "  couldn't apply $id ($($_.Exception.Message)); will try again next time" }
  }
  Once 'maps: Xaero keys, FTB map key off' {
    $op = Join-Path $Instance 'options.txt'
    if (-not (Test-Path $op)) { return }
    if (Get-Process javaw -ErrorAction SilentlyContinue) { throw 'Minecraft is open and would overwrite the keys when it closes - close it and run the updater again' }
    $set = [ordered]@{ 'key_key.ftbchunks.map' = 'key.keyboard.unknown'; 'key_key.ftbchunks.toggle_minimap' = 'key.keyboard.unknown'; 'key_key.ftbchunks.add_waypoint' = 'key.keyboard.unknown'; 'key_key.ftbchunks.waypoint_manager' = 'key.keyboard.unknown'; 'key_gui.xaero_open_map' = 'key.keyboard.m'; 'key_gui.xaero_open_settings' = 'key.keyboard.semicolon'; 'key_gui.xaero_minimap_settings' = 'key.keyboard.apostrophe'; 'key_gui.xaero_new_waypoint' = 'key.keyboard.period'; 'key_gui.xaero_waypoints_key' = 'key.keyboard.comma'; 'key_gui.xaero_enlarge_map' = 'key.keyboard.unknown'; 'key_gui.xaero_instant_waypoint' = 'key.keyboard.keypad.add'; 'key_gui.xaero_quick_confirm' = 'key.keyboard.right.shift' }
    $lines = [Collections.Generic.List[string]]@(Get-Content $op | ? { $_ -notmatch '^key_key\.journeymap\.' })
    foreach ($k in $set.Keys) {
      $i = -1; for ($j = 0; $j -lt $lines.Count; $j++) { if ($lines[$j].StartsWith("$($k):")) { $i = $j; break } }
      if ($i -ge 0) { $lines[$i] = "$($k):$($set[$k])" } else { $lines.Add("$($k):$($set[$k])") }
    }
    [IO.File]::WriteAllLines($op, $lines)                                               # UTF-8 without a BOM, as Minecraft writes it
  }
  Once 'maps: FTB map off in existing worlds' {
    Get-ChildItem (Join-Path $Instance 'saves') -Directory -ErrorAction SilentlyContinue | % {
      $f = Join-Path $_.FullName 'serverconfig\ftbchunks-world.snbt'
      if (Test-Path $f) {
        $t = [IO.File]::ReadAllText($f)
        $t = $t -replace '(force_disable_minimap\s*:\s*)false', '$1true' -replace '(require_game_stage\s*:\s*)false', '$1true'
        [IO.File]::WriteAllText($f, $t)
      }
    }
  }
  # files the updater put here earlier that the pack no longer has - removed only if you haven't edited them since
  foreach ($rel in $old.Keys) {
    if ($new.ContainsKey($rel)) { continue }
    $dst = Join-Path $Instance $rel
    if ((Test-Path $dst) -and ((BlobSha $dst) -eq $old[$rel] -or (FileSha1 $dst) -eq $old[$rel])) {
      $removed++; Say "  removed  $rel"; if (-not $DryRun) { Remove-Item $dst -Force }
    }
  }
  if (-not $DryRun) {
    # keep entries for files that failed this time so they are retried and never treated as removed
    foreach ($k in $old.Keys) { if (-not $new.ContainsKey($k) -and ($entries | ? { $_.Rel -eq $k })) { $new[$k] = $old[$k] } }
    $new.GetEnumerator() | % { "$($_.Key)`t$($_.Value)" } | Set-Content $Stamp
    if ($sha -and -not $failed) { "$Branch $sha" | Set-Content $ShaFile }
  }

  # ---- mods the pack lists that this instance doesn't have
  $missing = @()
  $mi = Join-Path $Instance 'minecraftinstance.json'
  if ((Test-Path $mi) -and $manifest -and (Test-Path $manifest)) {
    $have = @{}; (Get-Content $mi -Raw | ConvertFrom-Json).installedAddons | % { $have[[string]$_.addonID] = $true }
    $man = Get-Content $manifest -Raw | ConvertFrom-Json
    # CurseForge mods the pack ships itself in overrides/mods (open licence), so a locked CurseForge profile still gets them
    $bundled = @{ '967617' = 'entityjs-forge-*.jar' }
    foreach ($f in $man.files) {
      $id = [string]$f.projectID
      if ($have[$id]) { continue }
      if ($Fetch.Contains($id) -and (Get-ChildItem (Join-Path $Instance 'mods') -Filter $Fetch[$id][2] -ErrorAction SilentlyContinue)) { continue }
      if ($bundled.ContainsKey($id) -and (Get-ChildItem (Join-Path $Instance 'mods') -Filter $bundled[$id] -ErrorAction SilentlyContinue)) { continue }
      $missing += $f.projectID
    }
  }
  $verb = if ($DryRun) { 'would change' } else { 'changed' }
  Say "Adventures of Fairytale ($Branch): $added added, $changed updated, $removed removed - $verb."
  if ($failed) { Say "$failed file(s) couldn't be downloaded; run the updater again to retry them." }
  if ($missing.Count) {
    Say "The pack also needs $($missing.Count) mod(s) this instance doesn't have (CurseForge project IDs: $($missing -join ', '))."
    Say "  Install them in the CurseForge app (search the mod, or re-import the pack zip). Then run this again."
  }
  if (($added + $changed + $removed) -gt 0 -and -not $DryRun) { Say "Restart Minecraft (or run /reload for data-only changes) to use the new files." }
} finally { Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue }

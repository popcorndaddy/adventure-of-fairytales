<#
  Adventures of Fairytale - performance profiles.
  Sets render/simulation distance, graphics, particles, clouds, mipmaps, shaders and Embeddium leaf/weather quality
  for one of four profiles (potato, low, medium, high). Everything it changes is backed up first, and "restore" puts
  the last backup back. Run it with the game closed, from "Performance Profile.bat" in the instance folder.
#>
param([string]$Profile = '')

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot                  # the instance folder (this script lives in performance\)
$Opt = Join-Path $Root 'options.txt'
$Ocu = Join-Path $Root 'config\oculus.properties'
$Emb = Join-Path $Root 'config\embeddium-options.json'
$Bak = Join-Path $Root 'performance\backups'

if (Get-Process javaw -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like 'Minecraft*' }) {
    Write-Host 'Close Minecraft first, then run this again.' -ForegroundColor Yellow; exit 1
}

if (-not $Profile) {
    Write-Host ''
    Write-Host 'Adventures of Fairytale - performance profile' -ForegroundColor Cyan
    Write-Host '  1  Potato  - very weak PCs and old integrated graphics (6 chunks, fast graphics, no shaders)'
    Write-Host '  2  Low     - integrated graphics / older GPUs (8 chunks, fast graphics, no shaders)'
    Write-Host '  3  Medium  - entry-level gaming PCs (12 chunks, fancy graphics, no shaders)'
    Write-Host '  4  High    - GTX 1660 / RX 6600 class and up (16 chunks, shaders on)'
    Write-Host '  R  Restore - put back the settings from before the last change'
    $c = Read-Host 'Choose'
    $Profile = @{ '1' = 'potato'; '2' = 'low'; '3' = 'medium'; '4' = 'high'; 'r' = 'restore'; 'R' = 'restore' }[$c]
    if (-not $Profile) { Write-Host 'Nothing changed.'; exit 0 }
}

if ($Profile -eq 'restore') {
    $last = Get-ChildItem $Bak -Directory -ErrorAction SilentlyContinue | Sort-Object Name | Select-Object -Last 1
    if (-not $last) { Write-Host 'No backup to restore.'; exit 1 }
    foreach ($f in Get-ChildItem $last.FullName -File) {
        $dest = if ($f.Name -eq 'options.txt') { $Opt } else { Join-Path $Root "config\$($f.Name)" }
        Copy-Item $f.FullName $dest -Force
    }
    Write-Host "Restored settings from $($last.Name)." -ForegroundColor Green; exit 0
}

$spec = Join-Path $PSScriptRoot "$Profile.json"
if (-not (Test-Path $spec)) { Write-Host "Unknown profile '$Profile'."; exit 1 }
$P = Get-Content $spec -Raw | ConvertFrom-Json

# back up everything this touches
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$dir = Join-Path $Bak $stamp
New-Item -ItemType Directory -Force -Path $dir | Out-Null
foreach ($f in @($Opt, $Ocu, $Emb)) { if (Test-Path $f) { Copy-Item $f $dir } }

# options.txt: replace the keys we manage, keep every other line exactly as it was
$lines = if (Test-Path $Opt) { [System.Collections.Generic.List[string]](Get-Content $Opt) } else { [System.Collections.Generic.List[string]]::new() }
foreach ($prop in $P.options.PSObject.Properties) {
    $key = $prop.Name; $val = "$($prop.Value)"
    $i = -1
    for ($k = 0; $k -lt $lines.Count; $k++) { if ($lines[$k] -like "${key}:*") { $i = $k; break } }
    if ($i -ge 0) { $lines[$i] = "${key}:$val" } else { $lines.Add("${key}:$val") }
}
Set-Content -Path $Opt -Value $lines -Encoding UTF8

# shaders (Oculus)
if (Test-Path $Ocu) {
    $o = Get-Content $Ocu
    $o = $o | ForEach-Object {
        if ($_ -like 'enableShaders=*') { "enableShaders=$($P.shaders.ToString().ToLower())" }
        elseif ($_ -like 'maxShadowRenderDistance=*') { "maxShadowRenderDistance=$($P.shadow)" }
        elseif ($_ -like 'shaderPack=*' -and $P.shaderPack) { "shaderPack=$($P.shaderPack)" }
        else { $_ }
    }
    Set-Content -Path $Ocu -Value $o -Encoding UTF8
}

# Embeddium leaf and weather quality
if (Test-Path $Emb) {
    $e = Get-Content $Emb -Raw | ConvertFrom-Json
    $e.quality.leaves_quality = $P.leaves
    $e.quality.weather_quality = $P.weather
    $e | ConvertTo-Json -Depth 8 | Set-Content -Path $Emb -Encoding UTF8
}

Write-Host "Applied the $Profile profile. Your old settings are saved in performance\backups\$stamp." -ForegroundColor Green
Write-Host 'Start the game from CurseForge as usual.'

# Builds touhou_spell_danmaku without ForgeGradle:
#   javac (official-mapped dev jars from the ForgeGradle cache)
#   -> jar (classes + resources + manifest)
#   -> reobfuscate official -> SRG with ForgeAutoRenamingTool, because the production
#      runtime is SRG-named (skipping this step is what caused NoSuchFieldError: CREATIVE_MODE_TAB).
#
# Usage:  powershell -ExecutionPolicy Bypass -File build.ps1 [-Version 1.3.1]
#
param(
    [string]$Version = "1.0.1"
)

$ErrorActionPreference = 'Stop'
$proj   = Split-Path -Parent $MyInvocation.MyCommand.Path
$src    = Join-Path $proj 'src\main\java'
$res    = Join-Path $proj 'src\main\resources'
$build  = Join-Path $proj 'build'
$outDir = Join-Path $build 'classes-official'
$libDir = Join-Path $build 'libs'
$gradle = Join-Path $env:USERPROFILE '.gradle\caches\forge_gradle'
$mcdir  = Join-Path $env:APPDATA '.minecraft'

New-Item -ItemType Directory -Force $build, $outDir, $libDir | Out-Null
Remove-Item -Recurse -Force $outDir -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force $outDir | Out-Null

# ---------------------------------------------------------------- 1. classpath
$forge = Join-Path $gradle "minecraft_user_repo\net\minecraftforge\forge\1.20.1-47.4.28_mapped_official_1.20.1\forge-1.20.1-47.4.28_mapped_official_1.20.1.jar"
if (-not (Test-Path $forge)) { throw "missing official-mapped Forge jar: $forge" }

$deps = @(
    "local\irons_spellbooks\1.20.1-3.16.3_mapped_official_1.20.1\irons_spellbooks-1.20.1-3.16.3_mapped_official_1.20.1.jar",
    "local\geckolib-forge\1.20.1-4.8.4_mapped_official_1.20.1\geckolib-forge-1.20.1-4.8.4_mapped_official_1.20.1.jar",
    "local\curios-forge\5.14.1+1.20.1_mapped_official_1.20.1\curios-forge-5.14.1+1.20.1_mapped_official_1.20.1.jar",
    "local\youkaishomecoming\2.8.0-cardpower_mapped_official_1.20.1\youkaishomecoming-2.8.0-cardpower_mapped_official_1.20.1.jar",
    "local\touhoulittlemaid\1.5.3-forge+mc1.20.1_mapped_official_1.20.1\touhoulittlemaid-1.5.3-forge+mc1.20.1_mapped_official_1.20.1.jar",
    "local\bettercombat-forge\1.9.0+1.20.1_mapped_official_1.20.1\bettercombat-forge-1.9.0+1.20.1_mapped_official_1.20.1.jar",
    "local\l2library\2.4.25-slim_mapped_official_1.20.1\l2library-2.4.25-slim_mapped_official_1.20.1.jar",
    "local\l2serial\1.2.4_mapped_official_1.20.1\l2serial-1.2.4_mapped_official_1.20.1.jar",
    "local\l2damagetracker\0.3.7_mapped_official_1.20.1\l2damagetracker-0.3.7_mapped_official_1.20.1.jar",
    "local\l2harvester\0.1.2_mapped_official_1.20.1\l2harvester-0.1.2_mapped_official_1.20.1.jar",
    "local\l2modularblock\1.1.0_mapped_official_1.20.1\l2modularblock-1.1.0_mapped_official_1.20.1.jar",
    "local\Registrate-MC1.20\1.3.11_mapped_official_1.20.1\Registrate-MC1.20-1.3.11_mapped_official_1.20.1.jar",
    "local\mixinextras-forge\0.4.1_mapped_official_1.20.1\mixinextras-forge-0.4.1_mapped_official_1.20.1.jar",
    "local\TerraBlender-forge\1.20.1-3.0.1.10_mapped_official_1.20.1\TerraBlender-forge-1.20.1-3.0.1.10_mapped_official_1.20.1.jar"
) | ForEach-Object { Join-Path (Join-Path $gradle 'deobf_dependencies') $_ } | Where-Object { Test-Path $_ }

$annotations = Get-ChildItem (Join-Path $env:USERPROFILE '.gradle\caches\modules-2') -Recurse -File -Filter 'annotations-24.0.1.jar' -ErrorAction SilentlyContinue |
    Select-Object -First 1 -ExpandProperty FullName

$libs = Get-ChildItem (Join-Path $mcdir 'libraries') -Recurse -File -Filter *.jar | Where-Object {
    $_.FullName -notmatch '\\net\\minecraft\\' -and (
        $_.FullName -notmatch '\\net\\minecraftforge\\' -or
        $_.FullName -match '47\.4\.28' -or
        $_.FullName -match '\\eventbus\\' -or
        $_.FullName -match '\\forgespi\\'
    )
} | ForEach-Object FullName

$cp = @($forge) + $deps + @($annotations) + $libs | Where-Object { $_ }

# ---------------------------------------------------------------- 2. compile
$sources = Get-ChildItem -Recurse -File -Filter *.java $src | ForEach-Object FullName
$argFile = Join-Path $build 'argfile.txt'
$argLines = @(
    ('-cp "' + (($cp | ForEach-Object { $_ -replace '\\', '/' }) -join ';') + '"'),
    ('-d "' + ($outDir -replace '\\', '/') + '"'),
    '-encoding UTF-8',
    '-proc:none',
    '-nowarn'
) + ($sources | ForEach-Object { '"' + ($_ -replace '\\', '/') + '"' })
[System.IO.File]::WriteAllLines($argFile, $argLines, (New-Object System.Text.UTF8Encoding($false)))

$prev = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
& javac "@$argFile" *> (Join-Path $build 'javac.log')
$code = $LASTEXITCODE
$ErrorActionPreference = $prev
if ($code -ne 0) {
    Get-Content (Join-Path $build 'javac.log') -Tail 40
    throw "javac failed (see build\javac.log)"
}

# ---------------------------------------------------------------- 3. package (dev names)
$manifest = @"
Manifest-Version: 1.0
Specification-Title: touhou_spell_danmaku
Specification-Vendor: zxyume
Specification-Version: 1
Implementation-Title: touhou_spell_danmaku
Implementation-Version: $Version
Implementation-Vendor: zxyume
MixinConfigs: touhou_spell_danmaku.mixins.json

"@
$manifestFile = Join-Path $build 'MANIFEST.MF'
[System.IO.File]::WriteAllText($manifestFile, $manifest, (New-Object System.Text.UTF8Encoding($false)))

$devJar = Join-Path $libDir "touhou_spell_danmaku-$Version-dev.jar"
Remove-Item -Force $devJar -ErrorAction SilentlyContinue
& jar cfm $devJar $manifestFile -C $outDir . -C $res .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

# ---------------------------------------------------------------- 4. reobfuscate official -> SRG
$fart = Get-ChildItem (Join-Path $gradle 'maven_downloader') -Recurse -File -Filter 'ForgeAutoRenamingTool-*-all.jar' |
    Select-Object -First 1 -ExpandProperty FullName
if (-not $fart) { throw "ForgeAutoRenamingTool not found in the ForgeGradle cache" }

$tsrg = Get-ChildItem (Join-Path $build 'reobfJar') -File -Filter '*.tsrg' | Select-Object -First 1 -ExpandProperty FullName
if (-not $tsrg) { throw "missing build\reobfJar\*.tsrg (run a ForgeGradle build once to generate it)" }

$srgJar = Join-Path $libDir "touhou_spell_danmaku-$Version.jar"
Remove-Item -Force $srgJar -ErrorAction SilentlyContinue

$fartArgs = Join-Path $build 'fart-args.txt'
$fartLines = @(
    ('-cp "' + ($fart -replace '\\', '/') + '"'),
    'net.minecraftforge.fart.Main',
    ('--input "' + ($devJar -replace '\\', '/') + '"'),
    ('--output "' + ($srgJar -replace '\\', '/') + '"'),
    ('--map "' + ($tsrg -replace '\\', '/') + '"'),
    '--ann-fix', '--ids-fix', '--src-fix', '--record-fix'
) + ($cp | ForEach-Object { '--lib "' + ($_ -replace '\\', '/') + '"' })
[System.IO.File]::WriteAllLines($fartArgs, $fartLines, (New-Object System.Text.UTF8Encoding($false)))

$ErrorActionPreference = 'Continue'
& java "@$fartArgs" *> (Join-Path $build 'fart.log')
$code = $LASTEXITCODE
$ErrorActionPreference = $prev
if ($code -ne 0 -or -not (Test-Path $srgJar)) {
    Get-Content (Join-Path $build 'fart.log') -Tail 25
    throw "FART reobfuscation failed (see build\fart.log)"
}

# sanity: dev-name leftovers would crash the SRG runtime
$leftover = 0
Get-ChildItem -Recurse -File -Filter *.class $outDir | ForEach-Object {
    $text = [System.Text.Encoding]::GetEncoding(28591).GetString([System.IO.File]::ReadAllBytes($_.FullName))
    if ($text -match 'fromNamespaceAndPath') { $leftover++ }
}
if ($leftover -gt 0) { Write-Warning "$leftover class(es) still reference dev-only names" }

$count = (Get-ChildItem -Recurse -File -Filter *.class $outDir).Count
Write-Host "OK -> $srgJar  ($count classes, SRG)"

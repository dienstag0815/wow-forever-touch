<#
.SYNOPSIS
  Baut den Windows-Helfer der Browser-Anmeldung (wow-session-bridge.exe) aus tools/wow-session-bridge.

.DESCRIPTION
  Wie tools/wow-session-bridge/build.sh (dieselben Compiler-Schalter, ohne sh), mit der ARM64-Werkzeugkette LLVM-MinGW
  (Ziel aarch64-w64-mingw32, UCRT). Die Kette wird nicht geladen: sie muss unter -Toolchain liegen. Fehlt sie, bricht das Skript mit
  einer klaren Meldung ab, bevor irgendetwas gebaut oder geschrieben wird.

  Das Ergebnis liegt in app/src/main/assets/wow-session-bridge.exe (von .gitignore ausgeschlossen, wird nie eingecheckt). Groesse und
  SHA-256 werden ausgegeben. Ohne diese Datei baut die App trotzdem, nur ist die Browser-Anmeldung dann gesperrt
  ("in diesem Bau nicht enthalten").

.PARAMETER Toolchain
  Ordner "bin" der Werkzeugkette (enthaelt aarch64-w64-mingw32-clang.exe).

.PARAMETER Output
  Zieldatei. Vorgabe: app/src/main/assets/wow-session-bridge.exe im Repository.

.EXAMPLE
  powershell -NoProfile -File tools\build_session_bridge.ps1
#>
[CmdletBinding()]
param(
    [string]$Toolchain = 'D:\Werkzeuge\llvm-mingw-20261104-ucrt-x86_64\bin',
    [string]$Output = ''
)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version 2.0

$repo = Split-Path -Parent $PSScriptRoot
$source = Join-Path $repo 'tools\wow-session-bridge'
if (-not $Output) { $Output = Join-Path $repo 'app\src\main\assets\wow-session-bridge.exe' }

function Stop-WithMessage([string]$message) {
    [Console]::Error.WriteLine("build_session_bridge: $message")
    exit 1
}

# --- Voraussetzungen, bevor etwas geschrieben wird ---
if (-not (Test-Path -LiteralPath $Toolchain -PathType Container)) {
    Stop-WithMessage "Die Werkzeugkette fehlt: Ordner '$Toolchain' nicht gefunden. Erwartet wird LLVM-MinGW 20261104 (UCRT, x86_64-Host) entpackt unter D:\Werkzeuge\llvm-mingw-20261104-ucrt-x86_64 (Parameter -Toolchain). Nichts wurde gebaut."
}
$clang = Join-Path $Toolchain 'aarch64-w64-mingw32-clang.exe'
if (-not (Test-Path -LiteralPath $clang -PathType Leaf)) {
    Stop-WithMessage "In '$Toolchain' fehlt aarch64-w64-mingw32-clang.exe. Ist es der Ordner 'bin' der Werkzeugkette? Nichts wurde gebaut."
}
foreach ($name in 'bridge.c', 'protocol.c', 'device_id.c', 'build.sh') {
    if (-not (Test-Path -LiteralPath (Join-Path $source $name) -PathType Leaf)) {
        Stop-WithMessage "Quelldatei fehlt: $(Join-Path $source $name). Nichts wurde gebaut."
    }
}

function Invoke-Native([string]$what, [string[]]$arguments) {
    & $clang @arguments
    if ($LASTEXITCODE -ne 0) { Stop-WithMessage "$what ist fehlgeschlagen (Exit $LASTEXITCODE). Das Ergebnis wurde nicht geschrieben." }
}

$work = Join-Path ([IO.Path]::GetTempPath()) ("wow-session-bridge-" + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $work | Out-Null
try {
    $map = "-ffile-prefix-map=$source=."
    # Keine PE-Zeitmarke, keine Build-ID, keine Fremdpfade: gleiche Werkzeugkette, gleiche Bytes (wie build.sh).
    Invoke-Native 'Uebersetzen von bridge.c' @('-std=c11', '-Os', '-Wall', '-Wextra', '-Werror', $map, '-c', (Join-Path $source 'bridge.c'), '-o', (Join-Path $work 'bridge.o'))
    Invoke-Native 'Uebersetzen von protocol.c' @('-std=c11', '-Os', '-Wall', '-Wextra', '-Werror', $map, '-c', (Join-Path $source 'protocol.c'), '-o', (Join-Path $work 'protocol.o'))
    Invoke-Native 'Uebersetzen von device_id.c' @('-std=c11', '-Os', '-Wall', '-Wextra', $map, '-Dprintf=bridge_device_printf', '-Dputs=bridge_device_puts', '-c', (Join-Path $source 'device_id.c'), '-o', (Join-Path $work 'device_id.o'))
    # -mwindows: ohne Konsolenfenster (es bliebe sonst vor dem Spiel stehen).
    $linked = Join-Path $work 'wow-session-bridge.exe'
    Invoke-Native 'Linken' @('-municode', '-mwindows', '-static', '-s', '-Wl,--no-insert-timestamp', '-Wl,--build-id=none',
        (Join-Path $work 'bridge.o'), (Join-Path $work 'protocol.o'), (Join-Path $work 'device_id.o'),
        '-lws2_32', '-lcrypt32', '-ladvapi32', '-liphlpapi', '-luser32', '-o', $linked)

    $target = [IO.Path]::GetFullPath($Output)
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $target) | Out-Null
    Copy-Item -LiteralPath $linked -Destination $target -Force
    $item = Get-Item -LiteralPath $target
    $hash = (Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash.ToLowerInvariant()
    Write-Output "Gebaut: $target"
    Write-Output "Groesse:  $($item.Length) Bytes"
    Write-Output "SHA-256: $hash"
}
finally {
    Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
}

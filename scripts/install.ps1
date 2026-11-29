[CmdletBinding()]
param([string]$Instance = (Join-Path $env:USERPROFILE 'curseforge\minecraft\Instances\Modded Minecraft'), [switch]$EnableFirstPerson)
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
$mods = (Get-Item -LiteralPath (Join-Path $Instance 'mods')).FullName
$version = [regex]::Match([IO.File]::ReadAllText((Join-Path $repo 'build.gradle')), "(?m)^version = '([^']+)'").Groups[1].Value
if (!$version) { throw 'Could not read the project version from build.gradle' }
$name = "emf-attachments-compat-1.21.1-$version.jar"
$jar = Join-Path $repo "build\libs\$name"
if (![IO.File]::Exists($jar)) { throw "Build the production jar first: $jar" }
$target = Join-Path $mods $name
$id = [guid]::NewGuid().ToString('N')
$backup = Join-Path $repo ('.local\installation-backup-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + $id)
$stage = Join-Path $mods ('.emfattachments-' + $id + '.tmp')
$changes = [Collections.Generic.List[object]]::new()
$firstPersonName = 'firstperson-neoforge-2.7.3-mc1.21.1.jar'
$enabled = Join-Path $mods $firstPersonName
$disabled = $enabled + '.disabled'
$lock = [IO.FileStream]::new((Join-Path $mods '.emfattachments-install.lock'), [IO.FileMode]::OpenOrCreate,
    [IO.FileAccess]::ReadWrite, [IO.FileShare]::None, 1, [IO.FileOptions]::DeleteOnClose)
try {
    New-Item -ItemType Directory -Path $backup | Out-Null
    $manifest = Join-Path $backup 'changes.json'
    try {
        $enable = $EnableFirstPerson -and ![IO.File]::Exists($enabled)
        if ($enable) {
            $firstPersonHash = (Get-FileHash -LiteralPath $disabled -Algorithm SHA256).Hash
            Copy-Item -LiteralPath $disabled -Destination $backup
        }
        Copy-Item -LiteralPath $jar -Destination $stage
        $hash = (Get-FileHash -LiteralPath $stage -Algorithm SHA256).Hash
        if ($hash -ne (Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash) { throw 'Staged jar checksum mismatch' }
        foreach ($old in Get-ChildItem -LiteralPath $mods -File | Where-Object {
            $_.Name -match '^(emf-attachments-compat-|fpm_x_compat-).*\.jar(\.disabled)?$'
        } | Sort-Object Name) {
            $oldPath = $old.FullName
            $backupPath = Join-Path $backup $old.Name
            $oldHash = (Get-FileHash -LiteralPath $oldPath -Algorithm SHA256).Hash
            # The backup may be on another volume. Finish the copy before removing the installed file.
            [IO.File]::Copy($oldPath, $backupPath)
            if ((Get-FileHash -LiteralPath $backupPath -Algorithm SHA256).Hash -ne $oldHash) {
                throw "Backup checksum mismatch: $backupPath"
            }
            [IO.File]::Delete($oldPath)
            $changes.Add(@{action='removed'; path=$oldPath; backup=$backupPath; sha256=$oldHash})
        }
        [IO.File]::Move($stage, $target)
        $changes.Add(@{action='installed'; path=$target; sha256=$hash})
        if ($enable) {
            [IO.File]::Move($disabled, $enabled)
            $changes.Add(@{action='enabled'; path=$enabled; previousPath=$disabled; sha256=$firstPersonHash})
        }
        ConvertTo-Json -InputObject $changes.ToArray() -Depth 5 | Set-Content -LiteralPath $manifest -Encoding UTF8
    } catch {
        $installError = $_
        $rollbackErrors = [Collections.Generic.List[string]]::new()
        for ($i = $changes.Count - 1; $i -ge 0; $i--) {
            $change = $changes[$i]
            try {
                switch ($change.action) {
                    'enabled'   { [IO.File]::Move($change.path, $change.previousPath) }
                    'installed' { [IO.File]::Delete($change.path) }
                    'removed'   { [IO.File]::Copy($change.backup, $change.path) }
                }
                $change.restored = $true
            } catch {
                $change.restored = $false
                $rollbackErrors.Add($_.Exception.Message)
            }
        }
        $failure = @{error=$installError.Exception.Message; changes=$changes.ToArray(); rollbackErrors=$rollbackErrors.ToArray()}
        ConvertTo-Json -InputObject $failure -Depth 5 | Set-Content -LiteralPath $manifest -Encoding UTF8
        if ($rollbackErrors.Count) { throw "Install failed and rollback needs attention. See $manifest" }
        throw $installError
    }
} finally {
    try { [IO.File]::Delete($stage) } finally { $lock.Dispose() }
}
Write-Output "Installed $name. Backup: $backup"
$changes | ForEach-Object { [pscustomobject]$_ } | Format-Table action,path

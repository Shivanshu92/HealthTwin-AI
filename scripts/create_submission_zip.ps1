[CmdletBinding()]
param(
    [string]$OutputPath
)

$ErrorActionPreference = 'Stop'
$script:ProjectRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..')).TrimEnd('\', '/')

if ([string]::IsNullOrWhiteSpace($OutputPath)) {
    $OutputPath = Join-Path $script:ProjectRoot 'HealthTwin-AI-submission.zip'
}

$archivePath = [System.IO.Path]::GetFullPath($OutputPath)
if (Test-Path -LiteralPath $archivePath) {
    throw "Refusing to overwrite existing archive: $archivePath"
}

$script:ExcludedDirectories = @(
    '.git', '.vscode', '.idea', '.ssh', 'mongo_data', 'node_modules',
    'target', 'dist', 'dist-ssr', 'venv', '.venv', 'env',
    '__pycache__', '.pytest_cache', 'logs', 'coverage', '.cache'
)

$script:ExcludedExtensions = @(
    '.log', '.zip', '.jar', '.war', '.class', '.pyc', '.pyo',
    '.bson', '.wt', '.dump', '.archive', '.sqlite', '.sqlite3', '.db',
    '.pem', '.key', '.p12', '.pfx', '.jks', '.keystore',
    '.bak', '.backup', '.old', '.tmp', '.temp'
)

function Test-ExcludedSubmissionPath {
    param([string]$RelativePath)

    $normalizedPath = $RelativePath.Replace('\', '/')
    $segments = $normalizedPath.Split('/')
    foreach ($segment in $segments) {
        if ($script:ExcludedDirectories -contains $segment) {
            return $true
        }
    }

    $fileName = $segments[-1]
    if ($fileName -match '^\.env(?:\..*)?$' -and $fileName -ne '.env.example') {
        return $true
    }
    if ($fileName -match '(?i)\.env$') {
        return $true
    }
    if ($fileName -match '^application-(?:local|secret|secrets)\.(?:properties|ya?ml)$') {
        return $true
    }
    if ($fileName -match '^(?:mongod\.lock|storage\.bson)$') {
        return $true
    }
    if ($fileName -match '^(?:id_rsa|id_ed25519)(?:\..*)?$') {
        return $true
    }
    if ($fileName -match '(?i)\.(?:bson|dump|sql)\.gz$') {
        return $true
    }

    $extension = [System.IO.Path]::GetExtension($fileName).ToLowerInvariant()
    return $script:ExcludedExtensions -contains $extension
}

function Add-SubmissionFiles {
    param([string]$Directory)

    foreach ($item in Get-ChildItem -LiteralPath $Directory -Force) {
        if ($item.PSIsContainer) {
            if ($script:ExcludedDirectories -contains $item.Name) {
                continue
            }
            Add-SubmissionFiles -Directory $item.FullName
            continue
        }

        if ($item.FullName.Equals($archivePath, [System.StringComparison]::OrdinalIgnoreCase)) {
            continue
        }

        $relativePath = $item.FullName.Substring($script:ProjectRoot.Length).TrimStart('\', '/')
        if (-not (Test-ExcludedSubmissionPath -RelativePath $relativePath)) {
            $script:SubmissionFiles.Add([pscustomobject]@{
                FullName = $item.FullName
                RelativePath = $relativePath
            })
        }
    }
}

$script:SubmissionFiles = New-Object 'System.Collections.Generic.List[object]'
Add-SubmissionFiles -Directory $script:ProjectRoot
if ($script:SubmissionFiles.Count -eq 0) {
    throw 'No project files remain after applying submission exclusions.'
}

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$archiveCreated = $false
$archive = $null
$stream = $null
try {
    $stream = [System.IO.File]::Open(
        $archivePath,
        [System.IO.FileMode]::CreateNew,
        [System.IO.FileAccess]::ReadWrite,
        [System.IO.FileShare]::None
    )
    $archiveCreated = $true
    $archive = [System.IO.Compression.ZipArchive]::new(
        $stream,
        [System.IO.Compression.ZipArchiveMode]::Create,
        $false
    )

    foreach ($file in $script:SubmissionFiles) {
        $entryName = $file.RelativePath.Replace('\', '/')
        $entry = $archive.CreateEntry($entryName, [System.IO.Compression.CompressionLevel]::Optimal)
        $entryStream = $entry.Open()
        $inputStream = $null
        try {
            $inputStream = [System.IO.File]::OpenRead($file.FullName)
            $inputStream.CopyTo($entryStream)
        }
        finally {
            if ($null -ne $inputStream) {
                $inputStream.Dispose()
            }
            $entryStream.Dispose()
        }
    }

    $archive.Dispose()
    $archive = $null
    $stream.Dispose()
    $stream = $null

    $readArchive = [System.IO.Compression.ZipFile]::OpenRead($archivePath)
    try {
        $unsafeEntries = @(
            foreach ($entry in $readArchive.Entries) {
                if (Test-ExcludedSubmissionPath -RelativePath $entry.FullName) {
                    $entry.FullName
                }
            }
        )
        if ($unsafeEntries.Count -gt 0) {
            throw "Archive contains excluded paths: $($unsafeEntries -join ', ')"
        }
    }
    finally {
        $readArchive.Dispose()
    }
}
catch {
    if ($null -ne $archive) {
        $archive.Dispose()
    }
    if ($null -ne $stream) {
        $stream.Dispose()
    }
    if ($archiveCreated -and (Test-Path -LiteralPath $archivePath)) {
        Remove-Item -LiteralPath $archivePath -Force
    }
    throw
}

Write-Output ("Created verified submission archive with {0} files: {1}" -f $script:SubmissionFiles.Count, $archivePath)
Write-Warning 'Review profile-gated demo credentials in source and documentation before public distribution; this packaging script does not redact source text.'

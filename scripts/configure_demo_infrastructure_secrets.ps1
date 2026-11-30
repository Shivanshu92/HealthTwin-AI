$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$envPath = Join-Path $projectRoot '.env.demo'
$gitignorePath = Join-Path $projectRoot '.gitignore'

if (-not (Test-Path -LiteralPath $envPath -PathType Leaf)) {
    throw '.env.demo does not exist. No values were generated.'
}
if (-not (Test-Path -LiteralPath $gitignorePath -PathType Leaf)) {
    throw '.gitignore is missing. No values were generated.'
}

$ignoreRules = [System.IO.File]::ReadAllLines($gitignorePath)
if (($ignoreRules -notcontains '.env.*') -or ($ignoreRules -contains '!.env.demo')) {
    throw '.gitignore must exclude .env.demo before infrastructure values can be generated.'
}

$infrastructureNames = @(
    'DEMO_MONGO_ROOT_USERNAME',
    'DEMO_MONGO_ROOT_PASSWORD',
    'DEMO_MONGO_APP_USERNAME',
    'DEMO_MONGO_APP_PASSWORD',
    'DEMO_APP_JWT_SECRET'
)
$demoNames = @(
    'APP_DEMO_ADMIN_EMAIL',
    'APP_DEMO_ADMIN_PASSWORD',
    'APP_DEMO_DOCTOR_EMAIL',
    'APP_DEMO_DOCTOR_PASSWORD',
    'APP_DEMO_PATIENT_ONE_EMAIL',
    'APP_DEMO_PATIENT_ONE_PASSWORD',
    'APP_DEMO_PATIENT_TWO_EMAIL',
    'APP_DEMO_PATIENT_TWO_PASSWORD'
)
$requiredNames = $infrastructureNames + $demoNames

$originalText = [System.IO.File]::ReadAllText($envPath)
$originalHash = (Get-FileHash -LiteralPath $envPath -Algorithm SHA256).Hash
$newline = if ($originalText.Contains("`r`n")) { "`r`n" } elseif ($originalText.Contains("`n")) { "`n" } else { "`r" }
$hasTrailingNewline = $originalText.EndsWith("`n") -or $originalText.EndsWith("`r")
$lines = [System.Text.RegularExpressions.Regex]::Split($originalText, "\r\n|\n|\r")
if ($hasTrailingNewline -and $lines.Count -gt 0 -and $lines[-1] -eq '') {
    $lines = $lines[0..($lines.Count - 2)]
}

$counts = @{}
$values = @{}
$assignmentLines = @{}
foreach ($line in $lines) {
    if ($line -match '^[ \t]*([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
        $name = $Matches[1]
        if ($counts.ContainsKey($name)) {
            $counts[$name]++
        } else {
            $counts[$name] = 1
            $values[$name] = $Matches[2].Trim()
            $assignmentLines[$name] = $line
        }
    }
}

foreach ($name in $counts.Keys) {
    if ($counts[$name] -gt 1) {
        throw '.env.demo contains duplicate variable assignments. No values were generated.'
    }
}
foreach ($name in $requiredNames) {
    if (-not $counts.ContainsKey($name) -or $counts[$name] -ne 1) {
        throw '.env.demo is missing a required variable or contains duplicate assignments. No values were generated.'
    }
}

$accountSnapshot = @{}
foreach ($name in $demoNames) {
    $accountSnapshot[$name] = $assignmentLines[$name]
    if ([string]::IsNullOrWhiteSpace($values[$name])) {
        throw '.env.demo contains an unpopulated demo account variable. No values were generated.'
    }
}

if ($values['DEMO_MONGO_ROOT_PASSWORD'] -and $values['DEMO_MONGO_ROOT_PASSWORD'].Length -lt 32) {
    throw 'The existing DEMO_MONGO_ROOT_PASSWORD is shorter than 32 characters. It was not changed.'
}
if ($values['DEMO_MONGO_APP_USERNAME'] -and $values['DEMO_MONGO_APP_USERNAME'] -notmatch '^[A-Za-z0-9_-]{3,64}$') {
    throw 'The existing DEMO_MONGO_APP_USERNAME is invalid. It was not changed.'
}
if ($values['DEMO_MONGO_APP_PASSWORD'] -and $values['DEMO_MONGO_APP_PASSWORD'] -notmatch '^[A-Za-z0-9_-]{32,}$') {
    throw 'The existing DEMO_MONGO_APP_PASSWORD is invalid. It was not changed.'
}
if ($values['DEMO_APP_JWT_SECRET']) {
    try {
        $existingJwtBytes = [Convert]::FromBase64String($values['DEMO_APP_JWT_SECRET'])
        if ($existingJwtBytes.Length -lt 32) {
            throw 'short'
        }
    } catch {
        throw 'The existing DEMO_APP_JWT_SECRET is invalid or too short. It was not changed.'
    }
}

$random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789-_'
$generated = @{}
$usedPasswords = @()

function New-CryptoUrlSafeString {
    param(
        [System.Security.Cryptography.RandomNumberGenerator]$Generator,
        [string]$CharacterSet,
        [int]$Length
    )

    $characters = New-Object 'System.Collections.Generic.List[char]'
    $buffer = New-Object byte[] 64
    $limit = [Math]::Floor(256 / $CharacterSet.Length) * $CharacterSet.Length
    while ($characters.Count -lt $Length) {
        $Generator.GetBytes($buffer)
        foreach ($byte in $buffer) {
            if ($byte -ge $limit) {
                continue
            }
            [void]$characters.Add($CharacterSet[[int]$byte % $CharacterSet.Length])
            if ($characters.Count -eq $Length) {
                break
            }
        }
    }
    return -join $characters.ToArray()
}

function New-CryptoUsername {
    param(
        [System.Security.Cryptography.RandomNumberGenerator]$Generator,
        [string]$Prefix,
        [string[]]$Unavailable
    )

    do {
        $suffixBytes = New-Object byte[] 12
        $Generator.GetBytes($suffixBytes)
        $candidate = $Prefix + [BitConverter]::ToString($suffixBytes).Replace('-', '').ToLowerInvariant()
    } while ($Unavailable -contains $candidate)
    return $candidate
}

try {
    $existingRootUsername = $values['DEMO_MONGO_ROOT_USERNAME']
    $existingAppUsername = $values['DEMO_MONGO_APP_USERNAME']
    if ($existingRootUsername -and $existingAppUsername -and $existingRootUsername -eq $existingAppUsername) {
        throw 'The existing MongoDB root and application usernames must be distinct. Neither was changed.'
    }

    $unavailableUsernames = @($existingRootUsername, $existingAppUsername) | Where-Object { $_ }
    if (-not $existingRootUsername) {
        $generated['DEMO_MONGO_ROOT_USERNAME'] = New-CryptoUsername $random 'demo_root_' $unavailableUsernames
        $unavailableUsernames += $generated['DEMO_MONGO_ROOT_USERNAME']
    }
    if (-not $existingAppUsername) {
        $generated['DEMO_MONGO_APP_USERNAME'] = New-CryptoUsername $random 'demo_app_' $unavailableUsernames
    }

    foreach ($name in @('DEMO_MONGO_ROOT_PASSWORD', 'DEMO_MONGO_APP_PASSWORD')) {
        if (-not $values[$name]) {
            do {
                $password = New-CryptoUrlSafeString $random $alphabet 48
            } while ($usedPasswords -contains $password)
            $usedPasswords += $password
            $generated[$name] = $password
        }
    }

    if (-not $values['DEMO_APP_JWT_SECRET']) {
        $jwtBytes = New-Object byte[] 32
        $random.GetBytes($jwtBytes)
        $generated['DEMO_APP_JWT_SECRET'] = [Convert]::ToBase64String($jwtBytes)
    }
} finally {
    $random.Dispose()
}

$updatedLines = foreach ($line in $lines) {
    if ($line -match '^([ \t]*)(DEMO_MONGO_ROOT_USERNAME|DEMO_MONGO_ROOT_PASSWORD|DEMO_MONGO_APP_USERNAME|DEMO_MONGO_APP_PASSWORD|DEMO_APP_JWT_SECRET)([ \t]*=[ \t]*)(.*)$') {
        $name = $Matches[2]
        if ($generated.ContainsKey($name)) {
            '{0}{1}{2}{3}' -f $Matches[1], $name, $Matches[3], $generated[$name]
            continue
        }
    }
    $line
}

$updatedText = [string]::Join($newline, [string[]]$updatedLines)
if ($hasTrailingNewline) {
    $updatedText += $newline
}

$updatedValues = @{}
$updatedAssignmentLines = @{}
foreach ($line in $updatedLines) {
    if ($line -match '^[ \t]*([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
        $updatedValues[$Matches[1]] = $Matches[2].Trim()
        $updatedAssignmentLines[$Matches[1]] = $line
    }
}
foreach ($name in $demoNames) {
    if ($updatedAssignmentLines[$name] -cne $accountSnapshot[$name]) {
        throw 'Demo account configuration changed during preparation. No file was written.'
    }
}
foreach ($name in $infrastructureNames) {
    if ([string]::IsNullOrWhiteSpace($updatedValues[$name])) {
        throw 'Infrastructure configuration remains incomplete. No file was written.'
    }
}

if ($generated.Count -eq 0) {
    Write-Output 'All required infrastructure values are already configured. No file changes were made.'
    return
}

$tempPath = Join-Path $projectRoot ('.env.demo.' + [Guid]::NewGuid().ToString('N') + '.tmp')
$tempStream = $null
$stage = 'Temporary file creation'
try {
    $encoding = [System.Text.UTF8Encoding]::new($false)
    $tempBytes = $encoding.GetBytes($updatedText)
    $tempStream = [System.IO.File]::Open(
        $tempPath,
        [System.IO.FileMode]::CreateNew,
        [System.IO.FileAccess]::Write,
        [System.IO.FileShare]::None
    )
    $stage = 'Temporary file write'
    $tempStream.Write($tempBytes, 0, $tempBytes.Length)
    $tempStream.Flush()
    $tempStream.Dispose()
    $tempStream = $null

    $stage = 'Content/hash verification'
    if ((Get-FileHash -LiteralPath $envPath -Algorithm SHA256).Hash -cne $originalHash) {
        throw 'The environment file changed during preparation. No update was applied.'
    }

    $stage = 'Atomic replacement'
    [System.IO.File]::Replace(
        $tempPath,
        $envPath,
        [System.Management.Automation.Language.NullString]::Value
    )

    $stage = 'Final verification'
    $finalLines = [System.IO.File]::ReadAllLines($envPath)
    $finalCounts = @{}
    $finalValues = @{}
    $finalAssignmentLines = @{}
    foreach ($line in $finalLines) {
        if ($line -match '^[ \t]*([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
            $name = $Matches[1]
            if ($finalCounts.ContainsKey($name)) {
                $finalCounts[$name]++
            } else {
                $finalCounts[$name] = 1
            }
            $finalValues[$name] = $Matches[2].Trim()
            $finalAssignmentLines[$name] = $line
        }
    }
    foreach ($name in $requiredNames) {
        if (-not $finalCounts.ContainsKey($name) -or $finalCounts[$name] -ne 1) {
            throw 'Final verification found a missing or duplicate required variable.'
        }
    }
    foreach ($name in $demoNames) {
        if ($finalAssignmentLines[$name] -cne $accountSnapshot[$name]) {
            throw 'Final verification found a changed demo account assignment.'
        }
    }
    foreach ($name in $infrastructureNames) {
        if ($finalValues[$name] -cne $updatedValues[$name]) {
            throw 'Final verification found a changed infrastructure assignment.'
        }
    }
} catch {
    $failure = $_.Exception
    while ($null -ne $failure.InnerException) {
        $failure = $failure.InnerException
    }
    $exceptionType = $failure.GetType().FullName
    $hresult = '0x{0:X8}' -f $failure.HResult
    $cleanupDiagnostics = @()

    if ($null -ne $tempStream) {
        try {
            $tempStream.Dispose()
        } catch {
            $cleanupFailure = $_.Exception
            while ($null -ne $cleanupFailure.InnerException) {
                $cleanupFailure = $cleanupFailure.InnerException
            }
            $cleanupHresult = '0x{0:X8}' -f $cleanupFailure.HResult
            $cleanupDiagnostics += "Temporary stream cleanup exception type: $($cleanupFailure.GetType().FullName); HResult: $cleanupHresult."
        }
    }
    if (Test-Path -LiteralPath $tempPath) {
        try {
            Remove-Item -LiteralPath $tempPath -Force
        } catch {
            $cleanupFailure = $_.Exception
            while ($null -ne $cleanupFailure.InnerException) {
                $cleanupFailure = $cleanupFailure.InnerException
            }
            $cleanupHresult = '0x{0:X8}' -f $cleanupFailure.HResult
            $cleanupDiagnostics += "Temporary file cleanup exception type: $($cleanupFailure.GetType().FullName); HResult: $cleanupHresult."
        }
    }
    $message = "Demo infrastructure update failed at stage '$stage'. Exception type: $exceptionType; HResult: $hresult. Secret values were not included."
    if ($cleanupDiagnostics.Count -gt 0) {
        $message += ' ' + [string]::Join(' ', [string[]]$cleanupDiagnostics)
    }
    throw $message
}

Write-Output 'Configured missing demo infrastructure values. Existing demo accounts were preserved; no secret values were displayed.'

$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$templatePath = Join-Path $projectRoot '.env.demo.example'
$outputPath = Join-Path $projectRoot '.env.demo'
$gitignorePath = Join-Path $projectRoot '.gitignore'

if (Test-Path -LiteralPath $outputPath) {
    throw 'Refusing to overwrite the existing .env.demo file. No credentials were generated.'
}
if (-not (Test-Path -LiteralPath $templatePath) -or -not (Test-Path -LiteralPath $gitignorePath)) {
    throw 'The demo environment template or .gitignore file is missing.'
}

$ignoreRules = [System.IO.File]::ReadAllLines($gitignorePath)
if (($ignoreRules -notcontains '.env.*') -or ($ignoreRules -contains '!.env.demo')) {
    throw '.gitignore must exclude .env.demo before credentials can be generated.'
}

$requiredNames = @(
    'APP_DEMO_ADMIN_EMAIL',
    'APP_DEMO_ADMIN_PASSWORD',
    'APP_DEMO_DOCTOR_EMAIL',
    'APP_DEMO_DOCTOR_PASSWORD',
    'APP_DEMO_PATIENT_ONE_EMAIL',
    'APP_DEMO_PATIENT_ONE_PASSWORD',
    'APP_DEMO_PATIENT_TWO_EMAIL',
    'APP_DEMO_PATIENT_TWO_PASSWORD'
)

$templateLines = [System.IO.File]::ReadAllLines($templatePath)
$assignmentCounts = @{}
$templateValues = @{}
foreach ($line in $templateLines) {
    if ($line -match '^([A-Z][A-Z0-9_]*)=(.*)$') {
        $name = $Matches[1]
        if ($assignmentCounts.ContainsKey($name)) {
            $assignmentCounts[$name]++
        } else {
            $assignmentCounts[$name] = 1
            $templateValues[$name] = $Matches[2]
        }
    }
}

foreach ($name in $requiredNames) {
    if (-not $assignmentCounts.ContainsKey($name) -or $assignmentCounts[$name] -ne 1 -or $templateValues[$name] -ne '') {
        throw 'The template must contain each required demo variable exactly once with a blank value.'
    }
}

$alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789-_'
$passwordLength = 32
$random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$generatedValues = @{}
$usedPasswords = @()

try {
    $runId = [Guid]::NewGuid().ToString('N')
    $generatedValues['APP_DEMO_ADMIN_EMAIL'] = "demo-admin-$runId@healthtwin.invalid"
    $generatedValues['APP_DEMO_DOCTOR_EMAIL'] = "demo-doctor-$runId@healthtwin.invalid"
    $generatedValues['APP_DEMO_PATIENT_ONE_EMAIL'] = "demo-patient-one-$runId@healthtwin.invalid"
    $generatedValues['APP_DEMO_PATIENT_TWO_EMAIL'] = "demo-patient-two-$runId@healthtwin.invalid"

    foreach ($name in @(
        'APP_DEMO_ADMIN_PASSWORD',
        'APP_DEMO_DOCTOR_PASSWORD',
        'APP_DEMO_PATIENT_ONE_PASSWORD',
        'APP_DEMO_PATIENT_TWO_PASSWORD'
    )) {
        do {
            $characters = New-Object 'System.Collections.Generic.List[char]'
            $buffer = New-Object byte[] 64
            $randomLimit = [Math]::Floor(256 / $alphabet.Length) * $alphabet.Length

            while ($characters.Count -lt $passwordLength) {
                $random.GetBytes($buffer)
                foreach ($byte in $buffer) {
                    if ($byte -ge $randomLimit) {
                        continue
                    }

                    [void]$characters.Add($alphabet[[int]$byte % $alphabet.Length])
                    if ($characters.Count -eq $passwordLength) {
                        break
                    }
                }
            }

            $password = -join $characters.ToArray()
        } while ($usedPasswords -contains $password)

        $usedPasswords += $password
        $generatedValues[$name] = $password
    }
} finally {
    $random.Dispose()
}

$outputLines = foreach ($line in $templateLines) {
    if ($line -match '^([A-Z][A-Z0-9_]*)=') {
        $name = $Matches[1]
        if ($generatedValues.ContainsKey($name)) {
            '{0}={1}' -f $name, $generatedValues[$name]
            continue
        }
    }

    $line
}
$content = [string]::Join([Environment]::NewLine, [string[]]$outputLines) + [Environment]::NewLine
$encoding = [System.Text.UTF8Encoding]::new($false)
$bytes = $encoding.GetBytes($content)
$stream = $null
$createdOutput = $false

try {
    $stream = [System.IO.File]::Open(
        $outputPath,
        [System.IO.FileMode]::CreateNew,
        [System.IO.FileAccess]::Write,
        [System.IO.FileShare]::None
    )
    $createdOutput = $true
    $stream.Write($bytes, 0, $bytes.Length)
    $stream.Flush()
    $stream.Dispose()
    $stream = $null
} catch {
    if ($null -ne $stream) {
        $stream.Dispose()
    }
    if ($createdOutput -and (Test-Path -LiteralPath $outputPath)) {
        Remove-Item -LiteralPath $outputPath -Force
    }
    throw 'Could not create .env.demo. No existing environment file was overwritten.'
}

Write-Output 'Created .env.demo with four synthetic accounts and unique 32-character passwords. Secret values were not displayed.'

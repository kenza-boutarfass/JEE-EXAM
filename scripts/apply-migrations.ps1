<#
  Apply V1-V3 migrations to an isolated BankCore demonstration database.
  Does not stop, recreate or alter any already-running infrastructure service.
#>
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root '.env'
$values = @{}
if (Test-Path $envFile) {
    foreach ($line in Get-Content $envFile) {
        if ($line -match '^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*?)\s*$') {
            $values[$matches[1]] = $matches[2]
        }
    }
}

$db = if ($env:BANKCORE_DEMO_DB) { $env:BANKCORE_DEMO_DB } else { 'bankcore_demo' }
$user = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { $values['POSTGRES_USER'] }
if ($db -notmatch '^[A-Za-z0-9_]+$') { throw 'BANKCORE_DEMO_DB must be a plain SQL identifier.' }
if (-not $user -or $user -notmatch '^[A-Za-z0-9_]+$') { throw 'POSTGRES_USER is missing or invalid.' }

$migrations = @(
    'V1__client_account_model.sql',
    'V2__client_documents.sql',
    'V3__beneficiaries.sql',
    'V4__transfers.sql',
    'V5__scheduled_transfers_and_rm01.sql',
    'V6__credits_and_rm02.sql',
    'V7__admin_delegations_and_audit_rm08.sql',
    'V8__agency_products_many_to_many.sql'
)

Push-Location $root
try {
    $compose = @('compose', '-f', 'docker-compose.yml', 'exec', '-T', 'postgres')
    $exists = (& docker @compose psql -U $user -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$db'")
    if ($LASTEXITCODE -ne 0) { throw 'Unable to query PostgreSQL; start Docker Desktop and the existing postgres service first.' }

    if ($exists.Trim() -ne '1') {
        Write-Host "Creating isolated database '$db'..."
        & docker @compose psql -v ON_ERROR_STOP=1 -U $user -d postgres -c "CREATE DATABASE $db"
        if ($LASTEXITCODE -ne 0) { throw "Failed to create database '$db'." }
    } else {
        Write-Host "Database '$db' already exists; checking migration state before applying anything."
    }

    foreach ($file in $migrations) {
        $path = Join-Path $root "backend/bankcore-core/src/main/resources/db/migration/$file"
        Write-Host "Applying $file to '$db'..."
        Get-Content -Raw $path | & docker @compose psql -v ON_ERROR_STOP=1 -U $user -d $db -f -
        if ($LASTEXITCODE -ne 0) { throw "Migration $file failed (already applied or schema drift)." }
    }
    Write-Host 'Migrations applied successfully.'
} finally {
    Pop-Location
}

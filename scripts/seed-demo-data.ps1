<#
  Charge le jeu de données synthétiques D-11 dans la base isolée bankcore_demo :
  3 agences, 10 conseillers (+ 7 rôles de démo), 300 clients, 300 comptes, 1 000 opérations.
#>
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$db = if ($env:BANKCORE_DEMO_DB) { $env:BANKCORE_DEMO_DB } else { 'bankcore_demo' }
$user = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { 'bankcore' }

Push-Location $root
try {
    Write-Host "Seeding synthetic D-11 data into '$db'..."
    Get-Content -Raw (Join-Path $PSScriptRoot 'seed-demo-data.sql') |
        docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U $user -d $db -f -
    if ($LASTEXITCODE -ne 0) { throw 'Seed failed.' }

    docker compose exec -T postgres psql -U $user -d $db -c "
        SELECT 'agencies' AS table_name, COUNT(*) FROM agencies
        UNION ALL SELECT 'advisors', COUNT(*) FROM bank_users WHERE role = 'CONSEILLER'
        UNION ALL SELECT 'clients', COUNT(*) FROM bank_clients
        UNION ALL SELECT 'accounts', COUNT(*) FROM bank_accounts
        UNION ALL SELECT 'operations', COUNT(*) FROM account_operations;
    "
} finally {
    Pop-Location
}

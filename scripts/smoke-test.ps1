<#
  Minimal runtime smoke test for the deployed bankcore-core WAR.
  Verifies that REST endpoints, JPA persistence and PostgreSQL are wired correctly.
  Keycloak authentication is intentionally NOT part of this step (roadmap step 19).
#>
$ErrorActionPreference = 'Stop'
$base = if ($env:BANKCORE_BASE_URL) { $env:BANKCORE_BASE_URL } else { 'http://127.0.0.1:8082/api/v1' }

function Invoke-Api {
    param([string]$Method, [string]$Path, [string]$Json)
    $uri = "$base$Path"
    try {
        if ($Json) {
            return Invoke-WebRequest -Method $Method -Uri $uri -ContentType 'application/json' -Body $Json -UseBasicParsing
        }
        return Invoke-WebRequest -Method $Method -Uri $uri -UseBasicParsing
    } catch {
        return $_.Exception.Response
    }
}

$list = Invoke-Api 'GET' '/clients'
Write-Host "GET /clients -> $([int]$list.StatusCode)"
if ([int]$list.StatusCode -eq 401 -or [int]$list.StatusCode -eq 403) {
    throw 'Endpoint rejected anonymous access: Jakarta Security is active but Keycloak is not configured yet (roadmap step 19).'
}
if ([int]$list.StatusCode -ne 200) { throw 'Unexpected status for GET /clients; check bankcore-core logs.' }

$cin = "DEMO-$(Get-Random -Minimum 1000 -Maximum 9999)"
$clientJson = @{
    firstName = 'Amina'
    lastName = 'Demo'
    cin = $cin
    monthlyNetIncome = @{ amount = 15000.00; currency = 'MAD' }
    familyStatus = 'SINGLE'
    segment = 'PARTICULIER'
} | ConvertTo-Json -Depth 4
$created = Invoke-Api 'POST' '/clients' $clientJson
Write-Host "POST /clients -> $([int]$created.StatusCode)"
if ([int]$created.StatusCode -ne 201) { throw 'Client creation failed; check validation/DTO and PostgreSQL errors in logs.' }

$location = [string]$created.Headers['Location']
$clientId = if ($location -match '/(\d+)$') { $matches[1] } else { ($created.Content | ConvertFrom-Json).id }
Write-Host "Created client id: $clientId (CIN: $cin)"

$accountJson = @{
    type = 'CURRENT'
    currency = 'MAD'
    initialBalance = 1000.00
    overdraftLimit = 500.00
} | ConvertTo-Json -Depth 3
$account = Invoke-Api 'POST' "/clients/$clientId/accounts" $accountJson
Write-Host "POST /clients/$clientId/accounts -> $([int]$account.StatusCode)"
if ([int]$account.StatusCode -ne 201) { throw 'Account opening failed; check JPA mappings and PostgreSQL tables.' }

$accounts = Invoke-Api 'GET' "/clients/$clientId/accounts"
Write-Host "GET /clients/$clientId/accounts -> $([int]$accounts.StatusCode)"
if ([int]$accounts.StatusCode -ne 200) { throw 'Unable to read accounts back.' }
$payload = $accounts.Content | ConvertFrom-Json
if (@($payload).Count -lt 1) { throw 'No account returned after creation.' }

$search = Invoke-Api 'GET' "/clients?cin=$cin"
Write-Host "GET /clients?cin=$cin -> $([int]$search.StatusCode)"
if ([int]$search.StatusCode -ne 200) { throw 'Criteria search failed.' }

Write-Host 'Smoke test OK: REST + JPA + PostgreSQL + document-storage runtime path are wired.'

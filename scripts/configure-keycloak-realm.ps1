<#
  Configure le realm Keycloak 'bankcore' en live via l'API Admin REST (sans recréer le conteneur) :
  - S-05 : brute-force protection (5 échecs) + politique mot de passe >= 12 car. complexes
  - S-06 : les 7 rôles métier + BANKCORE_API_USER + SERVICE_NOTIFICATION
  - S-01/S-04 : clients OIDC portal-web, bankcore-core (service account client_credentials) et notification-service
  - 7 utilisateurs de démonstration (mot de passe : BankCore#2026!)
#>
$ErrorActionPreference = 'Stop'
$kcBase = "http://localhost:8081"
$adminUser = if ($env:KEYCLOAK_ADMIN) { $env:KEYCLOAK_ADMIN } else { "admin" }
$adminPass = if ($env:KEYCLOAK_ADMIN_PASSWORD) { $env:KEYCLOAK_ADMIN_PASSWORD } else { "" }
$coreClientSecret = if ($env:BANKCORE_CORE_CLIENT_SECRET) { $env:BANKCORE_CORE_CLIENT_SECRET } else { "" }

# Lire .env si présent
$envFile = Join-Path (Split-Path -Parent $PSScriptRoot) ".env"
if (Test-Path $envFile) {
    foreach ($line in Get-Content $envFile) {
        if ($line -match '^\s*KEYCLOAK_ADMIN\s*=\s*(.+)$') { $adminUser = $matches[1].Trim() }
        if ($line -match '^\s*KEYCLOAK_ADMIN_PASSWORD\s*=\s*(.+)$') { $adminPass = $matches[1].Trim() }
        if ($line -match '^\s*BANKCORE_CORE_CLIENT_SECRET\s*=\s*(.+)$') { $coreClientSecret = $matches[1].Trim() }
    }
}
if (-not $adminPass) { throw "KEYCLOAK_ADMIN_PASSWORD is required in .env or environment (S-16)." }
if (-not $coreClientSecret) { throw "BANKCORE_CORE_CLIENT_SECRET is required in .env or environment (S-16)." }

Write-Host "1. Authenticating to Keycloak Admin API..."
$tokenResp = Invoke-RestMethod -Method Post -Uri "$kcBase/realms/master/protocol/openid-connect/token" `
    -ContentType "application/x-www-form-urlencoded" `
    -Body "grant_type=password&client_id=admin-cli&username=$adminUser&password=$adminPass"
$headers = @{ Authorization = "Bearer $($tokenResp.access_token)" }

Write-Host "2. Configuring S-05 brute-force (5 failures) & password policy (>=12 chars) on realm 'bankcore'..."
$realmPatch = @{
    bruteForceProtected = $true
    failureFactor = 5
    maxFailureWaitSeconds = 900
    waitIncrementSeconds = 60
    passwordPolicy = "length(12) and upperCase(1) and lowerCase(1) and digits(1) and specialChars(1)"
} | ConvertTo-Json
Invoke-RestMethod -Method Put -Uri "$kcBase/admin/realms/bankcore" -Headers $headers -ContentType "application/json" -Body $realmPatch | Out-Null

Write-Host "3. Ensuring 7 business roles + BANKCORE_API_USER + SERVICE_NOTIFICATION..."
$roles = @("ADMIN", "CONSEILLER", "CAISSIER", "ANALYSTE_RISQUE", "DIRECTEUR_AGENCE", "COMPTABLE", "CLIENT", "BANKCORE_API_USER", "SERVICE_NOTIFICATION")
foreach ($role in $roles) {
    try {
        Invoke-RestMethod -Method Post -Uri "$kcBase/admin/realms/bankcore/roles" `
            -Headers $headers -ContentType "application/json" -Body (@{ name = $role } | ConvertTo-Json) | Out-Null
    } catch {
        # 409 Conflict = role already exists
    }
}

function Ensure-Client($clientDef) {
    $cid = $clientDef.clientId
    $existing = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/clients?clientId=$cid" -Headers $headers
    if ($existing.Count -eq 0) {
        Invoke-RestMethod -Method Post -Uri "$kcBase/admin/realms/bankcore/clients" `
            -Headers $headers -ContentType "application/json" -Body ($clientDef | ConvertTo-Json -Depth 5) | Out-Null
        $existing = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/clients?clientId=$cid" -Headers $headers
    }
    return $existing[0].id
}

Write-Host "4. Ensuring OIDC clients (portal-web, bankcore-core S-04, notification-service S-03)..."
Ensure-Client @{
    clientId = "portal-web"
    enabled = $true
    protocol = "openid-connect"
    publicClient = $true
    standardFlowEnabled = $true
    directAccessGrantsEnabled = $true
    redirectUris = @("http://127.0.0.1:8083/portal-web/*", "http://localhost:8083/portal-web/*")
    webOrigins = @("+")
} | Out-Null

$coreClientUuid = Ensure-Client @{
    clientId = "bankcore-core"
    enabled = $true
    protocol = "openid-connect"
    publicClient = $false
    secret = $coreClientSecret
    serviceAccountsEnabled = $true
    standardFlowEnabled = $false
    directAccessGrantsEnabled = $true
}

Ensure-Client @{
    clientId = "notification-service"
    enabled = $true
    protocol = "openid-connect"
    bearerOnly = $true
} | Out-Null

# Assign SERVICE_NOTIFICATION role to bankcore-core service account (S-04)
$saUser = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/clients/$coreClientUuid/service-account-user" -Headers $headers
$svcRole = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/roles/SERVICE_NOTIFICATION" -Headers $headers
Invoke-RestMethod -Method Post -Uri "$kcBase/admin/realms/bankcore/users/$($saUser.id)/role-mappings/realm" `
    -Headers $headers -ContentType "application/json" -Body (ConvertTo-Json @($svcRole) -Depth 5) | Out-Null

Write-Host "5. Ensuring 7 demo users (password: BankCore#2026!)..."
$demoUsers = @(
    @{ username = "admin-demo"; role = "ADMIN"; first = "Admin"; last = "BankCore"; email = "admin@bankcore.local" },
    @{ username = "conseiller-01"; role = "CONSEILLER"; first = "Conseiller"; last = "Un"; email = "conseiller01@bankcore.local" },
    @{ username = "caissier-demo"; role = "CAISSIER"; first = "Caissier"; last = "Agence"; email = "caissier@bankcore.local" },
    @{ username = "analyste-demo"; role = "ANALYSTE_RISQUE"; first = "Analyste"; last = "Risque"; email = "analyste@bankcore.local" },
    @{ username = "directeur-demo"; role = "DIRECTEUR_AGENCE"; first = "Directeur"; last = "Agence"; email = "directeur@bankcore.local" },
    @{ username = "comptable-demo"; role = "COMPTABLE"; first = "Comptable"; last = "Siege"; email = "comptable@bankcore.local" },
    @{ username = "client-demo"; role = "CLIENT"; first = "Client"; last = "Demo"; email = "client@bankcore.local" }
)
$apiRoleObj = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/roles/BANKCORE_API_USER" -Headers $headers

foreach ($u in $demoUsers) {
    $found = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/users?username=$($u.username)&exact=true" -Headers $headers
    if ($found.Count -eq 0) {
        $payload = @{
            username = $u.username; enabled = $true; emailVerified = $true
            firstName = $u.first; lastName = $u.last; email = $u.email
            credentials = @(@{ type = "password"; value = "BankCore#2026!"; temporary = $false })
        } | ConvertTo-Json -Depth 5
        Invoke-RestMethod -Method Post -Uri "$kcBase/admin/realms/bankcore/users" `
            -Headers $headers -ContentType "application/json" -Body $payload | Out-Null
        $found = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/users?username=$($u.username)&exact=true" -Headers $headers
    }
    $uid = $found[0].id
    $roleObj = Invoke-RestMethod -Uri "$kcBase/admin/realms/bankcore/roles/$($u.role)" -Headers $headers
    Invoke-RestMethod -Method Post -Uri "$kcBase/admin/realms/bankcore/users/$uid/role-mappings/realm" `
        -Headers $headers -ContentType "application/json" -Body (ConvertTo-Json @($roleObj, $apiRoleObj) -Depth 5) | Out-Null
}

Write-Host "Keycloak realm 'bankcore' configured successfully (7 roles, 7 users, 3 OIDC clients, S-04 & S-05)."

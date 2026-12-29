$Base = "http://127.0.0.1:8082/bankcore-core/api/v1"

# 1. Créer le draft
try {
    $Draft = Invoke-RestMethod -Uri "$Base/transfers/drafts" -Method Post -Body '{"clientId":1,"sourceAccountId":1,"requester":"smoke-test"}' -ContentType "application/json"
    $Id = $Draft.id
    Write-Host "Draft créé : $Id"

    # 2. Configurer le bénéficiaire
    Invoke-RestMethod -Uri "$Base/transfers/drafts/$Id/beneficiary?beneficiaryId=1" -Method Put
    Write-Host "Bénéficiaire configuré."

    # 3. Mettre le montant
    Invoke-RestMethod -Uri "$Base/transfers/drafts/$Id/amount" -Method Put -Body '{"amount":100,"currency":"MAD","description":"smoke-test"}' -ContentType "application/json"
    Write-Host "Montant configuré."

    # 4. Confirmer
    Invoke-RestMethod -Uri "$Base/transfers/drafts/$Id/confirm" -Method Post -Body '{"code":"0000"}' -ContentType "application/json"
    Write-Host "Virement confirmé pour le draft $Id"
} catch {
    Write-Host "Erreur lors du test : $($_.Exception.Message)"
}

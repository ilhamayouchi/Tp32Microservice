# Attend l'enregistrement Eureka + le routage Gateway, puis valide les deux API.
# Ports par défaut du compose. Pour des ports personnalisés, définir ces variables
# dans le même environnement Jenkins/PowerShell.
$ErrorActionPreference = 'Stop'
$gateway = if ($env:GATEWAY_PORT) { $env:GATEWAY_PORT } else { '8888' }
$eureka = if ($env:EUREKA_PORT) { $env:EUREKA_PORT } else { '8761' }
$base = "http://127.0.0.1:$gateway"
for ($i = 1; $i -le 60; $i++) {
    try {
        $registry = Invoke-WebRequest -Uri "http://127.0.0.1:$eureka/" -UseBasicParsing -TimeoutSec 5
        if ($registry.StatusCode -ne 200) { throw "Eureka ne repond pas" }
        $clients = @(Invoke-RestMethod -Uri "$base/SERVICE-CLIENT/api/client" -TimeoutSec 8)
        $cars = @(Invoke-RestMethod -Uri "$base/SERVICE-CAR/api/car" -TimeoutSec 8)
        if ($clients.Count -eq 0 -or $cars.Count -eq 0) { throw "Donnees de demonstration absentes" }
        if (-not ($cars | Where-Object { $_.client -ne $null })) { throw "Aucune voiture avec client associe" }
        Write-Host "OK : Eureka, Gateway, Clients et Cars (avec client associe)."
        Write-Host "Clients : $($clients.Count), voitures : $($cars.Count)"
        exit 0
    }
    catch {
        Write-Host "Tentative $i/60 : $($_.Exception.Message)"
        if ($i -lt 60) { Start-Sleep -Seconds 3 }
    }
}
Write-Error "Les API ne sont pas operationnelles. Consulter docker compose logs."
exit 1

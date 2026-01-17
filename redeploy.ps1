#!/usr/bin/env powershell
# Redéployer GYM_APP sur Tomcat

Write-Host "=================================" -ForegroundColor Cyan
Write-Host "  Redéploiement GYM_APP" -ForegroundColor Yellow
Write-Host "=================================" -ForegroundColor Cyan
Write-Host ""

$TOMCAT_HOME = "C:\Users\Administrator\Downloads\apache-tomcat-10.1.46\apache-tomcat-10.1.46"
$PROJECT_DIR = "C:\Users\Administrator\Desktop\jee project\GYM_APP"
$CATALINA_WEBAPPS = "$TOMCAT_HOME\webapps"

# Étape 1 : Arrêter Tomcat
Write-Host "[1/4] Arrêt de Tomcat..." -ForegroundColor Cyan
$tomcatProcess = Get-Process java -ErrorAction SilentlyContinue
if ($tomcatProcess) {
    Stop-Process -InputObject $tomcatProcess -Force
    Write-Host "  ✓ Tomcat arrêté" -ForegroundColor Green
    Start-Sleep -Seconds 3
} else {
    Write-Host "  ⚠ Tomcat n'était pas en cours d'exécution" -ForegroundColor Yellow
}

# Étape 2 : Supprimer ancien déploiement
Write-Host ""
Write-Host "[2/4] Nettoyage ancien déploiement..." -ForegroundColor Cyan

if (Test-Path "$CATALINA_WEBAPPS\GYM_APP_war_exploded") {
    Remove-Item -Path "$CATALINA_WEBAPPS\GYM_APP_war_exploded" -Recurse -Force
    Write-Host "  ✓ Répertoire supprimé" -ForegroundColor Green
}

if (Test-Path "$CATALINA_WEBAPPS\GYM_APP.war") {
    Remove-Item -Path "$CATALINA_WEBAPPS\GYM_APP.war" -Force
    Write-Host "  ✓ WAR supprimé" -ForegroundColor Green
}

# Étape 3 : Copier nouveau WAR
Write-Host ""
Write-Host "[3/4] Déploiement du nouveau WAR..." -ForegroundColor Cyan

$warFile = "$PROJECT_DIR\target\GYM_APP-1.0-SNAPSHOT.war"
if (Test-Path $warFile) {
    Copy-Item -Path $warFile -Destination "$CATALINA_WEBAPPS\GYM_APP.war" -Force
    Write-Host "  ✓ WAR copié ($((Get-Item $warFile).Length / 1MB)MB)" -ForegroundColor Green
} else {
    Write-Host "  ✗ Erreur : WAR non trouvé" -ForegroundColor Red
    exit 1
}

# Étape 4 : Démarrer Tomcat
Write-Host ""
Write-Host "[4/4] Démarrage de Tomcat..." -ForegroundColor Cyan

& "$TOMCAT_HOME\bin\startup.bat"

Write-Host ""
Write-Host "=================================" -ForegroundColor Cyan
Write-Host "  Redéploiement en cours !" -ForegroundColor Yellow
Write-Host "=================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Attendez 15-20 secondes, puis visitez :" -ForegroundColor White
Write-Host "  http://localhost:8081/GYM_APP/admin/login.html" -ForegroundColor Cyan
Write-Host ""
Write-Host "Credentials de test :" -ForegroundColor White
Write-Host "  Admin  : admin / admin123" -ForegroundColor Green
Write-Host "  Member : member1 / member123" -ForegroundColor Green
Write-Host "  Coach  : coach1 / coach123" -ForegroundColor Green
Write-Host ""


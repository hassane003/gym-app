@echo off
REM Script pour redéployer l'application GYM_APP sur Tomcat
setlocal enabledelayedexpansion

REM Configuration
set TOMCAT_HOME=C:\Users\Administrator\Downloads\apache-tomcat-10.1.46\apache-tomcat-10.1.46
set PROJECT_DIR=C:\Users\Administrator\Desktop\jee project\GYM_APP
set CATALINA_WEBAPPS=%TOMCAT_HOME%\webapps

echo =========================================
echo   Redéploiement GYM_APP
echo =========================================
echo.

REM Arrêter Tomcat
echo [1/4] Arrêt de Tomcat...
call "%TOMCAT_HOME%\bin\shutdown.bat"
timeout /t 5 /nobreak

REM Supprimer ancien WAR
echo.
echo [2/4] Nettoyage ancien déploiement...
if exist "%CATALINA_WEBAPPS%\GYM_APP_war_exploded" (
    rmdir /s /q "%CATALINA_WEBAPPS%\GYM_APP_war_exploded"
    echo   ✓ Répertoire supprimé
)
if exist "%CATALINA_WEBAPPS%\GYM_APP.war" (
    del "%CATALINA_WEBAPPS%\GYM_APP.war"
    echo   ✓ WAR supprimé
)

REM Copier nouveau WAR
echo.
echo [3/4] Déploiement du nouveau WAR...
copy "%PROJECT_DIR%\target\GYM_APP-1.0-SNAPSHOT.war" "%CATALINA_WEBAPPS%\GYM_APP.war"
echo   ✓ WAR copié

REM Démarrer Tomcat
echo.
echo [4/4] Démarrage de Tomcat...
call "%TOMCAT_HOME%\bin\startup.bat"

echo.
echo =========================================
echo   Redéploiement terminé !
echo =========================================
echo.
echo Attendez 10-15 secondes puis visitez :
echo http://localhost:8081/GYM_APP/admin/login.html
echo.
pause


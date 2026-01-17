@echo off
SETLOCAL

:: deploy_to_tomcat.bat
:: Usage: deploy_to_tomcat.bat "C:\path\to\tomcat"
:: If TOMCAT_HOME environment variable is set, you may omit the argument.

:: Resolve TOMCAT path from first arg or TOMCAT_HOME env var
if "%~1"=="" (
  if defined TOMCAT_HOME (
    set "TOMCAT=%TOMCAT_HOME%"
  ) else (
    echo Usage: %~nx0 ^<TOMCAT_HOME^>
    echo Or set TOMCAT_HOME environment variable and run %~nx0
    pause
    exit /b 1
  )
) else (
  set "TOMCAT=%~1"
)

set "WAR=target\GYM_APP-1.0-SNAPSHOT.war"
if not exist "%WAR%" (
  echo WAR not found: %WAR%
  echo Please build the project first: mvnw package
  pause
  exit /b 1
)

echo Tomcat home: "%TOMCAT%"

echo Stopping Tomcat (if running)...
if exist "%TOMCAT%\bin\shutdown.bat" (
  call "%TOMCAT%\bin\shutdown.bat"
  timeout /t 2 /nobreak >nul
) else (
  echo WARNING: shutdown.bat not found in "%TOMCAT%\bin"
)

echo Removing existing exploded application (if any)...
if exist "%TOMCAT%\webapps\GYM_APP-1.0-SNAPSHOT" (
  rd /s /q "%TOMCAT%\webapps\GYM_APP-1.0-SNAPSHOT"
)

echo Deleting existing WAR in webapps (if any)...
if exist "%TOMCAT%\webapps\GYM_APP-1.0-SNAPSHOT.war" (
  del /f /q "%TOMCAT%\webapps\GYM_APP-1.0-SNAPSHOT.war"
)

echo Copying WAR to Tomcat webapps...
copy /y "%WAR%" "%TOMCAT%\webapps\" >nul
if errorlevel 1 (
  echo ERROR: Copy failed. Please check paths and permissions.
  pause
  exit /b 1
)

echo Starting Tomcat...
if exist "%TOMCAT%\bin\startup.bat" (
  call "%TOMCAT%\bin\startup.bat"
) else (
  echo ERROR: startup.bat not found in "%TOMCAT%\bin"
  pause
  exit /b 1
)

echo Deployment finished. Try: http://localhost:8080/GYM_APP-1.0-SNAPSHOT/
pause
ENDLOCAL


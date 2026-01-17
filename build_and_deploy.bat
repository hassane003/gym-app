@echo off
setlocal

echo === GYM_APP Build and Deploy Script ===

cd /d "C:\Users\Administrator\Desktop\jee project\GYM_APP"

echo.
echo [1/4] Building project...
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo BUILD FAILED!
    pause
    exit /b 1
)

echo.
echo [2/4] Checking WAR file...
if exist "target\GYM_APP-1.0-SNAPSHOT.war" (
    echo WAR file created successfully.
    dir target\GYM_APP-1.0-SNAPSHOT.war
) else (
    echo WAR file NOT found!
    pause
    exit /b 1
)

set TOMCAT_HOME=C:\Users\Administrator\Downloads\apache-tomcat-10.1.46\apache-tomcat-10.1.46

echo.
echo [3/4] Stopping Tomcat...
call "%TOMCAT_HOME%\bin\shutdown.bat" 2>nul
timeout /t 3 /nobreak >nul

echo.
echo [4/4] Copying WAR and starting Tomcat...
copy /y "target\GYM_APP-1.0-SNAPSHOT.war" "%TOMCAT_HOME%\webapps\GYM_APP.war"

echo Starting Tomcat...
start "" "%TOMCAT_HOME%\bin\startup.bat"

echo.
echo Waiting for Tomcat to start (10 seconds)...
timeout /t 10 /nobreak

echo.
echo === Deployment Complete ===
echo.
echo Test URLs:
echo   Login page: http://localhost:8080/GYM_APP/admin/login.html
echo   API login:  POST http://localhost:8080/GYM_APP/api/auth/login
echo.
echo Credentials (seeded):
echo   Admin:  admin / admin123
echo   Coach:  coach1 / coach123
echo   Member: member1 / member123
echo.
pause


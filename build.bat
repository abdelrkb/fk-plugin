@echo off
setlocal
cd /d "%~dp0"
set "JAVA_HOME=%~dp0tools\jdk8"

call tools\maven\bin\mvn.cmd -q -f plugin\pom.xml clean package
if errorlevel 1 (
    echo.
    echo ECHEC DE LA COMPILATION : le serveur n'a pas ete touche.
    if not "%~1"=="--no-start" pause
    exit /b 1
)

netstat -ano | findstr /r /c:":25565 .*:0 " >nul
if not errorlevel 1 echo Le serveur tourne : tape "stop" dans sa fenetre, je le relance ensuite.
:attente
netstat -ano | findstr /r /c:":25565 .*:0 " >nul
if not errorlevel 1 (
    ping -n 2 127.0.0.1 >nul
    goto attente
)

if not exist server\plugins mkdir server\plugins
:copie
copy /y plugin\target\FK.jar server\plugins\FK.jar >nul 2>&1
if errorlevel 1 (
    ping -n 2 127.0.0.1 >nul
    goto copie
)
echo FK.jar compile et installe.
if "%~1"=="--no-start" exit /b 0
start "Serveur FK" server\start.bat

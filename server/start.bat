@echo off
title Serveur FK
chcp 65001 >nul
cd /d "%~dp0"
"%~dp0..\tools\jdk8\bin\java.exe" -Xmx1G -Dfile.encoding=UTF-8 -jar spigot-1.8.8.jar nogui
pause

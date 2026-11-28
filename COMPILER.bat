@echo off
chcp 65001 >nul
title Compilation de Citizen Interface
echo === Compilation de Citizen Interface (NeoForge 21.1.215) ===
echo La premiere fois, le telechargement de Minecraft et NeoForge prend 5 a 10 minutes.
echo.
call "%~dp0gradlew.bat" build --no-daemon
if errorlevel 1 (
  echo.
  echo *** ECHEC : copie les lignes en rouge ci-dessus et envoie-les a Claude. ***
  pause
  exit /b 1
)
echo.
echo *** REUSSI ! Le .jar est dans build\libs ***
explorer "%~dp0build\libs"
pause

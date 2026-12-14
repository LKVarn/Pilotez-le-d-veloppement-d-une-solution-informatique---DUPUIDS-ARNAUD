@echo off
color 0B
title DataShare - Full Stack

echo =====================================
echo       DEMARRAGE DE DATASHARE
echo =====================================
echo.

echo [1/2] Demarrage du backend...
start "DataShare - Backend" cmd /k "cd /d "%~dp0backend" && mvnw.cmd spring-boot:run"

timeout /t 3 /nobreak >nul

echo [2/2] Demarrage du frontend...
start "DataShare - Frontend" cmd /k "cd /d "%~dp0frontend" && npm install && npm run dev"

echo.
echo =====================================
echo       DATASHARE EST EN COURS
echo =====================================
echo.
echo Backend  : http://localhost:8080
echo Frontend : http://localhost:5173
echo.
pause
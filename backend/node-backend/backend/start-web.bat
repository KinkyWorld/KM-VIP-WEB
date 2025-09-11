@echo off
setlocal
set PORT=%PORT%
if "%PORT%"=="" set PORT=8080

REM Iniciar servidor en segundo plano usando start para abrir nueva ventana
start "KM VIP WEB Server" cmd /c "npm start"

REM Esperar a que responda /api/health y abrir navegador
node tools\wait-on.js && node -e "require('open')('http://localhost:'+(process.env.PORT||8080))"
endlocal

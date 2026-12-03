@echo off
REM =========================================================
REM  Apaga la plataforma web BOLA iniciada con iniciar.bat
REM  Uso: doble clic, o  detener.bat 9090  si se uso otro puerto
REM =========================================================
setlocal
cd /d "%~dp0"

set "PUERTO=%~1"
if "%PUERTO%"=="" set "PUERTO=8080"

REM Solo apagar si lo que escucha en el puerto es realmente BOLA
curl -s -m 2 "http://localhost:%PUERTO%/api/salud" 2>nul | findstr /C:"BOLA" >nul
if errorlevel 1 (
    echo La plataforma BOLA no esta en ejecucion en el puerto %PUERTO%.
    goto :fin
)

echo Apagando la plataforma BOLA...
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /R /C:":%PUERTO% .*LISTENING" /C:":%PUERTO% .*ESCUCHANDO"') do (
    taskkill /F /PID %%p >nul 2>nul
)
echo Plataforma BOLA detenida.

:fin
echo.
pause
endlocal

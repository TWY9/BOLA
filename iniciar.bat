@echo off
REM =========================================================
REM  Inicia la plataforma web BOLA (servidor Java + API REST)
REM  y abre el navegador.   Uso: doble clic, o  iniciar.bat 9090
REM  Para apagarla: detener.bat
REM =========================================================
setlocal
cd /d "%~dp0"

set "PUERTO=%~1"
if "%PUERTO%"=="" set "PUERTO=8080"
set "URL=http://localhost:%PUERTO%"

REM Ya esta corriendo BOLA en ese puerto?
curl -s -m 2 "%URL%/api/salud" 2>nul | findstr /C:"BOLA" >nul
if not errorlevel 1 (
    echo La plataforma BOLA ya esta en ejecucion en %URL%
    start "" "%URL%"
    goto :fin
)

netstat -ano | findstr /R /C:":%PUERTO% .*LISTENING" /C:":%PUERTO% .*ESCUCHANDO" >nul
if not errorlevel 1 (
    echo [ERROR] El puerto %PUERTO% esta ocupado por otro programa.
    echo         Prueba con otro puerto:  iniciar.bat 9090
    goto :fin
)

where java >nul 2>nul || (echo [ERROR] No se encontro Java. Instala Java 17 o superior. & goto :fin)
where mvn  >nul 2>nul || (echo [ERROR] No se encontro Maven. Instala Apache Maven 3.x. & goto :fin)

echo Compilando e iniciando la plataforma BOLA en %URL% ...
start "Servidor BOLA (no cerrar)" /min cmd /c "mvn -q compile exec:java -Dbola.plataforma=si -Dexec.args=%PUERTO% > bola-servidor.log 2>&1"

set /a SEG=0
:esperar
timeout /t 1 /nobreak >nul
set /a SEG+=1
netstat -ano | findstr /R /C:":%PUERTO% .*LISTENING" /C:":%PUERTO% .*ESCUCHANDO" >nul
if not errorlevel 1 goto :listo
if %SEG% GEQ 120 goto :fallo
goto :esperar

:listo
echo Plataforma BOLA lista en %URL%   (registro en bola-servidor.log)
echo Para apagarla ejecuta: detener.bat
start "" "%URL%"
goto :fin

:fallo
echo [ERROR] El servidor no respondio en 120 segundos. Contenido de bola-servidor.log:
type bola-servidor.log

:fin
echo.
pause
endlocal

@echo off
setlocal

REM Coloca o CMD em UTF-8 para mostrar acentos corretamente
chcp 65001 > nul

REM Vai para a pasta src (eh de la que o JAR roda)
cd /d "%~dp0src"

if not exist SISOP.jar (
    echo ERRO: SISOP.jar nao existe ainda. Rode build.bat primeiro.
    exit /b 1
)

REM Argumentos: %1 = caminho do config (default ../config.txt)
REM            %2 = tempoMax (default 20)
set "CONFIG=%~1"
if "%CONFIG%"=="" set "CONFIG=../config.txt"

set "TEMPO=%~2"
if "%TEMPO%"=="" set "TEMPO=20"

java -Dfile.encoding=UTF-8 -jar SISOP.jar "%CONFIG%" %TEMPO%

endlocal

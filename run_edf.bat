@echo off
setlocal

REM Cenario A: EDF com 2 processos e preempcao visivel
REM   T1: Ci=4, Pi=10
REM   T2: Ci=2, Pi=4 (alta prioridade, preempta T1)

chcp 65001 > nul
cd /d "%~dp0src"

if not exist SISOP.jar (
    echo ERRO: SISOP.jar nao existe ainda. Rode build.bat primeiro.
    pause
    exit /b 1
)

java -Dfile.encoding=UTF-8 -jar SISOP.jar ../config.txt 20

echo.
pause
endlocal

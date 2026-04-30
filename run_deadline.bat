@echo off
setlocal

REM Cenario B: Deadline perdido
REM   T_OK:    Ci=2, Pi=6 (escalonavel)
REM   T_FALHA: Ci=5, Pi=3 (impossivel - sempre perde deadline)

chcp 65001 > nul
cd /d "%~dp0src"

if not exist SISOP.jar (
    echo ERRO: SISOP.jar nao existe ainda. Rode build.bat primeiro.
    pause
    exit /b 1
)

java -Dfile.encoding=UTF-8 -jar SISOP.jar ../config_deadline.txt 12

echo.
pause
endlocal

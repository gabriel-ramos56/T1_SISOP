@echo off
setlocal

REM Cenario C: Saltos condicionais (BRPOS) e SYSCALL 1 (print)
REM   CONT: roda contagem.txt que decrementa de 3 ate 0 e imprime cada valor
REM         Exercita LOAD/STORE/SUB/BRPOS/SYSCALL 1

chcp 65001 > nul
cd /d "%~dp0src"

if not exist SISOP.jar (
    echo ERRO: SISOP.jar nao existe ainda. Rode build.bat primeiro.
    pause
    exit /b 1
)

java -Dfile.encoding=UTF-8 -jar SISOP.jar ../config_contagem.txt 30

echo.
pause
endlocal

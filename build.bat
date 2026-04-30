@echo off
setlocal

REM ---- Localiza jar.exe (nao costuma estar no PATH) ----
set "JAR=jar"
where jar >nul 2>&1
if errorlevel 1 (
    if exist "C:\Program Files\Java\jdk-17\bin\jar.exe" (
        set "JAR=C:\Program Files\Java\jdk-17\bin\jar.exe"
    ) else (
        echo ERRO: nao achei jar.exe. Edite este arquivo e ajuste a variavel JAR.
        exit /b 1
    )
)

REM ---- Vai para a pasta src ----
cd /d "%~dp0src"

echo Compilando .java para bytecode Java 8...
javac -encoding UTF-8 --release 8 *.java
if errorlevel 1 (
    echo.
    echo ERRO: falha na compilacao.
    exit /b 1
)

echo Empacotando SISOP.jar...
"%JAR%" cfm SISOP.jar manifest.mf *.class
if errorlevel 1 (
    echo.
    echo ERRO: falha ao criar o JAR.
    exit /b 1
)

del *.class

echo.
echo ===================================
echo  Build OK: src\SISOP.jar criado
echo ===================================
endlocal

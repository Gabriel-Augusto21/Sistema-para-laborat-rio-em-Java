@echo off
REM ========================================================================
REM Script de compilacao para Windows - Laboratorio de Proteses
REM Ordem correta: Model -> Util -> DAO -> Controller -> View -> Main
REM ========================================================================

setlocal enabledelayedexpansion

echo.
echo ========================================================================
echo Compilando Laboratorio de Proteses
echo ========================================================================
echo.

REM Verificar se Java está instalado
echo Verificando Java...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo.
    echo ERRO: Java nao esta instalado ou nao esta no PATH!
    echo.
    echo Para instalar Java:
    echo   https://www.oracle.com/java/technologies/downloads/
    echo.
    exit /b 1
)
echo OK - Java instalado
echo.

REM Criar diretório de saída
if not exist bin mkdir bin

REM Limpar compilações anteriores
echo Limpando compilacoes anteriores...
rmdir /s /q bin >nul 2>&1
mkdir bin

echo.
echo ========================================================================
echo Compilando codigo fonte...
echo ========================================================================
echo.

REM Verificar se pastas fonte existem
if not exist src\model (
    echo ERRO: Pasta src\model nao encontrada!
    goto erro
)

REM Compilar model
echo [1/6] Compilando Models...
javac -d bin -cp "lib\*" src\model\*.java 2>nul
if !errorlevel! neq 0 (
    echo [X] Erro ao compilar Models
    javac -d bin -cp "lib\*" src\model\*.java
    goto erro
)
echo [OK] Models compilados com sucesso

REM Compilar util
echo [2/6] Compilando Utilitarios...
javac -d bin -cp "bin;lib\*" src\util\*.java 2>nul
if !errorlevel! neq 0 (
    echo [X] Erro ao compilar Utilitarios
    javac -d bin -cp "bin;lib\*" src\util\*.java
    goto erro
)
echo [OK] Utilitarios compilados com sucesso

REM Compilar dao
echo [3/6] Compilando DAOs...
javac -d bin -cp "bin;lib\*" src\dao\*.java 2>nul
if !errorlevel! neq 0 (
    echo [X] Erro ao compilar DAOs
    javac -d bin -cp "bin;lib\*" src\dao\*.java
    goto erro
)
echo [OK] DAOs compilados com sucesso

REM Compilar controller
echo [4/6] Compilando Controllers...
javac -d bin -cp "bin;lib\*" src\controller\*.java 2>nul
if !errorlevel! neq 0 (
    echo [X] Erro ao compilar Controllers
    javac -d bin -cp "bin;lib\*" src\controller\*.java
    goto erro
)
echo [OK] Controllers compilados com sucesso

REM Compilar view
echo [5/6] Compilando Views...
javac -d bin -cp "bin;lib\*" src\view\*.java 2>nul
if !errorlevel! neq 0 (
    echo [X] Erro ao compilar Views
    javac -d bin -cp "bin;lib\*" src\view\*.java
    goto erro
)
echo [OK] Views compiladas com sucesso

REM Compilar main
echo [6/6] Compilando Main...
javac -d bin -cp "bin;lib\*" src\main\*.java 2>nul
if !errorlevel! neq 0 (
    echo [X] Erro ao compilar Main
    javac -d bin -cp "bin;lib\*" src\main\*.java
    goto erro
)
echo [OK] Main compilado com sucesso

echo.
echo ========================================================================
echo SUCESSO! Compilacao concluida com sucesso!
echo ========================================================================
echo.
echo Para executar a aplicacao:
echo.
echo   java -cp "bin;lib\*" main.Main
echo.
echo Ou execute o arquivo: run.bat (se existir)
echo.
echo ========================================================================
pause
exit /b 0

:erro
echo.
echo ========================================================================
echo ERRO! Falha na compilacao!
echo ========================================================================
echo.
echo Possíveis causas:
echo   1. Arquivo postgresql-*.jar nao esta em lib\
echo   2. PostgreSQL nao esta instalado
echo   3. Pasta src\ nao existe ou esta incompleta
echo.
echo Para diagnosticar:
echo   - Verifique se lib\postgresql-*.jar existe
echo   - Execute: dir src
echo   - Execute: dir lib
echo.
echo ========================================================================
pause
exit /b 1
@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
pushd "%~dp0.."

set "BIN=bin"
set "JUNIT=lib\junit-platform-console-standalone-1.11.4.jar"
set "SRC_LIST=%TEMP%\elevador_src_%RANDOM%.txt"
set "TEST_LIST=%TEMP%\elevador_test_%RANDOM%.txt"
set "BASE=%CD%\"

if exist "%BIN%" rmdir /s /q "%BIN%"
mkdir "%BIN%"

type nul > "%SRC_LIST%"
for /r "src" %%F in (*.java) do (
    set "REL=%%F"
    set "REL=!REL:%BASE%=!"
    set "REL=!REL:\=/!"
    echo "!REL!">> "%SRC_LIST%"
)

javac --release 17 -encoding UTF-8 -d "%BIN%" @"%SRC_LIST%"
set "ERR=%ERRORLEVEL%"
del /q "%SRC_LIST%" 2>nul
if not "%ERR%"=="0" (
    popd
    exit /b %ERR%
)

if exist "test" if exist "%JUNIT%" (
    type nul > "%TEST_LIST%"
    for /r "test" %%F in (*.java) do (
        set "REL=%%F"
        set "REL=!REL:%BASE%=!"
        set "REL=!REL:\=/!"
        echo "!REL!">> "%TEST_LIST%"
    )
    javac --release 17 -encoding UTF-8 -cp "%BIN%;%JUNIT%" -d "%BIN%" @"%TEST_LIST%"
    set "ERR=%ERRORLEVEL%"
    del /q "%TEST_LIST%" 2>nul
    if not "%ERR%"=="0" (
        popd
        exit /b %ERR%
    )
)

echo Compilacao concluida em bin\.
popd
exit /b 0

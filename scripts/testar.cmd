@echo off
setlocal
chcp 65001 >nul
call "%~dp0compilar.cmd"
if errorlevel 1 exit /b %ERRORLEVEL%

pushd "%~dp0.."
set "JUNIT=lib\junit-platform-console-standalone-1.11.4.jar"
if not exist "%JUNIT%" (
    echo JAR do JUnit nao encontrado em %JUNIT%
    popd
    exit /b 1
)

java -Dfile.encoding=UTF-8 -jar "%JUNIT%" execute --class-path "bin" --scan-class-path --details=tree --details-theme=ascii --disable-banner
set "ERR=%ERRORLEVEL%"
popd
exit /b %ERR%

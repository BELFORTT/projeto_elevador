@echo off
setlocal
chcp 65001 >nul
call "%~dp0compilar.cmd"
if errorlevel 1 exit /b %ERRORLEVEL%

pushd "%~dp0.."
java -Dfile.encoding=UTF-8 -cp "bin" br.edu.ifpb.elevador.App
set "ERR=%ERRORLEVEL%"
popd
exit /b %ERR%

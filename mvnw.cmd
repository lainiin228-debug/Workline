@echo off
setlocal
powershell -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0mvnw-bootstrap.ps1" %*
exit /b %ERRORLEVEL%

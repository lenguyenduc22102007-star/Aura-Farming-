@echo off
call "%~dp0run.bat" --test
exit /b %errorlevel%

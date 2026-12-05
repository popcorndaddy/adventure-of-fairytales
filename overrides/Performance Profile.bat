@echo off
rem Choose a performance profile for Adventures of Fairytale (Potato, Low, Medium, High) or restore your old settings.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0performance\apply-profile.ps1" %*
pause

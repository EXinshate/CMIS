@echo off
REM ============================================================
REM  CMIS One-Click Stop (double-click to run)
REM  Internally invokes stop.ps1 and bypasses PowerShell
REM  execution policy.
REM ============================================================

chcp 65001 >nul
title CMIS - One-Click Stop

cd /d "%~dp0"

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0stop.ps1"

pause

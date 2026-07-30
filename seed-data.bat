@echo off
REM ============================================================
REM  CMIS 测试数据导入 (双击即可)
REM ============================================================

chcp 65001 >nul
title CMIS - Seed Test Data

cd /d "%~dp0"

echo.
echo ============================================
echo   CMIS  导入测试数据到 Docker MySQL
echo ============================================
echo.

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0seed-data.ps1"

pause

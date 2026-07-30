@echo off
REM ============================================================
REM  CMIS 一键启动 (双击即可)
REM  内部调用 start.ps1 ，自动绕过 PowerShell 执行策略
REM  并强制使用 UTF-8 编码读取脚本，避免中文乱码导致闪退
REM ============================================================

chcp 65001 >nul
title CMIS - One-Click Start

cd /d "%~dp0"

echo.
echo ============================================
echo   CMIS  建筑工程材料质量管理系统  一键启动
echo ============================================
echo.

REM 先把 start.ps1 转为带 BOM 的 UTF-8（PowerShell 默认按系统编码解析）
powershell -NoProfile -Command "$f='%~dp0start.ps1'; $b=[IO.File]::ReadAllBytes($f); if($b.Length -lt 3 -or $b[0] -ne 0xEF -or $b[1] -ne 0xBB -or $b[2] -ne 0xBF){ $utf8=New-Object System.Text.UTF8Encoding $true; [IO.File]::WriteAllText($f,(Get-Content $f -Raw),$utf8) }"

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start.ps1"

if errorlevel 1 (
    echo.
    echo [启动失败] 请查看上方日志
    pause
) else (
    echo.
    echo [启动完成] 关闭此窗口不影响前后端服务
    pause
)

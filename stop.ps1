# ============================================================
#  CMIS One-Click Stop (Windows PowerShell)
#  - Stops frontend (3000)
#  - Stops backend (8080)
#  - Optionally stops MySQL Docker container
#
#  Usage: powershell -ExecutionPolicy Bypass -File .\stop.ps1
# ============================================================

$ErrorActionPreference = 'Continue'
$root = $PSScriptRoot

function Write-Step($msg) { Write-Host "[$(Get-Date -Format 'HH:mm:ss')] $msg" -ForegroundColor Cyan }
function Write-OK($msg)   { Write-Host "  [OK] $msg" -ForegroundColor Green }

function Stop-Port($port, $label) {
    Write-Step "Stopping $label (port $port) ..."
    $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($conns) {
        $conns | ForEach-Object {
            $proc = Get-Process -Id $_.OwningProcess -ErrorAction SilentlyContinue
            if ($proc) {
                Write-Host "    Kill PID=$($proc.Id)  $($proc.ProcessName)" -ForegroundColor DarkGray
                Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue
            }
        }
        Write-OK "$label stopped"
    } else {
        Write-OK "$label not running"
    }
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  CMIS  -  One-Click Stop" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

Stop-Port 3000 "Frontend Vite"
Stop-Port 8080 "Backend Spring Boot"

# Kill orphan vite processes
Get-Process -Name "node" -ErrorAction SilentlyContinue |
    Where-Object { $_.MainWindowTitle -eq "" -and $_.Path -like "*nodejs*" } |
    ForEach-Object {
        $cli = (Get-CimInstance Win32_Process -Filter "ProcessId=$($_.Id)").CommandLine
        if ($cli -match "vite") {
            Write-Step "Killing orphan Vite PID=$($_.Id)"
            Stop-Process -Id $_.Id -Force -ErrorAction SilentlyContinue
        }
    }

# MySQL container (optional)
$hasCmisMysql = (& docker ps -a --filter "name=cmis-mysql" -q 2>$null)
if ($hasCmisMysql) {
    Write-Step "Also stop MySQL container (cmis-mysql)? [y/N]"
    $ans = (Read-Host).Trim().ToLower()
    if ($ans -eq "y" -or $ans -eq "yes") {
        & docker stop cmis-mysql 2>&1 | Out-Null
        Write-OK "MySQL container stopped (data preserved)"
    } else {
        Write-OK "MySQL container kept running"
    }
} else {
    Write-OK "No MySQL container found, skipping"
}

Write-Host ""
Write-Host "All services stopped." -ForegroundColor Green
Write-Host ""
Read-Host "Press Enter to close this window"

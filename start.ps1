# ============================================================
#  CMIS One-Click Start (Windows PowerShell)
#  1. Start MySQL container (Docker)
#  2. Start backend Spring Boot
#  3. Start frontend Vite dev server
#  4. Open browser
#
#  NOTE: All UI strings are English to avoid Windows CP936/GBK
#  encoding issues. File MUST be saved as UTF-8 with BOM.
# ============================================================

$ErrorActionPreference = 'Continue'
$root = $PSScriptRoot
Set-Location $root

function Write-Step($msg) { Write-Host "[$(Get-Date -Format 'HH:mm:ss')] $msg" -ForegroundColor Cyan }
function Write-OK($msg)   { Write-Host "  [OK] $msg" -ForegroundColor Green }
function Write-Warn($msg) { Write-Host "  [WARN] $msg" -ForegroundColor Yellow }
function Write-Err($msg)  { Write-Host "  [ERR] $msg" -ForegroundColor Red }

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  CMIS - Construction Material Quality System" -ForegroundColor Cyan
Write-Host "  One-Click Start" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# 1. Environment check
Write-Step "1/6  Checking environment..."

try {
    $javaOut = (& java -version) 2>&1 | Select-Object -First 1
    Write-OK "Java    : $javaOut"
} catch {
    Write-Err "Java not found, please install JDK 17+ and set JAVA_HOME"
    Read-Host "Press Enter to exit"; exit 1
}

try {
    $mvnOut = & mvn -v 2>&1 | Select-Object -First 1
    Write-OK "Maven   : $mvnOut"
    $hasMvn = $true
} catch {
    Write-Warn "Maven not found; backend jar must exist already"
    $hasMvn = $false
}

try {
    $nodeOut = & node -v
    Write-OK "Node    : $nodeOut"
} catch {
    Write-Err "Node.js not found, please install Node.js 18+"
    Read-Host "Press Enter to exit"; exit 1
}

try {
    $dockerOut = & docker -v
    Write-OK "Docker  : $dockerOut"
    $hasDocker = $true
} catch {
    Write-Warn "Docker not found, will assume MySQL already running on 127.0.0.1:3306"
    $hasDocker = $false
}

# 2. Start MySQL
Write-Step "2/6  Starting MySQL..."

if ($hasDocker) {
    $running = (& docker ps --filter "name=cmis-mysql" --filter "status=running" -q 2>$null)
    if ($running) {
        Write-OK "MySQL container cmis-mysql is running"
    } else {
        Write-OK "Starting MySQL container..."
        & docker-compose up -d mysql 2>&1 | Out-Null
        if ($LASTEXITCODE -eq 0) {
            Write-OK "MySQL container created, waiting 15s for init..."
            Start-Sleep -Seconds 15
        } else {
            Write-Err "MySQL start failed, check docker-compose.yml"
            Read-Host "Press Enter to exit"; exit 1
        }
    }
} else {
    Write-Warn "Skipping Docker, assuming MySQL on 127.0.0.1:3306"
}

# 3. Log dir
$logDir = Join-Path $root "logs"
if (-not (Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir | Out-Null
}

# 4. Start backend
Write-Step "3/6  Starting backend Spring Boot..."

$backendPort = 8080
$portBusy = Get-NetTCPConnection -LocalPort $backendPort -ErrorAction SilentlyContinue
if ($portBusy) {
    Write-Warn "Port $backendPort is busy, killing occupant..."
    $pids = (Get-NetTCPConnection -LocalPort $backendPort -ErrorAction SilentlyContinue |
             Select-Object -ExpandProperty OwningProcess -Unique)
    foreach ($pidVal in $pids) {
        try {
            Stop-Process -Id $pidVal -Force -ErrorAction Stop
            Write-OK "Killed PID=$pidVal"
        } catch {
            Write-Warn "Cannot kill PID=$pidVal : $($_.Exception.Message)"
        }
    }
    for ($k = 1; $k -le 10; $k++) {
        Start-Sleep -Seconds 1
        $stillBusy = Get-NetTCPConnection -LocalPort $backendPort -ErrorAction SilentlyContinue
        if (-not $stillBusy) { break }
    }
    $portBusy = Get-NetTCPConnection -LocalPort $backendPort -ErrorAction SilentlyContinue
    if ($portBusy) {
        Write-Err "Port $backendPort still busy, please handle manually"
        Read-Host "Press Enter to exit"; exit 1
    }
    Write-OK "Port $backendPort freed"
} else {
    Write-OK "Port $backendPort is free"
}

$jarPath = Join-Path $root "backend\cmis-app\build\cmis-app.jar"
if (-not (Test-Path $jarPath)) {
    if (-not $hasMvn) {
        Write-Err "jar not found at $jarPath and Maven missing"
        Read-Host "Press Enter to exit"; exit 1
    }
    Write-Warn "jar not found, building via Maven (first time 1-3 min)..."
    Push-Location (Join-Path $root "backend")
    & mvn clean package -DskipTests -q
    $rc = $LASTEXITCODE
    Pop-Location
    if ($rc -ne 0) {
        Write-Err "Maven build failed"
        Read-Host "Press Enter to exit"; exit 1
    }
}
Write-OK "Starting backend (dev profile) ..."
$proc = Start-Process -FilePath "java" `
    -ArgumentList "-jar", "`"$jarPath`"", "--spring.profiles.active=dev" `
    -RedirectStandardOutput (Join-Path $logDir "backend.log") `
    -RedirectStandardError  (Join-Path $logDir "backend.err.log") `
    -WorkingDirectory (Join-Path $root "backend\cmis-app") `
    -PassThru -WindowStyle Hidden
Write-OK "Backend started  PID=$($proc.Id)  log=$logDir\backend.log"

# 5. Wait for backend
Write-Step "4/6  Waiting for backend health check..."
$ready = $false
for ($i = 1; $i -le 40; $i++) {
    try {
        $r = Invoke-WebRequest -Uri "http://127.0.0.1:8080/api/auth/login" `
            -Method POST -ContentType "application/json" -Body '{"username":"health","password":"check"}' `
            -TimeoutSec 2 -UseBasicParsing -ErrorAction Stop
        # Any HTTP response means Tomcat is up (even 401)
        $ready = $true; break
    } catch {
        # 401/500 still means server is up
        if ($_.Exception.Response) { $ready = $true; break }
    }
    Write-Host "    Waiting backend ($i/40) ..." -ForegroundColor DarkGray
    Start-Sleep -Seconds 2
}
if ($ready) {
    Write-OK "Backend ready  http://127.0.0.1:8080/api"
} else {
    Write-Warn "Backend startup timeout, check $logDir\backend.err.log"
}

# 6. Start frontend
Write-Step "5/6  Starting frontend Vite..."

$frontendPort = 3000
$portBusy = Get-NetTCPConnection -LocalPort $frontendPort -ErrorAction SilentlyContinue
if ($portBusy) {
    Write-OK "Port $frontendPort busy, assuming frontend already running"
} else {
    Push-Location (Join-Path $root "frontend")
    if (-not (Test-Path "node_modules")) {
        Write-OK "First run, installing npm dependencies..."
        & npm install --no-audit --no-fund 2>&1 | Out-Null
        if ($LASTEXITCODE -ne 0) {
            Pop-Location
            Write-Err "npm install failed"
            Read-Host "Press Enter to exit"; exit 1
        }
    }
    $proc = Start-Process -FilePath "npm" `
        -ArgumentList "run", "dev" `
        -RedirectStandardOutput (Join-Path $logDir "frontend.log") `
        -RedirectStandardError  (Join-Path $logDir "frontend.err.log") `
        -WorkingDirectory (Join-Path $root "frontend") `
        -PassThru -WindowStyle Hidden
    Pop-Location
    Write-OK "Frontend started  PID=$($proc.Id)  log=$logDir\frontend.log"
}

Write-Step "6/6  Waiting for frontend..."
$ready = $false
for ($i = 1; $i -le 20; $i++) {
    try {
        $r = Invoke-WebRequest -Uri "http://127.0.0.1:3000" -TimeoutSec 2 -UseBasicParsing -ErrorAction Stop
        if ($r.StatusCode -eq 200) { $ready = $true; break }
    } catch { }
    Start-Sleep -Seconds 2
}
if ($ready) {
    Write-OK "Frontend ready  http://127.0.0.1:3000"
} else {
    Write-Warn "Frontend may not be ready, check $logDir\frontend.log"
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "  All services started! Login at:" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "   Frontend : " -NoNewline; Write-Host "http://127.0.0.1:3000"  -ForegroundColor Yellow
Write-Host "   Backend  : " -NoNewline; Write-Host "http://127.0.0.1:8080/api" -ForegroundColor Yellow
Write-Host "   TestUser : " -NoNewline; Write-Host "admin / admin123"       -ForegroundColor Yellow
Write-Host ""
Write-Host "   Logs  : $logDir"
Write-Host "   Stop  : powershell -ExecutionPolicy Bypass -File .\stop.ps1"
Write-Host ""

Start-Process "http://127.0.0.1:3000"

Read-Host "Press Enter to close this window"

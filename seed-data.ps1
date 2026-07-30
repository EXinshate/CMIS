# ============================================================
#  CMIS 娴嬭瘯鏁版嵁瀵煎叆鑴氭湰 (Windows PowerShell)
#  - 鑷姩鎶?docker\sql\01-test-data.sql 鐏屽叆 cmis-mysql 瀹瑰櫒
#  - 涓嶄細娓呯┖ sys_user / sys_role / sys_menu / sys_dict 绛夌郴缁熻〃
#  - DataInitializer 棣栨鍚姩浼氬垱寤?admin / admin123
#
#  浣跨敤鏂瑰紡锛?#     powershell -ExecutionPolicy Bypass -File .\seed-data.ps1
#  鎴栧弻鍑?.\seed-data.bat
# ============================================================

$ErrorActionPreference = 'Continue'
$root      = $PSScriptRoot
$sqlFile   = Join-Path $root 'docker\sql\01-test-data.sql'
$container = 'cmis-mysql'
$dbUser    = 'root'
$dbPwd     = 'root'
$dbName    = 'cmis'

function Write-Step($msg) { Write-Host "[$(Get-Date -Format 'HH:mm:ss')] $msg" -ForegroundColor Cyan }
function Write-OK($msg)   { Write-Host "  [鈭歖 $msg" -ForegroundColor Green }
function Write-Warn($msg) { Write-Host "  [!] $msg" -ForegroundColor Yellow }
function Write-Err($msg)  { Write-Host "  [脳] $msg" -ForegroundColor Red }

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  CMIS  -  瀵煎叆娴嬭瘯鏁版嵁" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# -------- 1. 棰勭疆妫€鏌?--------
Write-Step "1/5  妫€鏌ョ幆澧?.."

if (-not (Test-Path $sqlFile)) {
    Write-Err "SQL 鏂囦欢涓嶅瓨鍦? $sqlFile"
    Read-Host "鎸夊洖杞﹂€€鍑?; exit 1
}
Write-OK "SQL 鏂囦欢灏辩华: $sqlFile"

try { $null = & docker -v 2>&1; Write-OK "Docker 宸插畨瑁? }
catch { Write-Err "鏈娴嬪埌 Docker锛岃鍏堝惎鍔?Docker Desktop"; Read-Host "鎸夊洖杞﹂€€鍑?; exit 1 }

# -------- 2. 妫€鏌ュ鍣?--------
Write-Step "2/5  妫€鏌?MySQL 瀹瑰櫒 $container ..."
$running = (& docker ps --filter "name=$container" --filter "status=running" -q 2>$null)
if ($running) {
    Write-OK "瀹瑰櫒 $container 宸插湪杩愯"
} else {
    Write-Warn "瀹瑰櫒鏈繍琛岋紝灏濊瘯鍚姩..."
    Push-Location $root
    & docker-compose up -d mysql 2>&1 | Out-Null
    Pop-Location
    if ($LASTEXITCODE -ne 0) {
        Write-Err "鍚姩 MySQL 澶辫触"
        Read-Host "鎸夊洖杞﹂€€鍑?; exit 1
    }
    Write-OK "MySQL 瀹瑰櫒宸插惎鍔紝绛夊緟鍋ュ悍妫€鏌?.."
    $ok = $false
    for ($i = 1; $i -le 30; $i++) {
        $h = (& docker inspect --format '{{.State.Health.Status}}' $container 2>$null)
        if ($h -eq 'healthy') { $ok = $true; break }
        Start-Sleep -Seconds 2
    }
    if (-not $ok) {
        Write-Warn "鍋ュ悍妫€鏌ヨ秴鏃讹紝浠嶅皾璇曠户缁?.."
    }
}

# -------- 3. 妫€娴嬪悗绔槸鍚﹀湪璺?--------
Write-Step "3/5  妫€鏌ュ悗绔槸鍚﹀湪杩愯..."
$backendBusy = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if ($backendBusy) {
    Write-Warn "妫€娴嬪埌鍚庣姝ｅ湪杩愯锛堢鍙?8080 鐩戝惉锛?
    Write-Warn "濡傛灉鍚庣鏄?docker 瀹瑰櫒鍐呯殑 backend锛屽缓璁厛鍋滄浠ュ厤 JPA 涓庢湰鑴氭湰鍚屾椂鏀硅〃"
    Write-Host "    缁х画锛焄Y/N]" -ForegroundColor Yellow -NoNewline
    $ans = (Read-Host).Trim().ToLower()
    if ($ans -ne 'y') { Write-Host "宸插彇娑?; Read-Host "鎸夊洖杞﹂€€鍑?; exit 0 }
}

# -------- 4. 瀵煎叆鏁版嵁 --------
Write-Step "4/5  瀵煎叆娴嬭瘯鏁版嵁 (TRUNCATE + INSERT) ..."
Write-Host "    鐩爣瀹瑰櫒: $container   鐩爣搴? $dbName" -ForegroundColor DarkGray

# 鐢?docker exec 鎶?SQL 鐏岃繘鍘?& docker exec -i $container mysql `
    --default-character-set=utf8mb4 `
    -u$dbUser -p$dbPwd $dbName `
    < $sqlFile
if ($LASTEXITCODE -ne 0) {
    Write-Err "SQL 鎵ц澶辫触锛岃妫€鏌ヤ笂鏂?mysql 鎶ラ敊"
    Read-Host "鎸夊洖杞﹂€€鍑?; exit 1
}
Write-OK "娴嬭瘯鏁版嵁瀵煎叆鎴愬姛"

# -------- 5. 鏄剧ず鏁版嵁鏉℃暟 --------
Write-Step "5/5  楠岃瘉鏁版嵁..."
$rows = & docker exec $container mysql -u$dbUser -p$dbPwd -N -B $dbName -e "
SELECT '宸ョ▼椤圭洰',  COUNT(*) FROM bd_project
UNION ALL SELECT '渚涘簲鍟?,   COUNT(*) FROM bd_supplier
UNION ALL SELECT '妫€娴嬫満鏋?, COUNT(*) FROM bd_lab
UNION ALL SELECT '鏉愭枡',     COUNT(*) FROM bd_material
UNION ALL SELECT '楠屾敹鍗?,   COUNT(*) FROM act_acceptance_order
UNION ALL SELECT '楠屾敹鏄庣粏', COUNT(*) FROM act_acceptance_item
UNION ALL SELECT '鍙栨牱浠诲姟', COUNT(*) FROM smp_sampling_task
UNION ALL SELECT '妫€娴嬫姤鍛?, COUNT(*) FROM rpt_inspection_report
UNION ALL SELECT '鎶ュ憡鍏宠仈', COUNT(*) FROM lnk_report_link
UNION ALL SELECT '澶嶆浠诲姟', COUNT(*) FROM rck_recheck_task;" 2>$null

Write-Host ""
Write-Host "  鍒嗙被            鏁伴噺" -ForegroundColor DarkGray
Write-Host "  ---------------  ----" -ForegroundColor DarkGray
$rows | Where-Object { $_ -match '\S' } | ForEach-Object {
    $cols = $_ -split '\t'
    $label = $cols[0].PadRight(15)
    $count = $cols[1]
    Write-Host "  $label  " -NoNewline
    Write-Host $count -ForegroundColor Yellow
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "  鉁? 娴嬭瘯鏁版嵁瀵煎叆瀹屾垚锛? -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "  涓嬩竴姝? 鍚姩鍚庣 (.\start.ps1) 鐒跺悗鐢ㄤ互涓嬭处鍙风櫥褰?" -ForegroundColor Cyan
Write-Host ""
Write-Host "     璐﹀彿: " -NoNewline; Write-Host "admin" -ForegroundColor Yellow
Write-Host "     瀵嗙爜: " -NoNewline; Write-Host "admin123" -ForegroundColor Yellow
Write-Host "     (鐢?DataInitializer 鍚姩鏃惰嚜鍔ㄥ垱寤?" -ForegroundColor DarkGray
Write-Host ""
Write-Host "  鑻ユ兂閲嶇疆鍏ㄩ儴鏁版嵁锛?
Write-Host "     .\stop.ps1   鈫?  docker-compose down -v   鈫?  .\start.ps1   鈫?  .\seed-data.ps1"
Write-Host ""

Read-Host "鎸夊洖杞﹂€€鍑?

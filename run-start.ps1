# 读取并以 UTF-8 解析 start.ps1，然后执行
$myPath = $MyInvocation.MyCommand.Path
if (-not $myPath) { $myPath = $PSCommandPath }
if (-not $myPath) { $myPath = $args[0] }
$dir = Split-Path -Parent $myPath
$ps1 = Join-Path $dir "start.ps1"
Write-Host "[run-start] dir = $dir"
Write-Host "[run-start] ps1 = $ps1"
$bytes = [IO.File]::ReadAllBytes($ps1)
if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
    $text = [System.Text.Encoding]::UTF8.GetString($bytes, 3, $bytes.Length - 3)
} else {
    $text = [System.Text.Encoding]::UTF8.GetString($bytes)
}
$sb = [ScriptBlock]::Create($text)
& $sb

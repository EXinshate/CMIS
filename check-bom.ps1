$f = ".\start.ps1"
$b = [IO.File]::ReadAllBytes($f)
Write-Host ("First 4 bytes: " + ($b[0..3] -join ","))
$hasBom = ($b.Length -ge 3 -and $b[0] -eq 0xEF -and $b[1] -eq 0xBB -and $b[2] -eq 0xBF)
Write-Host ("Has UTF-8 BOM: $hasBom")
if ($hasBom) {
    $t = [System.Text.Encoding]::UTF8.GetString($b, 3, $b.Length - 3)
} else {
    $t = [System.Text.Encoding]::UTF8.GetString($b)
}
$lines = $t -split "`r?`n"
Write-Host ("Total lines: " + $lines.Count)
Write-Host "--- Last 5 lines ---"
for ($i = [Math]::Max(0, $lines.Count - 5); $i -lt $lines.Count; $i++) {
    Write-Host ("  L$($i+1): " + $lines[$i])
}

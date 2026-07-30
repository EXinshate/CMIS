# 缁欏綋鍓嶇洰褰曚笅鎵€鏈?.ps1 鏂囦欢鍔犱笂 UTF-8 BOM
# 閬垮厤 PowerShell 鍦?GBK 绯荤粺涓婅鍙栨棤 BOM UTF-8 鏃朵腑鏂囦贡鐮佸鑷磋В鏋愬け璐?$dir = (Get-Location).Path
Write-Host "鎵弿鐩綍: $dir"
Get-ChildItem -Path $dir -Filter "*.ps1" -File | ForEach-Object {
    $f = $_.FullName
    $b = [IO.File]::ReadAllBytes($f)
    $name = $_.Name
    if ($b.Length -ge 3 -and $b[0] -eq 0xEF -and $b[1] -eq 0xBB -and $b[2] -eq 0xBF) {
        Write-Host "  [璺宠繃] 宸叉湁 BOM: $name"
    } else {
        $utf8 = New-Object System.Text.UTF8Encoding($true)
        [IO.File]::WriteAllText($f, (Get-Content $f -Raw), $utf8)
        Write-Host "  [宸插姞 BOM] $name"
    }
}

# 补发历史收件码
# 用法：.\补发历史收件码.ps1 [-DbHost localhost] [-DbPort 3306] [-DbUser root] [-DbPassword 123456] [-DbName fish_logistics]
# 范围：已支付的寄付活跃运单（status 1/2/3/4/10、biz_status=0）且 receiver_code 为空。
# 说明：生成唯一 6 位数字，避开已有 receiver_code 与 pickup_code；只更新仍为空的行，可重复执行。

param(
    [string]$DbHost = "localhost",
    [int]$DbPort = 3306,
    [string]$DbUser = "root",
    [string]$DbPassword = "123456",
    [string]$DbName = "fish_logistics"
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$env:MYSQL_PWD = $DbPassword

function Find-MySql {
    $mysql = (Get-Command mysql.exe -ErrorAction SilentlyContinue).Source
    if ($mysql) { return $mysql }
    $candidates = @(
        "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe",
        "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
    )
    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) { return $candidate }
    }
    throw "未找到 mysql.exe，请安装 MySQL 客户端或把它加入 PATH"
}

function Invoke-MySql {
    param([string]$MySql, [string]$Sql)
    $utf8 = New-Object System.Text.UTF8Encoding($false)
    $sqlFile = Join-Path ([System.IO.Path]::GetTempPath()) ("fish_rc_query_" + [Guid]::NewGuid().ToString("N") + ".sql")
    $outFile = Join-Path ([System.IO.Path]::GetTempPath()) ("fish_rc_query_" + [Guid]::NewGuid().ToString("N") + ".tsv")
    [System.IO.File]::WriteAllText($sqlFile, $Sql, $utf8)
    try {
        $template = '"{0}" --host={1} --port={2} --user={3} --default-character-set=utf8mb4 --batch --raw --skip-column-names {4} < "{5}" > "{6}"'
        $command = $template -f $MySql, $DbHost, $DbPort, $DbUser, $DbName, $sqlFile, $outFile
        cmd /c $command 2>$null
        if ($LASTEXITCODE -ne 0) {
            throw ("mysql 查询失败，退出码 {0}" -f $LASTEXITCODE)
        }
        if (-not (Test-Path $outFile)) { return @() }
        return @([System.IO.File]::ReadAllLines($outFile, [System.Text.Encoding]::UTF8))
    } finally {
        if (Test-Path $sqlFile) { Remove-Item -LiteralPath $sqlFile -Force }
        if (Test-Path $outFile) { Remove-Item -LiteralPath $outFile -Force }
    }
}

$mysql = Find-MySql
Write-Host "==== 补发历史收件码 ====" -ForegroundColor Cyan
Write-Host ("database : {0}@{1}:{2}" -f $DbName, $DbHost, $DbPort)
Write-Host ""

$missing = @(Invoke-MySql -MySql $mysql -Sql @"
SELECT waybill_id, waybill_no, IFNULL(pickup_code,'')
FROM waybill
WHERE pay_method = 1 AND pay_status = 1 AND receiver_code IS NULL
  AND status IN (1,2,3,4,10) AND biz_status = 0
ORDER BY waybill_no;
"@)

if ($missing.Count -eq 0) {
    Write-Host "没有需要补发收件码的运单。" -ForegroundColor Green
    exit 0
}

$used = New-Object 'System.Collections.Generic.HashSet[string]'
$codes = @(Invoke-MySql -MySql $mysql -Sql @"
SELECT receiver_code FROM waybill WHERE receiver_code IS NOT NULL
UNION
SELECT pickup_code FROM waybill WHERE pickup_code IS NOT NULL;
"@)
foreach ($code in $codes) {
    if (-not [string]::IsNullOrWhiteSpace($code)) { [void]$used.Add($code.Trim()) }
}

$random = New-Object System.Random
$updates = New-Object System.Text.StringBuilder
$rows = @()
foreach ($line in $missing) {
    if ([string]::IsNullOrWhiteSpace($line)) { continue }
    $parts = $line.Split("`t")
    if ($parts.Count -lt 2) { continue }
    $waybillId = $parts[0]
    $waybillNo = $parts[1]
    do {
        $code = $random.Next(0, 1000000).ToString("D6")
    } while ($used.Contains($code))
    [void]$used.Add($code)
    [void]$updates.AppendLine("UPDATE waybill SET receiver_code = '$code' WHERE waybill_id = '$waybillId' AND receiver_code IS NULL;")
    $rows += [pscustomobject]@{ WaybillNo = $waybillNo; Code = $code }
}

$sqlFile = Join-Path ([System.IO.Path]::GetTempPath()) ("fish_receiver_code_" + [Guid]::NewGuid().ToString("N") + ".sql")
$utf8 = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($sqlFile, $updates.ToString(), $utf8)
try {
    $template = '"{0}" --host={1} --port={2} --user={3} --default-character-set=utf8mb4 {4} < "{5}"'
    $command = $template -f $mysql, $DbHost, $DbPort, $DbUser, $DbName, $sqlFile
    cmd /c $command 2>$null
    if ($LASTEXITCODE -ne 0) {
        throw ("mysql 更新失败，退出码 {0}" -f $LASTEXITCODE)
    }
} finally {
    if (Test-Path $sqlFile) { Remove-Item -LiteralPath $sqlFile -Force }
}

foreach ($row in $rows) {
    Write-Host ("{0} -> {1}" -f $row.WaybillNo, $row.Code) -ForegroundColor Green
}

$remaining = @(Invoke-MySql -MySql $mysql -Sql @"
SELECT COUNT(*) FROM waybill
WHERE pay_method = 1 AND pay_status = 1 AND receiver_code IS NULL
  AND status IN (1,2,3,4,10) AND biz_status = 0;
"@)
$left = if ($remaining.Count -gt 0) { $remaining[0].Trim() } else { "?" }
Write-Host ""
Write-Host ("完成：补发 {0} 条，剩余未补 {1} 条" -f $rows.Count, $left) -ForegroundColor Cyan
Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
if ($left -ne "0") { exit 1 }

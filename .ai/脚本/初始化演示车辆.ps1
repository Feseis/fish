# 初始化演示车辆
# 用法：.\初始化演示车辆.ps1 [-DbHost localhost] [-DbPort 3306] [-DbUser root] [-DbPassword 123456] [-DbName fish_logistics]
# 依赖：MySQL 已启动；脚本直接写 fish_logistics.vehicle，可重复执行。
# 说明：给杭州、厦门两个转运中心各配 2 台可用车辆，供司机运输演示选择。

param(
    [string]$DbHost = "localhost",
    [int]$DbPort = 3306,
    [string]$DbUser = "root",
    [string]$DbPassword = "123456",
    [string]$DbName = "fish_logistics"
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$mysql = (Get-Command mysql.exe -ErrorAction SilentlyContinue).Source
if (-not $mysql) {
    $candidates = @(
        "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe",
        "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
    )
    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) {
            $mysql = $candidate
            break
        }
    }
}
if (-not $mysql) {
    throw "未找到 mysql.exe，请安装 MySQL 客户端或把它加入 PATH"
}

$hzZz = "11111111-1111-1111-1111-111111111101"
$xmZz = "11111111-1111-1111-1111-111111111102"

$sql = @"
USE $DbName;

INSERT INTO vehicle
  (vehicle_id, plate_no, vehicle_type, load_weight, logistics_site_id, status)
VALUES
  ('55555555-5555-5555-5555-555555555501', '浙A12345', 2, 5000.000,  '$hzZz', 1),
  ('55555555-5555-5555-5555-555555555502', '浙A67890', 3, 10000.000, '$hzZz', 1),
  ('55555555-5555-5555-5555-555555555503', '闽D12345', 2, 5000.000,  '$xmZz', 1),
  ('55555555-5555-5555-5555-555555555504', '闽D67890', 3, 10000.000, '$xmZz', 1)
ON DUPLICATE KEY UPDATE
  plate_no = VALUES(plate_no),
  vehicle_type = VALUES(vehicle_type),
  load_weight = VALUES(load_weight),
  logistics_site_id = VALUES(logistics_site_id);

SELECT v.vehicle_id,
       v.plate_no,
       v.vehicle_type,
       v.load_weight,
       s.site_code,
       s.site_name,
       v.status
FROM vehicle v
JOIN logistics_site s ON s.logistics_site_id = v.logistics_site_id
WHERE v.plate_no IN ('浙A12345', '浙A67890', '闽D12345', '闽D67890')
ORDER BY s.site_code, v.plate_no;
"@

$tempFile = Join-Path ([System.IO.Path]::GetTempPath()) `
    ("fish_vehicles_" + [Guid]::NewGuid().ToString("N") + ".sql")
$utf8 = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($tempFile, $sql, $utf8)

try {
    Write-Host "==== 初始化演示车辆 ====" -ForegroundColor Cyan
    Write-Host ("database : {0}" -f $DbName)
    Write-Host ("mysql    : {0}" -f $mysql)
    Write-Host ""

    $template = '"{0}" --host={1} --port={2} --user={3} --password={4} --default-character-set=utf8mb4 < "{5}"'
    $command = $template -f $mysql, $DbHost, $DbPort, $DbUser, $DbPassword, $tempFile
    cmd /c $command
    if ($LASTEXITCODE -ne 0) {
        throw ("mysql 执行失败，退出码 {0}" -f $LASTEXITCODE)
    }
} finally {
    if (Test-Path $tempFile) {
        Remove-Item -LiteralPath $tempFile -Force
    }
}

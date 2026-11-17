# 重置空闲司机与车辆位置
# 用法：.\重置空闲司机与车辆位置.ps1 [-DryRun]
# 依赖：MySQL 已启动；直接读写 fish_logistics，不调用服务。
# 说明：把没有 status 0/1 交接单占用的司机、车辆 current_site_id 重置回归属网点。
#       包含停用/离职司机与停用车辆；重复执行幂等。

param(
    [string]$DbHost = "localhost",
    [int]$DbPort = 3306,
    [string]$DbUser = "root",
    [string]$DbPassword = "123456",
    [string]$DbName = "fish_logistics",
    [switch]$DryRun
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

$updateBlock = @"
UPDATE logistics_staff st
SET st.current_site_id = st.logistics_site_id
WHERE st.staff_role = 3
  AND (st.current_site_id IS NULL OR st.current_site_id <> st.logistics_site_id)
  AND NOT EXISTS (
      SELECT 1 FROM handover h
      WHERE h.driver_staff_id = st.logistics_staff_id
        AND h.status IN (0, 1)
  );
SELECT 'drivers_reset' AS metric, ROW_COUNT() AS affected;

UPDATE vehicle v
SET v.current_site_id = v.logistics_site_id
WHERE (v.current_site_id IS NULL OR v.current_site_id <> v.logistics_site_id)
  AND NOT EXISTS (
      SELECT 1 FROM handover h
      WHERE h.vehicle_id = v.vehicle_id
        AND h.status IN (0, 1)
  );
SELECT 'vehicles_reset' AS metric, ROW_COUNT() AS affected;
"@

if ($DryRun) {
    $updateBlock = @"
SELECT 'dry_run' AS metric, '未执行更新' AS note;
"@
}

$sql = @"
USE $DbName;

SELECT '=== 将被重置的司机 ===' AS section;
SELECT st.staff_no, st.staff_name, st.staff_phone,
       s.site_code AS home_site, cs.site_code AS current_site
FROM logistics_staff st
JOIN logistics_site s ON s.logistics_site_id = st.logistics_site_id
LEFT JOIN logistics_site cs ON cs.logistics_site_id = st.current_site_id
WHERE st.staff_role = 3
  AND (st.current_site_id IS NULL OR st.current_site_id <> st.logistics_site_id)
  AND NOT EXISTS (
      SELECT 1 FROM handover h
      WHERE h.driver_staff_id = st.logistics_staff_id
        AND h.status IN (0, 1)
  )
ORDER BY st.staff_no;

SELECT '=== 被未完成交接单占用、跳过的司机 ===' AS section;
SELECT st.staff_no, st.staff_name, s.site_code AS home_site, cs.site_code AS current_site,
       GROUP_CONCAT(h.handover_no ORDER BY h.handover_no) AS handovers
FROM logistics_staff st
JOIN logistics_site s ON s.logistics_site_id = st.logistics_site_id
LEFT JOIN logistics_site cs ON cs.logistics_site_id = st.current_site_id
JOIN handover h ON h.driver_staff_id = st.logistics_staff_id AND h.status IN (0, 1)
WHERE st.staff_role = 3
  AND (st.current_site_id IS NULL OR st.current_site_id <> st.logistics_site_id)
GROUP BY st.staff_no, st.staff_name, s.site_code, cs.site_code
ORDER BY st.staff_no;

SELECT '=== 将被重置的车辆 ===' AS section;
SELECT v.plate_no, s.site_code AS home_site, cs.site_code AS current_site, v.status
FROM vehicle v
JOIN logistics_site s ON s.logistics_site_id = v.logistics_site_id
LEFT JOIN logistics_site cs ON cs.logistics_site_id = v.current_site_id
WHERE (v.current_site_id IS NULL OR v.current_site_id <> v.logistics_site_id)
  AND NOT EXISTS (
      SELECT 1 FROM handover h
      WHERE h.vehicle_id = v.vehicle_id
        AND h.status IN (0, 1)
  )
ORDER BY v.plate_no;

SELECT '=== 被未完成交接单占用、跳过的车辆 ===' AS section;
SELECT v.plate_no, s.site_code AS home_site, cs.site_code AS current_site,
       GROUP_CONCAT(h.handover_no ORDER BY h.handover_no) AS handovers
FROM vehicle v
JOIN logistics_site s ON s.logistics_site_id = v.logistics_site_id
LEFT JOIN logistics_site cs ON cs.logistics_site_id = v.current_site_id
JOIN handover h ON h.vehicle_id = v.vehicle_id AND h.status IN (0, 1)
WHERE (v.current_site_id IS NULL OR v.current_site_id <> v.logistics_site_id)
GROUP BY v.plate_no, s.site_code, cs.site_code
ORDER BY v.plate_no;

$updateBlock

SELECT '=== 重置后各网点资源 ===' AS section;
SELECT s.site_code, s.site_name,
       (SELECT COUNT(*) FROM logistics_staff st
         WHERE st.logistics_site_id = s.logistics_site_id
           AND st.staff_role = 3) AS drivers,
       (SELECT COUNT(*) FROM vehicle v
         WHERE v.logistics_site_id = s.logistics_site_id) AS vehicles
FROM logistics_site s
WHERE s.site_code IN ('HZ-GS', 'HZ-XH', 'XM-HL', 'XM-SM', 'HZ-ZZ', 'XM-ZZ')
ORDER BY s.site_type, s.site_code;
"@

$tempFile = Join-Path ([System.IO.Path]::GetTempPath()) `
    ("fish_reset_locations_" + [Guid]::NewGuid().ToString("N") + ".sql")
$utf8 = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($tempFile, $sql, $utf8)

try {
    Write-Host "==== 重置空闲司机与车辆位置 ====" -ForegroundColor Cyan
    Write-Host ("database : {0}" -f $DbName)
    Write-Host ("mysql    : {0}" -f $mysql)
    if ($DryRun) {
        Write-Host "模式     : DryRun，只预览不更新" -ForegroundColor Yellow
    }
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

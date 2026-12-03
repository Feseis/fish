# 初始化网点司机与货车
# 用法：.\初始化网点司机与货车.ps1 [-AuthBaseUrl http://localhost:8081] [-LogisticsBaseUrl http://localhost:8082]
# 依赖：auth-server（8081）、logistics-server（8082，需已应用 V17）、MySQL。
# 说明：走内部开户接口，不走短信验证码；再走培训凭证 + 入职申请创建司机。
#       车辆直接写入 fish_logistics.vehicle；重复执行幂等，不重复建账号/员工/车辆。

param(
    [string]$AuthBaseUrl = "http://localhost:8081",
    [string]$LogisticsBaseUrl = "http://localhost:8082",
    [string]$Password = "123456",
    [string]$DbHost = "localhost",
    [int]$DbPort = 3306,
    [string]$DbUser = "root",
    [string]$DbPassword = "123456",
    [string]$DbName = "fish_logistics",
    [string]$InternalToken = "fish-internal-dev"
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$AuthBaseUrl = $AuthBaseUrl.TrimEnd('/')
$LogisticsBaseUrl = $LogisticsBaseUrl.TrimEnd('/')

function Invoke-Utf8Json {
    param(
        [string]$Method,
        [string]$Uri,
        [hashtable]$Headers = @{},
        $Body = $null
    )
    if ($Uri -like "*/internal/*" -and -not $Headers.ContainsKey("X-Internal-Token")) {
        $Headers = $Headers.Clone()
        $Headers["X-Internal-Token"] = $InternalToken
    }
    $request = @{
        Method          = $Method
        Uri             = $Uri
        UseBasicParsing = $true
    }
    if ($Headers.Count -gt 0) { $request.Headers = $Headers }
    if ($null -ne $Body) {
        $request.ContentType = "application/json; charset=utf-8"
        $request.Body = $Body
    }
    $response = Invoke-WebRequest @request
    $text = [System.Text.Encoding]::UTF8.GetString($response.RawContentStream.ToArray())
    if ([string]::IsNullOrWhiteSpace($text)) { return $null }
    return ($text | ConvertFrom-Json)
}

function Get-HttpErrorBody {
    param($ErrorRecord)
    try {
        $response = $ErrorRecord.Exception.Response
        if ($null -ne $response) {
            $stream = $response.GetResponseStream()
            if ($null -ne $stream) {
                $reader = New-Object System.IO.StreamReader($stream, [System.Text.Encoding]::UTF8)
                $body = $reader.ReadToEnd()
                if ($body) { return $body }
            }
        }
    } catch {
    }
    if ($ErrorRecord.ErrorDetails -and $ErrorRecord.ErrorDetails.Message) {
        return $ErrorRecord.ErrorDetails.Message
    }
    return $ErrorRecord.Exception.Message
}

$Accounts = @(
    @{ phone = "13317139882"; realName = "司机三号"; nickname = "司机三号"; siteCode = "HZ-GS" },
    @{ phone = "13365449074"; realName = "司机四号"; nickname = "司机四号"; siteCode = "HZ-GS" },
    @{ phone = "13387542247"; realName = "司机五号"; nickname = "司机五号"; siteCode = "HZ-XH" },
    @{ phone = "13781401655"; realName = "司机六号"; nickname = "司机六号"; siteCode = "HZ-XH" },
    @{ phone = "13810465797"; realName = "司机七号"; nickname = "司机七号"; siteCode = "XM-HL" },
    @{ phone = "14418336546"; realName = "司机八号"; nickname = "司机八号"; siteCode = "XM-HL" },
    @{ phone = "14674968241"; realName = "司机九号"; nickname = "司机九号"; siteCode = "XM-SM" },
    @{ phone = "14707575738"; realName = "司机十号"; nickname = "司机十号"; siteCode = "XM-SM" },
    @{ phone = "14742766397"; realName = "司机十一号"; nickname = "司机十一号"; siteCode = "HZ-ZZ" },
    @{ phone = "14837509519"; realName = "司机十二号"; nickname = "司机十二号"; siteCode = "XM-ZZ" }
)

function ConvertTo-JsonBody {
    param([hashtable]$Body)
    return ($Body | ConvertTo-Json -Depth 5)
}

function Invoke-JsonPost {
    param(
        [string]$Uri,
        [hashtable]$Body,
        [hashtable]$Headers = @{}
    )
    $json = ConvertTo-JsonBody $Body
    return Invoke-Utf8Json -Method Post -Uri $Uri -Headers $Headers `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($json))
}

function Invoke-JsonPut {
    param(
        [string]$Uri,
        [hashtable]$Body,
        [hashtable]$Headers = @{}
    )
    $json = ConvertTo-JsonBody $Body
    return Invoke-Utf8Json -Method Put -Uri $Uri -Headers $Headers `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($json))
}

function Get-ErrorDetail {
    param($ErrorRecord)
    return Get-HttpErrorBody $ErrorRecord
}

Write-Host "==== 初始化网点司机与货车 ====" -ForegroundColor Cyan
Write-Host ("auth      : {0}" -f $AuthBaseUrl)
Write-Host ("logistics : {0}" -f $LogisticsBaseUrl)
Write-Host ("统一密码  : {0}" -f $Password)
Write-Host ""

$created = 0
$skipped = 0
$failed = 0

foreach ($account in $Accounts) {
    $prefix = "{0}  {1}  {2}" -f $account.phone, $account.realName, $account.siteCode
    try {
        Invoke-JsonPost -Uri "$AuthBaseUrl/auth/internal/accounts" -Body @{
            phone    = $account.phone
            password = $Password
            realName = $account.realName
        } | Out-Null

        $login = Invoke-JsonPost -Uri "$AuthBaseUrl/auth/login/password" -Body @{
            phone    = $account.phone
            password = $Password
        }
        $headers = @{ Authorization = "Bearer $($login.accessToken)" }

        Invoke-JsonPut -Uri "$AuthBaseUrl/auth/profile" -Headers $headers -Body @{
            realName = $account.realName
            nickname = $account.nickname
        } | Out-Null

        $alreadyStaff = $false
        try {
            $me = Invoke-Utf8Json -Method Get -Uri "$LogisticsBaseUrl/logistics/staff/me" -Headers $headers
            if ($null -ne $me -and $null -ne $me.staffRole) {
                $alreadyStaff = $true
            }
        } catch {
        }
        if ($alreadyStaff) {
            $skipped++
            Write-Host ("{0}  已是员工，跳过" -f $prefix) -ForegroundColor Yellow
            continue
        }

        $training = $null
        try {
            $training = Invoke-JsonPost -Uri "$LogisticsBaseUrl/logistics/internal/staff-trainings" -Body @{
                phone     = $account.phone
                staffRole = 3
                siteCode  = $account.siteCode
            }
        } catch {
            $message = Get-ErrorDetail $_
            if ($message -match 'VOUCHER_EXISTS') {
                try {
                    $training = Invoke-JsonPost -Uri "$LogisticsBaseUrl/logistics/internal/staff-trainings/reactivate" -Body @{
                        phone     = $account.phone
                        staffRole = 3
                    }
                } catch {
                    if ((Get-ErrorDetail $_) -match 'ALREADY_STAFF') {
                        $skipped++
                        Write-Host ("{0}  已是员工，跳过" -f $prefix) -ForegroundColor Yellow
                        continue
                    }
                    throw
                }
            } elseif ($message -match 'ALREADY_STAFF') {
                $skipped++
                Write-Host ("{0}  已是员工，跳过" -f $prefix) -ForegroundColor Yellow
                continue
            } else {
                throw
            }
        }

        $staff = Invoke-JsonPost -Uri "$LogisticsBaseUrl/logistics/staff/apply" -Headers $headers -Body @{
            voucherCode = $training.voucherCode
            applyRemark = "网点司机初始化"
        }
        $created++
        Write-Host ("{0}  入职成功，工号 {1}" -f $prefix, $staff.staffNo) -ForegroundColor Green
    } catch {
        $failed++
        Write-Host ("{0}  失败：{1}" -f $prefix, (Get-ErrorDetail $_)) -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "==== 写入演示货车 ====" -ForegroundColor Cyan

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

$sql = @"
USE $DbName;

INSERT INTO vehicle
  (vehicle_id, plate_no, vehicle_type, load_weight, logistics_site_id, current_site_id, status)
SELECT t.vehicle_id, t.plate_no, 2, 5000.000,
       s.logistics_site_id, s.logistics_site_id, 1
FROM (
  SELECT '55555555-5555-5555-5555-555555555511' AS vehicle_id, '浙A34567' AS plate_no, 'HZ-GS' AS site_code
  UNION ALL SELECT '55555555-5555-5555-5555-555555555512', '浙A45678', 'HZ-GS'
  UNION ALL SELECT '55555555-5555-5555-5555-555555555513', '浙A56789', 'HZ-XH'
  UNION ALL SELECT '55555555-5555-5555-5555-555555555514', '浙A67891', 'HZ-XH'
  UNION ALL SELECT '55555555-5555-5555-5555-555555555515', '闽D23456', 'XM-HL'
  UNION ALL SELECT '55555555-5555-5555-5555-555555555516', '闽D34567', 'XM-HL'
  UNION ALL SELECT '55555555-5555-5555-5555-555555555517', '闽D45678', 'XM-SM'
  UNION ALL SELECT '55555555-5555-5555-5555-555555555518', '闽D56789', 'XM-SM'
) t
JOIN logistics_site s ON s.site_code = t.site_code
ON DUPLICATE KEY UPDATE
  plate_no = VALUES(plate_no),
  vehicle_type = VALUES(vehicle_type),
  load_weight = VALUES(load_weight),
  logistics_site_id = VALUES(logistics_site_id),
  current_site_id = IFNULL(current_site_id, VALUES(current_site_id)),
  status = 1;

SELECT s.site_code,
       s.site_name,
       (SELECT COUNT(*) FROM logistics_staff st
         WHERE st.logistics_site_id = s.logistics_site_id
           AND st.staff_role = 3 AND st.enabled = 1) AS drivers,
       (SELECT COUNT(*) FROM vehicle v
         WHERE v.logistics_site_id = s.logistics_site_id
           AND v.status = 1) AS vehicles
FROM logistics_site s
WHERE s.site_code IN ('HZ-GS', 'HZ-XH', 'XM-HL', 'XM-SM', 'HZ-ZZ', 'XM-ZZ')
ORDER BY s.site_type, s.site_code;
"@

$tempFile = Join-Path ([System.IO.Path]::GetTempPath()) `
    ("fish_drivers_" + [Guid]::NewGuid().ToString("N") + ".sql")
$utf8 = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($tempFile, $sql, $utf8)

try {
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

Write-Host ""
Write-Host ("完成：司机入职 {0} 个，已是员工 {1} 个，失败 {2} 个" -f $created, $skipped, $failed) -ForegroundColor Cyan
if ($failed -gt 0) { exit 1 }

# 批量设置物流员工昵称
# 格式：中文网点名·姓名；App 账号切换页会自动追加职位。
# 用法：.\批量设置员工昵称.ps1 [-DryRun] [-AuthBaseUrl http://localhost:8081] [-Password 123456]
# 依赖：auth-server（8081）已启动；MySQL 可连接 fish_logistics。
# 说明：只调用 auth 接口，不直接写 auth 库；逐账号登录 → GET 资料 → PUT 全量资料（仅替换 nickname）。

param(
    [string]$AuthBaseUrl = "http://localhost:8081",
    [string]$Password = "123456",
    [string]$DbHost = "localhost",
    [int]$DbPort = 3306,
    [string]$DbUser = "root",
    [string]$DbPassword = "123456",
    [string]$DbName = "fish_logistics",
    [switch]$DryRun
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$AuthBaseUrl = $AuthBaseUrl.TrimEnd('/')

function Invoke-Utf8Json {
    param(
        [string]$Method,
        [string]$Uri,
        [hashtable]$Headers = @{},
        $Body = $null
    )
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

function Get-ErrorMessage($err) {
    $body = Get-HttpErrorBody $err
    try {
        $problem = $body | ConvertFrom-Json
        if ($problem.detail) { return $problem.detail }
        if ($problem.title) { return $problem.title }
    } catch {
    }
    return $body
}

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

function Get-StaffRows {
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
SELECT st.staff_phone, st.staff_name, st.staff_role, s.site_name, st.enabled
FROM logistics_staff st
JOIN logistics_site s ON s.logistics_site_id = st.logistics_site_id
ORDER BY st.staff_no;
"@
    $sqlFile = Join-Path ([System.IO.Path]::GetTempPath()) `
        ("fish_staff_nickname_" + [Guid]::NewGuid().ToString("N") + ".sql")
    $outFile = Join-Path ([System.IO.Path]::GetTempPath()) `
        ("fish_staff_nickname_" + [Guid]::NewGuid().ToString("N") + ".tsv")
    $utf8 = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($sqlFile, $sql, $utf8)

    try {
        $template = @'
"{0}" --host={1} --port={2} --user={3} --password={4} --default-character-set=utf8mb4 --batch --raw --skip-column-names {5} < "{6}" > "{7}"
'@
        $command = $template -f $mysql, $DbHost, $DbPort, $DbUser, $DbPassword,
            $DbName, $sqlFile, $outFile
        cmd /c $command
        if ($LASTEXITCODE -ne 0) {
            throw ("mysql 执行失败，退出码 {0}" -f $LASTEXITCODE)
        }
        $lines = [System.IO.File]::ReadAllLines($outFile, [System.Text.Encoding]::UTF8)
    } finally {
        if (Test-Path $sqlFile) { Remove-Item -LiteralPath $sqlFile -Force }
        if (Test-Path $outFile) { Remove-Item -LiteralPath $outFile -Force }
    }

    $rows = @()
    foreach ($line in $lines) {
        if ([string]::IsNullOrWhiteSpace($line)) { continue }
        $parts = $line.Split("`t")
        if ($parts.Count -lt 5) { continue }
        $rows += [pscustomobject]@{
            Phone    = $parts[0]
            Name     = $parts[1]
            Role     = [int]$parts[2]
            SiteName = $parts[3]
            Enabled  = [int]$parts[4]
        }
    }
    return $rows
}

Write-Host "==== 批量设置物流员工昵称 ====" -ForegroundColor Cyan
Write-Host ("auth      : {0}" -f $AuthBaseUrl)
Write-Host ("database  : {0}@{1}:{2}" -f $DbName, $DbHost, $DbPort)
Write-Host ("密码      : {0}" -f $Password)
if ($DryRun) {
    Write-Host "模式      : DryRun，只读取名单不调用接口" -ForegroundColor Yellow
}
Write-Host ""

$rows = @(Get-StaffRows)
if ($rows.Count -eq 0) {
    Write-Host "没有读取到物流员工，请确认 logistics_staff 是否有数据" -ForegroundColor Yellow
    exit 1
}

$success = 0
$failed = 0
foreach ($row in $rows) {
    $newNickname = "{0}·{1}" -f $row.SiteName, $row.Name
    $prefix = "{0}  {1}  {2}" -f $row.Phone, $row.Name, $row.SiteName
    if ($newNickname.Length -gt 32) {
        $failed++
        Write-Host ("{0}  跳过：昵称超过 32 字（{1}）" -f $prefix, $newNickname) -ForegroundColor Red
        continue
    }
    if ($DryRun) {
        Write-Host ("{0}  -> {1}" -f $prefix, $newNickname) -ForegroundColor Yellow
        continue
    }
    try {
        $login = Invoke-JsonPost -Uri "$AuthBaseUrl/auth/login/password" -Body @{
            phone    = $row.Phone
            password = $Password
        }
        if ($null -eq $login -or [string]::IsNullOrWhiteSpace($login.accessToken)) {
            throw "登录响应缺少 accessToken"
        }
        $headers = @{ Authorization = "Bearer $($login.accessToken)" }
        $profile = Invoke-Utf8Json -Method Get -Uri "$AuthBaseUrl/auth/profile" -Headers $headers
        $oldNickname = $profile.nickname
        if ($null -eq $oldNickname) { $oldNickname = "" }
        $birthday = $profile.birthday
        if ($birthday -is [datetime]) {
            $birthday = $birthday.ToString("yyyy-MM-dd")
        }
        Invoke-JsonPut -Uri "$AuthBaseUrl/auth/profile" -Headers $headers -Body @{
            realName = $profile.realName
            nickname = $newNickname
            gender   = $profile.gender
            birthday = $birthday
            email    = $profile.email
        } | Out-Null
        $success++
        Write-Host ("{0}  [{1}] -> [{2}]" -f $prefix, $oldNickname, $newNickname) -ForegroundColor Green
    } catch {
        $failed++
        Write-Host ("{0}  失败：{1}" -f $prefix, (Get-ErrorMessage $_)) -ForegroundColor Red
    }
}

Write-Host ""
Write-Host ("完成：成功 {0} 个，失败 {1} 个" -f $success, $failed) -ForegroundColor Cyan
if ($failed -gt 0) { exit 1 }

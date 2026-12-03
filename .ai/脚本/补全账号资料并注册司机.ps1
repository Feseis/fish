# 补全账号资料并注册司机
# 用法：.\补全账号资料并注册司机.ps1 [-AuthBaseUrl http://localhost:8081] [-LogisticsBaseUrl http://localhost:8082] [-Password 123456]
# 依赖：auth-server（8081，需已包含 PUT /auth/profile）与 logistics-server（8082）已启动。
# 说明：为全部演示账号补全昵称/性别/生日/邮箱；仅 13292197692、13803304779 签发司机凭证并入职。
#       可重复执行；已是员工时跳过。

param(
    [string]$AuthBaseUrl = "http://localhost:8081",
    [string]$LogisticsBaseUrl = "http://localhost:8082",
    [string]$Password = "123456",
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
    @{ phone = "13606666666"; realName = "屈志飞"; nickname = "志飞";     gender = 1; birthday = "1994-03-08"; email = "fish6666@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "13292197692"; realName = "王强";   nickname = "司机一号"; gender = 1; birthday = "1990-01-15"; email = "fish7692@example.com"; staffRole = 3; siteCode = "HZ-ZZ" },
    @{ phone = "13803304779"; realName = "李明";   nickname = "司机二号"; gender = 1; birthday = "1992-07-21"; email = "fish4779@example.com"; staffRole = 3; siteCode = "XM-ZZ" },
    @{ phone = "15837000028"; realName = "杨浚铠"; nickname = "浚铠";     gender = 1; birthday = "1993-10-11"; email = "fish0028@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "13070606769"; realName = "杨建国"; nickname = "建国";     gender = 1; birthday = "1987-06-02"; email = "fish6769@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "16123395854"; realName = "陈圣浩"; nickname = "圣浩";     gender = 1; birthday = "1995-01-26"; email = "fish5854@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "18773448720"; realName = "陈桂芬"; nickname = "桂芬";     gender = 2; birthday = "1990-08-30"; email = "fish8720@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "17104743170"; realName = "张伟";   nickname = "张伟";     gender = 1; birthday = "1988-05-12"; email = "fish3170@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "19093910593"; realName = "李娜";   nickname = "李娜";     gender = 2; birthday = "1992-08-23"; email = "fish0593@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "14799249291"; realName = "王芳";   nickname = "王芳";     gender = 2; birthday = "1995-02-14"; email = "fish9291@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "17401035107"; realName = "刘洋";   nickname = "刘洋";     gender = 1; birthday = "1991-11-03"; email = "fish5107@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "14775749437"; realName = "陈晨";   nickname = "陈晨";     gender = 2; birthday = "1996-06-18"; email = "fish9437@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "16363841835"; realName = "赵磊";   nickname = "赵磊";     gender = 1; birthday = "1989-09-27"; email = "fish1835@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "15154442620"; realName = "周敏";   nickname = "周敏";     gender = 2; birthday = "1993-12-05"; email = "fish2620@example.com"; staffRole = 0; siteCode = $null },
    @{ phone = "19599441540"; realName = "吴昊";   nickname = "吴昊";     gender = 1; birthday = "1997-04-09"; email = "fish1540@example.com"; staffRole = 0; siteCode = $null }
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

function Register-Driver {
    param(
        [hashtable]$Account,
        [hashtable]$Headers
    )

    try {
        $training = $null
        try {
            $training = Invoke-JsonPost -Uri "$LogisticsBaseUrl/logistics/internal/staff-trainings" -Body @{
                phone     = $Account.phone
                staffRole = $Account.staffRole
                siteCode  = $Account.siteCode
            }
        } catch {
            $message = Get-ErrorDetail $_
            if ($message -match 'VOUCHER_EXISTS') {
                try {
                    $training = Invoke-JsonPost -Uri "$LogisticsBaseUrl/logistics/internal/staff-trainings/reactivate" -Body @{
                        phone     = $Account.phone
                        staffRole = $Account.staffRole
                    }
                } catch {
                    if ((Get-ErrorDetail $_) -match 'ALREADY_STAFF') {
                        return @{ Status = "已是员工，跳过"; Outcome = "skipped" }
                    }
                    throw
                }
            } elseif ($message -match 'ALREADY_STAFF') {
                return @{ Status = "已是员工，跳过"; Outcome = "skipped" }
            } else {
                throw
            }
        }

        try {
            $staff = Invoke-JsonPost -Uri "$LogisticsBaseUrl/logistics/staff/apply" -Headers $Headers -Body @{
                voucherCode = $training.voucherCode
                applyRemark = "演示司机初始化"
            }
            return @{ Status = ("入职成功，工号 {0}" -f $staff.staffNo); Outcome = "created" }
        } catch {
            $message = Get-ErrorDetail $_
            if ($message -match 'ALREADY_STAFF') {
                return @{ Status = "已是员工，跳过"; Outcome = "skipped" }
            }
            return @{
                Status  = ("入职失败：{0}；凭证码 {1}" -f $message, $training.voucherCode)
                Outcome = "failed"
            }
        }
    } catch {
        return @{ Status = ("司机注册失败：{0}" -f (Get-ErrorDetail $_)); Outcome = "failed" }
    }
}

Write-Host "==== 补全账号资料并注册司机 ====" -ForegroundColor Cyan
Write-Host ("auth      : {0}" -f $AuthBaseUrl)
Write-Host ("logistics : {0}" -f $LogisticsBaseUrl)
Write-Host ("统一密码  : {0}" -f $Password)
Write-Host ""

$profileUpdated = 0
$driverCreated = 0
$driverSkipped = 0
$failed = 0

foreach ($account in $Accounts) {
    $prefix = "{0}  {1}" -f $account.phone, $account.realName
    $result = $null

    try {
        $login = Invoke-JsonPost -Uri "$AuthBaseUrl/auth/login/password" -Body @{
            phone    = $account.phone
            password = $Password
        }
        $headers = @{ Authorization = "Bearer $($login.accessToken)" }

        Invoke-JsonPut -Uri "$AuthBaseUrl/auth/profile" -Headers $headers -Body @{
            realName = $account.realName
            nickname = $account.nickname
            gender   = $account.gender
            birthday = $account.birthday
            email    = $account.email
        } | Out-Null
        $profileUpdated++
        $status = "资料已补全"

        if ($account.staffRole -gt 0) {
            $result = Register-Driver -Account $account -Headers $headers
            $status = $status + "；" + $result.Status
            switch ($result.Outcome) {
                "created" { $driverCreated++ }
                "skipped" { $driverSkipped++ }
                "failed"  { $failed++ }
            }
        }

        $lineColor = if ($null -ne $result -and $result.Outcome -eq "failed") { "Red" } else { "Green" }
        Write-Host ("{0}  {1}" -f $prefix, $status) -ForegroundColor $lineColor
    } catch {
        $failed++
        $message = Get-ErrorDetail $_
        Write-Host ("{0}  失败：{1}" -f $prefix, $message) -ForegroundColor Red
        if ($message -match '404|NOT_FOUND') {
            Write-Host "  提示：请重启 auth-server（8081），确认 PUT /auth/profile 已加载" -ForegroundColor Yellow
        }
    }
}

Write-Host ""
Write-Host ("完成：资料补全 {0} 个，司机入职 {1} 个，司机跳过 {2} 个，失败 {3} 个" -f `
        $profileUpdated, $driverCreated, $driverSkipped, $failed) -ForegroundColor Cyan
if ($failed -gt 0) {
    exit 1
}

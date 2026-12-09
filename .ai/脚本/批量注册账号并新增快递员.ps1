# 批量注册账号并新增快递员
# 用法：.\批量注册账号并新增快递员.ps1 [-AuthBaseUrl http://localhost:8081] [-LogisticsBaseUrl http://localhost:8082] [-Password 123456] [-InternalToken fish-internal-dev]
# 依赖：auth-server（8081）、logistics-server（8082）、MySQL/Redis 已启动。
# 说明：63 个手机号全部幂等注册；再给 HZ-XH / HZ-GS / XM-HL / XM-SM 各新增 3 名快递员。
#       走现有内部开户、培训凭证与入职接口，不直接写库；可重复执行。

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

$AllPhones = @(
    "13070606769", "13292197692", "13317139882", "13365449074", "13387542247",
    "13606666666", "13781401655", "13803304779", "13810465797", "14418336546",
    "14674968241", "14707575738", "14742766397", "14775749437", "14799249291",
    "14837509519", "14855470307", "15154442620", "15232083340", "15474264368",
    "15548307876", "15615641606", "15668956331", "15806389624", "15826775180",
    "15837000028", "16102606016", "16102734197", "16123395854", "16204339483",
    "16363841835", "16607427497", "16772107012", "17075765899", "17104743170",
    "17126461575", "17146227673", "17401035107", "17634001489", "17652641055",
    "17653285563", "17804418559", "17949872326", "17951089078", "18056798175",
    "18128517396", "18275364789", "18358166666", "18358167372", "18428780218",
    "18496978275", "18674308569", "18767476803", "18773448720", "18949617012",
    "18968215847", "19093910593", "19139772010", "19208323124", "19244386077",
    "19454296254", "19599441540", "19655244247"
)

$Couriers = @(
    @{ phone = "15232083340"; name = "快递员01"; siteCode = "HZ-XH" },
    @{ phone = "15548307876"; name = "快递员02"; siteCode = "HZ-XH" },
    @{ phone = "15615641606"; name = "快递员03"; siteCode = "HZ-XH" },
    @{ phone = "15668956331"; name = "快递员04"; siteCode = "HZ-GS" },
    @{ phone = "15806389624"; name = "快递员05"; siteCode = "HZ-GS" },
    @{ phone = "15826775180"; name = "快递员06"; siteCode = "HZ-GS" },
    @{ phone = "17634001489"; name = "快递员07"; siteCode = "XM-HL" },
    @{ phone = "17652641055"; name = "快递员08"; siteCode = "XM-HL" },
    @{ phone = "17653285563"; name = "快递员09"; siteCode = "XM-HL" },
    @{ phone = "18056798175"; name = "快递员10"; siteCode = "XM-SM" },
    @{ phone = "18128517396"; name = "快递员11"; siteCode = "XM-SM" },
    @{ phone = "18674308569"; name = "快递员12"; siteCode = "XM-SM" }
)

$CourierByPhone = @{}
foreach ($courier in $Couriers) { $CourierByPhone[$courier.phone] = $courier }

Write-Host "==== 批量注册账号并新增快递员 ====" -ForegroundColor Cyan
Write-Host ("auth      : {0}" -f $AuthBaseUrl)
Write-Host ("logistics : {0}" -f $LogisticsBaseUrl)
Write-Host ("账号数量  : {0}" -f $AllPhones.Count)
Write-Host ("新增快递员: {0}" -f $Couriers.Count)
Write-Host ""

# 1. 注册全部手机号（幂等）
$registered = 0
$registerFailed = 0
foreach ($phone in $AllPhones) {
    $realName = $null
    if ($CourierByPhone.ContainsKey($phone)) { $realName = $CourierByPhone[$phone].name }
    try {
        Invoke-JsonPost -Uri "$AuthBaseUrl/auth/internal/accounts" -Body @{
            phone    = $phone
            password = $Password
            realName = $realName
        } | Out-Null
        $registered++
    } catch {
        $registerFailed++
        Write-Host ("{0}  注册失败：{1}" -f $phone, (Get-HttpErrorBody $_)) -ForegroundColor Red
    }
}

Write-Host ("注册完成：成功/已存在 {0} 个，失败 {1} 个" -f $registered, $registerFailed) -ForegroundColor Green
Write-Host ""

# 2. 新增快递员
$created = 0
$skipped = 0
$failed = 0

foreach ($courier in $Couriers) {
    $prefix = "{0}  {1}  {2}" -f $courier.phone, $courier.name, $courier.siteCode
    try {
        $login = Invoke-JsonPost -Uri "$AuthBaseUrl/auth/login/password" -Body @{
            phone    = $courier.phone
            password = $Password
        }
        $headers = @{ Authorization = "Bearer $($login.accessToken)" }

        Invoke-JsonPut -Uri "$AuthBaseUrl/auth/profile" -Headers $headers -Body @{
            realName = $courier.name
            nickname = $courier.name
        } | Out-Null

        $alreadyStaff = $false
        try {
            $me = Invoke-Utf8Json -Method Get -Uri "$LogisticsBaseUrl/logistics/staff/me" -Headers $headers
            if ($null -ne $me -and $null -ne $me.staffRole) { $alreadyStaff = $true }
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
                phone     = $courier.phone
                staffRole = 1
                siteCode  = $courier.siteCode
            }
        } catch {
            $message = Get-HttpErrorBody $_
            if ($message -match 'VOUCHER_EXISTS') {
                try {
                    $training = Invoke-JsonPost -Uri "$LogisticsBaseUrl/logistics/internal/staff-trainings/reactivate" -Body @{
                        phone     = $courier.phone
                        staffRole = 1
                    }
                } catch {
                    if ((Get-HttpErrorBody $_) -match 'ALREADY_STAFF') {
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
            applyRemark = "批量新增快递员"
        }
        $created++
        Write-Host ("{0}  入职成功，工号 {1}" -f $prefix, $staff.staffNo) -ForegroundColor Green
    } catch {
        $failed++
        Write-Host ("{0}  失败：{1}" -f $prefix, (Get-HttpErrorBody $_)) -ForegroundColor Red
    }
}

Write-Host ""
Write-Host ("完成：快递员入职 {0} 个，跳过 {1} 个，失败 {2} 个" -f $created, $skipped, $failed) -ForegroundColor Cyan
if ($registerFailed -gt 0 -or $failed -gt 0) { exit 1 }

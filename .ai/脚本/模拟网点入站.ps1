# 模拟网点入站
# 用法：.\模拟网点入站.ps1 [-BaseUrl http://localhost:8082]
# 输入：<-运单号 回车即入站；输入 exit 退出。
# 说明：先查运单当前网点，再按该网点调入站接口；不询问确认、不直接读写数据库。

param(
    [string]$BaseUrl = "http://localhost:8082"
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$BaseUrl = $BaseUrl.TrimEnd('/')

function Get-ErrorMessage($err) {
    if ($err.ErrorDetails -and $err.ErrorDetails.Message) {
        try {
            $problem = $err.ErrorDetails.Message | ConvertFrom-Json
            if ($problem.detail) { return $problem.detail }
            if ($problem.title) { return $problem.title }
        } catch {
            return $err.ErrorDetails.Message
        }
        return $err.ErrorDetails.Message
    }
    return $err.Exception.Message
}

function Invoke-Locate([string]$waybillNo) {
    $uri = "$BaseUrl/logistics/internal/waybills/{0}/site" -f [uri]::EscapeDataString($waybillNo)
    return Invoke-RestMethod -Method Get -Uri $uri
}

function Invoke-Inbound([string]$waybillNo, [string]$siteCode) {
    $payload = @{
        siteCode   = $siteCode
        occurredAt = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ss")
        waybillNos = @($waybillNo)
    } | ConvertTo-Json -Depth 3
    return Invoke-RestMethod -Method Post `
        -Uri "$BaseUrl/logistics/internal/site/waybills/inbound" `
        -ContentType "application/json; charset=utf-8" `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($payload))
}

Write-Host "==== 模拟网点入站 ====" -ForegroundColor Cyan
Write-Host "输入 <-运单号 回车入站；exit 退出" -ForegroundColor DarkGray

while ($true) {
    Write-Host "<-" -NoNewline -ForegroundColor Yellow
    $line = [Console]::ReadLine()
    if ($null -eq $line) { break }

    $line = $line.Trim()
    if ($line -eq "") { continue }
    if ($line -ieq "exit") { break }
    if ($line.StartsWith("<-")) { $line = $line.Substring(2).Trim() }
    if ($line -eq "") { continue }

    try {
        $site = Invoke-Locate $line
    } catch {
        $status = 0
        if ($_.Exception.Response) {
            $status = [int]$_.Exception.Response.StatusCode
        }
        if ($status -eq 404) {
            Write-Host "->失败：运单不存在" -ForegroundColor Red
        } else {
            Write-Host ("->失败：{0}" -f (Get-ErrorMessage $_)) -ForegroundColor Red
        }
        continue
    }

    if (-not $site.siteCode) {
        Write-Host "->失败：尚未揽收，无法入站" -ForegroundColor Red
        continue
    }

    try {
        $result = Invoke-Inbound $line $site.siteCode
    } catch {
        Write-Host ("->失败：{0}" -f (Get-ErrorMessage $_)) -ForegroundColor Red
        continue
    }

    $rejected = @($result.rejected)
    if ($rejected.Count -gt 0) {
        Write-Host ("->失败：{0}" -f $rejected[0].message) -ForegroundColor Red
        continue
    }
    $accepted = @($result.accepted)
    if ($accepted.Count -eq 0) {
        Write-Host "->失败：接口未返回结果" -ForegroundColor Red
        continue
    }
    Write-Host ("->已经入站 {0} {1}" -f $site.siteCode, $site.siteName) -ForegroundColor Green
}

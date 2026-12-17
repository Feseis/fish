# 生成毕业论文 .doc（Word 兼容 HTML，不依赖 Word COM）
# 用法：powershell -NoProfile -File .ai\脚本\生成论文HTML.ps1
$ErrorActionPreference = 'Stop'

$root  = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$md    = Join-Path $root '.ai\草稿\论文\论文初稿.md'
$out   = Join-Path $root '202341054027-屈志飞-毕业论文.doc'

$lines = [IO.File]::ReadAllLines($md, [Text.Encoding]::UTF8)
$html  = New-Object System.Text.StringBuilder
$body  = New-Object System.Text.StringBuilder

[void]$body.AppendLine('<div class="front">')
$i = 0
$inCode = $false
$codeBuf = @()

function Esc([string]$s) { $s -replace '&','&amp;' -replace '<','&lt;' -replace '>','&gt;' }

while ($i -lt $lines.Count) {
    $l = $lines[$i]

    if ($l -match '^```') {
        if (-not $inCode) { $inCode = $true; $codeBuf = @() }
        else {
            $inCode = $false
            [void]$body.AppendLine('<pre class="code">' + (Esc ($codeBuf -join "`n")) + '</pre>')
        }
        $i++; continue
    }
    if ($inCode) { $codeBuf += $l; $i++; continue }

    if ($l -match '^\[\[(FIG|SVG):([\d.]+)\|([^|]+)\|([^\]]+)\]\]\s*$') {
        $num = $matches[2]; $cap = $matches[3]; $rel = $matches[4].Trim()
        $full = Join-Path $root $rel
        if (Test-Path -LiteralPath $full) {
            [void]$body.AppendLine('<p class="fig"><img src="' + (Esc $rel) + '" style="max-width:15cm;max-height:11cm;" /><br/>图 ' + $num + ' ' + (Esc $cap) + '</p>')
        } else {
            [void]$body.AppendLine('<p class="fig">［缺图：' + (Esc $rel) + '］<br/>图 ' + $num + ' ' + (Esc $cap) + '</p>')
        }
        $i++; continue
    }

    if ($l -match '^\s*\|') {
        $block = @()
        while ($i -lt $lines.Count -and $lines[$i] -match '^\s*\|') { $block += $lines[$i]; $i++ }
        $rows = @()
        foreach ($r in $block) {
            if ($r -match '^\s*\|[\s\-:|]+\|\s*$') { continue }
            $cells = ($r.Trim().Trim('|') -split '\|') | ForEach-Object { $_.Trim() }
            $rows += ,$cells
        }
        if ($rows.Count -gt 0) {
            [void]$body.AppendLine('<table class="t" border="1" cellspacing="0" cellpadding="3">')
            for ($r = 0; $r -lt $rows.Count; $r++) {
                [void]$body.AppendLine('<tr>')
                foreach ($c in $rows[$r]) {
                    $tag = if ($r -eq 0) { 'th' } else { 'td' }
                    [void]$body.AppendLine("<$tag>" + (Esc $c) + "</$tag>")
                }
                [void]$body.AppendLine('</tr>')
            }
            [void]$body.AppendLine('</table>')
        }
        continue
    }

    if ($l -match '^\s*---\s*$') { $i++; continue }
    if ($l -match '^\s*$') { $i++; continue }

    if ($l -match '^#\s+(.+)$') {
        [void]$body.AppendLine('<h1>' + (Esc $matches[1].Trim()) + '</h1>')
        $i++; continue
    }
    if ($l -match '^##\s+(.+)$') {
        [void]$body.AppendLine('<h2>' + (Esc $matches[1].Trim()) + '</h2>')
        $i++; continue
    }
    if ($l -match '^###\s+(.+)$') {
        [void]$body.AppendLine('<h3>' + (Esc $matches[1].Trim()) + '</h3>')
        $i++; continue
    }
    if ($l -match '^>\s*(.*)$') { $l = $matches[1] }

    [void]$body.AppendLine('<p>' + (Esc $l.Trim()) + '</p>')
    $i++
}
[void]$body.AppendLine('</div>')

[void]$html.AppendLine('<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word" xmlns="http://www.w3.org/TR/REC-html40">')
[void]$html.AppendLine('<head>')
[void]$html.AppendLine('<meta http-equiv="Content-Type" content="text/html; charset=utf-8" />')
[void]$html.AppendLine('<meta name="ProgId" content="Word.Document" />')
[void]$html.AppendLine('<title>基于Spring Cloud的快递物流综合运营管理系统的设计与实现</title>')
[void]$html.AppendLine('<style>')
[void]$html.AppendLine('@page { size: A4; margin: 2.5cm 2cm 2cm 3cm; mso-header-margin: 1.5cm; mso-footer-margin: 1.75cm; }')
[void]$html.AppendLine('body { font-family: "宋体", Times New Roman; font-size: 12pt; line-height: 1.5; }')
[void]$html.AppendLine('p { font-family: "宋体", Times New Roman; font-size: 12pt; line-height: 1.5; text-indent: 2em; text-align: justify; margin: 0; }')
[void]$html.AppendLine('h1 { font-family: "黑体"; font-size: 14pt; font-weight: normal; text-align: center; margin: 12pt 0; page-break-before: always; }')
[void]$html.AppendLine('h2 { font-family: "黑体"; font-size: 14pt; font-weight: normal; text-align: left; margin: 12pt 0 6pt 0; }')
[void]$html.AppendLine('h3 { font-family: "黑体"; font-size: 12pt; font-weight: normal; text-align: left; margin: 6pt 0 3pt 0; }')
[void]$html.AppendLine('p.fig { text-align: center; text-indent: 0; font-size: 12pt; margin: 6pt 0; }')
[void]$html.AppendLine('pre.code { font-family: "宋体", "Courier New"; font-size: 10.5pt; line-height: 1.2; background: #F2F2F2; border-top: 1px solid #999; border-bottom: 1px solid #999; padding: 4pt; text-indent: 0; white-space: pre-wrap; }')
[void]$html.AppendLine('table.t { border-collapse: collapse; margin: 6pt auto; font-size: 10.5pt; font-family: "宋体"; }')
[void]$html.AppendLine('table.t th, table.t td { border: 1px solid #000; padding: 3pt; text-align: center; vertical-align: middle; }')
[void]$html.AppendLine('table.t th { font-weight: bold; }')
[void]$html.AppendLine('</style>')
[void]$html.AppendLine('</head>')
[void]$html.AppendLine('<body>')
[void]$html.Append($body.ToString())
[void]$html.AppendLine('</body>')
[void]$html.AppendLine('</html>')

[IO.File]::WriteAllText($out, $html.ToString(), (New-Object Text.UTF8Encoding($false)))
$kb = [math]::Round((Get-Item -LiteralPath $out).Length / 1KB, 1)
Write-Host "已生成：$out（$kb KB）"

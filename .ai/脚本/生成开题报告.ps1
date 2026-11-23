# 生成开题报告 .doc：读取 .ai/doc/草稿/开题报告草稿.md，套用参考件版式
# 用法：powershell -NoProfile -File .ai\脚本\生成开题报告.ps1
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$md   = Join-Path $root '.ai\doc\草稿\开题报告草稿.md'
$src  = Join-Path $root '（上一届的仅供参考）开题报告.doc'
$dst  = Join-Path $root '开题报告-飞鱼速递.doc'

$lines = [IO.File]::ReadAllLines($md, [Text.Encoding]::UTF8)
$meta = @{}
$secs = @{}
$cur = $null
foreach ($l in $lines) {
    if ($l -match '^##\s+(META|SEC\d)\s*$') { $cur = $matches[1]; $secs[$cur] = New-Object System.Collections.ArrayList; continue }
    if (-not $cur) {
        if ($l -match '^标题：\s*(.+)$') { $meta['标题'] = $matches[1].Trim() }
        continue
    }
    [void]$secs[$cur].Add($l)
}
foreach ($l in $secs['META']) { if ($l -match '^\s*([^=]+?)\s*=\s*(.*)$') { $meta[$matches[1]] = $matches[2].Trim() } }

function Get-Block([string]$name) {
    $arr = $secs[$name]
    $s = 0; $e = $arr.Count - 1
    while ($s -le $e -and $arr[$s].Trim() -eq '') { $s++ }
    while ($e -ge $s -and $arr[$e].Trim() -eq '') { $e-- }
    $parts = @()
    for ($i = $s; $i -le $e; $i++) { $parts += $arr[$i].TrimEnd() }
    return $parts
}

Write-Host "标题：$($meta['标题'])"
Write-Host "姓名：$($meta['姓名'])  学号：$($meta['学号'])  指导教师：$($meta['指导教师'])"

if (Test-Path -LiteralPath $src) {
    Copy-Item -LiteralPath $src -Destination $dst -Force
}
elseif (-not (Test-Path -LiteralPath $dst)) {
    throw "缺少模板：$src"
}

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
$doc = $null
try {
    $doc = $word.Documents.Open($dst, $false, $false)

    # 抬头行：只替换班级号与日期，避免破坏段尾标记导致与表格首格粘连
    function Replace-Text([string]$find, [string]$repl) {
        $f = $doc.Content.Find
        $f.ClearFormatting()
        $f.Replacement.ClearFormatting()
        $null = $f.Execute($find, $false, $false, $false, $false, $false, $true, 1, $false, $repl, 2)
    }
    Replace-Text '2294' $meta['班级']
    Replace-Text '2025年12月4日' $meta['日期']

    $t = $doc.Tables.Item(1)

    function Set-Cell([int]$r, [int]$c, [string[]]$paras) {
        $cell = $t.Cell($r, $c)
        $cell.Range.Text = ($paras -join "`r")
        $rng = $cell.Range
        $rng.ListFormat.RemoveNumbers()   # 清除模板带进来的 [%1] 段落自动编号
        $rng.Font.Name = '宋体'
        $rng.Font.NameFarEast = '宋体'
        $rng.Font.NameAscii = 'Times New Roman'
        $rng.Font.NameOther = 'Times New Roman'
        $rng.Font.Size = 12
        $rng.Font.Bold = $false
        $pf = $rng.ParagraphFormat
        $pf.LineSpacingRule = 1          # 1.5 倍行距
        $pf.Alignment = 3                # 两端对齐
        $pf.CharacterUnitFirstLineIndent = 0   # 与参考件一致：不设首行缩进
        $pf.FirstLineIndent = 0
        $pf.SpaceBefore = 0
        $pf.SpaceAfter = 0
    }

    Set-Cell 1 2 @($meta['标题'])
    Set-Cell 2 2 @($meta['姓名'])
    Set-Cell 2 6 @('  ' + $meta['指导教师'])
    Set-Cell 3 1 (Get-Block 'SEC1')
    Set-Cell 4 1 (Get-Block 'SEC2')
    Set-Cell 5 1 (Get-Block 'SEC3')
    Set-Cell 6 1 (Get-Block 'SEC4')
    Set-Cell 7 1 (Get-Block 'SEC5')

    # 学号单元格保持原样（模板值改为真实学号）
    $t.Cell(2, 4).Range.Text = $meta['学号']

    $doc.Save()
    $doc.Close(0)
    $doc = $null
    Write-Host "已生成：$dst"
}
finally {
    if ($doc -ne $null) { $doc.Close(0) }
    $word.Quit()
    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($word)
}

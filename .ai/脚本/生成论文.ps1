# 生成毕业论文 docx：合并分章 md，再套学院格式（A4、页边距、三级标题、图表、页眉页码、目录）
# 用法：powershell -NoProfile -File .ai\脚本\生成论文.ps1
$ErrorActionPreference = 'Stop'

$root   = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$dir    = Join-Path $root '.ai\草稿\论文'
$outMd  = Join-Path $dir '论文初稿.md'
$outDoc = Join-Path $root '202341054027-屈志飞-毕业论文.docx'

$order = @('ch00-摘要.md','ch01-绪论.md','ch02-相关技术介绍.md','ch03-系统需求分析与设计.md','ch04-系统实现.md','ch05-系统测试.md','ch99-结论致谢参考文献.md')

# ---------- 1 合并 ----------
$sb = New-Object System.Text.StringBuilder
foreach ($f in $order) {
    $p = Join-Path $dir $f
    if (-not (Test-Path -LiteralPath $p)) { throw "缺少分章文件：$p" }
    [void]$sb.AppendLine((Get-Content -LiteralPath $p -Raw -Encoding UTF8).TrimEnd())
    [void]$sb.AppendLine()
    [void]$sb.AppendLine('---')
    [void]$sb.AppendLine()
}
[IO.File]::WriteAllText($outMd, $sb.ToString(), (New-Object Text.UTF8Encoding($false)))
Write-Host "已合并：$outMd"

# ---------- 2 构造 docx ----------
$CM = 28.3464567
$word = New-Object -ComObject Word.Application
$word.Visible = $true
$word.DisplayAlerts = 0
$doc = $null

function Set-Style([int]$idx, [string]$cn, [string]$ascii, [double]$size, [bool]$bold, [int]$align, [double]$before, [double]$after, [int]$lineRule, [double]$line, [int]$firstIndentChars, $pageBreak) {
    $st = $doc.Styles.Item([int]$idx)
    $st.Font.NameFarEast = $cn
    $st.Font.NameAscii   = $ascii
    $st.Font.Name        = $ascii
    $st.Font.Size        = $size
    $st.Font.Bold        = $bold
    $pf = $st.ParagraphFormat
    $pf.Alignment = $align
    $pf.SpaceBefore = $before
    $pf.SpaceAfter  = $after
    $pf.LineSpacingRule = $lineRule
    if ($line -gt 0) { $pf.LineSpacing = $line }
    $pf.CharacterUnitFirstLineIndent = $firstIndentChars
    $pf.FirstLineIndent = 0
    if ($null -ne $pageBreak) { $pf.PageBreakBefore = $pageBreak }
}

try {
    $doc = $word.Documents.Add()

    # 页面：A4、上 2.5 下 2 左 3 右 2 cm、页眉 1.5 页脚 1.75 cm
    $ps = $doc.PageSetup
    $ps.TopMargin      = 2.5 * $CM
    $ps.BottomMargin   = 2.0 * $CM
    $ps.LeftMargin     = 3.0 * $CM
    $ps.RightMargin    = 2.0 * $CM
    $ps.HeaderDistance = 1.5 * $CM
    $ps.FooterDistance = 1.75 * $CM

    # 样式：Normal=小四宋体/TNR、1.5 倍、首行缩进 2 字符、两端对齐
    Set-Style -1 '宋体' 'Times New Roman' 12 $false 3 0 0 1 0 2 $null
    # 章标题：4 号黑体、居中、前后各空 1 行、另起页
    Set-Style -2 '黑体' 'Times New Roman' 14 $false 1 12 12 4 $null 0 $true
    # 节标题：4 号黑体、左起
    Set-Style -3 '黑体' 'Times New Roman' 14 $false 0 12 6 1 0 0 $false
    # 小节：小 4 号黑体、左起
    Set-Style -4 '黑体' 'Times New Roman' 12 $false 0 6 3 1 0 0 $false

    $sel = $word.Selection
    $sel.Style = $doc.Styles.Item(-1)

    function Add-Para([string]$text, [int]$styleIdx, $align, $indentChars, $size) {
        $sel.Style = $doc.Styles.Item([int]$styleIdx)
        if ($null -ne $align)  { $sel.ParagraphFormat.Alignment = $align }
        if ($null -ne $indentChars) { $sel.ParagraphFormat.CharacterUnitFirstLineIndent = $indentChars }
        if ($null -ne $size)   { $sel.Font.Size = $size }
        $sel.TypeText($text)
        $sel.TypeParagraph()
        $sel.Style = $doc.Styles.Item(-1)
    }

    $lines = [IO.File]::ReadAllLines($outMd, [Text.Encoding]::UTF8)
    $i = 0
    $inCode = $false
    $codeBuf = @()
    $figCount = 0
    $figFail = @()
    $tblCount = 0
    $tocDone = $false

    while ($i -lt $lines.Count) {
        $l = $lines[$i]
        if ($i % 100 -eq 0) { Write-Host ("进度 {0}/{1} 行，图 {2}，表 {3}" -f $i, $lines.Count, $figCount, $tblCount) }

        if ($l -match '^```') {
            if (-not $inCode) { $inCode = $true; $codeBuf = @() }
            else {
                $inCode = $false
                if ($codeBuf.Count -gt 0) {
                    $sel.Style = $doc.Styles.Item(-1)
                    $sel.ParagraphFormat.Alignment = 0
                    $sel.ParagraphFormat.CharacterUnitFirstLineIndent = 0
                    $sel.ParagraphFormat.LineSpacingRule = 0
                    $sel.Font.NameFarEast = '宋体'
                    $sel.Font.NameAscii = 'Times New Roman'
                    $sel.Font.Size = 12
                    $sel.TypeText(($codeBuf -join "`v"))
                    $sel.TypeParagraph()
                    $p = $sel.Paragraphs.Last
                    $p.Range.Shading.BackgroundPatternColor = 15066597
                    $p.Borders.Item(-1).LineStyle = 1
                    $p.Borders.Item(-3).LineStyle = 1
                    $sel.Style = $doc.Styles.Item(-1)
                }
            }
            $i++; continue
        }
        if ($inCode) { $codeBuf += $l; $i++; continue }

        # 图占位
        if ($l -match '^\[\[(FIG|SVG):([\d.]+)\|([^|]+)\|([^\]]+)\]\]\s*$') {
            $num = $matches[2]; $cap = $matches[3]; $rel = $matches[4].Trim()
            $imgPath = Join-Path $root $rel
            $sel.Style = $doc.Styles.Item(-1)
            $sel.ParagraphFormat.Alignment = 1
            $sel.ParagraphFormat.CharacterUnitFirstLineIndent = 0
            $sel.ParagraphFormat.LineSpacingRule = 0
            if (Test-Path -LiteralPath $imgPath) {
                try {
                    $shp = $sel.InlineShapes.AddPicture($imgPath, $false, $true)
                    $shp.LockAspectRatio = -1
                    if ($shp.Width -gt (15.5 * $CM)) { $shp.Width = 15.5 * $CM }
                    if ($shp.Height -gt (10.5 * $CM)) { $shp.Height = 10.5 * $CM }
                    $figCount++
                } catch {
                    $figFail += "$num ($rel): $($_.Exception.Message)"
                    $sel.TypeText("[插图失败：$rel]")
                }
            } else {
                $figFail += "$num (缺文件: $rel)"
                $sel.TypeText("[缺图：$rel]")
            }
            $sel.TypeParagraph()
            # 图题
            $sel.ParagraphFormat.Alignment = 1
            $sel.ParagraphFormat.LineSpacingRule = 0
            $sel.Font.NameFarEast = '宋体'; $sel.Font.NameAscii = 'Times New Roman'; $sel.Font.Size = 12
            $sel.TypeText("图 $num $cap")
            $sel.TypeParagraph()
            $sel.ParagraphFormat.Alignment = 3
            $sel.ParagraphFormat.CharacterUnitFirstLineIndent = 2
            $sel.ParagraphFormat.LineSpacingRule = 1
            $i++; continue
        }

        # 表格块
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
                $nCols = ($rows | ForEach-Object { $_.Count } | Measure-Object -Maximum).Maximum
                $tbl = $doc.Tables.Add($sel.Range, $rows.Count, $nCols)
                $tbl.Borders.InsideLineStyle = 1
                $tbl.Borders.OutsideLineStyle = 1
                $tbl.Rows.Alignment = 1
                for ($r = 0; $r -lt $rows.Count; $r++) {
                    for ($c = 0; $c -lt $nCols; $c++) {
                        $txt = ''
                        if ($c -lt $rows[$r].Count) { $txt = $rows[$r][$c] }
                        $cell = $tbl.Cell($r + 1, $c + 1)
                        $cell.Range.Text = $txt
                        $cell.Range.Font.NameFarEast = '宋体'
                        $cell.Range.Font.NameAscii = 'Times New Roman'
                        $cell.Range.Font.Size = 10.5
                        $cell.Range.Font.Bold = ($r -eq 0)
                        $cell.Range.ParagraphFormat.Alignment = 1
                        $cell.Range.ParagraphFormat.LineSpacingRule = 5
                        $cell.Range.ParagraphFormat.LineSpacing = 15
                        $cell.Range.ParagraphFormat.CharacterUnitFirstLineIndent = 0
                    }
                }
                $tblCount++
                $sel.EndKey(6) | Out-Null
                $sel.TypeParagraph()
            }
            continue
        }

        if ($l -match '^\s*---\s*$') { $i++; continue }
        if ($l -match '^\s*$') { $i++; continue }

        # 标题
        if ($l -match '^#\s+(.+)$') {
            $t = $matches[1].Trim()
            if ($t -match '^第\s*1\s*章' -and -not $tocDone) {
                # 目录页：紧挨第 1 章之前生成，避免全文段落搜索
                $tocDone = $true
                $sel.Style = $doc.Styles.Item(-2)
                $sel.TypeText("目 录")
                $sel.TypeParagraph()
                $sel.Style = $doc.Styles.Item(-1)
                $toc = $doc.TablesOfContents.Add($sel.Range, $true, 1, 2)
                $toc.Update()
                $sel.EndKey(6) | Out-Null
                $sel.InsertBreak(2)
            }
            $sel.Style = $doc.Styles.Item(-2)
            $sel.TypeText($t)
            $sel.TypeParagraph()
            $sel.Style = $doc.Styles.Item(-1)
            $i++; continue
        }
        if ($l -match '^##\s+(.+)$') {
            Add-Para $matches[1].Trim() -3 0 0 $null
            $i++; continue
        }
        if ($l -match '^###\s+(.+)$') {
            Add-Para $matches[1].Trim() -4 0 0 $null
            $i++; continue
        }
        if ($l -match '^>\s*(.*)$') { $l = $matches[1] }

        Add-Para $l.Trim() -1 $null 2 $null
        $i++
    }

    # 目录已在遇到「第 1 章」时随正文插入，此处不再二次生成


    # ---------- 页眉页脚 ----------
    Write-Host "开始设置页眉页脚"
    $front = $doc.Sections.Item(1)
    $fh = $front.Headers.Item(1)
    $fh.LinkToPrevious = $false
    $fh.Range.Text = "集美大学诚毅学院毕业设计　学生姓名：屈志飞　题目：基于Spring Cloud的快递物流综合运营管理系统的设计与实现"
    $fh.Range.Font.NameFarEast = '宋体'; $fh.Range.Font.NameAscii = 'Times New Roman'
    $fh.Range.Font.Size = 10.5
    $fh.Range.ParagraphFormat.Alignment = 1

    if ($doc.Sections.Count -gt 1) {
        $body = $doc.Sections.Item(2)
        $bh = $body.Headers.Item(1)
        $bh.LinkToPrevious = $false
        $bh.Range.Text = "集美大学诚毅学院毕业设计　学生姓名：屈志飞"
        $bh.Range.Font.NameFarEast = '宋体'; $bh.Range.Font.NameAscii = 'Times New Roman'
        $bh.Range.Font.Size = 10.5
        $bh.Range.ParagraphFormat.Alignment = 1
    }

    for ($s = 1; $s -le $doc.Sections.Count; $s++) {
        $sec = $doc.Sections.Item($s)
        $pn = $sec.Footers.Item(1).PageNumbers
        $pn.RestartNumberingAtSection = $true
        $pn.StartingNumber = 1
        if ($s -eq 1) { $pn.NumberStyle = 1 } else { $pn.NumberStyle = 0 }
        $f = $sec.Footers.Item(1)
        $f.LinkToPrevious = $false
        $f.Range.ParagraphFormat.Alignment = 1
        $f.Range.Fields.Add($f.Range, 33) | Out-Null
        $f.Range.Font.NameFarEast = '宋体'; $f.Range.Font.NameAscii = 'Times New Roman'
        $f.Range.Font.Size = 10.5
    }
    Write-Host "页眉页脚完成，开始保存"
    $tmp = Join-Path $env:TEMP 'fish_thesis_build.docx'
    if (Test-Path -LiteralPath $tmp) { Remove-Item -LiteralPath $tmp -Force }
    Write-Host "保存到临时路径：$tmp"
    try {
        $doc.SaveAs2($tmp, 16)
    } catch {
        Write-Host ("SaveAs2(16) 失败：" + $_.Exception.Message + "，改用格式 12")
        $doc.SaveAs2($tmp, 12)
    }
    Write-Host "临时文件写出完成"
    $doc.Close(0)
    $doc = $null
    Copy-Item -LiteralPath $tmp -Destination $outDoc -Force
    Write-Host "已复制到：$outDoc"

    Write-Host "已生成：$outDoc"
    Write-Host "插图成功：$figCount 张；表格：$tblCount 张"
    if ($figFail.Count -gt 0) { Write-Host "插图失败："; $figFail | ForEach-Object { Write-Host ("  " + $_) } }
}
finally {
    if ($doc -ne $null) { try { $doc.Close(0) } catch {} }
    try { $word.Quit() } catch {}
    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($word)
}

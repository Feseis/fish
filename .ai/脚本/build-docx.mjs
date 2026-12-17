// 直接生成 OOXML 毕业论文 docx（不依赖 Word COM）
// 用法：node .ai/脚本/build-docx.mjs [输出路径]
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { spawnSync } from 'node:child_process';

const ROOT = 'D:\\Program\\program\\fish';
const PAPER_DIR = path.join(ROOT, '.ai', '草稿', '论文');
const OUT = process.argv[2] || 'C:\\Users\\Lenovo\\Desktop\\毕设与课程\\毕设目录\\论文产出\\202341054027-屈志飞-毕业论文.docx';
const TMP = path.join(process.env.TEMP, 'fish-docx-media');
fs.mkdirSync(TMP, { recursive: true });

const EDGE = 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe';

const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

// ---------- 图片 ----------
const media = [];
let imgSeq = 0;

function pngDims(buf) {
  return { w: buf.readUInt32BE(16), h: buf.readUInt32BE(20) };
}
function jpgDims(buf) {
  let i = 2;
  while (i < buf.length) {
    if (buf[i] !== 0xFF) { i++; continue; }
    const marker = buf[i + 1];
    if (marker >= 0xC0 && marker <= 0xC3) {
      return { h: buf.readUInt16BE(i + 5), w: buf.readUInt16BE(i + 7) };
    }
    const len = buf.readUInt16BE(i + 2);
    i += 2 + len;
  }
  throw new Error('无法解析 JPEG 尺寸');
}

function renderSvg(svgAbs) {
  const svg = fs.readFileSync(svgAbs, 'utf8');
  const m = svg.match(/<svg[^>]*width="(\d+)"[^>]*height="(\d+)"/);
  if (!m) throw new Error('无法读取 SVG 尺寸: ' + svgAbs);
  const w = parseInt(m[1], 10), h = parseInt(m[2], 10);
  const tag = 'svg' + (++imgSeq);
  const tmpSvg = path.join(TMP, tag + '.svg');
  const tmpPng = path.join(TMP, tag + '.png');
  fs.copyFileSync(svgAbs, tmpSvg);
  if (fs.existsSync(tmpPng)) fs.unlinkSync(tmpPng);
  spawnSync(EDGE, [
    '--headless=new', '--disable-gpu', '--hide-scrollbars',
    `--window-size=${w},${h}`, '--force-device-scale-factor=2',
    `--screenshot=${tmpPng}`,
    'file:///' + tmpSvg.replace(/\\/g, '/'),
  ], { timeout: 60000 });
  if (!fs.existsSync(tmpPng)) throw new Error('SVG 渲染失败: ' + svgAbs);
  return fs.readFileSync(tmpPng);
}

function addImage(relPath) {
  const abs = path.isAbsolute(relPath) ? relPath : path.join(ROOT, relPath);
  if (!fs.existsSync(abs)) throw new Error('图片不存在: ' + abs);
  let buf, ext;
  if (abs.toLowerCase().endsWith('.svg')) {
    buf = renderSvg(abs);
    ext = 'png';
  } else {
    buf = fs.readFileSync(abs);
    ext = abs.toLowerCase().endsWith('.png') ? 'png' : 'jpg';
  }
  const idx = media.length + 1;
  const name = `image${idx}.${ext}`;
  const rid = `rIdImg${idx}`;
  media.push({ name, buf, rid });
  const dim = ext === 'png' ? pngDims(buf) : jpgDims(buf);
  return { rid, w: dim.w, h: dim.h };
}

function fitEmu(wpx, hpx) {
  const EMU_PER_PX = 9525;
  let cx = wpx * EMU_PER_PX, cy = hpx * EMU_PER_PX;
  const maxW = 15 * 360000, maxH = 12 * 360000;
  const s = Math.min(1, maxW / cx, maxH / cy);
  return { cx: Math.round(cx * s), cy: Math.round(cy * s) };
}

// ---------- 基础 XML ----------
function run(text, opts = {}) {
  const { east = '宋体', ascii = 'Times New Roman', sz = 24, bold = false } = opts;
  const b = bold ? '<w:b/><w:bCs/>' : '';
  return `<w:r><w:rPr><w:rFonts w:ascii="${ascii}" w:hAnsi="${ascii}" w:eastAsia="${east}" w:cs="${ascii}"/>${b}<w:sz w:val="${sz}"/><w:szCs w:val="${sz}"/></w:rPr><w:t xml:space="preserve">${esc(text)}</w:t></w:r>`;
}
function brk() { return '<w:r><w:br/></w:r>'; }

function para(runsXml, o = {}) {
  const { style, jc, indFirst = null, indLeft = null, before = 0, after = 0, line = 360, lineRule = 'auto', pBdr = '', shd = '', pageBreakBefore = false, sectPr = null } = o;
  let pPr = '';
  if (style) pPr += `<w:pStyle w:val="${style}"/>`;
  if (pageBreakBefore) pPr += '<w:pageBreakBefore/>';
  if (pBdr) pPr += pBdr;
  if (shd) pPr += shd;
  pPr += `<w:spacing w:before="${before}" w:after="${after}" w:line="${line}" w:lineRule="${lineRule}"/>`;
  if (indFirst !== null || indLeft !== null) {
    let a = '';
    if (indFirst !== null) a += ` w:firstLine="${indFirst * 240}" w:firstLineChars="${indFirst * 100}"`;
    if (indLeft !== null) a += ` w:left="${indLeft}"`;
    pPr += `<w:ind${a}/>`;
  }
  if (jc) pPr += `<w:jc w:val="${jc}"/>`;
  if (sectPr) pPr += `<w:rPr><w:sz w:val="2"/></w:rPr>` + sectPr;
  return `<w:p><w:pPr>${pPr}</w:pPr>${runsXml}</w:p>`;
}

function headingPara(style, text) {
  const sz = style === 'Heading3' ? 24 : 28;
  return `<w:p><w:pPr><w:pStyle w:val="${style}"/></w:pPr><w:r><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="黑体"/><w:sz w:val="${sz}"/><w:szCs w:val="${sz}"/></w:rPr><w:t xml:space="preserve">${esc(text)}</w:t></w:r></w:p>`;
}

function imageXml(img, docPrId) {
  const { cx, cy } = fitEmu(img.w, img.h);
  return `<w:r><w:drawing><wp:inline distT="0" distB="0" distL="0" distR="0"><wp:extent cx="${cx}" cy="${cy}"/><wp:docPr id="${docPrId}" name="Picture ${docPrId}"/><wp:cNvGraphicFramePr><a:graphicFrameLocks noChangeAspect="1"/></wp:cNvGraphicFramePr><a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture"><pic:pic><pic:nvPicPr><pic:cNvPr id="${docPrId}" name="Picture ${docPrId}"/><pic:cNvPicPr/></pic:nvPicPr><pic:blipFill><a:blip r:embed="${img.rid}"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill><pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="${cx}" cy="${cy}"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr></pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r>`;
}

function tableXml(rows) {
  const nCols = Math.max(...rows.map(r => r.length));
  const colW = Math.floor(9000 / nCols);
  let x = '<w:tbl><w:tblPr><w:tblW w:w="0" w:type="auto"/><w:jc w:val="center"/><w:tblBorders>';
  for (const side of ['top', 'left', 'bottom', 'right', 'insideH', 'insideV']) {
    x += `<w:${side} w:val="single" w:sz="4" w:space="0" w:color="000000"/>`;
  }
  x += '</w:tblBorders></w:tblPr><w:tblGrid>' + Array(nCols).fill(`<w:gridCol w:w="${colW}"/>`).join('') + '</w:tblGrid>';
  for (let r = 0; r < rows.length; r++) {
    x += '<w:tr>';
    for (let c = 0; c < nCols; c++) {
      const cell = (rows[r][c] || '').replace(/`/g, '');
      x += `<w:tc><w:tcPr><w:tcW w:w="${colW}" w:type="dxa"/></w:tcPr>` +
        para(run(cell, { sz: 21, bold: r === 0 }), { indFirst: 0, jc: 'center', line: 288, before: 20, after: 20 }) +
        '</w:tc>';
    }
    x += '</w:tr>';
  }
  x += '</w:tbl>';
  return x;
}

function isTableSeparator(line) {
  return /^\s*\|[\s\-:|]+\|\s*$/.test(line);
}

let docPrSeq = 100;
function buildBlocks(lines) {
  const out = [];
  let i = 0;
  while (i < lines.length) {
    const raw = lines[i];
    const l = raw.trim();
    if (!l) { i++; continue; }
    if (/^---\s*$/.test(l)) { i++; continue; }

    if (/^```/.test(l)) {
      i++;
      const code = [];
      while (i < lines.length && !/^```/.test(lines[i].trim())) { code.push(lines[i]); i++; }
      i++;
      const pBdr = '<w:pBdr><w:top w:val="single" w:sz="4" w:space="2" w:color="808080"/><w:bottom w:val="single" w:sz="4" w:space="2" w:color="808080"/></w:pBdr>';
      const shd = '<w:shd w:val="clear" w:color="auto" w:fill="F2F2F2"/>';
      const runs = code.map(line => run(line.replace(/\t/g, '    '), { sz: 21, ascii: 'Consolas' })).join(brk());
      out.push(para(runs, { indFirst: 0, jc: 'left', line: 240, before: 60, after: 60, pBdr, shd }));
      continue;
    }

    const fig = l.match(/^\[\[(FIG|SVG):([\d.]+)\|([^|]+)\|([^\]]+)\]\]$/);
    if (fig) {
      const num = fig[2], cap = fig[3].trim(), rel = fig[4].trim();
      const img = addImage(rel);
      out.push(para(`<w:r><w:t></w:t></w:r>`, { indFirst: 0, jc: 'center', before: 120, after: 0 }));
      // 用图片替换占位段落
      const imgPara = `<w:p><w:pPr><w:spacing w:before="120" w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:jc w:val="center"/></w:pPr>${imageXml(img, ++docPrSeq)}</w:p>`;
      out.pop();
      out.push(imgPara);
      out.push(para(run(`图 ${num} ${cap}`, { sz: 24 }), { indFirst: 0, jc: 'center', before: 0, after: 120, line: 360 }));
      i++; continue;
    }

    if (/^\s*\|/.test(raw)) {
      const block = [];
      while (i < lines.length && /^\s*\|/.test(lines[i])) { block.push(lines[i]); i++; }
      const rows = [];
      for (const r of block) {
        if (isTableSeparator(r)) continue;
        const cells = r.trim().replace(/^\|/, '').replace(/\|$/, '').split('|').map(s => s.trim());
        rows.push(cells);
      }
      if (rows.length) {
        out.push(tableXml(rows));
        out.push(para('', { indFirst: 0, before: 0, after: 60, line: 240 }));
      }
      continue;
    }

    if (l.startsWith('### ')) { out.push(headingPara('Heading3', l.slice(4).trim())); i++; continue; }
    if (l.startsWith('## ')) { out.push(headingPara('Heading2', l.slice(3).trim())); i++; continue; }

    if (/^表\s*\d+\.\d+/.test(l)) {
      out.push(para(run(l, { sz: 24 }), { indFirst: 0, jc: 'center', before: 120, after: 60 }));
      i++; continue;
    }

    const txt = l.replace(/`/g, '');
    out.push(para(run(txt, { sz: 24 }), { indFirst: 2, jc: 'both', before: 0, after: 0, line: 360 }));
    i++;
  }
  return out;
}

// ---------- 前置部分（摘要 + 英文摘要 + 目录）----------
function buildFront() {
  const lines = fs.readFileSync(path.join(PAPER_DIR, 'ch00-摘要.md'), 'utf8').split(/\r?\n/);
  const out = [];
  for (const raw of lines) {
    const l = raw.trim();
    if (!l) continue;
    if (l === '# 中文摘要') continue;
    if (l === '# 英文摘要') continue;
    if (l.startsWith('题目：')) {
      out.push(para(run(l, { east: '黑体', sz: 32 }), { indFirst: 0, jc: 'center', before: 240, after: 240 }));
      continue;
    }
    if (l.startsWith('摘要')) {
      const m = l.match(/^摘要[　\s]*(.*)$/);
      out.push(para(run('摘要', { east: '黑体', sz: 28 }) + run('　' + (m ? m[1] : ''), { sz: 24 }), { indFirst: 0, jc: 'both', before: 0, after: 0 }));
      continue;
    }
    if (l.startsWith('关键词')) {
      const m = l.match(/^关键词[　\s]*(.*)$/);
      out.push(para(run('关键词', { east: '黑体', sz: 28 }) + run('　' + (m ? m[1] : ''), { sz: 24 }), { indFirst: 0, jc: 'left', before: 240, after: 0 }));
      continue;
    }
    if (l.startsWith('Title:')) {
      out.push(para(run(l, { east: 'Arial', ascii: 'Arial', sz: 28, bold: true }), { indFirst: 0, jc: 'center', before: 240, after: 240, pageBreakBefore: true }));
      continue;
    }
    if (l.startsWith('Abstract:')) {
      const rest = l.slice('Abstract:'.length);
      out.push(para(run('Abstract:', { east: 'Arial', ascii: 'Arial', sz: 21, bold: true }) + run(rest, { east: 'Arial', ascii: 'Arial', sz: 21 }), { indFirst: 0, jc: 'both', before: 120, after: 120 }));
      continue;
    }
    if (l.startsWith('Key words:')) {
      const rest = l.slice('Key words:'.length);
      out.push(para(run('Key words:', { east: 'Arial', ascii: 'Arial', sz: 21, bold: true }) + run(rest, { east: 'Arial', ascii: 'Arial', sz: 21 }), { indFirst: 0, jc: 'left', before: 120, after: 0 }));
      continue;
    }
    out.push(para(run(l, { sz: 24 }), { indFirst: 0, jc: 'both' }));
  }

  // 目录页
  out.push(para(run('目  录', { east: '黑体', sz: 28 }), { indFirst: 0, jc: 'center', before: 240, after: 240, pageBreakBefore: true }));
  out.push('<w:p><w:pPr><w:spacing w:before="0" w:after="0" w:line="360" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/></w:pPr><w:r><w:fldChar w:fldCharType="begin" w:dirty="true"/></w:r><w:r><w:instrText xml:space="preserve"> TOC \\o "1-2" \\h \\z \\u </w:instrText></w:r><w:r><w:fldChar w:fldCharType="separate"/></w:r><w:r><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="宋体"/><w:sz w:val="24"/></w:rPr><w:t>（在 Word 中按 Ctrl+A 后按 F9 更新域生成目录）</w:t></w:r><w:r><w:fldChar w:fldCharType="end"/></w:r></w:p>');
  return out;
}

function splitH1(md) {
  const lines = md.split(/\r?\n/);
  const segs = [];
  let cur = null;
  for (const line of lines) {
    if (/^#\s+/.test(line)) {
      if (cur) segs.push(cur);
      cur = { title: line.replace(/^#\s+/, '').trim(), lines: [] };
    } else if (cur) cur.lines.push(line);
  }
  if (cur) segs.push(cur);
  return segs;
}

// ---------- 组装 ----------
const frontBlocks = buildFront();
const chapterSegs = [];
for (const f of ['ch01-绪论.md', 'ch02-相关技术介绍.md', 'ch03-系统需求分析与设计.md', 'ch04-系统实现.md', 'ch05-系统测试.md', 'ch99-结论致谢参考文献.md']) {
  const segs = splitH1(fs.readFileSync(path.join(PAPER_DIR, f), 'utf8'));
  for (const s of segs) chapterSegs.push(s);
}

const sectionTitles = ['front', ...chapterSegs.map(s => s.title)];
const sectionCount = sectionTitles.length; // 1 + 8 = 9

function sectPrXml(idx, isFront, isFirstBody) {
  const hdr = `rIdH${idx}`, ftr = `rIdF${idx}`;
  let pg = '';
  if (isFront) pg = '<w:pgNumType w:fmt="upperRoman" w:start="1"/>';
  else if (isFirstBody) pg = '<w:pgNumType w:start="1"/>';
  return `<w:sectPr><w:headerReference w:type="default" r:id="${hdr}"/><w:footerReference w:type="default" r:id="${ftr}"/><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1418" w:right="1134" w:bottom="1134" w:left="1701" w:header="850" w:footer="992" w:gutter="0"/>${pg}</w:sectPr>`;
}

const bodyParts = [];
// 前置节
bodyParts.push(...frontBlocks);
bodyParts.push(`<w:p><w:pPr><w:spacing w:before="0" w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:rPr><w:sz w:val="2"/></w:rPr>${sectPrXml(1, true, false)}</w:pPr></w:p>`);

for (let k = 0; k < chapterSegs.length; k++) {
  const seg = chapterSegs[k];
  bodyParts.push(headingPara('Heading1', seg.title));
  bodyParts.push(...buildBlocks(seg.lines));
  const idx = k + 2;
  if (k < chapterSegs.length - 1) {
    bodyParts.push(`<w:p><w:pPr><w:spacing w:before="0" w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:rPr><w:sz w:val="2"/></w:rPr>${sectPrXml(idx, false, k === 0)}</w:pPr></w:p>`);
  }
}
const lastSectPr = sectPrXml(sectionCount, false, false);

const documentXml = `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">
<w:body>${bodyParts.join('')}${lastSectPr}</w:body>
</w:document>`;

// ---------- styles / settings / header / footer ----------
const stylesXml = `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:docDefaults>
<w:rPrDefault><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="宋体" w:cs="Times New Roman"/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr></w:rPrDefault>
<w:pPrDefault><w:pPr><w:spacing w:line="360" w:lineRule="auto"/><w:jc w:val="both"/></w:pPr></w:pPrDefault>
</w:docDefaults>
<w:style w:type="paragraph" w:default="1" w:styleId="Normal"><w:name w:val="Normal"/><w:qFormat/><w:pPr><w:spacing w:line="360" w:lineRule="auto"/><w:ind w:firstLine="480" w:firstLineChars="200"/><w:jc w:val="both"/></w:pPr><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="宋体"/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Heading1"><w:name w:val="heading 1"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:keepNext/><w:spacing w:before="240" w:after="240" w:line="360" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:jc w:val="center"/><w:outlineLvl w:val="0"/></w:pPr><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="黑体"/><w:sz w:val="28"/><w:szCs w:val="28"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Heading2"><w:name w:val="heading 2"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:keepNext/><w:spacing w:before="240" w:after="120" w:line="360" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:jc w:val="left"/><w:outlineLvl w:val="1"/></w:pPr><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="黑体"/><w:sz w:val="28"/><w:szCs w:val="28"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Heading3"><w:name w:val="heading 3"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:keepNext/><w:spacing w:before="120" w:after="60" w:line="360" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:jc w:val="left"/><w:outlineLvl w:val="2"/></w:pPr><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="黑体"/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr></w:style>
</w:styles>`;

const settingsXml = `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:settings xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:zoom w:percent="100"/><w:updateFields w:val="true"/><w:compat><w:compatSetting w:name="compatibilityMode" w:uri="http://schemas.microsoft.com/office/word" w:val="15"/></w:compat></w:settings>`;

function headerXml(text) {
  return `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:hdr xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><w:p><w:pPr><w:spacing w:before="0" w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:jc w:val="center"/></w:pPr><w:r><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="宋体"/><w:sz w:val="21"/><w:szCs w:val="21"/></w:rPr><w:t xml:space="preserve">${esc(text)}</w:t></w:r></w:p></w:hdr>`;
}
function footerXml(roman) {
  const instr = roman ? ' PAGE \\* ROMAN ' : ' PAGE ';
  const seed = roman ? 'I' : '1';
  return `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:ftr xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><w:p><w:pPr><w:spacing w:before="0" w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:firstLine="0" w:firstLineChars="0"/><w:jc w:val="center"/></w:pPr><w:fldSimple w:instr="${instr}"><w:r><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="宋体"/><w:sz w:val="21"/><w:szCs w:val="21"/></w:rPr><w:t>${seed}</w:t></w:r></w:fldSimple></w:p></w:ftr>`;
}

const FRONT_HEADER = '集美大学诚毅学院毕业设计　学生姓名：屈志飞　题目：基于 Spring Cloud 的快递物流综合运营管理系统的设计与实现';
const headerTexts = [FRONT_HEADER, ...chapterSegs.map(s => s.title)];

const parts = new Map();
parts.set('[Content_Types].xml', `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Default Extension="png" ContentType="image/png"/><Default Extension="jpg" ContentType="image/jpeg"/><Default Extension="jpeg" ContentType="image/jpeg"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/><Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/><Override PartName="/word/settings.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.settings+xml"/>${headerTexts.map((_, i) => `<Override PartName="/word/header${i + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.header+xml"/>`).join('')}${headerTexts.map((_, i) => `<Override PartName="/word/footer${i + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.footer+xml"/>`).join('')}</Types>`);

parts.set('_rels/.rels', `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>`);

parts.set('word/document.xml', documentXml);
parts.set('word/styles.xml', stylesXml);
parts.set('word/settings.xml', settingsXml);

for (let i = 0; i < headerTexts.length; i++) {
  parts.set(`word/header${i + 1}.xml`, headerXml(headerTexts[i]));
  parts.set(`word/footer${i + 1}.xml`, footerXml(i === 0));
}
for (const m of media) parts.set('word/media/' + m.name, m.buf);

const rels = [];
rels.push('<Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>');
rels.push('<Relationship Id="rIdSettings" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/settings" Target="settings.xml"/>');
for (let i = 0; i < headerTexts.length; i++) {
  rels.push(`<Relationship Id="rIdH${i + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/header" Target="header${i + 1}.xml"/>`);
  rels.push(`<Relationship Id="rIdF${i + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/footer" Target="footer${i + 1}.xml"/>`);
}
for (const m of media) {
  rels.push(`<Relationship Id="${m.rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/${m.name}"/>`);
}
parts.set('word/_rels/document.xml.rels', `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">${rels.join('')}</Relationships>`);

// ---------- zip（无压缩 store）----------
const crcTable = (() => {
  const t = new Uint32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) c = (c & 1) ? (0xEDB88320 ^ (c >>> 1)) : (c >>> 1);
    t[n] = c >>> 0;
  }
  return t;
})();
function crc32(buf) {
  let c = 0xFFFFFFFF;
  for (let i = 0; i < buf.length; i++) c = crcTable[(c ^ buf[i]) & 0xFF] ^ (c >>> 8);
  return (c ^ 0xFFFFFFFF) >>> 0;
}

const chunks = [];
const central = [];
let offset = 0;
const dosTime = 0x6000; // placeholder valid time
const dosDate = 0x5A10; // placeholder valid date
for (const [name, content] of parts.entries()) {
  const nameBuf = Buffer.from(name, 'utf8');
  const data = Buffer.isBuffer(content) ? content : Buffer.from(content, 'utf8');
  const crc = crc32(data);
  const local = Buffer.alloc(30);
  local.writeUInt32LE(0x04034b50, 0);
  local.writeUInt16LE(20, 4);
  local.writeUInt16LE(0x0800, 6);
  local.writeUInt16LE(0, 8);
  local.writeUInt16LE(dosTime, 10);
  local.writeUInt16LE(dosDate, 12);
  local.writeUInt32LE(crc, 14);
  local.writeUInt32LE(data.length, 18);
  local.writeUInt32LE(data.length, 22);
  local.writeUInt16LE(nameBuf.length, 26);
  local.writeUInt16LE(0, 28);
  chunks.push(local, nameBuf, data);

  const cen = Buffer.alloc(46);
  cen.writeUInt32LE(0x02014b50, 0);
  cen.writeUInt16LE(20, 4);
  cen.writeUInt16LE(20, 6);
  cen.writeUInt16LE(0x0800, 8);
  cen.writeUInt16LE(0, 10);
  cen.writeUInt16LE(dosTime, 12);
  cen.writeUInt16LE(dosDate, 14);
  cen.writeUInt32LE(crc, 16);
  cen.writeUInt32LE(data.length, 20);
  cen.writeUInt32LE(data.length, 24);
  cen.writeUInt16LE(nameBuf.length, 28);
  cen.writeUInt16LE(0, 30);
  cen.writeUInt16LE(0, 32);
  cen.writeUInt16LE(0, 34);
  cen.writeUInt16LE(0, 36);
  cen.writeUInt32LE(0, 38);
  cen.writeUInt32LE(offset, 42);
  central.push(cen, nameBuf);
  offset += 30 + nameBuf.length + data.length;
}
const centralSize = central.reduce((s, b) => s + b.length, 0);
const eocd = Buffer.alloc(22);
eocd.writeUInt32LE(0x06054b50, 0);
eocd.writeUInt16LE(0, 4);
eocd.writeUInt16LE(0, 6);
eocd.writeUInt16LE(parts.size, 8);
eocd.writeUInt16LE(parts.size, 10);
eocd.writeUInt32LE(centralSize, 12);
eocd.writeUInt32LE(offset, 16);
eocd.writeUInt16LE(0, 20);

fs.mkdirSync(path.dirname(OUT), { recursive: true });
fs.writeFileSync(OUT, Buffer.concat([...chunks, ...central, eocd]));

console.log(`生成完成: ${OUT}`);
console.log(`节数=${sectionCount}, 图片=${media.length}, 文件大小=${(fs.statSync(OUT).size / 1024).toFixed(1)} KB`);

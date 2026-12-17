// 按 .ai/草稿/开题报告草稿.md 生成开题报告 docx（OOXML，不依赖 Word）
import fs from 'node:fs';
import path from 'node:path';

const ROOT = 'D:\\Program\\program\\fish';
const SRC = path.join(ROOT, '.ai', '草稿', '开题报告草稿.md');
const OUT = process.argv[2] || 'C:\\Users\\Lenovo\\Desktop\\毕设与课程\\1-开题报告-202341054027-屈志飞.docx';

const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

function run(text, opts = {}) {
  const { east = '宋体', ascii = 'Times New Roman', sz = 24, bold = false } = opts;
  const b = bold ? '<w:b/><w:bCs/>' : '';
  return `<w:r><w:rPr><w:rFonts w:ascii="${ascii}" w:hAnsi="${ascii}" w:eastAsia="${east}" w:cs="${ascii}"/>${b}<w:sz w:val="${sz}"/><w:szCs w:val="${sz}"/></w:rPr><w:t xml:space="preserve">${esc(text)}</w:t></w:r>`;
}
function para(runsXml, o = {}) {
  const { jc = 'both', indFirst = 2, before = 0, after = 0, line = 360, lineRule = 'auto' } = o;
  let pPr = `<w:spacing w:before="${before}" w:after="${after}" w:line="${line}" w:lineRule="${lineRule}"/>`;
  pPr += `<w:ind w:firstLine="${indFirst * 240}" w:firstLineChars="${indFirst * 100}"/>`;
  pPr += `<w:jc w:val="${jc}"/>`;
  return `<w:p><w:pPr>${pPr}</w:pPr>${runsXml}</w:p>`;
}

function tableXml(rows, widths) {
  let x = '<w:tbl><w:tblPr><w:tblW w:w="0" w:type="auto"/><w:jc w:val="center"/><w:tblBorders>';
  for (const side of ['top', 'left', 'bottom', 'right', 'insideH', 'insideV']) {
    x += `<w:${side} w:val="single" w:sz="4" w:space="0" w:color="000000"/>`;
  }
  x += '</w:tblBorders></w:tblPr><w:tblGrid>' + widths.map(w => `<w:gridCol w:w="${w}"/>`).join('') + '</w:tblGrid>';
  for (const row of rows) {
    x += '<w:tr>';
    for (let c = 0; c < widths.length; c++) {
      const cell = row[c] || '';
      x += `<w:tc><w:tcPr><w:tcW w:w="${widths[c]}" w:type="dxa"/></w:tcPr>` +
        para(run(cell, { sz: 24, bold: c === 0 && widths.length === 2 }), { indFirst: 0, jc: 'center', line: 300, before: 40, after: 40 }) +
        '</w:tc>';
    }
    x += '</w:tr>';
  }
  x += '</w:tbl>';
  return x;
}

const md = fs.readFileSync(SRC, 'utf8');
const lines = md.split(/\r?\n/);
let title = '';
const meta = {};
for (const raw of lines) {
  const l = raw.trim();
  if (l.startsWith('标题：')) { title = l.slice(3).trim(); continue; }
  if (/^##\s+SEC/.test(l)) break;
  const m = l.match(/^([^=]+?)\s*=\s*(.*)$/);
  if (m) {
    const k = m[1].trim();
    if (['班级', '日期', '姓名', '学号', '指导教师'].includes(k)) meta[k] = m[2].trim();
  }
}

const secs = {};
let cur = null;
for (const l of lines) {
  const m = l.match(/^##\s+(SEC\d+)\s*$/);
  if (m) { cur = m[1]; secs[cur] = []; continue; }
  if (cur) secs[cur].push(l);
}

function cleanArr(a) {
  let s = 0, e = a.length - 1;
  while (s <= e && !a[s].trim()) s++;
  while (e >= s && !a[e].trim()) e--;
  return a.slice(s, e + 1);
}

const body = [];
body.push(para(run('集美大学诚毅学院毕业设计（论文）开题报告', { east: '黑体', sz: 36 }), { jc: 'center', indFirst: 0, before: 120, after: 240 }));

const infoRows = [
  ['题目', title],
  ['姓名', meta['姓名'] || ''],
  ['学号', meta['学号'] || ''],
  ['班级', meta['班级'] || ''],
  ['指导教师', meta['指导教师'] || ''],
  ['日期', meta['日期'] || ''],
];
body.push(tableXml(infoRows, [1800, 7200]));
body.push(para(run('', { sz: 24 }), { indFirst: 0, line: 240 }));

for (const sec of ['SEC1', 'SEC2', 'SEC3', 'SEC4']) {
  const arr = cleanArr(secs[sec] || []);
  let first = true;
  for (const raw of arr) {
    const t = raw.trim();
    if (!t) continue;
    if (first) {
      body.push(para(run(t, { sz: 24, bold: true }), { indFirst: 0, jc: 'left', before: 80, after: 40 }));
      first = false;
    } else {
      body.push(para(run(t, { sz: 24 }), { indFirst: 2, jc: 'both' }));
    }
  }
}

// SEC5 指导教师意见
const sec5 = cleanArr(secs['SEC5'] || []);
const sec5Head = sec5.length ? sec5[0].trim() : '5.指导教师的意见及建议（含是否同意开题）：';
body.push(para(run(sec5Head, { sz: 24, bold: true }), { indFirst: 0, jc: 'left', before: 80, after: 40 }));
for (let k = 0; k < 5; k++) body.push(para(run('', { sz: 24 }), { indFirst: 0, after: 120, line: 360 }));
for (const raw of sec5.slice(1)) {
  const t = raw.trim();
  if (!t) continue;
  body.push(para(run(t, { sz: 24 }), { indFirst: 0, jc: 'right' }));
}

const sectPr = '<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1418" w:right="1134" w:bottom="1134" w:left="1701" w:header="850" w:footer="992" w:gutter="0"/></w:sectPr>';

const documentXml = `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>${body.join('')}${sectPr}</w:body></w:document>`;

const stylesXml = `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:docDefaults><w:rPrDefault><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="宋体"/><w:sz w:val="24"/></w:rPr></w:rPrDefault><w:pPrDefault><w:pPr><w:spacing w:line="360" w:lineRule="auto"/></w:pPr></w:pPrDefault></w:docDefaults>
<w:style w:type="paragraph" w:default="1" w:styleId="Normal"><w:name w:val="Normal"/><w:qFormat/><w:pPr><w:spacing w:line="360" w:lineRule="auto"/><w:ind w:firstLine="480" w:firstLineChars="200"/></w:pPr><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:eastAsia="宋体"/><w:sz w:val="24"/></w:rPr></w:style>
</w:styles>`;

const settingsXml = `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:settings xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:zoom w:percent="100"/></w:settings>`;

const parts = new Map();
parts.set('[Content_Types].xml', `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/><Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/><Override PartName="/word/settings.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.settings+xml"/></Types>`);
parts.set('_rels/.rels', `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>`);
parts.set('word/document.xml', documentXml);
parts.set('word/styles.xml', stylesXml);
parts.set('word/settings.xml', settingsXml);
parts.set('word/_rels/document.xml.rels', `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/settings" Target="settings.xml"/></Relationships>`);

// zip resolve
const crcTable = (() => {
  const t = new Uint32Array(256);
  for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = (c & 1) ? (0xEDB88320 ^ (c >>> 1)) : (c >>> 1); t[n] = c >>> 0; }
  return t;
})();
function crc32(buf) { let c = 0xFFFFFFFF; for (let k = 0; k < buf.length; k++) c = crcTable[(c ^ buf[k]) & 0xFF] ^ (c >>> 8); return (c ^ 0xFFFFFFFF) >>> 0; }
const chunks = [], central = [];
let offset = 0;
for (const [name, content] of parts.entries()) {
  const nb = Buffer.from(name, 'utf8');
  const data = Buffer.isBuffer(content) ? content : Buffer.from(content, 'utf8');
  const crc = crc32(data);
  const local = Buffer.alloc(30);
  local.writeUInt32LE(0x04034b50, 0); local.writeUInt16LE(20, 4); local.writeUInt16LE(0x0800, 6); local.writeUInt16LE(0, 8);
  local.writeUInt16LE(0x6000, 10); local.writeUInt16LE(0x5A10, 12); local.writeUInt32LE(crc, 14);
  local.writeUInt32LE(data.length, 18); local.writeUInt32LE(data.length, 22); local.writeUInt16LE(nb.length, 26); local.writeUInt16LE(0, 28);
  chunks.push(local, nb, data);
  const cen = Buffer.alloc(46);
  cen.writeUInt32LE(0x02014b50, 0); cen.writeUInt16LE(20, 4); cen.writeUInt16LE(20, 6); cen.writeUInt16LE(0x0800, 8);
  cen.writeUInt16LE(0, 10); cen.writeUInt16LE(0x6000, 12); cen.writeUInt16LE(0x5A10, 14); cen.writeUInt32LE(crc, 16);
  cen.writeUInt32LE(data.length, 20); cen.writeUInt32LE(data.length, 24); cen.writeUInt16LE(nb.length, 28);
  cen.writeUInt16LE(0, 30); cen.writeUInt16LE(0, 32); cen.writeUInt16LE(0, 34); cen.writeUInt16LE(0, 36); cen.writeUInt32LE(0, 38); cen.writeUInt32LE(offset, 42);
  central.push(cen, nb);
  offset += 30 + nb.length + data.length;
}
const centralSize = central.reduce((s, b) => s + b.length, 0);
const eocd = Buffer.alloc(22);
eocd.writeUInt32LE(0x06054b50, 0); eocd.writeUInt16LE(0, 4); eocd.writeUInt16LE(0, 6); eocd.writeUInt16LE(parts.size, 8);
eocd.writeUInt16LE(parts.size, 10); eocd.writeUInt32LE(centralSize, 12); eocd.writeUInt32LE(offset, 16); eocd.writeUInt16LE(0, 20);

fs.mkdirSync(path.dirname(OUT), { recursive: true });
fs.writeFileSync(OUT, Buffer.concat([...chunks, ...central, eocd]));
console.log('生成完成: ' + OUT + ' (' + (fs.statSync(OUT).size / 1024).toFixed(1) + ' KB)');
console.log('标题=' + title + ' 指导教师=' + meta['指导教师']);

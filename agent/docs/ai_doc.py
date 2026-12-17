#!/usr/bin/env python3
"""结构化文档库。

DB 是工作真源，dump 是 git 可见层，backup 是灾备快照。
只用标准库：sqlite3 / argparse / json / pathlib。

常用：
  python agent/docs/ai_doc.py new  --kind decision --title "标题"
  python agent/docs/ai_doc.py get  D-001 [--format md|json|text] [--section 背景]
  python agent/docs/ai_doc.py search 关键词 [--kind decision] [--status 生效]
  python agent/docs/ai_doc.py check              # 结构校验，默认不执行 verify
  python agent/docs/ai_doc.py check --verify     # 同时执行 verify 命令
  python agent/docs/ai_doc.py --read-only check  # 只读：不建库、不写库、不执行 verify
  python agent/docs/ai_doc.py dump
"""
from __future__ import annotations

import argparse
import json
import os
import re
import shlex
import shutil
import sqlite3
import subprocess
import sys
import tempfile
from collections import defaultdict
from datetime import date, datetime, timedelta
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DOCS = ROOT / "agent" / "docs"
DB = DOCS / "docs.db"
DUMP = DOCS / "docs.dump.sql"
BACKUP_DIR = DOCS / "backup"

PREFIX = {"decision": "D", "todo": "T", "spec": "S",
          "manual": "M", "draft": "R", "archive": "A"}
KIND_BY_PREFIX = {v: k for k, v in PREFIX.items()}
STATUS = ["生效", "待办", "搁置", "已废弃", "已删除"]
REQUIRED = {
    "decision": ["背景", "决策"],
    "todo": ["目标", "验收"],
    "spec": ["条目"],
    "manual": ["步骤"],
    "draft": [],
    "archive": [],
}
PLACEHOLDER = "（待补充）"

DDL = """
CREATE TABLE IF NOT EXISTS doc (
  id TEXT PRIMARY KEY,
  kind TEXT NOT NULL CHECK(kind IN ('decision','todo','spec','manual','draft','archive')),
  title TEXT NOT NULL,
  status TEXT NOT NULL CHECK(status IN ('生效','待办','搁置','已废弃','已删除')),
  seq INTEGER,
  created TEXT NOT NULL,
  updated TEXT NOT NULL,
  supersedes TEXT,
  deleted_at TEXT,
  anchor TEXT,
  verify TEXT
);
CREATE TABLE IF NOT EXISTS section (
  doc_id TEXT NOT NULL, seq INTEGER NOT NULL, kind TEXT NOT NULL,
  heading TEXT, body TEXT NOT NULL, PRIMARY KEY(doc_id, seq)
);
CREATE TABLE IF NOT EXISTS link (
  from_id TEXT NOT NULL, to_id TEXT NOT NULL,
  rel TEXT NOT NULL CHECK(rel IN ('cites','supersedes','blocks','part_of','implements')),
  PRIMARY KEY(from_id, to_id, rel)
);
CREATE TABLE IF NOT EXISTS rev (
  doc_id TEXT NOT NULL, rev INTEGER NOT NULL, ts TEXT NOT NULL,
  op TEXT NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(doc_id, rev)
);
CREATE TABLE IF NOT EXISTS check_result (
  run_at TEXT NOT NULL, rule TEXT NOT NULL, target TEXT,
  ok INTEGER NOT NULL, detail TEXT
);
"""

TABLES = ["doc", "section", "link", "rev"]   # check_result 是运行telemetry，不进 dump
RO_CMDS = {"search", "get", "list", "graph", "check"}   # --read-only 允许的子命令
COLUMNS = {
    "doc": ["id", "kind", "title", "status", "seq", "created", "updated", "supersedes",
            "deleted_at", "anchor", "verify"],
    "section": ["doc_id", "seq", "kind", "heading", "body"],
    "link": ["from_id", "to_id", "rel"],
    "rev": ["doc_id", "rev", "ts", "op", "payload"],
    "check_result": ["run_at", "rule", "target", "ok", "detail"],
}


# ------------------------------------------------------------------ 基础

def today() -> str:
    return date.today().isoformat()


def is_date(value) -> bool:
    try:
        datetime.strptime(str(value), "%Y-%m-%d")
        return True
    except Exception:
        return False


def connect(read_only: bool = False) -> sqlite3.Connection:
    """read_only=True 时用 SQLite 的 mode=ro 打开：不建目录、不建库、不写 DDL。"""
    if read_only:
        conn = sqlite3.connect("%s?mode=ro" % DB.as_uri(), uri=True)
        conn.row_factory = sqlite3.Row
        return conn
    DOCS.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(DB)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA journal_mode=WAL")
    conn.executescript(DDL)
    migrate(conn)
    return conn


def open_conn(args) -> sqlite3.Connection:
    return connect(bool(getattr(args, "read_only", False)))


def migrate(conn) -> None:
    """老库补列：不重建，不丢数据。"""
    cols = {r[1] for r in conn.execute("PRAGMA table_info(doc)")}
    for name in ("anchor", "verify"):
        if name not in cols:
            conn.execute("ALTER TABLE doc ADD COLUMN %s TEXT" % name)
    conn.commit()


def rows(conn, sql, args=()) -> list:
    return [dict(r) for r in conn.execute(sql, args).fetchall()]


def one(conn, sql, args=()):
    r = conn.execute(sql, args).fetchone()
    return dict(r) if r else None


def add_rev(conn, doc_id: str, op: str, payload: dict) -> None:
    n = conn.execute("SELECT COALESCE(MAX(rev),0)+1 FROM rev WHERE doc_id=?",
                     (doc_id,)).fetchone()[0]
    conn.execute("INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES(?,?,?,?,?)",
                 (doc_id, n, datetime.now().isoformat(timespec="seconds"), op,
                  json.dumps(payload, ensure_ascii=False)))


def sql_lit(value) -> str:
    if value is None:
        return "NULL"
    if isinstance(value, (int, float)):
        return str(value)
    return "'" + str(value).replace("'", "''") + "'"


def dump_body(conn) -> list:
    """生成确定性的 dump 正文（不含时间戳头），供写出与一致性校验共用。"""
    lines = ["PRAGMA foreign_keys=OFF;", "BEGIN TRANSACTION;"]
    for t in TABLES:
        lines.append("DROP TABLE IF EXISTS %s;" % t)
    lines.extend(DDL.strip().splitlines())
    orders = {"doc": "id", "section": "doc_id,seq", "link": "from_id,to_id,rel",
              "rev": "doc_id,rev"}
    for t in TABLES:
        cols = COLUMNS[t]
        sql = "SELECT %s FROM %s ORDER BY %s" % (",".join(cols), t, orders[t])
        for r in conn.execute(sql).fetchall():
            vals = ",".join(sql_lit(r[i]) for i in range(len(cols)))
            lines.append("INSERT INTO %s(%s) VALUES(%s);" % (t, ",".join(cols), vals))
    lines.append("COMMIT;")
    return lines


def write_text_lf(path: Path, text: str) -> None:
    """统一以 LF 写出文本（Windows 下也不产生 CRLF），保证跨平台产物一致。"""
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as fh:
        fh.write(text)


def dump_db(conn, path: Path = None) -> Path:
    path = Path(path) if path else DUMP
    lines = ["-- agent docs dump (%s)" % datetime.now().isoformat(timespec="seconds")]
    lines.extend(dump_body(conn))
    write_text_lf(path, "\n".join(lines) + "\n")
    return path


def normalize_id(doc_id: str) -> str:
    return (doc_id or "").strip().upper()


# ------------------------------------------------------------------ 渲染

def render_md(doc: dict, sections: list, links: list) -> str:
    out = ["# %s %s" % (doc["id"], doc["title"]), ""]
    out.append("- 状态：%s" % doc["status"])
    out.append("- 创建：%s" % doc["created"])
    out.append("- 更新：%s" % doc["updated"])
    if doc.get("supersedes"):
        out.append("- 替代：%s" % doc["supersedes"])
    if doc.get("anchor"):
        out.append("- 锚点：%s" % doc["anchor"])
    if doc.get("verify"):
        out.append("- 校验：`%s`" % doc["verify"])
    if links:
        related = ", ".join("%s(%s)" % (l["to_id"], l["rel"]) for l in links)
        out.append("- 相关：%s" % related)
    for s in sections:
        out.append("")
        out.append("## %s" % (s.get("heading") or s["kind"]))
        out.append(s["body"])
    return "\n".join(out) + "\n"


def load_doc(conn, doc_id: str):
    doc = one(conn, "SELECT * FROM doc WHERE id=?", (normalize_id(doc_id),))
    if not doc:
        return None, [], []
    sections = rows(conn, "SELECT * FROM section WHERE doc_id=? ORDER BY seq", (doc["id"],))
    links = rows(conn, "SELECT * FROM link WHERE from_id=? ORDER BY rel,to_id", (doc["id"],))
    return doc, sections, links


# ------------------------------------------------------------------ 子命令

def cmd_new(args) -> int:
    conn = connect()
    kind = args.kind
    prefix = PREFIX[kind]
    seq = conn.execute("SELECT COALESCE(MAX(seq),0)+1 FROM doc WHERE id LIKE ?",
                       (prefix + "-%",)).fetchone()[0]
    doc_id = "%s-%03d" % (prefix, seq)
    d = today()
    status = "待办" if kind == "todo" else "生效"
    conn.execute(
        "INSERT INTO doc(id,kind,title,status,seq,created,updated) VALUES(?,?,?,?,?,?,?)",
        (doc_id, kind, args.title, status, seq, d, d))
    for i, name in enumerate(REQUIRED[kind], start=1):
        conn.execute("INSERT INTO section(doc_id,seq,kind,heading,body) VALUES(?,?,?,?,?)",
                     (doc_id, i, name, name, PLACEHOLDER))
    add_rev(conn, doc_id, "create", {"title": args.title, "kind": kind})
    if args.anchor or args.verify:
        conn.execute("UPDATE doc SET anchor=?, verify=? WHERE id=?",
                     (args.anchor, args.verify, doc_id))
    conn.commit()
    if not args.no_dump:
        dump_db(conn)
    conn.close()
    print(doc_id)
    return 0


def cmd_get(args) -> int:
    conn = open_conn(args)
    doc, sections, links = load_doc(conn, args.id)
    if not doc:
        conn.close()
        print(json.dumps({"ok": False, "rule": "R-GET", "target": args.id,
                          "hint": "编号不存在"}, ensure_ascii=False))
        return 2
    if args.section:
        sections = [s for s in sections if (s.get("heading") or s["kind"]) == args.section]
    if args.format == "json":
        print(json.dumps({"doc": doc, "sections": sections, "links": links},
                         ensure_ascii=False, indent=2))
    elif args.format == "text":
        for s in sections:
            print(s["body"])
    else:
        print(render_md(doc, sections, links))
    conn.close()
    return 0


def _edit_in_editor(text: str) -> str:
    editor = os.environ.get("EDITOR") or os.environ.get("VISUAL")
    if not editor:
        editor = "notepad" if os.name == "nt" else "vi"
    with tempfile.NamedTemporaryFile("w+", suffix=".md", delete=False,
                                     encoding="utf-8") as fh:
        fh.write(text)
        path = fh.name
    try:
        subprocess.call(shlex.split(editor) + [path])
        return Path(path).read_text(encoding="utf-8")
    finally:
        try:
            os.unlink(path)
        except OSError:
            pass


def cmd_edit(args) -> int:
    conn = connect()
    doc, sections, _ = load_doc(conn, args.id)
    if not doc:
        conn.close()
        print("编号不存在: %s" % args.id, file=sys.stderr)
        return 2
    after = getattr(args, "after", None)
    before = getattr(args, "before", None)
    if after and before:
        conn.close()
        print("--after 与 --before 只能二选一", file=sys.stderr)
        return 2
    target = [s for s in sections if (s.get("heading") or s["kind"]) == args.section]
    if not target:
        anchor_name = after or before
        if anchor_name:
            anchor = [s for s in sections
                      if (s.get("heading") or s["kind"]) == anchor_name]
            if not anchor:
                conn.close()
                print("锚点章节不存在: %s" % anchor_name, file=sys.stderr)
                return 2
            anchor_seq = anchor[0]["seq"]
            if after:
                insert_seq, shift_from = anchor_seq + 1, anchor_seq + 1
            else:
                insert_seq, shift_from = anchor_seq, anchor_seq
            # 两段式重排：先整体后移 1000，再回移 999，避免 (doc_id, seq) 主键冲突
            conn.execute("UPDATE section SET seq = seq + 1000 WHERE doc_id=? AND seq >= ?",
                         (doc["id"], shift_from))
            conn.execute("UPDATE section SET seq = seq - 999 WHERE doc_id=? AND seq >= ?",
                         (doc["id"], shift_from + 1000))
        else:
            insert_seq = (sections[-1]["seq"] + 1) if sections else 1
        conn.execute("INSERT INTO section(doc_id,seq,kind,heading,body) VALUES(?,?,?,?,?)",
                     (doc["id"], insert_seq, args.section, args.section, PLACEHOLDER))
        body = PLACEHOLDER
    else:
        body = target[0]["body"]
    if args.text is not None:                 # 非交互写入：agent 没有编辑器
        new_body = args.text.strip()
    elif args.from_file:
        new_body = Path(args.from_file).read_text(encoding="utf-8").strip()
    else:
        new_body = _edit_in_editor(body).strip()
    if new_body and new_body != body:
        conn.execute("UPDATE section SET body=? WHERE doc_id=? AND kind=?",
                     (new_body, doc["id"], args.section))
        conn.execute("UPDATE doc SET updated=? WHERE id=?", (today(), doc["id"]))
        add_rev(conn, doc["id"], "update", {"section": args.section, "body": new_body})
        conn.commit()
        if not args.no_dump:
            dump_db(conn)
        print("已更新 %s / %s" % (doc["id"], args.section))
    else:
        print("未变更")
    conn.close()
    return 0


def cmd_set(args) -> int:
    conn = connect()
    doc, _, _ = load_doc(conn, args.id)
    if not doc:
        conn.close()
        print("编号不存在: %s" % args.id, file=sys.stderr)
        return 2
    sets, vals, changes = [], [], {}
    if args.status:
        if args.status not in STATUS:
            conn.close()
            print("非法状态: %s（可选：%s）" % (args.status, "/".join(STATUS)), file=sys.stderr)
            return 2
        sets.append("status=?")
        vals.append(args.status)
        changes["status"] = args.status
    if args.supersedes:
        sets.append("supersedes=?")
        vals.append(normalize_id(args.supersedes))
        changes["supersedes"] = normalize_id(args.supersedes)
    if args.title:
        sets.append("title=?")
        vals.append(args.title)
        changes["title"] = args.title
    if args.anchor is not None:
        sets.append("anchor=?")
        vals.append(args.anchor)
        changes["anchor"] = args.anchor
    if args.verify is not None:
        sets.append("verify=?")
        vals.append(args.verify)
        changes["verify"] = args.verify
    if not sets:
        conn.close()
        print("没有要修改的字段", file=sys.stderr)
        return 2
    sets.append("updated=?")
    vals.append(today())
    vals.append(doc["id"])
    conn.execute("UPDATE doc SET %s WHERE id=?" % ",".join(sets), vals)
    add_rev(conn, doc["id"], "status", changes)
    conn.commit()
    if not args.no_dump:
        dump_db(conn)
    conn.close()
    print(json.dumps({"ok": True, "id": doc["id"], "changes": changes}, ensure_ascii=False))
    return 0


def cmd_link(args) -> int:
    conn = connect()
    src, dst = normalize_id(args.src), normalize_id(args.dst)
    for doc_id in (src, dst):
        if not one(conn, "SELECT id FROM doc WHERE id=?", (doc_id,)):
            conn.close()
            print("编号不存在: %s" % doc_id, file=sys.stderr)
            return 2
    conn.execute("INSERT OR IGNORE INTO link(from_id,to_id,rel) VALUES(?,?,?)",
                 (src, dst, args.rel))
    add_rev(conn, src, "link", {"to": dst, "rel": args.rel})
    conn.commit()
    if not args.no_dump:
        dump_db(conn)
    conn.close()
    print("%s -%s-> %s" % (src, args.rel, dst))
    return 0


def cmd_search(args) -> int:
    conn = open_conn(args)
    like = "%" + args.query + "%"
    sql = ("SELECT d.id,d.kind,d.title,d.status FROM doc d "
           "WHERE (d.title LIKE ? OR EXISTS(SELECT 1 FROM section s "
           "WHERE s.doc_id=d.id AND s.body LIKE ?))")
    params = [like, like]
    if args.kind:
        sql += " AND d.kind=?"
        params.append(args.kind)
    if args.status:
        sql += " AND d.status=?"
        params.append(args.status)
    sql += " ORDER BY d.id LIMIT ?"
    params.append(args.limit)
    found = rows(conn, sql, params)
    hits = []
    for d in found:
        snippet = ""
        hit = conn.execute(
            "SELECT body FROM section WHERE doc_id=? AND body LIKE ? LIMIT 1",
            (d["id"], like)).fetchone()
        if hit:
            text = hit[0]
            pos = text.find(args.query)
            start = max(0, pos - 20)
            snippet = text[start:start + 60].replace("\n", " ")
        hits.append({"id": d["id"], "kind": d["kind"], "status": d["status"],
                     "title": d["title"], "snippet": snippet})
    if getattr(args, "json", False):
        print(json.dumps(hits, ensure_ascii=False, indent=2))
    else:
        for h in hits:
            print("%s\t%s\t%s\t%s" % (h["id"], h["status"], h["title"], h["snippet"]))
    if not found:
        print("（无匹配）", file=sys.stderr)
    conn.close()
    return 0


def cmd_list(args) -> int:
    conn = open_conn(args)
    sql = "SELECT id,kind,title,status,updated FROM doc WHERE 1=1"
    params = []
    todo_default = args.kind == "todo" and args.status is None
    if args.kind:
        sql += " AND kind=?"
        params.append(args.kind)
    status = args.status
    if status is None and args.kind == "todo":
        status = "待办"
    if status:
        sql += " AND status=?"
        params.append(status)
    if args.stale:
        sql += " AND updated < ?"
        params.append((date.today() - timedelta(days=args.stale)).isoformat())
    sql += " ORDER BY id"
    items = rows(conn, sql, params)
    for d in items:
        print("%s\t%s\t%s\t%s" % (d["id"], d["status"], d["updated"], d["title"]))
    if todo_default and not args.stale:
        held = one(conn, "SELECT COUNT(*) c FROM doc WHERE kind='todo' AND status='搁置'")["c"]
        print("待办 %d 条；搁置 %d 条（仅计数，不列明细）" % (len(items), held))
    conn.close()
    return 0


def cmd_graph(args) -> int:
    conn = open_conn(args)
    doc, _, links = load_doc(conn, args.id)
    if not doc:
        conn.close()
        print("编号不存在: %s" % args.id, file=sys.stderr)
        return 2
    incoming = rows(conn, "SELECT from_id,rel FROM link WHERE to_id=?", (doc["id"],))
    chain = []
    cur = doc
    guard = 0
    while cur and cur.get("supersedes") and guard < 50:
        chain.append(cur["supersedes"])
        cur = one(conn, "SELECT * FROM doc WHERE id=?", (cur["supersedes"],))
        guard += 1
    print(json.dumps({
        "id": doc["id"],
        "outgoing": links,
        "incoming": incoming,
        "supersedes_chain": chain,
    }, ensure_ascii=False, indent=2))
    conn.close()
    return 0


def cmd_check(args) -> int:
    read_only = bool(getattr(args, "read_only", False))
    conn = open_conn(args)
    docs = rows(conn, "SELECT * FROM doc ORDER BY id")
    ids = {d["id"] for d in docs}
    secs = defaultdict(list)
    for s in rows(conn, "SELECT * FROM section ORDER BY doc_id,seq"):
        secs[s["doc_id"]].append(s)
    revs = {r["doc_id"]: r["c"] for r in
            rows(conn, "SELECT doc_id,COUNT(*) c FROM rev GROUP BY doc_id")}
    failures = []

    def fail(rule, target, detail):
        failures.append({"rule": rule, "target": target, "detail": detail})

    for d in docs:
        m = re.match(r"^([A-Z])-(\d+)$", d["id"])
        if not m:
            fail("R1", d["id"], "编号格式不合法")
        elif d["seq"] != int(m.group(2)):
            fail("R1", d["id"], "seq 与编号不一致：%s vs %s" % (d["seq"], m.group(2)))
        if d["status"] not in STATUS:
            fail("R2", d["id"], "状态非法：%s" % d["status"])
        if not is_date(d["created"]) or not is_date(d["updated"]):
            fail("R3", d["id"], "日期格式非法")
        elif d["updated"] < d["created"]:
            fail("R3", d["id"], "updated 早于 created")
        bodies = {s["kind"]: (s["body"] or "").strip() for s in secs.get(d["id"], [])}
        for need in REQUIRED.get(d["kind"], []):
            if need not in bodies:
                fail("R4", d["id"], "缺 section：%s" % need)
            elif bodies[need] in ("", PLACEHOLDER):
                fail("R4", d["id"], "section 未填写：%s" % need)
        if revs.get(d["id"], 0) < 1:
            fail("R9", d["id"], "缺少 rev 记录")

    for l in rows(conn, "SELECT * FROM link"):
        if l["to_id"] not in ids:
            fail("R5", l["from_id"], "引用不存在：%s" % l["to_id"])

    for d in docs:
        seen, cur = set(), d["id"]
        while True:
            nxt = next((x["supersedes"] for x in docs
                        if x["id"] == cur and x.get("supersedes")), None)
            if not nxt:
                break
            if nxt in seen or nxt == d["id"]:
                fail("R6", d["id"], "替代链成环")
                break
            seen.add(nxt)
            cur = nxt

    for d in docs:
        if d["status"] == "已废弃" and not any(x["supersedes"] == d["id"] for x in docs):
            fail("R7", d["id"], "已废弃但无后继条目")

    cutoff = (date.today() - timedelta(days=90)).isoformat()
    for d in docs:
        if d["status"] == "待办" and d["updated"] < cutoff:
            fail("R8", d["id"], "待办超 90 天未更新：%s" % d["updated"])

    has_rows = any(conn.execute("SELECT COUNT(*) FROM %s" % t).fetchone()[0] for t in TABLES)
    if not DUMP.exists():
        if has_rows:                     # 空库不要求 dump
            fail("R10", "dump", "缺少 dump：运行 ai_doc.py dump")
    else:
        raw = DUMP.read_text(encoding="utf-8", errors="replace").splitlines()
        actual = raw[1:] if raw and raw[0].startswith("-- agent docs dump") else raw
        expected = "\n".join(dump_body(conn)).splitlines()
        if actual != expected:           # 比内容而不是只比行数，避免内容和 dump 漂移
            fail("R10", "dump", "dump 与 DB 内容不一致，运行 ai_doc.py dump")

    for d in docs:
        anchor = (d.get("anchor") or "").strip()
        if not anchor:
            continue
        missing = [p.strip() for p in re.split(r"[;,]", anchor)
                   if p.strip() and not (ROOT / p.strip()).exists()]
        if missing:
            fail("R11", d["id"], "锚点路径不存在：%s" % ", ".join(missing))

    export_dir = DOCS / "export"
    if export_dir.is_dir():
        expected_mirrors = {"%s.md" % d["id"] for d in docs}
        for d in docs:
            doc, sections, links = load_doc(conn, d["id"])
            mirror = export_dir / ("%s.md" % d["id"])
            if not mirror.exists():
                fail("R13", d["id"], "export 镜像缺失：运行 ai_doc.py export")
            elif mirror.read_text(encoding="utf-8", errors="replace") != render_md(doc, sections, links):
                fail("R13", d["id"], "export 镜像与 DB 不一致：运行 ai_doc.py export")
        for extra in sorted(export_dir.glob("*.md")):
            if extra.name not in expected_mirrors:
                fail("R13", extra.stem, "export 存在孤立镜像：%s" % extra.name)

    pending = [d for d in docs if (d.get("verify") or "").strip()]
    verify_wanted = bool(getattr(args, "verify", False)) and not read_only
    if verify_wanted:
        for d in pending:
            cmd = (d.get("verify") or "").strip()
            try:
                proc = subprocess.run(cmd, shell=True, cwd=str(ROOT),
                                      capture_output=True, text=True, timeout=60)
            except subprocess.TimeoutExpired:
                fail("R12", d["id"], "校验超时（60s）：%s" % cmd)
                continue
            except Exception as exc:
                fail("R12", d["id"], "校验无法执行：%s（%s）" % (cmd, exc))
                continue
            if proc.returncode != 0:
                tail = (proc.stderr or proc.stdout or "").strip().splitlines()
                fail("R12", d["id"], "校验失败(exit %d)：%s%s" % (
                    proc.returncode, cmd, ("；" + tail[-1][:120]) if tail else ""))

    if not read_only:                    # 只读模式不写 telemetry
        run_at = datetime.now().isoformat(timespec="seconds")
        for f in failures:
            conn.execute("INSERT INTO check_result VALUES(?,?,?,?,?)",
                         (run_at, f["rule"], f["target"], 0, f["detail"]))
        conn.execute("INSERT INTO check_result VALUES(?,?,?,?,?)",
                     (run_at, "SUMMARY", "%d docs" % len(docs), 1 if not failures else 0,
                      "%d 项不通过" % len(failures)))
        conn.commit()

    for f in failures:
        print("FAIL  %-4s %-10s %s" % (f["rule"], f["target"], f["detail"]))
    if pending and not verify_wanted:
        if read_only:
            print("未执行 %d 条 verify（--read-only 不执行外部命令）" % len(pending))
        else:
            print("未执行 %d 条 verify（加 --verify 执行）" % len(pending))
    print("\n%d 篇文档，%d 项不通过" % (len(docs), len(failures)))
    conn.close()
    return 0 if not failures else 2


def cmd_dump(args) -> int:
    conn = connect()
    path = Path(args.out) if args.out else DUMP
    dump_db(conn, path)
    conn.close()
    print(str(path))
    return 0


def cmd_load(args) -> int:
    src = Path(args.inp)
    if not src.exists():
        print("找不到 dump: %s" % src, file=sys.stderr)
        return 2
    if DB.exists():
        DB.unlink()
    conn = sqlite3.connect(DB)
    conn.executescript(src.read_text(encoding="utf-8"))
    conn.commit()
    conn.close()
    print("已从 %s 重建 %s" % (src, DB))
    return 0


def cmd_backup(args) -> int:
    if not DB.exists():
        print("尚无数据库", file=sys.stderr)
        return 2
    BACKUP_DIR.mkdir(parents=True, exist_ok=True)
    name = "docs-%s.db" % datetime.now().strftime("%Y%m%d-%H%M%S")
    dst = BACKUP_DIR / name
    shutil.copy2(DB, dst)
    print(str(dst))
    return 0


def cmd_export(args) -> int:
    """把每条文档渲染成 .md 镜像：只读工具可直接读，不必起脚本。"""
    conn = connect()
    out_dir = Path(args.out) if args.out else (DOCS / "export")
    out_dir.mkdir(parents=True, exist_ok=True)
    docs = rows(conn, "SELECT id FROM doc ORDER BY id")
    for d in docs:
        doc, sections, links = load_doc(conn, d["id"])
        write_text_lf(out_dir / ("%s.md" % d["id"]),
                      render_md(doc, sections, links))
    conn.close()
    print("%d 篇 → %s" % (len(docs), out_dir))
    return 0


def cmd_import_md(args) -> int:
    conn = connect()
    src = Path(args.dir)
    if not src.exists():
        print("目录不存在: %s" % src, file=sys.stderr)
        return 2
    imported, skipped, conflicts = 0, 0, []
    for f in sorted(src.rglob("*.md")):
        text = f.read_text(encoding="utf-8", errors="replace")
        first = text.splitlines()[0].strip() if text.strip() else ""
        m = re.match(r"^#\s*([A-Z])-(\d+)\s*(.*)$", first)
        if not m:
            skipped += 1
            continue
        prefix, num, title = m.group(1), int(m.group(2)), m.group(3).strip()
        doc_id = "%s-%03d" % (prefix, num)
        if one(conn, "SELECT id FROM doc WHERE id=?", (doc_id,)):
            conflicts.append("%s <- %s" % (doc_id, f.name))
            continue
        kind = KIND_BY_PREFIX.get(prefix, "draft")
        meta = {}
        for line in text.splitlines()[1:15]:
            mm = re.match(r"^-\s*(更新时间|状态|来源)\s*[：:]\s*(.+)$", line.strip())
            if mm:
                meta[mm.group(1)] = mm.group(2).strip()
        updated = meta.get("更新时间", today())
        if not is_date(updated):
            updated = today()
        status = meta.get("状态") if meta.get("状态") in STATUS else (
            "待办" if kind == "todo" else "生效")
        parts = re.split(r"^##\s+", text, flags=re.M)
        sections = []
        for p in parts[1:]:
            head, _, body = p.partition("\n")
            sections.append((head.strip(), body.strip()))
        conn.execute("INSERT INTO doc(id,kind,title,status,seq,created,updated) "
                     "VALUES(?,?,?,?,?,?,?)",
                     (doc_id, kind, title, status, num, updated, updated))
        for i, (head, body) in enumerate(sections, start=1):
            conn.execute("INSERT INTO section(doc_id,seq,kind,heading,body) "
                         "VALUES(?,?,?,?,?)", (doc_id, i, head or "正文", head, body))
        add_rev(conn, doc_id, "create", {"source": f.name})
        imported += 1
    conn.commit()
    if not args.no_dump:
        dump_db(conn)
    conn.close()
    print("导入 %d 篇，跳过 %d 个无编号文件" % (imported, skipped))
    for c in conflicts:
        print("  编号重复，未导入：%s" % c)
    return 0


# ------------------------------------------------------------------ 入口

def build_parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(description="agent docs store")
    p.add_argument("--read-only", action="store_true",
                   help="只读：不建库、不写库、不执行 verify（写在子命令之前）")
    sub = p.add_subparsers(dest="cmd", required=True)

    n = sub.add_parser("new", help="新建条目并分配编号")
    n.add_argument("--kind", required=True, choices=list(PREFIX.keys()))
    n.add_argument("--title", required=True)
    n.add_argument("--anchor", default=None, help="关联的代码路径，多个用分号分隔")
    n.add_argument("--verify", default=None, help="校验这条结论是否仍成立的命令")
    n.add_argument("--no-dump", action="store_true")
    n.set_defaults(func=cmd_new)

    g = sub.add_parser("get", help="读取条目")
    g.add_argument("id")
    g.add_argument("--format", default="md", choices=["md", "json", "text"])
    g.add_argument("--section", default=None)
    g.set_defaults(func=cmd_get)

    e = sub.add_parser("edit", help="编辑某个 section")
    e.add_argument("id")
    e.add_argument("--section", required=True)
    e.add_argument("--text", default=None, help="直接给出正文，不打开编辑器")
    e.add_argument("--from-file", default=None, help="从文件读正文，不打开编辑器")
    e.add_argument("--after", default=None, help="新建 section 时插到指定章节之后")
    e.add_argument("--before", default=None, help="新建 section 时插到指定章节之前")
    e.add_argument("--no-dump", action="store_true")
    e.set_defaults(func=cmd_edit)

    s = sub.add_parser("set", help="改状态/替代关系/标题/锚点")
    s.add_argument("id")
    s.add_argument("--status", default=None)
    s.add_argument("--supersedes", default=None)
    s.add_argument("--title", default=None)
    s.add_argument("--anchor", default=None)
    s.add_argument("--verify", default=None)
    s.add_argument("--no-dump", action="store_true")
    s.set_defaults(func=cmd_set)

    l = sub.add_parser("link", help="建立引用关系")
    l.add_argument("src")
    l.add_argument("dst")
    l.add_argument("--rel", default="cites",
                   choices=["cites", "supersedes", "blocks", "part_of", "implements"])
    l.add_argument("--no-dump", action="store_true")
    l.set_defaults(func=cmd_link)

    q = sub.add_parser("search", help="检索标题与正文")
    q.add_argument("query")
    q.add_argument("--kind", default=None, choices=list(PREFIX.keys()))
    q.add_argument("--status", default=None, choices=STATUS)
    q.add_argument("--limit", type=int, default=20)
    q.add_argument("--json", action="store_true", help="结构化输出")
    q.set_defaults(func=cmd_search)

    ls = sub.add_parser("list", help="列表")
    ls.add_argument("--kind", default=None, choices=list(PREFIX.keys()))
    ls.add_argument("--status", default=None, choices=STATUS,
                    help="默认：--kind todo 时只列「待办」")
    ls.add_argument("--stale", type=int, default=None, help="超过 N 天未更新")
    ls.set_defaults(func=cmd_list)

    gr = sub.add_parser("graph", help="查看引用与替代链")
    gr.add_argument("id")
    gr.set_defaults(func=cmd_graph)

    c = sub.add_parser("check", help="跑规则校验")
    c.add_argument("--verify", action="store_true",
                   help="执行每个条目的 verify 命令（默认只做结构校验）")
    c.set_defaults(func=cmd_check)

    d = sub.add_parser("dump", help="导出文本 dump")
    d.add_argument("--out", default=None)
    d.set_defaults(func=cmd_dump)

    ld = sub.add_parser("load", help="从 dump 重建数据库")
    ld.add_argument("--in", dest="inp", required=True)
    ld.set_defaults(func=cmd_load)

    b = sub.add_parser("backup", help="快照当前数据库")
    b.set_defaults(func=cmd_backup)

    ex = sub.add_parser("export", help="导出 markdown 镜像")
    ex.add_argument("--out", default=None)
    ex.set_defaults(func=cmd_export)

    im = sub.add_parser("import-md", help="把旧 markdown 批量导入")
    im.add_argument("--dir", required=True)
    im.add_argument("--no-dump", action="store_true")
    im.set_defaults(func=cmd_import_md)
    return p


def main() -> int:
    args = build_parser().parse_args()
    if getattr(args, "read_only", False):
        if args.cmd not in RO_CMDS:
            print("--read-only 只支持：%s" % "/".join(sorted(RO_CMDS)), file=sys.stderr)
            return 2
        if not DB.exists():
            print("数据库不存在：%s（只读模式不建库）" % DB, file=sys.stderr)
            return 2
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())

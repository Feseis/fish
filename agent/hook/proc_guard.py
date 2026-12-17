"""进程生命周期：记录启动的进程，收尾时报告残留。

用法：
  python agent/hook/proc_guard.py record --cmd "gradlew lwjgl3:run" [--pid 1234]
  python agent/hook/proc_guard.py check      # 列出仍未结束的进程
  python agent/hook/proc_guard.py check --read-only  # 只检查，不写状态文件
  python agent/hook/proc_guard.py clear
"""
from __future__ import annotations

import argparse
import json
import os
import subprocess
import sys
import time

import _common as C

LONG_RUNNING = [
    r"\bgradlew?(\.bat)?\s+.*\b(run|bootrun|serve)\b",
    r"\bpython[0-9.]*\s+-m\s+http\.server\b",
    r"\b(npm|pnpm|yarn)\s+(run\s+)?(dev|start|serve)\b",
    r"\b(node|java|uvicorn|gunicorn|flask|django)\b.*\b(run|serve|start)\b",
    r"\bdocker\s+(run|compose\s+up)\b",
    r"\bssh\s+.*-n\b",
]


def _load() -> list:
    return C.load_json(C.state_dir() / C.PROCS_NAME, []) or []


def _save(items: list) -> None:
    C.save_json(C.state_dir() / C.PROCS_NAME, items)


def _alive(pid: int) -> bool:
    if not pid:
        return False
    try:
        if os.name == "nt":
            out = subprocess.run(
                ["tasklist", "/FI", "PID eq %d" % pid, "/NH"],
                capture_output=True, text=True, timeout=10,
            ).stdout or ""
            return str(pid) in out
        os.kill(pid, 0)
        return True
    except Exception:
        return False


def is_long_running(cmd: str) -> bool:
    return C.matches_any(cmd, LONG_RUNNING)


def record(cmd: str, pid: int = 0) -> dict:
    items = _load()
    item = {"cmd": cmd, "pid": pid, "ts": time.strftime("%Y-%m-%dT%H:%M:%S"), "status": "running"}
    items.append(item)
    _save(items)
    return item


def pending(save: bool = True) -> list:
    items = _load()
    out = []
    for it in items:
        if it.get("status") != "running":
            continue
        pid = int(it.get("pid") or 0)
        if pid:
            it["alive"] = _alive(pid)
            if not it["alive"]:
                it["status"] = "exited"
        else:
            it["alive"] = None          # 没有 pid 时无法验证，不能谎报已退出
        out.append(it)
    if save:
        _save(items)
    return out


def _pid_from_event(event: dict) -> int:
    inp = C.tool_input(event)
    for k in ("pid", "process_id", "processId"):
        try:
            return int(inp.get(k))
        except Exception:
            continue
    return 0


def check(event: dict) -> tuple:
    """hook 入口：只记录，不拒绝。"""
    cmd = C.extract_command(event)
    if cmd and is_long_running(cmd):
        record(cmd, _pid_from_event(event))
        return (C.ALLOW, "R-PROC-RECORD", "已登记长时进程，任务结束前需关闭", "")
    return None


def main() -> int:
    p = argparse.ArgumentParser(description="process lifecycle guard")
    sub = p.add_subparsers(dest="cmd", required=True)

    r = sub.add_parser("record")
    r.add_argument("--cmd", required=True)
    r.add_argument("--pid", type=int, default=0)

    c = sub.add_parser("check")
    c.add_argument("--strict", action="store_true",
                   help="无法确认存活状态时也算残留（默认只警告）")
    c.add_argument("--read-only", action="store_true",
                   help="只检查，不写 procs.json（plan 模式下唯一放行形式）")

    sub.add_parser("clear")

    args = p.parse_args()
    if args.cmd == "record":
        print(json.dumps(record(args.cmd, args.pid), ensure_ascii=False))
    elif args.cmd == "check":
        items = pending(save=not args.read_only)
        print(json.dumps(items, ensure_ascii=False, indent=2))
        alive = [i for i in items if i.get("alive")]
        unknown = [i for i in items if i.get("alive") is None]
        if alive:
            print("[agent-hook] 仍有 %d 个进程在运行，任务结束前需关闭" % len(alive),
                  file=sys.stderr)
            return C.DENY
        if unknown:
            print("[agent-hook] %d 个进程登记时没有 pid，无法确认是否已结束" % len(unknown),
                  file=sys.stderr)
            return C.DENY if args.strict else C.ALLOW
    else:
        _save([])
        print("cleared")
    return C.ALLOW


if __name__ == "__main__":
    sys.exit(main())

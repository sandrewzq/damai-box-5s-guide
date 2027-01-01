#!/usr/bin/env python3
"""Check the v02 template locally. Never fetch or print a stream address."""
import argparse
from pathlib import Path
from urllib.parse import urlsplit

parser = argparse.ArgumentParser(description="核对 v02 格式、分组与台序，不联网")
parser.add_argument("playlist", type=Path)
parser.add_argument("--template", action="store_true", help="仅校验占位示例")
args = parser.parse_args()
example = Path(__file__).resolve().parents[1] / "examples/channels.example.m3u"
ref = example.read_text(encoding="utf-8").splitlines()
rows = args.playlist.read_text(encoding="utf-8-sig").splitlines()
if len(rows) != 77 or rows[0] != "#EXTM3U":
    raise SystemExit("应为 #EXTM3U 加 38 对频道信息和地址，不留空行")
for i in range(1, 39):
    info, address = rows[2*i-1:2*i+1]
    group = "央视" if i <= 16 else "卫视"
    if info != ref[2*i-1] or f'group-title="{group}"' not in info:
        raise SystemExit(f"第 {i} 格应为 {ref[2*i-1].split(',')[-1]}，请核对元数据与台序")
    try:
        url = urlsplit(address)
        host = (url.hostname or "").rstrip(".").lower()
        valid = url.scheme in ("http", "https") and host and not any(c.isspace() for c in address)
    except ValueError:
        valid = False
    if not valid or (host.endswith(".invalid") != args.template):
        raise SystemExit(f"请检查或替换第 {i} 格的地址")
print("v02 结构通过，央视 16 台，卫视 22 台，1 → 2 → 3。未检测播放或授权状态。")

#!/usr/bin/env python3
"""Verify locally obtained APKs with SDK tools. Does not install or connect."""
import argparse
import csv
import hashlib
import os
from pathlib import Path
import re
import subprocess

root = Path(__file__).resolve().parents[1]
with (root / "docs/apks.tsv").open(encoding="utf-8") as stream:
    records = {row["file"]: row for row in csv.DictReader(stream, delimiter="\t")}
parser = argparse.ArgumentParser(description="离线比对 APK 快照，默认核对全部八个文件")
parser.add_argument("names", nargs="*", help="仅填文件名，例如 MyTV.apk")
args = parser.parse_args()
sdk = os.environ.get("ANDROID_HOME")
if not sdk:
    parser.error("请先设置 ANDROID_HOME")
bt = Path(sdk) / "build-tools/36.0.0"

def run(tool, *arguments):
    return subprocess.run([str(bt / tool), *arguments], check=True, encoding="utf-8",
                          stdout=subprocess.PIPE, stderr=subprocess.STDOUT).stdout

for name in args.names or records:
    if name not in records:
        parser.error(f"未登记的文件名 {name}")
    apk = root / "apks" / name
    expected = records[name]
    if not apk.is_file() or hashlib.sha256(apk.read_bytes()).hexdigest() != expected["sha256"]:
        raise SystemExit(f"{name} 缺失或与快照不同，请重新核对来源及版本")
    try:
        info = run("aapt", "dump", "badging", str(apk))
        sig = run("apksigner", "verify", "--verbose", "--print-certs", str(apk))
        run("apksigner", "verify", "--min-sdk-version", "29", "--max-sdk-version", "29", str(apk))
    except (OSError, subprocess.CalledProcessError) as error:
        raise SystemExit(f"{name} 工具执行或验签失败 {error}") from error
    package = re.search(r"package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", info)
    sdk_level = re.search(r"sdkVersion:'(\d+)'", info)
    abi = re.search(r"^native-code: (.*)$", info, re.M)
    certs = re.findall(r"^Signer #\d+ certificate SHA-256 digest: ([0-9a-f]+)", sig, re.M)
    libs = ",".join(re.findall("'([^']+)'", abi[1])) if abi else "-"
    if (not package or package.groups() != tuple(expected[x] for x in ("package", "code", "version"))
            or not sdk_level or sdk_level[1] != expected["minSDK"] or int(sdk_level[1]) > 29
            or libs != expected["ABI"] or (abi and "armeabi-v7a" not in libs.split(","))
            or certs != [expected["certSHA256"]]):
        raise SystemExit(f"{name} 包信息或签名不符")
    print(f"OK  {name}  {package[1]}  {package[3]}  ABI={libs}  签名警告 {sig.count('WARNING:')} 条")

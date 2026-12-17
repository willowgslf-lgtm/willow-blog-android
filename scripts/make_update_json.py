#!/usr/bin/env python3
"""根据 CHANGELOG 最新版本生成 App 更新清单。"""

from __future__ import annotations

import json
import re
import sys
from pathlib import Path


def extract_latest_changelog(text: str) -> tuple[str, str, list[str]]:
    lines = text.splitlines()
    start = None
    heading = ""

    for index, line in enumerate(lines):
        if line.startswith("## "):
            start = index + 1
            heading = line[3:].strip()
            break

    if start is None:
        raise ValueError("CHANGELOG.md 中没有版本章节")

    body: list[str] = []
    section = ""
    for line in lines[start:]:
        if line.startswith("## "):
            break
        stripped = line.strip()
        if stripped.startswith("### "):
            section = stripped[4:].strip()
        elif stripped.startswith("- "):
            note = stripped[2:].strip()
            if section:
                note = f"{section}：{note}"
            body.append(note)

    date_match = re.search(r"(\d{4}-\d{2}-\d{2})", heading)
    released_at = date_match.group(1) if date_match else ""
    version_match = re.search(r"(\d+\.\d+\.\d+(?:[-+][0-9A-Za-z.-]+)?)", heading)
    version = version_match.group(1) if version_match else ""

    return version, released_at, body


def main() -> int:
    if len(sys.argv) != 7:
        print(
            "usage: make_update_json.py CHANGELOG OUTPUT "
            "VERSION VERSION_CODE APK_URL APK_SIZE",
            file=sys.stderr,
        )
        return 2

    changelog_path = Path(sys.argv[1])
    output_path = Path(sys.argv[2])
    version = sys.argv[3]
    version_code = int(sys.argv[4])
    apk_url = sys.argv[5]
    apk_size = int(sys.argv[6])

    parsed_version, released_at, notes = extract_latest_changelog(
        changelog_path.read_text(encoding="utf-8")
    )
    if parsed_version and parsed_version != version:
        print(
            f"警告：CHANGELOG 最新版本为 {parsed_version}，构建版本为 {version}",
            file=sys.stderr,
        )

    payload = {
        "version": version,
        "versionCode": version_code,
        "releasedAt": released_at,
        "size": apk_size,
        "force": False,
        "changelog": notes,
        "apkUrl": apk_url,
    }

    output_path.write_text(
        json.dumps(payload, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(output_path)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

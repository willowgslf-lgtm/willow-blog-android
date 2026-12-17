#!/usr/bin/env python3
"""Extract the newest Markdown changelog section for GitHub Releases."""

from __future__ import annotations

import re
import sys
from pathlib import Path


def main() -> int:
    if len(sys.argv) != 3:
        print("usage: extract_release_notes.py <changelog> <output>", file=sys.stderr)
        return 2

    source = Path(sys.argv[1]).read_text(encoding="utf-8")
    sections = re.split(r"(?m)^(?=##\s+)", source)
    latest = next(
        (section.strip() for section in sections if section.startswith("## ")),
        None,
    )

    if latest is None:
        latest = "由 GitHub Actions 自动构建。"

    output = Path(sys.argv[2])
    output.write_text(latest + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

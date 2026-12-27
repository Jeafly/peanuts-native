#!/usr/bin/env python3
"""Validate the English and Simplified Chinese Android string resources."""

from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
EN_DIR = ROOT / "app/src/main/res/values"
ZH_DIR = ROOT / "app/src/main/res/values-b+zh+CN"
PLACEHOLDER = re.compile(r"%(?:(\d+)\$)?[-#+ 0,(<]*\d*(?:\.\d+)?([a-zA-Z])")
STRING_TEXT = re.compile(r"<string\b[^>]*>(.*?)</string>", re.DOTALL)
ENTITY = re.compile(r"&(?:amp|lt|gt|quot|apos|#\d+|#x[0-9A-Fa-f]+);")


def format_tokens(text: str) -> Counter[str]:
    """Return positional/normal format placeholders; %% is a literal percent, not a placeholder."""
    tokens: Counter[str] = Counter()
    i = 0
    while i < len(text):
        if text[i] != "%":
            i += 1
            continue
        if i + 1 < len(text) and text[i + 1] == "%":
            i += 2
            continue
        match = PLACEHOLDER.match(text, i)
        if match:
            pos, conv = match.group(1), match.group(2)
            # Android String.format supports positional and sequential placeholders;
            # the key's set of placeholders must match between English and Chinese.
            tokens[f"{pos or ''}${conv}"] += 1
            i = match.end()
        else:
            tokens[f"BARE_PERCENT@{i}"] += 1
            i += 1
    return tokens


def text_errors(rel: str, raw_text: str) -> list[str]:
    """Check raw XML string body for Android/XML escaping issues."""
    errors: list[str] = []
    content = ENTITY.sub("", raw_text)
    for forbidden in ("&", "<", ">"):
        if forbidden in content:
            errors.append(f"{rel}: unescaped {forbidden!r} in string text")
    formats = format_tokens(content)
    for key in formats:
        if key.startswith("BARE_PERCENT@"):
            errors.append(f"{rel}: bare % must be escaped as %% or use a format specifier")
    # Android requires a backslash before an ASCII apostrophe; double quotes are
    # valid only inside Android-escaped quotes (\") and XML's &quot; is fine too.
    i = 0
    while i < len(raw_text):
        ch = raw_text[i]
        if ch == chr(92):
            i += 2
            continue
        if ch == "'":
            errors.append(f"{rel}: unescaped apostrophe in string text")
        elif ch == '"':
            errors.append(f"{rel}: unescaped double quote in string text")
        i += 1
    return errors


def read_strings(directory: Path) -> tuple[dict[str, tuple[str, Path]], list[str]]:
    strings: dict[str, tuple[str, Path]] = {}
    errors: list[str] = []
    for path in sorted(directory.glob("*.xml")):
        rel = path.relative_to(ROOT).as_posix()
        try:
            raw = path.read_text(encoding="utf-8")
        except OSError as exc:
            errors.append(f"{rel}: read failed: {exc}")
            continue
        for match in STRING_TEXT.finditer(raw):
            errors.extend(text_errors(rel, match.group(1)))
        try:
            root = ET.parse(path).getroot()
        except (ET.ParseError, OSError) as exc:
            errors.append(f"{rel}: XML parse failed: {exc}")
            continue
        local: Counter[str] = Counter()
        for element in root.findall("string"):
            key = element.get("name")
            if not key:
                errors.append(f"{rel}: <string> has no name")
                continue
            local[key] += 1
            if local[key] == 1:
                strings[key] = ("".join(element.itertext()), path)
        for key, count in local.items():
            if count > 1:
                errors.append(f"{rel}: duplicate key {key} ({count} occurrences)")
    return strings, errors


def main() -> int:
    english, errors = read_strings(EN_DIR)
    chinese, zh_errors = read_strings(ZH_DIR)
    errors.extend(zh_errors)
    en_keys, zh_keys = set(english), set(chinese)
    missing = sorted(en_keys - zh_keys)
    extra = sorted(zh_keys - en_keys)
    for key in missing:
        errors.append(f"zh-CN is missing string {key}")
    for key in extra:
        errors.append(f"zh-CN has extra string {key}")
    mismatches = 0
    for key in sorted(en_keys & zh_keys):
        en_formats = format_tokens(english[key][0])
        zh_formats = format_tokens(chinese[key][0])
        if en_formats != zh_formats:
            mismatches += 1
            errors.append(f"placeholder mismatch for {key}: English {dict(en_formats)}, zh-CN {dict(zh_formats)}")
    print(f"English strings: {len(english)}")
    print(f"Chinese strings: {len(chinese)}")
    print(f"Missing Chinese strings: {len(missing)}")
    print(f"Placeholder mismatches: {mismatches}")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print("PASSED")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

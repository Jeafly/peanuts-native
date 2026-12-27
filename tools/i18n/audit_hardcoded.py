#!/usr/bin/env python3
"""Inventory hardcoded, user-visible English text in the Android app.

The audit is deliberately source based and uses only the standard library. It
recognises Java string literals and UI call sites without compiling Android.
Paths in the inventory are relative to the project root.
"""

from __future__ import annotations

import argparse
import json
import re
import textwrap
from collections import Counter, defaultdict
from dataclasses import dataclass
from pathlib import Path
from typing import Sequence


JAVA_ROOT = Path("app/src/main/java")
RES_ROOT = Path("app/src/main/res")
CATEGORIES = ("confirmed_ui", "suspected_ui", "dynamic_ui")

DIRECT_UI_METHODS = {
    "setText", "setTitle", "setMessage", "setHint", "setContentDescription",
    "setPositiveButton", "setNegativeButton", "setNeutralButton",
    "setItems", "setSingleChoiceItems", "setMultiChoiceItems",
    "setError", "setTooltipText",
}
NOTIFICATION_METHODS = {"setContentTitle", "setContentText", "setTicker", "setSubText"}

UI_CLASSES = {
    "PUi", "Ui", "Sheet", "Sheet.Body", "PUi.Setting", "Ui.Setting",
    "PUi.Segmented", "Ui.Segmented", "Popups", "KitAsk", "Steps", "Cards",
    "Row", "Pop", "Problem", "Failure",
}

# Java files whose string literals are display copy. Simple literals are
# suspected UI text; expressions that assemble text are dynamic UI text.
TEXT_FILES = {
    "LocalText.java", "SkipNotice.java", "WarmNotice.java",
}

# Files whose copy is already extracted by structural rules, but whose dynamic
# expressions still need the dynamic-expression pass.
DYNAMIC_ONLY_FILES = {"GameHelp.java", "SettingsHelp.java"}

# Display arrays selected directly by UI code. These contain labels or options,
# not protocol values.
DISPLAY_ARRAYS: dict[str, tuple[str, ...]] = {
    "AdvancedTable.java": ("AREAS",),
    "CrtFilter.java": ("MODES",),
    "DlssTune.java": ("CLARITY_NAMES", "CLARITY_NOTES", "MODE_NAMES"),
    "EditorBackdrop.java": ("NAMES",),
    "GameLanguage.java": ("NAMES",),
    "GameUpscaler.java": ("MODES", "SHARP_NAMES"),
    "PadPanel.java": ("OPEN_NAMES",),
    "PanelLook.java": ("NAMES",),
    "Prefs.java": ("ROTATION_NAMES", "DISPLAY_NAMES", "DRS_NAMES", "MOTION_NAMES"),
    "Profile.java": ("MODE_NAMES",),
    "ResScale.java": ("NAMES", "SHORT"),
    "ScreenMode.java": ("NAMES", "SHORT"),
    "SidePanel.java": ("TAB_NAMES",),
    "SiteSend.java": ("RATINGS", "KINDS", "WHENS", "OFTENS", "REGRESSIONS"),
    "TouchControls.java": ("TOOL", "BAR", "MODE_NAMES", "STICK_NAMES", "PRESS_NAMES", "OPACITY_NAMES", "SHAPE_NAMES"),
    "TouchPage.java": ("SHIFT_WORDS",),
    "PadSetup.java": ("RUMBLE_NAMES", "SWITCH_ROWS", "BY_POSITION"),
    "ControllersActivity.java": ("WHAT",),
    "Power.java": ("NAMES",),
    "CheatFile.java": ("BUTTONS",),
    "NextendoText.java": ("NOTICE",),
    "HudSettings.java": ("LEVELS", "STYLE_NAMES", "SPOT_NAMES", "PILL_LINES", "TABLE_LINES", "CLASSIC_LINES"),
    "Colors.java": ("NAMES",),
    "PressFeel.java": ("KIND_NAMES", "PRESET_NAMES"),
    "AboutPage.java": ("TABS",),
    "BuildSteps.java": ("NAMES",),
    "CustomTheme.java": ("COLOUR_NAMES",),
    "LayoutChoice.java": ("NAMES", "LINES"),
    "LibrarySort.java": ("LABELS", "HINTS"),
    "LogChoice.java": ("STEP_WORDS", "STEP_TEXT", "OLD_STEP_TEXT"),
    "Popups.java": ("PLACES", "TIMES", "SIZES", "AT_ONCE", "SAMPLE_TEXT", "SAMPLE_LINE"),
    "StatsConfig.java": ("NAMES", "GUARD_NAMES"),
    "StatsView.java": ("GUIDE",),
    "UserPictures.java": ("BACKGROUND_NAMES",),
    "Prepare.java": ("STEP_TEXT",),
    "MiiActivity.java": ("COLORS",),
    "KitTestReport.java": ("ANSWERS",),
    "GamePage.java": ("PLAY",),
    "PadMap.java": ("SWITCH_NAMES",),
    "ModsPanel.java": ("BASE",),
    "LocalText.java": ("NO_WIFI_STEPS",),
}

# Enum constructor arguments that are explicitly displayed. Other enum values
# are protocol, persistence, or implementation values and are left out.
DISPLAY_ENUM_ARGS: dict[str, dict[str, tuple[int, ...]]] = {
    "StorageScan.java": {"Kind": (0, 2)},
    "KitStage.java": {"KitStage": (0, 1)},
    "Doctor.java": {"Finding": (0, 1)},
    "PnkImporter.java": {"Tier": (2,)},
    "CheatFile.java": {"Kind": (0,)},
    "NextendoText.java": {"Connection": (0, 1), "Reach": (0, 1)},
    "DeviceScreens.java": {"Kind": (0, 2)},
    "Problem.java": {"Why": (0, 1)},
}

SPECIAL_TEXT_FILES = {
    "DeviceScreens.java", "ResPresets.java", "PrepareText.java",
    "NextendoText.java", "Problem.java", "AboutData.java",
    "Power.java", "ExitNotice.java", "MemText.java", "SkipNotice.java",
}


@dataclass(frozen=True)
class Token:
    kind: str
    value: str
    line: int
    col: int
    start: int
    end: int


@dataclass(frozen=True)
class Arg:
    tokens: tuple[Token, ...]


@dataclass(frozen=True)
class Call:
    method: str
    receiver: str
    ctor_type: str
    args: tuple[Arg, ...]
    line: int
    col: int


@dataclass
class Finding:
    file: str
    line: int
    col: int
    text: str
    category: str


@dataclass
class Audit:
    findings: list[Finding]
    files_java: int
    files_xml: int


def decode_java_escapes(raw: str) -> str:
    out: list[str] = []
    i = 0
    simple = {"n": "\n", "r": "\r", "t": "\t", "b": "\b", "f": "\f", "s": " ", "\\": "\\", '"': '"', "'": "'"}
    while i < len(raw):
        ch = raw[i]
        if ch != "\\" or i + 1 >= len(raw):
            out.append(ch)
            i += 1
            continue
        i += 1
        ch = raw[i]
        if ch in simple:
            out.append(simple[ch])
            i += 1
        elif ch == "u":
            j = i + 1
            while j < len(raw) and raw[j] == "u":
                j += 1
            digits = raw[j:j + 4]
            if len(digits) == 4 and re.fullmatch(r"[0-9a-fA-F]{4}", digits):
                out.append(chr(int(digits, 16)))
                i = j + 4
            else:
                out.append("\\u")
                i += 1
        elif ch in "01234567":
            j = i
            while j < len(raw) and j < i + 3 and raw[j] in "01234567":
                j += 1
            out.append(chr(int(raw[i:j], 8)))
            i = j
        else:
            out.append(ch)
            i += 1
    return "".join(out)


def tokenize_java(source: str) -> list[Token]:
    tokens: list[Token] = []
    n = len(source)
    i = 0
    line = 1
    col = 1

    def advance(text: str) -> None:
        nonlocal line, col
        for ch in text:
            if ch == "\n":
                line += 1
                col = 1
            else:
                col += 1

    def emit(kind: str, value: str, start: int, end: int, start_line: int, start_col: int) -> None:
        tokens.append(Token(kind, value, start_line, start_col, start, end))

    while i < n:
        ch = source[i]
        if ch.isspace():
            j = i + 1
            while j < n and source[j].isspace():
                j += 1
            advance(source[i:j])
            i = j
            continue
        if source.startswith("//", i):
            j = source.find("\n", i)
            if j < 0:
                j = n
            advance(source[i:j])
            i = j
            continue
        if source.startswith("/*", i):
            j = source.find("*/", i + 2)
            j = n if j < 0 else j + 2
            advance(source[i:j])
            i = j
            continue
        if source.startswith('"""', i):
            start, start_line, start_col = i, line, col
            j = i + 3
            while j < n and not source.startswith('"""', j):
                j += 2 if source[j] == "\\" and j + 1 < n else 1
            raw = source[i + 3:j]
            if raw.startswith("\r\n"):
                raw = raw[2:]
            elif raw.startswith("\n"):
                raw = raw[1:]
            raw = textwrap.dedent(raw)
            end = min(j + 3, n)
            advance(source[i:end])
            emit("string", decode_java_escapes(raw), start, end, start_line, start_col)
            i = end
            continue
        if ch in ('"', "'"):
            quote = ch
            start, start_line, start_col = i, line, col
            j = i + 1
            while j < n and source[j] != quote:
                j += 2 if source[j] == "\\" and j + 1 < n else 1
            raw = source[i + 1:min(j, n)]
            end = min(j + 1, n)
            advance(source[i:end])
            if quote == '"':
                emit("string", decode_java_escapes(raw), start, end, start_line, start_col)
            else:
                emit("char", decode_java_escapes(raw), start, end, start_line, start_col)
            i = end
            continue
        if ch.isalpha() or ch in "_$":
            start, start_line, start_col = i, line, col
            j = i + 1
            while j < n and (source[j].isalnum() or source[j] in "_$"):
                j += 1
            advance(source[i:j])
            emit("ident", source[i:j], start, j, start_line, start_col)
            i = j
            continue
        if ch.isdigit():
            start, start_line, start_col = i, line, col
            j = i + 1
            while j < n and (source[j].isalnum() or source[j] in "._"):
                j += 1
            advance(source[i:j])
            emit("number", source[i:j], start, j, start_line, start_col)
            i = j
            continue
        start_line, start_col = line, col
        if source.startswith("...", i):
            value = "..."
            j = i + 3
        else:
            value = ch
            j = i + 1
        advance(source[i:j])
        emit("punct", value, i, j, start_line, start_col)
        i = j
    return tokens


def matching_map(tokens: Sequence[Token]) -> dict[int, int]:
    pairs: dict[int, int] = {}
    stack: list[tuple[str, int]] = []
    close = {")": "(", "]": "[", "}": "{"}
    for i, token in enumerate(tokens):
        if token.kind != "punct":
            continue
        if token.value in "([{":
            stack.append((token.value, i))
        elif token.value in close:
            want = close[token.value]
            if not stack or stack[-1][0] != want:
                continue
            _, start = stack.pop()
            pairs[start] = i
            pairs[i] = start
    return pairs


def strip_parens(tokens: Sequence[Token]) -> tuple[Token, ...]:
    out = tuple(tokens)
    while len(out) >= 2 and out[0].value == "(" and out[-1].value == ")":
        depth = 0
        closed_early = False
        for i, token in enumerate(out):
            if token.value == "(":
                depth += 1
            elif token.value == ")":
                depth -= 1
                if depth == 0 and i != len(out) - 1:
                    closed_early = True
                    break
        if closed_early:
            break
        out = out[1:-1]
    return out


def split_top_level(tokens: Sequence[Token], separator: str = ",") -> list[Arg]:
    if not tokens:
        return []
    parts: list[list[Token]] = [[]]
    depth = 0
    for token in tokens:
        if token.kind == "punct" and token.value in "([{":
            depth += 1
        elif token.kind == "punct" and token.value in ")]}":
            depth -= 1
        if token.kind == "punct" and token.value == separator and depth == 0:
            parts.append([])
        else:
            parts[-1].append(token)
    return [Arg(tuple(part)) for part in parts if part]


def qualified_chain_before(tokens: Sequence[Token], end: int) -> tuple[str, int]:
    """Return a dotted identifier chain ending at end, and its first index."""
    if end < 0 or tokens[end].kind != "ident":
        return "", end + 1
    parts = [tokens[end].value]
    i = end - 1
    while i >= 1 and tokens[i].value == "." and tokens[i - 1].kind == "ident":
        parts.append(tokens[i - 1].value)
        i -= 2
    parts.reverse()
    return ".".join(parts), i + 1


def qualified_chain_after(tokens: Sequence[Token], start: int) -> tuple[str, int]:
    if start >= len(tokens) or tokens[start].kind != "ident":
        return "", start
    parts = [tokens[start].value]
    i = start + 1
    while i + 1 < len(tokens) and tokens[i].value == "." and tokens[i + 1].kind == "ident":
        parts.append(tokens[i + 1].value)
        i += 2
    return ".".join(parts), i


def infer_receiver(tokens: Sequence[Token], dot: int, pairs: dict[int, int], var_types: dict[str, str]) -> str:
    if dot <= 0:
        return ""
    prev = dot - 1
    if tokens[prev].kind == "ident":
        chain, _start = qualified_chain_before(tokens, prev)
        first = chain.split(".")[0]
        if first in var_types:
            suffix = chain.split(".")[1:]
            return ".".join([var_types[first], *suffix])
        if chain in UI_CLASSES:
            return chain
        if "." in chain:
            short = ".".join(chain.split(".")[-2:])
            if short in UI_CLASSES:
                return short
        return chain
    if tokens[prev].value == ")" and prev in pairs:
        left = pairs[prev]
        if left > 0 and tokens[left - 1].kind == "ident":
            chain, start = qualified_chain_before(tokens, left - 1)
            if start > 0 and tokens[start - 1].value == "new":
                return chain
            if chain in {"PUi.Setting", "Ui.Setting", "Sheet.Body"}:
                return chain
            if chain.split(".")[-1] in {"Setting", "Segmented", "Body"}:
                return chain
    return ""


def collect_var_types(tokens: Sequence[Token]) -> dict[str, str]:
    types: dict[str, str] = {}
    known_roots = {"PUi", "Ui", "Sheet", "Popups", "KitAsk", "Steps", "Cards", "Row", "Pop", "Problem"}
    for i, token in enumerate(tokens):
        if token.kind == "ident" and token.value == "new":
            chain, end = qualified_chain_after(tokens, i + 1)
            if chain and end < len(tokens) and tokens[end].value == "(":
                if i >= 3 and tokens[i - 2].value == "=" and tokens[i - 3].kind == "ident":
                    types[tokens[i - 3].value] = chain
                elif i >= 1 and tokens[i - 1].kind == "ident" and tokens[i - 1].value == "var":
                    types[tokens[i - 1].value] = chain
            continue
        if token.kind != "ident" or token.value not in known_roots:
            continue
        chain, end = qualified_chain_after(tokens, i)
        if not chain:
            continue
        if end + 1 < len(tokens) and tokens[end].kind == "ident" and tokens[end + 1].value in {"=", ";", ",", ")"}:
            if chain in UI_CLASSES or chain.split(".")[-1] in {"Setting", "Segmented", "Body", "Cards", "Row", "Pop", "KitAsk", "Steps"}:
                types[tokens[end].value] = chain
    return types


def iter_calls(tokens: Sequence[Token], source: str, pairs: dict[int, int], var_types: dict[str, str]) -> list[Call]:
    calls: list[Call] = []
    skip = {"if", "for", "while", "switch", "catch", "synchronized", "try", "assert", "return", "new", "throw"}
    for i, token in enumerate(tokens):
        if token.kind != "ident" or token.value in skip or i + 1 >= len(tokens) or tokens[i + 1].value != "(":
            continue
        right = pairs.get(i + 1)
        if right is None:
            continue
        # Skip method declarations (a return type or modifier directly precedes the name).
        if i > 0 and tokens[i - 1].kind == "ident" and tokens[i - 1].value not in {"new", "return", "else"}:
            if tokens[i - 1].value not in {"this", "super"}:
                continue
        receiver = ""
        if i >= 2 and tokens[i - 1].value == ".":
            receiver = infer_receiver(tokens, i - 1, pairs, var_types)
        ctor_type = ""
        chain, start = qualified_chain_before(tokens, i)
        if start > 0 and tokens[start - 1].value == "new":
            ctor_type = chain
            receiver = chain
        arg_tokens = tokens[i + 2:right]
        calls.append(Call(token.value, receiver, ctor_type, tuple(split_top_level(arg_tokens)), token.line, token.col))
    return calls


def is_localized_getstring(tokens: Sequence[Token]) -> bool:
    """A getString(R.string.*, ...) call reads a translated resource, not hardcoded text."""
    call = list(strip_parens(tokens))
    for i in range(len(call) - 2):
        if call[i].kind != "ident" or call[i].value != "getString" or call[i + 1].value != "(":
            continue
        depth = 0
        for j in range(i + 1, len(call)):
            if call[j].value == "(":
                depth += 1
            elif call[j].value == ")":
                depth -= 1
                if depth == 0:
                    args = "".join(token.value for token in call[i + 2:j])
                    if re.search(r"R\.string\.[A-Za-z0-9_]+", args):
                        return True
                    break
    return False


def literal_text(tokens: Sequence[Token]) -> str | None:
    inner = strip_parens(tokens)
    if not inner:
        return None
    parts: list[tuple[Token, ...]] = []
    current: list[Token] = []
    depth = 0
    for token in inner:
        if token.kind == "punct" and token.value in "([{":
            depth += 1
        elif token.kind == "punct" and token.value in ")]}":
            depth -= 1
        if depth == 0 and token.value == "+":
            parts.append(tuple(current))
            current = []
        else:
            current.append(token)
    parts.append(tuple(current))
    values: list[str] = []
    for part in parts:
        part = strip_parens(part)
        if len(part) == 1 and part[0].kind == "string":
            values.append(part[0].value)
        else:
            return None
    return "".join(values) if values else None


def raw_expr(source: str, tokens: Sequence[Token]) -> str:
    if not tokens:
        return ""
    text = source[tokens[0].start:tokens[-1].end]
    return re.sub(r"\s+", " ", text).strip()


def has_string(tokens: Sequence[Token]) -> bool:
    return any(token.kind == "string" for token in tokens)


def array_items(tokens: Sequence[Token]) -> list[Arg]:
    left = next((i for i, token in enumerate(tokens) if token.value == "{"), None)
    if left is None:
        return []
    depth = 0
    right = None
    for i in range(left, len(tokens)):
        if tokens[i].value == "{":
            depth += 1
        elif tokens[i].value == "}":
            depth -= 1
            if depth == 0:
                right = i
                break
    if right is None:
        return []
    return split_top_level(tokens[left + 1:right])


def is_dynamic(tokens: Sequence[Token]) -> bool:
    if not has_string(tokens):
        return False
    values = [token.value for token in tokens]
    if "+" in values or "?" in values:
        return True
    joined = "".join(values)
    return "String.format" in joined or ".format(" in joined or ".append(" in joined


def normalize_text(text: str) -> str:
    return text.strip()


def looks_technical(text: str) -> bool:
    s = text.strip()
    if not s:
        return True
    if s.startswith(("[RED]", "http://", "https://", "content://", "android.", "@string/", "R.")):
        return True
    if s.startswith(("dev.peanuts", "dev.nxnative", "igawa6/", "Jeafly/")):
        return True
    if re.fullmatch(r"[a-z0-9_./:-]+", s) and ("_" in s or "." in s or "/" in s or ":" in s or len(s) <= 3):
        return True
    if re.fullmatch(r"[A-Z0-9_]+", s) and "_" in s:
        return True
    if re.search(r"\.(?:so|apk|zip|nup|json|xml|java|txt|bin|nro|nso|nca|xci|nsp|nsz|xcz)$", s, re.I):
        return True
    if re.match(r"^[a-z]+_[a-z0-9_]+$", s):
        return True
    if s.startswith("^") or "\\d" in s or "[0-9a-f" in s:
        return True
    if not any(ch.isalnum() for ch in s):
        return True
    return False


class Auditor:
    def __init__(self, root: Path) -> None:
        self.root = root
        self._findings: dict[tuple[str, int, int, str], Finding] = {}
        self._priority = {"suspected_ui": 1, "dynamic_ui": 2, "confirmed_ui": 3}

    def add(self, rel: str, token_or_pos: Token | tuple[int, int], text: str, category: str) -> None:
        text = normalize_text(text)
        if not text:
            return
        if isinstance(token_or_pos, Token):
            line, col = token_or_pos.line, token_or_pos.col
        else:
            line, col = token_or_pos
        key = (rel, line, col, text)
        old = self._findings.get(key)
        if old is None or self._priority[category] > self._priority[old.category]:
            self._findings[key] = Finding(rel, line, col, text, category)

    def add_arg(self, rel: str, source: str, arg: Arg, category: str, array: bool = False) -> None:
        tokens = arg.tokens
        if not tokens or is_localized_getstring(tokens):
            return
        if array or any(token.value == "{" for token in tokens):
            items = array_items(tokens)
            if items:
                for item in items:
                    self.add_arg(rel, source, item, category)
                return
        value = literal_text(tokens)
        if value is not None:
            self.add(rel, tokens[0], value, category)
            return
        # A ternary that only falls back to an empty string has no literal
        # display text of its own.
        parts = [t for t in tokens if t.kind == "string"]
        if parts and all(t.value == "" for t in parts):
            return
        # A resource-backed getString call is already localized; only flag the
        # dynamic fragments assembled for its arguments, not the whole call.
        if is_localized_getstring(tokens):
            self.add_getstring_arguments(rel, source, tokens, category, array)
            return
        if is_dynamic(tokens):
            self.add(rel, tokens[0], raw_expr(source, tokens), "dynamic_ui")

    def add_getstring_arguments(self, rel: str, source: str, tokens: Sequence[Token], category: str, array: bool = False) -> None:
        call = list(strip_parens(tokens))
        depth = 0
        open_paren = close_paren = -1
        for i, token in enumerate(call):
            if token.value == "(":
                if depth == 0:
                    open_paren = i
                depth += 1
            elif token.value == ")":
                depth -= 1
                if depth == 0:
                    close_paren = i
                    break
        if open_paren < 0 or close_paren < 0:
            return
        for arg in split_top_level(tuple(call[open_paren + 1:close_paren])):
            if arg.tokens and arg.tokens[0].value == "(" and arg.tokens[-1].value == ")":
                arg = Arg(tuple(strip_parens(arg.tokens)))
            self.add_arg(rel, source, arg, category, array=array)

    def add_array(self, rel: str, source: str, tokens: Sequence[Token], name: str, category: str = "suspected_ui") -> None:
        left = next((i for i, token in enumerate(tokens) if token.kind == "ident" and token.value == name), None)
        if left is None:
            return
        brace = next((i for i in range(left + 1, min(len(tokens), left + 30)) if tokens[i].value == "{"), None)
        if brace is None:
            return
        depth = 0
        right = None
        for i in range(brace, len(tokens)):
            if tokens[i].value == "{":
                depth += 1
            elif tokens[i].value == "}":
                depth -= 1
                if depth == 0:
                    right = i
                    break
        if right is None:
            return
        for item in split_top_level(tokens[brace + 1:right]):
            self.add_arg(rel, source, item, category)


    def _add_arg(self, rel: str, source: str, args: Sequence[Arg], index: int, category: str, array: bool = False) -> None:
        if 0 <= index < len(args):
            self.add_arg(rel, source, args[index], category, array=array)

    def add_calls(self, rel: str, source: str, tokens: Sequence[Token], calls: Sequence[Call]) -> None:
        for call in calls:
            method = call.method
            args = call.args
            receiver = call.receiver
            rshort = receiver.split(".")[-1] if receiver else ""
            if rshort == "Log" or method in {"compile", "split", "matches", "replaceFirst", "replaceAll"}:
                continue
            if not rshort:
                stem = rel.rsplit("/", 1)[-1].removesuffix(".java")
                if stem in {"PUi", "Ui", "Sheet", "Popups", "KitAsk", "Steps", "Cards", "Row", "Pop"}:
                    rshort = stem

            # Direct Android UI calls.
            if method in DIRECT_UI_METHODS:
                if args:
                    self.add_arg(rel, source, args[0], "confirmed_ui", array=method in {"setItems", "setSingleChoiceItems", "setMultiChoiceItems"})
                continue
            if method in NOTIFICATION_METHODS:
                if args:
                    self.add_arg(rel, source, args[0], "suspected_ui")
                continue
            if method == "makeText" and rshort in {"Toast", "Toasts"} and len(args) >= 2:
                self.add_arg(rel, source, args[1], "suspected_ui")
                continue
            if method == "make" and rshort == "Snackbar" and len(args) >= 2:
                self.add_arg(rel, source, args[1], "suspected_ui")
                continue

            # Central UI helpers with verified signatures.
            if rshort in {"PUi", "Ui"}:
                if method in {"text", "title", "heading", "body", "small", "chip", "section", "status", "details"}:
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "explain":
                    for idx in (1, 2, 3):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                elif method == "warnChip":
                    for idx in (1, 2, 3):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                elif method == "tile":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "header":
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                    if len(args) >= 5:
                        self._add_arg(rel, source, args, 3, "confirmed_ui")
                elif method == "button":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "action":
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                elif method == "iconButton":
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                elif method == "more":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "sheet":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "confirmDanger":
                    for idx in (1, 2, 3):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                elif method == "joined" and rshort == "PUi":
                    for arg in args:
                        self.add_arg(rel, source, arg, "confirmed_ui")
                elif method == "tabs" and rshort == "Ui":
                    self._add_arg(rel, source, args, 1, "confirmed_ui", array=True)
                elif method == "navItem":
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                elif method == "statusChip":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "tag" and len(args) == 3:
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "sectionHeader":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                continue

            if receiver in {"PUi.Setting", "Ui.Setting"}:
                if method == "value" and len(args) >= 1:
                    self.add_arg(rel, source, args[0], "confirmed_ui")
                elif method in {"note", "status", "badge"} and len(args) >= 1:
                    self.add_arg(rel, source, args[0], "confirmed_ui")
                elif method == "says" and len(args) >= 2:
                    self.add_arg(rel, source, args[0], "confirmed_ui")
                    self.add_arg(rel, source, args[1], "confirmed_ui")
                elif method == "tag" and len(args) >= 2:
                    self.add_arg(rel, source, args[1], "confirmed_ui")
                continue

            if receiver in {"Sheet", "Sheet.Body"}:
                if receiver == "Sheet" and method in {"title", "message"}:
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif receiver == "Sheet" and method == "heading":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif receiver == "Sheet" and method == "tabs":
                    self._add_arg(rel, source, args, 1, "confirmed_ui", array=True)
                elif receiver == "Sheet" and method == "slider":
                    for idx in (1, 4, 5):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                    self._add_arg(rel, source, args, 2, "confirmed_ui", array=True)
                elif receiver == "Sheet.Body" and method in {"text", "note"}:
                    self._add_arg(rel, source, args, 0, "confirmed_ui")
                continue

            if rshort == "Popups":
                if method in {"info", "success", "warning"}:
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                    if len(args) >= 4:
                        self._add_arg(rel, source, args, 2, "confirmed_ui")
                elif method == "hold":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                elif method == "toggle":
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                    self._add_arg(rel, source, args, 4, "confirmed_ui")
                elif method == "choice":
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                    self._add_arg(rel, source, args, 4, "confirmed_ui", array=True)
                continue

            if rshort == "KitAsk":
                if method in {"say", "note"}:
                    self._add_arg(rel, source, args, 0, "confirmed_ui")
                elif method == "card":
                    for idx in (1, 2):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                elif method == "show":
                    for idx in (0, 2, 4):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                continue

            if rshort == "Steps":
                for idx in (2, 3, 4):
                    self._add_arg(rel, source, args, idx, "confirmed_ui")
                for idx in range(6, len(args)):
                    self.add_arg(rel, source, args[idx], "confirmed_ui")
                continue

            if rshort == "Cards":
                if method == "section":
                    self._add_arg(rel, source, args, 0, "confirmed_ui")
                elif method in {"toggle", "choice", "notches", "slider"}:
                    for idx in (2, 3):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                    if method in {"choice", "notches"}:
                        self._add_arg(rel, source, args, 4, "confirmed_ui", array=True)
                elif method == "open":
                    for idx in (2, 3, 4):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                elif method in {"note", "credit"}:
                    self._add_arg(rel, source, args, 0, "confirmed_ui")
                continue

            if rshort == "Row":
                if method in {"value", "name", "sub", "help"}:
                    self._add_arg(rel, source, args, 0, "confirmed_ui")
                continue

            if rshort == "Pop":
                if method == "sheet":
                    self._add_arg(rel, source, args, 2, "confirmed_ui")
                elif method == "choose":
                    for idx in range(0, min(3, len(args))):
                        self._add_arg(rel, source, args, idx, "confirmed_ui", array=(idx > 0))
                elif method == "option":
                    for idx in (1, 2):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                elif method == "text":
                    self._add_arg(rel, source, args, 1, "confirmed_ui")
                elif method == "hint":
                    for idx in (1, 2):
                        self._add_arg(rel, source, args, idx, "confirmed_ui")
                continue

            # Constructors whose arguments are display labels.
            if call.ctor_type.endswith("PUi.Setting") or call.ctor_type.endswith("Ui.Setting"):
                self._add_arg(rel, source, args, 2, "confirmed_ui")
                continue
            if call.ctor_type.endswith("PUi.Segmented") or call.ctor_type.endswith("Ui.Segmented"):
                self._add_arg(rel, source, args, 1, "confirmed_ui", array=True)
                continue

            # Problem details: only the three-argument form carries a player message.
            if call.ctor_type == "Problem" or call.ctor_type.endswith(".Problem"):
                if len(args) >= 3:
                    self.add_arg(rel, source, args[1], "suspected_ui")
                continue
            if call.ctor_type.endswith("Problem.Why"):
                for idx in (1, 2):
                    self._add_arg(rel, source, args, idx, "suspected_ui")
                continue


    def scan_java(self, path: Path) -> None:
        rel = path.relative_to(self.root).as_posix()
        source = path.read_text(encoding="utf-8-sig")
        tokens = tokenize_java(source)
        pairs = matching_map(tokens)
        var_types = collect_var_types(tokens)
        calls = iter_calls(tokens, source, pairs, var_types)
        self.add_calls(rel, source, tokens, calls)
        self.scan_structural(rel, path.name, source, tokens, calls)
        self.scan_display_enums(rel, path.name, source, tokens)
        self.scan_arrays(rel, path.name, source, tokens)
        if path.name in SPECIAL_TEXT_FILES:
            self.scan_special_text(rel, path.name, source, tokens, calls)
        elif path.name in TEXT_FILES:
            self.scan_central_text(rel, source, tokens, calls)
        elif path.name in DYNAMIC_ONLY_FILES:
            self.scan_dynamic_expressions(rel, source, tokens)

    def scan_structural(self, rel: str, name: str, source: str, tokens: Sequence[Token], calls: Sequence[Call]) -> None:
        if name == "FolderKind.java":
            self.scan_return_methods(rel, source, tokens, {"removeLabel", "removeNote", "accessNeed"})
        if name == "FolderKinds.java":
            for call in calls:
                if call.ctor_type.endswith("FolderKind"):
                    for idx in (1, 2, 4, 5, 6):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
        if name == "SettingsSections.java":
            for call in calls:
                if call.ctor_type.endswith("Section"):
                    for idx in (1, 3):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
                elif call.ctor_type.endswith("Group"):
                    self._add_arg(rel, source, call.args, 0, "suspected_ui")
                elif call.method == "r" and not call.receiver:
                    self._add_arg(rel, source, call.args, 0, "suspected_ui")
            self.scan_constant_strings(rel, source, tokens, {"MORE", "DEFAULTS"})
            self.scan_matrix_columns(rel, source, tokens, "BRIEF", {1})
            self.scan_matrix_columns(rel, source, tokens, "HEADINGS", {0})
            self.scan_matrix_value_pairs(rel, source, tokens, "BY_VALUE")
        if name == "GameAreas.java":
            for call in calls:
                if call.ctor_type.endswith("Area"):
                    for idx in (1, 3):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
                elif call.method == "group":
                    self._add_arg(rel, source, call.args, 1, "suspected_ui")
                    for idx in range(2, len(call.args), 2):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
            self.scan_constant_strings(rel, source, tokens, {"MORE"})
            self.scan_matrix_value_pairs(rel, source, tokens, "BY_VALUE")
        if name in {"SettingsHelp.java", "GameHelp.java"}:
            for call in calls:
                if call.method == "put":
                    if call.receiver:
                        self._add_arg(rel, source, call.args, 0, "suspected_ui")
                        self._add_arg(rel, source, call.args, 1, "suspected_ui")
                    else:
                        for idx in (1, 2, 3):
                            if idx < len(call.args):
                                arg = call.args[idx]
                                if idx != 3 or literal_text(arg.tokens) not in {None, "null"}:
                                    self.add_arg(rel, source, arg, "suspected_ui")
        if name == "Problem.java":
            for call in calls:
                if call.ctor_type.endswith("Why"):
                    self._add_arg(rel, source, call.args, 0, "suspected_ui")
                    self._add_arg(rel, source, call.args, 1, "suspected_ui")
                elif call.ctor_type.endswith("Problem") and len(call.args) >= 3:
                    self.add_arg(rel, source, call.args[1], "suspected_ui")
        if name == "LocalText.java":
            for call in calls:
                if call.ctor_type.endswith("Why"):
                    self._add_arg(rel, source, call.args, 0, "suspected_ui")
                    self._add_arg(rel, source, call.args, 1, "suspected_ui")
        if name == "KitStage.java":
            for call in calls:
                if call.ctor_type.endswith("KitStage"):
                    for idx in (0, 1):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
        if name == "Doctor.java":
            for call in calls:
                if call.ctor_type.endswith("Finding"):
                    for idx in (0, 1):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
        if name == "PnkImporter.java":
            for call in calls:
                if call.ctor_type.endswith("Tier"):
                    self._add_arg(rel, source, call.args, 2, "suspected_ui")
        if name == "CheatFile.java":
            for call in calls:
                if call.ctor_type.endswith("Kind"):
                    self._add_arg(rel, source, call.args, 0, "suspected_ui")
        if name == "DeviceScreens.java":
            for call in calls:
                if call.ctor_type.endswith("Kind"):
                    for idx in (0, 2):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
                elif call.ctor_type.endswith("Box") and len(call.args) >= 8:
                    for idx in (5, 7):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
                elif call.method == "box":
                    for idx in (2, 4):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
            self.scan_constant_strings(rel, source, tokens, {"SECOND", "COMPANION", "TV", "DISPLAY"})
            self.scan_return_methods(rel, source, tokens, {"builtInIs", "secondIs", "line", "missing"})
        if name == "NextendoText.java":
            for call in calls:
                if call.ctor_type.endswith("Say"):
                    for idx in (0, 1, 3):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
                elif call.ctor_type.endswith("Connection") or call.ctor_type.endswith("Reach"):
                    for idx in (0, 1):
                        self._add_arg(rel, source, call.args, idx, "suspected_ui")
        if name == "MiiEditor.java":
            for call in calls:
                if call.ctor_type.endswith("Group"):
                    self._add_arg(rel, source, call.args, 2, "suspected_ui")
                elif call.ctor_type.endswith("Tab"):
                    self._add_arg(rel, source, call.args, 0, "suspected_ui")
            self.scan_constant_strings(rel, source, tokens, {"STYLE", "COLOUR", "PLACE"})
        if name == "ReadinessActivity.java":
            for call in calls:
                if call.ctor_type.endswith("Section"):
                    self._add_arg(rel, source, call.args, 0, "suspected_ui")
        if name in {"PackUpgrade.java", "CtlPort.java"}:
            self.scan_result_arrays(rel, source, tokens)
        if name == "PrepareText.java":
            for call in calls:
                if call.ctor_type.endswith("Failure") and call.args:
                    self.add_arg(rel, source, call.args[0], "suspected_ui")
        if name == "ResPresets.java":
            self.scan_constant_strings(rel, source, tokens, {"NOTE"})
    def scan_display_enums(self, rel: str, name: str, source: str, tokens: Sequence[Token]) -> None:
        configured = DISPLAY_ENUM_ARGS.get(name, {})
        if not configured:
            return
        pairs = matching_map(tokens)
        for i, token in enumerate(tokens):
            if token.value != "enum" or i + 2 >= len(tokens):
                continue
            wanted = configured.get(tokens[i + 1].value)
            if wanted is None:
                continue
            brace = next((j for j in range(i + 2, len(tokens)) if tokens[j].value == "{"), None)
            if brace is None or brace not in pairs:
                continue
            end = pairs[brace]
            semi = next((j for j in range(brace + 1, end) if tokens[j].value == ";"), end)
            for item in split_top_level(tokens[brace + 1:semi]):
                left = next((j for j, t in enumerate(item.tokens) if t.value == "("), None)
                if left is None:
                    continue
                args = split_top_level(item.tokens[left + 1:-1])
                for idx in wanted:
                    if idx < len(args):
                        self.add_arg(rel, source, args[idx], "suspected_ui")

    def scan_special_text(self, rel: str, name: str, source: str, tokens: Sequence[Token], calls: Sequence[Call]) -> None:
        if name == "DeviceScreens.java":
            self.scan_return_methods(rel, source, tokens, {"picture"})
            return
        if name == "Colors.java":
            self.scan_return_methods(rel, source, tokens, {"name"})
            return
        if name == "ResPresets.java":
            self.scan_constant_strings(rel, source, tokens, {"NOTE"})
            self.scan_return_methods(rel, source, tokens, {"sceneSize", "detail", "itemText", "label"})
            return
        if name == "PrepareText.java":
            self.scan_constant_strings(rel, source, tokens, {"XLATE_MISMATCH_TEXT", "RETRY_SHARE", "STORAGE_FULL", "ANYWAY_WARNING"})
            self.scan_return_methods(rel, source, tokens, {"failedText", "failureSummary", "progressLine", "quietText", "keepText", "countText", "stepCountText", "needsPreparing", "missingShadersText"})
            return
        if name == "NextendoText.java":
            methods = {"connected", "expired", "refused", "accountOf", "flagHelp", "sendTitle", "acceptTitle", "declineTitle", "unblockTitle", "favoriteTitle", "removeTitle", "removeText", "blockTitle", "blockText", "profileFlagTitle", "profileFlagDone", "playedLine", "lastPlayed", "trouble", "connectedNote", "flagTitle", "phoneFlag", "failTitle", "failLine", "playingAs", "playingLine", "noAccount", "version", "intro", "cardAccount", "cardFlag", "say"}
            self.scan_return_methods(rel, source, tokens, methods)
            for i, token in enumerate(tokens):
                if token.kind == "string" and i > 0 and tokens[i - 1].value == "=" and not looks_technical(token.value) and not self._literal_is_code_value(tokens, i):
                    self.add(rel, token, token.value, "suspected_ui")
            return
        if name == "Problem.java":
            self.scan_return_methods(rel, source, tokens, {"space", "busy"})
            return
        if name == "AboutData.java":
            self.scan_matrix_columns(rel, source, tokens, "MADE_BY", {1})
            self.scan_matrix_columns(rel, source, tokens, "BUILT_ON", {0})
            self.scan_matrix_columns(rel, source, tokens, "THIRD_PARTY", {0, 1})
            return
        if name == "Power.java":
            self.scan_return_methods(rel, source, tokens, {"profile", "line"})
            return
        if name == "MemText.java":
            self.scan_return_methods(rel, source, tokens, {"gib", "app", "system"})
            return
        if name == "SkipNotice.java":
            self.scan_return_methods(rel, source, tokens, {"textNoMesh", "text"})
            return
        if name == "ExitNotice.java":
            self.scan_constant_strings(rel, source, tokens, {"TITLE", "MEANING_TITLE", "JAVA", "NATIVE", "FATAL", "GPU", "MEMORY", "MEMORY_BG", "KILLED", "ANR_TEXT", "RESOURCES", "PERMISSION", "HOST_ERROR", "UNKNOWN_TEXT", "SHARE_TAIL"})
            self.scan_return_methods(rel, source, tokens, {"message", "errorMessage", "meaningMessage", "siteWords", "noteOf"})

    def scan_return_methods(self, rel: str, source: str, tokens: Sequence[Token], names: set[str]) -> None:
        for i, token in enumerate(tokens):
            if token.kind == "ident" and token.value in names and i + 1 < len(tokens) and tokens[i + 1].value == "(":
                brace = next((j for j in range(i + 2, min(len(tokens), i + 100)) if tokens[j].value == "{"), None)
                if brace is None:
                    continue
                depth = 0
                end = len(tokens)
                for j in range(brace, len(tokens)):
                    if tokens[j].value == "{":
                        depth += 1
                    elif tokens[j].value == "}":
                        depth -= 1
                        if depth == 0:
                            end = j
                            break
                for j in range(brace + 1, end):
                    if tokens[j].value == "return":
                        stop = next((k for k in range(j + 1, end) if tokens[k].value == ";"), end)
                        expression = tuple(tokens[j + 1:stop])
                        if not any(t.value in {"getInt", "getString", "getBoolean", "putInt", "putString", "Log"} for t in expression):
                            self.add_arg(rel, source, Arg(expression), "suspected_ui")

    def scan_constant_strings(self, rel: str, source: str, tokens: Sequence[Token], names: set[str]) -> None:
        if not names:
            return
        for i, token in enumerate(tokens):
            if token.kind == "ident" and token.value in names and i + 1 < len(tokens) and tokens[i + 1].value == "=":
                stop = next((j for j in range(i + 2, min(len(tokens), i + 40)) if tokens[j].value in {";", ","}), None)
                if stop is not None:
                    self.add_arg(rel, source, Arg(tuple(tokens[i + 2:stop])), "suspected_ui")

    def scan_matrix(self, tokens: Sequence[Token], name: str) -> list[list[Arg]]:
        left = next((i for i, token in enumerate(tokens) if token.kind == "ident" and token.value == name), None)
        if left is None:
            return []
        brace = next((i for i in range(left + 1, min(len(tokens), left + 20)) if tokens[i].value == "{"), None)
        if brace is None:
            return []
        depth = 0
        right = None
        for i in range(brace, len(tokens)):
            if tokens[i].value == "{":
                depth += 1
            elif tokens[i].value == "}":
                depth -= 1
                if depth == 0:
                    right = i
                    break
        if right is None:
            return []
        rows: list[list[Arg]] = []
        for row in array_items(tokens[brace:right + 1]):
            rows.append(array_items(row.tokens))
        return rows

    def scan_matrix_columns(self, rel: str, source: str, tokens: Sequence[Token], name: str, cols: set[int]) -> None:
        for row in self.scan_matrix(tokens, name):
            for idx in sorted(cols):
                if idx < len(row):
                    self.add_arg(rel, source, row[idx], "suspected_ui")

    def scan_matrix_value_pairs(self, rel: str, source: str, tokens: Sequence[Token], name: str) -> None:
        for row in self.scan_matrix(tokens, name):
            if not row:
                continue
            self.add_arg(rel, source, row[0], "suspected_ui")
            for idx in range(1, len(row), 2):
                self.add_arg(rel, source, row[idx], "suspected_ui")

    def scan_result_arrays(self, rel: str, source: str, tokens: Sequence[Token]) -> None:
        # Arrays of {machine code, player message}: the second literal is display text.
        for i, token in enumerate(tokens):
            if token.value != "{" or i + 3 >= len(tokens):
                continue
            if tokens[i + 1].kind == "string" and tokens[i + 2].value == "," and tokens[i + 3].kind == "string":
                self.add(rel, tokens[i + 3], tokens[i + 3].value, "suspected_ui")


    def scan_display_literals(self, rel: str, source: str, tokens: Sequence[Token], category: str) -> None:
        dynamic_positions: set[int] = set()
        for i, token in enumerate(tokens):
            if token.kind != "string":
                continue
            near = [t.value for t in tokens[max(0, i - 3):min(len(tokens), i + 4)]]
            if "+" in near or "?" in near or ":" in near:
                dynamic_positions.add(i)
        for i, token in enumerate(tokens):
            if token.kind != "string":
                continue
            if i in dynamic_positions or looks_technical(token.value):
                continue
            self.add(rel, token, token.value, category)
        self.scan_dynamic_expressions(rel, source, tokens)

    def scan_central_text(self, rel: str, source: str, tokens: Sequence[Token], calls: Sequence[Call]) -> None:
        self.scan_dynamic_expressions(rel, source, tokens)
        dynamic_positions = self._dynamic_string_positions(tokens)
        for i, token in enumerate(tokens):
            if token.kind != "string" or i in dynamic_positions or looks_technical(token.value):
                continue
            if token.value in {"null", "true", "false"}:
                continue
            prev = tokens[max(0, i - 3):i]
            if any(t.value in {"FIX_UPDATE", "FIX_RETRY", "FIX_ANYWAY", "FIX_NONE"} for t in prev):
                continue
            if self._literal_is_code_value(tokens, i):
                continue
            self.add(rel, token, token.value, "suspected_ui")

    @staticmethod
    def _literal_is_code_value(tokens: Sequence[Token], index: int) -> bool:
        # Skip equality, switch, map-key and preference-key operands. These are
        # machine values even when they happen to look like an English word.
        boundary = {"(", ",", ";", "{", "}", "=", "?", ":"}
        j = index - 1
        while j >= 0 and index - j <= 12:
            token = tokens[j]
            if token.value in boundary and token.value not in {"(", "="}:
                break
            if token.kind == "ident" and token.value in {
                "equals", "equalsIgnoreCase", "startsWith", "endsWith", "contains",
                "containsKey", "get", "getString", "getInt", "getBoolean", "getLong",
                "has", "remove", "case", "put", "getOrDefault",
            }:
                return True
            if token.value == "." and j > 0 and tokens[j - 1].kind == "ident":
                if tokens[j - 1].value in {"key", "name", "id", "tag", "code", "type", "field", "action", "mode"}:
                    return True
            j -= 1
        return False

    def _dynamic_string_positions(self, tokens: Sequence[Token]) -> set[int]:
        out: set[int] = set()
        for i, token in enumerate(tokens):
            if token.kind != "string":
                continue
            left = tokens[i - 1].value if i else ""
            right = tokens[i + 1].value if i + 1 < len(tokens) else ""
            if left in {"+", "?", ":"} or right in {"+", "?", ":"}:
                out.add(i)
            for j in range(max(0, i - 8), i):
                if tokens[j].value in {"format", "append"}:
                    out.add(i)
                    break
        return out

    def scan_dynamic_expressions(self, rel: str, source: str, tokens: Sequence[Token]) -> None:
        # String.format templates and StringBuilder.append fragments.
        for i, token in enumerate(tokens):
            if token.kind != "ident" or i + 1 >= len(tokens) or tokens[i + 1].value != "(":
                continue
            if token.value not in {"format", "append"}:
                continue
            if token.value == "format" and (i == 0 or tokens[i - 1].value != "."):
                continue
            depth = 0
            end = len(tokens)
            for j in range(i + 1, len(tokens)):
                if tokens[j].value == "(":
                    depth += 1
                elif tokens[j].value == ")":
                    depth -= 1
                    if depth == 0:
                        end = j
                        break
            args = split_top_level(tokens[i + 2:end])
            if args and has_string(args[0].tokens):
                self.add(rel, args[0].tokens[0], raw_expr(source, args[0].tokens), "dynamic_ui")
        # Return and assignment expressions that assemble display text.
        i = 0
        while i < len(tokens):
            if tokens[i].value in {"return", "="}:
                start = i + 1
                depth = 0
                end = start
                while end < len(tokens):
                    token = tokens[end]
                    val = token.value
                    if token.kind == "punct":
                        if val in "([{":
                            depth += 1
                        elif val in ")]}":
                            if depth == 0:
                                break
                            depth -= 1
                        if depth == 0 and val in {";", ","}:
                            break
                    end += 1
                expr = tokens[start:end]
                # Array initializers and format calls are handled as their display
                # templates above, avoiding a second whole-expression entry.
                if is_localized_getstring(expr):
                    self.add_getstring_arguments(rel, source, expr, "dynamic_ui")
                elif has_string(expr) and is_dynamic(expr) and not any(t.value == "format" for t in expr) and not any(t.value == "new" and j + 1 < len(expr) and expr[j + 1].value == "String" for j, t in enumerate(expr)):
                    self.add(rel, expr[0], raw_expr(source, expr), "dynamic_ui")
                i = max(i + 1, end)
            else:
                i += 1

    def scan_arrays(self, rel: str, name: str, source: str, tokens: Sequence[Token]) -> None:
        for array_name in DISPLAY_ARRAYS.get(name, ()):
            self.add_array(rel, source, tokens, array_name)
        if name == "DriverFetch.java":
            rows = self.scan_matrix(tokens, "REPOS")
            for row in rows:
                if len(row) > 1:
                    self.add_arg(rel, source, row[1], "suspected_ui")

    def run(self) -> Audit:
        java_files = sorted((self.root / JAVA_ROOT).rglob("*.java"))
        xml_files = sorted((self.root / RES_ROOT).rglob("*.xml"))
        for path in java_files:
            self.scan_java(path)
        for path in xml_files:
            self.scan_xml(path)
        findings = sorted(self._findings.values(), key=lambda f: (f.file, f.line, f.col, f.category, f.text))
        return Audit(findings, len(java_files), len(xml_files))

    def scan_xml(self, path: Path) -> None:
        import xml.parsers.expat

        rel = path.relative_to(self.root).as_posix()
        data = path.read_bytes()
        parser = xml.parsers.expat.ParserCreate()
        stack: list[tuple[str, dict[str, object] | None]] = []
        captures: list[tuple[int, int, str]] = []

        def start(name: str, attrs: dict[str, str]) -> None:
            line, col = parser.CurrentLineNumber, parser.CurrentColumnNumber + 1
            for key in ("text", "hint", "title", "summary", "contentDescription", "label"):
                value = attrs.get(f"android:{key}")
                if value and not value.startswith("@") and not looks_technical(value):
                    captures.append((line, col, value))
            parent = stack[-1][0] if stack else ""
            buf: dict[str, object] | None = None
            if name == "string" and parent == "resources" and not rel.startswith("app/src/main/res/values"):
                buf = {"line": line, "col": col, "parts": []}
            elif name == "item" and parent in {"plurals", "string-array"}:
                buf = {"line": line, "col": col, "parts": []}
            stack.append((name, buf))

        def chars(data_text: str) -> None:
            for _name, buf in reversed(stack):
                if buf is not None:
                    parts = buf["parts"]
                    assert isinstance(parts, list)
                    parts.append(data_text)
                    return

        def end(name: str) -> None:
            if not stack:
                return
            _name, buf = stack.pop()
            if buf is not None:
                parts = buf["parts"]
                assert isinstance(parts, list)
                value = "".join(parts).strip()
                if value and not value.startswith("@") and not looks_technical(value):
                    captures.append((int(buf["line"]), int(buf["col"]), value))

        parser.StartElementHandler = start
        parser.CharacterDataHandler = chars
        parser.EndElementHandler = end
        try:
            parser.Parse(data, True)
        except xml.parsers.expat.ExpatError:
            return
        for line, col, text in captures:
            self.add(rel, (line, col), text, "confirmed_ui")


def text_stats(findings: Sequence[Finding]) -> tuple[int, int, int]:
    texts = {f.text for f in findings}
    return len(texts), sum(len(f.text) for f in findings), sum(len(t) for t in texts)


def package_of(file: str) -> str:
    prefix = "app/src/main/java/dev/peanuts/"
    if file.startswith(prefix):
        rest = file[len(prefix):]
        parts = rest.split("/")
        return "dev.peanuts." + ".".join(parts[:-1]) if len(parts) > 1 else "dev.peanuts"
    if file.startswith("app/src/main/res/"):
        return "res/xml"
    return "other"


def render_report(audit: Audit, out_path: Path) -> str:
    findings = audit.findings
    unique_all = {f.text for f in findings}
    lines = [
        "Hardcoded-string audit",
        f"Files scanned: {audit.files_java} Java, {audit.files_xml} XML",
        f"Occurrences: {len(findings)}; unique texts: {len(unique_all)}; occurrence characters: {sum(len(f.text) for f in findings)}; unique characters: {sum(len(t) for t in unique_all)}",
        "",
        "By category",
        f"{'category':<16} {'occurrences':>11} {'unique':>8} {'chars':>9} {'unique chars':>12}",
    ]
    for category in CATEGORIES:
        subset = [f for f in findings if f.category == category]
        unique, chars, unique_chars = text_stats(subset)
        lines.append(f"{category:<16} {len(subset):>11} {unique:>8} {chars:>9} {unique_chars:>12}")
    lines.extend(["", "By package"])
    groups: dict[str, list[Finding]] = defaultdict(list)
    for finding in findings:
        groups[package_of(finding.file)].append(finding)
    for package, subset in sorted(groups.items(), key=lambda item: (-len(item[1]), item[0])):
        unique, chars, _ = text_stats(subset)
        lines.append(f"{package:<32} occurrences={len(subset):>5} unique={unique:>5} chars={chars:>7}")
    lines.extend(["", "Top 20 files"])
    counts = Counter(f.file for f in findings)
    for file, count in sorted(counts.items(), key=lambda item: (-item[1], item[0]))[:20]:
        lines.append(f"{count:>5}  {file}")
    lines.extend(["", f"Inventory: {out_path} ({len(findings)} entries)"])
    return "\n".join(lines)


def main(argv: Sequence[str] | None = None) -> int:
    default_root = Path(__file__).resolve().parents[2]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=default_root, help="project root (default: repository root)")
    parser.add_argument("--out", type=Path, default=None, help="inventory path (default: tools/i18n/inventory.json under root)")
    ns = parser.parse_args(argv)
    root = ns.root.resolve()
    out_path = (ns.out if ns.out is not None else root / "tools/i18n/inventory.json").resolve()
    if not (root / JAVA_ROOT).is_dir():
        parser.error(f"not a project root: {root}")
    auditor = Auditor(root)
    audit = auditor.run()
    out_path.parent.mkdir(parents=True, exist_ok=True)
    payload = [
        {"file": f.file, "line": f.line, "column": f.col, "text": f.text, "category": f.category}
        for f in audit.findings
    ]
    out_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(render_report(audit, out_path))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

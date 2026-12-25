#!/usr/bin/env python3
"""Compare Jacotest elapsed times: HotSpot vs Jacobin.

Usage: compare_et.py [hotspot.log] [jacobin.log] [output.csv]

Only test cases that PASSED in Jacobin are reported. If the same test case
timed out under HotSpot, the Hotspot ET column says TIMEOUT.
The last column is Jacobin ET / Hotspot ET (blank when Hotspot has no ET).
"""
import csv
import re
import sys

# "\t name ... 269 msec" | "\t name ... 3.460 sec" | "\t name ... 00:02:01.355"
RESULT_RE = re.compile(r"^\s+(\S+)\s+\.\.\.\s+(.+?)\s*$")
HMS_RE = re.compile(r"^(\d+):(\d+):(\d+(?:\.\d+)?)$")
UNIT_RE = re.compile(r"^(\d+(?:\.\d+)?)\s*(msec|sec|min|usec|nsec)$")
UNIT_SCALE = {"nsec": 1e-9, "usec": 1e-6, "msec": 1e-3, "sec": 1.0, "min": 60.0}


def to_seconds(text):
    """Convert a Jacotest duration string to seconds (float), or None."""
    m = HMS_RE.match(text)
    if m:
        return int(m.group(1)) * 3600 + int(m.group(2)) * 60 + float(m.group(3))
    m = UNIT_RE.match(text)
    if m:
        return float(m.group(1)) * UNIT_SCALE[m.group(2)]
    return None


def parse_log(path):
    """Return (passed: {name: seconds}, timeouts: set[name])."""
    passed, timeouts = {}, set()
    section = None
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            s = line.rstrip("\n")
            if s.startswith("Success in"):
                section = "success"
                continue
            if s.startswith("Timeout errors"):  # "Timeout errors:" / "... in N test cases"
                section = "timeout"
                continue
            if s.startswith("No Execution timeout"):
                section = None
                continue
            if s.startswith("Execution failure") or s.startswith("No Execution failure") \
                    or s.startswith("Elapsed time"):
                section = None
                continue
            if section == "success":
                m = RESULT_RE.match(s)
                if m:
                    secs = to_seconds(m.group(2))
                    if secs is not None:
                        passed[m.group(1)] = secs
            elif section == "timeout":
                if s.startswith((" ", "\t")) and s.strip():
                    timeouts.add(s.strip().split()[0])
    return passed, timeouts


def fmt(secs):
    return f"{secs:.3f}"


def main():
    hot_path = sys.argv[1] if len(sys.argv) > 1 else "hotspot.txt"
    jac_path = sys.argv[2] if len(sys.argv) > 2 else "jacobin.txt"
    out_path = sys.argv[3] if len(sys.argv) > 3 else "et_comparison.csv"

    hot_pass, hot_timeouts = parse_log(hot_path)
    jac_pass, _ = parse_log(jac_path)

    rows = 0
    with open(out_path, "w", newline="", encoding="utf-8") as out:
        w = csv.writer(out, lineterminator="\n")
        w.writerow(["Test Case", "Hotspot ET (s)", "Jacobin ET (s)", "Ratio (Jacobin/Hotspot)"])
        for name, jsecs in jac_pass.items():  # keeps Jacobin log order
            ratio = ""  # blank unless Hotspot has a usable elapsed time
            if name in hot_pass:
                hot = fmt(hot_pass[name])
                if hot_pass[name] > 0:
                    ratio = f"{jsecs / hot_pass[name]:.2f}"
            elif name in hot_timeouts:
                hot = "TIMEOUT"
            else:
                hot = "UNKNOWN"  # not a Hotspot success or timeout (failed or not run)
            w.writerow([name, hot, fmt(jsecs), ratio])
            rows += 1

    print(f"Wrote {rows} rows to {out_path}", file=sys.stderr)
    print(f"  Hotspot: {len(hot_pass)} passed, {len(hot_timeouts)} timed out", file=sys.stderr)
    print(f"  Jacobin: {len(jac_pass)} passed", file=sys.stderr)


if __name__ == "__main__":
    main()

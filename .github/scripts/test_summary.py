"""Writes the test execution summary shown on the GitHub Actions run page.

Usage: python3 test_summary.py [report-root]     (report-root defaults to "target")

Reads the Cucumber JSON, Failsafe and Surefire reports. TEST_OUTCOME must be the outcome of the
Maven step: reports alone never produce a SUCCESS status. Only counts are written, never error
text, so report contents cannot leak into the summary.
"""
import json
import math
import os
import sys
import xml.etree.ElementTree as ET
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path

# Same default as the "Build and run selected tests" workflow step.
DEFAULT_TAGS = "@Regression"

PROJECT = Path(__file__).resolve().parents[2]

# Most serious first: a scenario takes the most serious status among its steps and hooks.
SEVERITY = ["failed", "ambiguous", "undefined", "pending", "unknown", "skipped", "passed"]

READ_ERRORS = (OSError, ValueError, KeyError, TypeError, AttributeError, ET.ParseError)


def scenario_status(elements):
    statuses = set()
    for element in elements:
        for key in ("before", "steps", "after"):
            for item in element.get(key, []):
                hooks = item.get("before", []) + item.get("after", [])
                for part in [item] + hooks:
                    status = part.get("result", {}).get("status", "unknown")
                    statuses.add(status if status in SEVERITY else "unknown")
    return next((s for s in SEVERITY if s in statuses), "unknown")


def parse_start(value):
    """Returns a UTC datetime, or None when the value is not a complete ISO 8601 timestamp."""
    try:
        start = datetime.fromisoformat(value.replace("Z", "+00:00"))
        return start.astimezone(timezone.utc) if start.tzinfo else None
    except (AttributeError, TypeError, ValueError, OverflowError):
        return None


def read_cucumber(path):
    """Returns (scenario counts by status, start time of each scenario or None if unreadable)."""
    counts, starts = Counter(), []
    for feature in json.loads(path.read_text(encoding="utf-8")):
        background = []
        for element in feature["elements"]:
            # Background steps are a separate entry placed before the scenario they belong to.
            if element["type"] == "background":
                background = [element]
                continue
            counts[scenario_status(background + [element])] += 1
            background = []
            starts.append(parse_start(element.get("start_timestamp")))
    return counts, starts


def parse_seconds(value):
    """Returns the seconds as a number, or None when they are missing or not usable."""
    try:
        seconds = float(value.replace(",", ""))
    except (AttributeError, ValueError):
        return None
    return seconds if math.isfinite(seconds) and seconds >= 0 else None


def read_suites(folder):
    """Returns summed (total, failed, skipped, seconds or None) from a folder's TEST-*.xml files."""
    files = sorted(folder.glob("TEST-*.xml"))
    if not files:
        raise FileNotFoundError(folder)
    total = failed = skipped = 0
    times = []
    for file in files:
        suite = ET.parse(file).getroot()
        total += int(suite.attrib["tests"])
        failed += int(suite.attrib["failures"]) + int(suite.attrib["errors"])
        skipped += int(suite.attrib["skipped"])
        times.append(parse_seconds(suite.get("time")))
    return total, failed, skipped, None if None in times else sum(times)


def expected_unit_classes(project):
    """Returns the test classes selected by the Surefire <includes> patterns in pom.xml."""
    source = project / "src" / "test" / "java"
    classes = set()
    for plugin in ET.parse(project / "pom.xml").getroot().findall(".//{*}plugin"):
        if plugin.findtext("{*}artifactId") != "maven-surefire-plugin":
            continue
        if plugin.findall(".//{*}exclude"):
            raise ValueError("Surefire excludes are not supported by this check")
        for include in plugin.findall("{*}configuration/{*}includes/{*}include"):
            for file in source.glob(include.text.strip()):
                classes.add(".".join(file.relative_to(source).with_suffix("").parts))
    if not classes:
        raise ValueError("no unit test classes found")
    return classes


def check_unit_reports(folder, project, notes):
    """Adds a note when a unit test class has no report, or when that cannot be checked."""
    try:
        expected = expected_unit_classes(project)
    except (*READ_ERRORS, NotImplementedError):
        notes.append("Unit test results may be incomplete: the expected test classes could not be determined.")
        return
    missing = sorted(name for name in expected if not (folder / f"TEST-{name}.xml").is_file())
    if missing:
        notes.append(f"Unit test results are incomplete: {len(missing)} of {len(expected)} expected reports "
                     f"are missing ({', '.join(code(name) for name in missing)}).")


def attempt(read, path, label, notes):
    """Returns the report data, or None plus a note when it is missing or unreadable."""
    try:
        return read(path)
    except FileNotFoundError:
        notes.append(f"{label} could not be determined: no report was found.")
    except READ_ERRORS:
        notes.append(f"{label} could not be determined: the report is incomplete or unreadable.")
    return None


def overall_status(outcome, failures, notes):
    if outcome == "skipped":
        return "FAILURE", "The tests did not run because an earlier step failed."
    if outcome == "cancelled":
        return "FAILURE", "The test run was cancelled before it finished."
    if outcome == "failure":
        if failures:
            return "FAILURE", "One or more tests did not pass."
        return "FAILURE", "The Maven step failed. See its log for the cause."
    if failures:
        return "FAILURE", "The reports contain tests that did not pass."
    if outcome != "success" or notes:
        return "UNDETERMINED", "The results could not be fully confirmed."
    return "SUCCESS", "Maven succeeded and all reports were read."


def code(text):
    """Shows text literally, so tag expressions and branch names cannot add Markdown or HTML."""
    safe = "".join(c if c.isalnum() or c in " @-" else f"&#{ord(c)};" for c in " ".join(text.split()))
    return f"<code>{safe}</code>"


def table(header, rows):
    lines = [f"| {header[0]} | {header[1]} |", "| :--- | :--- |"]
    return lines + [f"| {name} | {value} |" for name, value in rows] + [""]


def format_duration(seconds):
    minutes, secs = divmod(round(seconds), 60)
    hours, minutes = divmod(minutes, 60)
    return f"{hours}h {minutes}m {secs}s" if hours else f"{minutes}m {secs}s"


def build_summary(root, env, project=PROJECT):
    notes = []
    unknown = "Not determined"

    cucumber = attempt(read_cucumber, root / "cucumber-reports" / "Cucumber.json", "Cucumber results", notes)
    failsafe = attempt(read_suites, root / "failsafe-reports", "Failsafe results", notes)
    unit = attempt(read_suites, root / "surefire-reports", "Unit test results", notes)

    failures = 0
    started = None
    scenario_rows = [(n, unknown) for n in
                     ("Total scenarios", "Passed", "Failed", "Skipped", "Pending or undefined")]
    if cucumber:
        counts, starts = cucumber
        total = sum(counts.values())
        failed = counts["failed"] + counts["ambiguous"]
        unfinished = counts["pending"] + counts["undefined"]
        failures += failed + unfinished
        scenario_rows = [("Total scenarios", total), ("Passed", counts["passed"]), ("Failed", failed),
                         ("Skipped", counts["skipped"]), ("Pending or undefined", unfinished)]
        if counts["unknown"]:
            scenario_rows.append(("Unknown status", counts["unknown"]))
            notes.append("Some scenarios have no recognisable status.")
        if total == 0:
            notes.append("No scenarios ran. Check the tag expression, including its letter case.")
        elif counts["passed"] == 0:
            notes.append("No scenarios passed.")
        if None in starts:
            notes.append("The start time could not be determined: a scenario timestamp is missing or unreadable.")
        else:
            started = min(starts, default=None)
        if failsafe and failsafe[0] != total:
            notes.append(f"Scenario counts may be incomplete: Cucumber reported {total}, Failsafe reported {failsafe[0]}.")
    if failsafe:
        failures += failsafe[1]
        if failsafe[3] is None:
            notes.append("Cucumber duration could not be determined: the reported time is missing or unreadable.")
    has_duration = failsafe and failsafe[3] is not None
    scenario_rows.append(("Duration", format_duration(failsafe[3]) if has_duration else unknown))

    unit_rows = [(n, unknown) for n in ("Total unit tests", "Passed", "Failed", "Skipped")]
    if unit:
        total, failed, skipped, _ = unit
        failures += failed
        unit_rows = [("Total unit tests", total), ("Passed", total - failed - skipped),
                     ("Failed", failed), ("Skipped", skipped)]
        if total == 0:
            notes.append("No unit tests ran.")
        check_unit_reports(root / "surefire-reports", project, notes)

    status, reason = overall_status(env.get("TEST_OUTCOME", ""), failures, notes)

    if started:
        timestamp = f"{started:%Y-%m-%d %H:%M:%S} UTC"
    else:
        timestamp = f"{datetime.now(timezone.utc):%Y-%m-%d %H:%M:%S} UTC (summary time; test start not available)"

    lines = ["## Test Execution Summary", "", f"**Overall status: {status}**. {reason}", ""]
    lines += table(("Execution details", "Value"), [
        ("Workflow", code(env.get("GITHUB_WORKFLOW") or unknown)),
        ("Branch", code(env.get("GITHUB_HEAD_REF") or env.get("GITHUB_REF_NAME") or unknown)),
        ("Commit SHA", code(env.get("GITHUB_SHA") or unknown)),
        ("Cucumber tags", code(env.get("CUCUMBER_TAGS", "").strip() or DEFAULT_TAGS)),
        ("Execution timestamp", timestamp),
    ])
    lines += table(("Cucumber results", "Count"), scenario_rows)
    lines += table(("Unit test results", "Count"), unit_rows)
    if notes:
        lines += ["**Notes**", ""] + [f"- {note}" for note in notes] + [""]
    lines += ["Detailed HTML reports are in the **Artifacts** section of this run.", ""]
    return "\n".join(lines)


def main():
    root = Path(sys.argv[1] if len(sys.argv) > 1 else "target")
    summary = build_summary(root, os.environ)
    destination = os.environ.get("GITHUB_STEP_SUMMARY")
    if destination:
        with open(destination, "a", encoding="utf-8") as file:
            file.write(summary)
    else:
        print(summary)


if __name__ == "__main__":
    main()

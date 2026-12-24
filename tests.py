"""Runs the tests a change can affect: python tests.py [--since REF] [--versions 26.4.1,26.2] [--all] [--dry-run]"""
import argparse
import os
import subprocess
import sys

VERSIONS = ["1.21.11", "26.2", "26.3", "26.4.1"]
LOOKS = ["Look", "WorldLook", "ItemLook", "AnimationLook", "ViewLook", "ScreenLook", "Hud", "Held"]
MOVES = ["Pose", "Body", "Block", "Other"]
ALL = "all"

MAIN = "src/main/java/io/github/term4/cuttlefish/"
GAMETEST = "src/gametest/java/io/github/term4/cuttlefish/"

# first match wins; suites: "rules", "courses", ("checks", parts) or ALL
ROUTES = [
    (MAIN + "screen/", ["rules", ("checks", ["Screen", "ScreenLook"])]),
    (MAIN + "profile/", ["rules", ("checks", ["Screen"])]),
    (MAIN + "CuttlefishCommand.java", ["rules"]),
    ("src/main/resources/assets/cuttlefish/lang/", ["rules", ("checks", ["Screen", "ScreenLook"])]),
    ("src/main/resources/assets/", [("checks", LOOKS)]),
    (MAIN + "mixin/hud/", [("checks", ["Hud"])]),
    (MAIN + "mixin/look/", [("checks", LOOKS)]),
    (MAIN + "look/", [("checks", LOOKS)]),
    (MAIN + "mixin/hand/", ["rules", ("checks", ["Hand", "Held", "Click", "OldClick", "Mining"])]),
    (MAIN + "mixin/combat/", ["rules", ("checks", ["Hand", "Click", "OldClick"])]),
    (MAIN + "mixin/block/", ["courses", ("checks", ["Block", "Mining", "Placement"])]),
    (MAIN + "block/", ["courses", ("checks", ["Block", "Mining", "Placement"])]),
    (MAIN + "mixin/place/", [("checks", ["Placement"])]),
    (MAIN + "place/", [("checks", ["Placement"])]),
    (MAIN + "mixin/hook/", ["courses", ("checks", ["Other"])]),
    (MAIN + "hook/", ["courses", ("checks", ["Other"])]),
    (MAIN + "mixin/other/", ["rules", ("checks", ["Other"])]),
    (MAIN + "mixin/move/", ["rules", "courses", ("checks", MOVES)]),
    (MAIN + "mixin/sprint/", ["rules", "courses", ("checks", MOVES)]),
    (MAIN + "mixin/pose/", ["rules", "courses", ("checks", MOVES)]),
    (MAIN + "mixin/eye/", ["rules", "courses", ("checks", MOVES + ["ViewLook"])]),
    (MAIN + "move/", ["rules", "courses", ("checks", MOVES)]),
    (MAIN + "legacy/", ["rules", "courses", ("checks", MOVES)]),
    (GAMETEST + "check/Checks.java", [("checks", ALL)]),
    (GAMETEST + "check/ChecksGameTest.java", [("checks", ALL)]),
    (GAMETEST + "check/", "checks-file"),
    (GAMETEST + "link/TestServer.java", ["rules", ("checks", ALL)]),
    (GAMETEST + "link/", ["rules"]),
    (GAMETEST + "move/", ["courses"]),
    ("recorder/", ["courses"]),
    ("src/test/", []),
    ("README.md", None),
    ("tests.py", None),
    ("docs/", None),
]


def changed(since):
    out = subprocess.run(["git", "diff", "--name-only", since], capture_output=True, text=True, check=True).stdout.split()
    new = subprocess.run(["git", "ls-files", "--others", "--exclude-standard"], capture_output=True, text=True, check=True).stdout.split()
    return sorted(set(out + new))


def plan(files):
    """None: nothing to run. Else (rules, courses, checks parts or ALL); unit tests always run."""
    rules = courses = False
    parts = set()
    any_code = False
    for f in files:
        route = next((r for prefix, r in ROUTES if f.startswith(prefix)), ALL)
        if route is None:
            continue
        any_code = True
        if route == ALL:
            return True, True, ALL
        if route == "checks-file":
            name = os.path.basename(f).removesuffix(".java")
            route = [("checks", [name.removesuffix("Checks")])] if name.endswith("Checks") else [("checks", ALL)]
        for suite in route:
            if suite == "rules":
                rules = True
            elif suite == "courses":
                courses = True
            elif suite[1] == ALL:
                parts = ALL
            elif parts != ALL:
                parts.update(suite[1])
    if not any_code:
        return None
    return rules, courses, parts if parts == ALL else sorted(parts)


def gradle(*args, dry):
    cmd = (["gradlew.bat"] if os.name == "nt" else ["./gradlew"]) + list(args)
    print(">", " ".join(cmd), flush=True)
    return 0 if dry else subprocess.run(cmd, shell=os.name == "nt").returncode


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--since", default="HEAD", help="compare against this ref (default: uncommitted changes)")
    ap.add_argument("--versions", default=",".join(VERSIONS))
    ap.add_argument("--all", action="store_true", help="every suite")
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args()
    versions = a.versions.split(",")

    files = changed(a.since)
    picked = (True, True, ALL) if a.all else plan(files)
    print("changed:", *files, sep="\n  ")
    if picked is None:
        print("nothing to test")
        return 0
    rules, courses, parts = picked
    print("unit tests" + (", rules" if rules else "") + (", courses" if courses else "")
          + (", checks: " + (ALL if parts == ALL else ", ".join(parts)) if parts else ""))

    failed = []
    if gradle("--parallel", "--max-workers=6", *[f":{v}:test" for v in versions], "-q", dry=a.dry_run):
        failed.append("unit")
    # one client at a time: parallel clients starve each other into timeouts
    for v in versions:
        if rules and gradle(f":{v}:runClientRules", "-q", dry=a.dry_run):
            failed.append(f"{v} rules")
        if parts and gradle(f":{v}:runClientChecks", "-q", *([] if parts == ALL else [f"-Pchecks={','.join(parts)}"]), dry=a.dry_run):
            failed.append(f"{v} checks")
        if courses and gradle(f":{v}:runClientCourses", "-q", dry=a.dry_run):
            failed.append(f"{v} courses")
    print("failed: " + ", ".join(failed) if failed else "all passed")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())

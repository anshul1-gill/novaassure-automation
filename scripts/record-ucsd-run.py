#!/usr/bin/env python3
"""Archive the latest TestNG result and a compact, credential-free summary.

Run from the automation repository after Maven completes. Parameter values and
exception text are deliberately omitted from the JSON summary.
"""
import hashlib
import json
from pathlib import Path
import re
import shutil
import xml.etree.ElementTree as ET


def main():
    root = Path(__file__).resolve().parents[1]
    source = root / "target/surefire-reports/testng-results.xml"
    tree = ET.parse(source).getroot()
    suites = tree.findall("suite")
    if not suites or not all(s.get("name", "").startswith("UCSD") for s in suites):
        raise SystemExit("Latest result is not a UCSD suite; nothing archived")
    suite = suites[0]
    started = suite.get("started-at", "unknown")
    label = re.sub(r"[^A-Za-z0-9-]+", "-", started + "-" + suite.get("name", "run")).strip("-")
    destination = root / "reports/ucsd/runs" / label
    destination.mkdir(parents=True, exist_ok=True)
    cases = []
    configs = []
    for test in suite.findall("test"):
        for cls in test.findall("class"):
            for method in cls.findall("test-method"):
                item = {"class": cls.get("name"), "method": method.get("name"), "status": method.get("status")}
                if method.get("is-config") == "true":
                    configs.append(item)
                    continue
                parameters = [p.findtext("value", "") for p in method.findall("params/param")]
                item["variant"] = hashlib.sha256(json.dumps(parameters).encode()).hexdigest()[:12]
                cases.append(item)
    counts = {status: sum(c["status"] == status for c in cases) for status in ("PASS", "FAIL", "SKIP")}
    sources = {}
    for directory in (root / "src/main/java/com/dits/novaassure", root / "src/test/java/com/dits/novaassure/ucsd"):
        for path in [*directory.rglob("Republic*.java"), *directory.rglob("Ucsd*.java")]:
            sources[str(path.relative_to(root))] = hashlib.sha256(path.read_bytes()).hexdigest()
    report = {"suite": suite.get("name"), "started_at": started, "finished_at": suite.get("finished-at"),
              "total": len(cases), "counts": counts, "cases": cases, "configuration_results": configs,
              "source_sha256": sources}
    shutil.copy2(source, destination / "testng-results.xml")
    (destination / "summary.json").write_text(json.dumps(report, indent=2) + "\n")
    print(json.dumps({"archive": str(destination), "total": len(cases), "counts": counts}))


if __name__ == "__main__":
    main()

"""Краткая сводка по JUnit XML из build/test-results/test в формате Markdown."""

import glob
import xml.etree.ElementTree as ET

tests = failures = errors = skipped = 0

for path in glob.glob("build/test-results/test/TEST-*.xml"):
    root = ET.parse(path).getroot()
    tests += int(root.attrib.get("tests", 0))
    failures += int(root.attrib.get("failures", 0))
    errors += int(root.attrib.get("errors", 0))
    skipped += int(root.attrib.get("skipped", 0))

passed = tests - failures - errors - skipped

print("### Test results")
print()
if tests == 0:
    print("Tests did not produce a report.")
else:
    print("| Passed | Failed | Skipped | Total |")
    print("| ---: | ---: | ---: | ---: |")
    print(f"| {passed} | {failures + errors} | {skipped} | {tests} |")

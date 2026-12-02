#!/usr/bin/env python3
"""Fail if an APK carries Google Play Services, Firebase or Play Core code.

    check_foss_apk.py app.apk [more.apk ...]

Scans every classes*.dex (class descriptors are plain ASCII in the string
table) and the binary AndroidManifest.xml (strings may be UTF-16) for the
package prefixes below, and prints each hit. Exit 1 on any hit.
"""
import sys
import zipfile

PACKAGES = ("com.google.android.gms", "com.google.firebase", "com.google.android.play")


def needles():
    out = []
    for p in PACKAGES:
        for form in (p, p.replace(".", "/")):
            out.append((form, form.encode("ascii")))
            out.append((form + " (utf-16)", form.encode("utf-16-le")))
    return out


def scan(path):
    hits = []
    with zipfile.ZipFile(path) as z:
        for name in z.namelist():
            is_dex = name.startswith("classes") and name.endswith(".dex")
            if not (is_dex or name == "AndroidManifest.xml"):
                continue
            data = z.read(name)
            for label, needle in needles():
                n = data.count(needle)
                if n:
                    hits.append((name, label, n))
    return hits


def main(paths):
    bad = False
    for path in paths:
        hits = scan(path)
        if hits:
            bad = True
            print(f"FAIL {path}: Google libraries found")
            for name, label, n in hits:
                print(f"  {name}: {label} x{n}")
        else:
            print(f"ok   {path}: no gms / firebase / play classes in dex or manifest")
    return 1 if bad else 0


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit("usage: check_foss_apk.py app.apk [...]")
    sys.exit(main(sys.argv[1:]))

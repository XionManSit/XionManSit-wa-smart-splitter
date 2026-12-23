#!/usr/bin/env python3
"""Make metadata from an already signed APK. This script neither signs nor publishes."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess


def run(*args):
    return subprocess.check_output(args, text=True)


def field(output, pattern):
    match = re.search(pattern, output, re.MULTILINE)
    if match is None:
        raise SystemExit("Metadata APK tidak ditemukan: " + pattern)
    return match[1]


parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("apk", type=Path)
parser.add_argument("tag")
parser.add_argument("--cert-sha256", required=True, help="Fingerprint sertifikat resmi, bukan private key")
parser.add_argument("--sdk-build-tools", required=True, type=Path)
parser.add_argument("--output", required=True, type=Path)
parser.add_argument("--notes", type=Path, default=Path("RELEASE-NOTES.md"))
args = parser.parse_args()

expected = args.cert_sha256.lower()
if re.fullmatch(r"[0-9a-f]{64}", expected) is None:
    raise SystemExit("Fingerprint resmi harus berupa SHA-256.")
certs = run(str(args.sdk_build_tools / "apksigner"), "verify", "--print-certs", str(args.apk))
signers = re.findall(r"^Signer #[0-9]+ certificate SHA-256 digest: ([0-9a-f]+)$", certs, re.MULTILINE)
if signers != [expected] or "CN=Android Debug" in certs:
    raise SystemExit("Sertifikat signer APK bukan signer resmi non-debug.")
facts = run(str(args.sdk_build_tools / "aapt"), "dump", "badging", str(args.apk))
package = field(facts, r"^package: name='([^']+)'")
version = field(facts, r" versionName='([^']+)'")
code = int(field(facts, r" versionCode='([0-9]+)'"))
min_sdk = int(field(facts, r"^sdkVersion:'([0-9]+)'"))
if package != "io.github.wasmartsplitter" or min_sdk < 26 or code <= 0:
    raise SystemExit("Package ID, versionCode atau min SDK tidak sah.")
pattern = r"(0|[1-9][0-9]{0,4})\.(0|[1-9][0-9]{0,4})(?:\.(0|[1-9][0-9]{0,4}))?"
if not re.fullmatch(pattern, version) or not args.tag.startswith("v") or not re.fullmatch(pattern, args.tag[1:]):
    raise SystemExit("Versi APK atau tag bukan versi rilis stabil.")


def normalized(value):
    return tuple(int(p) for p in (value + ".0" * (2 - value.count("."))).split("."))


if normalized(version) != normalized(args.tag[1:]):
    raise SystemExit("Tag tidak sesuai dengan versi APK.")

name = f"XMS-WA-Smart-V{version}.apk"
if args.apk.name != name:
    raise SystemExit("Nama APK resmi yang diharapkan: " + name)
size = args.apk.stat().st_size
if not 0 < size <= 80 * 1024 * 1024:
    raise SystemExit("Ukuran APK di luar batas.")
with args.apk.open("rb") as stream:
    digest = hashlib.file_digest(stream, "sha256").hexdigest()
metadata = {
    "name": "XMS WA Smart",
    "packageId": package,
    "versionName": version,
    "versionCode": code,
    "minSdk": min_sdk,
    "apk": name,
    "url": "https://github.com/XionManSit/XionManSit-wa-smart-splitter/releases/download/" + args.tag + "/" + name,
    "size": size,
    "sha256": digest,
    "notes": args.notes.read_text(encoding="utf-8")[:3000],
}
args.output.mkdir(parents=True, exist_ok=True)
(args.output / "update.json").write_text(json.dumps(metadata, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
(args.output / "SHA256SUMS").write_text(f"{digest}  {name}\n", encoding="ascii")

#!/usr/bin/env bash
# Sign a prebuilt release APK with the existing authorized keystore.
set -euo pipefail
umask 077

if [ "$#" -ne 3 ]; then
  echo "Usage: $0 ANDROID_BUILD_TOOLS UNSIGNED.apk OUTPUT.apk" >&2
  exit 2
fi

tools=$1
unsigned=$2
output=$3
: "${XMS_RELEASE_KEYSTORE:?Set the private path to the owner keystore}"
: "${XMS_RELEASE_STORE_PASSWORD:?Keystore password is missing}"
: "${XMS_RELEASE_KEY_PASSWORD:?Key password is missing}"
: "${XMS_RELEASE_CERT_SHA256:?The public certificate SHA-256 fingerprint is missing}"

expected=$(printf '%s' "$XMS_RELEASE_CERT_SHA256" | tr '[:upper:]' '[:lower:]')
if [[ ! "$expected" =~ ^[0-9a-f]{64}$ ]] ||
    [ ! -s "$XMS_RELEASE_KEYSTORE" ] || [ ! -s "$unsigned" ] || [ -e "$output" ]; then
  echo "Fingerprint, keystore, unsigned APK, or output is invalid." >&2
  exit 1
fi

badging=$("$tools/aapt" dump badging "$unsigned")
if ! grep -q "^package: name='io.github.wasmartsplitter'" <<<"$badging" ||
    ! grep -qx "sdkVersion:'26'" <<<"$badging" ||
    grep -q '^application-debuggable' <<<"$badging"; then
  echo "The APK must be the non-debug XMS WA Smart package for Android 8+." >&2
  exit 1
fi
python3 - "$unsigned" "$expected" <<'PY'
import sys
from zipfile import ZipFile

with ZipFile(sys.argv[1]) as apk:
    pin = sys.argv[2].encode("ascii") + b"\0"
    if not any(pin in apk.read(name) for name in apk.namelist()
               if name.startswith("classes") and name.endswith(".dex")):
        raise SystemExit("Expected public certificate pin is absent from the release APK.")
PY

alias=${XMS_RELEASE_KEY_ALIAS:-xms-wa-smart-release}
certificate=$(keytool -exportcert -alias "$alias" -keystore "$XMS_RELEASE_KEYSTORE" \
  -storepass:env XMS_RELEASE_STORE_PASSWORD | sha256sum | cut -d ' ' -f1)
if [ "$certificate" != "$expected" ]; then
  echo "The keystore certificate does not match the owner fingerprint." >&2
  exit 1
fi

scratch=$(mktemp -d "$(dirname "$output")/.xms-apk-sign.XXXXXXXX")
trap 'rm -rf -- "$scratch"' EXIT
"$tools/zipalign" -c -P 16 4 "$unsigned"
"$tools/apksigner" sign --ks "$XMS_RELEASE_KEYSTORE" --ks-key-alias "$alias" \
  --ks-pass env:XMS_RELEASE_STORE_PASSWORD --key-pass env:XMS_RELEASE_KEY_PASSWORD \
  --min-sdk-version 26 --v1-signing-enabled false --v2-signing-enabled true \
  --v3-signing-enabled true --v4-signing-enabled false \
  --out "$scratch/verified.apk" "$unsigned"

report=$("$tools/apksigner" verify --print-certs "$scratch/verified.apk")
mapfile -t fingerprints < <(sed -nE 's/^Signer #[0-9]+ certificate SHA-256 digest: ([0-9a-f]{64})$/\1/p' <<<"$report")
if [ "${#fingerprints[@]}" -ne 1 ] || [ "${fingerprints[0]}" != "$expected" ] ||
    [[ "$report" == *"CN=Android Debug"* ]]; then
  echo "The signed APK does not have exactly the expected non-debug signer." >&2
  exit 1
fi

mv -- "$scratch/verified.apk" "$output"
printf 'PASS: signed APK verified against the owner public fingerprint %s\n' "$expected"

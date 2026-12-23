#!/usr/bin/env bash
set -euo pipefail
if [ "$#" -ne 3 ]; then
  echo "Usage: $0 ANDROID_BUILD_TOOLS BASELINE.apk CANDIDATE.apk" >&2
  exit 2
fi
tools=$1
old=$2
new=$3

signer() {
  local report
  report="$("$tools/apksigner" verify --print-certs "$1")"
  local fingerprints=()
  mapfile -t fingerprints < <(sed -nE 's/^Signer #[0-9]+ certificate SHA-256 digest: ([0-9a-f]{64})$/\1/p' <<< "$report")
  [ "${#fingerprints[@]}" -eq 1 ] || return 1
  printf '%s\n' "${fingerprints[0]}"
}

old_signer=$(signer "$old")
new_signer=$(signer "$new")
if [ "$old_signer" != "$new_signer" ]; then
  echo "Sertifikat signer kedua APK berbeda." >&2
  exit 1
fi

badging() { "$tools/aapt" dump badging "$1"; }
old_facts=$(badging "$old")
new_facts=$(badging "$new")
old_code=$(sed -nE "s/^package: name='io.github.wasmartsplitter' versionCode='([0-9]+)'.*/\1/p" <<< "$old_facts")
new_code=$(sed -nE "s/^package: name='io.github.wasmartsplitter' versionCode='([0-9]+)'.*/\1/p" <<< "$new_facts")
if ! [[ "$old_code" =~ ^[0-9]+$ && "$new_code" =~ ^[0-9]+$ ]] ||
    [ "$new_code" -le "$old_code" ]; then
  echo "Package ID tidak sah atau versionCode tidak naik." >&2
  exit 1
fi

printf 'PASS: package io.github.wasmartsplitter, versionCode %s -> %s, signer SHA-256 %s\n' \
  "$old_code" "$new_code" "$new_signer"

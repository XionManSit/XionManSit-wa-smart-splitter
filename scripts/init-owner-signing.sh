#!/usr/bin/env bash
# Run by XionManSit in a private, interactive terminal. Do not run in CI.
set -euo pipefail
umask 077

if [ "$#" -ne 1 ] || [ ! -t 0 ] || [ -n "${CI:-}" ]; then
  echo "Usage from an owner terminal: $0 /absolute/new/private/path" >&2
  exit 2
fi
case "$1" in /*) ;; *) echo "Use an absolute path outside any Git worktree." >&2; exit 2 ;; esac
mkdir -m 700 -- "$1"
cd -- "$1"
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "Refusing to generate a keystore inside a Git worktree." >&2
  exit 1
fi

keytool -genkeypair -storetype PKCS12 -keystore xms-wa-smart-release.p12 \
  -alias xms-wa-smart-release -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=XionManSit'
keytool -exportcert -keystore xms-wa-smart-release.p12 -alias xms-wa-smart-release -file xms-wa-smart-release.cer
sha256sum xms-wa-smart-release.cer | cut -d ' ' -f1 > certificate.sha256
openssl rand -hex 32 > archive-passphrase.txt
sha256sum xms-wa-smart-release.p12 > keystore.backup.sha256
printf 'Public certificate SHA-256: '
cat certificate.sha256
echo 'Protect the PKCS12 password and archive passphrase separately and verify your offline backup.'

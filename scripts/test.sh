#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
scratch="$(mktemp -d)"
trap 'rm -rf "$scratch"' EXIT
src=app/src/main/java/io/github/wasmartsplitter
javac --release 17 -encoding UTF-8 -d "$scratch" \
  "$src/MessageQueue.java" "$src/PhoneNumber.java" \
  "$src/OfficialIdentity.java" "$src/UpdatePolicy.java" tests/QueueChecks.java
java -cp "$scratch" io.github.wasmartsplitter.QueueChecks

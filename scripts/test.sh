#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
scratch="$(mktemp -d)"
trap 'rm -rf "$scratch"' EXIT
src=app/src/main/java/io/github/wasmartsplitter
javac --release 17 -encoding UTF-8 -d "$scratch" \
  "$src/MessageQueue.java" "$src/PhoneNumber.java" \
  "$src/OfficialIdentity.java" "$src/UpdatePolicy.java" "$src/UpdatePayload.java" \
  "$src/FloatingPolicy.java" "$src/AccessibilityPolicy.java" "$src/AutoSendPolicy.java" \
  "$src/DeliveryLog.java" "$src/FailureRecovery.java" "$src/SecureStore.java" \
  "$src/PageVisibility.java" "$src/LineNumbers.java" "$src/BubbleMath.java" \
  tests/QueueChecks.java tests/BlockerChecks.java tests/AccessibilityChecks.java tests/AutoSendChecks.java \
  tests/DeliveryChecks.java tests/FailureChecks.java tests/StoreChecks.java \
  tests/LayoutChecks.java tests/BubbleChecks.java
java -cp "$scratch" io.github.wasmartsplitter.QueueChecks
java -cp "$scratch" io.github.wasmartsplitter.BlockerChecks "$@"
java -cp "$scratch" io.github.wasmartsplitter.AccessibilityChecks
java -cp "$scratch" io.github.wasmartsplitter.AutoSendChecks
java -cp "$scratch" io.github.wasmartsplitter.DeliveryChecks
java -cp "$scratch" io.github.wasmartsplitter.FailureChecks
java -cp "$scratch" io.github.wasmartsplitter.StoreChecks
java -cp "$scratch" io.github.wasmartsplitter.LayoutChecks
java -cp "$scratch" io.github.wasmartsplitter.BubbleChecks

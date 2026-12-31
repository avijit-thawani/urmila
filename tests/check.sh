#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -d "$tmp" android/Snore.java android/Session.java tests/Check.java
java -ea -cp "$tmp" org.urmila.nudge.Check

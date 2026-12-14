#!/usr/bin/env bash
# Builds pack/mods/yp-fixes.jar from fixes/ (CI runs this before indexing the pack). Needs JDK 17+ (javac, jar).
# Reproducible: same source + same JDK = same bytes, so the pack only changes when the source does.
set -euo pipefail
cd "$(dirname "$0")"
JDK="${JAVA_HOME_25_X64:-${JAVA_HOME:-}}"; JAVAC="${JDK:+$JDK/bin/}javac"; JAR="${JDK:+$JDK/bin/}jar"
FORGE=1.7.10-10.13.4.1614-1.7.10
LIB=/tmp/forge-$FORGE-universal.jar
[ -f "$LIB" ] || curl -fsSL -o "$LIB" "https://maven.minecraftforge.net/net/minecraftforge/forge/$FORGE/forge-$FORGE-universal.jar"
OUT=$(mktemp -d)
"$JAVAC" --release 8 -nowarn -cp "$LIB" -d "$OUT" $(find src -name '*.java' | sort)
cp mcmod.info "$OUT/"
find "$OUT" -exec touch -d 2026-01-01T00:00:00Z {} +
rm -f ../pack/mods/yp-fixes.jar
"$JAR" --create --date=2026-01-01T00:00:00Z --no-manifest --file ../pack/mods/yp-fixes.jar -C "$OUT" .
rm -rf "$OUT"
echo "built pack/mods/yp-fixes.jar"

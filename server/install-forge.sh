#!/usr/bin/env bash
# One-time: installs a Forge 1.7.10-10.13.4.1614 server into the current folder.
# Usage: bash install-forge.sh [path-to-java]   (any Java 8+ works for the installer)
set -euo pipefail
JAVA="${1:-java}"
FORGE="1.7.10-10.13.4.1614-1.7.10"
if [ -f "forge-${FORGE}-universal.jar" ]; then echo "Forge already installed"; exit 0; fi

# Vanilla server jar straight from Mojang (the 1.7.10 installer's own URL is dead)
if [ ! -f minecraft_server.1.7.10.jar ]; then
  url=$(curl -fsSL https://piston-meta.mojang.com/mc/game/version_manifest_v2.json \
        | python3 -c 'import json,sys; print(next(v["url"] for v in json.load(sys.stdin)["versions"] if v["id"]=="1.7.10"))')
  srv=$(curl -fsSL "$url" | python3 -c 'import json,sys; print(json.load(sys.stdin)["downloads"]["server"]["url"])')
  curl -fsSL -o minecraft_server.1.7.10.jar "$srv"
fi

curl -fsSL -o forge-installer.jar \
  "https://maven.minecraftforge.net/net/minecraftforge/forge/${FORGE}/forge-${FORGE}-installer.jar"
"$JAVA" -jar forge-installer.jar --installServer
rm -f forge-installer.jar forge-installer.jar.log
ls -1

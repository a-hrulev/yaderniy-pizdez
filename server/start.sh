#!/usr/bin/env bash
# Starts the server. Every start first syncs mods/configs with the pack on GitHub.
#   JAVA=/path/to/java   (Java 17-25, e.g. Temurin 21)      MEM=6G
cd "$(dirname "$0")"
PACK_URL="${PACK_URL:-__PACK_URL__}"
JAVA="${JAVA:-java}"
MEM="${MEM:-6G}"
"$JAVA" -jar packwiz-installer-bootstrap.jar -g -s server "$PACK_URL" \
  || echo "WARNING: pack sync failed - starting with the files already present"
[ -f eula.txt ] || { echo "Accept the Minecraft EULA first: echo eula=true > eula.txt"; exit 1; }
exec "$JAVA" -Xms"$MEM" -Xmx"$MEM" @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui

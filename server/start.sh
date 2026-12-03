#!/usr/bin/env bash
# Starts the server. Every start first syncs mods/configs with the pack on GitHub.
# Запуск сервера. Перед каждым запуском моды и конфиги синхронизируются со сборкой на GitHub.
#   JAVA=/path/to/java   (Java 17-25, e.g. Temurin 21/25)    MEM=6G
#   JAVA_ARGS="-Dfml.queryResult=confirm"   one start only, after mods/blocks were removed from the pack
#                                           (один запуск, после удаления модов/блоков из сборки)
#   PACK_URL=.../test/pack/pack.toml        run a copy of the server on the test channel
#                                           (копия сервера на тестовом канале)
cd "$(dirname "$0")"
PACK_URL="${PACK_URL:-__PACK_URL__}"
JAVA="${JAVA:-java}"
MEM="${MEM:-6G}"
JAVA_ARGS="${JAVA_ARGS:-}"
"$JAVA" -jar packwiz-installer-bootstrap.jar -g -s server "$PACK_URL" \
  || echo "WARNING: pack sync failed - starting with the files already present / ВНИМАНИЕ: синхронизация не удалась - запуск с имеющимися файлами"
# new server: worlds are generated with RTG / новый сервер: мир генерируется RTG
[ -f server.properties ] || echo "level-type=RTG" > server.properties
[ -f eula.txt ] || { echo "Accept the Minecraft EULA first / Сначала примите EULA Minecraft:  echo eula=true > eula.txt"; exit 1; }
exec "$JAVA" -Xms"$MEM" -Xmx"$MEM" $JAVA_ARGS @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui

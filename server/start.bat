@echo off
chcp 65001 >nul
rem Starts the server. Every start first syncs mods/configs with the pack on GitHub.
rem Запуск сервера. Перед каждым запуском моды и конфиги синхронизируются со сборкой на GitHub.
rem   set JAVA=C:\path\to\java.exe   set MEM=6G
rem   set JAVA_ARGS=-Dfml.queryResult=confirm   one start only, after mods/blocks were removed from the pack
rem                                             (один запуск, после удаления модов/блоков из сборки)
rem   set PACK_URL=.../test/pack/pack.toml      run a copy of the server on the test channel
rem                                             (копия сервера на тестовом канале)
cd /d "%~dp0"
if "%PACK_URL%"=="" set PACK_URL=__PACK_URL__
if "%JAVA%"=="" set JAVA=java
if "%MEM%"=="" set MEM=6G
"%JAVA%" -jar packwiz-installer-bootstrap.jar -g -s server "%PACK_URL%" || echo WARNING: pack sync failed - starting with the files already present / ВНИМАНИЕ: синхронизация не удалась - запуск с имеющимися файлами
rem new server: worlds are generated with RTG / новый сервер: мир генерируется RTG
if not exist server.properties echo level-type=RTG> server.properties
if not exist eula.txt (echo Accept the Minecraft EULA first: create eula.txt containing eula=true / Сначала примите EULA: создайте eula.txt со строкой eula=true & pause & exit /b 1)
"%JAVA%" -Xms%MEM% -Xmx%MEM% %JAVA_ARGS% @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui
pause

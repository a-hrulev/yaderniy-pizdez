@echo off
chcp 65001 >nul
rem Starts the server. Every start first syncs mods/configs with the pack on GitHub.
rem   set JAVA=C:\path\to\java.exe   set MEM=6G
rem   set JAVA_ARGS=-Dfml.queryResult=confirm   one start only, after mods/blocks were removed from the pack
rem   set PACK_URL=.../test/pack/pack.toml      run a copy of the server on the test channel
cd /d "%~dp0"
if "%PACK_URL%"=="" set PACK_URL=__PACK_URL__
if "%JAVA%"=="" set JAVA=java
if "%MEM%"=="" set MEM=6G
"%JAVA%" -jar packwiz-installer-bootstrap.jar -g -s server "%PACK_URL%" || echo WARNING: pack sync failed - starting with the files already present
rem new world: pack server settings; whitelist; view-distance cap
"%JAVA%" -jar server.jar --prepare
if not exist eula.txt (echo Accept the Minecraft EULA first: create eula.txt containing eula=true & pause & exit /b 1)
"%JAVA%" -Xms%MEM% -Xmx%MEM% %JAVA_ARGS% @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui
pause

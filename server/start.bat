@echo off
rem Starts the server. Every start first syncs mods/configs with the pack on GitHub.
cd /d "%~dp0"
if "%PACK_URL%"=="" set PACK_URL=__PACK_URL__
if "%JAVA%"=="" set JAVA=java
if "%MEM%"=="" set MEM=6G
"%JAVA%" -jar packwiz-installer-bootstrap.jar -g -s server "%PACK_URL%" || echo WARNING: pack sync failed - starting with the files already present
if not exist eula.txt (echo Accept the Minecraft EULA first: create eula.txt containing eula=true & pause & exit /b 1)
"%JAVA%" -Xms%MEM% -Xmx%MEM% @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui
pause

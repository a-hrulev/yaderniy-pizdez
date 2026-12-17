# Yaderniy Pizdez

**English** · [Русский](README.ru.md)

Forge **1.7.10** modpack (~70 mods: HBM NTM, AE2, OpenComputers, Railcraft, Et Futurum, Pam's…) on the modern
1.7.10 stack: **Java 25 via lwjgl3ify**, UniMixins, Hodgepodge / ArchaicFix / CoreTweaks, **Angelica** (renderer +
shaders), ArchaicFix's **Phosphor** (lighting), **Modernity** resource pack. Shipped with [packwiz](https://packwiz.infra.link): every
Prism launch / server start pulls exactly what is in [`pack/`](pack) on `main`, verified by sha256.


## Play (Prism Launcher) — once
1. Download **`YaderniyPizdez-Prism.zip`** from [Releases → latest](../../releases/tag/latest).
2. Prism → *Add Instance* → *Import* → pick the zip. Prism suggests the zip's file name — set **Name** to
   `Yaderniy Pizdez`. Leave the icon alone: the instance brings the fox icon (`fox_legacy`).
3. Java **25**: *Edit → Settings → Java → Java installation → Download Java* → Java 25 (Adoptium/Temurin), select it.
4. Memory: *Edit → Settings → Java → Memory* — **4 GB** max is plenty; on an 8 GB PC don't go higher.
5. Launch. A small window syncs mods/configs first — that happens on every launch, nothing else to do.

The game is fully translated: *Options → Language → Русский*.

Something looks wrong? Go through the quick checklist in [TESTING.md](TESTING.md#1-quick-check).

## Settings and configs
| Kind | Files | What happens to your changes |
|---|---|---|
| **Pack rules** | everything in [`pack/config/`](pack/config) (except seeds) | Kept until the pack ships a new version of *that* file — then replaced. Change these in the repo, not in-game. |
| **Seeds** | `config/angelica-options.json` (list: `preserve` in [`mods.toml`](mods.toml)) | Installed only if missing. Yours forever after. |
| **Yours** | every other config, `options.txt`, keybinds | Never touched by the pack. |

- **In-game config GUI (Carbon Config):** in a world press **Numpad 0** (*Shift + Numpad 0* = mod list). No numpad?
  Rebind under *Options → Controls → Carbon Config*. Main menu: *Mods → mod → Config*. Most options need a restart.
- Carbon edits only **your** game. Gameplay rules (mobs, Et Futurum, HBM) are decided by the **server**: change the
  file in the repo's `pack/config/` and restart the server.
- **Video:** *Options → Video Settings* (Angelica). **Resource pack:** *Options → Resource Packs* (Modernity is on by default).
- **Inventory sorting** (InventoryBogoSorter): **middle-click** in any inventory or chest. More keys (sort outside
  GUIs, drop off into nearby chests, settings) under *Options → Controls → Inventory Bogo Sorter*.

## What the shipped configs do
- **Mobs — two phases** (`ESM.cfg`, `ZombieAwareness/`, `SpecialAI.cfg`):
  - **Days 1–31: easy warm-up** (`pack/config/`). Almost vanilla: the vanilla number of mobs, they have to **see** you
    (no sensing through walls), noise draws them only from ~19 blocks, no blood scent, no light hunting, no hordes, no
    TNT zombies, no burning explosions. Now and then a zombie that saw you digs through wood / dirt / glass, a creeper
    that saw you blasts the wall, and idle zombies break a door or a window.
  - **From day 32: hardcore** (`pack/hardcore/config/`). Mobs find you by **light, sound and smell**; within **16 blocks**
    they sense you through walls. Every zombie digs soft blocks bare-handed (any wood — planks, logs, fences, doors —
    wool, leaves, glass, dirt, sand); pickaxe zombies (~10%) also dig stone and cobblestone; ~9% light TNT next to you.
    Creepers blow a hole in the wall between you and them, and their explosions start fires. Idle zombies and creepers go
    for torches, doors, glass and beds. More spawns (ESM), no limit on how many mobs hunt you at once.
  - Both: **HBM reinforced stone / concrete / ducrete holds** (zombies never dig it, creeper explosions are too weak). No
    charged creepers, no ESM "hard days", no extra Zombie Awareness spawns, no blazes / wither skeletons in the Overworld.
  - **The switch** is done by the server launcher on a **server start** once the world's day counter passes 31 (sleeping
    counts) — after day 31 simply restart the server once; its console says `Mobs: HARDCORE`. Force a mode:
    `mobMode=easy` / `mobMode=hard` in `launcher.properties`, change the day with `hardcoreDay=31`. **Singleplayer** always
    uses the warm-up settings.
  - **Day count / longer or shorter warm-up (server):** `/warmup` shows the world day, when hardcore starts and the mode
    now (anyone can use it). Ops / the console: `/warmup add 15`, `/warmup remove 5`, `/warmup set 0` (extra warm-up days
    for this world; negative = shorter). Stored in `world/yp-warmup.properties` (`extraDays=15`, editable while the server
    is stopped); a new world starts from 31 again. Applies on the next server restart. Don't use `/time set` — it resets
    the day counter (`/time add` is fine, it moves it forward).
- **Skeletons shoot again:** Epic Siege Mod left naturally spawned skeletons with a melee AI next to the bow, so they
  mostly walked up and punched. The pack's own small mod (`mods/yp-fixes.jar`, source in [`fixes/`](fixes)) removes it.
- **Steel tools / armor are HBM's:** Railcraft's (same recipes, they won for the sword, shovel, axe and hoe) are off
  (`railcraft/items.cfg`). Railcraft recipes that HBM's hid: turbine blade = **3 steel plates** in a column, golden
  ticket = paper + **2** gold nuggets; Railcraft copper/lead/steel stairs and slabs take HBM's metal blocks (Railcraft's
  own can't be crafted). All in `yp-fixes.jar`. CI fails if an HBM item can't be crafted.
- **Death** (GraveStone): your items go into a grave at the death spot (plus a death note with the coordinates). XP is
  not kept — this 1.7.10 grave mod has no option for it; vanilla XP orbs still drop.
- **Et Futurum** (`etfuturum/`): no copper, deepslate/tuff, granite/diorite/andesite, netherite, crying obsidian, roses,
  raw ores, shulkers, elytra, geodes, fossils — nothing that competes with HBM's ores. Only affects **new** chunks.
- **Performance** (`archaicfix`, `coretweaks`, `hodgepodge`, `bugtorch/mixins`, `lwjgl3ify`): the overrides GT:NH 2.9
  uses with the same stack, including ArchaicFix's **Phosphor** lighting engine. Never add Lumi (crash with Phosphor;
  with Angelica it left chunks black).
- **Angelica seed:** *Multi-Draw Mode = Direct* (chunk flicker on Intel iGPUs, [Angelica#2338](https://github.com/GTNewHorizons/Angelica/issues/2338)),
  *Particle Batching = off* (Fancy Block Particles bug, [Angelica#2237](https://github.com/GTNewHorizons/Angelica/issues/2237)),
  **Entity Culling** and **Particle Culling = off**: Angelica ignores HBM's "always render" flag, so mushroom clouds
  vanished when their base was out of view.
- **HBM** (`hbm.cfg`): see below.

## HBM settings — [`pack/config/hbm.cfg`](pack/config/hbm.cfg)
Edit the file on GitHub → commit → clients get it on the next launch, the server on restart. Any other HBM key: copy
it from your game's `config/hbm.cfg` into the same category of this file. Client-only HBM toggles: `/ntmclient`.

| What | Category → key | Pack | HBM default |
|---|---|---|---|
| Bomb radii (Gadget, Little Boy, Fat Man, Ivy Mike, Tsar Bomba, missile, MIRV, Fatman launcher, N2) | `03_nukes` → `3.0x_…Radius` | default | 150, 120, 175, 250, 500, 100, 100, 35, 200 |
| Nuke block-breaking speed (ms per tick; 100 ≈ 2× faster, more lag) | `06_explosions` → `6.02_mk5BlastTime` | 50 | 50 |
| Fallout size (% of radius) / delay (ticks, lower = faster) | `06_explosions` → `6.03_falloutRange` / `6.04_falloutDelay` | 100 / 4 | 100 / 4 |
| Meteors / meteor showers | `05_meteors` → `5.00_enableMeteorStrikes` / `5.01_enableMeteorShowers` | true | true |
| Glyphid hives / infested structures | `12_mobs` → `12.G00_enableHives` / `12.I01_enableInfestation` | true | true |
| Mask Man / radiation elementals / FBI raids | `12_mobs` → `12.M00_enableMaskman` / `12.E00_enableMeltdownElementals` / `12.F00_enableFBIRaids` | true / true / false | same |
| Radiation sickness / chunk radiation / radiation kills plants | `13_radiation` → `RADIATION_00_enableContamination` / `RADIATION_01_enableChunkRads` / `RADWORLD_00_toggle` | true | true |
| Pollution (soot, smog, lead) | `16_pollution` → `POL_00_enablePollution` | true | true |
| **528 mode** (hard mode) | `528` → `enable528Mode` | false | false |
| ↳ 528 option that **breaks AE2** | `528` → `X528_enable528ExplosiveEnergistics` | **false** | true |
| Easier recipes ("Less Bullshit Mode"; add it to the file to use it) | `less bullshit mode` → `enableLessBullshitMode` | — | false |
| Post-impact sky (set false if it fights Darkerer) | `01_general` → `1.32_enableImpactWorldProvider` | true | true |


## Troubleshooting
| Problem | Fix |
|---|---|
| Launch fails at "pre-launch command" | Internet/GitHub down, or the URL is wrong: *Edit → Settings → Custom commands* must contain `…/main/pack/pack.toml`. |
| Chunks flicker / disappear | *Video Settings → Advanced → Multi-Draw Mode → Direct*. |
| Particles all over the screen | *Video Settings → Advanced → Particle Batching → off*. |
| Mushroom clouds disappear when you turn | *Video Settings → Performance → Entity Culling → off* and *Advanced → Particle Culling → off*. |
| Low FPS | Render distance 8–10, shaders off; pause Fancy Block Particles (key in *Options → Controls*) or remove it and Dynamic Surroundings. Max memory 4 GB, not more. |
| Chunks update late after explosions | *Video Settings → Performance → Always Defer Chunk Updates → off* (costs FPS). |
| Messed up a setting | Close the game, delete that file in the instance's `.minecraft/config/` (or `options.txt`). It comes back with defaults; pack configs come back from the pack on the next launch. |
| Mod settings I changed got reset | That file is a pack rule (table above) and the pack updated it. Change it in the repo. |
| "Missing blocks/items" prompt on world load | The pack removed a mod or items (e.g. Railcraft's steel tools). Back up the world, then confirm. Server (`server.jar`): type `fml confirm` in the console (with or without `/`), or put `jvmArgs=-Dfml.queryResult=confirm` in `launcher.properties` for one start (the panel's JVM flags work too). `start.sh`: `JAVA_ARGS=-Dfml.queryResult=confirm`. |
| Crash | Send `crash-reports/…txt` and `logs/fml-client-latest.log` via [mclo.gs](https://mclo.gs). |

## Server on a hosting panel (Acore Hosting and other Pterodactyl-style panels) — once
The panel starts `java -jar <jar file>`. Our **`server.jar`** (from [Releases → latest](../../releases/tag/latest)) does the
rest: on the first start it downloads Forge 1.7.10 + the server files, on every start it syncs mods/configs with the
pack, then starts the real server (lwjgl3ify, `@java9args.txt`). The panel console, stop button and commands work as usual.

1. Create a Minecraft server (any Java type). Free AcoreZero: 6 GB RAM, 10 GB disk — enough; renew it every 24 h.
2. **Stop** it. *Files*: delete everything in it (a fresh server has nothing to keep), then *Upload* `server.jar`.
3. *Startup*: **Docker image → Java 25** (or Java 21). If there is a **Server Jar File** field, it must say `server.jar`.
   Leave the memory and the start command alone.
4. **Start.** The first start downloads all mods (a few hundred MB) and takes a few minutes. When the panel asks about the **EULA**, accept.
   Panel doesn't ask (e.g. MineStrator) and the server stops after `You need to agree to the EULA`: *Files* → `eula.txt` →
   change to `eula=true`, save, **Start** again.
   Ready when the console shows `Done (…)! For help, type "help"`.
5. Join with the address and port from the panel's *Console/Network* page. Make yourself admin: join once, then `op <name>` in the console
   (offline mode: before the first join it would store the wrong UUID).

- **Pack server settings** ([server-defaults.properties](server/server-defaults.properties)), written into `server.properties`
  for a **new world**: RTG, hard (`difficulty=3`), flight allowed, 2 players, our motd, `online-mode=false` (unlicensed
  friends can join), `white-list=true`, `view-distance=24` (above vanilla's 20: the launcher enables ArchaicFix
  `raiseMaxRenderDistance` on the server), seed `4826673760895057785`. After the first start `server.properties` is yours
  (*Files*). Don't change `server-port`. **Packwiz never touches `server.properties`.**
- **Own seed:** put `level-seed=<number>` into `server.properties` **before the world is created** — the launcher keeps a
  non-empty seed and uses the pack's only when it's empty. Already started? Stop, delete the `world` folder, set the seed, start.
- **Whitelist:** [server/whitelist.txt](server/whitelist.txt) (exact names, case matters) — the launcher writes it into
  `whitelist.json` on every start. Add players there, not with `whitelist add` (in offline mode that stores the wrong UUID).
- **Optional `launcher.properties`** (*Files → New file*, next to `server.jar`), one setting per line:
  `packUrl=https://raw.githubusercontent.com/a-hrulev/yaderniy-pizdez/test/pack/pack.toml` (test channel; delete the line to go back) ·
  `memory=4G` (server heap; default 85 % of the plan) · `jvmArgs=-Dfml.queryResult=confirm` (once, after a mod was removed) ·
  `mobMode=easy|hard` (see *Mobs* above) · `autoPregen=` (empty: no automatic pregen for the next new world) ·
  `hostAdFilter=` (empty: turns off the free-host chat ad filter, see below).
- **Free-host chat ads** (MineStrator MyBoxFree): the panel types them into the console (`tellraw @a …`); the launcher drops
  chat commands mentioning `minestrator, mybox, flexcore, smartbackup` (console shows `Hidden host ad`). Other words:
  `hostAdFilter=word1,word2`.
- **Already started once?** The settings above (not the whitelist) are only applied to a new world: Stop, delete the `world` folder, start. Singleplayer *Create New World* also starts on RTG.
- **Updates:** a restart is enough — the server syncs with the pack on every start.
- **Backups:** ServerUtilities makes one every **15 min** while someone plays (`backups/`, newest 3 kept, no size limit;
  `/backup start` = now). Before big changes also use the panel's *Backups* tab (that copy is off the server's disk).
- **Problems:** `needs Java 21 or 25` → step 3. Console shows Paper/Vanilla instead of Forge → the panel replaced
  `server.jar` on start: rename ours to `yp.jar`, put `yp.jar` into *Server Jar File*, or ask the host for a plain "Forge"
  / "custom jar" server type. Crash → send `logs/fml-server-latest.log` via [mclo.gs](https://mclo.gs).

## Pre-generating the world (automatic)
Generating RTG + HBM terrain while you explore is the main cause of server lag, so the launcher (`server.jar`) does it
in advance by itself: on the **first start of a new world**, once the console shows `Done`, it types
`pregen start gen radius world SQUARE 0 0 125` (overworld, 125 chunks = 2000 blocks around 0,0; spawn is always near
it) and then `pregen start gen radius nether SQUARE 0 0 32 -1` (nether, ≈ 500 blocks).
- It **pauses while anyone is online** and continues when the server is empty. You can play right away; progress is in
  the console. Roughly 1–2 h of empty server on the free plan, ~0.5–1 GB of disk (estimates).
- After a restart before it's done (free-plan renewal, crash) the launcher types `pregen continue`. When Chunk
  Pregenerator reports `All Tasks Completed`, the launcher deletes `yp-pregen.todo` and stops doing anything.
- Cancel: `pregen clear` in the console and delete `yp-pregen.todo` (*Files*). Pause: `pregen stop`. More later:
  `pregen start gen radius world SQUARE 0 0 190` (≈ 3000 blocks; finished chunks are not generated again). Everything
  is in chunks (blocks ÷ 16); the old `pregen gen startradius …` from internet guides doesn't exist in Chunk Pregenerator 4.x.
- **Why 2000 blocks:** with `view-distance=24` each player loads 24 chunks (384 blocks) around them, so you can roam
  ~1600 blocks from spawn without the server generating anything. Bigger isn't better: it only fills the disk.
- **Uses ~1 CPU core** — normal: 1.7.10 world generation only runs on the game thread.
- **HBM warnings** during generation come from HBM's own structure code. `TE set incorrectly at …` = HBM repaired a loot
  block itself, harmless. `… isn't a logic block … cancelling!` = an HBM bug: in its trap rooms an old placeholder stays
  stuck in the world and repeats this every tick (that trap just never fires); the pack's server hides the line
  (`log4j2-server.xml`). The invisible block itself (WAILA: *Dungeon Action Block (invisible)*) breaks with one punch,
  drops nothing, and takes the stuck placeholder with it. Report template for HBM: [docs/hbm-logic-block-issue.md](docs/hbm-logic-block-issue.md).
- Own PC / VPS (`start.sh` / `start.bat`): no automatic pregen — type the two commands above yourself.

## Server on your own PC / VPS — once
```bash
# Java 25 (21 also works server-side), ~6 GB RAM. Plain Forge/lwjgl3ify — NOT Thermos/Crucible (HBM refuses them)
unzip YaderniyPizdez-Server.zip && cd server
echo eula=true > eula.txt
./start.sh                  # Windows: start.bat     options: JAVA=/path/java MEM=8G ./start.sh
```
Each start syncs server-side mods and configs (client-only mods are skipped) and launches
`lwjgl3ify-forgePatches.jar` with `@java9args.txt`. If GitHub is unreachable it starts with what it has.
Each start also applies the pack's server settings to a new world and the whitelist (same as `server.jar`).

## Updates: automatic, tested
Every **Monday 04:00 UTC** the **Modpack** workflow updates all mods, checks that every file downloads and **boots a
real server with the whole pack**. Only if that passes does it go **straight to main** (everyone gets it on the next
launch/restart), with a new pack version (`pack/pack.toml`: 1.1.0 → 1.1.1 …) and an entry in [CHANGELOG.md](CHANGELOG.md).
The `test` branch is reset to the same state.
- **Pause:** `frozen = true` under `[settings]` in `mods.toml`. **Something broke:** pin the bad mod
  (`version = "…"`) in `mods.toml`.
- **Try updates first instead:** *Actions → Modpack → Run workflow → `update`* (target = test) → play the **Test
  instance** (`YaderniyPizdez-Test-Prism.zip`, checklist [TESTING.md](TESTING.md)) → *Run workflow → `promote`*.
- **Update right now, untested:** *Run workflow → `update-now`* — bumps the mods and commits to main at once: no server
  boot test, no test branch, no `promote` (only the ~1-min check that every file downloads with a valid hash stays, so
  the pack can always install). Optional `mods` = only those ids. Takes a few minutes instead of ~15.
- Client-only mods (Angelica, NEI GUI…) can't be boot-tested in CI — the Monday update may still break something only a
  client sees; then pin that mod.

## Maintain
Everything is driven by **[`mods.toml`](mods.toml)** (format explained at its top). Never touch `pack/mods/` by hand.

| I want to… | Do this |
|---|---|
| add / remove a mod | edit `mods.toml` (GitHub web editor is fine) → commit |
| update mods now | *Actions → Modpack → Run workflow → `update-now`* (no boot test, straight to main); tested: `update`, target = main (or test → play → `promote`) |
| see what would update | same, `check` |
| pin a version | `version = "<tag / CF file-id>"` in its block |
| ship a config | put the file in `pack/config/`; if players should keep their edits, also list it under `preserve` |

On each change the **Modpack** workflow resolves versions → verifies every file downloads → **boots a real Forge +
lwjgl3ify server on Java 25 with the whole pack** → only then commits `pack/` and
[`CHANGELOG.md`](CHANGELOG.md). If it fails, nothing reaches players. Client-only mods can't be boot-tested in CI —
that's what the test instance is for.

Every mod takes its newest release (no pre-releases), GTNH-org mods included (`gtnh_channel = "latest"`; set
`"gtnh-stable"` to hold them at the versions of the newest stable GT:NH release instead). Pinned mods (`version = …`,
e.g. lwjgl3ify) stay put. In the log, packwiz's "A supported update system … cannot be found" only means "GitHub mod,
not mine" — the tool checks those itself. CurseForge dependencies are **not** auto-added — list them in `mods.toml`.
Local use (optional): `python tools/pack.py sync|update|check|list|lookup` (Python 3.11+, [packwiz](https://github.com/packwiz/packwiz) on PATH).

**When lwjgl3ify changes version** (pinned: the Prism instance carries matching library patches): run *Actions → Build
instance & server zips*, then re-import the Prism zip (copy `saves/` and `options.txt` over).

## Notes
- Do **not** add OptiFine, FastCraft, Neodymium, Beddium, FalseTweaks, SmoothFont or an entity-culling mod.
- Shaders break HBM guns (fix: *Shader Fixer*).
- Fancy Block Particles and Dynamic Surroundings are the heaviest client mods; drop them first on weak PCs.

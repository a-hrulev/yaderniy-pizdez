# Yaderniy Pizdez

**[English](#english) · [Русский](#русский)**

Forge **1.7.10** modpack (~70 mods: HBM NTM, AE2, OpenComputers, Railcraft, Et Futurum, Pam's…) on the modern
1.7.10 stack: **Java 25 via lwjgl3ify**, UniMixins, Hodgepodge / ArchaicFix / CoreTweaks, **Angelica** (renderer +
shaders), ArchaicFix's **Phosphor** (lighting), **Modernity** resource pack. Shipped with [packwiz](https://packwiz.infra.link): every
Prism launch / server start pulls exactly what is in [`pack/`](pack) on `main`, verified by sha256.

---

## English

### Play (Prism Launcher) — once
1. Download **`YaderniyPizdez-Prism.zip`** from [Releases → latest](../../releases/tag/latest).
2. Prism → *Add Instance* → *Import* → pick the zip. Prism suggests the zip's file name — set **Name** to
   `Yaderniy Pizdez`. Leave the icon alone: the instance brings the fox icon (`fox_legacy`).
3. Java **25**: *Edit → Settings → Java → Java installation → Download Java* → Java 25 (Adoptium/Temurin), select it.
4. Memory: *Edit → Settings → Java → Memory* — **4 GB** max is plenty; on an 8 GB PC don't go higher.
5. Launch. A small window syncs mods/configs first — that happens on every launch, nothing else to do.

The game is fully translated: *Options → Language → Русский*.

Something looks wrong? Go through the quick checklist in [TESTING.md](TESTING.md#1-quick-check).

### Settings and configs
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

### What the shipped configs do
- **Mobs** (`ESM.cfg`, `ZombieAwareness/`, `SpecialAI.cfg`): mobs find you by **light, sound and smell**; only within
  **16 blocks** do they sense you through walls. Every zombie digs soft blocks bare-handed (any wood — planks, logs,
  fences, doors — wool, leaves, glass, dirt, sand); pickaxe zombies (~10%) also dig stone and cobblestone; ~9% of zombies
  light TNT next to you. Creepers blow a hole in the wall between you and them, and their explosions start fires. Idle
  zombies and creepers go for torches, doors, glass and beds. **HBM reinforced stone / concrete / ducrete holds**:
  zombies never dig it, creeper explosions are too weak for it. No limit on how many mobs hunt you at once.
  **Why a night can still be easy:** ESM's warm-up week (night 1 gets ~8% of the mobs, night 2 ~22%, night 4 ~50%,
  full from day 7); in a village torches stop spawns nearby, zombies also go for villagers and iron golems kill them;
  mobs walk to the reachable spot closest to you, so they pile up on one side instead of surrounding you. No charged creepers, no ESM "hard days", no extra Zombie Awareness spawns, no blazes / wither skeletons in the
  Overworld, no ESM forts.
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

### HBM settings — [`pack/config/hbm.cfg`](pack/config/hbm.cfg)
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


### Troubleshooting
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
| "Missing blocks/items" prompt on world load | The pack removed a mod. Back up the world, then confirm. Server: start once with `JAVA_ARGS=-Dfml.queryResult=confirm`. |
| Crash | Send `crash-reports/…txt` and `logs/fml-client-latest.log` via [mclo.gs](https://mclo.gs). |

### Server on a hosting panel (Acore Hosting and other Pterodactyl-style panels) — once
The panel starts `java -jar <jar file>`. Our **`server.jar`** (from [Releases → latest](../../releases/tag/latest)) does the
rest: on the first start it downloads Forge 1.7.10 + the server files, on every start it syncs mods/configs with the
pack, then starts the real server (lwjgl3ify, `@java9args.txt`). The panel console, stop button and commands work as usual.

1. Create a Minecraft server (any Java type). Free AcoreZero: 6 GB RAM, 10 GB disk — enough; renew it every 24 h.
2. **Stop** it. *Files*: delete everything in it (a fresh server has nothing to keep), then *Upload* `server.jar`.
3. *Startup*: **Docker image → Java 25** (or Java 21). If there is a **Server Jar File** field, it must say `server.jar`.
   Leave the memory and the start command alone.
4. **Start.** The first start downloads all mods (a few hundred MB) and takes a few minutes. When the panel asks about the **EULA**, accept.
   Ready when the console shows `Done (…)! For help, type "help"`.
5. Join with the address and port from the panel's *Console/Network* page. Make yourself admin: join once, then `op <name>` in the console
   (offline mode: before the first join it would store the wrong UUID).

- **Pack server settings** ([server-defaults.properties](server/server-defaults.properties)), written into `server.properties`
  for a **new world**: RTG, hard (`difficulty=3`), flight allowed, 2 players, our motd, `online-mode=false` (unlicensed
  friends can join), `white-list=true`, `view-distance=24` (above vanilla's 20: the launcher enables ArchaicFix
  `raiseMaxRenderDistance` on the server). After the first start `server.properties` is yours (*Files*). Don't change `server-port`.
- **Whitelist:** [server/whitelist.txt](server/whitelist.txt) (exact names, case matters) — the launcher writes it into
  `whitelist.json` on every start. Add players there, not with `whitelist add` (in offline mode that stores the wrong UUID).
- **Optional `launcher.properties`** (*Files → New file*, next to `server.jar`), one setting per line:
  `packUrl=https://raw.githubusercontent.com/a-hrulev/yaderniy-pizdez/test/pack/pack.toml` (test channel; delete the line to go back) ·
  `memory=4G` (server heap; default 85 % of the plan) · `jvmArgs=-Dfml.queryResult=confirm` (once, after a mod was removed).
- **Already started once?** The settings above (not the whitelist) are only applied to a new world: Stop, delete the `world` folder, start. Singleplayer *Create New World* also starts on RTG.
- **Updates:** a restart is enough — the server syncs with the pack on every start. Make backups in the panel's *Backups* tab.
- **Problems:** `needs Java 21 or 25` → step 3. Console shows Paper/Vanilla instead of Forge → the panel replaced
  `server.jar` on start: rename ours to `yp.jar`, put `yp.jar` into *Server Jar File*, or ask the host for a plain "Forge"
  / "custom jar" server type. Crash → send `logs/fml-server-latest.log` via [mclo.gs](https://mclo.gs).

### Pre-generating the world (Chunk Pregenerator)
Generating RTG + HBM terrain while you explore is the main cause of server lag. Generate it in advance, once, right after
the first start — from the panel **console** (no `/`; in game you need `op` and the `/`):
```
pregen start gen radius world SQUARE 0 0 125   # 125 chunks (= 2000 blocks) around 0,0; spawn is always near it
pregen stop          # pause      pregen continue   # resume (also after a restart)      pregen clear   # cancel the task
```
Form: `pregen start gen radius <task name> <SQUARE|CIRCLE> <x> <z> <radius> [dimension]`. **Everything is in chunks**
(blocks ÷ 16), there is no `help`. This is the new syntax of Chunk Pregenerator 4.x; the old `pregen gen startradius …`
from guides on the internet doesn't work (*"Command … doesn't exist"*).
- It **pauses by itself while anyone is online** and continues when the server is empty (the pack sets this). The
  console shows progress; it finishes on its own.
- **Uses only ~1 CPU core** — normal: in 1.7.10 world generation can only run on the game thread, so extra cores and RAM
  don't speed it up (the pack already gives it the maximum time per tick). Free RAM isn't wasted: Java takes what it needs.
- **HBM warnings** come from HBM's own structure code, not from the pregenerator (exploring gives the same; the
  generation mode doesn't matter, ServerUtilities' `/pregen` would only be slower). `TE set incorrectly at …` = HBM
  repaired a loot block itself, harmless. `… isn't a logic block … cancelling!` = an HBM bug: in its trap rooms the old
  placeholder stays stuck in the world (saved with it) and repeats this warning every tick while the chunk is loaded;
  the only effect is that this trap never fires. The pack's server hides that line (`log4j2-server.xml`), so the log
  stays readable. The invisible block itself (WAILA: *Dungeon Action Block (invisible)*, HBM left it untranslated) breaks
  with one punch and drops nothing; breaking it also removes the stuck placeholder.
- **Size:** radius 125 ≈ 63 000 chunks — roughly 1–2 h on the free plan and ~0.5–1 GB of disk (estimates; 10 GB total
  with mods and backups). Start there and extend later (e.g. radius `190` ≈ 3000 blocks); already generated chunks are not generated again.
  Bigger isn't better: a huge world only fills the disk and makes backups slow.
- **Why 2000 blocks:** with `view-distance=24` each player loads 24 chunks (384 blocks) around them, so you can roam ~1600
  blocks from spawn without the server generating anything.
- **Nether** (optional, smaller): `pregen start gen radius nether SQUARE 0 0 32 -1` (≈ 500 blocks).
- **Backup** in *Backups* first; **restart** the server afterwards (frees memory). If it stops (free-plan renewal,
  crash), it continues by itself after the start; if not, type `pregen continue`.
- `Invalid subcommand 'gen'! Available subcommands: help, stop, start and progress` = ServerUtilities' own, simpler
  `/pregen` took the command name. The pack turns it off (`serverutilities/serverutilities.cfg`, `pregen=false`), so
  after updating, simply restart the server and run the command again.

### Server on your own PC / VPS — once
```bash
# Java 25 (21 also works server-side), ~6 GB RAM. Plain Forge/lwjgl3ify — NOT Thermos/Crucible (HBM refuses them)
unzip YaderniyPizdez-Server.zip && cd server
echo eula=true > eula.txt
./start.sh                  # Windows: start.bat     options: JAVA=/path/java MEM=8G ./start.sh
```
Each start syncs server-side mods and configs (client-only mods are skipped) and launches
`lwjgl3ify-forgePatches.jar` with `@java9args.txt`. If GitHub is unreachable it starts with what it has.
Each start also applies the pack's server settings to a new world and the whitelist (same as `server.jar`).

### Updates: pause and test channel
Mods are **never** updated by themselves. Versions only change when an `update` runs, and that goes to the **test
channel** first:
1. *Actions → Modpack → Run workflow → `update`* (or the automatic Monday run) → builds and boot-tests the newest
   versions and pushes them to the **`test` branch**. Main is untouched.
2. Play-test with the **Test instance** (`YaderniyPizdez-Test-Prism.zip`). Checklist: [TESTING.md](TESTING.md).
3. All good → *Run workflow → `promote`* → everyone gets it on the next launch. Something broke → don't promote; pin
   the bad mod (`version = "…"`) in `mods.toml` and run `update` again.

**Pause everything:** `frozen = true` under `[settings]` in `mods.toml`. Skip testing once: `update` with *target = main*.

### Maintain
Everything is driven by **[`mods.toml`](mods.toml)** (format explained at its top). Never touch `pack/mods/` by hand.

| I want to… | Do this |
|---|---|
| add / remove a mod | edit `mods.toml` (GitHub web editor is fine) → commit |
| update mods | *Actions → Modpack → Run workflow → `update`* (optional: list ids) → test → `promote` |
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

### Notes
- Do **not** add OptiFine, FastCraft, Neodymium, Beddium, FalseTweaks, SmoothFont or an entity-culling mod.
- Shaders break HBM guns (fix: *Shader Fixer*).
- Fancy Block Particles and Dynamic Surroundings are the heaviest client mods; drop them first on weak PCs.

---

## Русский

### Как играть (Prism Launcher) — один раз
1. Скачайте **`YaderniyPizdez-Prism.zip`** со страницы [Releases → latest](../../releases/tag/latest).
2. Prism → *Добавить экземпляр* (Add Instance) → *Импорт* (Import) → выберите zip. Prism подставит имя файла — впишите в поле **Название** (Name)
   `Yaderniy Pizdez`. Иконку не трогайте: лиса (`fox_legacy`) приходит вместе со сборкой.
3. Java **25**: *Изменить → Настройки → Java* (Edit → Settings → Java) → *Скачать Java* (Download Java) → Java 25 (Adoptium/Temurin), выберите её.
4. Память: *Изменить → Настройки → Java → Память* (Memory) — максимум **4 ГБ** хватает; на ПК с 8 ГБ больше не ставьте.
5. Запуск. Сначала маленькое окно синхронизирует моды и конфиги — так при каждом запуске, больше ничего делать не нужно.

Язык игры: *Настройки → Язык → Русский*.

Что-то не так? Пройдите быстрый чек-лист в [TESTING.md](TESTING.md#1-быстрая-проверка).

### Настройки и конфиги
| Тип | Файлы | Что будет с вашими изменениями |
|---|---|---|
| **Правила сборки** | всё в [`pack/config/`](pack/config) (кроме «семян») | Остаются, пока сборка не выпустит новую версию *этого* файла — тогда заменяются. Меняйте их в репозитории, не в игре. |
| **Семена** | `config/angelica-options.json` (список: `preserve` в [`mods.toml`](mods.toml)) | Ставятся, только если файла нет. Дальше он ваш. |
| **Ваши** | все остальные конфиги, `options.txt`, клавиши | Сборка их не трогает. |

- **Настройки модов в игре (Carbon Config):** в мире нажмите **Numpad 0** (*Shift + Numpad 0* — список модов). Нет
  нампада — переназначьте в *Настройки → Управление → Carbon Config*. В главном меню: *Моды → мод → Config*.
  Большинство опций требуют перезапуска.
- Carbon меняет только **вашу** игру. Правила игры (мобы, Et Futurum, HBM) решает **сервер**: измените файл в
  `pack/config/` репозитория и перезапустите сервер.
- **Графика:** *Настройки → Настройки графики* (Angelica). **Ресурспак:** *Настройки → Пакеты ресурсов* (Modernity включён).
- **Сортировка инвентаря** (InventoryBogoSorter): **средняя кнопка мыши** в любом инвентаре или сундуке. Остальные
  клавиши (сортировка вне GUI, сброс в ближайшие сундуки, настройки) — *Настройки → Управление → Inventory Bogo Sorter*.

### Что делают конфиги сборки
- **Мобы** (`ESM.cfg`, `ZombieAwareness/`, `SpecialAI.cfg`): мобы находят вас по **свету, звуку и запаху**; сквозь
  стены чувствуют только в радиусе **16 блоков**. Все зомби голыми руками копают мягкие блоки (дерево любого вида — доски,
  брёвна, заборы, двери — шерсть, листву, стекло, землю, песок); зомби с киркой (~10%) копают ещё камень и булыжник; ~9%
  зомби поджигают динамит рядом с вами. Криперы взрывают стену между вами, взрывы поджигают. Зомби и криперы без цели
  идут ломать факелы, двери, стекло и кровати. **Укреплённый камень / бетон / дюкрит HBM держит**: зомби его не копают,
  взрыва крипера для него мало. Число мобов, одновременно охотящихся на вас, не ограничено.
  **Почему ночь всё равно может быть лёгкой:** первая неделя мира (ESM): в 1-ю ночь ~8% мобов, во 2-ю ~22%, в 4-ю ~50%,
  полная сила с 7-го дня; в деревне факелы не дают мобам спавниться рядом, зомби отвлекаются на жителей, а железные
  големы их убивают; мобы идут к ближайшей к вам доступной точке, поэтому собираются с одной стороны, а не окружают
  дом. Нет заряженных криперов, «тяжёлых
  ночей» ESM, дополнительного спавна Zombie Awareness, ифритов и скелетов-иссушителей в Обычном мире, фортов ESM.
- **Et Futurum** (`etfuturum/`): нет меди, глубинного сланца/туфа, гранита/диорита/андезита, незерита, плачущего
  обсидиана, роз, рудных слитков-сырья, шалкеров, элитр, жеод, окаменелостей — ничего, что мешает рудам HBM.
  Действует только на **новые** чанки.
- **Производительность** (`archaicfix`, `coretweaks`, `hodgepodge`, `bugtorch/mixins`, `lwjgl3ify`): те же настройки, что в
  GT:NH 2.9, включая движок освещения **Phosphor** из ArchaicFix. Не добавляйте Lumi (крэш вместе с Phosphor;
  с Angelica он оставлял чанки чёрными).
- **Семя Angelica:** *Multi-Draw Mode = Direct* (мерцание чанков на встройке Intel), *Particle Batching = выкл.* (баг с
  Fancy Block Particles), **Отсечение сущностей** и **Отсечение частиц = выкл.**: Angelica не учитывает флаг HBM
  «рисовать всегда», и ядерные грибы пропадали, когда их основание уходило из вида.
- **HBM** (`hbm.cfg`): см. ниже.

### Настройки HBM — [`pack/config/hbm.cfg`](pack/config/hbm.cfg)
Измените файл на GitHub → commit → клиенты получат его при следующем запуске, сервер — при перезапуске. Любой другой
ключ HBM: скопируйте его из `config/hbm.cfg` вашей игры в ту же категорию этого файла. Клиентские опции HBM: `/ntmclient`.

| Что | Категория → ключ | Сборка | По умолчанию в HBM |
|---|---|---|---|
| Радиусы бомб (Gadget, Little Boy, Fat Man, Ivy Mike, Царь-бомба, ракета, MIRV, ручной Fatman, N2) | `03_nukes` → `3.0x_…Radius` | по умолч. | 150, 120, 175, 250, 500, 100, 100, 35, 200 |
| Скорость разрушения блоков ядерным взрывом (мс за тик; 100 ≈ в 2 раза быстрее, но больше лагов) | `06_explosions` → `6.02_mk5BlastTime` | 50 | 50 |
| Размер осадков (% от радиуса) / задержка (тиков, меньше = быстрее) | `06_explosions` → `6.03_falloutRange` / `6.04_falloutDelay` | 100 / 4 | 100 / 4 |
| Метеориты / метеорные дожди | `05_meteors` → `5.00_enableMeteorStrikes` / `5.01_enableMeteorShowers` | true | true |
| Ульи глифидов / заражённые постройки | `12_mobs` → `12.G00_enableHives` / `12.I01_enableInfestation` | true | true |
| Mask Man / радиационные элементали / рейды ФБР | `12_mobs` → `12.M00_enableMaskman` / `12.E00_enableMeltdownElementals` / `12.F00_enableFBIRaids` | true / true / false | так же |
| Лучевая болезнь / радиация чанков / радиация убивает растения | `13_radiation` → `RADIATION_00_enableContamination` / `RADIATION_01_enableChunkRads` / `RADWORLD_00_toggle` | true | true |
| Загрязнение (сажа, смог, свинец) | `16_pollution` → `POL_00_enablePollution` | true | true |
| **Режим 528** (хардкор) | `528` → `enable528Mode` | false | false |
| ↳ опция 528, которая **ломает AE2** | `528` → `X528_enable528ExplosiveEnergistics` | **false** | true |
| Упрощённые рецепты («Less Bullshit Mode»; добавьте ключ в файл) | `less bullshit mode` → `enableLessBullshitMode` | — | false |
| Особое небо после падения астероида (false, если конфликтует с Darkerer) | `01_general` → `1.32_enableImpactWorldProvider` | true | true |


### Если что-то не так
| Проблема | Решение |
|---|---|
| Запуск падает на «pre-launch command» | Нет интернета/GitHub или неверный адрес: в *Изменить → Настройки → Свои команды* (Custom commands) должно быть `…/main/pack/pack.toml`. |
| Чанки мерцают / пропадают | *Настройки графики → Расширенные → Multi-Draw Mode → Direct*. |
| Частицы по всему экрану | *Настройки графики → Расширенные → Particle Batching → выкл.* |
| Ядерный гриб пропадает при повороте камеры | *Настройки графики → Производительность → Отсечение сущностей → выкл.* и *Расширенные → Отсечение частиц → выкл.* |
| Мало FPS | Дальность прорисовки 8–10, шейдеры выкл.; поставьте Fancy Block Particles на паузу (клавиша в *Настройки → Управление*) или удалите его и Dynamic Surroundings. Память максимум 4 ГБ, не больше. |
| Чанки после взрывов обновляются с опозданием | *Настройки графики → Производительность → Всегда откладывать обновления чанков → выкл.* (стоит FPS). |
| Сломал настройку | Закройте игру, удалите этот файл в `.minecraft/config/` сборки (или `options.txt`). Он вернётся по умолчанию; конфиги сборки вернутся из сборки при следующем запуске. |
| Мои настройки мода сбросились | Этот файл — правило сборки (таблица выше), и сборка его обновила. Меняйте его в репозитории. |
| При входе в мир «Missing blocks/items» | Сборка удалила мод. Сделайте копию мира и подтвердите. Сервер: один раз запустите с `JAVA_ARGS=-Dfml.queryResult=confirm`. |
| Вылет | Отправьте `crash-reports/…txt` и `logs/fml-client-latest.log` через [mclo.gs](https://mclo.gs). |

### Сервер на хостинге с панелью (Acore Hosting и другие панели вроде Pterodactyl) — один раз
Панель запускает `java -jar <jar-файл>`. Наш **`server.jar`** (со страницы [Releases → latest](../../releases/tag/latest))
делает остальное: при первом запуске скачивает Forge 1.7.10 и файлы сервера, при каждом запуске синхронизирует моды и
конфиги со сборкой, затем запускает сам сервер (lwjgl3ify, `@java9args.txt`). Консоль, кнопка Stop и команды панели работают как обычно.

1. Создайте сервер Minecraft (любой Java-тип). Бесплатный AcoreZero: 6 ГБ ОЗУ, 10 ГБ диска — хватает; продлевайте каждые 24 ч.
2. **Остановите** его. *Files*: удалите всё содержимое (в новом сервере хранить нечего), затем *Upload* → `server.jar`.
3. *Startup*: **Docker image → Java 25** (или Java 21). Если есть поле **Server Jar File**, в нём должно быть `server.jar`.
   Память и команду запуска не трогайте.
4. **Start.** Первый запуск скачивает все моды (несколько сотен МБ) и занимает несколько минут. Когда панель спросит про **EULA** — примите.
   Сервер готов, когда в консоли появится `Done (…)! For help, type "help"`.
5. Заходите по адресу и порту со страницы *Console/Network* панели. Права администратора: зайдите один раз, затем `op <ник>` в консоли
   (offline-режим: до первого входа сохранится не тот UUID).

- **Настройки сервера сборки** ([server-defaults.properties](server/server-defaults.properties)) записываются в `server.properties`
  для **нового мира**: RTG, сложность hard (`difficulty=3`), полёт разрешён, 2 игрока, наш motd, `online-mode=false` (могут
  зайти друзья без лицензии), `white-list=true`, `view-distance=24` (больше ванильных 20: лаунчер включает на сервере
  ArchaicFix `raiseMaxRenderDistance`). После первого запуска `server.properties` ваш (*Files*). `server-port` не меняйте.
- **Белый список:** [server/whitelist.txt](server/whitelist.txt) (ники точно как в игре, регистр важен) — лаунчер записывает его
  в `whitelist.json` при каждом запуске. Добавляйте игроков туда, а не через `whitelist add` (в offline-режиме он сохраняет не тот UUID).
- **Необязательный `launcher.properties`** (*Files → New file*, рядом с `server.jar`), по одной настройке в строке:
  `packUrl=https://raw.githubusercontent.com/a-hrulev/yaderniy-pizdez/test/pack/pack.toml` (тестовый канал; удалите строку, чтобы вернуться) ·
  `memory=4G` (память сервера; по умолчанию 85 % тарифа) · `jvmArgs=-Dfml.queryResult=confirm` (один раз, после удаления мода).
- **Уже запускали?** Настройки выше (кроме белого списка) применяются только к новому миру: Stop, удалите папку `world`, Start. В одиночной игре «Создать новый мир» тоже сразу выбирает RTG.
- **Обновления:** достаточно перезапуска — сервер синхронизируется со сборкой при каждом старте. Бэкапы — вкладка *Backups* панели.
- **Проблемы:** `needs Java 21 or 25` → шаг 3. В консоли Paper/Vanilla вместо Forge → панель подменила `server.jar` при
  запуске: переименуйте наш в `yp.jar`, впишите `yp.jar` в *Server Jar File* или попросите у хостинга обычный тип сервера
  «Forge» / «custom jar». Вылет → отправьте `logs/fml-server-latest.log` через [mclo.gs](https://mclo.gs).

### Предгенерация мира (Chunk Pregenerator)
Генерация RTG + HBM во время исследования — главная причина лагов сервера. Сгенерируйте мир заранее, один раз, сразу
после первого запуска — в **консоли** панели (без `/`; в игре нужны `op` и `/`):
```
pregen start gen radius world SQUARE 0 0 125   # 125 чанков (= 2000 блоков) вокруг 0,0; спавн всегда рядом
pregen stop          # пауза      pregen continue   # продолжить (и после перезапуска)      pregen clear   # отменить задачу
```
Формат: `pregen start gen radius <имя задачи> <SQUARE|CIRCLE> <x> <z> <радиус> [измерение]`. **Всё в чанках**
(блоки ÷ 16), `help` нет. Это новый синтаксис Chunk Pregenerator 4.x; старый `pregen gen startradius …` из гайдов в
интернете не работает (*«Command … doesn't exist»*).
- **Сама встаёт на паузу, пока кто-то онлайн**, и продолжает, когда сервер пуст (так настроено в паке). Прогресс виден в
  консоли, закончит сама.
- **Занимает ~1 ядро процессора** — это нормально: в 1.7.10 генерация мира идёт только в игровом потоке, так что лишние
  ядра и RAM её не ускоряют (пак уже даёт ей максимум времени на тик). Свободная RAM не пропадает: Java берёт сколько нужно.
- **Предупреждения HBM** идут из кода структур самого HBM, а не от прегенератора (при исследовании было бы то же; режим
  генерации ни при чём, `/pregen` из ServerUtilities был бы только медленнее). `TE set incorrectly at …` — HBM сам
  починил блок лута, безвредно. `… isn't a logic block … cancelling!` — баг HBM: в комнатах-ловушках старая заготовка
  застревает в мире (и сохраняется) и повторяет это предупреждение каждый тик, пока чанк загружен; итог лишь в том, что
  эта ловушка не срабатывает. Сервер пака скрывает эту строку (`log4j2-server.xml`), чтобы лог оставался читаемым.
  Сам невидимый блок (WAILA: *Блок действия подземелья (невидимый)*, HBM не дал ему перевода) ломается одним ударом и
  ничего не выпадает; вместе с ним удаляется и застрявшая заготовка.
- **Размер:** радиус 125 ≈ 63 000 чанков — примерно 1–2 ч на бесплатном тарифе и ~0,5–1 ГБ диска (оценка; всего 10 ГБ вместе
  с модами и бэкапами). Начните с этого, потом можно расширить (например радиус `190` ≈ 3000 блоков); уже готовые чанки заново не генерируются.
  Больше — не лучше: огромный мир только забивает диск и замедляет бэкапы.
- **Почему 2000 блоков:** при `view-distance=24` вокруг игрока загружено 24 чанка (384 блока), значит можно отходить от спавна
  на ~1600 блоков, и сервер ничего не генерирует.
- **Незер** (по желанию, меньше): `pregen start gen radius nether SQUARE 0 0 32 -1` (≈ 500 блоков).
- Сначала **бэкап** во вкладке *Backups*; после — **перезапуск** сервера (освобождает память). Если сервер остановился
  (продление бесплатного тарифа, вылет) — после запуска продолжит сам; если нет — введите `pregen continue`.
- `Invalid subcommand 'gen'! Available subcommands: help, stop, start and progress` — ответил упрощённый `/pregen` из
  ServerUtilities, занявший имя команды. Пак его выключает (`serverutilities/serverutilities.cfg`, `pregen=false`):
  после обновления просто перезапустите сервер и введите команду снова.

### Сервер на своём ПК / VPS — один раз
```bash
# Java 25 (на сервере подойдёт и 21), ~6 ГБ ОЗУ. Обычный Forge/lwjgl3ify — НЕ Thermos/Crucible (HBM с ними не запускается)
unzip YaderniyPizdez-Server.zip && cd server
echo eula=true > eula.txt
./start.sh                  # Windows: start.bat     опции: JAVA=/путь/java MEM=8G ./start.sh
```
Каждый запуск синхронизирует серверные моды и конфиги (клиентские пропускаются) и запускает
`lwjgl3ify-forgePatches.jar` с `@java9args.txt`. Если GitHub недоступен, сервер стартует с тем, что есть.
Каждый запуск также применяет настройки сервера сборки к новому миру и белый список (как `server.jar`).

### Обновления: пауза и тестовый канал
Моды **никогда** не обновляются сами. Версии меняются только после `update`, и сначала попадают в **тестовый канал**:
1. *Actions → Modpack → Run workflow → `update`* (или автоматически по понедельникам) → собирает, проверяет запуском
   сервера и кладёт новые версии в ветку **`test`**. Main не меняется.
2. Проверьте игрой в **тестовой сборке** (`YaderniyPizdez-Test-Prism.zip`). Чек-лист: [TESTING.md](TESTING.md#русский).
3. Всё хорошо → *Run workflow → `promote`* → все получат обновление при следующем запуске. Что-то сломалось → не делайте
   promote; закрепите версию мода (`version = "…"`) в `mods.toml` и снова запустите `update`.

**Поставить всё на паузу:** `frozen = true` в `[settings]` файла `mods.toml`. Без теста один раз: `update` с *target = main*.

### Обслуживание
Всем управляет **[`mods.toml`](mods.toml)** (формат описан в начале файла). `pack/mods/` руками не трогайте.

| Хочу… | Как |
|---|---|
| добавить / убрать мод | изменить `mods.toml` (можно в веб-редакторе GitHub) → commit |
| обновить моды | *Actions → Modpack → Run workflow → `update`* (можно перечислить id) → тест → `promote` |
| посмотреть, что обновится | то же, `check` |
| закрепить версию | `version = "<тег / CF file-id>"` в блоке мода |
| добавить конфиг | положить файл в `pack/config/`; если игроки должны сохранять свои правки — ещё и в `preserve` |

При каждом изменении workflow **Modpack** подбирает версии → проверяет, что всё скачивается → **запускает настоящий
сервер Forge + lwjgl3ify на Java 25 со всей сборкой** → только потом коммитит
`pack/` и [`CHANGELOG.md`](CHANGELOG.md). При ошибке до игроков ничего не доходит. Клиентские моды в CI проверить
нельзя — для этого тестовая сборка.

Каждый мод берёт свою новейшую версию (без пре-релизов), включая моды GTNH (`gtnh_channel = "latest"`; `"gtnh-stable"` —
держать их на версиях последнего стабильного GT:NH). Закреплённые моды (`version = …`, например lwjgl3ify) не меняются.
Строки packwiz «A supported update system … cannot be found» в логе означают лишь «это мод с GitHub» — их проверяет сам скрипт.

**Когда меняется версия lwjgl3ify** (она закреплена: сборка Prism содержит патчи библиотек под неё): *Actions → Build
instance & server zips*, затем заново импортируйте zip в Prism (перенесите `saves/` и `options.txt`).

### Заметки
- **Не** добавляйте OptiFine, FastCraft, Neodymium, Beddium, FalseTweaks, SmoothFont или моды на отсечение сущностей.
- Шейдеры ломают оружие HBM (исправление: *Shader Fixer*).
- Fancy Block Particles и Dynamic Surroundings — самые тяжёлые клиентские моды; на слабых ПК убирайте их первыми.

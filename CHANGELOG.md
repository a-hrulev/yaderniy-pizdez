# Changelog

## 2026-12-17 — server backups every 15 minutes

- ServerUtilities: a backup every **15 min** while someone plays, the newest **3** kept, no folder size limit (was every
  2 h, 6 kept, max 3 GB). / Бэкапы каждые 15 минут, хранятся 3 последних, без лимита размера.

## 2026-12-17 — `/warmup`: day count and warm-up length (server)

- New server command `/warmup` (in `yp-fixes.jar`): shows the world day, when hardcore mobs start and the current mode.
  Ops / console: `/warmup add|remove|set <days>` changes this world's warm-up (stored in `world/yp-warmup.properties`,
  `extraDays=`; also editable by hand). The launcher adds it to `hardcoreDay` on the next start. CI tests both.
  / Новая команда `/warmup`: день мира, начало хардкора; операторы добавляют/убирают дни разминки.

## 2026-12-17 — server "missing blocks/items" prompt

- **Fixed** (`server.jar`): FML only accepts `/fml confirm` with the slash, and the panel console drops it, so the
  server waited forever. The launcher now turns `fml confirm` / `fml cancel` into the right command, and passes
  `-Dfml.queryResult=...` from the panel's JVM flags on to Forge. Re-upload `server.jar` from the release.
  / Запрос «missing blocks/items» на сервере: теперь работает `fml confirm` из консоли панели; загрузите новый `server.jar`.

## 2026-12-17 — update (pack 1.1.4)

- GTNHLib: `gtnhlib-0.12.18.jar` → `gtnhlib-0.12.19.jar`
- Hodgepodge: `hodgepodge-2.8.24.jar` → `hodgepodge-2.8.26.jar`
- Hbm's Nuclear Tech Mod: `HBM-NTM-.1.0.27_X5896.jar` → `HBM-NTM-.1.0.27_X5911.jar`
- Et Futurum Requiem: `etfuturum-2.7.9-GTNH.jar` → `etfuturum-2.7.10-GTNH.jar`
- Controlling: `controlling-2.2.3.jar` → `controlling-2.2.4.jar`

## 2026-12-16 — `update-now`, config review

- **Workflow:** new *Run workflow → `update-now`*: updates the mods and commits straight to main (version bump +
  changelog as usual), skipping the boot test and the test → promote step. Downloads are still verified.
  / Новая команда `update-now`: обновить моды сразу в main, без теста и promote.
- **Config review** of every mod config (your Prism instance's `config` folder vs. what the server generates; recipe,
  ore-dictionary, potion/enchantment/biome/dimension ID and log checks): no ID clashes, no broken settings. One more
  Railcraft-vs-HBM recipe problem found and fixed: Railcraft's copper/lead/steel stairs and slabs needed Railcraft's
  metal blocks, which can't be crafted ("9 ingots" makes HBM's block). `yp-fixes.jar` now lets them use any copper /
  lead / steel block; CI checks it. / Ступени и плиты Railcraft из меди/свинца/стали снова крафтятся.
- New `docs/config-questionnaire.md` (EN/RU): options you might want to change. / Опросник по настройкам.

## 2026-12-16 — update (pack 1.1.3)

- Angelica: `angelica-2.2.54.jar` → `angelica-2.2.55.jar`
- OpenComputers: `OpenComputers-1.13.4-GTNH.jar` → `OpenComputers-1.13.5-GTNH.jar`
- NotEnoughItems: `NotEnoughItems-2.9.31-GTNH.jar` → `NotEnoughItems-2.9.32-GTNH.jar`

## 2026-12-14 — update (pack 1.1.2)

- Angelica: `angelica-2.2.52.jar` → `angelica-2.2.54.jar`
- ServerUtilities: `ServerUtilities-2.5.11.jar` → `ServerUtilities-2.5.12.jar`
- NotEnoughItems: `NotEnoughItems-2.9.29-GTNH.jar` → `NotEnoughItems-2.9.31-GTNH.jar`
- ModularUI2: `modularui2-2.4.6-1.7.10.jar` → `modularui2-2.4.7-1.7.10.jar`
- Controlling: `controlling-2.2.2.jar` → `controlling-2.2.3.jar`

## 2026-12-14 — Skeletons shoot, HBM steel tools craftable

- **Skeletons** use their bows again: Epic Siege Mod gave naturally spawned skeletons a melee AI next to the bow (it
  swaps the melee AI before the bow is handed out; "Animals Retaliate" adds another). New pack mod `yp-fixes.jar`
  (source `fixes/`, built by CI) leaves only the AI that matches the held item. / Скелеты снова стреляют из лука.
- **Railcraft steel tools and armor removed** (`config/railcraft/items.cfg`): same recipes as HBM's, and Railcraft's
  sword/shovel/axe/hoe won, so HBM's couldn't be crafted. Machines that used the steel shovel take an iron one.
  / Стальные инструменты и броня Railcraft удалены.
- `yp-fixes.jar` also changes recipes: Railcraft turbine blade = 3 steel plates (3 steel ingots made HBM's steel beam), golden
  ticket = paper + 2 gold nuggets (paper + 1 made HBM's Tem flakes). / Новые рецепты лопатки турбины и золотого билета.
- CI: a test mod dumps every crafting recipe and fails if an HBM item is hidden by another recipe
  (`tools/recipe_conflicts.py`), and checks naturally spawned skeletons end up with only the bow AI.
- Existing worlds: loading asks once about the removed Railcraft items (server: `jvmArgs=-Dfml.queryResult=confirm`
  in `launcher.properties` for one start). / Существующий мир один раз спросит про удалённые предметы.

## 2026-12-12 — Server launcher: host ad filter, EULA hint

- `server.jar` drops chat commands typed in by a free host's panel that mention `minestrator, mybox, flexcore, smartbackup`
  (MineStrator MyBoxFree chat ads; `hostAdFilter=` in `launcher.properties` changes/turns off). Clear EN/RU message when
  `eula.txt` isn't `eula=true`. / `server.jar` скрывает рекламу бесплатного хостинга в чате; понятная подсказка про EULA.

## 2026-12-11 — New worlds: pack seed

- New server worlds use seed `4826673760895057785` (`server/server-defaults.properties`). A `level-seed` already set in
  `server.properties` before the world exists is kept (packwiz never touches that file). / Новые миры сервера — сид
  `4826673760895057785`; свой `level-seed`, вписанный до создания мира, сохраняется.

## 2026-12-11 — update (pack 1.1.1)

- GTNHLib: `gtnhlib-0.12.15.jar` → `gtnhlib-0.12.18.jar`
- Hodgepodge: `hodgepodge-2.8.20.jar` → `hodgepodge-2.8.24.jar`
- Angelica: `angelica-2.2.50.jar` → `angelica-2.2.52.jar`
- Applied Energistics 2 Unofficial: `appliedenergistics2-rv3-beta-1107-GTNH.jar` → `appliedenergistics2-rv3-beta-1108-GTNH.jar`
- OpenComputers: `OpenComputers-1.13.3-GTNH.jar` → `OpenComputers-1.13.4-GTNH.jar`
- Et Futurum Requiem: `etfuturum-2.7.8-GTNH.jar` → `etfuturum-2.7.9-GTNH.jar`
- ServerUtilities: `ServerUtilities-2.5.10.jar` → `ServerUtilities-2.5.11.jar`
- NotEnoughItems: `NotEnoughItems-2.9.28-GTNH.jar` → `NotEnoughItems-2.9.29-GTNH.jar`
- Carbon Config: `CarbonConfig-1.7.10-2.0.2.1.jar` → `CarbonConfig-1.7.10-2.0.3.jar`

## 2026-12-11 — sync

- **added** AE2 Fluid Crafting Rework → `ae2fc-1.6.3-gtnh.jar`
- **removed** ExtraCells 2 (`ExtraCells-2.5.35.jar`)

## 2026-12-11 — Pack 1.1.0: mob warm-up month, auto-pregen, auto-updates

- **Mobs in two phases.** Days 1–31: easy warm-up, almost vanilla (vanilla spawns, mobs must see you, no TNT zombies or
  fire, no light hunting/hordes; occasional digging/breaching). From day 32: the previous hardcore setup (now in
  `pack/hardcore/config/`). The server launcher switches on a server start by the world's day counter (`mobMode`,
  `hardcoreDay` in `launcher.properties`). / Мобы: дни 1–31 — лёгкая разминка, почти ванилла; с 32-го — прежний
  хардкор. Переключает лаунчер сервера при запуске.
- **Auto-pregen:** on a new world `server.jar` types the pregen commands itself (overworld 125 chunks, nether 32) once
  the server is up; it pauses while anyone plays and resumes after restarts. / Новый мир предгенерируется сам.
- **Updates go straight to main** every Monday if the downloads and the server boot test pass (test branch follows);
  each update raises the pack version (`pack.toml`). / Обновления каждый понедельник сразу в main, если тест прошёл.
- **ExtraCells 2 (archived) → AE2 Fluid Crafting Rework** (GTNH, maintained). / ExtraCells 2 заменён на AE2FluidCraft-Rework.
- **Backups (ServerUtilities):** every 2 h instead of 30 min, 6 kept, `backups/` capped at 3 GB (free plan: 10 GB disk).
  / Бэкапы: каждые 2 ч, 6 штук, не больше 3 ГБ.
- **Quieter logs:** FalsePatternLib, OpenComputers (Internet Card banner, impossible IC2 recipe, ME upgrade warnings)
  fixed via shipped configs; AE2 skipped-recipe and RTG crater-biome lines filtered on the server.
  / Чище логи: безвредные предупреждения убраны конфигами или фильтром на сервере.
- **README split:** `README.md` (English) and `README.ru.md` (Русский). HBM bug report template:
  `docs/hbm-logic-block-issue.md`. / README разделён на два файла; шаблон отчёта для HBM.

## 2026-12-07 — Server: HBM "isn't a logic block" log flood hidden

- An HBM bug leaves a stale placeholder tile entity in its trap rooms, which logs `Somehow the block at … isn't a logic
  block … cancelling!` every tick. The server now starts with `log4j2-server.xml` (Forge's log config + a filter for that
  line, via `java9args.txt`); CI pregenerates an affected spot and checks. / Баг HBM спамил в лог каждый тик — строка
  теперь отфильтрована на сервере (`log4j2-server.xml`); CI проверяет.
- HBM's invisible trap block had no name (`tile.logic_block_invis.name`): `scripts/yp-lang.zs` (CraftTweaker) names it
  *Dungeon Action Block (invisible)* / *Блок действия подземелья (невидимый)*.

## 2026-12-06 — Fix: pregen command in README

- Chunk Pregenerator 4.x on 1.7.10 uses the new syntax: `pregen start gen radius world SQUARE 0 0 125` (chunks); the
  old `pregen gen startradius …` answers "doesn't exist". README fixed, CI now checks that `/pregen` is Chunk
  Pregenerator's. / В README исправлена команда предгенерации (новый синтаксис 4.x, радиус в чанках); CI проверяет `/pregen`.
- Chunk Pregenerator config shipped (`config/pregen/base.cfg`): `time-per-tick` 40 → 250 (fastest), `player-limit`
  -1 → 1 (pauses while anyone is online). README: why it uses one core, HBM "TE set incorrectly" warnings are harmless.
  / Конфиг прегенератора: максимум скорости, пауза пока кто-то онлайн; README: почему одно ядро, предупреждения HBM безвредны.

## 2026-12-06 — Fix: `/pregen gen …` said "Invalid subcommand 'gen'"

- ServerUtilities' own simple `/pregen` (start/stop/progress) took over Chunk Pregenerator's command. Turned off in the
  new shipped `serverutilities/serverutilities.cfg` (`pregen=false`); README command now centres on `0 0`.
  / Упрощённый `/pregen` из ServerUtilities перехватывал команду Chunk Pregenerator — выключен
  (`serverutilities/serverutilities.cfg`, `pregen=false`); команда в README теперь от `0 0`.

## 2026-12-06 — update

- GTNHLib: `gtnhlib-0.11.58.jar` → `gtnhlib-0.12.15.jar`
- CodeChickenCore: `CodeChickenCore-1.4.24.jar` → `CodeChickenCore-1.5.2.jar`
- bdlib: `bdlib-1.11.1-GTNH.jar` → `bdlib-1.12.0-GTNH.jar`
- AppleCore: `AppleCore-3.3.13.jar` → `AppleCore-3.4.0.jar`
- Hodgepodge: `hodgepodge-2.7.227.jar` → `hodgepodge-2.8.20.jar`
- CoreTweaks: `coretweaks-0.3.4.8-GTNH.jar` → `coretweaks-0.3.6.1-GTNH.jar`
- Angelica: `angelica-2.2.46.jar` → `angelica-2.2.50.jar`
- Applied Energistics 2 Unofficial: `appliedenergistics2-rv3-beta-1104-GTNH.jar` → `appliedenergistics2-rv3-beta-1107-GTNH.jar`
- Wireless Crafting Terminal: `WirelessCraftingTerminal-1.12.17.jar` → `WirelessCraftingTerminal-1.13.1.jar`
- OpenComputers: `OpenComputers-1.12.71-GTNH.jar` → `OpenComputers-1.13.3-GTNH.jar`
- Railcraft: `Railcraft-9.17.37.jar` → `Railcraft-9.18.2.jar`
- Et Futurum Requiem: `etfuturum-2.6.66-GTNH.jar` → `etfuturum-2.7.8-GTNH.jar`
- The Spice of Life - Carrot Edition: `SpiceOfLife-2.2.13-carrot.jar` → `SpiceOfLife-2.3.2-carrot.jar`
- Darkerer: `darkerer-1.1.0.jar` → `darkerer-1.2.0.jar`
- CraftTweaker: `CraftTweaker-3.4.8.jar` → `CraftTweaker-3.5.0.jar`
- ServerUtilities: `ServerUtilities-2.5.4.jar` → `ServerUtilities-2.5.10.jar`
- NetherPortalFix: `netherportalfix-1.4.0.jar` → `netherportalfix-1.5.0.jar`
- NaturesCompass: `naturescompass-1.5.2-GTNH.jar` → `naturescompass-1.6.1-GTNH.jar`
- NotEnoughItems: `NotEnoughItems-2.8.176-GTNH.jar` → `NotEnoughItems-2.9.28-GTNH.jar`
- WAILA: `Waila-1.19.36.jar` → `Waila-1.20.4.jar`
- WAILA Harvestability: `WailaHarvestability-1.3.6-GTNH.jar` → `WailaHarvestability-1.4.0-GTNH.jar`
- WAWLA: `Wawla-1.3.5-GTNH.jar` → `Wawla-1.4.1-GTNH.jar`
- InventoryBogoSorter: `bogosorter-1.3.55-GTNH.jar` → `bogosorter-1.4.2-GTNH.jar`
- ModularUI2: `modularui2-2.3.97-1.7.10.jar` → `modularui2-2.4.6-1.7.10.jar`
- MouseTweaks: `MouseTweaks-2.5.4-GTNH.jar` → `MouseTweaks-2.6.0-GTNH.jar`
- Controlling: `controlling-2.1.10.jar` → `controlling-2.2.2.jar`
- Armored Arms: `ArmoredArms-v1.3.9-1.7.10-release.jar` → `ArmoredArms-v1.3.10-1.7.10-release.jar`

## 2026-12-06 — Updates: newest versions for all mods / Обновления: новейшие версии всех модов
- GTNH-org mods no longer wait for the stable GT:NH release (2.9.2): `gtnh_channel = "latest"`, like every other mod
  (~30 of them, e.g. Angelica, Hodgepodge, NEI, AE2, Et Futurum, OpenComputers, Railcraft, had newer releases).
  lwjgl3ify stays pinned at 3.1.0.
- Update log: packwiz's "A supported update system … cannot be found" lines (GitHub mods, checked by our tool) are
  summarised in one line; "all N up to date" when no GitHub mod changed.
- / Моды GTNH теперь тоже обновляются до новейших версий; лог обновления понятнее.

## 2026-12-04 — Mob cap, quick checklist / Лимит мобов, быстрый чек-лист
- ESM `Pathing Cap` 16 → unlimited (-1): every mob that senses you may hunt you, not just 16.
- README: why a night can still be easy (warm-up week, villages, mobs approach from one side).
- TESTING: new "Quick check" list (start, rendering/lighting, mods, mobs with spawn eggs).
- / Без ограничения числа мобов, охотящихся на игрока; README объясняет, почему ночь может быть лёгкой; новый быстрый чек-лист.

## 2026-12-03 — Lighting: Phosphor instead of Lumi / Освещение: Phosphor вместо Lumi
- **removed** Lumi (`lumi-mc1.7.10-1.2.2.jar`) and its dependency ChunkAPI (`chunkapi-mc1.7.10-0.8.4.jar`): with Angelica
  whole chunks got no sky light (black patches, e.g. on oceans).
- ArchaicFix's Phosphor lighting engine **on** (`enablePhosphor=true`, the mod's and GT:NH's default).
- / Lumi удалён (чёрные чанки вместе с Angelica), включён Phosphor из ArchaicFix.

## 2026-12-03 — Harder mobs / Мобы сложнее
- **ESM:** `Xray Mobs` on, but only within 16 blocks — before, mobs only targeted you in sight, so creepers never
  breached walls and zombies rarely dug. Every zombie digs soft blocks (no-tool blocks: any wood, wool, leaves, glass,
  dirt...), pickaxe zombies also stone/cobblestone; HBM concrete/reinforced blocks stay undiggable. Creeper explosions
  start fires (napalm), no charged creepers. TNT zombies on, potion-buffed mobs 5%, creeper-riding spiders 1 in 5.
  Warm-up week and "no hard days" unchanged.
- **SpecialAI:** idle zombies/creepers go for light sources, doors, glass, beds; creepers explode at them.
- **Zombie Awareness:** creepers now react to sound/smell too. Ranges and spawning unchanged.
- / Криперы взрывают стены (взрывы поджигают), все зомби копают мягкие блоки, зомби с киркой — камень; сквозь стены
  мобы чувствуют только в 16 блоках. Бетон и укреплённый камень HBM держат.

## 2026-12-03 — Server settings / Настройки сервера
- New `server/server-defaults.properties`, applied to a **new world** (launcher; start scripts on first start):
  RTG, `difficulty=3`, `allow-flight=true`, `max-players=2`, motd «Ядерный Пиздец, или история о том как мы обдолбались
  Ураном-235», `online-mode=false`, `white-list=true`, `view-distance=24`. Above 20 needs ArchaicFix `raiseMaxRenderDistance` — turned on
  on the server only. CI checks all values. / Новые настройки сервера для нового мира (проверяются в CI).
- Whitelist `server/whitelist.txt` (a_hrulev, catpersikxvz) → `whitelist.json` with offline-mode UUIDs on every start.
  `start.sh`/`start.bat` now use `server.jar --prepare` for all of this. / Белый список с offline-UUID.
- README: how to pre-generate the world with Chunk Pregenerator (EN/RU). / README: предгенерация мира.

## 2026-12-03 — Hosting panel launcher (`server.jar`), RTG worlds
- New release asset `server.jar` for Pterodactyl-style panels (Acore Hosting etc.): first start downloads the server
  files, every start syncs the pack, then starts Forge via lwjgl3ify; refuses Java < 21 with a clear message.
  Optional `launcher.properties` (`packUrl`, `memory`, `jvmArgs`). CI boot test now starts the server through it.
- README: hosting panel steps (EN/RU). / README: инструкция для панели хостинга (EN/RU).
- **New worlds use RTG.** Server: launcher / start scripts set `level-type=RTG` for a new world (CI checks the
  generated world). Singleplayer: **added** Default World Generator (client, `DefaultWorldGenerator-1.7.10-0.1-b13-universal.jar`) → *Create New World* starts on RTG.
  / Новые миры генерируются RTG (сервер и одиночная игра).

## 2026-12-03 — HBM config, mushroom clouds, InventoryBogoSorter, EN/RU

- New `config/hbm.cfg`: the most useful HBM settings in one place (HBM defaults), AE2-breaking 528 option off.
- **Fix: mushroom clouds vanished at some view angles.** Angelica's entity and particle culling ignore HBM's
  "always render" flag → both off in the `config/angelica-options.json` seed.
- **added** InventoryBogoSorter → `bogosorter-1.3.55-GTNH.jar` (replaces Inventory Tweaks; sorting runs on the server)
- **added** ModularUI2 → `modularui2-2.3.97-1.7.10.jar` (needed by InventoryBogoSorter)
- **removed** Inventory Tweaks, FoamFix, LagGoggles Legacy, CreativeCore (no mod in the pack needs it)
- Prism instance icon `fox_legacy`; README, TESTING, instance notes and server scripts in English and Russian.

## 2026-12-03 — sync

- **added** Modernity → `Modernity-f1-3.10.2.zip`

## 2026-12-03 — Angelica-only pack, survival tuning, test channel

- **Angelica is now the only renderer.** `pack-angelica/` and `variants/` are gone; `pack/` is the Angelica pack.
  - **removed** Beddium, FalseTweaks, SmoothFont (client-only) and `config/falsetweaks.cfg`
  - lwjgl3ify `stbiTextureStitching` back on (FalseTweaks gone)
- **removed** BetterQuesting
- **added** Modernity 3.10.2 resource pack (`resourcepacks/`), enabled for new installs via `config/defaultoptions.txt`
- Performance configs as in GT:NH 2.9: `archaicfix`, `coretweaks`, `hodgepodge`, `bugtorch/mixins`, `lwjgl3ify`
- Survival configs: `ESM.cfg` (no x-ray, no Overworld blazes, no hard days, diggers need tools and can't dig HBM
  concrete etc.), `ZombieAwareness/` (sound/scent/light), `SpecialAI.cfg` (no light-smashing, no bored creepers, HBM safe)
- Et Futurum: copper, deepslate, tuff, granite/diorite/andesite, netherite, crying obsidian, roses, raw ores,
  shulkers, elytra, geodes and fossils off (`config/etfuturum/`)
- Updates go to the `test` branch first (`update` → test with the Test instance → `promote`); weekly automatic
  test update; `frozen = true` in `mods.toml` pauses updates. `SETTINGS.md` merged into the README.

## 2026-12-02 — Angelica rendering fixes

- `pack-angelica/` seeds `config/angelica-options.json` (installed only if missing):
  `multi_draw_mode = DIRECT` fixes chunks flickering on Intel iGPUs (Angelica#2338), and
  `enable_deferred_batching = false` fixes Fancy Block Particles filling the screen (Angelica#2237).

## 2026-12-02 — OpenComputers crash fix, Angelica variant, settings guide

- FalseTweaks `threadedChunkUpdates` off (`pack/config/falsetweaks.cfg`). Its OpenComputers mixin
  fails on OC 1.12.6+ → "Critical injection failure … RenderStateMixin" → OpenComputers didn't load.
- New pack `pack-angelica/`: **added** Angelica → `angelica-2.2.46.jar` (GT:NH 2.9.2). It drops Beddium, FalseTweaks and SmoothFont.
  Release has `YaderniyPizdez-Angelica-Prism.zip`.
- `SETTINGS.md`: the in-game config GUI (Carbon Config, Numpad 0) and HBM 528 mode.

## 2026-12-02 — Java 25 for clients

- Beddium: `beddium-mc1.7.10-1.2.5-j8.jar` → `beddium-mc1.7.10-1.2.5-j25.jar`

## 2026-12-02 — sync

- **added** UniMixins → `+unimixins-all-1.7.10-0.3.2.jar`
- **added** GTNHLib → `gtnhlib-0.11.58.jar`
- **added** FalsePatternLib → `falsepatternlib-mc1.7.10-1.12.2.jar`
- **added** CodeChickenCore → `CodeChickenCore-1.4.24.jar`
- **added** CreativeCore → `creativecore-1.4.0-GTNH.jar`
- **added** bdlib → `bdlib-1.11.1-GTNH.jar`
- **added** AppleCore → `AppleCore-3.3.13.jar`
- **added** lwjgl3ify → `lwjgl3ify-3.1.0.jar`
- **added** lwjgl3ify forgePatches (server launcher) → `lwjgl3ify-forgePatches.jar`
- **added** Hodgepodge → `hodgepodge-2.7.227.jar`
- **added** ArchaicFix → `archaicfix-0.8.2.jar`
- **added** CoreTweaks → `coretweaks-0.3.4.8-GTNH.jar`
- **added** BugTorch → `bugtorch-1.3.1.jar`
- **added** Beddium → `beddium-mc1.7.10-1.2.5-j8.jar`
- **added** FalseTweaks → `falsetweaks-mc1.7.10-4.4.5.jar`
- **added** Hbm's Nuclear Tech Mod → `HBM-NTM-.1.0.27_X5896.jar`
- **added** Applied Energistics 2 Unofficial → `appliedenergistics2-rv3-beta-1104-GTNH.jar`
- **added** AE2Stuff → `ae2stuff-0.10.20-GTNH.jar`
- **added** ExtraCells 2 → `ExtraCells-2.5.35.jar`
- **added** Wireless Crafting Terminal → `WirelessCraftingTerminal-1.12.17.jar`
- **added** NotEnoughEnergistics → `NotEnoughEnergistics-1.8.0.jar`
- **added** OpenComputers → `OpenComputers-1.12.71-GTNH.jar`
- **added** Railcraft → `Railcraft-9.17.37.jar`
- **added** Et Futurum Requiem → `etfuturum-2.6.66-GTNH.jar`
- **added** Realistic Terrain Generation → `RTG-1.2.1-GTNH.jar`
- **added** HungerOverhaul → `HungerOverhaul-1.1.0-GTNH.jar`
- **added** The Spice of Life - Carrot Edition → `SpiceOfLife-2.2.13-carrot.jar`
- **added** Darkerer → `darkerer-1.1.0.jar`
- **added** SpecialAI → `SpecialAI-1.2.0.jar`
- **added** BetterQuesting → `BetterQuesting-3.8.94-GTNH.jar`
- **added** CraftTweaker → `CraftTweaker-3.4.8.jar`
- **added** ServerUtilities → `ServerUtilities-2.5.4.jar`
- **added** NetherPortalFix → `netherportalfix-1.4.0.jar`
- **added** NaturesCompass → `naturescompass-1.5.2-GTNH.jar`
- **added** Antique Atlas → `antiqueatlas-4.4.6-GTNH.jar`
- **added** Antique Atlas Overlay → `AntiqueAtlasOverlay-1.7.10-1.2.jar`
- **added** NotEnoughItems → `NotEnoughItems-2.8.176-GTNH.jar`
- **added** WAILA → `Waila-1.19.36.jar`
- **added** WAILA Harvestability → `WailaHarvestability-1.3.6-GTNH.jar`
- **added** WAWLA → `Wawla-1.3.5-GTNH.jar`
- **added** Inventory Tweaks → `inventorytweaks-1.7.1.jar`
- **added** MouseTweaks → `MouseTweaks-2.5.4-GTNH.jar`
- **added** Controlling → `controlling-2.1.10.jar`
- **added** ChunkAPI → `chunkapi-mc1.7.10-0.8.4.jar`
- **added** Carbon Config → `CarbonConfig-1.7.10-2.0.2.1.jar`
- **added** CoroUtil → `coroutil-1.7.10-1.1.6.jar`
- **added** Lumi → `lumi-mc1.7.10-1.2.2.jar`
- **added** FoamFix → `FoamFix-1.7.10-universal-1.0.4.jar`
- **added** spark → `spark-1.10.19-forge1710.jar`
- **added** LagGoggles Legacy → `laggoggles-mc1.7.10-4.17.0.jar`
- **added** Chunk Pregenerator → `Chunk-Pregenerator-1.7.10-4.4.9.3.jar`
- **added** Pam's HarvestCraft → `Pam's HarvestCraft 1.7.10Lb.jar`
- **added** Pam's Harvest the Nether → `Pam's Harvest the Nether 1.7.10a.jar`
- **added** Pam's Simple Recipes → `Pam's Simple Recipes 1.7.10a.jar`
- **added** Pam's Temperate Plants → `Pam's Temperate Plants 1.7.2b.zip`
- **added** Pam's WeeeFlowers → `Pam's WeeeFlowers 1.7.2b.zip`
- **added** Zombie Awareness → `zombieawareness-1.7.10-1.10.jar`
- **added** Epic Siege Mod → `EpicSiegeMod-10.0.148.jar`
- **added** GraveStone Mod → `GraveStone Mod 0.7.10.3.jar`
- **added** Login Shield → `Login_Shield-1.7.10-2-gf6e21a7.jar`
- **added** NotEnoughResources → `NotEnoughResources-1.7.10-0.1.0-128.jar`
- **added** Catalogue Vintage → `catalogue-1.0.8-1.7.10.jar`
- **added** Default Options → `defaultkeys-mc1.7.10-1.0.28.jar`
- **added** TabFaces → `tabfaces-1.0.16.jar`
- **added** Better Ping Display → `BetterPing-1.7.10-1.0.jar`
- **added** CleanView → `CleanView-1.7.10-v2.jar`
- **added** SmoothFont → `SmoothFont-1.7.10-1.15.3.jar`
- **added** Lumy Skin Patch → `LumySkinPatch-1.0.13.jar`
- **added** Armored Arms → `ArmoredArms-v1.3.9-1.7.10-release.jar`
- **added** Dynamic Surroundings → `DynamicSurroundings-1.7.10-1.0.6.4.jar`
- **added** SoundFilters → `SoundFilters-0.8_for_1.7.X.jar`
- **added** Fancy Block Particles → `FancyBlockParticles-1.7.x-2.4.1.jar`


# AI notes (maintained by the assistant)

Persistent working memory for the assistant that maintains this repo. Read this first; update it at the end of every
task. Not user documentation (that is README.md / README.ru.md, kept in sync).

_Last updated: 2026-12 (request 25: `update-now`, config review, questionnaire)._

## The pack

- Forge 1.7.10, ~70 mods, packwiz in `pack/` (`pack.toml` version bumped automatically on update-to-main / promote).
  Angelica only (no Beddium); `lwjgl3ify` pinned to 3.1.0. Java 25 everywhere.
- Users: the owner (`a_hrulev`), a friend (`catpersikxvz`) and a MineStrator server (free plan: 4 GB, stops after
  4 h, no automatic backups). Client: Prism Launcher, instance "Yaderniy Pizdez", icon `fox_legacy`.
  Owner's PC: Windows 11, i5-1335U / Iris Xe, 8 GB RAM, Xmx 4096 — don't change client RAM or server heap.
- Channels: `main` (stable) and `test`. Release `latest` assets: `YaderniyPizdez-Prism.zip`,
  `YaderniyPizdez-Test-Prism.zip`, `YaderniyPizdez-Server.zip`, `server.jar`.
- Server: `server/launcher/Launcher.java` builds `server.jar` (installs/updates the pack, writes server.properties
  defaults, whitelist, seed only while no `world/level.dat`, ad filter for MineStrator `tellraw`, mob phase switch,
  ArchaicFix `raiseMaxRenderDistance=true` server-only). Settings in `launcher.properties`: `mobMode`
  (auto/easy/hard), `hardcoreDay=31`, `autoPregen`, `hostAdFilter`, `packUrl`, `memory`, `jvmArgs`.
- `/warmup` (yp-fixes `WarmupCommand`, dedicated server only, ICommand via java.lang.reflect.Proxy): shows world day
  (DayTime/24000, `/time set` resets it) + hardcore start; ops `add|remove|set N` write `<world>/yp-warmup.properties`
  `extraDays=N`, which the launcher adds to `hardcoreDay` on the next start (per world). Owner asked for +15 days on the
  current world (they run `/warmup add 15` themselves after uploading the new server.jar + pack update).
  Proxy pitfall: mods add default methods to ICommand via mixins (ServerUtilities `serverutilities$hasPermission`, used
  for every PLAYER command; the console skips it). The handler must answer them (invokeDefault / non-null primitives),
  else players get an NPE. CI runs it as a FakePlayer (`YPTEST warmup as player`).
- Mob phases: `pack/config` = easy (days 0–31, near vanilla, occasional block breaking), `pack/hardcore/config` =
  hard (ESM, SpecialAI, ZombieAwareness), applied by the launcher after `hardcoreDay`.
- `fixes/` → `pack/mods/yp-fixes.jar` (built by CI): skeleton melee-AI fix; Railcraft recipes HBM hid (turbine blade =
  3 steel plates, golden ticket = paper + 2 gold nuggets, copper/lead/steel stairs+slabs take ore-dict metal blocks).
  CraftTweaker brackets don't resolve on the dedicated server → recipe changes go in Java here.
- CI: `.github/workflows/modpack.yml` actions: check, lookup, sync, update, `update-now`, promote. Boot test boots a
  real server in `/tmp/srv` with `tools/ci/YPTest.java` (dumps `yp-recipes.tsv`, `yp-ores.tsv`, `yp-ids.tsv`, skeleton
  test) and runs `tools/recipe_conflicts.py --protect ...` (fails if a protected item loses a recipe conflict).
  `update-now` = update straight to main, no boot test / promote (still verifies downloads, bumps version, writes
  CHANGELOG). Scheduled updates go to `test`, auto-promote to main when CI passes.

## Standing decisions (owner's explicit wishes — don't re-propose the rejected ones)

- Language: English everywhere (commands, console/startup output, config comments, scripts, docs, CHANGELOG,
  release notes). Russian ONLY in the README (`README.ru.md` + the link in `README.md`) - user rule 2026-12; the user's
  Russian motd value and the `ru_RU` game translation in `pack/scripts/yp-lang.zs` are data, not text. Final replies short and to the point; verify facts, data current to 2026-12.
- Owner merges PRs (never merge). Work only on the session's branch.
- No: SETTINGS.md, LOD/Distant Horizons, minimap (Antique Atlas only), shaders/resource packs, extra QoL mods,
  Tsar Bomba changes/docs, touching/reporting the Angelica culling bug, lwjgl3ify 3.1.1, Lumi, CP `auto-resume=true`.
  Never remove `ConfigVersion=1.3`. Keep the mushroom-cloud culling change (easy to revert).
- Mods: keep archived mods except ExtraCells 2 (→ AE2FluidCraft-Rework). Railcraft steel tools/armor off (HBM's).
- Server: `allow-flight=true`, `difficulty=hard`, `max-players=2`, `online-mode=false`, `view-distance=24`,
  motd "Ядерный Пиздец, или история о том как мы обдолбались Ураном-235", whitelist the two players, seed
  `4826673760895057785` for new worlds (a custom seed must survive). Never auto-accept the EULA.
  Backups (ServerUtilities): every 15 min, keep 3, no size limit (owner's choice 2026-12); its `/pregen` off (Chunk Pregenerator's wins).
- Mobs (hard): no x-ray beyond 16, no charged creepers, napalm kept, spotting ranges unchanged, no extra spawns,
  villager targeting kept, ESM pathing cap unlimited, concrete holds, bare-handed zombies dig below cobblestone.
  Rejected: x-ray 64, charged creepers, higher ZA ranges, extra hard-phase spawns, ignoring villagers.
- Death: GraveStone, no keepInventory (XP can't be kept with this mod). OC Internet Card default.
- Google Drive: only "AI ACCESS" → "config" (the owner's Prism `config` folder), read-only. Nowhere else.

## Config review (request 25) — results

- Drive `config` vs server-generated configs: 84 identical; the rest differ only because the client rewrote the
  pack's trimmed override files with full comments, or are client-only (angelica, darkerer, NEI, FBP, InvTweaks ...).
  Stale leftovers on Drive (harmless, not shipped): InvTweaks files, `AppliedEnergistics2/extracells.cfg`, `lumi.cfg`.
- IDs: potions vanilla 1–23, HungerOverhaul 24, HBM 62–73; enchantments Railcraft 190–192, Et Futurum 200–202;
  biomes AE2 40, HBM crater 80–82 (Et Futurum nether biomes 200–203 inactive); dimensions 0/−1/1. No clashes.
- Recipe conflicts (109 pairs) are benign except the ones fixed in `yp-fixes` and 4 Railcraft decorative walls
  (Et Futurum `stone_wall` wins; questionnaire Q26). HarvestCraft has some internal unreachable recipes (upstream).
- Shared ore names (copper/lead/steel/sulfur/saltpeter) between Railcraft and HBM: crafting 9 ingots gives HBM's
  block; Railcraft's own blocks are uncraftable (stairs/slabs fixed).
- HBM render-distance clamp is skipped with Angelica loaded — not an issue.
- Questionnaire: `docs/config-questionnaire.md` (27 questions), answered in chat: **keep everything as is** (all
  (a)). Q1: owner would only drop Railcraft ores if existing ones turned into HBM ores — they don't (disabled ore
  blocks become air in generated chunks), so Railcraft ores stay. Don't re-ask these.

## Open items

- Transport mods (request 24, report only): recommended Flan's Mod Ultimate Stuff Edition + one car pack + one plane
  pack; owner hasn't chosen.
- HBM logic-block bug: only a report template (`docs/hbm-logic-block-issue.md`); don't file upstream.

## Working tips (sandbox)

- No local Java; CI builds/tests. `gh run` log downloads fail — read annotations via
  `gh api repos/a-hrulev/yaderniy-pizdez/check-runs/<job>/annotations`. `gh pr edit` fails → `gh api -X PATCH`.
- README-only pushes start no run: `gh workflow run modpack.yml --ref <branch> -f action=sync`.
- packwiz-installer 403 is a flake → rerun after ~60 s. "Duplicate tweaker class MixinTweaker" and spark
  `ThreadDumper` NPE in logs are pre-existing.
- Index refresh: `python3 -c "import sys; sys.path.insert(0,'tools'); import pack; s,_=pack.load_entries(); pack.refresh_index(s)"`.
- Recipe-list reflection: match the output item before calling `getItemDamage()` — some recipes have null-item
  outputs and it throws. Push paths that trigger CI: mods.toml, pack/, tools/, server/, fixes/, the workflow.
- FML 1.7.10 "missing blocks/items" prompt only matches exactly `/fml confirm`; MineStrator's console drops the `/`.
  The launcher rewrites `fml confirm/cancel` and forwards `-D` flags given to server.jar (JVM flags or after `-jar`).
  Launcher changes reach the server only after a merge to main (release.yml) and re-uploading `server.jar`.
- Temporary probes: add a TEMP step that commits CI output, read it, then remove the step and the files.
- The owner may merge a PR at any moment: commits pushed after that are NOT in main (happened with PR #21 -> PR #22).
  When a task continues on a merged PR, check the merge commit contains the last commit; if not, bring it to a new PR.

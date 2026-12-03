# Yaderniy Pizdez

Forge **1.7.10** modpack (~70 mods: HBM NTM, AE2, OpenComputers, Railcraft, Et Futurum, Pam's…), on the
modern 1.7.10 stack: **Java 25 via lwjgl3ify**, UniMixins, Hodgepodge / ArchaicFix / CoreTweaks,
**Angelica** (renderer + shaders), **Lumi** (lighting), **Modernity** resource pack.

Shipped with [packwiz](https://packwiz.infra.link): every Prism launch / server start pulls exactly what is in
[`pack/`](pack) on `main`, verified by sha256.

## Play (Prism Launcher) — once
1. Download **`YaderniyPizdez-Prism.zip`** from [Releases → latest](../../releases/tag/latest).
2. Prism → *Add Instance* → *Import* → pick the zip.
3. Java **25**: *Edit → Settings → Java → Java installation → Download Java* → Java 25 (Adoptium/Temurin), select it.
4. Memory: *Edit → Settings → Java → Memory* — **4 GB** max is plenty; on an 8 GB PC don't go higher.
5. Launch. A small window syncs mods/configs first — that happens on every launch, nothing else to do.

**Already have the old *(Angelica)* instance?** `pack-angelica/` no longer exists. *Edit → Settings → Custom commands*,
in the pre-launch command change `/pack-angelica/pack.toml` to **`/pack/pack.toml`**. Worlds and settings stay.
The old default instance (`/pack/`) needs nothing: it switches from Beddium to Angelica by itself.

## Settings and configs — how they work together
| Kind | Files | What happens to your changes |
|---|---|---|
| **Pack rules** | everything in [`pack/config/`](pack/config) (except seeds) | Kept until the pack ships a new version of *that* file — then replaced. Change these in the repo, not in-game. |
| **Seeds** | `config/angelica-options.json` (list: `preserve` in [`mods.toml`](mods.toml)) | Installed only if missing. Yours forever after. |
| **Yours** | every other config, `options.txt`, keybinds | Never touched by the pack. |

- **In-game config GUI (Carbon Config):** in a world press **Numpad 0** (*Shift + Numpad 0* = mod list). No numpad?
  Rebind under *Options → Controls → Carbon Config*. Main menu: *Mods → mod → Config*. Most options need a restart.
- Carbon edits only **your** game. Gameplay rules (mob AI, Et Futurum, HBM) are decided by the **server**: edit the file
  in the repo's `pack/config/` (or, for files the pack doesn't ship, in the server's `config/`) and restart the server.
- Video settings are Angelica's: *Options → Video Settings*. Resource pack: *Options → Resource Packs* (new installs get
  Modernity enabled via `config/defaultoptions.txt`; existing installs: enable it there once).

### Shipped configs (what and why)
- **Mobs** (`ESM.cfg`, `ZombieAwareness/`, `SpecialAI.cfg`): mobs need line of sight (no x-ray) and find you by
  **sound, smell and visible light** (Zombie Awareness). Quiet, closed, unlit-from-outside shelter = safe; noise
  (mining, fighting, sometimes eating) or a lit open window draws them. No blazes / wither skeletons / creeper riders /
  TNT zombies / ESM forts in the Overworld, no ESM "hard days" (they spawned mobs inside lit houses). Zombies dig
  only with a proper tool and **never through HBM concrete/ducrete/reinforced blocks, bunker/blast doors, obsidian, iron**.
- **Et Futurum** (`etfuturum/`): no copper, deepslate/tuff, granite/diorite/andesite, netherite/ancient debris/smithing
  table, crying obsidian, old rose, wither rose, raw ores, shulkers/shulker boxes, elytra, geodes, fossils — nothing
  that competes with HBM's ores in underground stone. Changes to world generation only affect **new** chunks.
- **Performance** (`archaicfix`, `coretweaks`, `hodgepodge`, `bugtorch/mixins`, `lwjgl3ify`): the overrides GT:NH 2.9
  uses with the same Angelica + Hodgepodge stack. ArchaicFix's Phosphor must stay **off** (Lumi replaces it).
- **Angelica seed:** *Multi-Draw Mode = Direct* (chunk flicker on Intel iGPUs, [Angelica#2338](https://github.com/GTNewHorizons/Angelica/issues/2338))
  and *Particle Batching = off* (Fancy Block Particles bug, [Angelica#2237](https://github.com/GTNewHorizons/Angelica/issues/2237)).

### HBM: `config/hbm.cfg` (not shipped — edit on the server and on every client)
| What | Category → key | Default |
|---|---|---|
| **528 mode** (hard mode), needed for the `X528_*` keys | `528` → `enable528Mode` | false |
| ↳ **makes AE2 unusable** — set false in this pack | `528` → `X528_enable528ExplosiveEnergistics` | true |
| ↳ other 528 extras (coltan deposit, mines, Nether burn, pressurized recipes, machine gravity) | `528` → `X528_*` | true |
| Less Bullshit Mode (easier, forced off with 528) | `LESS BULLSHIT MODE` → `enableLessBullshitMode` | false |
| Post-impact sky; set false if Darkerer's darkness misbehaves | `01_general` → `1.32_enableImpactWorldProvider` | true |
| Faster MK5 nukes (ms per tick spent on the blast; 100 ≈ 2× faster, server TPS drops while it runs) | `06_explosions` → `6.02_mk5BlastTime` | 50 |
| Faster fallout spreading (ticks between fallout chunks; 1–2 = faster) | `06_explosions` → `6.04_falloutDelay` | 4 |

528 world generation only appears in new chunks. Client-side HBM toggles: `/ntmclient`.

## Troubleshooting
| Problem | Fix |
|---|---|
| Launch fails at "pre-launch command" | Internet/GitHub down, or the URL is wrong: *Edit → Settings → Custom commands* must contain `…/main/pack/pack.toml`. |
| Chunks flicker / disappear | *Video Settings → Advanced → Multi-Draw Mode → Direct*. |
| Particles all over the screen | *Video Settings → Advanced → Particle Batching → off*. |
| Low FPS | *Video Settings*: render distance 8–10, shaders off; pause Fancy Block Particles (its key is under *Options → Controls*) or remove it and Dynamic Surroundings. Max memory 4 GB, not more. |
| Chunks update late after explosions | *Video Settings → Performance → Always Defer Chunk Updates → off* (costs FPS). |
| Messed up a setting | Close the game, delete that file in the instance's `.minecraft/config/` (or `options.txt` for video/keys). It comes back with defaults — pack configs come back from the pack on the next launch. |
| Mod settings I changed got reset | That file is a pack rule (see table above) and the pack updated it. Ask for the change in the repo. |
| "Missing blocks/items" prompt on world load | The pack removed a mod or block. Make a backup, then confirm. Server: start once with `JAVA_ARGS=-Dfml.queryResult=confirm`. |
| Crash | Send `crash-reports/…txt` and `logs/fml-client-latest.log` via [mclo.gs](https://mclo.gs). |
| Someone needs to see your settings | Prism → right-click instance → *Folder* → zip `.minecraft/config` (+ `options.txt`) and send it. |

## Server — once
```bash
# needs Java 25 (21 also works server-side), ~6 GB RAM.  Plain Forge/lwjgl3ify — NOT Thermos/Crucible (HBM refuses them)
unzip YaderniyPizdez-Server.zip && cd server
echo eula=true > eula.txt
./start.sh                  # Windows: start.bat     options: JAVA=/path/java MEM=8G ./start.sh
```
Each start syncs the server-side mods and configs (client-only mods are skipped) and launches
`lwjgl3ify-forgePatches.jar` with `@java9args.txt`. If GitHub is unreachable it starts with what it has.

## Updates: pause and test channel
Mods are **never** updated on players by themselves. Versions only change when an `update` runs, and that goes to the
**test channel** first:

1. *Actions → Modpack → Run workflow → `update`* (or the automatic Monday run) → builds and boot-tests the newest
   versions and pushes them to the **`test` branch**. Main is untouched.
2. Play-test with the **Test instance** (`YaderniyPizdez-Test-Prism.zip`, or copy your instance in Prism and change the
   URL to `…/test/pack/pack.toml`). Copy a world into it to test on real saves. Checklist: [TESTING.md](TESTING.md).
3. All good → *Run workflow → `promote`* → main = test, everyone gets it on the next launch.
   Something broke → don't promote; pin the bad mod (`version = "…"`) in `mods.toml` and run `update` again.

**Pause everything:** `frozen = true` under `[settings]` in `mods.toml` — `update` and the Monday run do nothing.
Want to skip testing once: `update` with *target = main*.

## Maintain
Everything is driven by **[`mods.toml`](mods.toml)** (format explained at its top). You never touch `pack/mods/` by hand.

| I want to… | Do this |
|---|---|
| add / remove a mod | edit `mods.toml` (GitHub web editor is fine) → commit |
| update mods | *Actions → Modpack → Run workflow → `update`* (optional: list ids to update only those) → test → `promote` |
| see what would update | same, `check` |
| pin a version | `version = "<tag / CF file-id>"` in its block |
| ship a config | put the file in `pack/config/`; if players should keep their edits, also list it under `preserve` |

On each change the **Modpack** workflow: resolves versions → verifies every file downloads →
**boots a real Forge + lwjgl3ify server on Java 25 with the whole pack** → only then commits `pack/` and [`CHANGELOG.md`](CHANGELOG.md).
If it fails, nothing reaches players; the error shows as an annotation on the run. (Client-only mods can't be boot-tested in CI — that's what the test instance is for.)

Version rules: GTNH-org mods follow the newest **stable GT:NH release** (tested together; set
`gtnh_channel = "latest"` to go bleeding-edge); everything else takes the highest non-prerelease version.
CurseForge dependencies are **not** auto-added — list them in `mods.toml`.

Local use (optional): `python tools/pack.py sync|update|check|list|lookup` (Python 3.11+, [packwiz](https://github.com/packwiz/packwiz) on PATH for CurseForge mods).

**When lwjgl3ify changes version** (it's pinned in `mods.toml` because the Prism instance carries matching
library patches): run *Actions → Build instance & server zips*, then re-import the Prism zip (worlds/settings: copy `saves/`, `options.txt`).

## Notes
- Do **not** add OptiFine, FastCraft, Neodymium, Beddium, FalseTweaks, SmoothFont or an entity-culling mod: Angelica
  already has terrain rendering, entity/particle/tile-entity culling and its own font renderer.
- Angelica + Lumi: one open Lumi issue ([GTMEGA/Lumi#12](https://github.com/GTMEGA/Lumi/issues/12)). If lighting looks wrong, report it there.
- Shaders break HBM guns (fix: *Shader Fixer*).
- Fancy Block Particles and Dynamic Surroundings are the heaviest client mods here; drop them first on weak PCs.

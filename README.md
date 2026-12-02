# Yaderniy Pizdez

Forge **1.7.10** modpack (~70 mods: HBM NTM, AE2, OpenComputers, Railcraft, Et Futurum, Pam's…), on the
modern 1.7.10 stack: **Java 25 via lwjgl3ify**, UniMixins, Hodgepodge / ArchaicFix / CoreTweaks,
**Beddium + FalseTweaks** (renderer, or **Angelica** as an alternative), **Lumi** (lighting).

Shipped with [packwiz](https://packwiz.infra.link): every Prism launch / server start pulls exactly what is in
[`pack/`](pack) on `main`, verified by sha256.

## Play (Prism Launcher) — once
1. Download **`YaderniyPizdez-Prism.zip`** from [Releases → latest](../../releases/tag/latest).
2. Prism → *Add Instance* → *Import* → pick the zip.
3. Java **25** is required (Beddium only ships Java 8 and Java 25 builds, and the Java 8 one refuses to run with lwjgl3ify):
   *Edit → Settings → Java → Java installation → Download Java* → Java 25 (Adoptium/Temurin), select it.
4. Memory: *Edit → Settings → Java → Memory* — **4 GB** max is plenty; on an 8 GB PC don't go higher.
5. Launch. A small window syncs mods/configs first — that happens on every launch, nothing else to do.

Changing settings in-game (Numpad 0) and HBM's 528 mode: see **[SETTINGS.md](SETTINGS.md)**.

## Renderer: Beddium or Angelica
Two packs come from the same `mods.toml`. The **server is the same for both**, so every player can pick their own.

| | Beddium (default) | Angelica |
|---|---|---|
| pack URL | `…/main/pack/pack.toml` | `…/main/pack-angelica/pack.toml` |
| renderer mods | Beddium + FalseTweaks + SmoothFont | Angelica (GT:NH-stable version) |
| shaders | no | yes (Iris backport) |
| Prism zip | `YaderniyPizdez-Prism.zip` | `YaderniyPizdez-Angelica-Prism.zip` |

**To switch an existing instance:** *Edit → Settings → Custom commands*. In the pre-launch command, change
`/pack/pack.toml` to `/pack-angelica/pack.toml` (or back again). Then launch. The updater removes the other renderer's jars by itself.
Worlds and settings stay. Or import the other zip as a second instance.

The Angelica pack seeds `config/angelica-options.json` with two settings. The file is only written when it doesn't exist yet,
so your own video settings are kept:
- **Multi-Draw Mode = Direct.** With lwjgl3ify, Angelica's first launch picks *Indirect*. On Intel's Windows OpenGL driver
  (Iris Xe etc.) that makes whole chunks flicker in and out ([Angelica#2338](https://github.com/GTNewHorizons/Angelica/issues/2338)).
- **Particle Batching = off.** With Fancy Block Particles on, it sprays particles across the whole screen ([Angelica#2237](https://github.com/GTNewHorizons/Angelica/issues/2237), still open).

You can change both in-game under *Options → Video Settings → Advanced*.

## Server — once
```bash
# needs Java 25 (21 also works server-side), ~6 GB RAM.  Plain Forge/lwjgl3ify — NOT Thermos/Crucible (HBM refuses them)
unzip YaderniyPizdez-Server.zip && cd server
echo eula=true > eula.txt
./start.sh                  # Windows: start.bat     options: JAVA=/path/java MEM=8G ./start.sh
```
Each start syncs the server-side mods (client-only mods are skipped) and launches
`lwjgl3ify-forgePatches.jar` with `@java9args.txt`. If GitHub is unreachable it starts with what it has.

## Maintain
Everything is driven by **[`mods.toml`](mods.toml)** (format explained at its top). You never touch `pack/mods/` by hand.

| I want to… | Do this |
|---|---|
| add / remove a mod | edit `mods.toml` (GitHub web editor is fine) → commit |
| update all mods | *Actions → Modpack → Run workflow → `update`* (optional: list ids to update only those) |
| see what would update | same, `check` |
| pin a version | `version = "<tag / CF file-id>"` in its block |
| ship a config | put the file in `pack/config/` (Angelica-only override: `variants/angelica/config/`) |
| renderer-specific mod | add `renderer = "beddium"` or `"angelica"` to its block (client-only mods) |

On each change the **Modpack** workflow: resolves versions → verifies every file downloads →
**boots a real Forge + lwjgl3ify server on Java 25 with the whole pack** → only then commits `pack/`, the generated `pack-angelica/` and [`CHANGELOG.md`](CHANGELOG.md).
If it fails, nothing reaches players; the error shows as an annotation on the run. (Client-only mods can't be boot-tested in CI.)

Version rules: GTNH-org mods follow the newest **stable GT:NH release** (tested together; set
`gtnh_channel = "latest"` to go bleeding-edge); everything else takes the highest non-prerelease version.
CurseForge dependencies are **not** auto-added — list them in `mods.toml`.

Local use (optional): `python tools/pack.py sync|update|check|list|lookup` (Python 3.11+, [packwiz](https://github.com/packwiz/packwiz) on PATH for CurseForge mods).

**When lwjgl3ify changes version** (it's pinned in `mods.toml` because the Prism instance carries matching
library patches): run *Actions → Build instance & server zips*, then re-import the Prism zip (worlds/settings: copy `saves/`, `options.txt`).

## Notes
- `pack/config/lwjgl3ify.cfg` turns off lwjgl3ify's `stbiTextureStitching` — FalseTweaks' `textureOptimizations` does the same job (plus threaded animated textures) and refuses to start next to it.
- `pack/config/falsetweaks.cfg` turns off FalseTweaks' `threadedChunkUpdates`. Its OpenComputers mixin no longer matches OC 1.12.6+
  ("Critical injection failure … RenderStateMixin", OpenComputers fails to load). Re-enable it when a FalseTweaks release after 4.4.5 fixes that.
- `pack/config/archaicfix.cfg` turns off ArchaicFix's Phosphor — Lumi replaces it and both enabled = startup crash (caught by CI).
  Lumi also flips CoreTweaks `fix_heightmap_range` to false on first launch.
- Do **not** add OptiFine, FastCraft, Neodymium or another entity-culling mod. Never put Angelica and Beddium in the same pack.
- Angelica + Lumi: there is an open Lumi issue ([GTMEGA/Lumi#12](https://github.com/GTMEGA/Lumi/issues/12)). Lumi has to stay, because the server runs it.
  If the Angelica pack shows lighting bugs, report them there or go back to Beddium.
- HBM: `/ntmclient` for client toggles. Its `1.32_enableImpactWorldProvider` is known to clash with Hardcore Darkness — if Darkerer's darkness misbehaves, set it to false.
  Shaders break HBM guns (fix: *Shader Fixer*) — shaders need Angelica anyway.
- Fancy Block Particles and Dynamic Surroundings are the heaviest client mods here; drop them first on weak PCs.

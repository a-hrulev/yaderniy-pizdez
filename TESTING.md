# Testing a pack update

Use the **Test instance** (`YaderniyPizdez-Test-Prism.zip`, follows the `test` branch) after every `update`.
CI already proved that every file downloads and that a dedicated server boots. This list covers what CI can't check:
the client, the renderer, and real worlds. About 15 minutes.

**Tools:** Prism Launcher · Java 25 · the game's own **F3** screen · **spark** (in the pack: `/spark tps`,
`/spark profiler`) · [mclo.gs](https://mclo.gs) to share logs. Prism → right-click instance → *Folder* opens the files.

## 0. Prepare (once per test)
- [ ] *Actions → Modpack* run is green and its summary lists the changes (or read [CHANGELOG.md](CHANGELOG.md) on the `test` branch).
- [ ] Copy a **backup** of a real world into the Test instance's `.minecraft/saves/` (never test on the only copy).

## 1. Client
- [ ] Launch the Test instance: the updater window finishes, the main menu appears, no crash.
- [ ] *Mods* list: count is plausible, no red entries. `logs/fml-client-latest.log` has no `Critical injection failure` and no `Exception` from a mod that was updated.
- [ ] Main menu → *Options → Resource Packs*: Modernity listed. *Video Settings* opens (Angelica pages).
- [ ] **New world** (creative, RTG terrain): fly ~500 blocks. No missing/flickering chunks, no pink-black textures, F3 FPS stays sane.
- [ ] **Your copied world**: loads with **no "missing blocks/items" prompt** (if one appears: an update removed something — stop, don't promote).
- [ ] Open one GUI each from HBM, AE2 (terminal), OpenComputers (case), Railcraft, NEI (`R`/`U` on an item), Pam's.
- [ ] Mobs at night (survival): zombies come to noise, don't see through walls; place HBM concrete — a pickaxe zombie can't dig it.
- [ ] Optional, if HBM/Angelica/Lumi changed: detonate a small HBM bomb (e.g. a mini-nuke) far from base; game keeps running, chunks re-render.
- [ ] Optional, if shaders are used: enable one shader pack, look around for 30 s.

## 2. Server (dedicated, only if server-side mods changed)
CI's boot test already started a real server. For a full check, run a **copy** of the server on the test channel:
- [ ] Copy the server folder, then start it with `PACK_URL=https://raw.githubusercontent.com/a-hrulev/yaderniy-pizdez/test/pack/pack.toml ./start.sh` (Windows: `set PACK_URL=…` then `start.bat`). Use a world **copy**.
- [ ] Console reaches `Done (…)`, no "missing blocks" prompt.
- [ ] Join with the Test instance; walk around 2 minutes; `/spark tps` shows ~20 TPS when idle.
- [ ] `stop` — no exceptions while saving.

## 3. Decide
- All good → *Actions → Modpack → Run workflow → `promote`*.
- A problem → don't promote. Find the mod in the CHANGELOG, pin its old version in `mods.toml`
  (`version = "<old tag / CF file-id>"`), run `update` again, re-test. Share logs via mclo.gs when asking for help.

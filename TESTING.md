# Testing a pack update

Use the **Test instance** (`YaderniyPizdez-Test-Prism.zip`, follows the `test` branch) after every `update`.
CI already proved that every file downloads and that a dedicated server boots. This list covers what CI can't check:
the client, the renderer and real worlds.

**Tools:** Prism Launcher · Java 25 · **F3** screen · **spark** (in the pack: `/spark tps`, `/spark profiler`) ·
[mclo.gs](https://mclo.gs) to share logs. Prism → right-click the instance → *Folder* opens the files.

### 0. Prepare (once per test)
- [ ] *Actions → Modpack* run is green and its summary lists the changes (or read [CHANGELOG.md](CHANGELOG.md) on the `test` branch).
- [ ] Copy a **backup** of a real world into the Test instance's `.minecraft/saves/` (never test on the only copy).

### 1. Quick check
About 20 minutes. Use it after any change, or when something feels wrong. Go from top to bottom.

**Start**
- [ ] The updater window finishes, the main menu appears, no crash. The *Mods* list has no red entries.
- [ ] *Options → Resource Packs*: Modernity is active. *Options → Language*: switching to Russian works.
- [ ] **Your copied world** (if any) loads with **no "missing blocks/items" prompt**. If the prompt appears, an update removed something: stop.

**Rendering and lighting** (new world, *Creative*; the world type should already be RTG)
- [ ] Fly ~500 blocks in a straight line: terrain keeps loading, no holes or flickering chunks, no pink/black textures.
- [ ] Daytime over an ocean and over land: **no black squares** (lighting). A torch lights its surroundings; placing
      and breaking a block leaves no dark spot.
- [ ] *F3*: FPS is reasonable for your PC; *Video Settings* opens (Angelica pages).
- [ ] `/time set 14000`: night is properly dark (Darkerer); sky, stars, clouds and water look normal.
- [ ] Optional, if you use shaders: enable one shader pack, look around for 30 s.

**Mods**
- [ ] NEI: `R` / `U` on an item shows recipes / uses. Middle-click in a chest sorts it.
- [ ] Open one GUI each from HBM, AE2 (terminal), OpenComputers (case), Railcraft, Pam's.
- [ ] HBM, far from anything you care about: detonate a small nuke (e.g. Fat Man launcher). The mushroom cloud stays
      visible while you turn around; blocks break within seconds; chunks re-render.

**Mobs** — hardcore mode (from day 32). Singleplayer always runs the easy warm-up, so test on a server **copy** with
`mobMode=hard` in `launcher.properties` (see section 2), at night, with spawn eggs:
- [ ] Build a small **wooden** hut with a glass window, a door and a torch inside. Stand inside. Place 3 zombie and
      2 creeper spawn eggs ~10 blocks away, then `/gamemode 0`.
- [ ] Zombies break the door and dig through wood/glass. A creeper that can't see you blows a hole in the wall, and the
      explosion starts a fire.
- [ ] Repeat with a **cobblestone** hut: zombies don't dig it bare-handed (throw them an iron pickaxe: they pick it up
      and dig); creepers blow holes in it.
- [ ] Repeat with an **HBM concrete** hut (no window, or HBM reinforced glass): nobody gets in, creeper explosions leave it intact.
- [ ] Mobs further than 16 blocks don't come straight at you through walls; noise (mining, fighting) brings them.

### 2. Server (only if server-side mods changed)
CI's boot test already started a real server. For a full check, run a **copy** of the server on the test channel:
- [ ] Copy the server folder, start it with `PACK_URL=https://raw.githubusercontent.com/a-hrulev/yaderniy-pizdez/test/pack/pack.toml ./start.sh`
  (hosting panel: put `packUrl=…/test/pack/pack.toml` into `launcher.properties`, restart; delete the line afterwards)
      (Windows: `set PACK_URL=…` then `start.bat`). Use a world **copy**.
- [ ] Console reaches `Done (…)`, no "missing blocks" prompt.
- [ ] Join with the Test instance, walk around 2 minutes; `/spark tps` shows ~20 TPS when idle.
- [ ] `stop` — no exceptions while saving.

### 3. Decide
- All good → *Actions → Modpack → Run workflow → `promote`*.
- A problem → don't promote. Find the mod in the CHANGELOG, pin its old version in `mods.toml`
  (`version = "<old tag / CF file-id>"`), run `update` again, re-test. Share logs via mclo.gs when asking for help.

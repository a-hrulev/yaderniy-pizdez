# Settings you may want to change

## In-game config screen (Carbon Config)
Carbon Config (in the pack for Chunk Pregenerator) shows **every mod's Forge config** in a GUI:

- **In a world:** press **Numpad 0** to open the list of all mods' configs. **Shift + Numpad 0** opens the Forge mod list instead.
  No numpad? Rebind it under *Options → Controls → Carbon Config → "Open ModList"*.
- **Main menu:** *Mods → pick a mod → Config*.
- Most options only apply after a **game restart**.
- Carbon edits the configs of **your own game**. For the server, edit the files in the server's `config/`
  folder and restart it.

> These three files are **reset on every launch**, because the pack needs them to start:
> `config/archaicfix.cfg`, `config/lwjgl3ify.cfg`, `config/falsetweaks.cfg`.
> To change them for everyone, edit them in [`pack/config/`](pack/config) (or `variants/angelica/config/`).
> All other configs are yours and are never overwritten.

## HBM's Nuclear Tech: `config/hbm.cfg`

| What | Category → key | Default |
|---|---|---|
| **528 mode** (hard mode). Main switch, needed for the `X528_*` toggles below | `528` → `enable528Mode` | false |
| ↳ ReaSim boilers forced on RBMK | `528` → `X528_forceReasimBoilers` | true |
| ↳ one big coltan deposit somewhere in the world | `528` → `X528_enableColtanDeposit` | true |
| ↳ coltan as normal ore instead | `528` → `X528_enableColtanSpawning` | false |
| ↳ anti-tank mines all over the world | `528` → `X528_enableBosniaSimulator` | true |
| ↳ players burn in the Nether | `528` → `X528_enable528NetherBurn` | true |
| ↳ some recipes need pressurized fluids | `528` → `X528_enable528PressurizedRecipes` | true |
| ↳ **makes AE2 unusable** | `528` → `X528_enable528ExplosiveEnergistics` | true |
| ↳ big machines need foundations, or they tilt and break | `528` → `X528_enable528MachineGravity` | true |
| **Less Bullshit Mode** (easier). Forced off while 528 is on | `LESS BULLSHIT MODE` → `enableLessBullshitMode` | false |
| Post-impact sky/lighting. Turn off if Hardcore Darkness misbehaves | `01_general` → `1.32_enableImpactWorldProvider` | true |
| NTM's custom skyboxes | `01_general` → `1.31_enableSkyboxes` | true |

**To switch on 528 mode:**
1. Set `enable528Mode=true` on the **server and on every client**, so recipes and NEI match.
2. Note that this pack has AE2. Set `X528_enable528ExplosiveEnergistics=false` if you want to keep using it.
3. Restart.
4. The coltan deposit and the mines are world generation, so they only appear in **new chunks**. A fresh world is best.

The client-side HBM toggles are in-game: `/ntmclient`.

## Renderer (Beddium ↔ Angelica)
See the [README](README.md#renderer-beddium-or-angelica). Switching renderers is a URL change, not a config change.

# HBM bug report template · Шаблон отчёта об ошибке HBM

**EN:** Only if you want to report it yourself (the pack works around it either way). Open
<https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/issues/new>, paste the title and everything under the line below, and
fill in the `<…>` parts: coordinates from your server log, plus the HBM version if it has changed. You can also attach
`logs/fml-server-latest.log` via [mclo.gs](https://mclo.gs).

**RU:** Только если хотите сообщить сами (пак обходит проблему в любом случае). Откройте
<https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/issues/new>, вставьте заголовок и всё, что ниже линии, и заполните
`<…>`: координаты из лога сервера и версию HBM, если она сменилась. Можно приложить `logs/fml-server-latest.log` через
[mclo.gs](https://mclo.gs). Отчёт пишется на английском, так что текст ниже переводить не нужно.

**Title:** `Trap rooms: stale TileEntityWandLogic logs "isn't a logic block … cancelling!" every tick, forever`

---

**Version:** HBM NTM 1.0.27_X5896 (Forge 1.7.10-10.13.4.1614), dedicated server. Also reproduced in current `master`
(the code below is unchanged).

**What happens**
After world generation, some structure trap rooms leave a `TileEntityWandLogic` behind at a position whose block is no
longer a `BlockWandLogic`. Every tick that chunk is loaded, the server logs:

```
[Server thread/WARN] [HBM/]: Somehow the block at: <x>, <y>, <z> isn't a logic block but we're doing a TE update as if it is, cancelling!
```

That means 20 lines per second for each affected block, for as long as the chunk stays loaded (the spawn chunks never
unload). The tile entity is saved with the chunk, so a restart doesn't clear it. In-game the only effect is that this trap
never fires. Breaking the invisible block at that position (`logic_block_invis`) removes the stale tile entity.

**Why** (`BlockWandLogic.TileEntityWandLogic`)
`updateEntity()` calls `replace()` while `triggerReplace` is true. `replace()` returns early when the block isn't a
`BlockWandLogic`, but leaves `triggerReplace` set and the tile entity in place, so the same check fails again every tick:

```java
if (!(worldObj.getBlock(xCoord, yCoord, zCoord) instanceof BlockWandLogic)) {
    MainRegistry.logger.warn("Somehow the block at: ... isn't a logic block but we're doing a TE update as if it is, cancelling!");
    return;   // triggerReplace stays true -> runs again next tick
}
```

**Suggested fix**
In that branch, clear the flag (and drop the orphan) so it only happens once:

```java
triggerReplace = false;
if (worldObj.getTileEntity(xCoord, yCoord, zCoord) == this) worldObj.removeTileEntity(xCoord, yCoord, zCoord);
return;
```

**Steps to reproduce**
1. Dedicated server with HBM 1.0.27_X5896 (we also run RTG and Chunk Pregenerator, but the warning comes from HBM's own
   structure code, and plain exploring triggers it the same way). Seed `12345`.
2. Generate terrain with HBM structures (e.g. `pregen start gen radius test SQUARE 300 300 6`, or fly around).
3. The warning shows up, repeating every tick, at: `<x, y, z from your log>`.

**Minor, related:** `tile.logic_block_invis.name` has no entry in any lang file, so WAILA/NEI show the raw key
(`tile.logic_block_invis.name`).

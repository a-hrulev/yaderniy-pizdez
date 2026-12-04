# Testing a pack update · Проверка обновления сборки

**[English](#english) · [Русский](#русский)**

---

## English

Use the **Test instance** (`YaderniyPizdez-Test-Prism.zip`, follows the `test` branch) after every `update`.
CI already proved that every file downloads and that a dedicated server boots. This list covers what CI can't check:
the client, the renderer and real worlds. About 15 minutes.

**Tools:** Prism Launcher · Java 25 · **F3** screen · **spark** (in the pack: `/spark tps`, `/spark profiler`) ·
[mclo.gs](https://mclo.gs) to share logs. Prism → right-click the instance → *Folder* opens the files.

### 0. Prepare (once per test)
- [ ] *Actions → Modpack* run is green and its summary lists the changes (or read [CHANGELOG.md](CHANGELOG.md) on the `test` branch).
- [ ] Copy a **backup** of a real world into the Test instance's `.minecraft/saves/` (never test on the only copy).

### 1. Client
- [ ] Launch: the updater window finishes, the main menu appears, no crash.
- [ ] *Mods* list: no red entries. `logs/fml-client-latest.log` has no `Critical injection failure` and no `Exception` from an updated mod.
- [ ] *Options → Resource Packs*: Modernity active. *Video Settings* opens (Angelica pages). *Options → Language → Русский* works.
- [ ] **New world** (creative, RTG terrain): fly ~500 blocks. No missing/flickering chunks, no pink-black textures, FPS sane.
- [ ] **Your copied world** loads with **no "missing blocks/items" prompt** (if one appears: an update removed something — stop, don't promote).
- [ ] Open one GUI each from HBM, AE2 (terminal), OpenComputers (case), Railcraft, NEI (`R`/`U` on an item), Pam's.
      Middle-click in a chest sorts it (InventoryBogoSorter).
- [ ] Mobs at night (survival, in a wooden hut): zombies dig in, creepers blow the wall. A pickaxe zombie can't dig HBM concrete; a creeper doesn't break it.
- [ ] If HBM/Angelica/ArchaicFix changed: detonate a small nuke (e.g. Fat Man launcher) far from base. The mushroom cloud
      stays visible while you turn around and look past it; blocks break within seconds; chunks re-render.
- [ ] Optional, if shaders are used: enable one shader pack, look around for 30 s.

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

---

## Русский

После каждого `update` играйте в **тестовой сборке** (`YaderniyPizdez-Test-Prism.zip`, она берёт ветку `test`).
CI уже проверил, что все файлы скачиваются и выделенный сервер запускается. Здесь то, что CI проверить не может:
клиент, рендер и настоящие миры. Около 15 минут.

**Инструменты:** Prism Launcher · Java 25 · экран **F3** · **spark** (есть в сборке: `/spark tps`, `/spark profiler`) ·
[mclo.gs](https://mclo.gs) для логов. Prism → правый клик по сборке → *Папка* (Folder) открывает файлы.

### 0. Подготовка (перед каждой проверкой)
- [ ] Запуск *Actions → Modpack* зелёный, в его сводке перечислены изменения (или см. [CHANGELOG.md](CHANGELOG.md) в ветке `test`).
- [ ] Скопируйте **резервную копию** настоящего мира в `.minecraft/saves/` тестовой сборки (никогда не проверяйте на единственной копии).

### 1. Клиент
- [ ] Запуск: окно обновления доходит до конца, появляется главное меню, без вылета.
- [ ] Список *Моды*: нет красных строк. В `logs/fml-client-latest.log` нет `Critical injection failure` и `Exception` от обновлённого мода.
- [ ] *Настройки → Пакеты ресурсов*: Modernity включён. *Настройки графики* открываются (страницы Angelica). *Настройки → Язык → Русский* работает.
- [ ] **Новый мир** (творчество, рельеф RTG): пролетите ~500 блоков. Чанки не пропадают и не мерцают, нет розово-чёрных текстур, FPS нормальный.
- [ ] **Ваш скопированный мир** загружается **без окна «missing blocks/items»** (если оно есть — обновление что-то удалило: стоп, не делайте promote).
- [ ] Откройте по одному GUI из HBM, AE2 (терминал), OpenComputers (корпус), Railcraft, NEI (`R`/`U` на предмете), Pam's.
      Средняя кнопка мыши в сундуке сортирует его (InventoryBogoSorter).
- [ ] Мобы ночью (выживание, в деревянной хижине): зомби прокапываются, криперы взрывают стену. Зомби с киркой не копает бетон HBM, крипер его не пробивает.
- [ ] Если обновились HBM/Angelica/ArchaicFix: взорвите маленькую ядерную бомбу (например, из ручного Fat Man) подальше от
      базы. Гриб не пропадает, когда вы поворачиваетесь и смотрите мимо него; блоки ломаются за секунды; чанки перерисовываются.
- [ ] По желанию, если пользуетесь шейдерами: включите один шейдерпак, осмотритесь 30 секунд.

### 2. Сервер (только если изменились серверные моды)
CI уже запускал настоящий сервер. Для полной проверки запустите **копию** сервера на тестовом канале:
- [ ] Скопируйте папку сервера, запустите `PACK_URL=https://raw.githubusercontent.com/a-hrulev/yaderniy-pizdez/test/pack/pack.toml ./start.sh`
  (панель хостинга: впишите `packUrl=…/test/pack/pack.toml` в `launcher.properties`, перезапустите; потом удалите строку)
      (Windows: `set PACK_URL=…`, затем `start.bat`). Используйте **копию** мира.
- [ ] Консоль доходит до `Done (…)`, нет вопроса про «missing blocks».
- [ ] Зайдите тестовой сборкой, погуляйте 2 минуты; `/spark tps` показывает ~20 TPS в покое.
- [ ] `stop` — без ошибок при сохранении.

### 3. Решение
- Всё хорошо → *Actions → Modpack → Run workflow → `promote`*.
- Проблема → не делайте promote. Найдите мод в CHANGELOG, закрепите его старую версию в `mods.toml`
  (`version = "<старый тег / CF file-id>"`), снова запустите `update` и проверьте. Логи для помощи — через mclo.gs.

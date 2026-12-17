# Config questionnaire / Опросник по настройкам

Things you **might** want to change. Nothing here is broken — every setting below works as it is now. Reply with the
number and letter (e.g. `3B, 7A, 12C`); anything you skip stays as it is. **(a)** marks the current setting.

Вещи, которые вы **можете** захотеть поменять. Ничего из этого не сломано — всё работает как есть. Ответьте номером
и буквой (например `3B, 7A, 12C`); что пропустите — останется как есть. **(a)** — текущая настройка.

**Answered (2026-12): keep everything as is. / Ответ: всё оставить как есть.**

Sources: your Prism instance's `config` folder plus the configs the server generates (checked 2026-12).
Источник: папка `config` вашего Prism и конфиги, которые создаёт сервер (проверено 2026-12).

---

## World generation / Генерация мира (new chunks only / только новые чанки)

**1. Railcraft ores** (sulfur, saltpeter, poor iron/gold/copper/tin/lead, firestone, dark diamond/emerald/lapis).
Sulfur, saltpeter, copper and lead also come from HBM ores. / Руды Railcraft (сера, селитра, бедные руды, огненный
камень, тёмные алмаз/изумруд/лазурит). Сера, селитра, медь и свинец есть и у HBM.
- **(a)** keep all / оставить все
- **(b)** turn off the ones HBM already has (sulfur, saltpeter, poor copper, poor lead) / убрать дубли HBM
- **(c)** turn off all Railcraft ores / убрать все руды Railcraft

**2. HBM meteors** — rare meteor strikes (each has a 1% chance to start a meteor shower); they make craters and drop
meteorite ore. / Метеориты HBM — редкие падения (1% шанс начать метеоритный дождь); делают воронки, дают метеоритную руду.
- **(a)** on / вкл
- **(b)** half as often, no showers / вдвое реже, без дождей
- **(c)** off / выкл

**3. HBM landmines and radiation hot spots** generated in the world. / Мины и радиоактивные пятна в мире.
- **(a)** both on / оба вкл
- **(b)** hot spots only / только пятна
- **(c)** both off / оба выкл

**4. HBM structures** (ruins, bunkers, crashed vertibirds, aircraft carriers, spires).
/ Постройки HBM (руины, бункеры, разбитые вертолёты, авианосцы, шпили).
- **(a)** on / вкл
- **(b)** fewer (half as often) / реже вдвое
- **(c)** off / выкл

**5. Et Futurum structures**: ocean monuments (no guardians in 1.7.10), ruined portals, shipwrecks, mesa mineshafts.
(Amethyst geodes, fossils, deepslate, tuff, granite/diorite/andesite and Et Futurum copper are already off.)
/ Постройки Et Futurum: океанские монументы (без стражей), разрушенные порталы, кораблекрушения, шахты в мезе.
(Жеоды, окаменелости, глубинный сланец, туф, гранит/диорит/андезит и медь Et Futurum уже выключены.)
- **(a)** all on / все вкл
- **(b)** monuments off (empty without guardians) / убрать монументы (пустые без стражей)
- **(c)** all off / все выкл

**6. Ravines** (Realistic Terrain Generation turns them off). / Ущелья (RTG их отключает).
- **(a)** off / выкл
- **(b)** on / вкл

## Nuclear stuff / Ядерные механики HBM

**7. Radiation in chunks** (contaminated chunks, fallout after nukes; strong radiation kills grass, leaves and plants
around it). / Радиация в чанках (заражение, осадки после ядерных взрывов; сильная радиация убивает траву, листву и
растения вокруг).
- **(a)** on / вкл
- **(b)** chunk radiation on, but it doesn't change blocks / радиация есть, но блоки не меняет
- **(c)** item/block radiation only, no chunk radiation / радиация только от предметов и блоков

**8. Pollution**: soot fog, lead poisoning, mobs get stronger in polluted areas and skeletons get guns.
/ Загрязнение: смог из сажи, отравление свинцом, мобы сильнее в загрязнённых местах, скелеты с оружием.
- **(a)** all on / всё вкл
- **(b)** keep fog/poisoning, no mob buffs or skeleton guns / смог и отравление есть, без усиления мобов и оружия
- **(c)** all off / всё выкл

**9. Item hazards**: asbestos, coal dust, hot items burn you. / Опасные предметы: асбест, угольная пыль, горячие.
- **(a)** on / вкл
- **(b)** off / выкл

**10. HBM events**: radiation elementals after meltdowns (on), the Maskman boss (on), structures infested with glyphid
bugs (on); FBI raids are off. / События HBM: радиационные элементали после аварий (вкл), босс Maskman (вкл), постройки с
жуками-глифидами (вкл); рейды ФБР выкл.
- **(a)** keep as is / оставить
- **(b)** also turn on FBI raids (agents break your machines) / включить и рейды ФБР
- **(c)** turn off elementals and glyphid structures / выключить элементалей и постройки с глифидами

**11. Nuke fallout area** (100% of each bomb's base radius; bigger = more lag after big bombs). Tsar Bomba is not
touched. / Радиус осадков (100% от базового радиуса бомбы; больше — сильнее лаги). Царь-бомбу не трогаем.
- **(a)** 100%
- **(b)** 50%
- **(c)** 150%

**12. HBM tool abilities** (vein mining, 3×3 hammer, auto-smelt, silk/luck switching on HBM tools).
/ Способности инструментов HBM (жилы, молот 3×3, автоплавка, шёлк/удача).
- **(a)** all on / все вкл
- **(b)** no vein mining / без копания жилами
- **(c)** all off / все выкл

**13. HBM guide book on first join and chat message on login.** / Книга-гайд HBM при первом входе и сообщение в чате.
- **(a)** both on / оба вкл
- **(b)** book only / только книга
- **(c)** both off / оба выкл

## Food and farming / Еда и фермы

**14. Crop and tree growth** (Hunger Overhaul): crops, saplings, cactus, sugar cane and nether wart grow **4×
slower**, 2× slower more in the wrong biome or without sky light. / Рост растений: в **4 раза медленнее**, ещё в 2 раза
медленнее в неподходящем биоме или без неба.
- **(a)** 4× slower / в 4 раза
- **(b)** 2× slower / в 2 раза
- **(c)** vanilla speed / как в ванилле

**15. Animal breeding and growing up**: 4× slower too. / Размножение и рост животных: тоже в 4 раза медленнее.
- **(a)** 4×
- **(b)** 2×
- **(c)** vanilla / ваниль

**16. Hoes and seeds**: wooden and stone hoes can't be crafted, hoes wear 5× faster, grass drops no seeds (tilling
grass gives seeds). / Деревянную и каменную мотыгу нельзя скрафтить, мотыги изнашиваются в 5 раз быстрее, трава не
даёт семян (их даёт вспашка).
- **(a)** keep / оставить
- **(b)** vanilla hoes and seeds / как в ванилле

**17. Healing and hunger**: hunger drains 33% faster; natural healing starts at 3.5 food shanks (vanilla 9) but is
slower; low health/hunger give debuffs. / Голод на 33% быстрее; лечение с 3,5 окорочков (в ванилле 9), но медленнее;
мало здоровья/еды — дебаффы.
- **(a)** keep / оставить
- **(b)** normal hunger speed, keep the rest / обычная скорость голода, остальное оставить
- **(c)** vanilla / ваниль

**18. Food variety** (Spice of Life): the same food fills less if eaten often (last 12 foods); extra hearts at food
milestones (every 50 food points). / Разнообразие еды: одна и та же еда насыщает хуже (последние 12); бонусные сердца
за каждые 50 очков еды.
- **(a)** keep both / оставить оба
- **(b)** variety only, no extra hearts / только разнообразие
- **(c)** both off / оба выкл

## Mobs / Мобы

**19. When the hard mob phase starts** (`hardcoreDay` in the server's `launcher.properties`). / Когда начинается
сложная фаза мобов.
- **(a)** after day 31 / после 31-го дня
- **(b)** after day 14 / после 14-го
- **(c)** after day 60 / после 60-го

**20. Sleeping**: Epic Siege Mod's "Allow Sleep" is off, so you can't sleep through the night.
/ В Epic Siege Mod «Allow Sleep» выключено — ночь не проспать.
- **(a)** no sleeping / спать нельзя
- **(b)** sleeping allowed / спать можно

**21. Other Epic Siege Mod behaviour**: zombies use boats, mobs attack your pets, zombie bites infect villagers,
attacked animals fight back. / Зомби плавают на лодках, мобы атакуют питомцев, укусы заражают жителей, животные
отвечают на атаку.
- **(a)** keep all / оставить всё
- **(b)** leave pets alone / не трогать питомцев
- **(c)** turn all four off / выключить все четыре

**22. Et Futurum mobs**: husks, strays, endermites, bees, foxes, rabbits, brown mooshrooms, nether endermen.
/ Мобы Et Futurum: кадавры, зимогоры, эндермиты, пчёлы, лисы, кролики, бурые грибные коровы, эндермены в аду.
- **(a)** all on / все вкл
- **(b)** no husks/strays (fewer special zombies/skeletons) / без кадавров и зимогоров
- **(c)** tell me which to remove / напишу, каких убрать

**23. Darker nights** (Darkerer, client side, so each player can differ): pitch-black nights and nether, everywhere.
/ Тёмные ночи (на клиенте, у каждого своё): кромешная тьма ночью и в аду, везде.
- **(a)** keep / оставить
- **(b)** overworld only, normal nether / только верхний мир
- **(c)** off / выкл

## Tech and misc / Техника и прочее

**24. AE2 channels**: each cable carries 8 devices (dense cable 32) and needs controllers.
/ Каналы AE2: кабель держит 8 устройств (плотный — 32), нужны контроллеры.
- **(a)** channels on / вкл
- **(b)** channels off (unlimited, simpler) / выкл (без ограничений, проще)

**25. AE2 Tiny TNT breaks blocks.** / Крошечный динамит AE2 ломает блоки.
- **(a)** yes / да
- **(b)** no (damage only) / нет (только урон)

**26. Four Railcraft decorative stone walls can't be crafted** (Et Futurum's stone/brick walls use the same recipe and
win). / Четыре декоративные каменные стены Railcraft нельзя скрафтить (у стен Et Futurum тот же рецепт).
- **(a)** leave it / оставить
- **(b)** give the Railcraft walls their own recipe / дать стенам Railcraft свой рецепт

**27. Railcraft online update check** at start (only writes to the log). / Проверка обновлений Railcraft (только в лог).
- **(a)** on / вкл
- **(b)** off / выкл

**Anything else?** Write the mod and what bothers you. / **Что-то ещё?** Напишите мод и что мешает.

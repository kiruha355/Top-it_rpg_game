# Топ топ айти

Учебный прототип сюжетной университетской RPG на Java и [LibGDX](https://libgdx.com/). На стартовом экране пиксельное название и кнопка «Играть». Кнопка открывает университетский двор, по которому ходит персонаж, рядом стоит NPC, с которым можно поговорить.

## Запуск

Нужна Java 8 или новее, подойдёт и JRE. Для компиляции Gradle использует JDK 17: если его нет, один раз скачает Eclipse Temurin в папку `.gradle/jdks` пользователя.

**Windows:** дважды нажмите `run.bat`, затем кнопку «Играть». Первый запуск идёт дольше: Gradle скачивает себя, JDK 17 и LibGDX, нужен интернет.

Игра собирается под Java 8, поэтому `var`, `record` и другие возможности новее Java 8 в коде недоступны. Версия задаётся параметром `options.release` в корневом `build.gradle`.

**Из терминала** в папке проекта:

```
gradlew lwjgl3:run
```

На macOS/Linux: `./gradlew lwjgl3:run`.

**Из IntelliJ IDEA:** откройте папку проекта, IDEA сама распознает Gradle-проект. Запуск через панель Gradle: `lwjgl3 → Tasks → application → run`. Папка `assets` подключена как ресурсы модуля `lwjgl3`: карта включается в JAR и находится независимо от рабочей папки.

**Готовая сборка:** выполните `gradlew.bat lwjgl3:installDist`. Папку `lwjgl3/build/install/lwjgl3` можно целиком перенести на другой компьютер с Java 8+; запуск в Windows — через `bin/lwjgl3.bat`. Для ZIP-архива используйте `gradlew.bat lwjgl3:distZip` — результат в `lwjgl3/build/distributions`. Java в сборку не включена.

## Управление

- WASD или стрелки — движение. Раскладка клавиатуры не важна.
- E или кнопка «Диалог [E]» — начать разговор с ближайшим NPC; E / Enter / Space — листать страницы диалога.
- I или кнопка «Рюкзак [I]» — открыть или закрыть инвентарь.
- R — вернуться на точку появления.

## Структура

```
art/           исходники карт, в игру не входят
assets/        ресурсы игры (карты, маска проходимости, растровый шрифт BMFont)
core/          логика, экраны, интерфейс и модульные тесты (JUnit 5)
lwjgl3/        запуск на ПК и генераторы ресурсов (карты и шрифт)
```

Пакеты в `core/src/main/java/topit`:

- `TopItGame` — главный класс `Game`, владеет `Painter` и `GameAssets`, переключает экраны.
- `config.GameConfig` — единый класс констант окна, мира, игроков, NPC и UI.
- `assets.GameAssets` — загрузка и освобождение ресурсов через LibGDX `AssetManager`.
- `world` (`World`, `WalkMask`, `Player`, `Npc`) — чистая модель мира, коллизий и сущностей без OpenGL-зависимостей.
- `dialogue` (`Dialogue`, `DialogueNode`, `DialogueLine`, `DialogueChoice`, `DialogueEffect`, `DialogueSession`) — многостраничные и ветвящиеся диалоги.
- `quest` (`Quest`, `QuestStage`, `QuestStatus`, `QuestLog`) — система этапов и журнала заданий.
- `inventory` (`Item`, `InventorySlot`, `Inventory`) — инвентарь со стекуемыми и уникальными предметами.
- `game` (`GameSession`, `StorySetup`) — состояние игровой сессии, объединяющее мир, диалоги, квесты, инвентарь и флаги сюжета.
- `ui` (`UiSkinFactory`, `WorldRenderer`, `DialoguePanel`, `HudOverlay`, `Painter`) — тема `Skin`, Scene2D HUD (`Table`, `Label`, `TextButton`) и отрисовка мира с `BitmapFont`.
- `screen` (`MenuScreen`, `GameScreen`) — экраны меню и игры на Scene2D `Stage` и `FitViewport`.

Логика (`world`, `dialogue`, `quest`, `inventory`, `game`) полностью отделена от отрисовки (`ui`, `screen`) и покрыта тестами в `core/src/test/java/topit`. Запуск тестов: `./gradlew test`.

Для перегенерации растрового шрифта `assets/fonts/pixel.fnt` + `pixel.png`:

```
gradlew lwjgl3:generatePixelFont
```

## Карта

Двор МАИ: `assets/maps/mai-courtyard.png`, 3200×2700, масштаб 12,5 пикселя на метр. Окно показывает область 800×556, камера следует за игроком и останавливается у краёв карты.

Проходимость задаёт `assets/maps/mai-courtyard-walk.png`: чёрно-белая маска, одна её точка равна 4 пикселям карты, белое значит «можно идти». Читает её класс `WalkMask`.

Обе картинки делает генератор `lwjgl3/src/tools/java/topit/tools/CourtyardMapGenerator.java`:

```
gradlew lwjgl3:generateCourtyardMap
```

Исходники лежат в `art/maps`: `university-courtyard-source.png` (исходная картинка фасада ГУК, сгенерирована в ChatGPT) и `mai-courtyard-layout.txt` (контуры зданий в метрах). Генератор вставляет фасад без изменений, а улицу, площадь, здания, деревья и забор школы дорисовывает вокруг него. Вывески магазинов и порядок домов вдоль улицы заданы в генераторе. Часть карты справа от улицы сдвинута от площади на 40 метров, чтобы улица не проходила по самолёту с исходной картинки.

Контуры зданий: © участники [OpenStreetMap](https://www.openstreetmap.org/copyright), лицензия ODbL.

## Холл МАИ

Фон холла: `assets/maps/mai-hall.png`, 1600×1520, маска проходимости `assets/maps/mai-hall-walk.png` в том же формате, что у двора. Обе картинки целиком рисует генератор `lwjgl3/src/tools/java/topit/tools/MaiHallMapGenerator.java` по фотографиям холла, без исходной картинки:

```
gradlew lwjgl3:generateMaiHallMap
```

Внизу карты стеклянные входные двери, турникеты и пост охраны, выше лестница из красного гранита на верхний уровень. Там центральная мраморная лестница и знак «Я ❤ МАИ». На левой стене лифты, магазин и волонтёрский центр, на правой лифты, баннер «МАИ СТОР» и белые двери. Боковые стены генератор рисует развёрткой и поворачивает к залу, поэтому надписи на левой стене читаются снизу вверх, на правой сверху вниз. Надписи набраны игровым шрифтом `assets/fonts/pixel.fnt`. Для точки появления у входа подходит (800, 1340).

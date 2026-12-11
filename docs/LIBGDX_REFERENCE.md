# libGDX в мини-играх

Версия проекта — 1.14.2 (`gradle.properties`). Компиляция — Java 17, проверка сборки — Gradle Wrapper 8.14.3 на JDK 21. Прочитаны соответствующие разделы официальной wiki; книги для этого шага не использовались.

- [Extending the Simple Game](https://libgdx.com/wiki/start/simple-game-extended) — разделы Game и Screen. Владелец экрана управляет его временем жизни. Двор нужен после возврата, поэтому TopItGame сохраняет его экземпляр. Уход из автомата освобождает шрифт и текущую партию.
- [Viewports](https://libgdx.com/wiki/graphics/viewports) — FitViewport, update и apply. Для экрана автомата используется та же виртуальная система 800 × 556, что и для мира. Для меню координаты указателя переводятся через unproject.
- [Polling](https://libgdx.com/wiki/input/polling) — удержание для движения и одиночное нажатие для действий. Интерфейс двора по-прежнему принимает клики через Scene2D Stage.
- [Sound effects](https://libgdx.com/wiki/audio/sound-effects) — короткий WAV загружается как Sound. RhythmGame меняет высоту каждого четвёртого щелчка и освобождает Sound при завершении работы с партией.

В «Зале стражей» тот же FitViewport переводит координаты мыши через unproject. Для непрерывного огня используется isButtonPressed, для начала переката — isKeyJustPressed. [Ввод мыши и клавиатуры](https://libgdx.com/wiki/input/polling), [преобразование координат](https://libgdx.com/wiki/graphics/viewports).

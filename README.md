# 🦜 BirdNursery

Android-приложение для ведения птичьего питомника — создано для амадин Гульда (Gouldian finch): клетки и кормления, карточки птиц с кольцами, учёт гнездования, **генетика окраса** с прогнозом потомства и **родословная с печатью в PDF**.

## 📥 Скачать

- **[Скачать последнюю версию APK](https://github.com/ykrop296/BirdNursery/releases/latest/download/BirdNursery.apk)** — всегда актуальный релиз
- [Страница загрузки](https://ykrop296.github.io/BirdNursery/) — простая страница с кнопкой скачивания
- [Все релизы и список изменений](https://github.com/ykrop296/BirdNursery/releases)

> Требуется Android 7.0+ (minSdk 24). APK подписан debug-ключом — для установки разрешите установку из неизвестных источников.

## ✨ Возможности

### Птицы и клетки
- Учёт клеток и птиц, перемещение птиц между клетками
- Фильтр по полу (самцы / самки), чекбокс «Показывать мёртвых»
- Счётчик живых птиц в клетке
- Отметка «птица погибла» с датой гибели
- Кольца: цветные кружки с номером, дополнительные кольца, заметки к кольцам
- Предустановленные и произвольные цвета колец (палитра)

### Кормления
- Журнал кормлений с таймерами: сколько времени осталось до следующего кормления и когда птенец уже вылетел из гнезда

### Генетика окраса
- Генотипы по трём признакам: голова, грудь, тело (5 локусов, Z-сцепленное наследование)
- Пикер генотипов с зависимостью опций от пола
- **Прогноз потомства** — перебор гамет с вероятностями для пары «самец + самка»
- Картинки фенотипов (110 вариантов окраса)

### Гнездование
- Компактный список гнёзд с количеством яиц
- Экран деталей гнезда, ввод числа вылупившихся птенцов
- Добавление гнезда через нижнюю кнопку «Добавить»

### Родословная
- Дерево предков и потомков, переходы по карточкам родственников
- Печать родословной в PDF через системный диалог печати

## 🛠 Стек

- Kotlin 2.0.21, Jetpack Compose (BOM 2026.03.01), Material 3
- Navigation 3 + kotlinx.serialization
- Room 2.7.1 (KSP), ручные миграции
- AGP 9.0.1, Gradle 9.1.0, compileSdk/targetSdk 36, Java 17

## 🚀 Сборка

```bash
./gradlew assembleDebug        # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # юнит-тесты
```

Открыть проект в Android Studio и запустить конфигурацию `app`.

## 📁 Структура

```
app/src/main/java/com/example/birdnursery/
├── BirdNurseryApp.kt        # Application, ленивые AppDatabase и BirdRepository
├── MainActivity.kt
├── Navigation.kt            # NavDisplay + ключи навигации
├── data/
│   ├── database/            # AppDatabase (версия 8), DAO
│   ├── model/               # Bird, Cage, FeedingRecord, NestingRecord,
│   │                        # GouldianGenetics, BirdRings, NurseryStatus
│   └── repository/          # BirdRepository
└── ui/
    ├── components/          # GouldianBirdImage, RingColor, NurseryVisuals
    └── screens/
        ├── home/            # Клетки, птицы, фильтры, кормления
        ├── addbird/         # Добавление и редактирование птицы
        ├── birddetail/      # Карточка птицы
        ├── nesting/         # Гнёзда
        └── pedigree/        # Родословная и печать в PDF
```

## 🧬 Документация

- [Генетика гульдовых амадин — таблица аллелей и правила наследования](docs/gouldian-genetics.md)
- Машинно-читаемые данные: `app/src/main/assets/genetics/genetics.json`

## 📝 Примечания

- Картинки фенотипов в `app/src/main/assets/genetics/images/` взяты со справочных сайтов [gouldianfinches.eu](http://www.gouldianfinches.eu/) и amadinagouldove.cz и используются в личных/справочных целях; при коммерческом использовании их следует заменить.
- Модель генетики воспроизводит калькулятор gouldianfinches.eu (Leoš Rapant).

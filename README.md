<p align="center">
  <img src="docs/logo.png" width="200" alt="FieldMed Logo">
</p>

<h1 align="center">FieldMed</h1>
# FieldMed 2.0

**Minecraft Java Edition 1.21.1** · **NeoForge / Fabric** · **Java 21** · [GPL-3.0-only](LICENSE)

[English](#english) · [Русский](#russian) · [Animations & recipes / Анимации и рецепты](#gallery) · [Build / Сборка](#build) · [License / Лицензия](#license)

<a id="english"></a>

## English

FieldMed adds five medical supplies and consumables, each with a first-person animation and sound cues. Wrap a bandage around your forearm, open a first aid kit or take a quick sip of cola. Hold the use button until the animation finishes. Releasing it early cancels the action and keeps the item.

Find all five items in the **FieldMed** creative tab. In survival, use the [seven recipes below](#gallery). The bandage has three alternatives with different yields.

### Installation

Use **Minecraft Java Edition 1.21.1** with **Java 21**. Put one FieldMed JAR in the profile’s `mods` folder. Choose the row for your loader. For multiplayer, install matching versions on the client and server.

| Loader | Requirements | FieldMed JAR |
| --- | --- | --- |
| [NeoForge](https://neoforged.net/) | 21.1.268 or newer for Minecraft 1.21.1 | `FieldMed-NeoForge-1.21.1-2.0.jar` |
| [Fabric](https://fabricmc.net/use/installer/) | Loader 0.18.4 or newer and [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.1. Built with 0.116.19+1.21.1 | `FieldMed-Fabric-1.21.1-2.0.jar` |

### Configuration

NeoForge creates `config/fieldmed-server.toml` when a world or server starts. Fabric creates `config/fieldmed.json` when the mod loads. Edit the file for your loader and restart the game or server.

Each item has its own section. Set `healHP` for instant healing (2 HP per heart) and `allowAtFullHealth` to allow use at full health. The `effects` list accepts entries such as `"minecraft:regeneration 5 2"` for Regeneration II lasting five seconds. The `removeEffects` list takes effect IDs such as `"minecraft:poison"`. Use `[]` to clear either list.

<a id="russian"></a>

## Русский

FieldMed добавляет пять расходуемых предметов со звуками и анимациями от первого лица. Игрок обматывает предплечье бинтом, открывает аптечку или делает глоток колы. Удерживайте кнопку использования до конца анимации. Если отпустить её раньше, действие отменится, а предмет сохранится.

В творческом режиме все пять предметов находятся во вкладке **«Полевая медицина»**. Для выживания есть [семь рецептов](#gallery). Бинт можно изготовить тремя способами с разным выходом.

### Установка

Для обеих сборок нужны **Minecraft Java Edition 1.21.1** и **Java 21**. Выберите один загрузчик и поместите соответствующий JAR в папку `mods` игрового профиля. Для сетевой игры установите одинаковые версии мода и зависимостей на клиент и сервер.

| Загрузчик | Требования | Файл мода |
| --- | --- | --- |
| [NeoForge](https://neoforged.net/) | 21.1.268 или новее для Minecraft 1.21.1 | `FieldMed-NeoForge-1.21.1-2.0.jar` |
| [Fabric](https://fabricmc.net/use/installer/) | Loader 0.18.4 или новее и [Fabric API](https://modrinth.com/mod/fabric-api) для 1.21.1. При сборке используется 0.116.19+1.21.1 | `FieldMed-Fabric-1.21.1-2.0.jar` |

### Настройка

NeoForge создаёт `config/fieldmed-server.toml` при запуске мира или сервера. Fabric создаёт `config/fieldmed.json` при загрузке мода. Отредактируйте файл для своего загрузчика и перезапустите игру или сервер.

У каждого предмета есть своя секция. Параметр `healHP` задаёт мгновенное лечение (2 HP за сердце), а `allowAtFullHealth` разрешает применение при полном здоровье. В списке `effects` запись `"minecraft:regeneration 5 2"` даёт регенерацию II на пять секунд. В `removeEffects` укажите идентификаторы снимаемых эффектов, например `"minecraft:poison"`. Чтобы очистить любой список, укажите `[]`.

<a id="gallery"></a>

## Animations & recipes / Анимации и рецепты

Default settings. Click a preview to view the original.<br>
Показаны настройки по умолчанию. Нажмите на изображение, чтобы открыть оригинал.

### First aid kit / Индивидуальная аптечка

`ifak` · 3 s / 3 с

Restores 15 HP.<br>
Восстанавливает 15 HP.

| In use / Применение | Crafting / Крафт |
| --- | --- |
| <a href="docs/animations/aid.gif"><img src="docs/animations/aid.gif" alt="First aid kit in use / Применение — Индивидуальная аптечка" width="480"></a> | <a href="docs/recipes/aid.png"><img src="docs/recipes/aid.png" alt="First aid kit recipe / Рецепт — Индивидуальная аптечка" width="350"></a> |

Fill the top and bottom rows with copper ingots. Put a syringe at each end of the middle row and leave the centre empty. Makes **2 kits**.<br>
Заполните верхний и нижний ряды медными слитками. По краям среднего ряда положите по шприцу, центр оставьте пустым. Получится **2 аптечки**.

### Bandage / Бинт

`bandage` · 2.5 s / 2,5 с

Restores 6 HP. Choose **one** of the three recipes below.<br>
Восстанавливает 6 HP. Выберите **один** из трёх рецептов ниже.

<a href="docs/animations/bandage.gif"><img src="docs/animations/bandage.gif" alt="Bandage in use / Применение — Бинт" width="480"></a>

| Ingredient / Материал | Placement and yield / Раскладка и выход | Recipe / Рецепт |
| --- | --- | --- |
| **String / Нить** | 2 string diagonally → **1 bandage**<br>2 нити по диагонали → **1 бинт** | <a href="docs/recipes/bandage_string.png"><img src="docs/recipes/bandage_string.png" alt="String / Нить — 1" width="260"></a> |
| **Wool / Шерсть** | 2 wool blocks of any colour diagonally → **8 bandages**<br>2 блока шерсти любого цвета по диагонали → **8 бинтов** | <a href="docs/recipes/bandage_wool.png"><img src="docs/recipes/bandage_wool.png" alt="Wool / Шерсть — 8" width="260"></a> |
| **Wheat / Пшеница** | 2 wheat in any two slots → **2 bandages**<br>2 единицы пшеницы в любых двух ячейках → **2 бинта** | <a href="docs/recipes/bandage_wheat.png"><img src="docs/recipes/bandage_wheat.png" alt="Wheat / Пшеница — 2" width="260"></a> |

The wheat recipe is shapeless. The screenshot shows one possible layout.<br>
Для пшеницы расположение не важно. На скриншоте показан один из вариантов.

### Medical syringe / Медицинский шприц

`syringe` · 1.8 s / 1,8 с

Restores 7 HP and grants Regeneration II for 5 seconds.<br>
Восстанавливает 7 HP и даёт регенерацию II на 5 секунд.

| In use / Применение | Crafting / Крафт |
| --- | --- |
| <a href="docs/animations/syringe.gif"><img src="docs/animations/syringe.gif" alt="Medical syringe in use / Применение — Медицинский шприц" width="480"></a> | <a href="docs/recipes/syringe.png"><img src="docs/recipes/syringe.png" alt="Medical syringe recipe / Рецепт — Медицинский шприц" width="350"></a> |

Place a copper ingot, a carrot and an iron nugget in one column, top to bottom. Makes **1 syringe**.<br>
Сверху вниз в одном столбце положите медный слиток, морковь и кусочек железа. Получится **1 шприц**.

### Panacea pills / Пилюли «Панацея»

`panacea` · 1 s / 1 с

Removes Poison and Wither and grants Regeneration II for 15 seconds.<br>
Снимает отравление и иссушение, даёт регенерацию II на 15 секунд.

| In use / Применение | Crafting / Крафт |
| --- | --- |
| <a href="docs/animations/pills.gif"><img src="docs/animations/pills.gif" alt="Panacea pills in use / Применение — Пилюли «Панацея»" width="480"></a> | <a href="docs/recipes/pills.png"><img src="docs/recipes/pills.png" alt="Panacea pills recipe / Рецепт — Пилюли «Панацея»" width="350"></a> |

Place a gold nugget directly above a water bottle. Makes **1 dose**.<br>
Положите кусочек золота прямо над бутылочкой воды. Получится **1 доза**.

### Cola / Кола

`cola` · 2.1 s / 2,1 с

Grants Speed, Haste, Regeneration and Resistance for 90 seconds, plus Hunger for 30 seconds.<br>
Даёт скорость, спешку, регенерацию и сопротивление на 90 секунд, а также голод на 30 секунд.

| In use / Применение | Crafting / Крафт |
| --- | --- |
| <a href="docs/animations/cola.gif"><img src="docs/animations/cola.gif" alt="Cola in use / Применение — Кола" width="480"></a> | <a href="docs/recipes/cola.png"><img src="docs/recipes/cola.png" alt="Cola recipe / Рецепт — Кола" width="350"></a> |

Place an ink sac, a honey bottle and an iron ingot in one column, top to bottom. Makes **2 cans**.<br>
Сверху вниз в одном столбце положите чернильный мешок, бутылочку мёда и железный слиток. Получится **2 банки**.

<a id="build"></a>

## Build / Сборка

Use **JDK 21**. Run the commands from the repository root. The included Gradle Wrapper downloads Gradle and dependencies on the first build. Fabric needs the full repository because it uses the common items and resources from `src/main` through `ports/shared.gradle`.

Установите **JDK 21**. Выполняйте команды из корня репозитория. При первой сборке Gradle Wrapper загрузит Gradle и зависимости. Для сборки Fabric нужен весь репозиторий — через `ports/shared.gradle` подключаются общие предметы и ресурсы из `src/main`.

### Windows · PowerShell

```powershell
# NeoForge
.\gradlew.bat build

# Fabric
.\gradlew.bat -p ports/fabric build
```

### Linux · macOS

```sh
chmod +x gradlew
./gradlew build
./gradlew -p ports/fabric build
```

| Loader / Загрузчик | Output / Готовый JAR |
| --- | --- |
| NeoForge | `build/libs/FieldMed-NeoForge-1.21.1-2.0.jar` |
| Fabric | `ports/fabric/build/libs/FieldMed-Fabric-1.21.1-2.0.jar` |

<a id="license"></a>

## License / Лицензия

The original FieldMed source code is licensed under the [GNU General Public License, version 3 only](LICENSE) (`GPL-3.0-only`). There is no option to use a later version. The code is provided without warranty to the extent permitted by law.

Собственный исходный код FieldMed распространяется на условиях [GNU General Public License только версии 3](LICENSE) (`GPL-3.0-only`). Права выбора более поздней версии нет. Код предоставляется без гарантий в пределах, допускаемых законом.

The [NeoForged MDK template](licenses/NeoForged-MDK-MIT.txt) retains its MIT notice. See [third-party notices and scope](licenses/README.md) for the tools, dependencies and media. The code license does not grant rights to Minecraft or third-party assets.

Для [шаблона NeoForged MDK](licenses/NeoForged-MDK-MIT.txt) сохранены исходные условия MIT. В [примечаниях о лицензиях](licenses/README.md) описаны инструменты, зависимости и демонстрационные материалы. Лицензия на код не предоставляет прав на Minecraft и чужие ресурсы.

**Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.**

**Неофициальный мод для Minecraft. Mojang и Microsoft не одобряли этот проект и не связаны с ним.**

# Licensing scope / Область действия лицензии

[GPL-3.0-only](../LICENSE) applies to original FieldMed source code. Third-party components retain their own terms. This notice does not add a linking exception or grant a separate license for artwork, screenshots or GIFs.

[GPL-3.0-only](../LICENSE) распространяется на собственный исходный код FieldMed. Для сторонних компонентов сохраняются их условия. Этот документ не вводит исключение для связывания и не устанавливает отдельную лицензию на графику, скриншоты или GIF.

## Components / Компоненты

| Component / Компонент | Terms / Условия | Use / Использование |
| --- | --- | --- |
| NeoForged MDK | [MIT, © 2023 NeoForged project](NeoForged-MDK-MIT.txt) | Template files / Файлы шаблона |
| [Gradle Wrapper](https://github.com/gradle/gradle) 9.2.1 | Apache-2.0 | Launch scripts and wrapper JAR with embedded license / Скрипты запуска и JAR со встроенной лицензией |
| [NeoForge](https://github.com/neoforged/NeoForge) 21.1.268 | LGPL 2.1 | NeoForge runtime / Среда NeoForge |
| [Fabric Loader](https://github.com/FabricMC/fabric-loader) 0.18.4, [Fabric API](https://github.com/FabricMC/fabric-api) 0.116.19+1.21.1 | Apache-2.0 | Fabric runtime / Среда Fabric |
| [Mixin](https://github.com/SpongePowered/Mixin), [JOML](https://github.com/JOML-CI/JOML) | MIT | Client integration and 3D math / Клиентская интеграция и 3D-математика |
| [Gson](https://github.com/google/gson) | Apache-2.0 | Fabric configuration / Настройки Fabric |
| [NeoGradle](https://github.com/neoforged/NeoGradle) 7.1.39, [Fabric Loom](https://github.com/FabricMC/fabric-loom) 1.14.10, [Foojay resolver](https://github.com/gradle/foojay-toolchains) 1.0.0 | LGPL 2.1, MIT, Apache-2.0, respectively / соответственно | Build tools / Инструменты сборки |
| [Parchment](https://github.com/ParchmentMC/Parchment) 2024.11.17 | CC0-1.0 | Supplementary mapping data / Дополнительные данные имён |

## Minecraft and media / Minecraft и демонстрационные материалы

Minecraft is proprietary. The [Minecraft EULA](https://www.minecraft.net/en-us/eula) distinguishes standalone mods from modified copies of the game. The mod calls Minecraft APIs and references game sounds and wool textures. The [Minecraft Usage Guidelines](https://www.minecraft.net/en-us/usage-guidelines) apply to game content visible in the demonstrations. The official Mojang mappings are development inputs. Their notice restricts redistribution of the complete, unmodified mappings.

Minecraft — проприетарная игра. [EULA Minecraft](https://www.minecraft.net/en-us/eula) различает самостоятельные моды и изменённые копии игры. Мод обращается к API Minecraft, игровым звукам и текстурам шерсти. На содержимое игры в демонстрациях распространяются [правила использования Minecraft](https://www.minecraft.net/en-us/usage-guidelines). Официальные имена Mojang используются при разработке. Уведомление Mojang ограничивает распространение полного неизменённого набора имён.

## Distribution review / Что проверить перед распространением

The reviewed permissive and LGPL dependencies are generally [compatible with GPLv3](https://www.gnu.org/licenses/quick-guide-gplv3.html) subject to their own terms. This does not resolve the status of the proprietary game. FieldMed directly uses game classes and the Fabric mixin hooks into the renderer. Whether the mod and game constitute a single combined work is a separate [GPL compatibility question](https://www.gnu.org/licenses/gpl-faq.html#GPLPlugins). No exception has been added. This review covers the listed components, not every transitive dependency or proof of ownership of individual media files.

Условия рассмотренных библиотек с разрешительными лицензиями и LGPL в целом [совместимы с GPLv3](https://www.gnu.org/licenses/quick-guide-gplv3.html) при соблюдении собственных условий этих библиотек. Для проприетарной игры вопрос остаётся открытым. FieldMed напрямую использует классы игры, а миксин Fabric встраивается в отрисовку. От того, образуют ли мод и игра единое произведение, зависит [оценка совместимости с GPL](https://www.gnu.org/licenses/gpl-faq.html#GPLPlugins). Исключения не добавлялись. Проверка охватывает перечисленные компоненты. Она не подтверждает права на каждый медиафайл и не охватывает все транзитивные зависимости.

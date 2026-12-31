# PanoramaTV · Авторы и лицензии

Адаптацию PanoramaTV для Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) сопровождает [@lyaminivan](https://github.com/lyaminivan). [Лицензия MIT](LICENSE) относится к коду проекта. При распространении кода сохраните уведомление об авторских правах и текст лицензии. У фотографий, сцен, библиотек и знаков приложений свои условия. В [assets](app/src/main/assets/) лежат уведомления, которые входят в APK.

The Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) adaptation is maintained by [@lyaminivan](https://github.com/lyaminivan). The project code uses the [MIT license](LICENSE). Keep the copyright and license notices when redistributing it. Photography, bundled components and third-party marks have their own terms. See [APK notices](app/src/main/assets/NOTICES.txt), [photo credits](app/src/main/assets/COMMONS.txt) and [documentation media](docs/MEDIA.md).

| Что вы используете · What you use | Где смотреть условия · Where to look |
|---|---|
| Код и адаптации · Code and adaptations | [MIT](LICENSE) · [CleanYourTV](app/src/main/assets/CleanYourTV-LICENSE.txt) · [Авторы / Credits](THANKS-EN.md) |
| Материалы в APK · Assets in the APK | [Уведомления / Notices](app/src/main/assets/NOTICES.txt) · [Сцены / Scenes](app/src/main/assets/seasons/sources.txt) · [Фотографии / Photos](app/src/main/assets/COMMONS.txt) |
| Зависимости · Dependencies | [Библиотеки / Libraries](app/src/main/assets/RUNTIME.txt) · [Apache 2.0](app/src/main/assets/Apache-2.0.txt) |
| Иллюстрации, видео, PDF · Screenshots, video, PDF | [Авторы, источники и знаки приложений / Media credits and app marks](docs/MEDIA.md) |

## Исходный код и сцены

Основой служит [CleanYourTV](https://github.com/Gathin23/cleanyourtv/tree/bd19f087e7cad689bceea9c2f1d95c7c92c11d82), Copyright (c) 2026 Gathin. В корне хранится [текст MIT](LICENSE). [Полное исходное уведомление CleanYourTV](app/src/main/assets/CleanYourTV-LICENSE.txt) сохранено без изменений, включая историческую ссылку на шрифт Outfit в каталоге `launcher/`. В этой версии используется системный шрифт. [Условия Outfit](FONT-LICENSE-OFL.txt) и [уведомление Fluent Emoji](ICONS-LICENSE-FLUENT-EMOJI.txt) сохранены для исходных материалов.

| Компонент | Источник и вклад |
|---|---|
| Домашний экран | Адаптированы конфигурация, сетка приложений, навигация, обои и элементы оформления CleanYourTV. |
| Netflix на Xiaomi | Обработчик ссылки адаптирован из [вклада EnnaKenT](https://github.com/Gathin23/cleanyourtv/pull/4418). В [исходной ревизии форка](https://github.com/EnnaKenT/cleanyourtv/blob/39fe63ea040c7f533c6bce85ebd99bbc6c468325/LICENSE) сохранено уведомление MIT от Gathin. |
| Prime Video на Xiaomi | Подход к распознаванию нажатия в системном журнале основан на идее [TV Remote Mapper](https://github.com/bycop/remote-mapper). [Уведомление MIT](app/src/main/assets/RemoteMapper-LICENSE.txt), Copyright (c) 2026 TV Remote Mapper contributors. |
| Показ фотографий | Использованы механизмы отображения и переходов из [Photo Screensaver](https://github.com/Gathin23/cleanyourtv/tree/bd19f087e7cad689bceea9c2f1d95c7c92c11d82/addons/photo-screensaver). [Автор модуля JorickGU](https://github.com/Gathin23/cleanyourtv/commit/bf17377211a43ddf4ba3fdb6f7f211d51e9b1ea9) отмечает вклад [shivamsingh262](https://github.com/shivamsingh262) в Photo Prints. |
| Пруд | Сцена [Koi Pond](app/src/main/assets/seasons/koi-pond.txt) от [nottoobright](https://github.com/nottoobright). Миниатюра `seasons/6-0.jpg`. |
| Солнечная система | Сцена [Orrery](app/src/main/assets/seasons/orrery.txt) от [magicdude4eva](https://github.com/magicdude4eva). Для расчёта орбит использованы [приближённые элементы орбит JPL Solar System Dynamics](https://ssd.jpl.nasa.gov/planets/approx_pos.html). |
| Зимний домик | Процедурная сцена [Winter Cabin](app/src/main/assets/seasons/winter-cabin.txt) от [TylerBuza](https://github.com/TylerBuza). Миниатюра `seasons/8-0.jpg`. [MIT автора](https://github.com/TylerBuza/winter-cabin-tv/blob/cdd208b06feb36646da5676a9dee7392f7058ef1/LICENSE) включена в [WinterCabin-LICENSE.txt](app/src/main/assets/WinterCabin-LICENSE.txt). |

Две миниатюры взяты из снимков соответствующих дополнений CleanYourTV. Инструкции и результаты испытаний в описаниях дополнений относятся к исходным проектам.

В [Stars.java](app/src/main/java/io/github/magicdude4eva/orrery/Stars.java) сохранены координаты и линии 36 групп из [оригинала Orrery](https://github.com/magicdude4eva/CleanyourTV-TCL-65Q7D-Pro/blob/05b6cfef2948733500ee2e5eea4f274f0a891992/addons/orrery/app/src/main/java/io/github/magicdude4eva/orrery/Stars.java). Названия вынесены в ресурсы для перевода. [Уведомление MIT](app/src/main/assets/Orrery-LICENSE.txt) включает Gathin и magicdude4eva. В оригинале не указан отдельный звёздный каталог. Все 418 строк [zones.txt](app/src/main/assets/zones.txt) воспроизводятся из [zone.tab IANA](https://data.iana.org/time-zones/tzdb/zone.tab) с округлением до 0,1°. IANA указывает public domain для этого файла.

## Обои и фотографии

[COMMONS.txt](app/src/main/assets/COMMONS.txt) содержит названия, авторов, ссылки на оригиналы и лицензии, а также сведения об обработке **28 файлов из 27 источников Wikimedia Commons**. Одна фотография сохранена как `wall2.jpg` и `seasons/1-0.jpg`. Авторы тем обрезали изображения до 16:9, изменили размер и для части фотографий затемнили области под интерфейсом. Для производных изображений CC BY-SA сохраняется лицензия соответствующего оригинала.

Номера в таблице относятся к [Ambient Glass](app/src/main/assets/ambient-glass.txt) и [Patagonia](app/src/main/assets/patagonia.txt). В таблице приведены условия по карточкам Wikimedia Commons. В файле Ambient Glass также есть ссылки на Unsplash.

| Файл в assets | Тема и номер | Автор | Лицензия |
|---|---|---|---|
| `wall0.jpg` | Ambient Glass 01 | Vladimir Nordmann | [CC0 1.0][cc0] |
| `wall1.jpg` | Ambient Glass 02 | Marcus Dall Col | [CC0 1.0][cc0] |
| `wall2.jpg` | Ambient Glass 03 | Dawid Zawiła | [CC0 1.0][cc0] |
| `wall3.jpg` | Ambient Glass 04 | Linford Miles | [CC0 1.0][cc0] |
| `wall4.jpg` | Ambient Glass 05 | Jan Phoenix | [CC0 1.0][cc0] |
| `wall5.jpg` | Ambient Glass 06 | Ales Krivec | [CC0 1.0][cc0] |
| `wall6.jpg` | Ambient Glass 07 | David Preston | [CC0 1.0][cc0] |
| `wall7.jpg` | Ambient Glass 08 | Joel Holland | [CC0 1.0][cc0] |
| `wall8.jpg` | Patagonia 01 | Christopher Michel | [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/) |
| `wall9.jpg` | Patagonia 03 | Mpazmarzolo | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) |
| `wall10.jpg` | Patagonia 04 | Luchomunozm | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) |
| `wall11.jpg` | Patagonia 06 | Nicolás Lara | [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/) |

В [sources.txt](app/src/main/assets/seasons/sources.txt) указано происхождение 21 изображения галереи. В галерее 16 фото из COMMONS.txt, две миниатюры сцен и три иллюстрации.

- `seasons/1-2.jpg` и `seasons/3-2.jpg` созданы кодом для темы Stockholm. Источник указывает [CC0 1.0][cc0].
- `seasons/2-2.jpg` представляет иллюстрацию Autumn valley. Её создал [генератор пейзажей CleanYourTV](https://github.com/Gathin23/cleanyourtv/blob/bd19f087e7cad689bceea9c2f1d95c7c92c11d82/tools/scenes_wallpapers.py).
- Для `seasons/3-0.jpg`, [Karula vaade](https://commons.wikimedia.org/wiki/File:Karula_vaade.jpg) от Amadvr, действует [CC BY-SA 3.0 Estonia](https://creativecommons.org/licenses/by-sa/3.0/ee/deed.en).

### Сетевые материалы

При включении сетевых фотографий «Места» получает изображения из Wikimedia Commons и выдержки из Википедии. У каждого фото своя страница с данными об авторе и условиях использования. Для сокращённого текста приложение сохраняет ссылку на редакцию статьи и показывает ссылку на [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Проверяйте эти сведения отдельно для каждого кадра, который планируете использовать в демонстрациях или публикациях.

## Шрифт и графика

- Из CleanYourTV взяты пиктограммы Google Material Icons. Контуры совпадают с [Apps](https://github.com/google/material-design-icons/blob/10ecc14790612ca8fd164e3f4ffe9c16fc50d5b7/src/navigation/apps/materialicons/24px.svg), [Settings](https://github.com/google/material-design-icons/blob/10ecc14790612ca8fd164e3f4ffe9c16fc50d5b7/src/action/settings/materialicons/24px.svg) и [Wi-Fi](https://github.com/google/material-design-icons/blob/10ecc14790612ca8fd164e3f4ffe9c16fc50d5b7/src/notification/wifi/materialicons/24px.svg). Изменения включают перевод в Android VectorDrawable, белую заливку и размер 22 dp. В APK включены [Apache 2.0](app/src/main/assets/Apache-2.0.txt) и [уведомления](app/src/main/assets/NOTICES.txt).
- В основе баннера PanoramaTV для Android TV лежит фотография Linford Miles «Where the mountains meet the sky» из [wall3.jpg](app/src/main/assets/wall3.jpg). Источник указан в [COMMONS.txt](app/src/main/assets/COMMONS.txt). Фотографию затемнили, добавили название «Панорама» или «Panorama».
- В текущем интерфейсе используются системные шрифты. Исходные материалы CleanYourTV включали [Outfit](https://github.com/Outfitio/Outfit-Fonts), Copyright 2021 The Outfit Project Authors, и четыре иллюстрации [Fluent Emoji](https://github.com/microsoft/fluentui-emoji), Copyright (c) Microsoft Corporation. Файлы шрифта и иллюстраций удалены из рабочей версии. Для исходной ревизии сохранены [лицензия OFL](app/src/main/assets/FONT-LICENSE-OFL.txt) и [уведомление MIT](app/src/main/assets/ICONS-LICENSE-FLUENT-EMOJI.txt).
- Имена приложений, логотипы и иные обозначения принадлежат их владельцам. Получение значка из установленного приложения не предоставляет права на распространение этого значка в составе стороннего комплекта.

## Библиотеки

[Состав зависимостей PanoramaTV](app/src/main/assets/RUNTIME.txt) отражает конфигурацию release до сокращения кода и ресурсов. Для Gradle Wrapper и библиотек с лицензией Apache приложен [текст Apache 2.0](app/src/main/assets/Apache-2.0.txt). Сведения о лицензиях зависимостей берутся из их POM. Перед передачей каждой сборки нужно сверить состав её зависимостей с уведомлениями в APK, включая транзитивные библиотеки и применимые файлы NOTICE.

[cc0]: https://creativecommons.org/publicdomain/zero/1.0/

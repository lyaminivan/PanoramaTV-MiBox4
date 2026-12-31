# Как устроена PanoramaTV

[English](ARCHITECTURE-EN.md) · [На главную](../README.md) · [Сборка и тесты](RELEASE.md) · [Данные и разрешения](../SECURITY.md)

В [модуле `:app`](../app/build.gradle) один APK. Android видит пакет `org.panoramatv.androidtv`, а основные классы Java находятся в [`com.gathin.tvhome`](../app/src/main/java/com/gathin/tvhome/). [Манифест](../app/src/main/AndroidManifest.xml) связывает список приложений и кнопку «Домой» с одной `PanoramaActivity`. Какой домашний экран открывается, решает Android.

```mermaid
flowchart TD
    Entry["Список приложений или Домой"] --> Main["PanoramaActivity"]
    Keys["Пульт"] --> Main
    Main -->|Выбор плитки| Launch["Запуск приложения через Android"]
    Main -->|Центр управления| Gallery["SeasonGallery"]
    Main -->|Таймер| Scene["ClockActivity"]
    Gallery -->|Просмотр| Scene
    Scene --> Slides["PanoramaSlides"]
    Scene --> Live["Пруд, планетарий или зимний домик"]
    Photos["Встроенные фотографии"] --> Slides
    Job["PlacesJob и Places"] -->|По желанию| Cache["Кеш Wikimedia"]
    Cache --> Slides
```

## От нажатия до запуска

1. [PanoramaActivity](../app/src/main/java/com/gathin/tvhome/PanoramaActivity.java) при возврате на экран и изменении пакетов вызывает `scan()`. Через `PackageManager` она находит приложения с категориями `LEANBACK_LAUNCHER` и `LAUNCHER`, сохраняет порядок знакомых плиток и добавляет новые.
2. При переходе между плитками [GridNavigation](../app/src/main/java/com/gathin/tvhome/GridNavigation.java) проверяет границы ряда. [LauncherKeys](../app/src/main/java/com/gathin/tvhome/LauncherKeys.java) распознаёт назначенные жесты, пока открыт главный экран PanoramaTV. Если приложение запустили из списка и главным остаётся другой лаунчер, «Назад» на первом ряду закрывает PanoramaTV.
3. `launchPackage()` проверяет цель и вызывает общий метод [NetflixLinkActivity.launch()](../app/src/main/java/com/gathin/tvhome/NetflixLinkActivity.java). Он получает от Android команду запуска и обновляет историю до 12 разных приложений. История не показывает состояние процессов.
4. При удалении `userApp()` исключает системные приложения, приложения с флагом `FLAG_PERSISTENT` и лаунчеры. После подтверждения в PanoramaTV код ещё раз проверяет пакет и открывает системный диалог удаления или карточку приложения. [Тесты удаления](../app/src/test/java/com/gathin/tvhome/UninstallTest.java) охватывают и замену пакета во время подтверждения.

## Заставки и фотографии

[SeasonGallery](../app/src/main/java/com/gathin/tvhome/SeasonGallery.java) открывает просмотр выбранной сцены. [Saver](../app/src/main/java/com/gathin/tvhome/Saver.java) хранит выбор по умолчанию и определяет сезон по дате. Таймер действует только в оболочке. [ClockActivity](../app/src/main/java/com/gathin/tvhome/ClockActivity.java) запускает анимацию или [PanoramaSlides](../app/src/main/java/com/gathin/tvhome/PanoramaSlides.java). Очерёдность фотографий задаёт [PhotoDeck](../app/src/main/java/com/gathin/tvhome/PhotoDeck.java).

В «Местах» есть 14 встроенных фотографий. Если включены сетевые фото и выбран показ нескольких снимков, [PlacesJob](../app/src/main/java/com/gathin/tvhome/PlacesJob.java) планирует фоновое обновление через `JobScheduler`. После успешной загрузки следующая обычно возможна через сутки. [Places](../app/src/main/java/com/gathin/tvhome/Places.java) получает по HTTPS описания из Википедии и фотографии с Wikimedia Commons. Запросы не содержат историю запусков и список приложений. При сбое доступны встроенные фото.

## Что остаётся на устройстве

| Данные | Где искать |
|---|---|
| Порядок плиток, фоны, кнопки и история | В приватных `SharedPreferences` с именами `layout`, `backgrounds`, `shortcuts` |
| Язык и параметры заставок | [LauncherLocale](../app/src/main/java/com/gathin/tvhome/LauncherLocale.java) использует `panorama.language`, а `Saver` использует `panorama.saver` |
| Скачанные фото и подписи | JPEG и JSON в `cacheDir`. Общий лимит для обоих языков составляет 24 фото и 48 МиБ. Отключение загрузки оставляет кеш |

Автоматическая резервная копия отключена. [Правила переноса](../app/src/main/res/xml/data_extraction_rules.xml) исключают данные приложения из облачной копии и переноса на другое устройство.

## Два особых случая на пульте

- **Netflix.** После назначения Android может передать [NetflixLinkActivity](../app/src/main/java/com/gathin/tvhome/NetflixLinkActivity.java) ссылку `nflx://www.netflix.com/`. Её может вызвать и другое приложение. Цель берётся из локальных настроек. Сброс назначения отключает обработчик.
- **Prime Video.** [PrimeFeature](../app/src/main/java/com/gathin/tvhome/PrimeFeature.java) проверяет модель, прошивку, выбранное действие и разрешение. [PrimeService](../app/src/main/java/com/gathin/tvhome/PrimeService.java) читает журнал локально. [PrimeFilter](../app/src/main/java/com/gathin/tvhome/PrimeFilter.java) отбрасывает посторонние, устаревшие и повторные события. При включённом автозапуске [PrimeBootReceiver](../app/src/main/java/com/gathin/tvhome/PrimeBootReceiver.java) после загрузки или обновления возобновляет службу. Приложение по назначению открывается только при нажатии.

Обработчик Prime Video и автозапуск изначально выключены. Доступ `READ_LOGS` получает всё приложение. В журнале могут быть данные других приложений. Выключение обработчика сохраняет разрешение. [Условия работы и отзыв доступа](REMOTE.md#prime).

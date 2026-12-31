# PanoramaTV — Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) · 1.0.0

[На главную](../README.md) · [English](RELEASE-EN.md) · [Архитектура](ARCHITECTURE.md) · [Установка готового APK](INSTALL.md)

Для первой проверки соберите **debug**. Android Gradle Plugin подпишет APK локальным отладочным ключом. Для тестов и сборки приставка не нужна.

## 1. Подготовьте окружение

1. Клонируйте репозиторий или распакуйте `PanoramaTV-source.zip` из [Releases](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases). Откройте терминал в папке с `gradlew` и [settings.gradle](../settings.gradle). В Windows PowerShell используйте `.\gradlew.bat` вместо `./gradlew`.
2. Установите JDK 17 и укажите его папку в `JAVA_HOME`. В [SDK Manager](https://developer.android.com/studio/intro/update#sdk-manager) установите Android SDK Platform 34, Build Tools 34.0.0 и Platform Tools. Примите необходимые лицензии. Укажите путь к SDK в `ANDROID_HOME`. Добавьте в `PATH` каталоги `platform-tools` и `build-tools/34.0.0` из SDK.
3. Для первого запуска нужен доступ к загрузкам Gradle, Google Maven, Maven Central и Gradle Plugin Portal. Robolectric загружает библиотеки Android для тестов из Maven Central. Для клонирования закрытого репозитория понадобится доступ к нему.

[Gradle Wrapper](../gradle/wrapper/gradle-wrapper.properties) фиксирует Gradle 8.14.9 и SHA-256 дистрибутива. [Корневой скрипт](../build.gradle) задаёт Android Gradle Plugin 8.5.2. [Модуль приложения](../app/build.gradle) использует Java 17, `minSdk 26`, `compileSdk 34` и `targetSdk 34`. Зависимости включают ExifInterface 1.4.2, Annotation 1.8.1 для компиляции, JUnit 4.13.2 и Robolectric 4.14.1 для тестов.

## 2. Сборка и проверка

Проверьте версию Gradle и JVM. В чистом окружении ожидаются Gradle 8.14.9 и Java 17.

```sh
./gradlew --version
./gradlew :app:testDebugUnitTest
./gradlew :app:lintRelease
./gradlew :app:assembleDebug
```

Дождитесь `BUILD SUCCESSFUL` после каждой задачи. Сравните результаты с [проверками сборки 2](RESULTS.md#build2).

| Результат | Где проверить |
|---|---|
| 188 тестов, включая 26 для Prime Video | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Android Lint без ошибок и предупреждений | `app/build/reports/lint-results-release.xml` |
| Отладочный APK | `app/build/outputs/apk/debug/app-debug.apk` |

```sh
aapt dump badging app/build/outputs/apk/debug/app-debug.apk
apksigner verify --verbose --print-certs app/build/outputs/apk/debug/app-debug.apk
```

Для сборки 2 проверьте `org.panoramatv.androidtv`, `versionName='1.0.0'`, `versionCode='2'` и успешную проверку подписи. Отпечаток локального ключа и сумма debug APK отличаются от значений выпуска.

Если Gradle не находит SDK, проверьте `ANDROID_HOME` и наличие `platforms/android-34`. Если загрузка зависимостей прервалась, проверьте доступ к указанным репозиториям и повторите задачу. Команда `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` покажет версии, которые выбрал Gradle. Сверьте их с [перечнем библиотек](../app/src/main/assets/RUNTIME.txt). Файла блокировки транзитивных зависимостей в проекте нет.

## 3. Проверка на отдельном устройстве

Используйте чистый эмулятор Android TV или отдельную тестовую приставку с одним профилем. **Debug и release используют одинаковое имя пакета и разные ключи.** Если PanoramaTV уже установлена, выберите другое устройство. Сохраните действующий лаунчер и его настройки. Для физической приставки [подключите ADB](AGENT.md) и подтвердите ключ своего компьютера.

Выполните `adb devices -l`. Вместо `SERIAL` укажите идентификатор тестового устройства со статусом `device`. Проверьте отсутствие пакета и запишите компонент текущего домашнего экрана.

```sh
adb -s SERIAL shell am get-current-user
adb -s SERIAL shell pm list packages -u org.panoramatv.androidtv
adb -s SERIAL shell cmd package resolve-activity --brief --user 0 -a android.intent.action.MAIN -c android.intent.category.HOME
```

Продолжайте, только если команды прошли без ошибок, активен профиль `0`, пакета в списке нет и кнопка **Домой** открывает найденный лаунчер. Установите APK. Если Android предложит выбрать лаунчер, оставьте прежний.

```sh
adb -s SERIAL install --user 0 app/build/outputs/apk/debug/app-debug.apk
```

После `Success` откройте PanoramaTV из списка приложений. Нажмите <kbd>Вверх</kbd> на первом ряду, затем <kbd>ОК</kbd> на шестерёнке **⚙️**. Закройте центр управления кнопкой **Назад**. Если плиток больше шести, раскройте сетку кнопкой **↓** и сверните её кнопкой **Назад**. На первом ряду **Назад** должна вернуть прежний экран. Для этой проверки не нужны смена лаунчера и доступ к системному журналу.

Перед удалением повторите `resolve-activity` и нажмите **Домой** из настроек. Если открылся другой экран или появился выбор, сначала [восстановите прежний лаунчер](INSTALL.md#restore). При сомнении остановитесь.

Только после подтверждения прежнего экрана удалите установленную вами тестовую копию. Её данные будут стёрты.

```sh
adb -s SERIAL uninstall org.panoramatv.androidtv
adb -s SERIAL shell pm list packages org.panoramatv.androidtv
```

Убедитесь, что пакета в списке нет и **Домой** работает. Верните временные настройки отладки в исходное состояние.

## 4. Подпись release

`./gradlew :app:assembleRelease` создаёт `app/build/outputs/apk/release/app-release-unsigned.apk`. В [конфигурации release](../app/build.gradle) задано `signingConfig null`.

Для собственного выпуска проверьте выравнивание командой `zipalign -c 4 app/build/outputs/apk/release/app-release-unsigned.apk`. После успешной проверки подпишите файл через [apksigner](https://developer.android.com/tools/apksigner) своим ключом вне репозитория. Сохраните результат как `PanoramaTV-1.0.0.apk`. Проверьте подпись и сравните сертификат со своим. Для `SHA256SUMS.txt` вычислите [SHA-256 готового файла](INSTALL.md#verify) уже после подписи.

Собственный ключ не подходит для обновления официальной установки. Для своих обновлений сохраняйте ключ и увеличивайте `versionCode`. [Сертификат проекта](../SECURITY.md#проверка-подписи) служит для проверки готового выпуска.

## Как сверить сборку 2

Подписанный APK собран из [`1cb9da6`](https://github.com/lyaminivan/PanoramaTV-MiBox4/commit/1cb9da6a1547a9cc1d3fe09d65d1cecc60baf92a). Архив `PanoramaTV-source.zip` содержит исходники приложения и файлы сборки на этом коммите. Позже в репозитории обновились инструкции и результаты испытаний. Контрольные суммы файлов выпуска находятся в `SHA256SUMS.txt`.

## Проверки для авторов нового выпуска

[Результаты сборки 2](RESULTS.md#build2) показывают, что уже проверили на приставке.

- Сверьте графы зависимостей приложения и инструментов, лицензии и результаты поиска секретов. Проверяйте внешний код в изолированной среде без ключа подписи.
- Подпишите проверенный APK вне репозитория. Сверьте сертификат, манифест и контрольную сумму. Проверьте восстановление ключа из защищённой резервной копии.
- На Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) с Android TV 9 проверьте установку, обновление, пульт, удаление тестового приложения, оба языка, фотографии с сетью и без неё, сон и перезапуск. Отдельно проверьте возврат прежней оболочки.
- В сборке 2 проверьте обе фирменные кнопки с главного экрана и из другого приложения. Для [Prime Video](REMOTE.md#prime) с согласия владельца проверьте оба режима, сон, обновление, перезагрузку, отсутствие повторных запусков, сброс и отзыв доступа.
- Подтвердите приватный канал для сообщений о безопасности и проверьте снимки экрана на личные данные.

Для сборки 2 на PI.3933 сверяйте [протокол замены и возврата](RESULTS.md#home-test). Для новой версии повторите испытания отдельно. Сохраните оба APK и состояние штатного экрана. Проверьте пульт до и после сна и перезагрузки, затем возврат Google и вторую перезагрузку.

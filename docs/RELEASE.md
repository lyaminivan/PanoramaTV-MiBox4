# PanoramaTV — Mi Box 4 · 1.0.0 RC1

[Русский](../README.md) · [English](../README-EN.md) · [Подпись APK](../SECURITY.md#проверка-подписи)

## Сборка

Нужны JDK 17, Android SDK Platform 34 и Build Tools 34.0.0. Укажите SDK через `ANDROID_HOME`. В Windows используйте `gradlew.bat`.

```sh
./gradlew :app:testHomeDebugUnitTest :app:testPreviewDebugUnitTest
./gradlew :app:lintHomeRelease :app:lintPreviewRelease
./gradlew :app:assembleHomeRelease :app:assemblePreviewRelease
```

В `app/build/outputs/apk/` появятся неподписанные APK. Home использует `org.panoramatv.launcher`, Preview — `org.panoramatv.launcher.preview`. В обоих APK версия 1.0.0 и код 1. Для следующего обновления увеличьте код версии.

## Перед публикацией

- Сверьте графы зависимостей приложения и инструментов, лицензии и результаты поиска секретов. Проверяйте внешний код в изолированной среде без ключа подписи.
- Подпишите проверенные файлы вне репозитория. Сверьте сертификат, манифесты и контрольные суммы. Проверьте восстановление ключа из защищённой резервной копии.
- На Mi Box 4 с Android TV 9 проверьте установку, обновление, пульт, удаление тестового приложения, оба языка, фотографии с сетью и без неё, сон и перезапуск. Для Home отдельно проверьте возврат прежней оболочки.
- Подтвердите приватный канал для сообщений о безопасности и проверьте снимки экрана на личные данные.

# BUILD_HISTORY

## Последний переданный APK
- versionName: **1.0.3**
- versionCode: **4**
- Тип: Debug
- Commit: `a81eca68d1c032c57b52880da0be2482b76b13f3`
- GitHub Actions run: [47505329265](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47505329265) — success
- Artifact: `ai-music-studio-debug-apk`, ID `15927065275`
- Проверка фактического versionCode внутри APK: success, значение 4
- APK передан пользователю: 2026-12-05
- Реальная генерация музыки/вокала ещё не подключена.

## Выпуск 1.0.4 / versionCode 5 — 2026-12-05
- Commit: `ee3d8f5a4517e7fe3d1a7e422d4a63b89b2765bd`
- GitHub Actions run: [47508270363](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47508270363) — success
- Artifact: `ai-music-studio-debug-v1.0.4-code5`, ID `15926914348`
- ZIP SHA-256: `ed2b1f51021e71d4bf9410187ba217ac80c6e0a03c6df921bb00e4439a4b6830`
- APK: `app-debug.apk`, 18,999,333 bytes
- Проверка versionCode внутри APK: success, значение 5
- Проверка сертификата подписи MOEX SHA-256: success
- Unit tests: success
- APK передан пользователю: 2026-12-05
- Реальная генерация музыки/вокала ещё не подключена.

## Предыдущие переданные APK
- 1.0.2 / versionCode 3 — run [47504305771](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47504305771), artifact `15925898743`.
- 1.0.1 / versionCode 2 — run [47500872183](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47500872183), artifact `15924816824`.
- 1.0.0 / versionCode 1 — run [47500182107](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47500182107).

## Обязательное правило versionCode
Каждый новый переданный APK получает versionCode ровно на 1 больше предыдущего переданного APK. Неудачная сборка не считается выпуском. Перед передачей проверять Gradle, CI, фактический versionCode внутри APK, сертификат подписи, unit tests и наличие артефакта.

## Подпись APK — общий ключ MOEX
- По решению пользователя AI Music Studio использует тот же JKS, что и MOEX Trading Lab.
- Не хранить JKS/пароли в репозитории или логах.
- В репозитории AI Music Studio настроить пять Actions Secrets с теми же значениями, что в MOEX: `MOEX_SIGNING_KEYSTORE_BASE64`, `MOEX_SIGNING_STORE_PASSWORD`, `MOEX_SIGNING_KEY_ALIAS`, `MOEX_SIGNING_KEY_PASSWORD`, `MOEX_SIGNING_CERT_SHA256`.
- CI нормализует SHA-256 из секрета и сравнивает его с сертификатом собранного APK.
- До настройки секретов допустим только диагностический артефакт; не передавать его для установки.
- Общий сертификат MOEX подтверждён CI для APK 1.0.4 / versionCode 5.

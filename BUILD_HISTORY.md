# BUILD_HISTORY

## Последний переданный APK
- versionName: **1.0.3**
- versionCode: **4**
- Тип: Debug
- Commit: `a81eca68d1c032c57b52880da0be2482b76b13f3`
- GitHub Actions run: [47505329265](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47505329265) — success
- Artifact: `ai-music-studio-debug-apk`, ID `15927065275`
- Размер ZIP-артефакта: 18,492,741 bytes
- Проверка versionCode внутри APK: success, значение 4
- Проверка постоянного сертификата подписи: success
- Unit tests: success
- APK передан пользователю: 2026-12-05
- Установка и запуск на физическом Android: ожидается подтверждение пользователя
- Реальная генерация музыки/вокала ещё не подключена.

## Предыдущий переданный APK
- versionName: **1.0.2**
- versionCode: **3**
- Тип: Debug
- Commit: `a8a588b0d559b5fa5559961562cbfa735b591ad4`
- GitHub Actions run: [47504305771](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47504305771) — success
- Artifact: `ai-music-studio-debug-apk`, ID `15925898743`
- Размер APK: 18,999,333 bytes
- SHA-256: `c97f1f81a6900ed7dcbb63d6982884d47a15c3957b20f14c1e9be7b84035fb6a`
- Проверка фактического versionCode внутри APK: success, значение 3
- Unit tests: success
- APK передан пользователю: 2026-12-05
- Установка/запуск на физическом Android: ожидается проверка пользователем
- Содержимое: локальные проекты и аудиотреки на Room, открытие сохранённых проектов, импорт и воспроизведение аудиофайлов. Реальная генерация музыки/вокала ещё не подключена.

## Предыдущий переданный APK
- versionName: **1.0.1**
- versionCode: **2**
- Тип: Debug
- Commit: `0bdf29c763a839c4720dbc18b4126abe397abc60`
- GitHub Actions run: [47500872183](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47500872183) — success
- Artifact: `ai-music-studio-debug-apk`, ID `15924816824`
- Проверка фактического versionCode внутри APK: success, значение 2
- Unit tests: success
- APK передан пользователю: 2026-12-05

## Предыдущий переданный APK
- versionName: **1.0.0**
- versionCode: **1**
- Тип: Debug
- Commit: `e89607a17c2768df6929b9a17a05177b9366cc97`
- GitHub Actions run: [47500182107](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47500182107) — success
- Проверка фактического versionCode внутри APK: success, значение 1
- APK передан пользователю: 2026-12-05

## Обязательное правило versionCode
Каждый новый переданный APK получает versionCode ровно на 1 больше предыдущего переданного APK.

Перед каждой сборкой:
1. Проверить последний переданный APK в этом файле и последний доступный APK artifact/release.
2. Установить следующий versionCode = последний переданный + 1.
3. Обновить versionName при выпуске новой версии.
4. Проверить Gradle-конфигурацию.
5. Собрать APK.
6. Проверить фактический versionCode внутри APK Android build tools.
7. Сверить его с ожидаемым.
8. Проверить установку, запуск и ключевые функции, когда доступно устройство.
9. Только после проверки предоставить ссылку и записать сборку.

Неудачная сборка не считается выпуском и не увеличивает номер. Нельзя повторно использовать versionCode уже переданного APK или выдавать старый APK за новый. Следующий передаваемый APK должен иметь **versionCode 5**.


## Подпись APK — постоянный ключ
- Выпуск 1.0.3 / versionCode 4 подтвердил успешное сохранение ключа.
- GitHub Actions cache key: `ai-music-studio-debug-signing-v1`.
- Run 47505329265 создал cache entry; post-job лог: `Cache saved with key: ai-music-studio-debug-signing-v1`.
- SHA-256 fingerprint проверяется на каждом CI запуске по сертификату готового APK.
- Следующая сборка обязана восстановить тот же keystore; не менять cache key и не очищать кэш.
- Для следующего APK использовать versionCode 5.

## Подготовка 1.0.4 (versionCode 5) — переход на защищённый постоянный ключ
- Статус: подготовлено, APK не выпущен.
- Причина: контрольный запуск после 1.0.3 показал, что публичный GitHub Actions cache сохранил fingerprint (240 bytes), но не сам debug keystore; сертификат следующей сборки отличался.
- Решение: использовать отдельный JKS, передаваемый в workflow через GitHub Actions Secrets; ключ не хранится в публичном репозитории или кэше.
- SHA-256 сертификата нового ключа: `FC:26:50:7E:33:E3:B0:07:D0:6D:A5:7F:53:81:0A:B5:6E:6E:27:C8:DE:17:8F:89:D2:91:C5:55:09:FD:C6:CE`.
- Секреты: `AI_MUSIC_STUDIO_SIGNING_KEY_BASE64`, `AI_MUSIC_STUDIO_KEYSTORE_PASSWORD`.
- Требуется одноразовое добавление секретов владельцем репозитория. До этого CI не выдаёт APK.
- Следующий versionCode: 5.

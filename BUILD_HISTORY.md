# BUILD_HISTORY

## Последний переданный APK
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

Неудачная сборка не считается выпуском и не увеличивает номер. Нельзя повторно использовать versionCode уже переданного APK или выдавать старый APK за новый. Следующий передаваемый APK должен иметь **versionCode 4**.


## Подготовка 1.0.3 (versionCode 4) — исправление подписи
- Статус: подготовлено, не выпущено.
- Причина: стандартный Android debug keystore не сохранялся между GitHub-hosted runner, поэтому сертификат подписи мог отличаться.
- Решение: кэшировать `~/.android/debug.keystore` и fingerprint SHA-256, проверять совпадение в каждом CI; сериализовать CI запуски.
- Следующий APK: versionName 1.0.3, versionCode 4. Выдавать только после успешного CI и проверки сертификата.
- Переход с предыдущих APK может требовать удаления старого приложения и приведёт к потере локальных данных.

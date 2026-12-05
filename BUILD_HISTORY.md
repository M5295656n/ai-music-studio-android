# BUILD_HISTORY

## Последний переданный APK
- versionName: **1.0.1**
- versionCode: **2**
- Тип: Debug
- Commit: `0bdf29c763a839c4720dbc18b4126abe397abc60`
- GitHub Actions run: [47500872183](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47500872183) — success
- Artifact: `ai-music-studio-debug-apk`, ID `15924816824`
- Размер APK: 16,235,978 bytes
- Проверка фактического versionCode внутри APK через Android build tools в CI: success, значение 2
- Unit tests: success
- APK передан пользователю: 2026-12-05
- Установка/запуск на физическом Android: ожидается проверка пользователем
- Содержимое: форма создания композиции (песня/инструментал, мужской/женский голос, описание, свой текст, жанр, настроение, темп). Реальная генерация ещё не подключена; кнопка отключена.

## Предыдущий переданный APK
- versionName: **1.0.0**
- versionCode: **1**
- Тип: Debug
- Commit: `e89607a17c2768df6929b9a17a05177b9366cc97`
- GitHub Actions run: [47500182107](https://github.com/M5295656n/ai-music-studio-android/actions/runs/47500182107) — success
- Проверка фактического versionCode внутри APK: success, значение 1
- Unit tests: success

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

Неудачная сборка не считается выпуском и не увеличивает номер. Нельзя повторно использовать versionCode уже переданного APK или выдавать старый APK за новый. Следующий передаваемый APK должен иметь **versionCode 3**.
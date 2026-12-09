<p align="center">
  <img src="icon.svg" alt="Иконка Приложения" width="144" height="144">
</p>

<h1 align="center">YouGram</h1>

<p align="center">
  Открытый клиент Telegram для Android в стиле Material You<br>
  с сохранением удалённых сообщений и плагинами
</p>

<p align="center">
  <img alt="License" src="https://img.shields.io/badge/license-GPLv2-6750A4">
  <img alt="Android" src="https://img.shields.io/badge/Android-8.0%2B-6750A4">
  <img alt="Build" src="https://img.shields.io/badge/build-GitHub%20Actions-6750A4">
</p>

---

## Возможности

- **Material You**: динамические цвета из обоев (Android 12+)
- **Удалённые сообщения**: сохраняются только локально, на устройстве, и помечаются в чате
- **Плагины**: движок из exteraGram, система разрешений для каждого плагина

## Сборка

APK собирается автоматически через GitHub Actions (`.github/workflows/build.yml`).
Готовый файл появляется в разделе **Actions → последний запуск → Artifacts**.

Для своей сборки в **Settings → Secrets and variables → Actions** добавь:

| Secret | Что это |
|---|---|
| `TG_API_ID`, `TG_API_HASH` | свои ключи с my.telegram.org |
| `KEYSTORE_BASE64` | keystore в base64 |
| `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` | данные для подписи |

## Структура

```
org/example/tgfork/
├── deleted/   хранилище удалённых сообщений
├── theme/     цвета Material You
└── plugins/   менеджер плагинов
```

Как подключить модули к коду Telegram, описано в [PATCHES.md](PATCHES.md).

## Дорожная карта

- [x] Каркас модулей и сборка в Actions
- [ ] Хуки удаления сообщений и пометка в чате
- [ ] Рантайм плагинов (движок exteraGram)
- [ ] Полная тема Material You и экран настроек

## Лицензия

GPLv2, как и Telegram для Android. Код, взятый из exteraGram, сохраняет исходное авторство и лицензию.
Проект неофициальный и не связан с Telegram.
## Благодарности и авторство

YouGram основан на [Telegram-FOSS](https://github.com/Telegram-FOSS-Team/Telegram-FOSS),
который является сборкой официального клиента [Telegram для Android](https://github.com/DrKLO/Telegram).
Движок плагинов основан на коде [exteraGram](https://github.com/exteraSquad/exteraGram).
Авторские права на исходный код принадлежат его авторам.

YouGram — неофициальный проект и не связан с Telegram или exteraGram.

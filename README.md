# Сервис сокращения ссылок (URL-Shortening--method)

Это REST-сервис на Java, который позволяет создавать короткие ссылки с ограничением по времени жизни и количеству переходов, а также управлять ими от имени конкретного пользователя.

#  Запуск сервиса

1. Убедитесь, что у вас установлена *Java 17* (или выше) и *Gradle*.
2. Откройте проект в IntelliJ IDEA.
3. Найдите класс `UrlShortenerApplication.java` (в папке `src/main/java/com/example/shortener`).
4. Нажмите на зеленую кнопку *Run* (или сочетание клавиш `Shift + F10`).
5. Сервер запустится на порту `8080`. В консоли появится надпись `Started UrlShortenerApplication...`.

---

#  Функционал

Запросы выполняются через HTTP. Можно использовать *Postman*, *IntelliJ HTTP Client* или *консоль браузера*.

# 1. Создание короткой ссылки
*Запрос:* `POST http://localhost:8080/api/links`

*Тело (JSON):*
```json
{
  "originalUrl": "https://ru.stackoverflow.com",
  "maxClicks": 5,
  "userId": "опционально-uuid"
}

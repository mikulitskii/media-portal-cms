# Media Portal CMS — Система управления контентом для мультиформатного медиапортала

Бэкенд-приложение на **Java 17** и **Spring Boot** для управления статьями, видео и подкастами (включая эпизоды). Данные хранятся в **PostgreSQL** с управлением схемой через **Flyway**, а для кэширования и рейтинга популярного контента используется **Redis**.

---

## Стек технологий

* **Java 17**, **Maven**
* **Spring Boot 3.4** (Spring Web, Spring Data JPA, Bean Validation, Spring Cache)
* **PostgreSQL 16** + **Flyway** (миграции базы данных)
* **Redis 7** (кэширование `@Cacheable` / `@CacheEvict` и рейтинг популярности на `Sorted Sets`)
* **Swagger / OpenAPI** (`springdoc-openapi-starter-webmvc-ui`)
* **JUnit 5**, **Mockito**, **MockMvc**, **Testcontainers**
* **Docker** и **Docker Compose**

---

## Требования к окружению

Для запуска через Docker Compose достаточно:
* **Docker** и **Docker Compose** (например, Docker Desktop)

Для локального запуска тестов или сборки вне Docker дополнительно потребуются:
* **JDK 17+**
* **Maven 3.9+** (запущенный Docker также нужен для интеграционных тестов на Testcontainers)

---

## Запуск приложения через Docker Compose

Выполните в корне репозитория одну команду:

~~~bash
docker compose up --build -d
~~~

Эта команда:
1. Поднимет контейнеры **PostgreSQL** и **Redis**.
2. Соберёт JAR-файл приложения и запустит его после готовности БД и Redis.
3. Автоматически применит миграцию Flyway (`V1__init_schema.sql`) на пустой базе данных.

Посмотреть логи запуска приложения можно командой:

~~~bash
docker compose logs -f app
~~~

---

## Адреса после запуска

* **Базовый URL приложения:** `http://localhost:8080`
* **Swagger UI (интерактивная документация API):** `http://localhost:8080/swagger-ui.html`
* **Спецификация OpenAPI (JSON):** `http://localhost:8080/v3/api-docs`

---

## Остановка приложения

Остановить и удалить контейнеры (данные в PostgreSQL сохранятся в volume):

~~~bash
docker compose down
~~~

Остановить контейнеры и полностью очистить базу данных:

~~~bash
docker compose down -v
~~~

---

## Запуск автоматических тестов

В проекте есть модульные тесты сервисов (Mockito) и интеграционные тесты API с реальными контейнерами PostgreSQL и Redis (Testcontainers). Убедитесь, что Docker запущен, и выполните:

~~~bash
mvn test
~~~

---

## Postman-коллекция

Готовая коллекция со всеми эндпоинтами находится в файле:
`postman/media-portal-cms.postman_collection.json`

Импортируйте её в Postman (`Import` -> выберите файл). В коллекции настроена переменная `baseUrl = http://localhost:8080`, а при создании сущностей их `id` автоматически подставляются в переменные коллекции для следующих запросов.

---

## Демонстрационный сценарий

Ниже приведён пошаговый сценарий проверки всех возможностей проекта после запуска `docker compose up --build -d`.

### Шаг 1. Создать статью

~~~bash
curl -X POST http://localhost:8080/api/v1/articles \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Введение в Spring Boot",
    "content": "Разбираем REST API, JPA и миграции Flyway.",
    "author": "Иван Петров",
    "publishedAt": "2026-12-19T12:00:00"
  }'
~~~

Ожидается ответ `201 Created` с созданной статьёй и её `id` (например, `1`).

### Шаг 2. Создать видео

~~~bash
curl -X POST http://localhost:8080/api/v1/videos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Docker Compose за 15 минут",
    "url": "https://cdn.mediaportal.example/videos/docker.mp4",
    "durationSeconds": 900
  }'
~~~

Ожидается ответ `201 Created`.

### Шаг 3. Создать подкаст с эпизодом и добавить второй эпизод

~~~bash
curl -X POST http://localhost:8080/api/v1/podcasts \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Java-разработка на практике",
    "episodes": [
      {
        "episodeNumber": 1,
        "title": "Миграции баз данных с Flyway",
        "audioUrl": "https://cdn.mediaportal.example/audio/ep1.mp3",
        "durationSeconds": 1800
      }
    ]
  }'
~~~

Добавим ещё один эпизод к подкасту с `id = 1`:

~~~bash
curl -X POST http://localhost:8080/api/v1/podcasts/1/episodes \
  -H "Content-Type: application/json" \
  -d '{
    "episodeNumber": 2,
    "title": "Кэширование и рейтинги в Redis",
    "audioUrl": "https://cdn.mediaportal.example/audio/ep2.mp3",
    "durationSeconds": 2100
  }'
~~~

### Шаг 4. Проверить кэширование и рейтинг популярного контента (Redis)

Откроем видео `id = 1` три раза и статью `id = 1` один раз (при первом обращении данные кэшируются в Redis через `@Cacheable`, а каждый просмотр увеличивает счётчик в Redis Sorted Set):

~~~bash
curl http://localhost:8080/api/v1/videos/1
curl http://localhost:8080/api/v1/videos/1
curl http://localhost:8080/api/v1/videos/1
curl http://localhost:8080/api/v1/articles/1
~~~

Запросим топ-10 популярных материалов за текущий час:

~~~bash
curl "http://localhost:8080/api/v1/popular?limit=10"
~~~

В ответе видео `id = 1` будет на первом месте с `views: 3`, а статья `id = 1` — на втором с `views: 1`.

### Шаг 5. Проверить обновление и очистку кэша

Обновим заголовок статьи `id = 1` (сработает `@CacheEvict`):

~~~bash
curl -X PUT http://localhost:8080/api/v1/articles/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Введение в Spring Boot (обновлено)",
    "content": "Обновлённый текст статьи.",
    "author": "Иван Петров",
    "publishedAt": "2026-12-20T14:00:00"
  }'
~~~

Повторный `GET http://localhost:8080/api/v1/articles/1` сразу вернёт обновлённый заголовок.

### Шаг 6. Проверить валидацию (400) и обработку отсутствующего объекта (404)

~~~bash
curl -X POST http://localhost:8080/api/v1/videos \
  -H "Content-Type: application/json" \
  -d '{"title": "", "url": "bad-url", "durationSeconds": -10}'

curl http://localhost:8080/api/v1/articles/99999
~~~

Оба запроса вернут единообразный JSON-ответ `ErrorResponse` со статусом `400` (и картой ошибок `fieldErrors`) и `404` соответственно.

### Шаг 7. Удалить материал

~~~bash
curl -X DELETE http://localhost:8080/api/v1/videos/1
~~~

Ожидается статус `204 No Content`. После удаления видео пропадёт из БД, кэша Redis и рейтинга `/api/v1/popular`.
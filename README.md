# Explore With Me

REST-приложение для публикации событий, поиска мероприятий, подачи заявок на участие и ведения статистики просмотров. Проект состоит из основного сервиса и отдельного сервиса статистики; каждый сервис использует собственную базу данных PostgreSQL.

## Ссылки

- **Репозиторий:** https://github.com/Ph03n1xx3v3r/java-explore-with-me
- **Pull Request с дополнительной функциональностью:** [#4 — feat: add event moderation history](https://github.com/Ph03n1xx3v3r/java-explore-with-me/pull/4) — изменения из ветки `feature_moderation_enhancement`, объединён в `main` 6 декабря 2026 года.
- **Спецификация основного API:** [ewm-main-service-spec.json](./ewm-main-service-spec.json)
- **Спецификация сервиса статистики:** [ewm-stats-service-spec.json](./ewm-stats-service-spec.json)

## Возможности

### Основной сервис

- Создание, редактирование и просмотр событий.
- Публичный поиск событий с фильтрами по тексту, категориям, платности, дате и доступности мест.
- Управление категориями и подборками событий.
- Создание и обработка заявок на участие.
- Административное управление пользователями и событиями.
- Валидация входных данных и обработка ошибок API.

### Сервис статистики

- Приём и сохранение информации о посещениях эндпоинтов.
- Получение статистики за указанный период.
- Фильтрация статистики по URI.
- Подсчёт общего количества обращений или уникальных IP-адресов.
- Сортировка результатов по количеству просмотров.

### Дополнительная функциональность: история модерации событий

Реализован процесс отклонения события с комментарием, исправления инициатором и повторной отправки на модерацию. Все решения записываются в отдельную таблицу `event_moderation_history`.

Основной сценарий:

1. Администратор отклоняет событие и указывает комментарий с причиной.
2. Событие переходит в состояние `CANCELED`; решение и комментарий сохраняются в истории.
3. Инициатор просматривает историю, исправляет событие через пользовательский endpoint редактирования и отправляет его повторно.
4. Событие возвращается в состояние `PENDING`, а в истории появляется решение `RESUBMITTED`.
5. Администратор одобряет событие или отклоняет его повторно. Новое решение также сохраняется в истории.

Поддерживаемые типы записей истории: `REJECTED`, `RESUBMITTED`, `APPROVED`. История выдаётся в хронологическом порядке.

## Технологии

- Java 21
- Maven
- Spring Boot 3.3.2
- Spring Web
- Spring Data JPA
- Jakarta Bean Validation
- PostgreSQL 16.1
- Flyway — миграции схемы базы данных
- H2 — тестовая база данных
- Spring Boot Actuator — проверка состояния сервисов
- Docker и Docker Compose
- JUnit / Spring Boot Test
- Checkstyle, SpotBugs и JaCoCo — инструменты контроля качества и покрытия

## Структура проекта

```text
java-explore-with-me/
├── ewm-main-service/       # Основной REST API
│   └── src/main/resources/
│       └── db/migration/   # Миграции основной БД
├── ewm-stats-server/       # REST API сервиса статистики
│   └── src/main/resources/
│       └── db/migration/   # Миграции БД статистики
├── ewm-stats-client/       # HTTP-клиент для обращения к Stats Service
├── ewm-stats-dto/          # DTO статистики, общие для клиента и сервера
├── postman/                # Коллекции API-тестов
├── .github/workflows/      # GitHub Actions
├── docker-compose.yml
├── ewm-main-service-spec.json
├── ewm-stats-service-spec.json
└── pom.xml                 # Родительский Maven-проект
```

### Назначение модулей

| Модуль | Назначение |
|---|---|
| `ewm-main-service` | События, категории, подборки, пользователи, заявки и история модерации |
| `ewm-stats-server` | Приём и агрегация статистики просмотров |
| `ewm-stats-client` | HTTP-клиент, с помощью которого основной сервис отправляет просмотры и получает статистику |
| `ewm-stats-dto` | Общие модели запросов и ответов сервиса статистики |

## Требования

Для запуска и разработки необходимы:

- JDK 21;
- Maven 3.9 или новее;
- Docker Desktop с запущенным Docker Engine;
- Docker Compose v2.

Порты `8080`, `9090`, `5432` и `5433` должны быть свободны.

## Запуск через Docker Compose

Рекомендуемый способ запуска всего приложения — Docker Compose из корневой директории репозитория:

```bash
docker compose up --build -d
```

Compose собирает и запускает четыре контейнера:

| Контейнер | Назначение | Адрес на хосте |
|---|---|---|
| `ewm-service` | Основной сервис | http://localhost:8080 |
| `ewm-db` | PostgreSQL основного сервиса | `localhost:5432` |
| `stats-server` | Сервис статистики | http://localhost:9090 |
| `stats-db` | PostgreSQL сервиса статистики | `localhost:5433` |

У основного сервиса и сервиса статистики отдельные базы данных и отдельные Docker volumes. При первом запуске Flyway автоматически применяет миграции.

Проверить состояние контейнеров:

```bash
docker compose ps
```

Проверить готовность приложений:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:9090/actuator/health
```

Ожидаемый ответ обоих сервисов:

```json
{"status":"UP"}
```

Остановить контейнеры, сохранив данные баз:

```bash
docker compose down
```

> **Важно:** `docker compose down -v` удаляет именованные volumes вместе с данными баз данных. Используйте эту команду только если действительно хотите полностью очистить локальные данные.

## Конфигурация

В `docker-compose.yml` заданы значения для локального запуска. Основные параметры можно переопределить переменными окружения.

| Переменная | Назначение | Значение по умолчанию |
|---|---|---|
| `SPRING_DATASOURCE_URL` | JDBC URL базы данных конкретного сервиса | Для основного сервиса — `jdbc:postgresql://localhost:5432/ewm_main`; для Stats Service — `jdbc:postgresql://localhost:5433/ewm_stats` |
| `SPRING_DATASOURCE_USERNAME` | Пользователь PostgreSQL | `ewm` |
| `SPRING_DATASOURCE_PASSWORD` | Пароль PostgreSQL | `ewm` |
| `STATS_SERVER_URL` | Адрес Stats Service для основного сервиса | `http://localhost:9090` |

В Docker Compose основной сервис обращается к Stats Service по внутреннему адресу `http://stats-server:9090`.

## Сборка и тестирование

Из корневой директории проекта:

```bash
mvn clean verify
```

Запуск проверок Checkstyle и SpotBugs через профиль `check`:

```bash
mvn -Pcheck clean verify
```

Сборка основного сервиса вместе с необходимыми модулями:

```bash
mvn -pl ewm-main-service -am clean package
```

Запуск тестов отдельного модуля, например Stats Service:

```bash
mvn -pl ewm-stats-server test
```

## API основного сервиса

Полная спецификация параметров и форматов запросов находится в [ewm-main-service-spec.json](./ewm-main-service-spec.json). Ниже приведены основные группы endpoint'ов.

### Публичные endpoint'ы

| Метод | Endpoint | Назначение |
|---|---|---|
| `GET` | `/events` | Поиск и фильтрация опубликованных событий |
| `GET` | `/events/{id}` | Получение подробной информации о событии |
| `GET` | `/categories` | Список категорий |
| `GET` | `/categories/{catId}` | Получение категории |
| `GET` | `/compilations` | Список подборок |
| `GET` | `/compilations/{compId}` | Получение подборки |

Для `GET /events` доступны параметры `text`, `categories`, `paid`, `rangeStart`, `rangeEnd`, `onlyAvailable`, `sort`, `from` и `size`. Публичные обращения к списку событий и карточке события передаются в сервис статистики.

### Пользовательские endpoint'ы

| Метод | Endpoint | Назначение |
|---|---|---|
| `POST` | `/users/{userId}/events` | Создать событие |
| `GET` | `/users/{userId}/events` | Получить события пользователя |
| `GET` | `/users/{userId}/events/{eventId}` | Получить своё событие |
| `PATCH` | `/users/{userId}/events/{eventId}` | Изменить своё событие |
| `POST` | `/users/{userId}/requests?eventId={eventId}` | Подать заявку на участие |
| `GET` | `/users/{userId}/requests` | Получить заявки пользователя |
| `PATCH` | `/users/{userId}/requests/{requestId}/cancel` | Отменить свою заявку |
| `GET` | `/users/{userId}/events/{eventId}/requests` | Получить заявки на событие |
| `PATCH` | `/users/{userId}/events/{eventId}/requests` | Изменить статус заявок на событие |

### Административные endpoint'ы

| Метод | Endpoint | Назначение |
|---|---|---|
| `POST` | `/admin/categories` | Создать категорию |
| `PATCH` | `/admin/categories/{catId}` | Изменить категорию |
| `DELETE` | `/admin/categories/{catId}` | Удалить категорию |
| `POST` | `/admin/users` | Создать пользователя |
| `GET` | `/admin/users` | Получить список пользователей |
| `DELETE` | `/admin/users/{userId}` | Удалить пользователя |
| `GET` | `/admin/events` | Найти события по административным фильтрам |
| `PATCH` | `/admin/events/{eventId}` | Опубликовать или отклонить событие через `stateAction` |
| `POST` | `/admin/compilations` | Создать подборку |
| `PATCH` | `/admin/compilations/{compId}` | Изменить подборку |
| `DELETE` | `/admin/compilations/{compId}` | Удалить подборку |

### Endpoint'ы дополнительной модерации

| Метод | Endpoint | Назначение |
|---|---|---|
| `POST` | `/admin/events/{eventId}/moderation/reject` | Отклонить событие с комментарием |
| `POST` | `/admin/events/{eventId}/moderation/approve` | Одобрить событие с комментарием |
| `POST` | `/users/{userId}/events/{eventId}/moderation/resubmit` | Отправить исправленное событие на повторную модерацию |
| `GET` | `/admin/events/{eventId}/moderation/history` | Получить полную историю модерации |
| `GET` | `/users/{userId}/events/{eventId}/moderation/history` | Получить историю собственного события |

Пример тела запроса для решения администратора:

```json
{
  "comment": "Please clarify the event details."
}
```

Поле `comment` обязательно и не должно быть пустым; максимальная длина — 2000 символов. Дополнительно DTO принимает необязательное поле `moderatorId`.

Для стандартного административного endpoint'а `PATCH /admin/events/{eventId}` поле `stateAction` принимает `PUBLISH_EVENT` или `REJECT_EVENT`. Попытка выполнить недопустимый переход состояния возвращает `409 Conflict`.

## API сервиса статистики

Полная спецификация находится в [ewm-stats-service-spec.json](./ewm-stats-service-spec.json).

| Метод | Endpoint | Назначение |
|---|---|---|
| `POST` | `/hit` | Сохранить посещение endpoint'а |
| `GET` | `/stats` | Получить агрегированную статистику за период |

Пример запроса статистики:

```text
GET /stats?start=2026-01-01%2000:00:00&end=2026-01-02%2000:00:00&uris=/events&unique=true
```

Параметры `start` и `end` передаются в формате `yyyy-MM-dd HH:mm:ss`. Параметр `uris` можно указывать несколько раз; `unique=true` включает подсчёт уникальных IP-адресов.

## Postman / Newman

Коллекции API-тестов хранятся в директории `postman/`.

Проверка дополнительной модерации:

```bash
newman run ./postman/feature.json
```

Перед запуском коллекции:

1. Поднимите приложение через Docker Compose.
2. Убедитесь, что в основной базе существует событие в состоянии `PENDING`.
3. Укажите его идентификатор в переменной коллекции `eventId` (по умолчанию — `1`). Базовый URL задаётся переменной `baseUrl` (по умолчанию — `http://localhost:8080`).

После успешного отклонения коллекция автоматически сохраняет `id` события и `initiator.id` из ответа API. Поэтому дальнейшие запросы истории и повторной подачи используют реальные идентификаторы, а не предполагают, что идентификатор инициатора обязательно равен `1`.

Коллекция последовательно проверяет пустой комментарий, отклонение события, чтение истории инициатором, повторную подачу, одобрение и полную историю модерации. Для повторного запуска нужен другой объект события в состоянии `PENDING` либо предварительный возврат тестового события в это состояние.

## Миграции базы данных

Миграции Flyway расположены в ресурсах соответствующих модулей:

- Основной сервис: `ewm-main-service/src/main/resources/db/migration/`.
- Сервис статистики: `ewm-stats-server/src/main/resources/db/migration/`.

Миграция `V2__add_event_moderation_history.sql` создаёт таблицу `event_moderation_history`, внешние ключи к событиям и модераторам, а также индекс для чтения истории по событию и времени.

## Проверка состояния сервисов

Actuator доступен по адресам:

- Основной сервис: http://localhost:8080/actuator/health
- Сервис статистики: http://localhost:9090/actuator/health

В текущей конфигурации наружу открыты endpoints `health` и `info`; подробности состояния health endpoint не раскрываются.

## Разработка

Для работы над изменениями рекомендуется создавать отдельные ветки от актуальной базовой ветки, проверять сборку и API-тесты и оформлять изменения через Pull Request. История реализации расширенной модерации и её проверок доступна в [Pull Request #4](https://github.com/Ph03n1xx3v3r/java-explore-with-me/pull/4).

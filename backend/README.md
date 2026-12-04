# Grooming Salon Backend

Spring Boot REST API (Java 21, PostgreSQL, Flyway, Spring Security, JWT).

## Запуск
1. Скопируйте `.env.example` в `.env` в корень проекта (рядом с `docker-compose.yml`).
2. Задайте уникальные `POSTGRES_PASSWORD`, `JWT_SECRET` (не менее 32 символов) и `BOOTSTRAP_ADMIN_PASSWORD`.
3. Из корня проекта выполните `docker compose up -d --build --wait`.
4. Swagger: http://localhost:8080/swagger-ui.html; health: http://localhost:8080/actuator/health.

Если используете compose-файл из каталога backend, сначала перейдите в `backend` и создайте там `.env` из `.env.example`.

## Авторизация
`POST /api/auth/login` принимает `{ "email": "...", "password": "..." }`. Ответ содержит `accessToken` и `refreshToken`. Передавайте access token в заголовке `Authorization: Bearer <accessToken>`. Access JWT действует 15 минут. `POST /api/auth/refresh` принимает `{ "refreshToken": "..." }` и ротирует refresh-токен. `POST /api/auth/logout` отзывает refresh-сессию. `GET /api/auth/me` возвращает текущего пользователя. `POST /api/auth/change-password` принимает `currentPassword` и `newPassword`.

При первом запуске создаётся администратор из переменных `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_NAME`, `BOOTSTRAP_ADMIN_PASSWORD`. Для него включена обязательная смена временного пароля. Если переменные не заданы, администратор автоматически не создаётся.

## Роли
- `VIEWER`: чтение данных.
- `EDITOR`: чтение и изменение клиентов, питомцев и записей.
- `ADMIN`: права редактора и управление справочником услуг.

После изменения схемы Flyway применяет `V2__authentication.sql` автоматически.

## API записей (этап 3)

`GET /api/appointments` поддерживает серверную пагинацию и фильтрацию:

- `q` — поиск по коду записи, имени/телефону клиента и кличке питомца;
- `archived`, `status`, `customerId`, `petId`, `serviceId` — фильтры;
- `from`, `to` — границы периода в ISO-8601, например `2026-12-01T00:00:00Z`;
- `page` (с нуля), `size` (1–100), `sort` (`startsAt`, `createdAt`, `updatedAt`, `status`, `appointmentCode`), `direction` (`asc`/`desc`).

Пример: `GET /api/appointments?q=Барсик&status=NEW&page=0&size=20&sort=startsAt&direction=asc`.

При `PUT /api/appointments/{id}` можно передавать полученное ранее поле `version`. Если запись уже изменена, сервер возвращает HTTP 409.

### Заметки

- `GET /api/appointments/{id}/notes`
- `POST /api/appointments/{id}/notes` — JSON: `{ "text": "Аллергия на шампунь", "author": "Администратор", "pinned": true }`
- `PUT /api/appointments/{id}/notes/{noteId}`
- `DELETE /api/appointments/{id}/notes/{noteId}`

### Теги

- `GET /api/appointments/{id}/tags`
- `POST /api/appointments/{id}/tags` — JSON: `{ "tag": "первый-визит" }`
- `DELETE /api/appointments/{id}/tags?tag=первый-визит`

### Массовые операции

`POST /api/appointments/bulk` принимает до 200 UUID и действие `ARCHIVE`, `RESTORE`, `CHANGE_STATUS`, `ADD_TAG` или `REMOVE_TAG`. Пример: `{ "ids": ["00000000-0000-0000-0000-000000000001"], "action": "CHANGE_STATUS", "status": "CONFIRMED" }`. Ответ разделяет `succeeded` и `failed`.

Для изменения данных требуются роли EDITOR или ADMIN; просмотр доступен авторизованным пользователям.


## Дополнения финального этапа

- CRUD клиентов и питомцев; услуги создаёт/изменяет/отключает только ADMIN.
- Ответы API представлены DTO, а не JPA-сущностями.
- Запись содержит вычисляемый приоритет: LOW (завершена/отменена), HIGH (время начала прошло), MEDIUM (начало в ближайшие 24 часа), NORMAL (позже).
- Поиск записей поддерживает тег, диапазон длительности и приоритет.
- CSV export принимает основные фильтры списка; preview и apply — отдельные запросы.
- Добавлены администрирование пользователей, временный пароль при создании/сбросе, блокировка деактивированных пользователей и журнал аудита с Correlation ID.
- Аудит доступен администратору с фильтрами, сортировкой и пагинацией.
- Окончательное удаление записи доступно только ADMIN.

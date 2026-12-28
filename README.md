# MEPHI-SEM3-ORM-FP-true-lessons

Учебная платформа для онлайн-курса по ORM и Hibernate (Spring Boot 3.3.5 + JPA/Hibernate + PostgreSQL).

## Стек

- Java 21
- Spring Boot 3.3.5 (Web, Data JPA, Validation, SpringDoc OpenAPI)
- Hibernate ORM 6.5.3
- PostgreSQL 16 (dev), H2 (test)
- Maven
- Lombok
- Docker / docker-compose

## Модель данных (15 сущностей)

`User`, `Profile`, `Category`, `Tag`, `Course`, `Module`, `Lesson`, `Assignment`, `Submission`, `Quiz`, `Question`, `AnswerOption`, `Enrollment`, `QuizSubmission`, `CourseReview`.

Связи:

- **1-1**: `User↔Profile`, `Module↔Quiz`
- **1-M**: `User(teacher)→Course`, `Category→Course`, `Course→Module`, `Module→Lesson`, `Lesson→Assignment`, `Assignment→Submission`, `Quiz→Question`, `Question→AnswerOption`, `Course→Enrollment`, `Course→CourseReview`, `User→Enrollment/Submission/QuizSubmission/CourseReview`
- **M-M**: `Course↔Tag` (через `course_tag`), `User↔Course` (через `Enrollment`)

Все коллекции — `fetch = LAZY`; `@ManyToOne`/`@OneToOne` — явно `LAZY`. `spring.jpa.open-in-view=false` — сессия закрывается на границе сервиса, что позволяет воспроизвести `LazyInitializationException` и отработать `JOIN FETCH`/`@EntityGraph`.

ER-диаграмма (иллюстративная):

```mermaid
erDiagram
    User ||--|| Profile : "1-1"
    User ||--o{ Course : "teacher"
    User ||--o{ Enrollment : "student"
    User ||--o{ Submission : "student"
    User ||--o{ QuizSubmission : "student"
    User ||--o{ CourseReview : "author"

    Category ||--o{ Course : "has"
    Course ||--o{ Module : "contains"
    Course ||--o{ Enrollment : "has"
    Course ||--o{ CourseReview : "has"
    Course }o--o{ Tag : "course_tag"

    Module ||--o{ Lesson : "contains"
    Module ||--|| Quiz : "1-1"

    Lesson ||--o{ Assignment : "has"
    Assignment ||--o{ Submission : "has"

    Quiz ||--o{ Question : "contains"
    Question ||--o{ AnswerOption : "options"
    Quiz ||--o{ QuizSubmission : "results"

    User {
        Long id
        String email
        String role
    }
    Profile {
        Long id
        String bio
        String avatarUrl
    }
    Course {
        Long id
        String title
    }
    Module {
        Long id
        String title
    }
    Lesson {
        Long id
        String title
    }
    Assignment {
        Long id
        Integer maxScore
    }
    Submission {
        Long id
        Integer score
    }
    Quiz {
        Long id
        String title
    }
    Question {
        Long id
        String text
    }
    AnswerOption {
        Long id
        String text
        Boolean isCorrect
    }
    Enrollment {
        Long id
    }
    QuizSubmission {
        Long id
        Integer score
    }
    CourseReview {
        Long id
        Integer rating
    }
    Category {
        Long id
        String name
    }
    Tag {
        Long id
        String name
    }
```

## Запуск через Docker

```bash
docker compose up -d --build
```

Подождать несколько секунд (~15 секунд).

```powershell
Start-Sleep -Seconds 15
```

```bash
sleep 15
```

- `db` (PostgreSQL) и `app` — в одной сети, `app` стартует после `db: service_healthy`.
- Наружу `app` проброшен на **8181** (`8181:8080`), `db` — на **5433** (`5433:5432`, чтобы не конфликтовать с локальным PostgreSQL на 5432).
- В профиле `dev` работает `DataInitializer` — наполняет БД демо-данными (2 пользователя, 2 курса, модули, уроки, задания, тест, запись, решение).

> Порты в Docker: внутри контейнера приложение слушает `8080` (за счёт `SERVER_PORT: 8080` в `docker-compose.yml`), снаружи доступно на `8181` (проброс `8181:8080`). Локально (без Docker) приложение слушает `8181` — дефолт `server.port=${SERVER_PORT:8181}` в `application-dev.properties`. Swagger UI: `http://localhost:8181/swagger-ui.html`, OpenAPI JSON: `http://localhost:8181/v3/api-docs`.

**Проверка:**

```bash
docker compose ps
curl http://localhost:8181/api/courses
```

- Swagger UI: http://localhost:8181/swagger-ui.html
- OpenAPI JSON: http://localhost:8181/v3/api-docs

**Остановка:**

```bash
docker compose down        # с сохранением тома pgdata
docker compose down -v     # с удалением данных
```

## Локальный запуск

1. Создать БД в PostgreSQL: `CREATE DATABASE true_lessons;`
2. Параметры подключения — в `src/main/resources/application-dev.properties` (переменные окружения `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, дефолты — `localhost:5432/true_lessons`, `postgres/postgres`).
3. `mvn spring-boot:run` — приложение на http://localhost:8181.

Профиль по умолчанию — `dev`. Порт — `server.port=${SERVER_PORT:8181}`.

## REST API (основные эндпоинты)

| Метод | Путь | Описание |
|---|---|---|
| POST/GET/PUT/DELETE | `/api/users`, `/api/users/{id}` | CRUD пользователей |
| GET | `/api/users/by-email?email=` | поиск пользователя по email |
| POST/GET/PUT/DELETE | `/api/categories`, `/api/tags`, `/api/profiles` | CRUD |
| POST/GET/PUT/DELETE | `/api/courses`, `/api/courses/{id}` | CRUD курсов |
| GET | `/api/courses/{id}/structure` | структура курса (модули + уроки, JOIN FETCH) |
| POST/GET/PUT/DELETE | `/api/modules`, `/api/lessons`, `/api/assignments` | CRUD контента |
| POST/GET | `/api/enrollments`, `/api/enrollments/by-course/{id}`, `/by-student/{id}` | запись на курс (уникальность student+course) |
| DELETE | `/api/enrollments?studentId=&courseId=` | отписка |
| POST | `/api/submissions` | сдать решение (уникальность student+assignment) |
| PUT | `/api/submissions/{id}/grade` | оценить (`score <= maxScore`) |
| POST | `/api/quizzes/{quizId}/take` | пройти тест (`answers: {questionId: [optionId,...]}`), сервер считает балл по `isCorrect` |
| GET | `/api/quiz-submissions/by-quiz/{id}`, `/by-student/{id}` | результаты тестов |
| POST/GET/PUT/DELETE | `/api/course-reviews` | отзывы |
| POST/GET/PUT/DELETE | `/api/questions`, `/api/answer-options` | вопросы/варианты |

**Пример прохождения теста (`take`):**

```bash
curl -X POST http://localhost:8181/api/quizzes/1/take \
  -H "Content-Type: application/json" \
  -d '{"studentId":2,"answers":{"1":[1]}}'
```

В PowerShell — через `Invoke-RestMethod` или `curl.exe --data-binary @body.json` (тело в файле).

**Ошибки:** 404 (`NotFoundException`), 409 (`ConflictException` — дубликаты, запрет удаления с зависимостями), 400 (`ValidationException` / `MethodArgumentNotValidException` / `HttpMessageNotReadableException`), 500 — fallback. Всё централизованно в `GlobalExceptionHandler`.

## Тестирование

```bash
mvn clean test
```

- `IntegrationCrudTest` (11) — CRUD, каскады, уникальности, 404/409, роли, `grade > maxScore`.
- `LazyLoadingTest` (4) — `LazyInitializationException` вне транзакции, работа внутри транзакции, JOIN FETCH, `@EntityGraph`.
- `QuizServiceTest` (6) — `take`: 2/2 → 100, 1/2 → 50, multiple choice, не-STUDENT, пустой тест.
- `UserServiceTest` (5), `EnrollmentServiceTest` (3), `SubmissionServiceTest` (3) — бизнес-правила на Mockito.

Итого **32 теста**. Тестовый профиль — `test` (`application-test.properties`): H2 в PostgreSQL-режиме, `ddl-auto=create-drop`.

## Переменные окружения

| Переменная | Назначение | Дефолт (dev) |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | активный профиль | `dev` |
| `DB_HOST` | хост БД | `localhost` |
| `DB_PORT` | порт БД | `5432` |
| `DB_NAME` | имя БД | `true_lessons` |
| `DB_USER` | пользователь БД | `postgres` |
| `DB_PASSWORD` | пароль БД | `postgres` |
| `SERVER_PORT` | порт приложения | `8181` |

## Известные ограничения

- Аутентификация/авторизация (Spring Security) не подключена — все эндпоинты открыты.
- Удаление курса запрещено при наличии записей/отзывов (`ConflictException`); удаление задания — при наличии решений.
- Повторное прохождение теста не запрещено (в модели нет уникальности student+quiz).

## Финальная проверка

```powershell
# 1. Все тесты
mvn clean test

# 2. Сборка JAR
mvn clean package -DskipTests

# 3. Docker (с чистой БД, чтобы DataInitializer наполнил)
docker compose down -v
docker compose up -d --build
```

То же самое в bash (Linux/macOS):

```bash
mvn clean test
mvn clean package -DskipTests
docker compose down -v
docker compose up -d --build
```

Подождать несколько секунд (~15 секунд).

```powershell
Start-Sleep -Seconds 15
```

```bash
sleep 15
```

Логи приложения (после старта контейнеров):

```bash
docker compose logs -f app
```

В логах `app-1` должно быть `Demo data initialized: users=2, courses=2, modules=2, lessons=3` (или похожие числа).

**Проверка API:**

```powershell
Invoke-RestMethod http://localhost:8181/api/courses | ConvertTo-Json -Depth 5
Invoke-RestMethod http://localhost:8181/api/users   | ConvertTo-Json -Depth 5
```

```bash
curl -s http://localhost:8181/api/courses | jq .
curl -s http://localhost:8181/api/users   | jq .
```

Должны быть 2 курса и 2 пользователя из `DataInitializer`.

**Swagger:**

```powershell
curl.exe -s -o NUL -w "%{http_code}" http://localhost:8181/swagger-ui.html
```

```bash
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8181/swagger-ui.html
```

Ожидаемо: `200` (или `302` → редирект на `swagger-ui/index.html` — тоже ок).

Не оставлять запущенные контейнеры/тома

```bash
docker compose down -v
```

## Скриншоты работы

### 1. Запуск в Docker и проверка API

Контейнеры `app` и `db` подняты (`healthy`), проброс портов `8181→8080` и `5433→5432`, `curl /api/courses` возвращает 2 демо-курса.

![Docker up и curl /api/courses](docs/screenshots/001_1.png)

Проверка состояния контейнеров и ответа API.

![Docker compose ps и структура ответа](docs/screenshots/001_2.png)

### 2. Локальный запуск

Swagger UI доступен на `http://localhost:8181/swagger-ui/index.html`, сервер `http://localhost:8181`, видны `user-controller`, `tag-controller` и др.

![Swagger UI: OpenAPI definition](docs/screenshots/002_1.png)

Список эндпоинтов OpenAPI 3.0.

![Swagger UI: список эндпоинтов](docs/screenshots/002_2.png)

### 3. Прохождение теста (`POST /api/quizzes/1/take`)

Запрос `POST /api/quizzes/1/take` с `studentId=2` и `answers: {"1":[1]}`; ответ: `score=100`, `correct=1`, `total=1`, `perQuestion: {"1":true}`.

![curl take](docs/screenshots/003.png)

### 4. Тесты (`mvn clean test`)

Все **32 теста** пройдены (`Failures: 0, Errors: 0, Skipped: 0`), `BUILD SUCCESS`: `IntegrationCrudTest` (11), `LazyLoadingTest` (4), `EnrollmentServiceTest` (3), `QuizServiceTest` (6), `SubmissionServiceTest` (3), `UserServiceTest` (5).

![mvn clean test](docs/screenshots/004.png)

### 5. Проверка API через PowerShell

`Invoke-RestMethod /api/courses` и `/api/users` возвращают 2 курса и 2 пользователя из `DataInitializer` (`teacher@truelessons.local`, `student@truelessons.local`).

![Invoke-RestMethod courses/users](docs/screenshots/005.png)

### 6. Проверка Swagger (HTTP-запросы)

`curl.exe` и `curl` возвращают `302` на `swagger-ui.html` (редирект на `swagger-ui/index.html` — ожидаемо).

![curl swagger-ui.html](docs/screenshots/006.png)

[![CI](https://github.com/qunaturm/qa-toolshop-training/actions/workflows/test.yml/badge.svg)](https://github.com/qunaturm/qa-toolshop-training/actions/workflows/test.yml)

# QA Toolshop

Учебный проект по автоматизации тестирования Toolshop (Practice Software Testing): API-тесты на Java + Rest Assured, UI-тесты на Selenium, JDBC-проверки базы данных, тест-дизайн и CI.

## Что уже реализовано

- **API-тесты** (Rest Assured + TestNG):
  - пользователи: регистрация, логин, профиль, негативные сценарии;
  - товары: список, товар по ID, фильтры по бренду/категории/цене/аренде, сортировки, негативные сценарии;
  - корзина: создание, добавление товара, изменение количества, удаление товара, негативные сценарии
- **API-клиенты**: `UserApi`, `ProductApi`, `CartApi` — HTTP-запросы вынесены из тестов
- **Базовые классы тестов**:
  - `BaseApiTest` — настройка `RestAssured.baseURI` и создание `RequestSpecification`;
  - `LocalApiTestBase` — для тестов, которые работают с локальным API;
  - `UserDbTestBase` — создание и логин нового пользователя для тестов, которые этого требуют; пока не используется
- **JDBC-тесты**:
  - smoke-проверка доступности БД;
  - регистрация и логин пользователя через API.
- **UI-тесты** (Selenium + Page Object): загрузка каталога товаров и поиск товара по названию.
- **Документация**: тест-кейсы лежат в `docs/test-cases.md`.
- **CI**: GitHub Actions workflow `.github/workflows/test.yml` запускает API-тесты на публичном стенде, DB-тесты против Docker-стенда и UI-тесты в headless Chrome, сохраняет отчёты и сводку.
- **Postman**: коллекция и окружение лежат в `postman/`.

## Ссылки на стенд

| Что | URL |
|---|---|
| UI | https://practicesoftwaretesting.com/ |
| UI с багами | https://with-bugs.practicesoftwaretesting.com/ |
| API | https://api.practicesoftwaretesting.com/ |
| Swagger | https://api.practicesoftwaretesting.com/api/documentation |
| Официальный репозиторий стенда | https://github.com/testsmith-io/practice-software-testing |

## Стек

- Java 25, Gradle 9.8.0 (Gradle wrapper)
- TestNG 7.12.0
- Rest Assured 7.0.1, AssertJ 3.27.7
- Allure TestNG 3.2.0
- MySQL Connector/J 26.10.0
- Selenium 4.55.0
- GitHub Actions

## Требования

- JDK 25
- Docker Desktop — для локального API и MariaDB (для тестов БД)
- Google Chrome — для UI-тестов
- Глобальный Gradle не нужен: используется `gradlew`

## Архитектура тестов

- `BaseApiTest` задаёт базовый URI через переопределяемый метод `apiBaseUrl()` и предоставляет `api()` — новый `RequestSpecification` с JSON-заголовками.
- `LocalApiTestBase` переопределяет `apiBaseUrl()` на `TestConfig.apiLocalUrl()`, поэтому backend/DB-тесты не зависят от `API_BASE_URL`.
- API-клиенты (`UserApi`, `ProductApi`, `CartApi`) принимают `Supplier<RequestSpecification>` и возвращают `Response`; бизнес-проверки остаются в тестах.
- `UserDbTestBase` в `@BeforeMethod` регистрирует нового уникального пользователя и логинит его, сохраняя `userEmail`, `userId`, `userToken`; в `@AfterMethod(alwaysRun = true)` удаляет пользователя и сбрасывает поля.
- `DbClient` открывает JDBC-соединения, `DbCleanup` предназначен для очистки тестовых данных.
- `UserTestData.newUser()` генерирует уникальный email и валидные данные пользователя.
- `CartApiTest` и `UserDbTest` используют `@AfterMethod(alwaysRun = true)` для удаления созданных сущностей.

## CI — GitHub Actions

Workflow `.github/workflows/test.yml` запускается на `push`/`pull_request` в `main` и вручную (`workflow_dispatch`). Джобы идут параллельно.

**`api-tests` — API-тесты на публичном стенде:**

1. checkout репозитория;
2. установка JDK 25 (Temurin);
3. `chmod +x gradlew`;
4. запуск `./gradlew test --tests "qa.toolshop.api.tests.*"` с `API_BASE_URL=https://api.practicesoftwaretesting.com`;
5. сводка результатов в Job Summary;
6. загрузка Gradle-отчёта и `build/allure-results` как артефактов.

**`db-tests` — backend/DB-тесты против Docker-стенда:**

1. checkout репозитория и установка JDK 25 (Temurin);
2. `docker compose -f docker-compose.test.yml up -d --wait` — поднимает чистые MariaDB, Laravel API и nginx (образы закреплены по тегам);
3. `php artisan migrate:fresh --seed --force` — создаёт схему и тестовые данные;
4. ожидание `GET /status` на `http://localhost:8091`;
5. запуск `./gradlew test --tests "qa.toolshop.backend.tests.*"` с `LOCAL_API_URL`, `DB_URL`, `DB_USER`, `DB_PASSWORD`;
6. сводка результатов в Job Summary и загрузка отчётов;
7. при падении — логи контейнеров, в конце всегда `docker compose down -v`.

**`ui-tests` — UI-тесты в headless Chrome против публичного UI:**

1. checkout репозитория и установка JDK 25 (Temurin);
2. `chmod +x gradlew` и проверка версии установленного Google Chrome;
3. запуск `./gradlew test --tests "qa.toolshop.ui.tests.*"` с `UI_BASE_URL=https://practicesoftwaretesting.com` и `HEADLESS=true`;
4. при `CI=true` Chrome дополнительно запускается с `--no-sandbox` и `--disable-dev-shm-usage`;
5. сводка результатов в Job Summary;
6. загрузка Gradle-отчёта и `build/allure-results` как артефактов.

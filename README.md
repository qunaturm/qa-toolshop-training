[![CI](https://github.com/qunaturm/qa-toolshop-training/actions/workflows/test.yml/badge.svg)](https://github.com/qunaturm/qa-toolshop-training/actions/workflows/test.yml)

# QA Toolshop

Учебный проект по автоматизации тестирования Toolshop: UI (Selenium), API (Rest Assured), backend/БД (JDBC), XML/XSD. Стенд — публичный демо-проект Practice Software Testing.

## Ссылки на стенд

| Что | URL |
|---|---|
| UI | https://practicesoftwaretesting.com/ |
| UI с багами | https://with-bugs.practicesoftwaretesting.com/ |
| API | https://api.practicesoftwaretesting.com/ |
| Swagger | https://api.practicesoftwaretesting.com/api/documentation |
| Testing Guide | https://practicesoftwaretesting.com/assets/testing-guide.html |

## Стек

- Java 25, Gradle (wrapper)
- TestNG, Selenium 4, Rest Assured, AssertJ
- Allure
- JDBC, MySQL Connector/J
- JAXP для XSD

## Требования

- JDK 25
- Git
- Google Chrome
- Docker Desktop — для backend-тестов и локальной БД
- Глобальный Gradle не нужен

## Структура

```text
build.gradle(.kts)  # сборка
settings.gradle(.kts)
gradlew, gradlew.bat, gradle/wrapper/  # Gradle wrapper
src/test/java/...   # тесты, Page Object, API-клиенты, JDBC
src/test/resources/ # testng.xml, JSON Schema, XSD, SQL, XML-фикстуры
docs/               # план, кейсы, баги, отчёт
```
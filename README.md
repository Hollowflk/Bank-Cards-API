# Bank Cards API

REST API для управления банковскими картами на Spring Boot.

## Стек

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- Spring Security
- JWT
- PostgreSQL
- Liquibase
- MapStruct
- Lombok
- Maven
- Docker / Docker Compose
- Swagger / OpenAPI
- JUnit 5 / Mockito

## Возможности

### Аутентификация
- Авторизация по username и password.
- Выдача JWT.
- Авторизация защищённых запросов через JWT.
- Роли `Admin` и `User`.

### Пользователи
- Создание пользователей.
- Назначение роли.
- Хеширование паролей.
- Проверка существования роли.
- Уникальность username.

### Банковские карты
- Создание карты администратором.
- Просмотр всех карт администратором.
- Просмотр собственных карт.
- Поиск карт по номеру с пагинацией.
- Блокировка и активация карты.
- Удаление карты.
- Просмотр баланса.
- Переводы между картами.
- Автоматическая блокировка просроченных карт.
- Маскирование номера карты в API.

## Требования

Для локального запуска:

- JDK 21+
- Maven 3.9+
- PostgreSQL

Для Docker:

- Docker
- Docker Compose

## Настройка

Проверь настройки PostgreSQL в:

```text
src/main/resources/application.properties
```

или:

```text
src/main/resources/application.yml
```

Пример:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bankcards
spring.datasource.username=postgres
spring.datasource.password=your_password
```

Не храните реальные пароли и JWT secret в Git. Для production используйте переменные окружения или secret storage.

## Запуск через Maven

Клонировать проект:

```bash
git clone <REPOSITORY_URL>
cd <PROJECT_DIRECTORY>
```

Сборка:

```bash
./mvnw clean package
```

или:

```bash
mvn clean package
```

Запуск:

```bash
./mvnw spring-boot:run
```

или:

```bash
java -jar target/*.jar
```

Приложение доступно на:

```text
http://localhost:8080
```

## Запуск через Docker Compose

```bash
docker compose up -d --build
```

Проверить контейнеры:

```bash
docker compose ps
```

Логи:

```bash
docker compose logs -f
```

Остановить:

```bash
docker compose down
```

Удалить контейнеры вместе с volumes:

```bash
docker compose down -v
```

> `down -v` удаляет данные PostgreSQL, если база хранится в Docker volume.

## Liquibase

Миграции базы данных находятся в:

```text
src/main/resources/db/
```

Liquibase автоматически применяет ещё не выполненные changeset'ы при запуске приложения.

При изменении схемы создавайте новый changeset, не изменяйте уже применённые changeset'ы.

## Тесты

Все тесты:

```bash
./mvnw test
```

или:

```bash
mvn test
```

Отдельный тест:

```bash
./mvnw -Dtest=CardServiceImplTest test
```

## Swagger / OpenAPI

После запуска:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI:

```text
http://localhost:8080/v3/api-docs
```

### JWT в Swagger

1. Выполните login через endpoint авторизации.
2. Получите JWT.
3. Нажмите **Authorize**.
4. Введите JWT.
5. Выполняйте защищённые запросы.

Если используется Bearer Authentication:

```text
Bearer <JWT>
```

## Роли

В приложении используются:

```text
Admin
User
```

В Spring Security:

```text
ROLE_Admin
ROLE_User
```

Пример ограничения:

```java
@PreAuthorize("hasRole('Admin')")
```

## Пример авторизации

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "TestAdmin",
  "password": "passwordAdmin"
}
```

Полученный JWT используется для защищённых endpoint'ов:

```http
Authorization: Bearer <JWT>
```

## Пример создания пользователя

```http
POST /api/admin/newUser
Authorization: Bearer <JWT>
Content-Type: application/json
```

```json
{
  "fullName": "Иванов Иван",
  "username": "Ivanov",
  "password": "password",
  "roleId": 2
}
```

Успешный ответ:

```http
201 Created
```

```json
{
  "id": 1,
  "username": "Ivanov"
}
```

## Пример работы с картами

Номер карты в API возвращается в замаскированном виде:

```text
**** **** **** 4567
```

Администратор может создавать карты и просматривать все карты. Пользователь может работать только со своими картами в соответствии с правилами доступа.

## Структура проекта

```text
src/
├── main/
│   ├── java/
│   │   └── com/example/bankcards/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── dto/
│   │       │   ├── request/
│   │       │   └── response/
│   │       ├── entity/
│   │       ├── enums/
│   │       ├── exception/
│   │       ├── repository/
│   │       ├── security/
│   │       ├── service/
│   │       └── util/
│   └── resources/
│       ├── db/
│       └── application.properties
└── test/
    └── java/
```

## CI/CD

Проект собирается через GitLab CI/CD.

Основные стадии:

```text
build
  ↓
test
  ↓
deploy
```

Сборка:

```bash
mvn -Dmaven.repo.local=.m2/repository clean package
```

Тесты:

```bash
mvn -Dmaven.repo.local=.m2/repository test
```

Docker image собирается на стадии deploy.

## Безопасность

- Пароли хранятся только в виде хеша.
- JWT используется для аутентификации.
- Доступ к операциям ограничивается ролями и владельцем карты.
- Полный номер карты не возвращается клиенту.
- Уникальность username обеспечивается ограничением PostgreSQL.


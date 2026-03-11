# 🏦 Bank Cards Management System

Полнофункциональная backend-система управления банковскими картами с аутентификацией, авторизацией и переводами между картами.

## 📋 Содержание

- [Возможности](#-возможности)
- [Технологический стек](#-технологический-стек)
- [Требования](#-требования)
- [Установка и запуск](#-установка-и-запуск)
- [API Документация](#-api-документация)
- [Архитектура](#-архитектура)
- [Безопасность](#-безопасность)
- [Тестирование](#-тестирование)

## ✨ Возможности

### Для пользователей (USER)
- ✅ Регистрация и аутентификация с JWT токенами
- ✅ Просмотр своих карт с пагинацией и фильтрацией
- ✅ Блокировка собственных карт
- ✅ Переводы между своими картами
- ✅ Просмотр истории транзакций
- ✅ Проверка баланса

### Для администраторов (ADMIN)
- ✅ Создание карт для пользователей
- ✅ Просмотр всех карт в системе
- ✅ Активация заблокированных карт
- ✅ Удаление карт
- ✅ Управление пользователями
- ✅ Просмотр всех транзакций

## 🛠 Технологический стек

- **Java 17+**
- **Spring Boot 3.2.0**
  - Spring Security (JWT Authentication)
  - Spring Data JPA
  - Spring Validation
- **PostgreSQL** - основная база данных
- **Liquibase** - миграции базы данных
- **Maven** - управление зависимостями
- **Docker & Docker Compose** - контейнеризация
- **Swagger/OpenAPI** - документация API
- **JUnit 5 & Mockito** - тестирование
- **Lombok** - уменьшение boilerplate кода

## 📦 Требования

- Java 17 или выше
- Maven 3.8+
- Docker и Docker Compose (для запуска в контейнерах)
- PostgreSQL 14+ (если запуск без Docker)

## 🚀 Установка и запуск

### Вариант 1: Запуск с Docker Compose (Рекомендуется)

1. **Клонируйте репозиторий:**
```bash
git clone <repository-url>
cd bankcards
```

2. **Запустите приложение:**
```bash
docker-compose up -d
```

Приложение будет доступно по адресу: `http://localhost:8080`

3. **Проверьте логи:**
```bash
docker-compose logs -f app
```

4. **Остановка:**
```bash
docker-compose down
```

### Вариант 2: Локальный запуск

1. **Установите PostgreSQL и создайте базу данных:**
```sql
CREATE DATABASE bankcards_db;
```

2. **Обновите конфигурацию в `application.yml`:**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bankcards_db
    username: your_username
    password: your_password
```

3. **Соберите проект:**
```bash
mvn clean package
```

4. **Запустите приложение:**
```bash
java -jar target/bankcards-1.0.0.jar
```

Или используйте Maven:
```bash
mvn spring-boot:run
```

## 📚 API Документация

### Swagger UI
После запуска приложения, документация доступна по адресу:
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/api-docs

### Основные эндпоинты

#### Аутентификация
```http
POST /api/auth/register - Регистрация нового пользователя
POST /api/auth/login - Вход в систему
```

#### Карты (для пользователей)
```http
GET /api/cards/my - Получить мои карты
GET /api/cards/{id} - Получить карту по ID
POST /api/cards/{id}/block - Заблокировать карту
```

#### Переводы
```http
POST /api/transfers - Выполнить перевод
GET /api/transfers/my - История моих переводов
GET /api/transfers/card/{cardId} - Переводы по конкретной карте
```

#### Администрирование
```http
POST /api/admin/cards - Создать карту
GET /api/admin/cards - Получить все карты
PUT /api/admin/cards/{id}/activate - Активировать карту
DELETE /api/admin/cards/{id} - Удалить карту
GET /api/admin/users - Получить всех пользователей
DELETE /api/admin/users/{id} - Удалить пользователя
```

### Примеры запросов

**Регистрация:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "securepass123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

**Вход:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "securepass123"
  }'
```

**Создание карты (ADMIN):**
```bash
curl -X POST http://localhost:8080/api/admin/cards \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "1234567890123456",
    "cardHolderName": "JOHN DOE",
    "expiryDate": "12/26",
    "cvv": "123",
    "initialBalance": 1000.00,
    "ownerId": 1
  }'
```

**Перевод между картами:**
```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fromCardId": 1,
    "toCardId": 2,
    "amount": 100.00,
    "description": "Personal transfer"
  }'
```

## 🏗 Архитектура

Проект следует архитектуре **слоистого приложения** (Layered Architecture):

```
┌─────────────────────────────────────┐
│       Controllers (REST API)        │
├─────────────────────────────────────┤
│          Services (Business)        │
├─────────────────────────────────────┤
│       Repositories (Data Access)    │
├─────────────────────────────────────┤
│          Entities (Domain)          │
└─────────────────────────────────────┘
```

### Структура пакетов:
```
com.example.bankcards/
├── config/           # Конфигурация (Security, OpenAPI)
├── controller/       # REST контроллеры
├── dto/             # Data Transfer Objects
├── entity/          # JPA сущности
├── exception/       # Пользовательские исключения
├── repository/      # Spring Data репозитории
├── security/        # JWT фильтры и сервисы
└── service/         # Бизнес-логика
```

## 🔒 Безопасность

### Шифрование данных
- **Номера карт:** Шифруются с помощью AES перед сохранением
- **CVV коды:** Также шифруются AES
- **Маскирование:** Номера карт отображаются как `**** **** **** 1234`

### Аутентификация
- **JWT токены** для stateless аутентификации
- **BCrypt** хеширование паролей
- Токены действительны 24 часа

### Авторизация
- **Role-Based Access Control (RBAC)**
- Роли: `USER`, `ADMIN`
- `@PreAuthorize` аннотации на уровне методов

### Валидация
- **Bean Validation** (JSR-303) для входящих данных
- Проверка владения картами перед операциями
- Проверка состояния карт (активна, заблокирована, истекла)

## 🧪 Тестирование

### Запуск тестов:
```bash
mvn test
```

### Покрытие кода:
```bash
mvn clean verify
```

### Типы тестов:
- **Unit тесты** - сервисы и бизнес-логика
- **Integration тесты** - полный цикл работы с БД
- **Mock тесты** - изолированное тестирование

### Примеры тестовых сценариев:
- ✅ Создание карты с валидными данными
- ✅ Блокировка карты владельцем
- ✅ Перевод с проверкой баланса
- ✅ Обработка недостаточного баланса
- ✅ Шифрование и дешифрование данных

## 📊 База данных

### ER-диаграмма:
```
Users (1) ──────< (N) Cards
                      │
                      │ (1)
                      │
                      ▼
                  Transactions (N)
                      │
                      │ (1)
                      │
                      ▼
                    Cards
```

### Таблицы:
- `users` - Пользователи системы
- `user_roles` - Роли пользователей
- `cards` - Банковские карты
- `transactions` - История переводов

### Миграции:
Liquibase автоматически применяет миграции при запуске.
Файлы миграций находятся в `src/main/resources/db/changelog/`

## 🔧 Конфигурация

### Переменные окружения:
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/bankcards_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
JWT_SECRET=your-secret-key-here
ENCRYPTION_KEY=your-encryption-key-here
```

### Настройки в application.yml:
- Подключение к БД
- JWT параметры (secret, expiration)
- Ключ шифрования
- Swagger настройки
- Логирование

## 📈 Мониторинг и логирование

- **Spring Boot Actuator** готов к использованию
- **Логи** в stdout для Docker
- **Уровни логирования** настраиваемые в application.yml

## 🤝 Вклад в проект

1. Fork репозитория
2. Создайте feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit изменения (`git commit -m 'Add some AmazingFeature'`)
4. Push в branch (`git push origin feature/AmazingFeature`)
5. Откройте Pull Request

## 📝 Лицензия

MIT License - смотрите [LICENSE](LICENSE) для деталей

## 👥 Контакты

- Email: dev@bankcards.com
- Документация: http://localhost:8080/swagger-ui.html

---

**Сделано с ❤️ для безопасного управления банковскими картами**

# 🚀 Руководство по развертыванию Bank Cards Management System

## 📋 Содержание
1. [Требования к системе](#требования-к-системе)
2. [Локальное развертывание](#локальное-развертывание)
3. [Развертывание с Docker](#развертывание-с-docker)
4. [Настройка production окружения](#настройка-production-окружения)
5. [Проверка работоспособности](#проверка-работоспособности)
6. [Устранение неполадок](#устранение-неполадок)

---

## Требования к системе

### Минимальные требования:
- **CPU:** 2 ядра
- **RAM:** 2 GB
- **Disk:** 10 GB свободного места
- **OS:** Linux, macOS, или Windows с WSL2

### Программное обеспечение:
- **Java:** 17 или выше
- **Maven:** 3.8+
- **Docker:** 20.10+ (опционально)
- **Docker Compose:** 2.0+ (опционально)
- **PostgreSQL:** 14+ (если без Docker)

---

## Локальное развертывание

### Шаг 1: Установка PostgreSQL

#### Ubuntu/Debian:
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

#### macOS (с Homebrew):
```bash
brew install postgresql@14
brew services start postgresql@14
```

#### Windows:
Скачайте установщик с [официального сайта PostgreSQL](https://www.postgresql.org/download/windows/)

### Шаг 2: Создание базы данных

```bash
# Войдите в PostgreSQL
sudo -u postgres psql

# Создайте базу данных
CREATE DATABASE bankcards_db;

# Создайте пользователя (опционально)
CREATE USER bankcards_user WITH PASSWORD 'secure_password';
GRANT ALL PRIVILEGES ON DATABASE bankcards_db TO bankcards_user;

# Выйдите
\q
```

### Шаг 3: Клонирование репозитория

```bash
git clone https://github.com/your-repo/bankcards.git
cd bankcards
```

### Шаг 4: Настройка конфигурации

Создайте файл `src/main/resources/application-local.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bankcards_db
    username: bankcards_user
    password: secure_password

jwt:
  secret: YOUR_STRONG_SECRET_KEY_HERE_MIN_256_BITS
  expiration: 86400000

encryption:
  secret-key: YOUR_ENCRYPTION_KEY_HERE
```

### Шаг 5: Сборка проекта

```bash
mvn clean package -DskipTests
```

### Шаг 6: Запуск приложения

```bash
# С профилем local
java -jar target/bankcards-1.0.0.jar --spring.profiles.active=local

# Или через Maven
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

---

## Развертывание с Docker

### Шаг 1: Установка Docker и Docker Compose

#### Ubuntu:
```bash
# Установка Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Установка Docker Compose
sudo apt install docker-compose-plugin

# Добавьте пользователя в группу docker
sudo usermod -aG docker $USER
newgrp docker
```

#### macOS:
Скачайте [Docker Desktop for Mac](https://www.docker.com/products/docker-desktop)

#### Windows:
Скачайте [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop)

### Шаг 2: Клонирование и запуск

```bash
# Клонируйте репозиторий
git clone https://github.com/your-repo/bankcards.git
cd bankcards

# Создайте .env файл (опционально)
cat > .env << EOF
POSTGRES_DB=bankcards_db
POSTGRES_USER=postgres
POSTGRES_PASSWORD=secure_postgres_password
JWT_SECRET=your_jwt_secret_key_here
ENCRYPTION_KEY=your_encryption_key_here
EOF

# Запустите с Docker Compose
docker-compose up -d
```

### Шаг 3: Проверка запуска

```bash
# Проверьте статус контейнеров
docker-compose ps

# Посмотрите логи
docker-compose logs -f app

# Проверьте доступность API
curl http://localhost:8080/api-docs
```

---

## Настройка production окружения

### 1. Безопасность

#### Создайте надежные секреты:

```bash
# Генерация JWT secret (256 бит)
openssl rand -base64 32

# Генерация encryption key
openssl rand -base64 32
```

#### Обновите application-prod.yml:

```yaml
spring:
  datasource:
    url: ${DATABASE_URL}
    username: ${DATABASE_USERNAME}
    password: ${DATABASE_PASSWORD}
  
  jpa:
    show-sql: false
    hibernate:
      ddl-auto: validate

jwt:
  secret: ${JWT_SECRET}
  expiration: 3600000  # 1 час для production

encryption:
  secret-key: ${ENCRYPTION_KEY}

server:
  port: 8080
  error:
    include-message: never
    include-binding-errors: never

logging:
  level:
    root: WARN
    com.example.bankcards: INFO
```

### 2. Настройка PostgreSQL для production

```sql
-- Создайте выделенного пользователя
CREATE USER bankcards_prod WITH ENCRYPTED PASSWORD 'very_strong_password';
CREATE DATABASE bankcards_prod OWNER bankcards_prod;

-- Ограничьте права
REVOKE ALL ON DATABASE bankcards_prod FROM PUBLIC;
GRANT CONNECT ON DATABASE bankcards_prod TO bankcards_prod;
```

### 3. Настройка Nginx (опционально)

```nginx
server {
    listen 80;
    server_name api.yourdomain.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### 4. Настройка SSL с Let's Encrypt

```bash
# Установите certbot
sudo apt install certbot python3-certbot-nginx

# Получите сертификат
sudo certbot --nginx -d api.yourdomain.com

# Автообновление
sudo certbot renew --dry-run
```

### 5. Systemd сервис (для запуска без Docker)

Создайте `/etc/systemd/system/bankcards.service`:

```ini
[Unit]
Description=Bank Cards Management Service
After=postgresql.service

[Service]
Type=simple
User=bankcards
WorkingDirectory=/opt/bankcards
ExecStart=/usr/bin/java -jar bankcards-1.0.0.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

Environment="JAVA_OPTS=-Xmx1024m -Xms512m"
Environment="DATABASE_URL=jdbc:postgresql://localhost:5432/bankcards_prod"
Environment="DATABASE_USERNAME=bankcards_prod"
Environment="DATABASE_PASSWORD=your_password"
Environment="JWT_SECRET=your_jwt_secret"
Environment="ENCRYPTION_KEY=your_encryption_key"

[Install]
WantedBy=multi-user.target
```

Активация:
```bash
sudo systemctl daemon-reload
sudo systemctl enable bankcards
sudo systemctl start bankcards
sudo systemctl status bankcards
```

---

## Проверка работоспособности

### 1. Health Check

```bash
# Проверка доступности
curl http://localhost:8080/api-docs

# Ожидаемый ответ: JSON с документацией API
```

### 2. Тестовые запросы

```bash
# Регистрация пользователя
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "test123",
    "firstName": "Test",
    "lastName": "User"
  }'

# Вход
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "test123"
  }'
```

### 3. Мониторинг логов

```bash
# Для Docker
docker-compose logs -f app

# Для systemd
sudo journalctl -u bankcards -f

# Для локального запуска
tail -f logs/application.log
```

### 4. Проверка базы данных

```bash
# Подключение к PostgreSQL
docker exec -it bankcards-postgres psql -U postgres -d bankcards_db

# Или локально
psql -U bankcards_user -d bankcards_db

# Проверьте таблицы
\dt

# Проверьте пользователей
SELECT * FROM users;
```

---

## Устранение неполадок

### Проблема: Приложение не запускается

**Решение:**
```bash
# Проверьте логи
docker-compose logs app

# Проверьте доступность PostgreSQL
docker-compose ps postgres

# Проверьте переменные окружения
docker-compose config
```

### Проблема: Ошибка подключения к БД

**Решение:**
```bash
# Проверьте, что PostgreSQL запущен
docker ps | grep postgres

# Проверьте connectivity
docker exec bankcards-app ping postgres

# Проверьте credentials в application.yml
```

### Проблема: JWT токен не работает

**Решение:**
1. Проверьте, что JWT_SECRET установлен
2. Убедитесь, что токен в формате `Bearer TOKEN`
3. Проверьте срок действия токена

### Проблема: Liquibase ошибки миграции

**Решение:**
```bash
# Очистите и пересоздайте БД
docker-compose down -v
docker-compose up -d

# Или вручную
psql -U postgres -c "DROP DATABASE bankcards_db;"
psql -U postgres -c "CREATE DATABASE bankcards_db;"
```

### Проблема: Порт 8080 уже занят

**Решение:**
```bash
# Найдите процесс
lsof -i :8080

# Убейте процесс
kill -9 <PID>

# Или измените порт в docker-compose.yml
ports:
  - "8081:8080"
```

---

## 📊 Мониторинг и масштабирование

### Мониторинг с Prometheus (опционально)

Добавьте в `pom.xml`:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Metrics доступны на: `http://localhost:8080/actuator/prometheus`

### Горизонтальное масштабирование

Для масштабирования запустите несколько экземпляров за load balancer (Nginx, HAProxy):

```yaml
# docker-compose-scaled.yml
services:
  app:
    deploy:
      replicas: 3
  
  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
    depends_on:
      - app
```

---

## 🔐 Бэкап и восстановление

### Создание бэкапа БД:

```bash
# С Docker
docker exec bankcards-postgres pg_dump -U postgres bankcards_db > backup.sql

# Локально
pg_dump -U bankcards_user bankcards_db > backup.sql
```

### Восстановление:

```bash
# С Docker
docker exec -i bankcards-postgres psql -U postgres bankcards_db < backup.sql

# Локально
psql -U bankcards_user bankcards_db < backup.sql
```

---

**Готово! 🎉 Ваше приложение развернуто и готово к использованию.**

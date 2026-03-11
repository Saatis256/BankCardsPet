# API Examples - Bank Cards Management System

## 📌 Содержание
1. [Аутентификация](#аутентификация)
2. [Управление картами (USER)](#управление-картами-user)
3. [Переводы](#переводы)
4. [Администрирование](#администрирование)

---

## Аутентификация

### 1. Регистрация нового пользователя

**Request:**
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "ivan_petrov",
  "email": "ivan@example.com",
  "password": "secure123",
  "firstName": "Иван",
  "lastName": "Петров"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "ivan_petrov",
  "roles": ["USER"]
}
```

### 2. Вход в систему

**Request:**
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "ivan_petrov",
  "password": "secure123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "ivan_petrov",
  "roles": ["USER"]
}
```

---

## Управление картами (USER)

### 3. Получить свои карты с пагинацией

**Request:**
```bash
GET http://localhost:8080/api/cards/my?page=0&size=10&status=ACTIVE
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "maskedNumber": "**** **** **** 1234",
      "cardHolderName": "IVAN PETROV",
      "expiryDate": "2026-12-31",
      "status": "ACTIVE",
      "balance": 15000.50,
      "ownerUsername": "ivan_petrov",
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-15T10:30:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 1,
  "totalPages": 1
}
```

### 4. Получить карту по ID

**Request:**
```bash
GET http://localhost:8080/api/cards/1
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response (200 OK):**
```json
{
  "id": 1,
  "maskedNumber": "**** **** **** 1234",
  "cardHolderName": "IVAN PETROV",
  "expiryDate": "2026-12-31",
  "status": "ACTIVE",
  "balance": 15000.50,
  "ownerUsername": "ivan_petrov",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### 5. Заблокировать свою карту

**Request:**
```bash
POST http://localhost:8080/api/cards/1/block
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response (200 OK):**
```json
{
  "id": 1,
  "maskedNumber": "**** **** **** 1234",
  "cardHolderName": "IVAN PETROV",
  "expiryDate": "2026-12-31",
  "status": "BLOCKED",
  "balance": 15000.50,
  "ownerUsername": "ivan_petrov",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-20T14:45:00"
}
```

---

## Переводы

### 6. Выполнить перевод между своими картами

**Request:**
```bash
POST http://localhost:8080/api/transfers
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
  "fromCardId": 1,
  "toCardId": 2,
  "amount": 500.00,
  "description": "Перевод на накопительную карту"
}
```

**Response (200 OK):**
```json
{
  "id": 10,
  "fromCardMaskedNumber": "**** **** **** 1234",
  "toCardMaskedNumber": "**** **** **** 5678",
  "amount": 500.00,
  "status": "COMPLETED",
  "description": "Перевод на накопительную карту",
  "createdAt": "2024-01-20T15:30:00"
}
```

**Error Response (400 Bad Request) - Недостаточно средств:**
```json
{
  "timestamp": "2024-01-20T15:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Insufficient balance on source card"
}
```

### 7. Получить историю своих переводов

**Request:**
```bash
GET http://localhost:8080/api/transfers/my?page=0&size=20
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 10,
      "fromCardMaskedNumber": "**** **** **** 1234",
      "toCardMaskedNumber": "**** **** **** 5678",
      "amount": 500.00,
      "status": "COMPLETED",
      "description": "Перевод на накопительную карту",
      "createdAt": "2024-01-20T15:30:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1
}
```

### 8. Получить переводы по конкретной карте

**Request:**
```bash
GET http://localhost:8080/api/transfers/card/1?page=0&size=10
Authorization: Bearer YOUR_JWT_TOKEN
```

---

## Администрирование

### 9. Создать карту для пользователя (ADMIN)

**Request:**
```bash
POST http://localhost:8080/api/admin/cards
Authorization: Bearer ADMIN_JWT_TOKEN
Content-Type: application/json

{
  "cardNumber": "4532123456789012",
  "cardHolderName": "IVAN PETROV",
  "expiryDate": "12/26",
  "cvv": "456",
  "initialBalance": 10000.00,
  "ownerId": 2
}
```

**Response (201 Created):**
```json
{
  "id": 3,
  "maskedNumber": "**** **** **** 9012",
  "cardHolderName": "IVAN PETROV",
  "expiryDate": "2026-12-31",
  "status": "ACTIVE",
  "balance": 10000.00,
  "ownerUsername": "ivan_petrov",
  "createdAt": "2024-01-20T16:00:00",
  "updatedAt": "2024-01-20T16:00:00"
}
```

### 10. Получить все карты в системе (ADMIN)

**Request:**
```bash
GET http://localhost:8080/api/admin/cards?page=0&size=20&status=ACTIVE
Authorization: Bearer ADMIN_JWT_TOKEN
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "maskedNumber": "**** **** **** 1234",
      "cardHolderName": "IVAN PETROV",
      "expiryDate": "2026-12-31",
      "status": "ACTIVE",
      "balance": 14500.50,
      "ownerUsername": "ivan_petrov",
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-20T15:30:00"
    },
    {
      "id": 2,
      "maskedNumber": "**** **** **** 5678",
      "cardHolderName": "IVAN PETROV",
      "expiryDate": "2027-06-30",
      "status": "ACTIVE",
      "balance": 500.00,
      "ownerUsername": "ivan_petrov",
      "createdAt": "2024-01-16T11:00:00",
      "updatedAt": "2024-01-20T15:30:00"
    }
  ],
  "totalElements": 2,
  "totalPages": 1
}
```

### 11. Активировать заблокированную карту (ADMIN)

**Request:**
```bash
PUT http://localhost:8080/api/admin/cards/1/activate
Authorization: Bearer ADMIN_JWT_TOKEN
```

**Response (200 OK):**
```json
{
  "id": 1,
  "maskedNumber": "**** **** **** 1234",
  "cardHolderName": "IVAN PETROV",
  "expiryDate": "2026-12-31",
  "status": "ACTIVE",
  "balance": 14500.50,
  "ownerUsername": "ivan_petrov",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-20T16:15:00"
}
```

### 12. Удалить карту (ADMIN)

**Request:**
```bash
DELETE http://localhost:8080/api/admin/cards/3
Authorization: Bearer ADMIN_JWT_TOKEN
```

**Response (204 No Content)**

### 13. Получить всех пользователей (ADMIN)

**Request:**
```bash
GET http://localhost:8080/api/admin/users
Authorization: Bearer ADMIN_JWT_TOKEN
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "username": "admin",
    "email": "admin@bankcards.com",
    "firstName": "Admin",
    "lastName": "User",
    "roles": ["ADMIN", "USER"],
    "enabled": true,
    "createdAt": "2024-01-01T00:00:00",
    "updatedAt": "2024-01-01T00:00:00"
  },
  {
    "id": 2,
    "username": "ivan_petrov",
    "email": "ivan@example.com",
    "firstName": "Иван",
    "lastName": "Петров",
    "roles": ["USER"],
    "enabled": true,
    "createdAt": "2024-01-20T14:00:00",
    "updatedAt": "2024-01-20T14:00:00"
  }
]
```

### 14. Удалить пользователя (ADMIN)

**Request:**
```bash
DELETE http://localhost:8080/api/admin/users/2
Authorization: Bearer ADMIN_JWT_TOKEN
```

**Response (204 No Content)**

---

## 🔐 Примечания по безопасности

1. **JWT Token** должен быть включен в заголовок Authorization для всех защищенных эндпоинтов
2. **Формат токена:** `Bearer YOUR_JWT_TOKEN`
3. **Время жизни токена:** 24 часа
4. **Номера карт** всегда зашифрованы в БД
5. **CVV коды** никогда не возвращаются в ответах API

## 🚫 Примеры ошибок

### Неавторизованный доступ (401)
```json
{
  "timestamp": "2024-01-20T15:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource"
}
```

### Доступ запрещен (403)
```json
{
  "timestamp": "2024-01-20T15:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "You don't have access to this card"
}
```

### Ресурс не найден (404)
```json
{
  "timestamp": "2024-01-20T15:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Card not found with id: 999"
}
```

### Ошибка валидации (400)
```json
{
  "timestamp": "2024-01-20T15:30:00",
  "status": 400,
  "errors": {
    "cardNumber": "Card number must be 16 digits",
    "expiryDate": "Expiry date must be in MM/YY format"
  }
}
```

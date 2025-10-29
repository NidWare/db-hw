# Cassandra Online Store

Интернет-магазин на базе Apache Cassandra с HTTP API.

## Запуск проекта

```bash
docker compose up -d --build
```

Приложение будет доступно на `http://localhost:7000`

## Остановка

```bash
docker compose down
```

## Конфигурация

Файл `config.properties`:
```properties
contactpoint: cassandra
user: cassandra
password: cassandra
keyspace: online_store
```

Формат:
- `contactpoint` - IP или FQDN узлов Cassandra (через запятую для нескольких)
- `user` - имя пользователя
- `password` - пароль
- `keyspace` - название keyspace

## HTTP API Endpoints

### 1. GET /get/card
Получить карточку товара по ID

**Параметры:** `id` (UUID)

**Пример:**
```bash
curl "http://localhost:7000/get/card?id=550e8400-e29b-41d4-a716-446655440000"
```

### 2. GET /get/review
Получить отзыв по ID

**Параметры:** `id` (UUID)

**Пример:**
```bash
curl "http://localhost:7000/get/review?id=660e8400-e29b-41d4-a716-446655440001"
```

### 3. GET /list/reviews
Список отзывов для товара

**Параметры:** `card_id` (UUID)

**Пример:**
```bash
curl "http://localhost:7000/list/reviews?card_id=550e8400-e29b-41d4-a716-446655440000"
```

### 4. GET /list/cards
Список всех карточек товаров

**Пример:**
```bash
curl "http://localhost:7000/list/cards"
```

### 5. POST /put/card
Создать или обновить карточку товара

**Body (JSON):**
```json
{
  "name": "iPhone 15 Pro",
  "description": "Latest smartphone",
  "photoUrl": "https://example.com/photo.jpg",
  "prices": {
    "RUB": 99990.00,
    "USD": 999.00
  }
}
```

**Пример:**
```bash
curl -X POST http://localhost:7000/put/card \
  -H "Content-Type: application/json" \
  -d '{
    "name": "iPhone 15 Pro",
    "description": "Latest smartphone",
    "photoUrl": "https://example.com/photo.jpg",
    "prices": {"RUB": 99990, "USD": 999}
  }'
```

### 6. POST /put/review
Создать отзыв

**Body (JSON):**
```json
{
  "cardId": "550e8400-e29b-41d4-a716-446655440000",
  "text": "Отличный товар!",
  "mediaUrls": ["https://example.com/photo.jpg"]
}
```

**Пример:**
```bash
curl -X POST http://localhost:7000/put/review \
  -H "Content-Type: application/json" \
  -d '{
    "cardId": "550e8400-e29b-41d4-a716-446655440000",
    "text": "Отличный товар!",
    "mediaUrls": ["https://example.com/photo.jpg"]
  }'
```

## Сборка без Docker

```bash
mvn clean package
java -jar target/cassandra-store-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Параметры:
- `--config <path>` - путь к config.properties
- `--port <port>` - порт HTTP сервера (по умолчанию 7000)

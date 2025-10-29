# Cassandra Online Store

## Запуск

```bash
docker compose up -d --build
```

Приложение доступно на `http://localhost:8080`

## Остановка

```bash
docker compose down
```

## HTTP API

### 1. GET /get/card
```bash
curl "http://localhost:8080/get/card?id=<UUID>"
```

### 2. GET /get/review  
```bash
curl "http://localhost:8080/get/review?id=<UUID>"
```

### 3. GET /list/reviews
```bash
curl "http://localhost:8080/list/reviews?card_id=<UUID>"
```

### 4. GET /list/cards
```bash
curl "http://localhost:8080/list/cards"
```

### 5. POST /put/card
```bash
curl -X POST http://localhost:8080/put/card \
  -H "Content-Type: application/json" \
  -d '{
    "name": "iPhone 15",
    "description": "Smartphone",
    "photoUrl": "https://example.com/photo.jpg",
    "prices": {"RUB": 99990, "USD": 999}
  }'
```

### 6. POST /put/review
```bash
curl -X POST http://localhost:8080/put/review \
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
- `--config <path>` - путь к config файлу (по умолчанию config.properties)
- `--port <port>` - порт HTTP сервера (по умолчанию 7000)

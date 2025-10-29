-- Cassandra Schema for Online Store
-- Подзадача 1: Схема данных для товаров и отзывов

-- Таблица для карточек товаров
-- Оптимизирована для чтения по ID товара и списка всех товаров
CREATE TABLE IF NOT EXISTS cards (
    card_id UUID PRIMARY KEY,
    name TEXT,
    description TEXT,
    photo_url TEXT,
    prices MAP<TEXT, DECIMAL>,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Таблица для отзывов
-- Оптимизирована для чтения отзывов по ID товара
CREATE TABLE IF NOT EXISTS reviews (
    review_id UUID,
    card_id UUID,
    text TEXT,
    media_urls LIST<TEXT>,
    created_at TIMESTAMP,
    PRIMARY KEY (card_id, review_id)
) WITH CLUSTERING ORDER BY (review_id DESC);

-- Дополнительная таблица для получения отзыва по ID
-- Позволяет получить конкретный отзыв без знания card_id
CREATE TABLE IF NOT EXISTS reviews_by_id (
    review_id UUID PRIMARY KEY,
    card_id UUID,
    text TEXT,
    media_urls LIST<TEXT>,
    created_at TIMESTAMP
);

-- Материализованное представление для эффективного получения всех карточек
-- Cassandra требует материализованные представления для альтернативных запросов
CREATE MATERIALIZED VIEW IF NOT EXISTS cards_by_creation AS
    SELECT card_id, name, description, photo_url, prices, created_at, updated_at
    FROM cards
    WHERE created_at IS NOT NULL AND card_id IS NOT NULL
    PRIMARY KEY (created_at, card_id)
    WITH CLUSTERING ORDER BY (card_id ASC);


package ru.db.homework.dao;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.*;
import ru.db.homework.config.CassandraConfig;
import ru.db.homework.model.Card;
import ru.db.homework.model.Review;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.*;

public class CassandraDAO {
    private final CqlSession session;
    private final String keyspace;

    private PreparedStatement insertCardStmt;
    private PreparedStatement selectCardStmt;
    private PreparedStatement selectAllCardsStmt;
    private PreparedStatement insertReviewStmt;
    private PreparedStatement insertReviewByIdStmt;
    private PreparedStatement selectReviewStmt;
    private PreparedStatement selectReviewsByCardStmt;
    private PreparedStatement deleteReviewStmt;
    private PreparedStatement deleteReviewByIdStmt;

    public CassandraDAO(CassandraConfig config) {
        List<InetSocketAddress> contactPoints = new ArrayList<>();
        for (String cp : config.getContactPoints()) {
            contactPoints.add(new InetSocketAddress(cp, 9042));
        }

        this.keyspace = config.getKeyspace();

        this.session = CqlSession.builder()
                .addContactPoints(contactPoints)
                .withAuthCredentials(config.getUser(), config.getPassword())
                .withLocalDatacenter("datacenter1")
                .build();

        createKeyspaceIfNotExists();
        createTablesIfNotExist();
        prepareStatements();
    }

    private void createKeyspaceIfNotExists() {
        String createKeyspace = "CREATE KEYSPACE IF NOT EXISTS " + keyspace +
                " WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1}";
        session.execute(createKeyspace);
        session.execute("USE " + keyspace);
    }

    private void createTablesIfNotExist() {
        String createCardsTable = "CREATE TABLE IF NOT EXISTS cards (" +
                "card_id UUID PRIMARY KEY, " +
                "name TEXT, " +
                "description TEXT, " +
                "photo_url TEXT, " +
                "prices MAP<TEXT, DECIMAL>, " +
                "created_at TIMESTAMP, " +
                "updated_at TIMESTAMP" +
                ")";
        session.execute(createCardsTable);

        String createReviewsTable = "CREATE TABLE IF NOT EXISTS reviews (" +
                "review_id UUID, " +
                "card_id UUID, " +
                "text TEXT, " +
                "media_urls LIST<TEXT>, " +
                "created_at TIMESTAMP, " +
                "PRIMARY KEY (card_id, review_id)" +
                ") WITH CLUSTERING ORDER BY (review_id DESC)";
        session.execute(createReviewsTable);

        String createReviewsByIdTable = "CREATE TABLE IF NOT EXISTS reviews_by_id (" +
                "review_id UUID PRIMARY KEY, " +
                "card_id UUID, " +
                "text TEXT, " +
                "media_urls LIST<TEXT>, " +
                "created_at TIMESTAMP" +
                ")";
        session.execute(createReviewsByIdTable);
    }

    private void prepareStatements() {
        insertCardStmt = session.prepare(
                "INSERT INTO cards (card_id, name, description, photo_url, prices, created_at, updated_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)"
        );

        selectCardStmt = session.prepare(
                "SELECT * FROM cards WHERE card_id = ?"
        );

        selectAllCardsStmt = session.prepare(
                "SELECT * FROM cards"
        );

        insertReviewStmt = session.prepare(
                "INSERT INTO reviews (review_id, card_id, text, media_urls, created_at) " +
                        "VALUES (?, ?, ?, ?, ?)"
        );

        insertReviewByIdStmt = session.prepare(
                "INSERT INTO reviews_by_id (review_id, card_id, text, media_urls, created_at) " +
                        "VALUES (?, ?, ?, ?, ?)"
        );

        selectReviewStmt = session.prepare(
                "SELECT * FROM reviews_by_id WHERE review_id = ?"
        );

        selectReviewsByCardStmt = session.prepare(
                "SELECT * FROM reviews WHERE card_id = ?"
        );

        deleteReviewStmt = session.prepare(
                "DELETE FROM reviews WHERE card_id = ? AND review_id = ?"
        );

        deleteReviewByIdStmt = session.prepare(
                "DELETE FROM reviews_by_id WHERE review_id = ?"
        );
    }

    public void insertCard(Card card) {
        if (card.getCardId() == null) {
            card.setCardId(UUID.randomUUID());
        }
        long now = Instant.now().toEpochMilli();
        if (card.getCreatedAt() == null) {
            card.setCreatedAt(now);
        }
        card.setUpdatedAt(now);

        session.execute(insertCardStmt.bind(
                card.getCardId(),
                card.getName(),
                card.getDescription(),
                card.getPhotoUrl(),
                card.getPrices(),
                Instant.ofEpochMilli(card.getCreatedAt()),
                Instant.ofEpochMilli(card.getUpdatedAt())
        ));
    }

    public Card getCard(UUID cardId) {
        Row row = session.execute(selectCardStmt.bind(cardId)).one();
        if (row == null) {
            return null;
        }
        return mapRowToCard(row);
    }

    public List<Card> getAllCards() {
        ResultSet rs = session.execute(selectAllCardsStmt.bind());
        List<Card> cards = new ArrayList<>();
        for (Row row : rs) {
            cards.add(mapRowToCard(row));
        }
        return cards;
    }

    public void insertReview(Review review) {
        if (review.getReviewId() == null) {
            review.setReviewId(UUID.randomUUID());
        }
        long now = Instant.now().toEpochMilli();
        if (review.getCreatedAt() == null) {
            review.setCreatedAt(now);
        }

        Instant createdAtInstant = Instant.ofEpochMilli(review.getCreatedAt());

        session.execute(insertReviewStmt.bind(
                review.getReviewId(),
                review.getCardId(),
                review.getText(),
                review.getMediaUrls(),
                createdAtInstant
        ));

        session.execute(insertReviewByIdStmt.bind(
                review.getReviewId(),
                review.getCardId(),
                review.getText(),
                review.getMediaUrls(),
                createdAtInstant
        ));
    }

    public Review getReview(UUID reviewId) {
        Row row = session.execute(selectReviewStmt.bind(reviewId)).one();
        if (row == null) {
            return null;
        }
        return mapRowToReview(row);
    }

    public List<Review> getReviewsByCard(UUID cardId) {
        ResultSet rs = session.execute(selectReviewsByCardStmt.bind(cardId));
        List<Review> reviews = new ArrayList<>();
        for (Row row : rs) {
            reviews.add(mapRowToReview(row));
        }
        return reviews;
    }

    public void deleteReview(UUID reviewId, UUID cardId) {
        session.execute(deleteReviewStmt.bind(cardId, reviewId));
        session.execute(deleteReviewByIdStmt.bind(reviewId));
    }

    private Card mapRowToCard(Row row) {
        Instant createdAt = row.getInstant("created_at");
        Instant updatedAt = row.getInstant("updated_at");
        return new Card(
                row.getUuid("card_id"),
                row.getString("name"),
                row.getString("description"),
                row.getString("photo_url"),
                row.getMap("prices", String.class, BigDecimal.class),
                createdAt != null ? createdAt.toEpochMilli() : null,
                updatedAt != null ? updatedAt.toEpochMilli() : null
        );
    }

    private Review mapRowToReview(Row row) {
        Instant createdAt = row.getInstant("created_at");
        return new Review(
                row.getUuid("review_id"),
                row.getUuid("card_id"),
                row.getString("text"),
                row.getList("media_urls", String.class),
                createdAt != null ? createdAt.toEpochMilli() : null
        );
    }

    public void close() {
        if (session != null) {
            session.close();
        }
    }
}

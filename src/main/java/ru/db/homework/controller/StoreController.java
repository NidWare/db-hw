package ru.db.homework.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.db.homework.dao.CassandraDAO;
import ru.db.homework.model.Card;
import ru.db.homework.model.Review;

import java.util.List;
import java.util.UUID;

public class StoreController {
    private final CassandraDAO dao;
    private final Gson gson;

    public StoreController(CassandraDAO dao) {
        this.dao = dao;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void setupRoutes(Javalin app) {
        app.get("/get/card", this::getCard);
        app.get("/get/review", this::getReview);
        app.get("/list/reviews", this::listReviews);
        app.get("/list/cards", this::listCards);
        app.post("/put/card", this::putCard);
        app.post("/put/review", this::putReview);
        app.delete("/delete/review", this::deleteReview);
        app.get("/health", ctx -> ctx.json(new HealthResponse("OK")));
    }

    private void getCard(Context ctx) {
        try {
            String idParam = ctx.queryParam("id");
            if (idParam == null || idParam.isEmpty()) {
                ctx.status(400).json(new ErrorResponse("Parameter 'id' is required"));
                return;
            }

            UUID cardId = UUID.fromString(idParam);
            Card card = dao.getCard(cardId);

            if (card == null) {
                ctx.status(404).json(new ErrorResponse("Card not found"));
                return;
            }

            ctx.json(card);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(new ErrorResponse("Invalid UUID format: " + e.getMessage()));
        } catch (Exception e) {
            ctx.status(500).json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private void getReview(Context ctx) {
        try {
            String idParam = ctx.queryParam("id");
            if (idParam == null || idParam.isEmpty()) {
                ctx.status(400).json(new ErrorResponse("Parameter 'id' is required"));
                return;
            }

            UUID reviewId = UUID.fromString(idParam);
            Review review = dao.getReview(reviewId);

            if (review == null) {
                ctx.status(404).json(new ErrorResponse("Review not found"));
                return;
            }

            ctx.json(review);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(new ErrorResponse("Invalid UUID format: " + e.getMessage()));
        } catch (Exception e) {
            ctx.status(500).json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private void listReviews(Context ctx) {
        try {
            String cardIdParam = ctx.queryParam("card_id");
            if (cardIdParam == null || cardIdParam.isEmpty()) {
                ctx.status(400).json(new ErrorResponse("Parameter 'card_id' is required"));
                return;
            }

            UUID cardId = UUID.fromString(cardIdParam);
            List<Review> reviews = dao.getReviewsByCard(cardId);

            ctx.json(reviews);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(new ErrorResponse("Invalid UUID format: " + e.getMessage()));
        } catch (Exception e) {
            ctx.status(500).json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private void listCards(Context ctx) {
        try {
            List<Card> cards = dao.getAllCards();
            ctx.json(cards);
        } catch (Exception e) {
            ctx.status(500).json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private void putCard(Context ctx) {
        try {
            Card card = gson.fromJson(ctx.body(), Card.class);
            
            if (card == null) {
                ctx.status(400).json(new ErrorResponse("Request body is required"));
                return;
            }

            if (card.getName() == null || card.getName().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("Field 'name' is required"));
                return;
            }

            dao.insertCard(card);
            ctx.status(201).json(card);
        } catch (Exception e) {
            ctx.status(500).json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private void putReview(Context ctx) {
        try {
            Review review = gson.fromJson(ctx.body(), Review.class);

            if (review == null) {
                ctx.status(400).json(new ErrorResponse("Request body is required"));
                return;
            }

            if (review.getCardId() == null) {
                ctx.status(400).json(new ErrorResponse("Field 'cardId' is required"));
                return;
            }

            if (review.getText() == null || review.getText().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("Field 'text' is required"));
                return;
            }

            dao.insertReview(review);
            ctx.status(201).json(review);
        } catch (Exception e) {
            ctx.status(500).json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private void deleteReview(Context ctx) {
        try {
            String idParam = ctx.queryParam("id");
            String cardIdParam = ctx.queryParam("card_id");

            if (idParam == null || idParam.isEmpty()) {
                ctx.status(400).json(new ErrorResponse("Parameter 'id' is required"));
                return;
            }

            if (cardIdParam == null || cardIdParam.isEmpty()) {
                ctx.status(400).json(new ErrorResponse("Parameter 'card_id' is required"));
                return;
            }

            UUID reviewId = UUID.fromString(idParam);
            UUID cardId = UUID.fromString(cardIdParam);

            dao.deleteReview(reviewId, cardId);
            ctx.status(204);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(new ErrorResponse("Invalid UUID format: " + e.getMessage()));
        } catch (Exception e) {
            ctx.status(500).json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    static class ErrorResponse {
        private final String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }
    }

    static class HealthResponse {
        private final String status;

        public HealthResponse(String status) {
            this.status = status;
        }

        public String getStatus() {
            return status;
        }
    }
}

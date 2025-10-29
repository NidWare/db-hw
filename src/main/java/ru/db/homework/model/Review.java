package ru.db.homework.model;

import java.util.List;
import java.util.UUID;

public class Review {
    private UUID reviewId;
    private UUID cardId;
    private String text;
    private List<String> mediaUrls;
    private Long createdAt;

    public Review() {
    }

    public Review(UUID reviewId, UUID cardId, String text, List<String> mediaUrls, Long createdAt) {
        this.reviewId = reviewId;
        this.cardId = cardId;
        this.text = text;
        this.mediaUrls = mediaUrls;
        this.createdAt = createdAt;
    }

    public UUID getReviewId() {
        return reviewId;
    }

    public void setReviewId(UUID reviewId) {
        this.reviewId = reviewId;
    }

    public UUID getCardId() {
        return cardId;
    }

    public void setCardId(UUID cardId) {
        this.cardId = cardId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<String> getMediaUrls() {
        return mediaUrls;
    }

    public void setMediaUrls(List<String> mediaUrls) {
        this.mediaUrls = mediaUrls;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Review{" +
                "reviewId=" + reviewId +
                ", cardId=" + cardId +
                ", text='" + text + '\'' +
                ", mediaUrls=" + mediaUrls +
                ", createdAt=" + createdAt +
                '}';
    }
}

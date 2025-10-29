package ru.db.homework.model;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public class Card {
    private UUID cardId;
    private String name;
    private String description;
    private String photoUrl;
    private Map<String, BigDecimal> prices;
    private Long createdAt;
    private Long updatedAt;

    public Card() {
    }

    public Card(UUID cardId, String name, String description, String photoUrl, 
                Map<String, BigDecimal> prices, Long createdAt, Long updatedAt) {
        this.cardId = cardId;
        this.name = name;
        this.description = description;
        this.photoUrl = photoUrl;
        this.prices = prices;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getCardId() {
        return cardId;
    }

    public void setCardId(UUID cardId) {
        this.cardId = cardId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Map<String, BigDecimal> getPrices() {
        return prices;
    }

    public void setPrices(Map<String, BigDecimal> prices) {
        this.prices = prices;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Card{" +
                "cardId=" + cardId +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", photoUrl='" + photoUrl + '\'' +
                ", prices=" + prices +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}

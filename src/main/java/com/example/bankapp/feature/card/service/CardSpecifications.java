package com.example.bankapp.feature.card.service;

import com.example.bankapp.common.util.InputSanitizer;
import com.example.bankapp.feature.card.entity.Card;
import com.example.bankapp.feature.card.entity.CardStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class CardSpecifications {

    private CardSpecifications() {
    }

    public static Specification<Card> ownerIdEquals(Long ownerId) {
        return (root, query, cb) -> cb.equal(root.get("owner").get("id"), ownerId);
    }

    public static Specification<Card> statusEquals(CardStatus status) {
        return status == null ? null : (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Card> expiryBefore(LocalDate date) {
        return date == null ? null : (root, query, cb) -> cb.lessThan(root.get("expiryDate"), date);
    }

    public static Specification<Card> expiryAfter(LocalDate date) {
        return date == null ? null : (root, query, cb) -> cb.greaterThan(root.get("expiryDate"), date);
    }

    public static Specification<Card> ownerNameContains(String ownerName) {
        if (ownerName == null || ownerName.isBlank()) {
            return null;
        }

        String sanitized = InputSanitizer.sanitizeFreeText(ownerName).toLowerCase();
        String escapedPattern = InputSanitizer.escapeSqlLikePattern(sanitized);

        return (root, query, cb) -> cb.like(
                cb.lower(root.get("owner").get("fullName")),
                "%" + escapedPattern + "%",
                '\\');
    }
}

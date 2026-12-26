package io.github.drugjangsu.engcard.card;

import io.github.drugjangsu.engcard.category.CategoryResponse;

import java.time.LocalDateTime;

public record CardResponse(
        Long id,
        CategoryResponse category,
        String expression,
        String meaning,
        String example,
        String memo,
        LocalDateTime createdAt
) {
    public static CardResponse from(Card card) {
        return new CardResponse(
                card.getId(),
                CategoryResponse.from(card.getCategory()),
                card.getExpression(),
                card.getMeaning(),
                card.getExample(),
                card.getMemo(),
                card.getCreatedAt()
        );
    }
}

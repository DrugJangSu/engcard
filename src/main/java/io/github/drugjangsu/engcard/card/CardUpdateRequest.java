package io.github.drugjangsu.engcard.card;

public record CardUpdateRequest(Long categoryId, String expression, String meaning, String example, String memo) {
}
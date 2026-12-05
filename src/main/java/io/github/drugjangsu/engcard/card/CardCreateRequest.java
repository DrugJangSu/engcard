package io.github.drugjangsu.engcard.card;

public record CardCreateRequest(Long categoryId, String expression, String meaning, String example, String memo) {
}
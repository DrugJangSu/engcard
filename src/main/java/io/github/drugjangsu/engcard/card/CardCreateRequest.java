package io.github.drugjangsu.engcard.card;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CardCreateRequest(@NotNull(message = "카테고리는 필수입니다.") Long categoryId,
                                @NotBlank(message = "표현은 필수입니다.") String expression,
                                @NotBlank(message = "뜻은 필수입니다.") String meaning,
                                String example,
                                String memo) {
}
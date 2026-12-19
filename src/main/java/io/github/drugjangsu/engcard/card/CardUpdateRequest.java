package io.github.drugjangsu.engcard.card;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CardUpdateRequest(@NotNull(message = "카테고리는 필수입니다.") Long categoryId,
                                @NotBlank(message = "표현은 필수입니다.") @Size(max = 200, message = "표현은 200자 이하여야 합니다.") String expression,
                                @NotBlank(message = "뜻은 필수입니다.") String meaning,
                                String example,
                                String memo) {
}
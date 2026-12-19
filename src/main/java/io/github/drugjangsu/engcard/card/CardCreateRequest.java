package io.github.drugjangsu.engcard.card;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CardCreateRequest(@NotNull(message = "카테고리는 필수입니다.") Long categoryId,
                                @NotBlank(message = "표현은 필수입니다.") @Size(max = 200, message = "표현은 200자 이하여야 합니다.") String expression,
                                @NotBlank(message = "뜻은 필수입니다.") @Size(max = 500, message = "뜻은 500자 이하여야 합니다.") String meaning,
                                @Size(max = 500, message = "예문은 500자 이하여야 합니다.") String example,
                                @Size(max = 500, message = "메모는 500자 이하여야 합니다.") String memo) {
}
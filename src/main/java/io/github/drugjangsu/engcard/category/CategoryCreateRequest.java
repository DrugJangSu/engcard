package io.github.drugjangsu.engcard.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryCreateRequest(
        @NotBlank(message = "카테고리 이름은 필수입니다.") @Size(max = 25, message = "카테고리 이름은 25자 이하여야 합니다.") String name) {
}

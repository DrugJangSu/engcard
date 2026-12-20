package io.github.drugjangsu.engcard.member;

import java.time.LocalDateTime;

public record MemberResponse(Long id, String email, String nickname, LocalDateTime createdAt) {
}

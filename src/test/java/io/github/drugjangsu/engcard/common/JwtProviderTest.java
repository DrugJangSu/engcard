package io.github.drugjangsu.engcard.common;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JwtProviderTest {

    @Test
    void 만든_토큰에서_같은_회원_번호가_나온다() {
        // 준비: 토큰 만드는 기계
        JwtProvider jwtProvider = new JwtProvider("a".repeat(64), 60);

        // 실행: 42번 회원의 토큰을 만들고, 다시 읽는다
        String token = jwtProvider.createToken(42L);
        Long memberId = jwtProvider.getMemberId(token);

        // 확인
        assertEquals(42L, memberId);
    }

    @Test
    void 다른_키로_만든_토큰을_읽으면_예외가_난다() {
        // 준비: 키가 서로 다른 기계 두 개
        JwtProvider jwtProvider = new JwtProvider("a".repeat(64), 60);
        JwtProvider otherProvider = new JwtProvider("b".repeat(64), 60);
        String token = otherProvider.createToken(42L);

        // 실행, 확인: 다른 기계로 만든 토큰은 읽을 수 없다
        assertThrows(JwtException.class, () -> jwtProvider.getMemberId(token));
    }

    @Test
    void 만료된_토큰을_읽으면_예외가_난다() {
        // 준비: 유효 시간이 이미 지난 토큰을 만드는 기계
        JwtProvider jwtProvider = new JwtProvider("a".repeat(64), -1);
        String token = jwtProvider.createToken(42L);

        // 실행, 확인: 만료된 토큰은 읽을 수 없다
        assertThrows(JwtException.class, () -> jwtProvider.getMemberId(token));
    }
}

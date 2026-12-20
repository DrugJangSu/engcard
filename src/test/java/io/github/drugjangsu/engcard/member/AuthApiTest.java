package io.github.drugjangsu.engcard.member;

import io.github.drugjangsu.engcard.common.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JwtProvider jwtProvider;

    @Test
    void 회원가입하면_201이고_응답에_비밀번호가_없다() throws Exception {
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "signup-test@example.com",
                                  "password": "password1234",
                                  "nickname": "테스터"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("signup-test@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void 같은_이메일로_다시_가입하면_409() throws Exception {
        // 준비: 같은 이메일의 회원을 미리 넣어 둔다
        memberRepository.save(new Member("dup-test@example.com", "encoded", "기존회원"));

        // 실행, 확인
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "dup-test@example.com",
                                  "password": "password1234",
                                  "nickname": "새회원"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("이미 가입된 이메일입니다."));
    }
    @Test
    void 토큰_없이_내_정보를_조회하면_401() throws Exception {
        mockMvc.perform(get("/api/members/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
    }

    @Test
    void 토큰으로_내_정보를_조회하면_200이고_내_이메일이_나온다() throws Exception {
        // 준비: 회원을 넣고, 그 회원의 토큰을 만든다
        Member member = memberRepository.save(new Member("me-test@example.com", "encoded", "나"));
        String token = jwtProvider.createToken(member.getId());

        // 실행, 확인
        mockMvc.perform(get("/api/members/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("me-test@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}

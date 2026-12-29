package io.github.drugjangsu.engcard.member;

import com.jayway.jsonpath.JsonPath;
import io.github.drugjangsu.engcard.common.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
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

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String secret;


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

    @Test
    void 올바른_비밀번호로_로그인하면_200이고_토큰이_나온다() throws Exception {
        // 준비: 비밀번호를 암호화한 회원
        memberRepository.save(new Member("login-test@example.com", passwordEncoder.encode("password1234"), "기존회원"));

        // 실행, 확인
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "login-test@example.com",
                                  "password": "password1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void 비밀번호가_틀리면_401() throws Exception {
        // 준비: 비밀번호를 암호화한 회원
        memberRepository.save(new Member("login-test@example.com", passwordEncoder.encode("password1234"), "기존회원"));

        // 실행, 확인
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "login-test@example.com",
                                  "password": "wrong-password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("이메일 또는 비밀번호가 올바르지 않습니다."));
    }

    @Test
    void 없는_이메일로_로그인하면_401() throws Exception {
        // 실행, 확인
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "nobody@example.com",
                                  "password": "password1234"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("이메일 또는 비밀번호가 올바르지 않습니다."));
    }

    @Test
    void 이메일이_빈_로그인_요청은_400() throws Exception {
        // 실행, 확인
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "",
                                  "password": "password1234"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이메일은 필수입니다."));
    }

    @Test
    void 로그인으로_받은_토큰으로_내_정보를_조회하면_200() throws Exception {
        // 준비: 비밀번호를 암호화한 회원
        memberRepository.save(new Member("login-test@example.com", passwordEncoder.encode("password1234"), "기존회원"));

        // 실행 1: 로그인해서 응답 본문을 받는다
        String responseBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "login-test@example.com",
                                  "password": "password1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(responseBody, "$.accessToken");

        // 실행 2, 확인: 받은 토큰으로 내 정보를 조회한다
        mockMvc.perform(get("/api/members/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("login-test@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void 형식이_깨진_토큰은_401() throws Exception {
        mockMvc.perform(get("/api/members/me")
                        .header("Authorization", "Bearer not-a-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
    }

    @Test
    void Bearer_접두어가_없으면_401() throws Exception {
        // 준비: 회원을 넣고, 그 회원의 토큰을 만든다
        Member member = memberRepository.save(new Member("me-test@example.com", "encoded", "나"));
        String token = jwtProvider.createToken(member.getId());

        // 실행, 확인: 진짜 토큰이지만 Bearer 없이 보낸다
        mockMvc.perform(get("/api/members/me")
                        .header("Authorization", token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
    }

    @Test
    void 다른_키로_서명한_토큰은_401() throws Exception {
        // 준비: 다른 키를 가진 JwtProvider로 토큰을 만든다
        Member member = memberRepository.save(new Member("me-test@example.com", "encoded", "나"));
        JwtProvider otherProvider = new JwtProvider("a".repeat(64), 60);
        String token = otherProvider.createToken(member.getId());

        // 실행, 확인
        mockMvc.perform(get("/api/members/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
    }

    @Test
    void 만료된_토큰은_401() throws Exception {
        // 준비: 키는 같지만 이미 만료된 토큰을 만든다
        Member member = memberRepository.save(new Member("me-test@example.com", "encoded", "나"));
        JwtProvider expiredProvider = new JwtProvider(secret, -1);
        String token = expiredProvider.createToken(member.getId());

        // 실행, 확인
        mockMvc.perform(get("/api/members/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
    }
}

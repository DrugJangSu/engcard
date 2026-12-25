package io.github.drugjangsu.engcard.card;

import io.github.drugjangsu.engcard.common.JwtProvider;
import io.github.drugjangsu.engcard.member.Member;
import io.github.drugjangsu.engcard.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import io.github.drugjangsu.engcard.category.Category;
import io.github.drugjangsu.engcard.category.CategoryRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CardApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JwtProvider jwtProvider;

    private String token;

    @Autowired
    private CategoryRepository categoryRepository;

    private Member member;

    @BeforeEach
    void setUp() {
        member = memberRepository.save(new Member("card-test@example.com", "encoded", "테스터"));
        token = jwtProvider.createToken(member.getId());
    }


    @Test
    void 없는_카드를_조회하면_404() throws Exception {
        mockMvc.perform(get("/api/cards/999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카드를 찾을 수 없습니다. id=999"));
    }

    @Test
    void 표현이_빈_카드를_생성하면_400() throws Exception {
        mockMvc.perform(post("/api/cards")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": 1,
                                  "expression": "",
                                  "meaning": "테스트"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("표현은 필수입니다."));
    }

    @Test
    void 카드를_생성하면_201() throws Exception {
        // 준비: 내 카테고리를 만든다
        Category category = categoryRepository.save(new Category(member, "테스트 카테고리"));

        // 실행, 확인
        mockMvc.perform(post("/api/cards")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "expression": "test expression",
                                  "meaning": "테스트 뜻"
                                }
                                """.formatted(category.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expression").value("test expression"));
    }

    @Test
    void 표현이_200자를_넘으면_400() throws Exception {
        String longExpression = "a".repeat(201);

        mockMvc.perform(post("/api/cards")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": 1,
                                  "expression": "%s",
                                  "meaning": "테스트"
                                }
                                """.formatted(longExpression)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("표현은 200자 이하여야 합니다."));
    }
}

package io.github.drugjangsu.engcard.category;

import io.github.drugjangsu.engcard.card.Card;
import io.github.drugjangsu.engcard.card.CardRepository;
import io.github.drugjangsu.engcard.common.JwtProvider;
import io.github.drugjangsu.engcard.member.Member;
import io.github.drugjangsu.engcard.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoryApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JwtProvider jwtProvider;

    private String token;
    private Member member;

    @BeforeEach
    void setUp() {
        member = memberRepository.save(new Member("category-test@example.com", "encoded", "테스터"));
        token = jwtProvider.createToken(member.getId());
    }

    @Test
    void 카드가_있는_카테고리를_삭제하면_409() throws Exception {
        // 준비
        Category category = categoryRepository.save(new Category(member, "테스트 카테고리"));
        cardRepository.save(new Card(member, category, "test", "테스트", null, null));

        // 실행, 확인
        mockMvc.perform(delete("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("카드가 있는 카테고리는 삭제할 수 없습니다. id=" + category.getId()));
    }

    @Test
    void 카테고리_목록에는_내_카테고리만_나온다() throws Exception {
        // 준비: 내 카테고리 1개, 다른 회원의 카테고리 1개
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        categoryRepository.save(new Category(member, "내 카테고리"));
        categoryRepository.save(new Category(other, "남의 카테고리"));

        // 실행, 확인: 내 토큰으로 조회하면 내 것 1개만 나온다
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("내 카테고리"));
    }

    @Test
    void 남의_카테고리를_수정하면_404() throws Exception {
        // 준비: 다른 회원의 카테고리
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category category = categoryRepository.save(new Category(other, "남의 카테고리"));

        // 실행, 확인: 내 토큰으로 수정하면 없는 것으로 나온다
        mockMvc.perform(put("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "바꾸기"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카테고리를 찾을 수 없습니다. id=" + category.getId()));
    }

    @Test
    void 남의_카테고리를_삭제하면_404() throws Exception {
        // 준비: 다른 회원의 카테고리
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category category = categoryRepository.save(new Category(other, "남의 카테고리"));

        // 실행, 확인: 내 토큰으로 삭제하면 없는 것으로 나온다
        mockMvc.perform(delete("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카테고리를 찾을 수 없습니다. id=" + category.getId()));
        // 확인: 카테고리가 지워지지 않고 남아 있다
        assertTrue(categoryRepository.existsById(category.getId()));
    }

    @Test
    void 카드가_없는_내_카테고리를_삭제하면_204() throws Exception {
        // 준비
        Category category = categoryRepository.save(new Category(member, "테스트 카테고리"));

        // 실행, 확인
        mockMvc.perform(delete("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        assertFalse(categoryRepository.existsById(category.getId()));
    }

    @Test
    void 카테고리를_생성하면_201() throws Exception {
        // 실행, 확인
        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "name": "새 카테고리"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("새 카테고리"));
    }

    @Test
    void 내_카테고리를_수정하면_200() throws Exception {
        // 준비: 내 카테고리
        Category category = categoryRepository.save(new Category(member, "내 카테고리"));

        // 실행, 확인
        mockMvc.perform(put("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "바꾸기"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("바꾸기"));
    }

    @Test
    void 이름이_빈_카테고리를_생성하면_400() throws Exception {
        // 실행, 확인
        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("카테고리 이름은 필수입니다."));
    }

    @Test
    void 이름이_빈_카테고리로_수정하면_400() throws Exception {
        // 준비: 내 카테고리
        Category category = categoryRepository.save(new Category(member, "내 카테고리"));

        // 실행, 확인
        mockMvc.perform(put("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("카테고리 이름은 필수입니다."));
    }

    @Test
    void 이름이_25자를_넘으면_400() throws Exception {
        // 준비: 내 카테고리
        Category category = categoryRepository.save(new Category(member, "내 카테고리"));

        // 실행, 확인
        String longName = "a".repeat(26);
        mockMvc.perform(put("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s"
                                }
                                """.formatted(longName)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("카테고리 이름은 25자 이하여야 합니다."));
    }

    @Test
    void 깨진_JSON을_보내면_400() throws Exception {
        // 실행, 확인
        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "name":
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("요청 본문을 읽을 수 없습니다."));
    }
}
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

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

    @Autowired
    private CardRepository cardRepository;

    private Member member;

    private Category ownCategory;

    @BeforeEach
    void setUp() {
        member = memberRepository.save(new Member("card-test@example.com", "encoded", "테스터"));
        token = jwtProvider.createToken(member.getId());
        ownCategory = categoryRepository.save(new Category(member, "테스트 카테고리"));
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
                                  "categoryId": %d,
                                  "expression": "",
                                  "meaning": "테스트"
                                }
                                """.formatted(ownCategory.getId())))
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
                                  "categoryId": %d,
                                  "expression": "%s",
                                  "meaning": "테스트"
                                }
                                """.formatted(ownCategory.getId(), longExpression)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("표현은 200자 이하여야 합니다."));
    }

    @Test
    void 남의_카드를_조회하면_404() throws Exception {
        // 준비: 다른 회원의 카테고리와 카드
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category category = categoryRepository.save(new Category(other, "남의 카테고리"));
        Card card = cardRepository.save(new Card(other, category, "test", "테스트", null, null));

        // 실행, 확인: 내 토큰으로 조회하면 없는 것으로 나온다
        mockMvc.perform(get("/api/cards/" + card.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카드를 찾을 수 없습니다. id=" + card.getId()));
    }

    @Test
    void 내_카드를_삭제하면_204() throws Exception {
        // 준비: 내 카테고리와 카드
        Category category = categoryRepository.save(new Category(member, "내 카테고리"));
        Card card = cardRepository.save(new Card(member, category, "test", "테스트", null, null));

        // 실행, 확인
        mockMvc.perform(delete("/api/cards/" + card.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void 카드_목록에는_내_카드만_나온다() throws Exception {
        // 준비: 내 카드 1장, 다른 회원의 카드 1장
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category myCategory = categoryRepository.save(new Category(member, "내 카테고리"));
        Category otherCategory = categoryRepository.save(new Category(other, "남의 카테고리"));
        cardRepository.save(new Card(member, myCategory, "my card", "내 카드", null, null));
        cardRepository.save(new Card(other, otherCategory, "other card", "남의 카드", null, null));

        // 실행, 확인: 내 토큰으로 조회하면 내 카드 1장만 나온다
        mockMvc.perform(get("/api/cards")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].expression").value("my card"));
    }

    @Test
    void 남의_카드를_삭제하면_404() throws Exception {
        // 준비: 다른 회원의 카테고리와 카드
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category category = categoryRepository.save(new Category(other, "남의 카테고리"));
        Card card = cardRepository.save(new Card(other, category, "test", "테스트", null, null));

        // 실행, 확인: 내 토큰으로 삭제하면 없는 것으로 나온다
        mockMvc.perform(delete("/api/cards/" + card.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카드를 찾을 수 없습니다. id=" + card.getId()));
        // 확인: 카드가 지워지지 않고 남아 있다
        assertTrue(cardRepository.existsById(card.getId()));
    }

    @Test
    void 남의_카드를_수정하면_404() throws Exception {
        // 준비: 다른 회원의 카테고리와 카드
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category category = categoryRepository.save(new Category(other, "남의 카테고리"));
        Card card = cardRepository.save(new Card(other, category, "test", "테스트", null, null));

        // 실행, 확인: 내 토큰으로 수정하면 없는 것으로 나온다
        mockMvc.perform(put("/api/cards/" + card.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "expression": "changed",
                                  "meaning": "바뀐 뜻"
                                }
                                """.formatted(ownCategory.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카드를 찾을 수 없습니다. id=" + card.getId()));

        // 확인: 카드의 표현이 바뀌지 않았다
        assertEquals("test", cardRepository.findById(card.getId()).orElseThrow().getExpression());
    }

    @Test
    void 남의_카테고리로_카드를_생성하면_404() throws Exception {
        // 준비: 다른 회원의 카테고리
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category category = categoryRepository.save(new Category(other, "남의 카테고리"));
        long before = cardRepository.count();

        // 실행, 확인: 내 토큰으로 그 카테고리에 카드를 만들면 없는 카테고리로 나온다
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
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카테고리를 찾을 수 없습니다. id=" + category.getId()));

        // 확인: 카드가 만들어지지 않았다
        assertEquals(before, cardRepository.count());
    }

    @Test
    void 내_카드를_남의_카테고리로_옮기면_404() throws Exception {
        // 준비: 내 카드, 그리고 다른 회원의 카테고리
        Member other = memberRepository.save(new Member("other-test@example.com", "encoded", "다른회원"));
        Category otherCategory = categoryRepository.save(new Category(other, "남의 카테고리"));
        Card card = cardRepository.save(new Card(member, ownCategory, "my card", "내 카드", null, null));

        // 실행, 확인: 내 카드를 남의 카테고리로 옮기려 하면 없는 카테고리로 나온다
        mockMvc.perform(put("/api/cards/" + card.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "expression": "changed",
                                  "meaning": "바뀐 뜻"
                                }
                                """.formatted(otherCategory.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("카테고리를 찾을 수 없습니다. id=" + otherCategory.getId()));

        // 확인: 카드의 카테고리가 바뀌지 않았다
        assertEquals(ownCategory.getId(),
                cardRepository.findById(card.getId()).orElseThrow().getCategory().getId());
    }

    @Test
    void 내_카드를_수정하면_200() throws Exception {
        // 준비: 내 카드
        Card card = cardRepository.save(new Card(member, ownCategory, "test", "테스트", null, null));

        // 실행, 확인
        mockMvc.perform(put("/api/cards/" + card.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "expression": "changed",
                                  "meaning": "바뀐 뜻"
                                }
                                """.formatted(ownCategory.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expression").value("changed"));
    }

    @Test
    void 표현이_빈_카드로_수정하면_400() throws Exception {
        // 준비: 내 카드
        Card card = cardRepository.save(new Card(member, ownCategory, "test", "테스트", null, null));

        // 실행, 확인
        mockMvc.perform(put("/api/cards/" + card.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "expression": "",
                                  "meaning": "바뀐 뜻"
                                }
                                """.formatted(ownCategory.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("표현은 필수입니다."));
    }

    @Test
    void 토큰_없이_카드_목록을_조회하면_401() throws Exception {
        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
    }

    @Test
    void 카테고리로_필터하면_그_카테고리의_카드만_나온다() throws Exception {
        // 준비: 내 카테고리 2개에 카드 1장씩
        Category secondCategory = categoryRepository.save(new Category(member, "두 번째 카테고리"));
        cardRepository.save(new Card(member, ownCategory, "first card", "첫 번째", null, null));
        cardRepository.save(new Card(member, secondCategory, "second card", "두 번째", null, null));

        // 실행, 확인: 첫 번째 카테고리로 조회한다
        mockMvc.perform(get("/api/cards?categoryId=" + ownCategory.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].expression").value("first card"));
    }

    @Test
    void 카드_번호가_숫자가_아니면_400() throws Exception {
        mockMvc.perform(get("/api/cards/abc")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("요청 값의 형식이 올바르지 않습니다."));
    }

    @Test
    void 없는_값으로_정렬하면_400() throws Exception {
        mockMvc.perform(get("/api/cards?sort=abc")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("정렬할 수 없는 값입니다."));
    }
}

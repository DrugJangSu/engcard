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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
        cardRepository.save(new Card(category, "test", "테스트", null, null));

        // 실행, 확인
        mockMvc.perform(delete("/api/categories/" + category.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("카드가 있는 카테고리는 삭제할 수 없습니다. id=" + category.getId()));
    }
}
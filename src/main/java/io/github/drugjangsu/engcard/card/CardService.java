package io.github.drugjangsu.engcard.card;

import io.github.drugjangsu.engcard.category.Category;
import io.github.drugjangsu.engcard.category.CategoryRepository;
import io.github.drugjangsu.engcard.common.NotFoundException;
import io.github.drugjangsu.engcard.member.Member;
import io.github.drugjangsu.engcard.member.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class CardService {
    private final CardRepository cardRepository;
    private final CategoryRepository categoryRepository;
    private final MemberRepository memberRepository;

    public CardService(CardRepository cardRepository, CategoryRepository categoryRepository, MemberRepository memberRepository) {
        this.cardRepository = cardRepository;
        this.categoryRepository = categoryRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public Page<Card> findAll(Long memberId, Long categoryId, Pageable pageable) {
        if (categoryId == null) {
            return cardRepository.findByMemberId(memberId, pageable);
        }
        return cardRepository.findByMemberIdAndCategoryId(memberId, categoryId, pageable);
    }

    @Transactional
    public Card create(Long memberId, Long categoryId, String expression, String meaning, String example, String memo) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("회원을 찾을 수 없습니다. id=" + memberId));

        Category category = categoryRepository.findByIdAndMemberId(categoryId, memberId)
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + categoryId));
        Card card = new Card(member, category, expression, meaning, example, memo);
        return cardRepository.save(card);
    }

    @Transactional(readOnly = true)
    public Card findById(Long memberId, Long id) {
        return cardRepository.findByIdAndMemberId(id, memberId)
                .orElseThrow(() -> new NotFoundException("카드를 찾을 수 없습니다. id=" + id));
    }

    @Transactional
    public Card update(Long memberId, Long id, Long categoryId, String expression, String meaning, String example, String memo) {
        Card card = cardRepository.findByIdAndMemberId(id, memberId)
                .orElseThrow(()-> new NotFoundException("카드를 찾을 수 없습니다. id=" + id));
        Category category = categoryRepository.findByIdAndMemberId(categoryId, memberId)
                .orElseThrow(()-> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + categoryId));
        card.update(category, expression, meaning, example, memo);
        return card;
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        Card card = cardRepository.findByIdAndMemberId(id, memberId)
                .orElseThrow(() -> new NotFoundException("카드를 찾을 수 없습니다. id=" + id));
        cardRepository.delete(card);
    }
}

package io.github.drugjangsu.engcard.category;

import io.github.drugjangsu.engcard.card.CardRepository;
import io.github.drugjangsu.engcard.common.ConflictException;
import io.github.drugjangsu.engcard.common.NotFoundException;
import io.github.drugjangsu.engcard.member.Member;
import io.github.drugjangsu.engcard.member.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CardRepository cardRepository;
    private final MemberRepository memberRepository;

    public CategoryService(CategoryRepository categoryRepository, CardRepository cardRepository,
                           MemberRepository memberRepository) {
        this.categoryRepository = categoryRepository;
        this.cardRepository = cardRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Category create(Long memberId, String name) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("회원을 찾을 수 없습니다. id=" + memberId));
        Category category = new Category(member, name);
        return categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<Category> findAll(Long memberId) {
        return categoryRepository.findByMemberId(memberId);
    }

    @Transactional
    public Category update(Long memberId, Long id, String name) {
        Category category = categoryRepository.findByIdAndMemberId(id, memberId)
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + id));
        category.changeName(name);
        return category;
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        Category category = categoryRepository.findByIdAndMemberId(id, memberId)
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + id));
        if (cardRepository.existsByCategoryId(id)) {
            throw new ConflictException("카드가 있는 카테고리는 삭제할 수 없습니다. id=" + id);
        }
        categoryRepository.delete(category);
    }


}

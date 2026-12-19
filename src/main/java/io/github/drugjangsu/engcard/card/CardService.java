package io.github.drugjangsu.engcard.card;

import io.github.drugjangsu.engcard.category.Category;
import io.github.drugjangsu.engcard.category.CategoryRepository;
import io.github.drugjangsu.engcard.common.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class CardService {
    private final CardRepository cardRepository;
    private final CategoryRepository categoryRepository;

    public CardService(CardRepository cardRepository, CategoryRepository categoryRepository) {
        this.cardRepository = cardRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public Page<Card> findAll(Long categoryId, Pageable pageable) {
        if (categoryId == null) {
            return cardRepository.findAll(pageable);
        }
        return cardRepository.findByCategoryId(categoryId, pageable);
    }

    @Transactional
    public Card create(Long categoryId, String expression, String meaning, String example, String memo) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + categoryId));
        Card card = new Card(category, expression, meaning, example, memo);
        return cardRepository.save(card);
    }

    @Transactional(readOnly = true)
    public Card findById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("카드를 찾을 수 없습니다. id=" + id));
    }

    @Transactional
    public Card update(Long id, Long categoryId, String expression, String meaning, String example, String memo) {
        Card card = cardRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("카드를 찾을 수 없습니다. id=" + id));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(()-> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + categoryId));
        card.update(category, expression, meaning, example, memo);
        return card;
    }

    @Transactional
    public void delete(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("카드를 찾을 수 없습니다. id=" + id));
        cardRepository.delete(card);
    }
}

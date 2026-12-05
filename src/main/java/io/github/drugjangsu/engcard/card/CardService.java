package io.github.drugjangsu.engcard.card;

import io.github.drugjangsu.engcard.category.Category;
import io.github.drugjangsu.engcard.category.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CardService {
    private final CardRepository cardRepository;
    private final CategoryRepository categoryRepository;

    public CardService(CardRepository cardRepository, CategoryRepository categoryRepository) {
        this.cardRepository = cardRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Card> findAll() {
        return cardRepository.findAll();
    }

    @Transactional
    public Card create(Long categoryId, String expression, String meaning, String example, String memo) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다. id=" + categoryId));
        Card card = new Card(category, expression, meaning, example, memo);
        return cardRepository.save(card);
    }

    @Transactional(readOnly = true)
    public Card findById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("카드를 찾을 수 없습니다. id=" + id));
    }

    @Transactional
    public Card update(Long id, Long categoryId, String expression, String meaning, String example, String memo) {
        Card card = cardRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("카드를 찾을 수 없습니다. id=" + id));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(()-> new IllegalArgumentException("카테고리를 찾을 수 없습니다. id=" + categoryId));
        card.update(category, expression, meaning, example, memo);
        return card;
    }

    @Transactional
    public void delete(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("카드를 찾을 수 없습니다. id=" + id));
        cardRepository.delete(card);
    }
}

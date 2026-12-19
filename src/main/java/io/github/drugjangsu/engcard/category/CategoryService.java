package io.github.drugjangsu.engcard.category;

import io.github.drugjangsu.engcard.card.CardRepository;
import io.github.drugjangsu.engcard.common.ConflictException;
import io.github.drugjangsu.engcard.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CardRepository cardRepository;

    public CategoryService(CategoryRepository categoryRepository, CardRepository cardRepository) {
        this.categoryRepository = categoryRepository;
        this.cardRepository = cardRepository;
    }

    @Transactional
    public Category create(String name) {
        Category category = new Category(name);
        return categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category update(Long id, String name) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + id));
        category.changeName(name);
        return category;
    }

    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다. id=" + id));
        if (cardRepository.existsByCategoryId(id)) {
            throw new ConflictException("카드가 있는 카테고리는 삭제할 수 없습니다. id=" + id);
        }
        categoryRepository.delete(category);
    }


}

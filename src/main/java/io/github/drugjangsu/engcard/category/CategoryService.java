package io.github.drugjangsu.engcard.category;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    // 2) CategoryRepository를 담을 필드 (private final)
    private final CategoryRepository categoryRepository;

    // 3) 생성자: CategoryRepository를 매개변수로 받아 필드에 넣기
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // 4) 생성 메서드 create
    //    - 매개변수: 카테고리 이름(String)
    //    - 할 일: Category 객체를 만들고, 리포지토리로 저장
    //    - 반환: 저장된 Category
    //    - 메서드 위에 @Transactional
    @Transactional
    public Category create(String name) {
        Category category = new Category(name);
        return categoryRepository.save(category);
    }

    // 5) 전체 조회 메서드 findAll
    //    - 매개변수: 없음
    //    - 반환: List<Category>
    //    - 메서드 위에 @Transactional(readOnly = true)

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

}

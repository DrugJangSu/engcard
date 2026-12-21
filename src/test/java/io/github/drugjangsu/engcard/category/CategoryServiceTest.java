package io.github.drugjangsu.engcard.category;

import io.github.drugjangsu.engcard.card.CardRepository;
import io.github.drugjangsu.engcard.common.ConflictException;
import io.github.drugjangsu.engcard.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void 카드가_있는_카테고리는_삭제할_수_없다() {
        // 준비: 가짜들의 대답을 정한다
        when(categoryRepository.findByIdAndMemberId(1L, 1L)).thenReturn(Optional.of(new Category(null, "영화")));
        when(cardRepository.existsByCategoryId(1L)).thenReturn(true);

        // 실행, 확인: 예외가 터져야 한다
        assertThrows(ConflictException.class, () -> categoryService.delete(1L, 1L));

        // 확인: 삭제는 불리지 않았어야 한다
        verify(categoryRepository, never()).delete(any());
    }
}
package io.github.drugjangsu.engcard.category;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<Category> findAll(@AuthenticationPrincipal Long memberId) {
        return categoryService.findAll(memberId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(@AuthenticationPrincipal Long memberId,
                           @Valid @RequestBody CategoryCreateRequest request) {
        return categoryService.create(memberId, request.name());
    }

    @PutMapping("/{id}")
    public Category update(@AuthenticationPrincipal Long memberId,
                           @PathVariable Long id,
                           @Valid @RequestBody CategoryUpdateRequest request) {
        return categoryService.update(memberId, id, request.name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long memberId, @PathVariable Long id) {
        categoryService.delete(memberId, id);
    }
}

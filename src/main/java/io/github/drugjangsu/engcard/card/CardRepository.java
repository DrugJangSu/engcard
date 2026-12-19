package io.github.drugjangsu.engcard.card;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
    @Override
    @EntityGraph(attributePaths = "category")
    Page<Card> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Card> findByCategoryId(Long categoryId, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);
}
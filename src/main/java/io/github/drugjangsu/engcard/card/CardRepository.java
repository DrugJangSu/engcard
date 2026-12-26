package io.github.drugjangsu.engcard.card;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    @EntityGraph(attributePaths = "category")
    Page<Card> findByMemberId(Long memberId, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Card> findByMemberIdAndCategoryId(Long memberId, Long categoryId, Pageable pageable);

    Optional<Card> findByIdAndMemberId(Long id, Long memberId);
    boolean existsByCategoryId(Long categoryId);
}
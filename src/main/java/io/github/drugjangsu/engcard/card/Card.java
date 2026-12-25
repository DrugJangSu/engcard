package io.github.drugjangsu.engcard.card;

import io.github.drugjangsu.engcard.category.Category;
import io.github.drugjangsu.engcard.member.Member;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 200)
    private String expression;

    @Column(nullable = false, length = 500)
    private String meaning;

    @Column(length = 500)
    private String example;

    @Column(length = 500)
    private String memo;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Card() {
    }

    public Card(Member member, Category category, String expression, String meaning, String example, String memo) {
        this.member = member;
        this.category = category;
        this.expression = expression;
        this.meaning = meaning;
        this.example = example;
        this.memo = memo;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public String getExpression() {
        return expression;
    }

    public String getMeaning() {
        return meaning;
    }

    public String getExample() {
        return example;
    }

    public String getMemo() {
        return memo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void update(Category category, String expression, String meaning, String example, String memo) {
        this.category = category;
        this.expression = expression;
        this.meaning = meaning;
        this.example = example;
        this.memo = memo;
    }
}
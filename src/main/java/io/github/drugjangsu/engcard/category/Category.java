package io.github.drugjangsu.engcard.category;


import jakarta.persistence.*;


@Entity
public class Category {
    // 1) 기본키 필드: 타입 Long, 이름 id
    //    필드 위에 애너테이션 2개
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 2) 이름 필드: 타입 String, 이름 name
    //    필드 위에 @Column(...): NOT NULL + 길이 제한
    @Column(nullable = false, length = 25)
    private String name;


    // 3) 기본 생성자: protected, 내용 없음
    protected Category() {
    }

    // 4) name을 받아서 필드에 넣는 public 생성자
    public Category(String name) {
        this.name = name;
    }

    // 5) getter 2개: getId(), getName()

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

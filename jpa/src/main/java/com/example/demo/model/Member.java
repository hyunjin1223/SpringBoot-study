package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

// 회원 엔티티와 테이블 인덱스 및 제약 조건을 정의한다.
@Entity
@Table(name = "member", indexes = {
        @Index(name = "idx_name_age", columnList = "name, age"),
        @Index(name = "idx_email", columnList = "email")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;
    @Column(name="name", nullable = false, length = 128)
    private String name;
    @Column(name="email", nullable = false, unique = true, length = 256)
    private String email;
    @Column(name="age", nullable = false, columnDefinition = "INTEGER DEFAULT 10")
    private Integer age;
    // @Transient 필드는 데이터베이스 컬럼으로 매핑하지 않는다.
    @Transient
    private String address;
// 양방향 관계가 필요하면 아래 컬렉션을 추가할 수 있다.
// mappedBy = "member"는 Article.member가 외래 키를 관리하는 쪽이라는 의미다.
// JSON 직렬화나 toString()에서 순환 참조가 생기지 않도록 제외 설정도 함께 고려한다.
//    @JsonIgnore
//    @ToString.Exclude
//    @OneToMany(mappedBy = "member")
//    private List<Article> articles;
}
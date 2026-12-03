package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// 게시글 테이블과 매핑되며 작성자(Member)와 다대일 관계를 가진다.
@Entity
@Table(name = "article")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;
    @Column(name="title", length = 256)
    private String title;
    @Column(name="description", length = 4096)
    private String description;
    // 생성·수정 시각은 JPA Auditing이 자동으로 채운다.
    @CreatedDate
    @Column(name="created")
    private LocalDateTime created;
    @LastModifiedDate
    @Column(name="updated")
    private LocalDateTime updated;
    @ManyToOne
    @JoinColumn(name = "member_id")
    private Member member;
}

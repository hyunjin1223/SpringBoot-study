package com.example.demo.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.TextScore;

// MongoDB의 article 컬렉션에 저장되는 게시글 문서다.
@Document
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Article {
    @Id
    private String id;
    private String name;
    private String email;
    // 제목은 설명보다 높은 가중치로 텍스트 검색 점수에 반영한다.
    @TextIndexed(weight = 2)
    private String title;
    @TextIndexed
    private String description;
    // 텍스트 검색 결과의 관련도 점수를 저장한다.
    @TextScore
    private Float score;
}

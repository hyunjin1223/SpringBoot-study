package com.example.demo.model;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

// MongoDB의 member 컬렉션에 저장되는 회원 문서다.
@Document
@Data
@Builder
public class Member {
    @Id
    private String id;
    private String name;
    // 이메일 필드에 인덱스를 생성해 조회를 돕는다.
    @Indexed
    private String email;
}

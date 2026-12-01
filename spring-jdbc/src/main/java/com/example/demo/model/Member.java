package com.example.demo.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

// Spring Data JDBC에서 이 클래스를 member 테이블과 매핑한다.
@Table
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Member {
    // 데이터베이스의 기본 키에 해당한다.
    @Id
    private Long id;
    private String name;
    private String email;
    private Integer age;
}
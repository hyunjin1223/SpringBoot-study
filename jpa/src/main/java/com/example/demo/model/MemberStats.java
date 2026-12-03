package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// JPQL의 DTO 프로젝션 결과를 담는 객체다.
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MemberStats {
    private String name;
    private String email;
    private Long count;
}

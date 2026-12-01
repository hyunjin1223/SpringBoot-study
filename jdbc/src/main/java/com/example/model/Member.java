package com.example.model;

import lombok.Data;

// member 테이블의 한 행을 표현하는 회원 객체이다.
// @Data가 기본 메서드를 생성하며, toString()은 출력 형식을 직접 지정한다.
@Data
public class Member {
    private Long id;
    private String name;
    private String email;
    private Integer age;

    public Member(Long id, String name, String email, Integer age) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // 로그에 출력할 회원 정보의 형식을 지정한다.
    @Override
    public String toString() {
        return "Member(id=" + id + ", name=" + name + ", email=" + email + ", age=" + age + ")";
    }
}

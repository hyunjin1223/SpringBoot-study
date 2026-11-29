package com.example.demo;

import lombok.*;

// @Data가 Getter, Setter, toString, equals, hashCode 등을 생성한다.
@Data
@AllArgsConstructor // 모든 필드를 받는 생성자를 생성한다.
@NoArgsConstructor  // 기본 생성자를 생성한다.
@Builder            // Builder 패턴으로 객체를 생성할 수 있게 한다.
@EqualsAndHashCode(of = {"name", "price"}) // name과 price만 비교에 사용한다.
public class Product {
    private String name;
    private String description;
    private int price;
}

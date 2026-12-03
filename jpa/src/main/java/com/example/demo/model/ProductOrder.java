package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// 회원과 상품을 참조하는 주문 엔티티다.
@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 여러 주문이 한 회원 또는 한 상품을 참조할 수 있다.
    @ManyToOne
    private Member member;
    @ManyToOne
    private Product product;
}

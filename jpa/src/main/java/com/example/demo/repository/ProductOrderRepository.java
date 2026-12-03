package com.example.demo.repository;

import com.example.demo.model.Member;
import com.example.demo.model.Product;
import com.example.demo.model.ProductOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// 주문을 저장하고 회원 또는 상품 기준으로 조회한다.
@Repository
public interface ProductOrderRepository extends JpaRepository<ProductOrder, Long> {
    List<ProductOrder> findByMember(Member member);
    List<ProductOrder> findByProduct(Product product);
}

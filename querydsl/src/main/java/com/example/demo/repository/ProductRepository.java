package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// 기본 CRUD와 Spring Data 파생 쿼리, 사용자 정의 QueryDSL 검색을 함께 제공한다.
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, ProductQueryDslRepository {
    List<Product> findByTitleContaining(String title);
    List<Product> findByDescriptionContaining(String description);
}

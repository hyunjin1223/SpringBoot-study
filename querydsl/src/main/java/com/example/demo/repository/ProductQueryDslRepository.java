package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.data.domain.Pageable;

import java.util.List;

// Spring Data의 기본 메서드로 표현하기 어려운 동적 검색을 정의한다.
public interface ProductQueryDslRepository {
    // 검색 대상 필드를 선택한다.
    enum SearchType {
        TITLE,
        DESCRIPTION,
        BOTH
    }
    // 검색어, 검색 범위, 시작 위치, 조회 개수를 전달한다.
    List<Product> queryByKeyword(String keyword, SearchType searchType, long offset, long limit);
}

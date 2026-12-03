package com.example.demo;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductQueryDslRepository;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// QueryDSL 검색 예제를 애플리케이션 시작 시 실행한다.
@Component
@RequiredArgsConstructor
@Slf4j
public class QueryDslApplication implements ApplicationRunner {
    private final ProductRepository repository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        var product1 = Product.builder().title("갤럭시 와치").description("삼성의 스마트 와치").build();
        var product2 = Product.builder().title("애플 와치").description("애플의 스마트 와치").build();
        var product3 = Product.builder().title("샤오미 와치").description("샤오미의 스마트 와치").build();
        var product4 = Product.builder().title("캠퍼스 와치").description("캠퍼스의 스마트 와치").build();
        // 검색에 사용할 샘플 상품을 저장한다.
        var products = List.of(product1, product2, product3, product4);
        repository.saveAll(products);

        // 제목과 설명 모두에서 "캠퍼스"를 검색하고 최대 10개를 조회한다.
        var result = repository.queryByKeyword("캠퍼스", ProductQueryDslRepository.SearchType.BOTH, 0, 10);
        log.info("result: {}", result);
        // 실습 데이터를 정리한다. 기존 Product 데이터도 모두 삭제되므로 주의한다.
        repository.deleteAll();
    }
}

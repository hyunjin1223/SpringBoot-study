package com.example.demo.repository;

import com.example.demo.model.Product;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.example.demo.model.QProduct.product;
import static com.example.demo.repository.ProductQueryDslRepository.SearchType.DESCRIPTION;
import static com.example.demo.repository.ProductQueryDslRepository.SearchType.TITLE;

// ProductQueryDslRepository의 사용자 정의 검색 로직을 구현한다.
@Repository
@RequiredArgsConstructor
public class ProductQueryDslRepositoryImpl implements ProductQueryDslRepository {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<Product> queryByKeyword(String keyword, SearchType searchType, long offset, long limit) {
        // 생성된 QProduct 타입으로 Product 엔티티의 필드를 타입 안전하게 참조한다.
        var query = jpaQueryFactory.selectFrom(product);
        // 검색 유형에 따라 제목, 설명 또는 두 필드에 조건을 추가한다.
        if (keyword != null && searchType != null) {
            if (searchType == TITLE) {
                query.where(product.title.contains(keyword));
            } else if (searchType == DESCRIPTION) {
                query.where(product.description.contains(keyword));
            } else {
                query.where(product.title.contains(keyword).or(product.description.contains(keyword)));
                // 두 조건을 모두 만족하게 하려면 and() 또는 여러 where 조건을 사용할 수 있다.
                // query.where(product.title.contains(keyword).and(product.description.contains(keyword)));
                // query.where(product.title.contains(keyword), product.description.contains(keyword));
            }
        }
        // 최신 ID부터 정렬하고 offset과 limit으로 조회 범위를 지정한다.
        return query.orderBy(product.id.desc())
                .offset(offset)
                .limit(limit)
                .fetch();
        // Stream 결과는 소비하는 동안 영속성 컨텍스트가 필요하므로 트랜잭션 범위를 확인해야 한다.
//        return query.orderBy(product.id.desc())
//                .offset(offset)
//                .limit(limit)
//                .stream();
    }
}

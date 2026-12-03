package com.example.demo.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// EntityManager를 사용하는 QueryDSL 쿼리 팩토리를 Spring Bean으로 등록한다.
@Configuration
public class QueryDslConfig {
    // 현재 영속성 컨텍스트와 연결된 EntityManager를 주입받는다.
    @PersistenceContext
    private EntityManager entityManager;
    // Repository 구현체에서 JPAQueryFactory를 주입받아 사용한다.
    @Bean
    public JPAQueryFactory jpaQueryFactory() {
        return new JPAQueryFactory(entityManager);
    }
}

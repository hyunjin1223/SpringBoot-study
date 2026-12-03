package com.example.demo.config;

import com.example.demo.model.Article;
import com.example.demo.model.Member;
import com.example.demo.model.Product;
import com.example.demo.model.ProductOrder;
import com.example.demo.repository.ArticleRepository;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.ProductOrderRepository;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Order(1)
public class DataInitializer implements ApplicationRunner {
    private final MemberRepository memberRepository;
    private final ArticleRepository articleRepository;
    private final ProductRepository productRepository;
    private final ProductOrderRepository productOrderRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 테이블이 비어 있을 때만 실습용 초기 데이터를 등록한다.
        // 회원 데이터가 없으면 기본 회원을 저장한다.
        if (memberRepository.count() == 0) {
            var members = List.of(
                    Member.builder().name("윤서준").email("SeojunYoon@hanbit.co.kr").age(10).build(),
                    Member.builder().name("윤광철").email("KwangcheolYoon@hanbit.co.kr").age(43).build(),
                    Member.builder().name("공미영").email("MiyeongKong@hanbit.co.kr").age(23).build(),
                    Member.builder().name("김도윤").email("DoyunKim@hanbit.co.kr").age(10).build()
            );
            memberRepository.saveAll(members);
        }

        // 게시글 데이터가 없으면 첫 번째 회원을 작성자로 한 예제 게시글을 만든다.
        if (articleRepository.count() == 0) {
            var member = memberRepository.findMember("윤서준").getFirst();
            for (int i = 0; i < 100; i++) {
                var article = Article.builder()
                        .title("제목 " + i)
                        .description("본문 " + i)
                        .member(member).build();
                articleRepository.save(article);
            }
        }

        // 상품 데이터가 없으면 쇼핑 실습용 상품을 저장한다.
        if (productRepository.count() == 0) {
            var products = List.of(
                    Product.builder().name("맥북").price(1200000).build(),
                    Product.builder().name("아이폰").price(1500000).build()
            );
            productRepository.saveAll(products);
        }
    }
}

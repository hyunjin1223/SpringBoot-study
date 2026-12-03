package com.example.demo;

import com.example.demo.model.Article;
import com.example.demo.model.Member;
import com.example.demo.repository.ArticleRepository;
import com.example.demo.repository.MemberRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;

import static org.springframework.data.domain.Sort.Direction.DESC;

// JPA 조회, 페이징, Query by Example 등을 실습한다.
@Component
@Slf4j
@RequiredArgsConstructor
@Order(2)
public class JpaApplication implements ApplicationRunner {
    private final MemberRepository memberRepository;
    private final ArticleRepository articleRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 기본 키 조회와 @Query로 선언한 사용자 정의 조회를 확인한다.
        var test = memberRepository.findById(1L);
        var member = memberRepository.findMember("윤서준").getFirst();

        // 조회한 회원을 게시글의 작성자로 연결해 저장한다.
        var article = Article.builder()
                .title("방학 첫날이다")
                .description("오늘은 열심히 방학 숙제를 했다")
                .member(member).build();
        articleRepository.save(article);

        var articles = articleRepository.findAll();
        log.info("{}", articles);

        // 첫 페이지에서 10개씩 조회하고 ID 내림차순으로 정렬한다.
        Pageable pageable = PageRequest.of(0, 10, Sort.by(DESC, "id"));
        var page = articleRepository.findAll(pageable);
        log.info("number {}", page.getNumber()); // 현재 페이지 번호
        log.info("numberOfElements {}", page.getNumberOfElements()); // 현재 페이지의 데이터 개수
        log.info("totalPages {}", page.getTotalPages());
        log.info("totalElements {}", page.getTotalElements());
        log.info("hasNext {}", page.hasNext());
        log.info("hasPrevious {}", page.hasPrevious());

        articles = page.getContent();
        //log.info("{}", articles);
        articles.forEach(a -> log.info("{}", a));

        // Example은 probe 객체의 값과 ExampleMatcher 조건을 이용해 조회한다.
        Example<Member> probe = Example.of(
                Member.builder().name("윤").age(10).build(),
                //ExampleMatcher.matchingAll() // = matching()
                //ExampleMatcher.matching().withIgnoreCase().withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING)
                //ExampleMatcher.matchingAny()
                ExampleMatcher.matchingAny().withIgnoreCase().withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING)
        );
        var members = memberRepository.findAll(probe);
        log.info("{}", members);

        // 영속성 컨텍스트는 엔티티를 관리하고, 같은 컨텍스트 안에서는 동일한 기본 키의 엔티티를 재사용한다.
        // 트랜잭션 안에서 관리 상태 엔티티를 변경하면 커밋 시 Dirty Checking으로 UPDATE가 반영된다.
        // ApplicationRunner는 웹 요청이 아니므로 OSIV가 적용되지 않는다.
        // 변경 감지를 확인하려면 이 실행 흐름에 @Transactional을 적용하고 엔티티가 관리 상태인지 확인해야 한다.

        // 서로 다른 Repository 호출에서 조회한 객체의 참조를 비교한다.
        var m1 = memberRepository.findMember("윤서준").getFirst();
        var m2 = memberRepository.findById(1L).get();
        if (m1 == m2) {
            log.info(">>> 동일 객체 : {} {}", m1, m2);
        } else {
            log.info(">>> 다른 객체 : {} {}", m1, m2);
        }

        // 현재 run()에는 @Transactional이 없으므로 이 변경이 커밋되어 DB에 반영된다고 볼 수 없다.
        // Dirty Checking을 확인하려면 트랜잭션 안에서 관리 상태 엔티티를 변경해야 한다.
        m1.setAge(99);
    }
}

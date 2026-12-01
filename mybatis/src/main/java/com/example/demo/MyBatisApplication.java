package com.example.demo;

import com.example.demo.mapper.ArticleMapper;
import com.example.demo.mapper.MemberMapper;
import com.example.demo.model.Article;
import com.example.demo.model.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MyBatisApplication implements ApplicationRunner {
    // MyBatis Mapper를 통해 회원과 게시글 SQL을 호출한다.
    private final MemberMapper memberMapper;
    private final ArticleMapper articleMapper;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        // 여러 SQL 문을 한 번에 허용하는 옵션은 기본적으로 비활성화되어 있다.
        // 아래 예시는 ${}로 전달한 정렬 조건에 SQL 조각이 삽입될 수 있음을 보여주는 위험한 입력 예시다.
        // 실제 요청값을 ${}에 그대로 전달하지 말고 허용된 컬럼과 정렬 방향만 검증해야 한다.
        //spring.datasource.url=jdbc:mysql://localhost:3306/mydb?allowMultiQueries=true
        //List<Member> members = memberMapper.selectAllOrderBy("id; DROP TABLE member; --", "desc");
        //log.info("Member count: {}", members.size());

        // XML Mapper에 정의된 COUNT 쿼리로 전체 회원 수를 조회한다.
        int count = memberMapper.selectAllCount();
        log.info("Member count: {}", count);

        // 이메일로 회원을 조회한다. 결과가 없으면 예외가 발생한다.
        Member member = memberMapper
                .selectByEmail("SeojunYoon@hanbit.co.kr")
                .orElseThrow();
        log.info("Member: {}", member);

        // 조회한 회원의 ID를 게시글에 연결해 새 게시글을 만든다.
        Article article = Article.builder()
                .title("Hello, MyBatis")
                .description("MyBatis is an SQL Mapper framework")
                .created(LocalDateTime.now())
                .updated(LocalDateTime.now())
                .memberId(member.getId())
                .build();
        // ArticleMapper의 어노테이션 SQL을 실행해 게시글을 저장한다.
        int inserted = articleMapper.insert(article);
        log.info("Inserted: rowCount {}", inserted);
        log.info("Inserted: {}", inserted);


        // 일괄 등록 실습을 실행하려면 아래 호출의 주석을 해제한다.
        // subscribeBatch();
    }

    // 같은 클래스 내부에서 직접 호출하면 Spring 프록시를 거치지 않아 이 메서드의 @Transactional이 적용되지 않는다.
    // 트랜잭션이 필요하면 외부 Bean에서 호출하거나 트랜잭션 경계를 가진 별도 서비스로 분리한다.
    //@Transactional
    public void subscribeBatch() {
        List<Member> members = List.of(
                Member.builder().name("홍길동6").email("GildongHong6@hanbit.co.kr").age(16).build(), // 재고 차감
                Member.builder().name("홍길동7").email("GildongHong7@hanbit.co.kr").age(16).build(),
                Member.builder().name("홍길동8").email("GildongHong1@hanbit.co.kr").age(16).build(), // 사용자 포인트 차감
                Member.builder().name("홍길동9").email("GildongHong9@hanbit.co.kr").age(16).build(),
                Member.builder().name("홍길동10").email("GildongHong10@hanbit.co.kr").age(16).build()
        );
        // 목록의 회원을 차례로 INSERT 한다.
        for (Member member : members) {
            memberMapper.insert(member);
            log.info("inserted {}", member);
        }
    }
}

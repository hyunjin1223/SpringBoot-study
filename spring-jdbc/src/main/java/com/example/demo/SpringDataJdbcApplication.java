package com.example.demo;

import com.example.demo.model.Member;
import com.example.demo.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SpringDataJdbcApplication implements ApplicationRunner {
    private final MemberRepository memberRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Spring Data JDBC Repository를 이용해 회원을 저장한다.
        memberRepository.save(Member.builder()
                .name("정수빈")
                .email("SubinJung@hanbit.co.kr")
                .age(10).build());
        memberRepository.save(Member.builder()
                .name("윤지웅")
                .email("JieungYoon@hanbit.co.kr")
                .age(10).build());
        // 기본 제공 메서드로 전체 회원과 데이터 개수를 조회한다.
        var members = memberRepository.findAll();
        log.info("{}", members);

        long count = memberRepository.count();
        log.info("count = {}", count);

        // 메서드 이름을 바탕으로 생성된 쿼리로 회원을 검색한다.
        Member member = memberRepository.findByName("윤지웅").getFirst();
        log.info("member = {}", member);
        // 조회한 회원을 삭제한다.
        memberRepository.delete((member));

        member = memberRepository.findByNameOrEmail("윤서준", "SubinJung@hanbit.co.kr").getFirst();
        log.info("member = {}", member);
        memberRepository.delete((member));
    }
}

package com.example.demo;

import com.example.demo.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.stereotype.Component;

// 텍스트 인덱스를 이용한 게시글 검색과 문서 업데이트를 실습한다.
@Component
@RequiredArgsConstructor
@Slf4j
public class ArticleApplication implements ApplicationRunner {
    private final ArticleRepository articleRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 제목과 설명의 텍스트 인덱스를 대상으로 여러 검색어 중 하나라도 일치하는 문서를 찾는다.
        TextCriteria criteria = TextCriteria
                .forDefaultLanguage()
                .matchingAny("제주", "성산일출봉", "바다");
        var result = articleRepository.findByOrderByScoreDesc(criteria);
        result.forEach(article -> log.info("article={}", article));

        // 이름이 일치하는 문서의 이메일 필드를 업데이트한다.
        int count = articleRepository.updateEmailByName("윤서준", "SeojunYoon@campus.co.kr");
        log.info("count={}", count);

        result = articleRepository.findByAuthor("윤서준", "SeojunYoon@campus.co.kr");
        result.forEach(article -> log.info("article={}", article));
    }
}

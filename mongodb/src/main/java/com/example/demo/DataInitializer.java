package com.example.demo;

import com.example.demo.dto.PharmacyJson;
import com.example.demo.model.Article;
import com.example.demo.model.Pharmacy;
import com.example.demo.repository.ArticleRepository;
import com.example.demo.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

// 애플리케이션 시작 시 JSON 리소스를 MongoDB 컬렉션에 적재한다.
@Component
@RequiredArgsConstructor
@Order(0)
@Slf4j
public class DataInitializer implements ApplicationRunner {
    private final ObjectMapper objectMapper;
    @Value("classpath:data/pharmacy.json")
    private Resource pharmacyJsonResource;
    @Value("classpath:data/article.json")
    private Resource articleJsonResource;
    private final PharmacyRepository pharmacyRepository;
    private final ArticleRepository articleRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 다른 Runner보다 먼저 샘플 문서를 준비한다. @Order(0)으로 실행 순서를 지정한다.
        loadPharmacies();
        loadArticles();
    }

    public void loadPharmacies() throws IOException {
        // 컬렉션에 데이터가 이미 있으면 초기 JSON을 다시 적재하지 않는다.
        if (pharmacyRepository.count() > 0) {
            log.info("MongoDB has {} pharmacies", pharmacyRepository.count());
            return;
        }

        try (InputStream is = pharmacyJsonResource.getInputStream()) {
            // JSON 구조를 DTO로 읽은 뒤 MongoDB 문서 모델로 변환한다.
            List<PharmacyJson> pharmacyJsons = objectMapper.readValue(
                    is,
                    new TypeReference<List<PharmacyJson>>() {}
            );
            var pharmacies = pharmacyJsons.stream().map(this::toEntity).toList();
            pharmacyRepository.saveAll(pharmacies);
            log.info("MongoDB initialized {} pharmacies", pharmacies.size());
        }
    }

    // JSON 좌표를 Spring Data MongoDB의 Point로 변환한다.
    private Pharmacy toEntity(PharmacyJson dto) {
        Point point = new Point(
                dto.getLocation().getX(), // 경도
                dto.getLocation().getY()  // 위도
        );

        return Pharmacy.builder()
                .name(dto.getName())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .location(point)
                .build();
    }

    private void loadArticles() throws IOException {
        // 게시글 컬렉션도 비어 있을 때만 JSON 데이터를 적재한다.
        if (articleRepository.count() > 0) {
            log.info("MongoDB has {} articles", articleRepository.count());
            return;
        }

        try (InputStream is = articleJsonResource.getInputStream()) {
            List<Article> articles = objectMapper.readValue(
                    is,
                    new TypeReference<List<Article>>() {}
            );
            articleRepository.saveAll(articles);
            log.info("MongoDB initialized {} articles", articles.size());
        }
    }
}

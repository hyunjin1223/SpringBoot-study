package com.example.demo.repository;

import com.example.demo.model.Article;
import com.example.demo.model.Member;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

// 게시글 문서의 기본 CRUD와 파생 쿼리, 텍스트 검색을 제공한다.
@Repository
public interface ArticleRepository extends MongoRepository<Article, String> {
    List<Member> findByName(String name);
    List<Member> findByNameAndEmail(String name, String email);
    List<Member> findByNameOrEmail(String name, String email);
    List<Member> findByNameStartingWith(String name);
    List<Member> findByNameEndingWith(String name);
    List<Member> findByNameContaining(String name);
    List<Member> findByNameLike(String name); // containing "name" equals to like "%name%"

    // TextCriteria로 검색하고 점수 또는 지정한 필드 기준으로 정렬·페이징한다.
    List<Article> findBy(TextCriteria criteria, Sort sort);
    List<Article> findBy(TextCriteria criteria, Pageable pageable);
    List<Article> findByOrderByScoreDesc(TextCriteria criteria);
    List<Article> findByEmail(String email, TextCriteria criteria, Sort sort);

    // MongoDB JSON 형태의 쿼리로 작성자 이름과 이메일을 함께 조회한다.
    @Query("{name: ?0, email: ?1}")
    List<Article> findByAuthor(String name, String email);

    // 조건에 맞는 문서의 email 필드를 부분 업데이트한다.
    @Query("{name: ?0}")
    @Update("{$set: {email: ?1}}")
    int updateEmailByName(String name, String email);
}

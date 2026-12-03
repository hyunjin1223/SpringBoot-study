package com.example.demo.repository;

import com.example.demo.model.Article;
import com.example.demo.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// JpaRepository의 기본 CRUD에 회원 기준 삭제 메서드를 추가한다.
@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    public int deleteByMember(Member member);
}

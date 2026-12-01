package com.example.demo.mapper;

import com.example.demo.model.Article;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

// SQL을 어노테이션으로 선언하는 Mapper다.
@Mapper
public interface ArticleMapper {
    // 조회 컬럼과 Java 필드 이름이 다른 항목을 명시적으로 매핑한다.
    @Results(id="articleResult", value={
            @Result(property="title", column="title"),
            @Result(property="description", column="description"),
            @Result(property="memberId", column="member_id")
    })
    @Select("SELECT * FROM article")
    List<Article> selectAll();

    @Select("SELECT COUNT(*) FROM article")
    int selectAllCount();

    // 위에서 정의한 결과 매핑을 재사용한다.
    @ResultMap("articleResult")
    @Select("SELECT * FROM article WHERE id=#{id}")
    Optional<Article> selectById(@Param("id") Long id);

    @Select("SELECT * FROM article WHERE member_id=#{memberId}")
    @ResultMap("articleResult")
    List<Article> selectByMemberId(@Param("memberId") Long memberId);

// 데이터베이스에 따라 SYSDATE() 대신 CURRENT_TIMESTAMP를 사용할 수 있다.
//    @Insert("""
//        INSERT INTO article(title, description, created, updated, member_id)
//            VALUES(#{article.title}, #{article.description}, SYSDATE(), SYSDATE(), #{article.memberId})
//    """)
    @Insert("""
        INSERT INTO article(title, description, created, updated, member_id)
            VALUES(#{article.title}, #{article.description}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, #{article.memberId})
    """)
    // INSERT 후 생성된 기본 키를 Article.id에 채운다.
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(@Param("article") Article article);

    @Update("""
        UPDATE article
            SET title=#{title}, description=#{description}, updated=CURRENT_TIMESTAMP
            WHERE id=#{id}
    """)
    int update(@Param("id") Long id, @Param("title") String title, @Param("description") String description);

    @Delete("DELETE FROM article WHERE id=#{id}")
    int deleteById(@Param("id") Long id);

    @Delete("DELETE FROM article WHERE member_id=#{memberId}")
    int deleteByMemberId(@Param("memberId") Long memberId);

    @Delete("DELETE FROM article")
    int deleteAll();
}

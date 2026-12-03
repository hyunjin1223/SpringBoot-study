package com.example.demo.repository;

import com.example.demo.model.Member;
import com.example.demo.model.MemberStats;
import com.example.demo.model.MemberStatsNative;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// JpaRepository가 기본 CRUD와 페이징 기능을 제공한다.
public interface MemberRepository extends JpaRepository<Member, Long> {
    // 아래 메서드들은 같은 이름 조건 조회를 서로 다른 접두어로 표현한다.
    List<Member> findAllByName(String name);
    List<Member> findByName(String name);
    List<Member> findByNameIs(String name);
    List<Member> findByNameEquals(String name);

    // getBy, queryBy, readBy, searchBy도 파생 쿼리 접두어로 사용할 수 있다.
    List<Member> getByName(String name);
    List<Member> queryByName(String name);
    List<Member> readByName(String name);
    List<Member> searchByName(String name);

    // 이름과 이메일 조건을 모두 만족하는 회원을 조회한다.
    List<Member> findByNameAndEmail(String name, String email);

    // 이름 또는 이메일 조건 중 하나를 만족하는 회원을 조회한다.
    List<Member> findByNameOrEmail(String name, String email);

    // 이름의 시작·끝·포함 여부로 문자열을 검색한다.
    List<Member> findByNameStartingWith(String name);

    List<Member> findByNameEndingWith(String name);

    List<Member> findByNameContaining(String name);

    // LIKE 검색에서는 전달하는 문자열에 % 와일드카드를 포함한다. 예: findByNameLike("%윤%")
    List<Member> findByNameLike(String name);

    // 나이 값이 NULL인지 확인한다.
    List<Member> findByAgeIsNull();

    List<Member> findByAgeIsNotNull();

    List<Member> findByAgeIs(Integer age);

    // 나이의 비교 연산자를 이용해 회원을 조회한다.
    List<Member> findByAgeGreaterThan(Integer age);
    List<Member> findByAgeAfter(Integer age);

    List<Member> findByAgeGreaterThanEqual(Integer age);

    List<Member> findByAgeLessThan(Integer age);
    List<Member> findByAgeBefore(Integer age);

    List<Member> findByAgeLessThanEqual(Integer age);

    List<Member> findByAgeBetween(Integer min, Integer max);

    // 메서드 이름의 And와 Or를 조합해 여러 조건을 표현할 수 있다.
    List<Member> findByNameIsAndEmailIsOrAgeIsGreaterThan(String name, String email, Integer age);
    List<Member> queryByNameEqualsAndEmailIsOrAgeGreaterThan(String name, String email, Integer age);
    List<Member> searchByNameAndEmailOrAgeGreaterThan(String name, String email, Integer age);

    // 정렬 조건도 메서드 이름으로 지정할 수 있다.
    List<Member> findByOrderByNameAsc();

    List<Member> findByOrderByNameDesc();

    List<Member> findByOrderByNameAscAgeDesc();

    // 검색 조건과 정렬 조건이 길어지면 Sort 객체를 사용하는 편이 읽기 쉽다.
    List<Member> findByNameContainingOrderByNameAsc(String name);

    // First와 Top으로 정렬 결과 중 일부 개수만 가져올 수 있다.
    Member findFirstByOrderByAgeAsc();
    Member findTopByOrderByAgeAsc();

    List<Member> findFirst2ByOrderByAgeAsc();
    List<Member> findTop2ByOrderByAgeAsc();

    // Sort 객체를 전달해 여러 정렬 기준을 동적으로 지정한다.
    List<Member> findByNameContaining(String name, Sort sort);

    // Pageable 객체로 페이지 번호, 페이지 크기, 정렬 기준을 함께 전달한다.
    Page<Member> findByNameContaining(String name, Pageable pageable);

    // 삭제 파생 쿼리는 변경 작업이므로 트랜잭션 안에서 실행해야 한다.
    //@Transactional
    int deleteByEmail(String email);

    //@Transactional
    int deleteByName(String name);

    @Query("SELECT m FROM Member m WHERE m.name = :name")
    List<Member> findMember(@Param("name") String name);

    @Query("SELECT m FROM Member m WHERE m.name = :name AND m.email = :email")
    List<Member> findMember(@Param("name") String name, @Param("email") String email);

    @Query("""
            SELECT m.name, m.email, COUNT(a.id) as count
                FROM Member m LEFT JOIN Article a ON a.member = m
                GROUP BY m ORDER BY count DESC
    """)
    List<Object[]> getMemberStatsObject();

    @Query("""
        SELECT new com.example.demo.model.MemberStats(m.name, m.email, COUNT(a.id) as count)
            FROM Member m LEFT JOIN Article a ON a.member = m
            GROUP BY m ORDER BY count DESC
    """)
    List<MemberStats> getMemberStats();

    @Modifying
    @Transactional
    @Query("UPDATE Member m SET m.age = :age")
    int setMemberAge(Integer age);

    @Query(value="""
        SELECT m.name, m.email, count(a.id) AS count
            FROM member m LEFT JOIN article a ON m.id = a.member_id
            GROUP BY m.id ORDER BY count DESC
    """, nativeQuery = true)
    List<Object[]> getMemberStatsNativeObjects();

    @Query(value="""
        SELECT m.name, m.email, count(a.id) AS count
            FROM member m LEFT JOIN article a ON m.id = a.member_id
            GROUP BY m.id ORDER BY count DESC
    """, nativeQuery = true)
    List<MemberStatsNative> getMemberStatsNative();
}

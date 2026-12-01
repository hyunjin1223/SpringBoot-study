# Spring JDBC

## Spring JDBC란?

Spring JDBC는 JDBC를 사용할 때 반복되는 연결, SQL 실행, 예외 처리 등의 코드를 줄여 주는 데이터 접근 기능이다.

이 프로젝트에서는 `JdbcTemplate`을 이용한 SQL 실행과 Spring Data JDBC의 Repository 방식을 함께 살펴본다.

## JdbcTemplate

`JdbcTemplate`은 SQL 실행과 JDBC 리소스 관리를 도와준다. `update()`로 데이터를 변경하고 `query()`로 조회 결과를 객체로 변환할 수 있다.

```java
String sql = "INSERT INTO member (name, email, age) VALUES (?, ?, ?)";
int rowCount = jdbcTemplate.update(sql, "홍길동", "GildongHong@example.com", 16);
```

- `?`에 전달한 값은 순서대로 바인딩된다.
- `update()`는 변경된 행의 수를 반환한다.
- 조회 결과는 `RowMapper` 또는 람다식을 이용해 객체로 매핑할 수 있다.

## NamedParameterJdbcTemplate

`NamedParameterJdbcTemplate`은 `?` 대신 `:name`처럼 이름이 있는 파라미터를 사용한다. 파라미터의 의미를 SQL에서 바로 확인할 수 있다.

```java
String sql = "INSERT INTO member (name, email, age) VALUES (:name, :email, :age)";

MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue("name", "홍길순")
        .addValue("email", "GilsoonHong@example.com")
        .addValue("age", 15);

namedParameterJdbcTemplate.update(sql, params);
```

파라미터는 `Map`, `MapSqlParameterSource`, `BeanPropertySqlParameterSource` 등으로 전달할 수 있다. `BeanPropertySqlParameterSource`는 객체의 프로퍼티 이름을 SQL 파라미터 이름과 연결한다.

## 자동 생성 키 조회

INSERT 과정에서 데이터베이스가 생성한 기본 키를 받아야 한다면 `GeneratedKeyHolder`를 사용할 수 있다.

```java
KeyHolder keyHolder = new GeneratedKeyHolder();
namedParameterJdbcTemplate.update(sql, params, keyHolder, new String[] {"id"});

// 생성된 기본 키가 있는지 확인한 후 Long으로 변환한다.
Number generatedKey = keyHolder.getKey();
if (generatedKey == null) {
        throw new IllegalStateException("생성된 기본 키를 가져오지 못했습니다.");
}
Long id = generatedKey.longValue();
```

`getKey()`는 생성된 키가 없으면 `null`을 반환할 수 있으므로, `longValue()`를 호출하기 전에 null 여부를 확인해야 한다. 또한 `getKey()`는 단일 행에서 하나의 숫자형 키를 조회하는 경우에 사용한다.

## RowMapper

`RowMapper`는 조회 결과의 한 행을 Java 객체로 변환한다. 프로젝트에서는 조회된 `ResultSet`의 `id`, `name`, `email`, `age`를 `Member` 객체에 담는다.

## Spring Data JDBC

Spring Data JDBC는 Repository 인터페이스를 통해 기본적인 CRUD 작업과 메서드 이름 기반 조회를 제공한다.

### 엔티티 매핑

```java
@Table
@Data
@Builder
public class Member {
    @Id
    private Long id;
    private String name;
    private String email;
    private Integer age;
}
```

- `@Table`: 클래스를 데이터베이스 테이블과 매핑한다.
- `@Id`: 기본 키 필드를 지정한다.

### Repository

```java
public interface MemberRepository extends CrudRepository<Member, Long> {
    List<Member> findByName(String name);
    List<Member> findByNameAndEmail(String name, String email);

    @Query("SELECT * FROM member WHERE age >= :min AND age <= :max")
    List<Member> findByAgeRange(int min, int max);
}
```

`CrudRepository`가 제공하는 `save()`, `findAll()`, `count()`, `delete()` 등을 사용할 수 있다. 메서드 이름으로 조회 조건을 표현할 수 있고, `@Query`로 SQL을 직접 지정할 수도 있다.

## 프로젝트 실행

현재 `application.properties`는 MySQL 연결을 사용한다. 실행하려면 MySQL 서버와 `mydb` 데이터베이스를 준비하고 접속 정보를 환경에 맞게 설정해야 한다. 또한 `member` 테이블에는 `id`, `name`, `email`, `age` 컬럼이 필요하며, `email`에는 `UNIQUE` 제약 조건이 적용되어야 한다.

두 개의 `ApplicationRunner`가 애플리케이션 시작 시 실행된다.

- `SpringJdbcApplication`: `JdbcTemplate`과 `NamedParameterJdbcTemplate` 실습
- `SpringDataJdbcApplication`: `MemberRepository`를 이용한 CRUD 실습

두 Runner는 같은 테이블을 사용하지만 등록하는 이메일은 서로 다르다. 다만 `SpringJdbcApplication`은 데이터를 삭제하지 않으므로 재실행할 때 기존 데이터와 중복되지 않도록 주의해야 한다. 실행 순서를 지정하려면 `@Order` 또는 `Ordered`를 사용할 수 있다.

## 정리

- **JdbcTemplate**: JDBC SQL 실행과 리소스 처리를 단순화
- **NamedParameterJdbcTemplate**: 이름 기반 파라미터 바인딩
- **RowMapper**: 조회 결과 행을 Java 객체로 변환
- **KeyHolder**: INSERT 후 생성된 기본 키 조회
- **Spring Data JDBC**: Repository 기반 CRUD와 조회 메서드 제공
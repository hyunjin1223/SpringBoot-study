# MyBatis

## MyBatis란?

MyBatis는 SQL을 직접 작성하고 조회 결과를 Java 객체와 매핑하는 SQL Mapper 프레임워크다. SQL은 XML Mapper나 Mapper 인터페이스의 어노테이션에 작성할 수 있다.

## Mapper 인터페이스와 XML Mapper

Mapper 인터페이스는 SQL을 호출할 메서드를 정의한다. `@Mapper`를 붙이면 MyBatis가 구현체를 생성한다.

```java
@Mapper
public interface MemberMapper {
    Optional<Member> selectById(@Param("id") Long id);
    int insert(@Param("member") Member member);
}
```

- `@Mapper`: 인터페이스를 MyBatis Mapper로 등록한다.
- `@Param`: SQL에서 사용할 파라미터 이름을 지정한다.

XML Mapper의 `namespace`는 Mapper 인터페이스의 전체 경로와 일치해야 하며, SQL의 `id`는 호출할 메서드 이름과 연결된다.

```xml
<mapper namespace="com.example.demo.mapper.MemberMapper">
    <resultMap id="memberResult" type="com.example.demo.model.Member">
        <result column="name" property="name" />
        <result column="email" property="email" />
        <result column="age" property="age" />
    </resultMap>

    <select id="selectAll" resultMap="memberResult">
        SELECT * FROM member
    </select>
</mapper>
```

`resultMap`은 조회 결과의 컬럼을 Java 객체의 필드에 연결한다. 현재 예제에서는 `selectAll`에서 `memberResult`를 사용하며, 필요하면 `<id>`로 기본 키 매핑을 명시할 수 있다.

### `#{}`와 `${}`

- `#{}`: PreparedStatement의 값 바인딩에 사용한다. 일반적인 입력값은 이 방식을 사용한다.
- `${}`: SQL 문자열에 값을 직접 삽입한다. 컬럼명이나 정렬 방향 등에 사용하지만 SQL Injection 위험이 있으므로 허용된 값만 사용하도록 검증해야 한다.

현재 `selectAllOrderBy`는 `${order}`, `${dir}`를 사용하므로 정렬 컬럼과 `ASC`·`DESC` 값을 제한해야 한다.

## 어노테이션 Mapper

SQL을 XML 대신 Mapper 메서드에 직접 작성할 수도 있다. 프로젝트의 `ArticleMapper`가 이 방식을 사용한다.

| 어노테이션 | 역할 |
|---|---|
| `@Select`, `@Insert` | 조회 및 등록 |
| `@Update`, `@Delete` | 수정 및 삭제 |
| `@Results`, `@ResultMap` | 조회 결과 매핑 |
| `@Options` | 자동 생성 키 등 실행 옵션 지정 |

`@Options(useGeneratedKeys = true, keyProperty = "id")`를 사용하면 INSERT 후 생성된 기본 키를 객체의 `id` 필드에 설정할 수 있다.

## 파라미터와 트랜잭션

`Member`와 `Article`은 SQL에 전달할 값과 조회 결과를 담는 모델 객체다. `@Param("member")`로 전달한 객체는 XML에서 `#{member.name}`처럼 필드에 접근할 수 있다. 게시글의 `created`, `updated`는 `LocalDateTime`으로 날짜와 시간을 표현한다.

여러 SQL을 하나의 작업 단위로 처리할 때는 Spring의 `@Transactional`을 사용할 수 있다. 프록시 방식으로 적용되므로 같은 클래스 내부에서 자기 메서드를 직접 호출하면 트랜잭션이 적용되지 않을 수 있다. 현재 `subscribeBatch()`는 일괄 등록 예제이며 호출 부분과 `@Transactional`이 주석 처리되어 있다.

## 프로젝트 실행

`application.properties`에는 XML Mapper 위치가 설정되어 있다.

```properties
mybatis.mapper-locations=classpath:mapper/**/*.xml
```

프로젝트는 H2 또는 MySQL을 사용할 수 있다. H2로 실행하면 별도 DB 서버가 필요하지 않으며, MySQL을 사용할 때는 접속 정보를 환경에 맞게 설정한다. `schema.sql`은 테이블을 생성하고 `data.sql`은 초기 데이터를 등록한다. `MyBatisApplication`의 `ApplicationRunner`는 회원 조회와 게시글 등록 예제를 실행한다.

Windows PowerShell에서 프로젝트 폴더로 이동한 뒤 실행한다.

```powershell
# 테스트
.\gradlew.bat test

# 빌드
.\gradlew.bat build
```

## 정리

- **MyBatis**: SQL을 직접 작성하고 Java 객체와 매핑하는 프레임워크
- **Mapper**: SQL을 호출하는 인터페이스
- **XML Mapper**: `namespace`와 SQL의 `id`로 Mapper 메서드와 SQL을 연결
- **`#{}`**: PreparedStatement 방식의 값 바인딩
- **`${}`**: SQL 문자열에 직접 삽입하므로 입력값 검증 필요
- **ResultMap**: 조회 결과를 Java 객체의 필드에 매핑
- **`@Options`**: 자동 생성 키 등 SQL 실행 옵션 지정
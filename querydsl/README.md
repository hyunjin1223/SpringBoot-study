# QueryDSL

## QueryDSL이란?

QueryDSL은 Java 코드로 SQL과 JPQL 형태의 쿼리를 작성할 수 있도록 지원하는 라이브러리다. 필드와 조건을 코드로 표현하므로 타입 안전성을 높이고 동적 검색 조건을 구성하기 쉽다.

현재 프로젝트에서는 JPA와 함께 사용해 상품 제목과 설명을 검색한다.

## Q 타입

QueryDSL은 엔티티를 기반으로 Q 타입을 생성한다. `Product` 엔티티에 대응하는 `QProduct`를 통해 `product.title`, `product.description`처럼 필드를 참조할 수 있다.

Q 타입은 Annotation Processor가 빌드 과정에서 생성하므로 직접 작성하지 않는다. 처음 프로젝트를 열었을 때 Q 타입을 찾지 못하면 Gradle 동기화 후 `compileJava` 또는 `build`를 실행한다.

## JPAQueryFactory 설정

`QueryDslConfig`는 JPA의 `EntityManager`를 사용해 `JPAQueryFactory`를 Bean으로 등록한다.

```java
@Configuration
public class QueryDslConfig {
    @PersistenceContext
    private EntityManager entityManager;

    @Bean
    public JPAQueryFactory jpaQueryFactory() {
        return new JPAQueryFactory(entityManager);
    }
}
```

Repository 구현체는 주입받은 `JPAQueryFactory`로 쿼리를 작성한다.

## 사용자 정의 Repository

Spring Data JPA의 기본 메서드 외에 직접 쿼리를 작성하려면 사용자 정의 Repository 인터페이스와 구현 클래스를 구성한다.

- `ProductQueryDslRepository`: 검색 메서드 선언
- `ProductQueryDslRepositoryImpl`: QueryDSL 검색 로직 구현
- `ProductRepository`: `JpaRepository`와 사용자 정의 인터페이스 상속

## 동적 검색 조건

`SearchType`에 따라 검색할 필드를 선택한다.

| SearchType | 검색 대상 |
|---|---|
| `TITLE` | 상품 제목 |
| `DESCRIPTION` | 상품 설명 |
| `BOTH` | 제목 또는 설명 |

```java
var query = jpaQueryFactory.selectFrom(product);

if (keyword != null && searchType != null) {
    if (searchType == TITLE) {
        query.where(product.title.contains(keyword));
    } else if (searchType == DESCRIPTION) {
        query.where(product.description.contains(keyword));
    } else {
        query.where(product.title.contains(keyword)
                .or(product.description.contains(keyword)));
    }
}

return query.orderBy(product.id.desc())
        .offset(offset)
        .limit(limit)
        .fetch();
```

- `selectFrom()`: 조회할 엔티티를 지정한다.
- `where()`, `contains()`: 검색 조건을 구성한다.
- `and()`, `or()`: 조건을 결합한다.
- `orderBy()`: 정렬 기준을 지정한다.
- `offset()`, `limit()`: 조회 시작 위치와 조회 개수를 지정한다.
- `fetch()`: 쿼리를 실행하고 결과 목록을 반환한다.

## 실행 흐름

`QueryDslApplication`은 샘플 상품 네 개를 저장하고 `BOTH` 조건으로 "캠퍼스"를 검색한다. 실행 마지막에 `repository.deleteAll()`로 상품 데이터를 모두 삭제하므로, 기존 데이터를 보관해야 하는 DB에서는 해당 코드를 확인한 뒤 실행한다.

현재 `application.properties`는 Hibernate SQL 출력과 포맷팅을 활성화한다. H2가 런타임 의존성으로 포함되어 있어 기본 학습 환경은 H2다.

Q 타입 생성과 테스트는 Windows PowerShell에서 다음 명령으로 확인할 수 있다.

```powershell
.\gradlew.bat clean compileJava
.\gradlew.bat test
```

## 정리

- **QueryDSL**: Java 코드로 타입 안전한 쿼리를 작성하는 라이브러리
- **Q 타입**: 엔티티 필드를 코드에서 참조하도록 생성되는 클래스
- **JPAQueryFactory**: QueryDSL 쿼리 작성의 진입점
- **사용자 정의 Repository**: Spring Data 기본 기능에 직접 작성한 쿼리를 추가
- **동적 쿼리**: 조건에 따라 `where()` 절을 선택적으로 구성
- **offset / limit**: 조회 시작 위치와 조회 개수를 지정

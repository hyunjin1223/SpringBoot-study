# JPA

## JPA란?

JPA(Java Persistence API)는 Java 객체와 관계형 데이터베이스 테이블을 매핑하는 표준 ORM 기술이다. Spring Data JPA는 Repository 인터페이스로 JPA 기능을 간단하게 사용할 수 있도록 지원한다.

현재 프로젝트는 회원, 게시글, 상품, 주문 엔티티를 이용해 객체 매핑과 조회 방법을 실습한다.

## Entity와 테이블 매핑

`@Entity`가 붙은 클래스는 JPA가 관리하는 엔티티가 된다. `@Table`, `@Column`으로 테이블과 컬럼의 이름 및 제약 조건을 지정할 수 있다.

```java
@Entity
@Table(name = "member")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;
}
```

- `@Entity`: 클래스를 엔티티로 지정한다.
- `@Id`, `@GeneratedValue`: 기본 키와 생성 전략을 지정한다.
- `@Column`: 컬럼의 이름, 길이, NULL 허용 여부 등을 지정한다.
- `@Transient`: 데이터베이스 컬럼으로 매핑하지 않을 필드를 지정한다.

## 엔티티 연관관계

현재 `Article`과 `ProductOrder`는 `@ManyToOne`으로 `Member` 또는 `Product`를 참조한다. 여러 게시글이나 주문이 하나의 회원·상품에 연결되는 관계다.

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "member_id")
private Member member;
```

`@JoinColumn`은 외래 키 컬럼을 지정한다. `@ManyToOne`의 기본 Fetch 전략은 `EAGER`이며, 필요할 때 연관 엔티티를 조회하려면 `LAZY`를 명시할 수 있다.

## JPA Auditing

`DemoApplication`의 `@EnableJpaAuditing`을 활성화하면 `Article`의 `@CreatedDate`, `@LastModifiedDate`로 생성·수정 시각을 자동 기록할 수 있다.

## JpaRepository와 파생 쿼리

`JpaRepository<Entity, ID>`를 상속하면 기본 CRUD와 페이징 기능을 사용할 수 있다.

```java
public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByName(String name);
    List<Member> findByNameAndEmail(String name, String email);
    List<Member> findByAgeBetween(Integer min, Integer max);
}
```

메서드 이름의 `And`, `Or`, `Containing`, `GreaterThan`, `Between`, `OrderBy` 등을 분석해 조회 쿼리를 생성한다.

## JPQL과 Native SQL

`@Query`로 직접 쿼리를 작성할 수 있다.

- JPQL: 엔티티와 필드를 기준으로 작성한다.
- Native SQL: 실제 데이터베이스 테이블과 컬럼명을 사용한다.
- `@Modifying`: `UPDATE`, `DELETE` 등 데이터를 변경하는 쿼리에 사용하며 트랜잭션 안에서 실행해야 한다.

벌크 연산은 영속성 컨텍스트를 거치지 않고 DB에 직접 반영된다. 관리 중인 엔티티와 DB 값이 달라질 수 있으므로 `@Modifying(clearAutomatically = true)`로 실행 후 영속성 컨텍스트를 비울 수 있다.

현재 `MemberRepository`에는 회원 조회, 통계, 나이 일괄 변경 예제가 있다.

## DTO와 인터페이스 프로젝션

엔티티 전체가 아닌 조회에 필요한 값만 가져오는 방법이다.

- DTO 프로젝션: JPQL의 `new 패키지.클래스(...)`로 DTO를 생성한다.
- 인터페이스 프로젝션: 컬럼 별칭과 일치하는 getter를 가진 인터페이스로 결과를 받는다.
- Native SQL 프로젝션: SQL 결과를 인터페이스에 매핑한다.

현재 `MemberStats`, `MemberStatsNative`로 회원별 게시글 통계를 조회한다.

## 정렬과 페이징

`Sort`는 정렬 기준을, `Pageable`은 페이지 번호·크기·정렬 조건을 지정한다.

```java
Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id"));
Page<Member> page = memberRepository.findAll(pageable);
```

`Page`에서 현재 페이지와 전체 페이지·데이터 수, 이전·다음 페이지 존재 여부를 확인할 수 있다. 페이지 번호는 0부터 시작한다.

## Query by Example

`Example`은 조건을 담은 probe 객체와 `ExampleMatcher`로 검색한다. 현재 예제는 이름 또는 나이 조건에 대소문자 무시와 문자열 포함 검색을 조합한다.

## 영속성 컨텍스트와 변경 감지

영속성 컨텍스트는 JPA가 엔티티를 관리하는 공간이다. 동일한 기본 키의 엔티티를 1차 캐시에서 재사용해 동일성을 보장한다.

트랜잭션 안에서 관리 상태인 엔티티를 변경하면 커밋 시 Dirty Checking으로 DB에 반영된다. 따라서 엔티티의 관리 상태와 트랜잭션 범위를 확인해야 한다.

현재 `JpaApplication.run()`에는 `@Transactional`이 적용되어 있지 않으므로 `m1.setAge(99)`가 DB에 반영된다고 단정할 수 없다. 변경 감지를 확인하려면 트랜잭션 안에서 조회하고 값을 변경해야 한다.

## 초기 데이터와 실행 순서

`DataInitializer`는 회원, 게시글, 상품 데이터가 비어 있을 때 샘플 데이터를 저장한다. `@Order(1)`이므로 `JpaApplication`의 `@Order(2)`보다 먼저 실행되며, `ShoppingApplication`은 주문과 상품 조회를 실습한다.

기본 실행은 `build.gradle`에 포함된 H2를 사용한다. MySQL을 사용하려면 `application.properties`에 접속 URL과 계정 정보를 설정한다.

## DDL 스크립트 생성

`application-ddl.properties`는 Hibernate 메타데이터로 DDL 파일을 생성하는 프로필 설정이다. DB에 직접 적용하지 않고 `build/generated/ddl/create.sql`을 만든다.

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=ddl'
```

운영 환경에서는 생성된 DDL을 검토한 뒤 버전 관리 도구로 적용할 수 있다. Flyway는 관련 학습 주제지만 현재 프로젝트에는 의존성이 포함되어 있지 않다.

## 정리

- **JPA**: Java 객체와 관계형 데이터베이스를 매핑하는 ORM 표준
- **Entity**: JPA가 관리하는 객체
- **JpaRepository**: 기본 CRUD와 정렬·페이징 기능 제공
- **파생 쿼리**: 메서드 이름을 분석해 조회 조건 생성
- **JPQL**: 엔티티와 필드를 기준으로 작성하는 쿼리
- **Projection**: 조회 결과에서 필요한 데이터만 선택
- **영속성 컨텍스트**: 엔티티 관리와 1차 캐시 제공
- **Dirty Checking**: 커밋 시 관리 상태 엔티티의 변경 사항 반영
- **JPA Auditing**: 생성·수정 시각 등 감사 정보 자동 기록

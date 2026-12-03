# MongoDB

## MongoDB란?

MongoDB는 JSON과 유사한 BSON 문서(Document)를 저장하는 NoSQL 데이터베이스다. 관계형 데이터베이스의 테이블과 행 대신 컬렉션(Collection)과 문서(Document)를 사용한다.

Spring Data MongoDB를 사용하면 Repository 인터페이스나 `MongoTemplate`을 통해 문서를 저장하고 조회할 수 있다.

## MongoDB 연결

현재 `application.properties`는 로컬 MongoDB의 `lecture` 데이터베이스에 연결한다.

```properties
spring.data.mongodb.uri=mongodb://localhost:27017/lecture
spring.data.mongodb.auto-index-creation=true
```

실행하기 전에 로컬 MongoDB가 `localhost:27017`에서 실행 중이어야 한다. Atlas 등 다른 서버를 사용한다면 URI를 자신의 연결 정보로 변경한다. 실제 계정 비밀번호가 포함된 URI는 GitHub에 올리지 않는다.

## Document와 필드 매핑

`@Document`가 붙은 클래스는 MongoDB 컬렉션에 저장되는 문서 모델이다. `@Id`는 문서의 `_id`에 매핑된다.

```java
@Document
public class Article {
    @Id
    private String id;
    private String name;
    private String email;
    private String title;
    private String description;
}
```

현재 프로젝트에는 게시글(`Article`), 회원(`Member`), 약국(`Pharmacy`) 문서가 있다.

## Repository와 파생 쿼리

`MongoRepository<Document, ID>`를 상속하면 기본 저장·조회·수정·삭제 메서드를 사용할 수 있다. 메서드 이름으로 검색 조건을 만들 수도 있다.

- `findByName`: 이름으로 조회
- `findByNameAndEmail`: 이름과 이메일 조건을 함께 적용
- `findByNameStartingWith`: 문자열 시작 조건
- `findByNameContaining`: 문자열 포함 조건

`@Query`를 사용하면 MongoDB JSON 형식으로 쿼리를 직접 지정할 수 있고, `@Update`를 함께 사용하면 문서의 일부 필드만 업데이트할 수 있다.

`MongoTemplate`은 `Query`, `Criteria`, `Update` 등을 조합해 조회·수정 조건을 세밀하게 구성할 수 있는 API다. 이번 프로젝트에서는 `MongoTemplate`을 직접 사용하지 않고 `MongoRepository`를 중심으로 데이터에 접근한다.

## 텍스트 검색과 인덱스

`Article`은 제목과 설명에 `@TextIndexed`를 지정한다. 제목에는 가중치 2를 적용해 텍스트 검색 점수에 더 크게 반영하고, `@TextScore` 필드에 검색 점수를 받을 수 있다.

```java
TextCriteria criteria = TextCriteria
        .forDefaultLanguage()
        .matchingAny("제주", "성산일출봉", "바다");

var result = articleRepository.findByOrderByScoreDesc(criteria);
```

`matchingAny()`는 전달한 검색어 중 하나라도 일치하는 문서를 찾는다. `findByOrderByScoreDesc()`는 검색 점수가 높은 순서로 결과를 반환한다.

`Member.email`에는 일반 인덱스가 지정되어 있고, 인덱스 자동 생성은 `spring.data.mongodb.auto-index-creation=true`로 활성화되어 있다.

## 위치 기반 검색

`Pharmacy`의 `location` 필드는 `Point`로 저장하고 `@GeoSpatialIndexed(type = GEO_2DSPHERE)`를 지정한다. `Point` 좌표는 경도(longitude), 위도(latitude) 순서로 전달한다.

- `findByLocationNear(point, distance)`: 기준 좌표에서 지정한 거리 안의 문서를 검색한다.
- `findByLocationWithin(polygon)`: 지정한 다각형 영역 안의 문서를 검색한다.

현재 `PharmacyApplication`은 서울시청 좌표를 기준으로 2km 이내 약국을 조회하고, 이어서 서울의 대략적인 경계에 포함되는 약국을 검색한다.

## JSON 초기 데이터 적재

`DataInitializer`는 `src/main/resources/data/`의 JSON 파일을 읽어 MongoDB에 저장한다.

| 파일 | 내용 |
|---|---|
| `article.json` | 게시글 샘플 데이터 |
| `pharmacy.json` | 약국 위치 및 연락처 데이터 |

약국 JSON은 `PharmacyJson` DTO로 읽은 뒤 `Point`를 포함하는 `Pharmacy` 문서로 변환한다. 초기화 코드는 컬렉션의 문서 수가 0일 때만 데이터를 적재한다. 이미 데이터가 있으면 JSON을 다시 넣지 않으므로, 초기 데이터를 다시 가져오려면 대상 컬렉션을 확인하고 필요한 경우 별도로 정리해야 한다.

## 실행 흐름

애플리케이션 시작 시 `DataInitializer`가 먼저 JSON 데이터를 준비하고, `ArticleApplication`이 텍스트 검색과 이메일 업데이트를 수행한다. `PharmacyApplication`은 약국의 위치 기반 검색을 실행한다.

MongoDB 서버가 준비된 상태에서 IntelliJ의 `DemoApplication.main()`을 실행하거나 다음 Gradle 명령을 사용할 수 있다.

```powershell
.\gradlew.bat test
.\gradlew.bat build
```

## 정리

- **MongoDB**: BSON 문서를 저장하는 NoSQL 데이터베이스
- **Collection**: 문서를 모아 두는 단위
- **Document**: 필드와 값으로 구성된 데이터 단위
- **MongoRepository**: MongoDB 문서의 CRUD와 조회 기능 제공
- **`@Query` / `@Update`**: MongoDB 쿼리와 부분 업데이트 지정
- **Text Index**: 문자열 검색을 위한 인덱스
- **2dsphere Index**: 지리 좌표 기반 검색을 위한 인덱스
- **MongoTemplate**: Repository보다 세밀한 MongoDB 작업을 수행하는 API

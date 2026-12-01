# JDBC (Java Database Connectivity)

## JDBC란?

JDBC는 Java 애플리케이션에서 데이터베이스에 연결하고 SQL을 실행할 수 있도록 제공하는 표준 API이다.

Java 코드는 JDBC API를 사용하고, 실제 데이터베이스와의 통신은 각 데이터베이스에 맞는 JDBC 드라이버가 담당한다.

## 데이터베이스 연결

`DriverManager.getConnection()`을 사용하면 데이터베이스에 연결하고 `Connection` 객체를 얻을 수 있다.

현재 프로젝트에서는 별도의 데이터베이스 서버 설치 없이 실행할 수 있는 H2 인메모리 데이터베이스를 사용한다.

```java
try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:mydb", "sa", "")) {
        // Connection을 이용해 SQL을 실행한다.
        }
```

- `jdbc:h2:mem:mydb`: 이름이 `mydb`인 H2 인메모리 데이터베이스에 연결한다.
- `sa`: H2의 기본 사용자 이름이다.
- `try-with-resources`: 블록이 끝나면 Connection을 자동으로 닫는다.

JDBC 4 이후에는 드라이버가 자동으로 등록되므로 일반적으로 `Class.forName()`을 직접 호출할 필요가 없다.

## Statement와 PreparedStatement

JDBC에서는 SQL을 실행할 때 `Statement` 또는 `PreparedStatement`를 사용할 수 있다.

### Statement

`Statement`는 SQL 문자열을 그대로 실행할 때 사용한다. 현재 프로젝트에서는 테이블 생성과 전체 회원 조회에 사용한다.

```java
String sql = "CREATE TABLE IF NOT EXISTS member (id BIGINT AUTO_INCREMENT PRIMARY KEY)";

try (Statement statement = connection.createStatement()) {
    statement.execute(sql);
}
```

### PreparedStatement

`PreparedStatement`는 SQL에 값이 들어갈 위치를 `?`로 표시하고, 실행 전에 값을 설정한다.

```java
String sql = "INSERT INTO member(name, email, age) VALUES (?, ?, ?)";

try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
    preparedStatement.setString(1, name);
    preparedStatement.setString(2, email);
    preparedStatement.setInt(3, age);
    preparedStatement.executeUpdate();
}
```

- `?`에 값을 설정하는 인덱스는 1부터 시작한다.
- 값은 `setString()`, `setInt()`, `setLong()` 등으로 설정한다.
- SQL과 값을 분리해 전달하므로 문자열을 직접 조합하는 방식보다 안전하게 값을 처리할 수 있다.

### 주요 실행 메서드

| 메서드 | 용도 | 반환값 |
|---|---|---|
| `executeQuery()` | 주로 `SELECT` 실행 | `ResultSet` |
| `executeUpdate()` | `INSERT`, `UPDATE`, `DELETE` 및 데이터 변경 SQL 실행 | 변경된 행의 수 |
| `execute()` | `ResultSet`이나 업데이트 카운트 등 여러 종류의 결과가 나올 수 있는 SQL 실행 | 첫 번째 결과가 `ResultSet`이면 `true`, 업데이트 카운트이거나 결과가 없으면 `false` |

## 테이블 생성

`createTable()`은 `Statement`로 `CREATE TABLE` 문을 실행해 회원 정보를 저장할 테이블을 만든다.

```sql
CREATE TABLE IF NOT EXISTS member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    email VARCHAR(256) NOT NULL UNIQUE,
    age INTEGER
);
```

- `id`: 자동으로 증가하는 기본 키
- `name`: 회원 이름
- `email`: 중복을 허용하지 않는 이메일
- `age`: 회원 나이

## 회원 정보 등록과 자동 생성 키 조회

### 회원 등록

`insertMember()`는 `PreparedStatement`에 회원 정보를 설정한 뒤 `executeUpdate()`로 INSERT를 실행한다. 반환값은 추가된 행의 수다.

### 자동 생성 키 조회

데이터베이스가 자동으로 생성한 기본 키가 필요하면 `Statement.RETURN_GENERATED_KEYS` 옵션을 지정한다.

```java
PreparedStatement preparedStatement = connection.prepareStatement(
        sql, Statement.RETURN_GENERATED_KEYS
);
```

INSERT 실행 후 `getGeneratedKeys()`로 생성된 키를 조회할 수 있다. 현재 프로젝트에서는 이 값을 이용해 추가한 회원을 다시 조회한다.

## 회원 정보 조회와 ResultSet

`executeQuery()`는 조회 결과를 `ResultSet`으로 반환한다.

```java
try (ResultSet resultSet = preparedStatement.executeQuery()) {
    if (resultSet.next()) {
        long id = resultSet.getLong("id");
        String name = resultSet.getString("name");
    }
}
```

- `next()`는 다음 행으로 이동한다. 조회 결과가 있으면 `true`, 더 이상 행이 없으면 `false`를 반환한다.
- `getLong()`, `getString()`, `getInt()` 등으로 열의 값을 가져온다.
- 현재 프로젝트에서는 조회한 열의 값을 `Member` 객체에 담아 사용한다.

## CRUD 작업

현재 `Main`에서는 회원 테이블에 대해 다음 작업을 순서대로 실행한다.

| 작업 | 메서드 | SQL |
|---|---|---|
| 생성 | `insertMember()` | `INSERT` |
| 생성 및 기본 키 조회 | `insertMemberReturningGeneratedKey()` | `INSERT` |
| 단건 조회 | `selectMemberById()` | `SELECT ... WHERE` |
| 전체 조회 | `selectAll()` | `SELECT` |
| 수정 | `updateMember()` | `UPDATE` |
| 삭제 | `deleteMember()` | `DELETE` |

## JDBC 리소스 관리

`Connection`, `Statement`, `PreparedStatement`, `ResultSet`은 사용이 끝나면 닫아야 한다. `try-with-resources`를 사용하면 예외가 발생하더라도 리소스가 자동으로 닫힌다.

메서드 안에서 생성한 `Statement`와 `ResultSet`은 해당 메서드에서 관리하고, 외부에서 전달받은 `Connection`은 연결을 생성한 쪽에서 닫는 것이 일반적이다.

## 트랜잭션

트랜잭션은 여러 SQL 작업을 하나의 작업 단위로 처리하는 방식이다. JDBC에서는 `setAutoCommit(false)`로 자동 커밋을 끄고, 작업이 모두 성공하면 `commit()`, 실패하면 `rollback()`을 호출한다.

```java
connection.setAutoCommit(false);

try {
    // 여러 SQL 작업 실행
    connection.commit();
} catch (SQLException e) {
    connection.rollback();
    throw e;
}
```

현재 프로젝트의 CRUD 예제는 자동 커밋 상태로 실행하며, 위 코드는 수동 트랜잭션을 사용할 때의 기본 형태를 보여주는 참고 예제다.

## 다른 데이터베이스 연결

현재 프로젝트는 H2를 사용한다. `build.gradle`에는 MySQL과 PostgreSQL JDBC 드라이버도 포함되어 있으므로, 해당 데이터베이스의 연결 URL과 계정 정보를 설정하면 다른 DB에도 연결할 수 있다.

단, 자동 증가 기본 키 등 SQL 문법은 데이터베이스마다 차이가 있을 수 있으므로 사용하는 DB에 맞게 확인해야 한다.

## 실행 방법

현재 프로젝트는 IntelliJ에서 `Main.java`의 `main()` 메서드를 실행하는 방식으로 실습한다.

1. `src/main/java/com/example/Main.java`를 연다.
2. `main()` 메서드 왼쪽의 실행 버튼을 누른다.
3. `Run 'Main.main()'`을 선택한다.

`Main`은 H2 인메모리 데이터베이스를 사용하므로 별도의 DB 서버 없이 실행할 수 있다. 기본 URL인 `jdbc:h2:mem:mydb`는 메모리 데이터베이스이므로 애플리케이션 연결이 모두 종료되면 데이터도 유지되지 않는다.

### Gradle 명령

Windows PowerShell에서 `jdbc` 폴더로 이동한 뒤 다음 명령을 실행한다.

```powershell
# 테스트 실행
.\gradlew.bat test

# 테스트를 포함해 프로젝트 빌드
.\gradlew.bat build
```

### JAR 생성 시 참고사항

`build.gradle`에서 `Main-Class`를 지정하면 JAR의 manifest에 시작 클래스가 기록된다. 하지만 H2, SLF4J, Logback 등의 외부 라이브러리까지 JAR에 포함되는 것은 아니다.

따라서 현재 생성되는 JAR은 의존성을 포함하지 않는 일반 JAR이며, `java -jar`로 단독 실행하면 필요한 라이브러리를 찾지 못할 수 있다. 실습은 IntelliJ에서 `Main.main()`을 실행한다.

## 정리

- **JDBC**: Java에서 데이터베이스에 접근하기 위한 표준 API
- **Connection**: 데이터베이스 연결을 관리
- **Statement**: SQL 문을 실행
- **PreparedStatement**: 매개변수를 설정해 SQL을 실행
- **ResultSet**: SELECT 조회 결과를 행 단위로 제공
- **executeQuery()**: 조회 SQL 실행
- **executeUpdate()**: 데이터 변경 SQL 실행
- **Generated Keys**: INSERT 후 자동 생성된 기본 키 조회
- **try-with-resources**: JDBC 리소스를 자동으로 닫음
- **Transaction**: 여러 SQL 작업을 하나의 작업 단위로 처리

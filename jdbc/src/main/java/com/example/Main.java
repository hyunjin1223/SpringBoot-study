package com.example;

import com.example.model.Member;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;

@Slf4j
public class Main {
    public static void main(String[] args) throws SQLException {
        new Main().testJdbc();
    }

    // H2 데이터베이스에 연결해 회원 테이블의 CRUD 작업을 실행한다.
    private void testJdbc() throws SQLException {
        // H2 인메모리 데이터베이스에 연결한다. 연결이 닫히면 데이터베이스도 사라진다.
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:mydb", "sa", "")) {
            createTable(connection);

            insertMember(connection, "윤서준", "SeojunYoon@hanbit.co.kr", 10);
            insertMember(connection, "윤광철", "KwangcheolYoon@hanbit.co.kr", 43);
            insertMember(connection, "공미영", "MiyeongKong@hanbit.co.kr", 23);

            // INSERT 후 생성된 기본 키를 받아 조회와 수정에 사용한다.
            Long id = insertMemberReturningGeneratedKey(
                    connection, "김도윤", "DoyunKim@hanbit.co.kr", 10
            );

            var member = selectMemberById(connection, id);
            if (member != null) {
                member.setAge(11);
                updateMember(connection, member);
            }

            // 마지막으로 추가한 회원의 바로 앞 ID에 해당하는 회원을 삭제한다.
            deleteMember(connection, id - 1);

            selectAll(connection);
        }
    }

    // 회원 정보를 저장할 테이블을 생성한다.
    private void createTable(Connection connection) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS member (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(128) NOT NULL,
                    email VARCHAR(256) NOT NULL UNIQUE,
                    age INTEGER
                );
                """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    // PreparedStatement에 값을 바인딩해 회원을 추가하고 변경된 행의 수를 반환한다.
    private int insertMember(Connection connection, String name, String email, Integer age)
            throws SQLException {
        String sql = "INSERT INTO member(name, email, age) VALUES (?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, email);
            preparedStatement.setInt(3, age);
            return preparedStatement.executeUpdate();
        }
    }

    // INSERT 결과와 함께 데이터베이스가 생성한 기본 키를 반환한다.
    private Long insertMemberReturningGeneratedKey(
            Connection connection, String name, String email, Integer age
    ) throws SQLException {
        String sql = "INSERT INTO member(name, email, age) VALUES (?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS
        )) {
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, email);
            preparedStatement.setInt(3, age);

            int rowsInserted = preparedStatement.executeUpdate();
            if (rowsInserted == 0) {
                throw new SQLException("회원을 추가하지 못했습니다.");
            }

            // INSERT 실행 후 생성된 기본 키를 조회한다.
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }
                throw new SQLException("생성된 키가 없습니다.");
            }
        }
    }

    // 기본 키를 기준으로 회원 정보를 수정한다.
    private int updateMember(Connection connection, Member member) throws SQLException {
        String sql = "UPDATE member SET name = ?, email = ?, age = ? WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, member.getName());
            preparedStatement.setString(2, member.getEmail());
            preparedStatement.setInt(3, member.getAge());
            preparedStatement.setLong(4, member.getId());
            return preparedStatement.executeUpdate();
        }
    }

    // 전달받은 ID와 일치하는 회원 데이터를 삭제한다.
    private int deleteMember(Connection connection, Long id) throws SQLException {
        String sql = "DELETE FROM member WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            return preparedStatement.executeUpdate();
        }
    }

    // 전체 회원을 조회하고 ResultSet의 각 행을 Member 객체로 변환한다.
    private void selectAll(Connection connection) throws SQLException {
        String sql = "SELECT * FROM member";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                var member = new Member(
                        resultSet.getLong("id"),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getInt("age")
                );
                log.info("회원 {}", member);
            }
        }
    }

    // ID에 해당하는 회원 한 명을 조회한다. 조회 결과가 없으면 null을 반환한다.
    private Member selectMemberById(Connection connection, Long id) throws SQLException {
        String sql = "SELECT * FROM member WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return new Member(
                            resultSet.getLong("id"),
                            resultSet.getString("name"),
                            resultSet.getString("email"),
                            resultSet.getInt("age")
                    );
                }
                return null;
            }
        }
    }
}

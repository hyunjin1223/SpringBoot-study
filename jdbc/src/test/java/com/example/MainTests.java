package com.example;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTests {
    @Test
    void testJdbcConnection() throws SQLException {
        // H2 데이터베이스에 연결하고 JDBC 연결이 정상적으로 동작하는지 확인한다.
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:testdb", "sa", "");
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT H2VERSION()")) {

            assertTrue(resultSet.next());
            String version = resultSet.getString(1);
            System.out.println("H2 Database Version = " + version);
        }
    }
}

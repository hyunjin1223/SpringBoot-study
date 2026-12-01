package com.example.demo;

import com.example.demo.model.Member;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class SpringJdbcApplication implements ApplicationRunner {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // JdbcTemplate은 ?에 전달한 값을 순서대로 바인딩해 SQL을 실행한다.
        String sql = "INSERT INTO member (name, email, age) VALUES (?, ?, ?)";
        int rowCount = jdbcTemplate.update(sql, "홍길동", "GildongHong@hanbit.co.kr", 16);
        log.info("{}", rowCount);

        // NamedParameterJdbcTemplate은 ? 대신 이름이 있는 파라미터를 사용한다.
        sql = "INSERT INTO member (name, email, age) VALUES (:name, :email, :age)";

        // Map에 SQL 파라미터 이름과 값을 저장한다.
        Map<String, Object> params = new HashMap<>();
        params.put("name", "홍길순");
        params.put("email", "GilsoonHong@hanbit.co.kr");
        params.put("age", 15);

        rowCount = namedParameterJdbcTemplate.update(sql, params);
        log.info("{}", rowCount);

        // MapSqlParameterSource를 사용하면 체이닝 방식으로 파라미터를 지정할 수 있다.
        MapSqlParameterSource paramsSource = new MapSqlParameterSource()
                .addValue("name", "홍길철")
                .addValue("email", "GilcheolHong@hanbit.co.kr")
                .addValue("age", 15);

        // INSERT 후 데이터베이스가 생성한 기본 키를 가져오기 위한 객체다.
        KeyHolder keyHolder = new GeneratedKeyHolder();
        rowCount = namedParameterJdbcTemplate.update(sql, paramsSource, keyHolder, new String[] {"id"});
        log.info("{} {}", rowCount, keyHolder.getKey().longValue());

        Member member = Member.builder()
                .name("홍길자")
                .email("GiljaHong@hanbit.co.kr")
                .age(21).build();
        // 객체의 프로퍼티 이름을 SQL의 파라미터 이름에 연결한다.
        BeanPropertySqlParameterSource beanParamSource = new BeanPropertySqlParameterSource(member);
        keyHolder = new GeneratedKeyHolder();
        rowCount = namedParameterJdbcTemplate.update(sql, beanParamSource, keyHolder, new String[] {"id"});
        log.info("{} {}", rowCount, keyHolder.getKey().longValue());

        // 조회 결과의 각 행을 Member 객체로 변환한다.
        sql = "SELECT * FROM member";
        List<Member> members = jdbcTemplate.query(sql, (rs, rowNum) -> Member.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .email(rs.getString("email"))
                .age(rs.getInt("age")).build());
        log.info("{}", members);


    }
}

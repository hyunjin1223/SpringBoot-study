package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// QueryDSL이 사용할 JPA 환경을 포함해 Spring Boot를 시작한다.
@SpringBootApplication
@EnableJpaAuditing
public class DemoApplication {

	public static void main(String[] args) {
		// JPA와 QueryDSL 설정을 포함해 애플리케이션을 시작한다.
		SpringApplication.run(DemoApplication.class, args);
	}
}

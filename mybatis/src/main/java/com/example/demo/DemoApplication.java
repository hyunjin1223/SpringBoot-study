package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// Spring Boot 애플리케이션의 시작점이다.
@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		// MyBatis와 데이터베이스 설정을 포함해 애플리케이션을 시작한다.
		SpringApplication.run(DemoApplication.class, args);
	}

}

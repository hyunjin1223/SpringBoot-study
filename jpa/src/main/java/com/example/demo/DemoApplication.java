package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// @CreatedDate와 @LastModifiedDate가 동작하도록 JPA Auditing을 활성화한다.
@SpringBootApplication
@EnableJpaAuditing
public class DemoApplication {

	public static void main(String[] args) {
		// JPA 설정과 Entity 매핑을 포함해 애플리케이션을 시작한다.
		SpringApplication.run(DemoApplication.class, args);
	}

}

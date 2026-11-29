package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name="app.pi.enabled", havingValue = "true")
public class PiAsyncApplication implements ApplicationRunner {
    @Autowired
    private Pi pi;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 비동기 계산을 시작하고 Future를 통해 결과를 받는다.
        var future = pi.calculateAsync(100000000);
        future.thenAccept(pi -> System.out.println("Async PI = " + pi));
        System.out.println("Continue my jobs after kicking off pi calculation");
        for (int i = 0; i < 5; i++) {
            System.out.println("working..." + i);
            Thread.sleep(500);
        }
        System.out.println("Application Runner has finished");
        // Runner가 끝난 뒤에도 비동기 작업이 마무리될 때까지 종료 과정에서 대기할 수 있다.
    }
}

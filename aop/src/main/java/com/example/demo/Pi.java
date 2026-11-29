package com.example.demo;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@EnableAsync // @Async가 붙은 메서드를 비동기로 실행하도록 활성화한다.
public class Pi {
    @PrintExecutionTime
    double calculate(int points) {
        // 몬테카를로 방식으로 원주율을 근사한다.
        int circle = 0;
        for (long i = 0; i < points; i++) {
            double x = Math.random() * 2 - 1;
            double y = Math.random() * 2 - 1;
            if (x * x + y * y <= 1) {
                circle++;
            }
        }
        return 4.0 * circle / points;
    }

    @Async
    @PrintExecutionTime
    CompletableFuture<Double> calculateAsync(int points) {
        // 계산 결과를 CompletableFuture에 담아 반환한다.
        int circle = 0;
        for (long i = 0; i < points; i++) {
            double x = Math.random() * 2 - 1;
            double y = Math.random() * 2 - 1;
            if (x * x + y * y <= 1) {
                circle++;
            }
        }
        return CompletableFuture.completedFuture(4.0 * circle / points);
    }
}

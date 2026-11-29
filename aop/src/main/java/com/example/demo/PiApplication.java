package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class PiApplication implements ApplicationRunner {
    @Autowired
    private Pi pi;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 계산 횟수를 늘리면서 원주율 근사값과 실행 시간을 확인한다.
        System.out.println("PI with 10,000 points = " + pi.calculate(10000));
        System.out.println("PI with 100,000 points = " + pi.calculate(100000));
        System.out.println("PI with 1,000,000 points = " + pi.calculate(1000000));
        System.out.println("PI with 10,000,000 points = " + pi.calculate(10000000));
        System.out.println("PI with 100,000,000 points = " + pi.calculate(100000000));
    }
}

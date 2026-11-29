package com.example.demo;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j // Lombok이 SLF4J Logger 필드(log)를 생성한다.
public class LogApplication implements ApplicationRunner {
    //private static final Logger log = LoggerFactory.getLogger(LogApplication.class);

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 로그 레벨에 따라 메시지를 기록한다.
        log.trace("application started");
        log.debug("application started");
        log.info("application started");
        log.warn("application started");
        log.error("application started");
    }

//    @Scheduled(fixedDelay = 1000)
//    @Scheduled(fixedRate = 1000)
//    @Scheduled(initialDelay = 1000, fixedDelay = 3000)
    // 매 5초마다 실행되는 작업
    @Scheduled(cron = "0/5 * * * * *") // 초, 분, 시, 일, 월, 요일 순서
    public void scheduledWithFixedDelay() {
        log.trace("scheduled task");
        log.debug("scheduled task");
        log.info("scheduled task");
        log.warn("scheduled task");
        log.error("scheduled task");
    }
}

package com.team3.hrbank.backup.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// 스케줄러를 Spring Bean으로 등록합니다.
@Component
// 스케줄러의 실행 여부를 로그로 확인하기 위해 사용합니다.
@Slf4j
public class BackupScheduler {

    // application.yml에 정의된 백업 실행 주기를 적용합니다.
    @Scheduled(fixedDelayString = "${hrbank.backup.interval}")
    public void execute() {

        // 스케줄러가 정상적으로 실행되는지 로그를 통해 확인합니다.
        log.info("자동 백업 스케줄러 실행");

        // 실제 백업 서비스 호출은 이슈 #44에서 구현합니다.
    }
}

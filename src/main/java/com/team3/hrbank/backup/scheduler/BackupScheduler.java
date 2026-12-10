package com.team3.hrbank.backup.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class BackupScheduler {

    // fixedDelayString: 이전 작업 종료 후 다음 작업까지의 대기 시간
    // initialDelayString: 스케줄러 초기화 후 최초 실행까지의 대기 시간
    // 두 설정값 모두 application.yml에서 가져옵니다.
    @Scheduled(
        fixedDelayString = "${hrbank.backup.interval}",
        initialDelayString = "${hrbank.backup.interval}"
    )
    public void execute() {

        // 자동 백업 스케줄러의 실행 여부를 확인합니다.
        log.info("자동 백업 스케줄러 실행");

        // 실제 백업 서비스 호출은 이슈 #44에서 구현합니다.
    }
}

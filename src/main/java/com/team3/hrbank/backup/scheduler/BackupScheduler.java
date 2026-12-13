package com.team3.hrbank.backup.scheduler;

import com.team3.hrbank.backup.service.BackupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BackupScheduler {

    private static final String SYSTEM_WORKER = "system";

    private final BackupService backupService;

    // fixedDelayString: 이전 작업 종료 후 다음 작업까지의 대기 시간
    // initialDelayString: 스케줄러 초기화 후 최초 실행까지의 대기 시간
    // 두 설정값 모두 application.yml에서 가져옵니다.
    @Scheduled(
        fixedDelayString = "${hrbank.backup.interval}",
        initialDelayString = "${hrbank.backup.interval}"
    )
    public void execute() {

        log.info("자동 백업 스케줄러 실행");

        try {
            backupService.executeBackup(SYSTEM_WORKER);
        } catch (RuntimeException e) {
            // 실패 이력 처리는 서비스에 맡기고 다음 예약 실행을 유지합니다.
            log.error("자동 백업 실행 실패 (exception={})", e.getClass().getName());
        }
    }
}

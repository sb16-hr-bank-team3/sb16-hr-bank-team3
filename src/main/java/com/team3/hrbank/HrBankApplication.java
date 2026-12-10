package com.team3.hrbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
// Spring이 등록된 스케줄링 작업을 자동으로 실행하도록 활성화합니다.
@EnableScheduling
public class HrBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(HrBankApplication.class, args);
    }
}

package com.team3.hrbank.changelog.repository;

import com.team3.hrbank.changelog.entity.ChangeLog;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChangeLogRepository extends JpaRepository<ChangeLog, Long>,
    JpaSpecificationExecutor<ChangeLog> {

    // 백업 필요 여부 판단용: 주어진 시각 이후 수정 이력이 있는지 확인한다
    boolean existsByCreatedAtAfter(LocalDateTime time);
}

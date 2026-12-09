package com.team3.hrbank.changelog.service;

import com.team3.hrbank.changelog.dto.request.ChangeLogDiffRequest;
import com.team3.hrbank.changelog.entity.ChangeLog;
import com.team3.hrbank.changelog.entity.ChangeLogType;
import com.team3.hrbank.changelog.repository.ChangeLogRepository;
import com.team3.hrbank.employee.entity.Employee;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ChangeLogServiceImpl implements ChangeLogService {

    private final ChangeLogRepository changeLogRepository;

    @Override
    public void create(ChangeLogType type, Employee employee, String memo, String ipAddress,
        List<ChangeLogDiffRequest> diffs) {
        // 1. 수정 이력 본체를 만든다 (사번은 엔티티에서 직원 정보로 남긴다)
        ChangeLog changeLog = new ChangeLog(employee, type, memo, ipAddress);

        // 2. 변경 항목을 이력에 붙인다
        for (ChangeLogDiffRequest diff : diffs) {
            changeLog.addDiff(diff.propertyName(), diff.before(), diff.after());
        }

        // 3. 저장한다 (cascade 설정으로 변경 항목도 함께 저장된다)
        changeLogRepository.save(changeLog);
    }
}

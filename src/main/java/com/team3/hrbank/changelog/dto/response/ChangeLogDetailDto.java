package com.team3.hrbank.changelog.dto.response;

import com.team3.hrbank.changelog.entity.ChangeLogType;
import java.time.Instant;
import java.util.List;

// 수정 이력 상세 조회 응답 (목록 정보 + 직원 이름, 프로필 이미지, 변경 상세)
public record ChangeLogDetailDto(
    Long id,
    ChangeLogType type,
    String employeeNumber,
    String memo,
    String ipAddress,
    Instant at,
    String employeeName,
    Long profileImageId,
    List<DiffDto> diffs
) {
}

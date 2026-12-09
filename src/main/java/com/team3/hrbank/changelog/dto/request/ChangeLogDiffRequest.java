package com.team3.hrbank.changelog.dto.request;

// 직원 담당이 비교한 변경 항목 1건 (예: 이름 / 홍길동 / 김철수)
public record ChangeLogDiffRequest(
    String propertyName,
    String before,
    String after
) {
}

package com.team3.hrbank.changelog.dto.response;

// 수정 이력 상세에서 바뀐 항목 하나 (항목 이름, 바뀌기 전 값, 바뀐 후 값)
public record DiffDto(
    String propertyName,
    String before,
    String after
) {
}

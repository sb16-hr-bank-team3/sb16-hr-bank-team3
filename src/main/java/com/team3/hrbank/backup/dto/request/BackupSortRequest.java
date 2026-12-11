package com.team3.hrbank.backup.dto.request;

// 백업 이력 목록 조회에 필요한 정렬 조건을 정의합니다.
public record BackupSortRequest(

    // 정렬 기준: startedAt, endedAt
    String sortField,

    // 정렬 방향: ASC, DESC
    String sortDirection

) {

    // Record의 Compact Constructor입니다.
    // 객체가 생성될 때 정렬 조건이 전달되지 않았다면
    // OpenAPI 명세에 정의된 기본값을 적용합니다.
    public BackupSortRequest {

        if (sortField == null) {
            sortField = "startedAt";
        }

        if (sortDirection == null) {
            sortDirection = "DESC";
        }
    }
}
